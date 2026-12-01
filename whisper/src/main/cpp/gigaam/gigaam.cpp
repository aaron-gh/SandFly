// GigaAM v3 speech recognition (Russian) on ggml, for Dictate.
//
// Adapted from src/gigaam.cpp of CrispASR (https://github.com/CrispStrobe/CrispASR, commit
// f5f0e210), MIT License, in LICENSE beside this file. The encoder graph and the decoders are
// CrispASR's. Changed here, so that it builds against the ggml of whisper.cpp rather than
// CrispASR's own ggml and support code:
//   - The weights are mapped from the file rather than copied into memory.
//   - LayerNorm with weight and bias is ggml_norm, ggml_mul and ggml_add, and the conv module's
//     GLU is ggml_sigmoid and ggml_mul, where CrispASR's ggml has single operations for them.
//   - The subsampling convolutions use F32 im2col, as CrispASR's ggml_conv_1d does for F32
//     kernels; the ggml_conv_1d of whisper.cpp's ggml would round the log-mel to F16.
//   - The log-mel uses a precomputed DFT, CPU only, with no GPU backends, debugging or timing.
//
// The model: log-mel (64 bands, 20 ms window, 10 ms hop, no centring, no normalisation), two
// stride-2 Conv1d + ReLU, 16 Conformer blocks with rotary attention applied to the block input
// before the Q and K projections (base 5000), then a CTC head or an RNN-T predictor and joint.

#include "gigaam.h"

#include <fcntl.h>
#include <sys/mman.h>
#include <sys/stat.h>
#include <unistd.h>

#include <cmath>
#include <cstdint>
#include <cstdio>
#include <cstdlib>
#include <cstring>
#include <string>
#include <vector>

#include "ggml-alloc.h"
#include "ggml-backend.h"
#include "ggml-cpu.h"
#include "ggml.h"
#include "gguf.h"

#ifdef __ANDROID__
#include <android/log.h>
#define GIGAAM_LOG(...) __android_log_print(ANDROID_LOG_WARN, "SandFlyGigaAM", __VA_ARGS__)
#else
#define GIGAAM_LOG(...) (std::fprintf(stderr, __VA_ARGS__), std::fputc('\n', stderr))
#endif

namespace {

constexpr int kSampleRate = 16000;
constexpr int kMaxSamples = 30 * kSampleRate;
constexpr int kGraphSize = 8192;
constexpr float kLayerNormEps = 1e-5f;
// RNNTGreedyDecoding(max_symbols_per_step=10).
constexpr int kMaxSymbolsPerStep = 10;

struct Hparams {
  uint32_t sample_rate = 16000;
  uint32_t n_mels = 64;
  uint32_t n_fft = 320;
  uint32_t win_length = 320;
  uint32_t hop_length = 160;
  uint32_t d_model = 768;
  uint32_t n_layers = 16;
  uint32_t n_heads = 16;
  uint32_t head_dim = 48;
  uint32_t ff_dim = 3072;
  uint32_t subs_kernel = 5;
  uint32_t conv_kernel = 5;
  float rope_base = 5000.0f;
  uint32_t num_classes = 1025;
  uint32_t blank_id = 1024;
  uint32_t pred_hidden = 320;
  uint32_t joint_hidden = 320;
  bool is_rnnt = true;
  bool is_spm = true;
};

struct Layer {
  ggml_tensor *norm_ff1_w, *norm_ff1_b, *ff1_l1_w, *ff1_l1_b, *ff1_l2_w, *ff1_l2_b;
  ggml_tensor *norm_attn_w, *norm_attn_b;
  ggml_tensor *attn_q_w, *attn_q_b, *attn_k_w, *attn_k_b, *attn_v_w, *attn_v_b;
  ggml_tensor *attn_out_w, *attn_out_b;
  ggml_tensor *norm_conv_w, *norm_conv_b, *conv_pw1_w, *conv_pw1_b, *conv_dw_w, *conv_dw_b;
  ggml_tensor *conv_ln_w, *conv_ln_b, *conv_pw2_w, *conv_pw2_b;
  ggml_tensor *norm_ff2_w, *norm_ff2_b, *ff2_l1_w, *ff2_l1_b, *ff2_l2_w, *ff2_l2_b;
  ggml_tensor *norm_out_w, *norm_out_b;
};

// The decoder weights as F32 on the CPU: the transducer steps are small matrix-vector products.
struct DecodeWeights {
  std::vector<float> embed;                   // (C, H)
  std::vector<float> w_ih, w_hh, b_ih, b_hh;  // LSTM, 4H gates
  std::vector<float> enc_w, enc_b;            // joint.enc (Jh, D)
  std::vector<float> pred_w, pred_b;          // joint.pred (Jh, H)
  std::vector<float> out_w, out_b;            // joint.out (C, Jh)
  std::vector<float> ctc_w, ctc_b;            // CTC head (C, D)
  int H = 0, Jh = 0, C = 0, D = 0;
};

struct Emitted {
  int id;
};

}  // namespace

struct gigaam_context {
  Hparams hp;
  std::vector<std::string> tokens;

  void* map = nullptr;
  size_t map_size = 0;
  ggml_context* weights_ctx = nullptr;
  ggml_backend_buffer_t weights_buf = nullptr;

  ggml_tensor *pre0_w = nullptr, *pre0_b = nullptr, *pre1_w = nullptr, *pre1_b = nullptr;
  std::vector<Layer> layers;
  DecodeWeights dec;

  // Log-mel: the window centred in n_fft, the filterbank (n_mels, n_freqs), and DFT tables
  // (n_freqs, n_fft).
  std::vector<float> window, fb, dft_cos, dft_sin;

  ggml_backend_t backend = nullptr;
  ggml_gallocr_t alloc = nullptr;
  std::vector<uint8_t> graph_meta;
};

namespace {

// ---- Loading ---------------------------------------------------------------------------------

uint32_t KvU32(const gguf_context* g, const char* key, uint32_t fallback) {
  const int64_t k = gguf_find_key(g, key);
  if (k < 0) return fallback;
  switch (gguf_get_kv_type(g, k)) {
    case GGUF_TYPE_UINT32: return gguf_get_val_u32(g, k);
    case GGUF_TYPE_INT32: return (uint32_t)gguf_get_val_i32(g, k);
    case GGUF_TYPE_UINT64: return (uint32_t)gguf_get_val_u64(g, k);
    case GGUF_TYPE_INT64: return (uint32_t)gguf_get_val_i64(g, k);
    case GGUF_TYPE_UINT16: return gguf_get_val_u16(g, k);
    case GGUF_TYPE_INT16: return (uint32_t)gguf_get_val_i16(g, k);
    case GGUF_TYPE_UINT8: return gguf_get_val_u8(g, k);
    case GGUF_TYPE_INT8: return (uint32_t)gguf_get_val_i8(g, k);
    default: return fallback;
  }
}

float KvF32(const gguf_context* g, const char* key, float fallback) {
  const int64_t k = gguf_find_key(g, key);
  if (k < 0) return fallback;
  if (gguf_get_kv_type(g, k) == GGUF_TYPE_FLOAT32) return gguf_get_val_f32(g, k);
  if (gguf_get_kv_type(g, k) == GGUF_TYPE_FLOAT64) return (float)gguf_get_val_f64(g, k);
  return fallback;
}

std::string KvStr(const gguf_context* g, const char* key, const char* fallback) {
  const int64_t k = gguf_find_key(g, key);
  if (k < 0 || gguf_get_kv_type(g, k) != GGUF_TYPE_STRING) return fallback;
  const char* s = gguf_get_val_str(g, k);
  return s ? std::string(s) : std::string(fallback);
}

// A tensor of the model with [n] elements whose first dimension is [ne0], or with ne0 1 and
// ne1 [ne0] (Conv1d weights with kernel 1); null, logged, when it is missing or another shape.
// Vectors, the biases and LayerNorm weights that go into additions and multiplications, are F32.
ggml_tensor* Tensor(gigaam_context* ctx, const char* name, int64_t n, int64_t ne0) {
  ggml_tensor* t = ggml_get_tensor(ctx->weights_ctx, name);
  if (t == nullptr) {
    GIGAAM_LOG("Missing tensor %s", name);
    return nullptr;
  }
  const bool first = t->ne[0] == ne0 || (t->ne[0] == 1 && t->ne[1] == ne0);
  const bool type = n != ne0 || t->type == GGML_TYPE_F32;
  if (ggml_nelements(t) != n || !first || !type) {
    GIGAAM_LOG("Tensor %s has the wrong shape", name);
    return nullptr;
  }
  return t;
}

std::vector<float> ToF32(const ggml_tensor* t) {
  const int64_t n = ggml_nelements(t);
  std::vector<float> out((size_t)n);
  if (t->type == GGML_TYPE_F32) {
    std::memcpy(out.data(), t->data, (size_t)n * sizeof(float));
    return out;
  }
  const ggml_type_traits* traits = ggml_get_type_traits(t->type);
  if (traits == nullptr || traits->to_float == nullptr) return {};
  traits->to_float(t->data, out.data(), n);
  return out;
}

bool MapWeights(gigaam_context* ctx, const char* path, gguf_context* g) {
  const int fd = open(path, O_RDONLY | O_CLOEXEC);
  if (fd < 0) return false;
  struct stat st{};
  if (fstat(fd, &st) != 0 || st.st_size <= 0) {
    close(fd);
    return false;
  }
  void* map = mmap(nullptr, (size_t)st.st_size, PROT_READ, MAP_PRIVATE, fd, 0);
  close(fd);
  if (map == MAP_FAILED) return false;
  ctx->map = map;
  ctx->map_size = (size_t)st.st_size;
  // Read ahead, so that the first transcription doesn't wait for each page.
  madvise(map, ctx->map_size, MADV_WILLNEED);

  ctx->weights_buf = ggml_backend_cpu_buffer_from_ptr(map, ctx->map_size);
  if (ctx->weights_buf == nullptr) return false;
  const size_t data = gguf_get_data_offset(g);
  const int64_t count = gguf_get_n_tensors(g);
  for (int64_t i = 0; i < count; i++) {
    const char* name = gguf_get_tensor_name(g, i);
    ggml_tensor* t = ggml_get_tensor(ctx->weights_ctx, name);
    if (t == nullptr) return false;
    const size_t offset = data + gguf_get_tensor_offset(g, i);
    if (offset > ctx->map_size || ggml_nbytes(t) > ctx->map_size - offset) {
      GIGAAM_LOG("Tensor %s is outside the file", name);
      return false;
    }
    char* address = static_cast<char*>(map) + offset;
    if (ggml_backend_tensor_alloc(ctx->weights_buf, t, address) != GGML_STATUS_SUCCESS) {
      return false;
    }
  }
  return true;
}

bool LoadLayers(gigaam_context* ctx) {
  const Hparams& hp = ctx->hp;
  const int64_t d = hp.d_model, ff = hp.ff_dim, K = hp.conv_kernel;
  ctx->layers.resize(hp.n_layers);
  bool found = true;
  for (uint32_t i = 0; i < hp.n_layers && found; i++) {
    Layer& e = ctx->layers[i];
    char name[128];
    auto get = [&](const char* suffix, int64_t n, int64_t ne0) {
      std::snprintf(name, sizeof(name), "encoder.layers.%u.%s", i, suffix);
      ggml_tensor* t = Tensor(ctx, name, n, ne0);
      if (t == nullptr) found = false;
      return t;
    };
    e.norm_ff1_w = get("norm_ff1.weight", d, d);
    e.norm_ff1_b = get("norm_ff1.bias", d, d);
    e.ff1_l1_w = get("ff1.linear1.weight", d * ff, d);
    e.ff1_l1_b = get("ff1.linear1.bias", ff, ff);
    e.ff1_l2_w = get("ff1.linear2.weight", ff * d, ff);
    e.ff1_l2_b = get("ff1.linear2.bias", d, d);
    e.norm_attn_w = get("norm_attn.weight", d, d);
    e.norm_attn_b = get("norm_attn.bias", d, d);
    e.attn_q_w = get("attn.q.weight", d * d, d);
    e.attn_q_b = get("attn.q.bias", d, d);
    e.attn_k_w = get("attn.k.weight", d * d, d);
    e.attn_k_b = get("attn.k.bias", d, d);
    e.attn_v_w = get("attn.v.weight", d * d, d);
    e.attn_v_b = get("attn.v.bias", d, d);
    e.attn_out_w = get("attn.out.weight", d * d, d);
    e.attn_out_b = get("attn.out.bias", d, d);
    e.norm_conv_w = get("norm_conv.weight", d, d);
    e.norm_conv_b = get("norm_conv.bias", d, d);
    e.conv_pw1_w = get("conv.pw1.weight", d * 2 * d, d);
    e.conv_pw1_b = get("conv.pw1.bias", 2 * d, 2 * d);
    e.conv_dw_w = get("conv.dw.weight", K * d, K);
    e.conv_dw_b = get("conv.dw.bias", d, d);
    e.conv_ln_w = get("conv.ln.weight", d, d);
    e.conv_ln_b = get("conv.ln.bias", d, d);
    e.conv_pw2_w = get("conv.pw2.weight", d * d, d);
    e.conv_pw2_b = get("conv.pw2.bias", d, d);
    e.norm_ff2_w = get("norm_ff2.weight", d, d);
    e.norm_ff2_b = get("norm_ff2.bias", d, d);
    e.ff2_l1_w = get("ff2.linear1.weight", d * ff, d);
    e.ff2_l1_b = get("ff2.linear1.bias", ff, ff);
    e.ff2_l2_w = get("ff2.linear2.weight", ff * d, ff);
    e.ff2_l2_b = get("ff2.linear2.bias", d, d);
    e.norm_out_w = get("norm_out.weight", d, d);
    e.norm_out_b = get("norm_out.bias", d, d);
  }
  return found;
}

bool LoadDecoder(gigaam_context* ctx) {
  const Hparams& hp = ctx->hp;
  DecodeWeights& W = ctx->dec;
  const int64_t d = hp.d_model, C = hp.num_classes;
  W.D = (int)d;
  W.C = (int)C;
  if (!hp.is_rnnt) {
    ggml_tensor* w = Tensor(ctx, "head.ctc.weight", d * C, d);
    ggml_tensor* b = Tensor(ctx, "head.ctc.bias", C, C);
    if (w == nullptr || b == nullptr) return false;
    W.ctc_w = ToF32(w);
    W.ctc_b = ToF32(b);
    return !W.ctc_w.empty() && !W.ctc_b.empty();
  }
  const int64_t H = hp.pred_hidden, Jh = hp.joint_hidden;
  W.H = (int)H;
  W.Jh = (int)Jh;
  struct Part {
    const char* name;
    int64_t n, ne0;
    std::vector<float>* out;
  } parts[] = {
      {"decoder.embed.weight", C * H, H, &W.embed},
      {"decoder.lstm.0.w_ih", 4 * H * H, H, &W.w_ih},
      {"decoder.lstm.0.w_hh", 4 * H * H, H, &W.w_hh},
      {"decoder.lstm.0.b_ih", 4 * H, 4 * H, &W.b_ih},
      {"decoder.lstm.0.b_hh", 4 * H, 4 * H, &W.b_hh},
      {"joint.enc.weight", Jh * d, d, &W.enc_w},
      {"joint.enc.bias", Jh, Jh, &W.enc_b},
      {"joint.pred.weight", Jh * H, H, &W.pred_w},
      {"joint.pred.bias", Jh, Jh, &W.pred_b},
      {"joint.out.weight", C * Jh, Jh, &W.out_w},
      {"joint.out.bias", C, C, &W.out_b},
  };
  for (const Part& p : parts) {
    ggml_tensor* t = Tensor(ctx, p.name, p.n, p.ne0);
    if (t == nullptr) return false;
    *p.out = ToF32(t);
    if (p.out->empty()) return false;
  }
  return true;
}

bool LoadFrontEnd(gigaam_context* ctx) {
  const Hparams& hp = ctx->hp;
  const int n_fft = (int)hp.n_fft, win = (int)hp.win_length, n_freqs = n_fft / 2 + 1;
  const int n_mels = (int)hp.n_mels;
  ggml_tensor* window = Tensor(ctx, "preprocessor.window", win, win);
  ggml_tensor* fb = Tensor(ctx, "preprocessor.fb", (int64_t)n_freqs * n_mels, n_freqs);
  if (window == nullptr || fb == nullptr) return false;
  std::vector<float> w = ToF32(window);
  ctx->fb = ToF32(fb);
  if (w.empty() || ctx->fb.empty()) return false;
  ctx->window.assign((size_t)n_fft, 0.0f);
  const int left = (n_fft - win) / 2;
  for (int i = 0; i < win; i++) ctx->window[(size_t)(left + i)] = w[(size_t)i];
  ctx->dft_cos.resize((size_t)n_freqs * n_fft);
  ctx->dft_sin.resize((size_t)n_freqs * n_fft);
  for (int k = 0; k < n_freqs; k++) {
    for (int n = 0; n < n_fft; n++) {
      // k * n modulo n_fft keeps the angle small, for precision.
      const double angle = -2.0 * M_PI * (double)((k * n) % n_fft) / (double)n_fft;
      ctx->dft_cos[(size_t)k * n_fft + n] = (float)std::cos(angle);
      ctx->dft_sin[(size_t)k * n_fft + n] = (float)std::sin(angle);
    }
  }
  const int64_t d = hp.d_model, K = hp.subs_kernel;
  ctx->pre0_w = Tensor(ctx, "encoder.pre.conv.0.weight", K * n_mels * d, K);
  ctx->pre0_b = Tensor(ctx, "encoder.pre.conv.0.bias", d, d);
  ctx->pre1_w = Tensor(ctx, "encoder.pre.conv.2.weight", K * d * d, K);
  ctx->pre1_b = Tensor(ctx, "encoder.pre.conv.2.bias", d, d);
  return ctx->pre0_w && ctx->pre0_b && ctx->pre1_w && ctx->pre1_b &&
         ctx->pre0_w->ne[1] == n_mels && ctx->pre1_w->ne[1] == d;
}

bool Load(gigaam_context* ctx, const char* path) {
  gguf_init_params params = {/*no_alloc=*/true, /*ctx=*/&ctx->weights_ctx};
  gguf_context* g = gguf_init_from_file(path, params);
  if (g == nullptr) return false;
  struct GgufGuard {
    gguf_context* g;
    ~GgufGuard() { gguf_free(g); }
  } guard{g};

  if (KvStr(g, "general.architecture", "") != "gigaam") {
    GIGAAM_LOG("Not a GigaAM model");
    return false;
  }
  Hparams& hp = ctx->hp;
  hp.sample_rate = KvU32(g, "gigaam.sample_rate", hp.sample_rate);
  hp.n_mels = KvU32(g, "gigaam.n_mels", hp.n_mels);
  hp.n_fft = KvU32(g, "gigaam.n_fft", hp.n_fft);
  hp.win_length = KvU32(g, "gigaam.win_length", hp.win_length);
  hp.hop_length = KvU32(g, "gigaam.hop_length", hp.hop_length);
  hp.d_model = KvU32(g, "gigaam.d_model", hp.d_model);
  hp.n_layers = KvU32(g, "gigaam.n_layers", hp.n_layers);
  hp.n_heads = KvU32(g, "gigaam.n_heads", hp.n_heads);
  hp.head_dim = KvU32(g, "gigaam.head_dim", hp.head_dim);
  hp.ff_dim = KvU32(g, "gigaam.ff_dim", hp.ff_dim);
  hp.subs_kernel = KvU32(g, "gigaam.subs_kernel", hp.subs_kernel);
  hp.conv_kernel = KvU32(g, "gigaam.conv_kernel", hp.conv_kernel);
  hp.rope_base = KvF32(g, "gigaam.rope_base", hp.rope_base);
  hp.num_classes = KvU32(g, "gigaam.num_classes", hp.num_classes);
  hp.blank_id = KvU32(g, "gigaam.blank_id", hp.num_classes - 1);
  hp.pred_hidden = KvU32(g, "gigaam.pred_hidden", hp.pred_hidden);
  hp.joint_hidden = KvU32(g, "gigaam.joint_hidden", hp.joint_hidden);
  hp.is_rnnt = KvStr(g, "gigaam.head_type", "rnnt") == "rnnt";
  hp.is_spm = KvStr(g, "gigaam.tokenizer_type", "spm") == "spm";

  const bool sane = hp.sample_rate == kSampleRate && hp.n_mels > 0 && hp.n_mels <= 512 &&
                    hp.n_fft > 0 && hp.n_fft <= 4096 && hp.win_length > 0 &&
                    hp.win_length <= hp.n_fft && hp.hop_length > 0 && hp.d_model > 0 &&
                    hp.d_model <= 4096 && hp.n_layers > 0 && hp.n_layers <= 64 &&
                    hp.n_heads > 0 && hp.n_heads * hp.head_dim == hp.d_model &&
                    hp.head_dim % 2 == 0 && hp.ff_dim > 0 && hp.ff_dim <= 16384 &&
                    hp.subs_kernel % 2 == 1 && hp.subs_kernel <= 31 &&
                    hp.conv_kernel % 2 == 1 && hp.conv_kernel <= 63 && hp.num_classes > 1 &&
                    hp.num_classes <= 65536 && hp.blank_id < hp.num_classes &&
                    hp.pred_hidden > 0 && hp.pred_hidden <= 4096 && hp.joint_hidden > 0 &&
                    hp.joint_hidden <= 4096;
  if (!sane) {
    GIGAAM_LOG("Unexpected GigaAM parameters");
    return false;
  }

  const int64_t tokens = gguf_find_key(g, "tokenizer.ggml.tokens");
  if (tokens < 0 || gguf_get_kv_type(g, tokens) != GGUF_TYPE_ARRAY ||
      gguf_get_arr_type(g, tokens) != GGUF_TYPE_STRING) {
    GIGAAM_LOG("No vocabulary");
    return false;
  }
  const size_t n_tokens = gguf_get_arr_n(g, tokens);
  ctx->tokens.reserve(n_tokens);
  for (size_t i = 0; i < n_tokens; i++) ctx->tokens.emplace_back(gguf_get_arr_str(g, tokens, i));

  return MapWeights(ctx, path, g) && LoadFrontEnd(ctx) && LoadLayers(ctx) && LoadDecoder(ctx);
}

// ---- Log-mel: torchaudio MelSpectrogram(power=2, center=False), then log(max(x, 1e-9)) -------

// Row-major (n_mels, T), the layout the subsampling convolution takes.
std::vector<float> ComputeMel(const gigaam_context* ctx, const float* samples, int n_samples,
                              int& frames) {
  const Hparams& hp = ctx->hp;
  const int n_fft = (int)hp.n_fft, hop = (int)hp.hop_length, n_mels = (int)hp.n_mels;
  const int n_freqs = n_fft / 2 + 1;
  frames = n_samples >= n_fft ? (n_samples - n_fft) / hop + 1 : 0;
  if (frames <= 0) return {};
  std::vector<float> mel((size_t)n_mels * frames);
  std::vector<float> windowed((size_t)n_fft), power((size_t)n_freqs);
  for (int t = 0; t < frames; t++) {
    const float* frame = samples + (size_t)t * hop;
    for (int n = 0; n < n_fft; n++) windowed[(size_t)n] = frame[n] * ctx->window[(size_t)n];
    for (int k = 0; k < n_freqs; k++) {
      const float* c = ctx->dft_cos.data() + (size_t)k * n_fft;
      const float* s = ctx->dft_sin.data() + (size_t)k * n_fft;
      float re = 0.0f, im = 0.0f;
      for (int n = 0; n < n_fft; n++) {
        re += windowed[(size_t)n] * c[n];
        im += windowed[(size_t)n] * s[n];
      }
      power[(size_t)k] = re * re + im * im;
    }
    for (int m = 0; m < n_mels; m++) {
      const float* row = ctx->fb.data() + (size_t)m * n_freqs;
      float sum = 0.0f;
      for (int k = 0; k < n_freqs; k++) sum += row[k] * power[(size_t)k];
      mel[(size_t)m * frames + t] = std::log(sum < 1e-9f ? 1e-9f : sum);
    }
  }
  return mel;
}

// ---- Encoder graph ---------------------------------------------------------------------------

ggml_tensor* LayerNorm(ggml_context* c, ggml_tensor* x, ggml_tensor* w, ggml_tensor* b) {
  return ggml_add(c, ggml_mul(c, ggml_norm(c, x, kLayerNormEps), w), b);
}

ggml_tensor* Linear(ggml_context* c, ggml_tensor* w, ggml_tensor* x, ggml_tensor* b) {
  return ggml_add(c, ggml_mul_mat(c, w, x), b);
}

// Conv1d of [x] (L, C_in) with [kernel] (K, C_in, C_out), F32 throughout. Returns (L_out, C_out).
ggml_tensor* Conv1d(ggml_context* c, ggml_tensor* kernel, ggml_tensor* x, int stride, int pad) {
  ggml_tensor* k = kernel->type == GGML_TYPE_F32 ? kernel : ggml_cast(c, kernel, GGML_TYPE_F32);
  ggml_tensor* col = ggml_im2col(c, k, x, stride, 0, pad, 0, 1, 0, false, GGML_TYPE_F32);
  ggml_tensor* out =
      ggml_mul_mat(c, ggml_reshape_2d(c, col, col->ne[0], col->ne[2] * col->ne[1]),
                   ggml_reshape_2d(c, k, k->ne[0] * k->ne[1], k->ne[2]));
  return ggml_reshape_2d(c, out, col->ne[1], k->ne[2]);
}

// StridingSubsampling(conv1d): Conv1d(k, stride 2, padding (k-1)/2) + ReLU, twice. [mel] is
// (T_mel, n_mels); returns (d_model, T).
ggml_tensor* PreEncode(ggml_context* c, const gigaam_context* ctx, ggml_tensor* mel) {
  const int pad = ((int)ctx->hp.subs_kernel - 1) / 2;
  auto bias = [&](ggml_tensor* b) { return ggml_reshape_2d(c, b, 1, b->ne[0]); };
  ggml_tensor* cur = Conv1d(c, ctx->pre0_w, mel, 2, pad);
  cur = ggml_relu(c, ggml_add(c, cur, bias(ctx->pre0_b)));
  cur = Conv1d(c, ctx->pre1_w, cur, 2, pad);
  cur = ggml_relu(c, ggml_add(c, cur, bias(ctx->pre1_b)));
  return ggml_cont(c, ggml_transpose(c, cur));
}

// One rotary Conformer block on [cur], (d, T). [pos] holds the positions 0 to T-1.
ggml_tensor* Block(ggml_context* c, const Hparams& hp, const Layer& e, ggml_tensor* cur,
                   ggml_tensor* pos, int T) {
  const int d = (int)hp.d_model, nh = (int)hp.n_heads, hd = (int)hp.head_dim;
  const int K = (int)hp.conv_kernel;

  // Feed-forward, half step.
  ggml_tensor* x = LayerNorm(c, cur, e.norm_ff1_w, e.norm_ff1_b);
  x = Linear(c, e.ff1_l2_w, ggml_silu(c, Linear(c, e.ff1_l1_w, x, e.ff1_l1_b)), e.ff1_l2_b);
  cur = ggml_add(c, cur, ggml_scale(c, x, 0.5f));

  // Self-attention. The rotation applies to the normalised input, before the Q and K
  // projections; V is projected from the input as it is.
  x = LayerNorm(c, cur, e.norm_attn_w, e.norm_attn_b);
  ggml_tensor* rotated =
      ggml_rope_ext(c, ggml_reshape_3d(c, x, hd, nh, T), pos, nullptr, hd, GGML_ROPE_TYPE_NEOX,
                    0, hp.rope_base, 1.0f, 0.0f, 1.0f, 0.0f, 0.0f);
  rotated = ggml_reshape_2d(c, rotated, d, T);
  ggml_tensor* q = Linear(c, e.attn_q_w, rotated, e.attn_q_b);
  ggml_tensor* k = Linear(c, e.attn_k_w, rotated, e.attn_k_b);
  ggml_tensor* v = Linear(c, e.attn_v_w, x, e.attn_v_b);
  ggml_tensor* q3 = ggml_permute(c, ggml_reshape_3d(c, q, hd, nh, T), 0, 2, 1, 3);  // (hd, T, nh)
  ggml_tensor* k3 = ggml_permute(c, ggml_reshape_3d(c, k, hd, nh, T), 0, 2, 1, 3);  // (hd, T, nh)
  ggml_tensor* scores = ggml_mul_mat(c, ggml_cont(c, k3), ggml_cont(c, q3));        // (T, T, nh)
  scores = ggml_soft_max_ext(c, scores, nullptr, 1.0f / std::sqrt((float)hd), 0.0f);
  ggml_tensor* v3 = ggml_permute(c, ggml_reshape_3d(c, v, hd, nh, T), 1, 2, 0, 3);  // (T, hd, nh)
  ggml_tensor* attn = ggml_mul_mat(c, ggml_cont(c, v3), scores);                    // (hd, T, nh)
  attn = ggml_reshape_2d(c, ggml_cont(c, ggml_permute(c, attn, 0, 2, 1, 3)), d, T);
  cur = ggml_add(c, cur, Linear(c, e.attn_out_w, attn, e.attn_out_b));

  // Convolution module: pointwise, GLU (first half times the sigmoid of the second), depthwise
  // with symmetric padding, LayerNorm, SiLU, pointwise.
  x = LayerNorm(c, cur, e.norm_conv_w, e.norm_conv_b);
  ggml_tensor* cnv = Linear(c, ggml_reshape_2d(c, e.conv_pw1_w, d, 2 * d), x, e.conv_pw1_b);
  ggml_tensor* first = ggml_view_2d(c, cnv, d, T, cnv->nb[1], 0);
  ggml_tensor* second = ggml_view_2d(c, cnv, d, T, cnv->nb[1], (size_t)d * ggml_element_size(cnv));
  cnv = ggml_mul(c, ggml_cont(c, first), ggml_sigmoid(c, ggml_cont(c, second)));
  ggml_tensor* dw = e.conv_dw_w->type == GGML_TYPE_F32 ? e.conv_dw_w
                                                        : ggml_cast(c, e.conv_dw_w, GGML_TYPE_F32);
  dw = ggml_reshape_4d(c, dw, K, 1, 1, d);
  cnv = ggml_reshape_4d(c, ggml_cont(c, ggml_transpose(c, cnv)), T, 1, d, 1);
  cnv = ggml_conv_2d_dw_direct(c, dw, cnv, 1, 1, (K - 1) / 2, 0, 1, 1);
  cnv = ggml_reshape_2d(c, ggml_cont(c, ggml_permute(c, cnv, 1, 2, 0, 3)), d, T);
  cnv = ggml_add(c, cnv, e.conv_dw_b);
  cnv = ggml_silu(c, LayerNorm(c, cnv, e.conv_ln_w, e.conv_ln_b));
  cnv = Linear(c, ggml_reshape_2d(c, e.conv_pw2_w, d, d), cnv, e.conv_pw2_b);
  cur = ggml_add(c, cur, cnv);

  // Feed-forward, half step.
  x = LayerNorm(c, cur, e.norm_ff2_w, e.norm_ff2_b);
  x = Linear(c, e.ff2_l2_w, ggml_silu(c, Linear(c, e.ff2_l1_w, x, e.ff2_l1_b)), e.ff2_l2_b);
  cur = ggml_add(c, cur, ggml_scale(c, x, 0.5f));

  return LayerNorm(c, cur, e.norm_out_w, e.norm_out_b);
}

// Runs the encoder on [mel], (n_mels, frames) row-major. Fills [out] with (T, d_model) row-major.
bool Encode(gigaam_context* ctx, const std::vector<float>& mel, int frames, int n_threads,
            gigaam_abort_callback abort, void* abort_data, std::vector<float>& out, int& T) {
  const Hparams& hp = ctx->hp;
  ggml_init_params params = {ctx->graph_meta.size(), ctx->graph_meta.data(), true};
  ggml_context* c = ggml_init(params);
  if (c == nullptr) return false;
  struct ContextGuard {
    ggml_context* c;
    ~ContextGuard() { ggml_free(c); }
  } guard{c};
  ggml_cgraph* graph = ggml_new_graph_custom(c, kGraphSize, false);

  ggml_tensor* mel_in = ggml_new_tensor_2d(c, GGML_TYPE_F32, frames, (int64_t)hp.n_mels);
  ggml_set_input(mel_in);
  ggml_tensor* cur = PreEncode(c, ctx, mel_in);
  T = (int)cur->ne[1];
  if (T <= 0) return false;
  ggml_tensor* pos = ggml_new_tensor_1d(c, GGML_TYPE_I32, T);
  ggml_set_input(pos);
  for (const Layer& layer : ctx->layers) cur = Block(c, hp, layer, cur, pos, T);
  ggml_set_output(cur);
  ggml_build_forward_expand(graph, cur);

  if (!ggml_gallocr_alloc_graph(ctx->alloc, graph)) {
    GIGAAM_LOG("Could not allocate the encoder");
    return false;
  }
  ggml_backend_tensor_set(mel_in, mel.data(), 0, mel.size() * sizeof(float));
  std::vector<int32_t> positions((size_t)T);
  for (int i = 0; i < T; i++) positions[(size_t)i] = i;
  ggml_backend_tensor_set(pos, positions.data(), 0, positions.size() * sizeof(int32_t));

  ggml_backend_cpu_set_n_threads(ctx->backend, n_threads > 0 ? n_threads : 1);
  ggml_backend_cpu_set_abort_callback(ctx->backend, abort, abort_data);
  const ggml_status status = ggml_backend_graph_compute(ctx->backend, graph);
  ggml_backend_cpu_set_abort_callback(ctx->backend, nullptr, nullptr);
  if (status != GGML_STATUS_SUCCESS) return false;

  out.resize((size_t)T * hp.d_model);
  ggml_backend_tensor_get(cur, out.data(), 0, out.size() * sizeof(float));
  return true;
}

// ---- Decoding --------------------------------------------------------------------------------

// y = b + M x, with M row-major (rows, cols).
void GemvBias(const float* M, const float* b, const float* x, int rows, int cols, float* y) {
  for (int i = 0; i < rows; i++) {
    const float* row = M + (size_t)i * cols;
    float s = b[i];
    for (int k = 0; k < cols; k++) s += row[k] * x[k];
    y[i] = s;
  }
}

int Argmax(const std::vector<float>& v) {
  int best = 0;
  for (int i = 1; i < (int)v.size(); i++) {
    if (v[(size_t)i] > v[(size_t)best]) best = i;
  }
  return best;
}

// One step of PyTorch's LSTM, gate order i, f, g, o. [x] is the embedding of the last token, or
// zeros before the first.
void LstmStep(const DecodeWeights& W, const float* x, std::vector<float>& h,
              std::vector<float>& cell, std::vector<float>& gates) {
  const int H = W.H, H4 = 4 * H;
  for (int j = 0; j < H4; j++) {
    const float* ri = W.w_ih.data() + (size_t)j * H;
    const float* rh = W.w_hh.data() + (size_t)j * H;
    float s = W.b_ih[(size_t)j] + W.b_hh[(size_t)j];
    for (int k = 0; k < H; k++) s += ri[k] * x[k] + rh[k] * h[(size_t)k];
    gates[(size_t)j] = s;
  }
  auto sigmoid = [](float v) { return 1.0f / (1.0f + std::exp(-v)); };
  for (int j = 0; j < H; j++) {
    const float i_g = sigmoid(gates[(size_t)j]);
    const float f_g = sigmoid(gates[(size_t)(H + j)]);
    const float g_g = std::tanh(gates[(size_t)(2 * H + j)]);
    const float o_g = sigmoid(gates[(size_t)(3 * H + j)]);
    cell[(size_t)j] = f_g * cell[(size_t)j] + i_g * g_g;
    h[(size_t)j] = o_g * std::tanh(cell[(size_t)j]);
  }
}

// RNNTGreedyDecoding: up to kMaxSymbolsPerStep tokens per encoder frame, until blank.
bool DecodeRnnt(const gigaam_context* ctx, const std::vector<float>& enc, int T,
                gigaam_abort_callback abort, void* abort_data, std::vector<int>& ids) {
  const DecodeWeights& W = ctx->dec;
  const int blank = (int)ctx->hp.blank_id;
  std::vector<float> h((size_t)W.H, 0.0f), cell((size_t)W.H, 0.0f), gates((size_t)4 * W.H);
  std::vector<float> zeros((size_t)W.H, 0.0f);
  LstmStep(W, zeros.data(), h, cell, gates);
  std::vector<float> proj((size_t)W.Jh), mid((size_t)W.Jh), logits((size_t)W.C);
  for (int t = 0; t < T; t++) {
    if (abort != nullptr && abort(abort_data)) return false;
    GemvBias(W.enc_w.data(), W.enc_b.data(), enc.data() + (size_t)t * W.D, W.Jh, W.D, proj.data());
    for (int symbol = 0; symbol < kMaxSymbolsPerStep; symbol++) {
      GemvBias(W.pred_w.data(), W.pred_b.data(), h.data(), W.Jh, W.H, mid.data());
      for (int i = 0; i < W.Jh; i++) {
        const float v = proj[(size_t)i] + mid[(size_t)i];
        mid[(size_t)i] = v > 0.0f ? v : 0.0f;
      }
      GemvBias(W.out_w.data(), W.out_b.data(), mid.data(), W.C, W.Jh, logits.data());
      const int token = Argmax(logits);
      if (token == blank) break;
      ids.push_back(token);
      LstmStep(W, W.embed.data() + (size_t)token * W.H, h, cell, gates);
    }
  }
  return true;
}

// CTCGreedyDecoding: the most likely token of each frame, repeats merged, blanks dropped.
void DecodeCtc(const gigaam_context* ctx, const std::vector<float>& enc, int T,
               std::vector<int>& ids) {
  const DecodeWeights& W = ctx->dec;
  const int blank = (int)ctx->hp.blank_id;
  std::vector<float> logits((size_t)W.C);
  int previous = -1;
  for (int t = 0; t < T; t++) {
    GemvBias(W.ctc_w.data(), W.ctc_b.data(), enc.data() + (size_t)t * W.D, W.C, W.D,
             logits.data());
    const int token = Argmax(logits);
    if (token != blank && token != previous) ids.push_back(token);
    previous = token;
  }
}

std::string Detokenize(const gigaam_context* ctx, const std::vector<int>& ids) {
  std::string text;
  for (int id : ids) {
    if (id < 0 || (size_t)id >= ctx->tokens.size()) continue;
    const std::string& piece = ctx->tokens[(size_t)id];
    if (piece == "<unk>") continue;
    if (!ctx->hp.is_spm) {
      text += piece;
      continue;
    }
    // SentencePiece marks the start of a word with U+2581.
    size_t start = 0;
    for (size_t at; (at = piece.find("\xe2\x96\x81", start)) != std::string::npos; start = at + 3) {
      text.append(piece, start, at - start);
      text += ' ';
    }
    text.append(piece, start, std::string::npos);
  }
  const size_t first = text.find_first_not_of(' ');
  if (first == std::string::npos) return std::string();
  const size_t last = text.find_last_not_of(' ');
  return text.substr(first, last - first + 1);
}

}  // namespace

extern "C" struct gigaam_context* gigaam_init_from_file(const char* path) {
  auto* ctx = new gigaam_context();
  if (!Load(ctx, path)) {
    GIGAAM_LOG("Could not load %s", path);
    gigaam_free(ctx);
    return nullptr;
  }
  ctx->backend = ggml_backend_cpu_init();
  if (ctx->backend != nullptr) ctx->alloc = ggml_gallocr_new(ggml_backend_cpu_buffer_type());
  if (ctx->alloc == nullptr) {
    gigaam_free(ctx);
    return nullptr;
  }
  ctx->graph_meta.resize(ggml_tensor_overhead() * kGraphSize +
                         ggml_graph_overhead_custom(kGraphSize, false));
  return ctx;
}

extern "C" void gigaam_free(struct gigaam_context* ctx) {
  if (ctx == nullptr) return;
  if (ctx->alloc != nullptr) ggml_gallocr_free(ctx->alloc);
  if (ctx->backend != nullptr) ggml_backend_free(ctx->backend);
  if (ctx->weights_buf != nullptr) ggml_backend_buffer_free(ctx->weights_buf);
  if (ctx->weights_ctx != nullptr) ggml_free(ctx->weights_ctx);
  if (ctx->map != nullptr) munmap(ctx->map, ctx->map_size);
  delete ctx;
}

extern "C" char* gigaam_transcribe(struct gigaam_context* ctx, const float* samples, int n_samples,
                                   int n_threads, gigaam_abort_callback abort, void* abort_data) {
  if (ctx == nullptr || samples == nullptr || n_samples <= 0 || n_samples > kMaxSamples) {
    return nullptr;
  }
  int frames = 0;
  const std::vector<float> mel = ComputeMel(ctx, samples, n_samples, frames);
  if (frames <= 0) return strdup("");
  std::vector<float> enc;
  int T = 0;
  if (!Encode(ctx, mel, frames, n_threads, abort, abort_data, enc, T)) return nullptr;
  std::vector<int> ids;
  if (ctx->hp.is_rnnt) {
    if (!DecodeRnnt(ctx, enc, T, abort, abort_data, ids)) return nullptr;
  } else {
    DecodeCtc(ctx, enc, T, ids);
  }
  if (abort != nullptr && abort(abort_data)) return nullptr;
  return strdup(Detokenize(ctx, ids).c_str());
}
