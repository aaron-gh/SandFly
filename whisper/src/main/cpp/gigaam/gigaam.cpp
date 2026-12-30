// GigaAM v3 and v4 speech recognition on ggml, for Dictate.
//
// Adapted from src/gigaam.cpp of CrispASR (https://github.com/CrispStrobe/CrispASR), MIT License,
// in LICENSE beside this file: commit f5f0e210 for v3, and commit fe9de1e0 for v4's Zapformer
// encoder. The encoder graphs and the decoders are CrispASR's. Changed here, so that it builds
// against the ggml of whisper.cpp rather than CrispASR's own ggml and support code:
//   - The weights are mapped from the file rather than copied into memory.
//   - LayerNorm with weight and bias is ggml_norm, ggml_mul and ggml_add, and the conv module's
//     GLU is ggml_sigmoid and ggml_mul, where CrispASR's ggml has single operations for them.
//   - The subsampling convolutions use F32 im2col, as CrispASR's ggml_conv_1d does for F32
//     kernels; the ggml_conv_1d of whisper.cpp's ggml would round the log-mel to F16.
//   - The log-mel uses a precomputed DFT, CPU only, with no GPU backends, debugging or timing.
//   - v4: the frontend's 2-D convolutions also use F32 im2col, attention is never flash
//     attention, and every tensor's shape and type is checked against the GGUF's geometry when
//     the model loads, since a model file can be the user's own.
//
// v3: log-mel (64 bands, 20 ms window, 10 ms hop, no centring, no normalisation), two stride-2
// Conv1d + ReLU, 16 Conformer blocks with rotary attention applied to the block input before the
// Q and K projections (base 5000), then a CTC head or an RNN-T predictor and joint.
//
// v4 (gigaam.encoder_type "zapformer", Russian and English): the same log-mel and heads, with a
// Zapformer encoder: a Conv2d frontend with a ConvNeXt block, then stacks of Zapformer layers,
// the middle one on pairs of frames. See "v4: Zapformer encoder" below.

#include "gigaam.h"

#include <fcntl.h>
#include <sys/mman.h>
#include <sys/stat.h>
#include <unistd.h>

#include <algorithm>
#include <cmath>
#include <cstdint>
#include <cstdio>
#include <cstdlib>
#include <cstring>
#include <string>
#include <utility>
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
// The Zapformer graph has about 130 tensors per layer; with at most kZapMaxLayers layers it stays
// well within this.
constexpr int kZapGraphSize = 16384;
constexpr int kZapMaxLayers = 48;
constexpr int kZapMaxStacks = 8;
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
  // v4: gigaam.encoder_type "zapformer". Its stacks and frontend are in gigaam_context.
  bool zapformer = false;
  float zap_norm_eps = 1e-6f;
};

// ---- v4: Zapformer weights ----

struct ZapFrontend {
  ggml_tensor *conv1_w, *conv1_b;  // (3, 3, 1, c1)
  ggml_tensor *conv2_w, *conv2_b;  // (3, 3, c1, c2)
  ggml_tensor *conv3_w, *conv3_b;  // (3, 3, c2, c3)
  ggml_tensor *dw_w, *dw_b;        // ConvNeXt depthwise (3, 3, 1, c3)
  ggml_tensor *pw1_w, *pw1_b;      // ConvNeXt 1x1 (c3, hidden)
  ggml_tensor *pw2_w, *pw2_b;      // ConvNeXt 1x1 (hidden, c3)
  ggml_tensor *out_w, *out_b;      // (c3 * mel bins, d_model)
};

struct ZapLayer {
  ggml_tensor *ff1_in_w, *ff1_in_b, *ff1_out_w, *ff1_out_b;
  ggml_tensor* attn_norm_w;
  ggml_tensor *qk_w, *qk_b;  // dim -> 2 * heads * qdim
  ggml_tensor *vg_w, *vg_b;  // dim -> 3 * heads * vdim: value, input gate, output gate
  ggml_tensor *attn_out_w, *attn_out_b;
  // The convolution module and FF2, only in stacks with a conv kernel.
  ggml_tensor *conv_in_w, *conv_in_b, *conv_dw_w, *conv_dw_b, *conv_mean_w;
  ggml_tensor *conv_out_w, *conv_out_b;
  ggml_tensor *ff2_in_w, *ff2_in_b, *ff2_out_w, *ff2_out_b;
  ggml_tensor* norm_w;
};

struct ZapStack {
  int ds = 1;  // frames joined into one before the stack
  int dim = 0, n_heads = 0, qdim = 0, vdim = 0, ff_mult = 4, conv_kernel = 0;
  float proj_scale = 1.0f, input_scale = 1.0f;
  std::vector<float> residual_scales;  // one more than the layers
  ggml_tensor* proj_w = nullptr;       // (ds * d_model) -> dim
  ggml_tensor* proj_t_w = nullptr;     // dim -> (ds * d_model)
  std::vector<ZapLayer> layers;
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

  // v4.
  std::vector<int> zap_channels;  // of the frontend's three convolutions
  ZapFrontend zap_pre{};
  std::vector<ZapStack> zap;
  float zap_out_scale = 1.0f, zap_out_eps = 0.0f;  // the final RmsNorm
  // The checkpoint's RoPE table, (qdim / 2, positions); null to compute RoPE.
  ggml_tensor *zap_rope_cos = nullptr, *zap_rope_sin = nullptr;

  // Log-mel: the window centred in n_fft, the filterbank (n_mels, n_freqs), and DFT tables
  // (n_freqs, n_fft).
  std::vector<float> window, fb, dft_cos, dft_sin;

  ggml_backend_t backend = nullptr;
  ggml_gallocr_t alloc = nullptr;
  int graph_size = kGraphSize;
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

// The 32-bit integers of the array [key], or none when it is missing, of another type or longer
// than [max].
std::vector<int64_t> KvInts(const gguf_context* g, const char* key, size_t max) {
  std::vector<int64_t> out;
  const int64_t k = gguf_find_key(g, key);
  if (k < 0 || gguf_get_kv_type(g, k) != GGUF_TYPE_ARRAY) return out;
  const size_t n = gguf_get_arr_n(g, k);
  if (n > max) return out;
  const enum gguf_type type = gguf_get_arr_type(g, k);
  const void* data = gguf_get_arr_data(g, k);
  if (data == nullptr) return out;
  for (size_t i = 0; i < n; i++) {
    if (type == GGUF_TYPE_INT32) {
      out.push_back(static_cast<const int32_t*>(data)[i]);
    } else if (type == GGUF_TYPE_UINT32) {
      out.push_back(static_cast<const uint32_t*>(data)[i]);
    } else {
      return {};
    }
  }
  return out;
}

// The 32-bit floats of the array [key], or none when it is missing, of another type or longer
// than [max].
std::vector<float> KvFloats(const gguf_context* g, const char* key, size_t max) {
  const int64_t k = gguf_find_key(g, key);
  if (k < 0 || gguf_get_kv_type(g, k) != GGUF_TYPE_ARRAY ||
      gguf_get_arr_type(g, k) != GGUF_TYPE_FLOAT32 || gguf_get_arr_n(g, k) > max) {
    return {};
  }
  const auto* data = static_cast<const float*>(gguf_get_arr_data(g, k));
  if (data == nullptr) return {};
  return std::vector<float>(data, data + gguf_get_arr_n(g, k));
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

// What a v4 tensor is used as, which sets the types it can have: vectors, added or multiplied
// element by element, and convolution kernels are F32; matrices, multiplied with ggml_mul_mat, are
// F32, F16, BF16 or quantized.
enum class Use { kVector, kKernel, kMatrix };

// The v4 tensor [name], exactly (ne0, ne1, ne2, ne3) and of a type for [use]; null, logged, when
// it is missing or isn't. The graph's operations assert on their shapes, which come from the file.
ggml_tensor* Shaped(gigaam_context* ctx, const std::string& name, Use use, int64_t ne0,
                    int64_t ne1 = 1, int64_t ne2 = 1, int64_t ne3 = 1) {
  ggml_tensor* t = ggml_get_tensor(ctx->weights_ctx, name.c_str());
  if (t == nullptr) {
    GIGAAM_LOG("Missing tensor %s", name.c_str());
    return nullptr;
  }
  if (t->ne[0] != ne0 || t->ne[1] != ne1 || t->ne[2] != ne2 || t->ne[3] != ne3) {
    GIGAAM_LOG("Tensor %s has the wrong shape", name.c_str());
    return nullptr;
  }
  const ggml_type type = t->type;
  const bool matrix = type == GGML_TYPE_F32 || type == GGML_TYPE_F16 || type == GGML_TYPE_BF16 ||
                      ggml_is_quantized(type);
  if (use == Use::kMatrix ? !matrix : type != GGML_TYPE_F32) {
    GIGAAM_LOG("Tensor %s has the wrong type", name.c_str());
    return nullptr;
  }
  return t;
}

// The values of the F32 vector [t], or none when one isn't finite.
std::vector<float> FiniteValues(const ggml_tensor* t) {
  std::vector<float> values = ToF32(t);
  for (float v : values) {
    if (!std::isfinite(v)) return {};
  }
  return values;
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
  // v4's frontend is loaded with its encoder.
  if (hp.zapformer) return true;
  const int64_t d = hp.d_model, K = hp.subs_kernel;
  ctx->pre0_w = Tensor(ctx, "encoder.pre.conv.0.weight", K * n_mels * d, K);
  ctx->pre0_b = Tensor(ctx, "encoder.pre.conv.0.bias", d, d);
  ctx->pre1_w = Tensor(ctx, "encoder.pre.conv.2.weight", K * d * d, K);
  ctx->pre1_b = Tensor(ctx, "encoder.pre.conv.2.bias", d, d);
  return ctx->pre0_w && ctx->pre0_b && ctx->pre1_w && ctx->pre1_b &&
         ctx->pre0_w->ne[1] == n_mels && ctx->pre1_w->ne[1] == d;
}

// The mel bins left by v4's frontend: the first convolution keeps them, padded by one on each
// side; the other two, 3 wide with stride 2 and no padding, halve them.
int64_t ZapBins(int64_t n_mels) {
  const int64_t second = (n_mels - 3) / 2 + 1;
  return (second - 3) / 2 + 1;
}

// v4's per-stack geometry from the GGUF, one value per stack in every array, and the frontend's
// channels. Limits keep the graph, which is built from them, within kZapGraphSize and sane sizes.
bool ReadZapGeometry(gigaam_context* ctx, const gguf_context* g) {
  Hparams& hp = ctx->hp;
  const size_t m = kZapMaxStacks;
  const std::vector<int64_t> ds = KvInts(g, "gigaam.zap.downsampling", m);
  const std::vector<int64_t> dim = KvInts(g, "gigaam.zap.dim", m);
  const std::vector<int64_t> layers = KvInts(g, "gigaam.zap.n_layers", m);
  const std::vector<int64_t> heads = KvInts(g, "gigaam.zap.n_heads", m);
  const std::vector<int64_t> qdim = KvInts(g, "gigaam.zap.query_head_dim", m);
  const std::vector<int64_t> vdim = KvInts(g, "gigaam.zap.value_head_dim", m);
  const std::vector<int64_t> ff = KvInts(g, "gigaam.zap.ff_multiple", m);
  const std::vector<int64_t> kernel = KvInts(g, "gigaam.zap.conv_kernel", m);
  const std::vector<float> proj_scale = KvFloats(g, "gigaam.zap.proj_scale", m);
  const std::vector<int64_t> channels = KvInts(g, "gigaam.zap.frontend_channels", 3);
  hp.zap_norm_eps = KvF32(g, "gigaam.zap.norm_eps", hp.zap_norm_eps);

  const size_t n = ds.size();
  if (n == 0 || dim.size() != n || layers.size() != n || heads.size() != n || qdim.size() != n ||
      vdim.size() != n || ff.size() != n || kernel.size() != n || proj_scale.size() != n ||
      channels.size() != 3) {
    GIGAAM_LOG("Incomplete Zapformer geometry");
    return false;
  }
  bool sane = std::isfinite(hp.zap_norm_eps) && hp.zap_norm_eps >= 0.0f && hp.zap_norm_eps < 1.0f &&
              std::isfinite(hp.rope_base) && hp.rope_base > 1.0f && hp.n_mels >= 7;
  for (int64_t c : channels) sane = sane && c > 0 && c <= 1024;
  int64_t max_ds = 1, total_layers = 0;
  for (size_t s = 0; s < n; s++) {
    sane = sane && ds[s] >= 1 && ds[s] <= 8 && dim[s] > 0 && dim[s] <= 4096 && layers[s] >= 1 &&
           heads[s] > 0 && heads[s] <= 64 && qdim[s] >= 2 && qdim[s] <= 256 && qdim[s] % 2 == 0 &&
           vdim[s] > 0 && vdim[s] <= 256 && ff[s] > 0 && ff[s] <= 16 && kernel[s] >= 0 &&
           kernel[s] <= 63 && (kernel[s] == 0 || kernel[s] % 2 == 1) &&
           std::isfinite(proj_scale[s]) && qdim[s] == qdim[0];
    if (ds[s] > max_ds) max_ds = ds[s];
    total_layers += layers[s];
  }
  // The frames are padded to a multiple of the largest ds, which every stack's ds has to divide.
  for (size_t s = 0; s < n && sane; s++) sane = max_ds % ds[s] == 0;
  if (!sane || total_layers > kZapMaxLayers) {
    GIGAAM_LOG("Unexpected Zapformer geometry");
    return false;
  }
  ctx->zap_channels.assign(channels.begin(), channels.end());
  ctx->zap.resize(n);
  for (size_t s = 0; s < n; s++) {
    ZapStack& st = ctx->zap[s];
    st.ds = (int)ds[s];
    st.dim = (int)dim[s];
    st.n_heads = (int)heads[s];
    st.qdim = (int)qdim[s];
    st.vdim = (int)vdim[s];
    st.ff_mult = (int)ff[s];
    st.conv_kernel = (int)kernel[s];
    st.proj_scale = proj_scale[s];
    st.layers.assign((size_t)layers[s], ZapLayer{});
  }
  return true;
}

// v4's frontend, stacks, RoPE table and final norm, each tensor of the shape the geometry gives.
bool LoadZapformer(gigaam_context* ctx) {
  const Hparams& hp = ctx->hp;
  const int64_t D = hp.d_model;
  const int64_t c1 = ctx->zap_channels[0], c2 = ctx->zap_channels[1], c3 = ctx->zap_channels[2];
  const int64_t bins = ZapBins(hp.n_mels);
  ZapFrontend& f = ctx->zap_pre;
  const std::string pre = "encoder.pre.";
  f.conv1_w = Shaped(ctx, pre + "conv1.weight", Use::kKernel, 3, 3, 1, c1);
  f.conv1_b = Shaped(ctx, pre + "conv1.bias", Use::kVector, c1);
  f.conv2_w = Shaped(ctx, pre + "conv2.weight", Use::kKernel, 3, 3, c1, c2);
  f.conv2_b = Shaped(ctx, pre + "conv2.bias", Use::kVector, c2);
  f.conv3_w = Shaped(ctx, pre + "conv3.weight", Use::kKernel, 3, 3, c2, c3);
  f.conv3_b = Shaped(ctx, pre + "conv3.bias", Use::kVector, c3);
  f.dw_w = Shaped(ctx, pre + "convnext.dw.weight", Use::kKernel, 3, 3, 1, c3);
  f.dw_b = Shaped(ctx, pre + "convnext.dw.bias", Use::kVector, c3);
  const ggml_tensor* pw1 = ggml_get_tensor(ctx->weights_ctx, (pre + "convnext.pw1.weight").c_str());
  const int64_t hidden = pw1 != nullptr ? pw1->ne[1] : 0;
  if (hidden <= 0 || hidden > 16384) {
    GIGAAM_LOG("Unexpected ConvNeXt width");
    return false;
  }
  f.pw1_w = Shaped(ctx, pre + "convnext.pw1.weight", Use::kMatrix, c3, hidden);
  f.pw1_b = Shaped(ctx, pre + "convnext.pw1.bias", Use::kVector, hidden);
  f.pw2_w = Shaped(ctx, pre + "convnext.pw2.weight", Use::kMatrix, hidden, c3);
  f.pw2_b = Shaped(ctx, pre + "convnext.pw2.bias", Use::kVector, c3);
  f.out_w = Shaped(ctx, pre + "out.weight", Use::kMatrix, c3 * bins, D);
  f.out_b = Shaped(ctx, pre + "out.bias", Use::kVector, D);
  bool ok = f.conv1_w && f.conv1_b && f.conv2_w && f.conv2_b && f.conv3_w && f.conv3_b && f.dw_w &&
            f.dw_b && f.pw1_w && f.pw1_b && f.pw2_w && f.pw2_b && f.out_w && f.out_b;

  char name[160];
  for (size_t s = 0; s < ctx->zap.size() && ok; s++) {
    ZapStack& st = ctx->zap[s];
    const int64_t dim = st.dim, ffd = (int64_t)st.ff_mult * dim;
    const int64_t hq = (int64_t)st.n_heads * st.qdim, hv = (int64_t)st.n_heads * st.vdim;
    auto stack = [&](const char* suffix, Use use, int64_t ne0, int64_t ne1 = 1) {
      std::snprintf(name, sizeof(name), "encoder.stacks.%zu.%s", s, suffix);
      ggml_tensor* t = Shaped(ctx, name, use, ne0, ne1);
      if (t == nullptr) ok = false;
      return t;
    };
    st.proj_w = stack("proj.weight", Use::kMatrix, st.ds * D, dim);
    st.proj_t_w = stack("proj_t.weight", Use::kMatrix, dim, st.ds * D);
    const ggml_tensor* input_scale = stack("input_scale", Use::kVector, 1);
    const ggml_tensor* residual = stack("residual_scales", Use::kVector, (int64_t)st.layers.size() + 1);
    if (!ok) break;
    const std::vector<float> scale = FiniteValues(input_scale);
    st.residual_scales = FiniteValues(residual);
    if (scale.size() != 1 || st.residual_scales.size() != st.layers.size() + 1) {
      GIGAAM_LOG("Stack %zu has unusable scales", s);
      return false;
    }
    st.input_scale = scale[0];

    for (size_t i = 0; i < st.layers.size() && ok; i++) {
      ZapLayer& L = st.layers[i];
      auto get = [&](const char* suffix, Use use, int64_t ne0, int64_t ne1 = 1) {
        std::snprintf(name, sizeof(name), "encoder.stacks.%zu.layers.%zu.%s", s, i, suffix);
        ggml_tensor* t = Shaped(ctx, name, use, ne0, ne1);
        if (t == nullptr) ok = false;
        return t;
      };
      L.ff1_in_w = get("ff1.in.weight", Use::kMatrix, dim, ffd);
      L.ff1_in_b = get("ff1.in.bias", Use::kVector, ffd);
      L.ff1_out_w = get("ff1.out.weight", Use::kMatrix, ffd, dim);
      L.ff1_out_b = get("ff1.out.bias", Use::kVector, dim);
      L.attn_norm_w = get("attn.norm.weight", Use::kVector, dim);
      L.qk_w = get("attn.qk.weight", Use::kMatrix, dim, 2 * hq);
      L.qk_b = get("attn.qk.bias", Use::kVector, 2 * hq);
      L.vg_w = get("attn.vg.weight", Use::kMatrix, dim, 3 * hv);
      L.vg_b = get("attn.vg.bias", Use::kVector, 3 * hv);
      L.attn_out_w = get("attn.out.weight", Use::kMatrix, hv, dim);
      L.attn_out_b = get("attn.out.bias", Use::kVector, dim);
      L.norm_w = get("norm.weight", Use::kVector, dim);
      if (st.conv_kernel > 0) {
        L.conv_in_w = get("conv.in.weight", Use::kMatrix, dim, 2 * dim);
        L.conv_in_b = get("conv.in.bias", Use::kVector, 2 * dim);
        L.conv_dw_w = get("conv.dw.weight", Use::kKernel, st.conv_kernel, dim);
        L.conv_dw_b = get("conv.dw.bias", Use::kVector, dim);
        L.conv_mean_w = get("conv.mean.weight", Use::kVector, dim);
        L.conv_out_w = get("conv.out.weight", Use::kMatrix, dim, dim);
        L.conv_out_b = get("conv.out.bias", Use::kVector, dim);
        L.ff2_in_w = get("ff2.in.weight", Use::kMatrix, dim, ffd);
        L.ff2_in_b = get("ff2.in.bias", Use::kVector, ffd);
        L.ff2_out_w = get("ff2.out.weight", Use::kMatrix, ffd, dim);
        L.ff2_out_b = get("ff2.out.bias", Use::kVector, dim);
      }
    }
  }
  if (!ok) return false;

  // The RoPE table is optional; one that is there has to fit the queries.
  ggml_tensor* cos = ggml_get_tensor(ctx->weights_ctx, "encoder.rope.cos");
  ggml_tensor* sin = ggml_get_tensor(ctx->weights_ctx, "encoder.rope.sin");
  if (cos != nullptr && sin != nullptr) {
    const bool fits = (cos->type == GGML_TYPE_F16 || cos->type == GGML_TYPE_F32) &&
                      sin->type == cos->type && cos->ne[0] * 2 == ctx->zap[0].qdim &&
                      cos->ne[1] > 0 && cos->ne[2] == 1 && cos->ne[3] == 1 &&
                      sin->ne[0] == cos->ne[0] && sin->ne[1] == cos->ne[1] && sin->ne[2] == 1 &&
                      sin->ne[3] == 1;
    if (!fits) {
      GIGAAM_LOG("RoPE table has the wrong shape");
      return false;
    }
    ctx->zap_rope_cos = cos;
    ctx->zap_rope_sin = sin;
  }

  // The final RmsNorm, without a weight: x * scale / sqrt(mean(x^2) + eps^2).
  const ggml_tensor* scale_t = Shaped(ctx, "encoder.out_norm.scale", Use::kVector, 1);
  const ggml_tensor* eps_t = Shaped(ctx, "encoder.out_norm.eps", Use::kVector, 1);
  if (scale_t == nullptr || eps_t == nullptr) return false;
  const std::vector<float> scale = FiniteValues(scale_t), eps = FiniteValues(eps_t);
  if (scale.size() != 1 || eps.size() != 1 || std::fabs(eps[0]) >= 1.0f) {
    GIGAAM_LOG("Unusable final norm");
    return false;
  }
  ctx->zap_out_scale = scale[0];
  ctx->zap_out_eps = eps[0];
  return true;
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
  // v3 files have no encoder type.
  const std::string encoder = KvStr(g, "gigaam.encoder_type", "conformer");
  hp.zapformer = encoder == "zapformer";
  if (!hp.zapformer && encoder != "conformer") {
    GIGAAM_LOG("Unknown GigaAM encoder %s", encoder.c_str());
    return false;
  }

  const bool common = hp.sample_rate == kSampleRate && hp.n_mels > 0 && hp.n_mels <= 512 &&
                      hp.n_fft > 0 && hp.n_fft <= 4096 && hp.win_length > 0 &&
                      hp.win_length <= hp.n_fft && hp.hop_length > 0 && hp.d_model > 0 &&
                      hp.d_model <= 4096 && hp.num_classes > 1 && hp.num_classes <= 65536 &&
                      hp.blank_id < hp.num_classes && hp.pred_hidden > 0 &&
                      hp.pred_hidden <= 4096 && hp.joint_hidden > 0 && hp.joint_hidden <= 4096;
  const bool conformer = hp.n_layers > 0 && hp.n_layers <= 64 && hp.n_heads > 0 &&
                         hp.n_heads * hp.head_dim == hp.d_model && hp.head_dim % 2 == 0 &&
                         hp.ff_dim > 0 && hp.ff_dim <= 16384 && hp.subs_kernel % 2 == 1 &&
                         hp.subs_kernel <= 31 && hp.conv_kernel % 2 == 1 && hp.conv_kernel <= 63;
  const bool sane = common && (hp.zapformer ? ReadZapGeometry(ctx, g) : conformer);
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

  return MapWeights(ctx, path, g) && LoadFrontEnd(ctx) &&
         (hp.zapformer ? LoadZapformer(ctx) : LoadLayers(ctx)) && LoadDecoder(ctx);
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

// ---- v4: Zapformer encoder -----------------------------------------------------------------
//
// ZapformerEncoder.forward with chunk_size=-1 (offline, full context), from modeling_gigaam.py of
// ai-sage/GigaAM-v4, as CrispASR builds it. With batch 1 and full context the attention mask is
// all ones, so the only masking left is the padding frame added when the frame count is odd.
//
// frontend  the log-mel is an image: time is the height, mel the width, ggml layout
//           [W=mel, H=time, C]. Causal padding is (mel ±1, time 2 on the left); conv2 and conv3
//           have stride 2 and time padding 1, so each halves the frames as (L + 1) / 2. The
//           flatten before `out` is channel-major: feature c * bins + f.
// stacks    a stack with downsampling ds joins ds neighbouring frames along the features, a
//           reshape of the (d_model, T) tensor. Each stack:
//             x = proj(in) * s; bypass = r0 * x; x = input_scale * x
//             per layer: x = layer(x); bypass += r[i+1] * x
//             out = in + proj^T(bypass) * s
// layer       x = x0 + FF1(x0)
//             q, k = qk(RMSNorm(x0)), with RoPE on interleaved pairs, from the F16 table when the
//             file has it; v, g_in, g_out = vg(x)
//             x += out(attn(q, k, v * σ(g_in)) * σ(g_out))
//           stacks with a conv kernel only:
//             u, gate = in(x); u *= valid
//             x += out(SiLU((dwconv(u) + mean_t(u) * w_mean) * σ(gate)))
//             x += FF2(x)
//           out = RMSNorm(x0 + 0.25 * (x - x0))
// padding   the frames are padded to a multiple of the largest ds with zero frames, which are not
//           attention keys, are left out of the conv mean, are zeroed before a downsampling stack,
//           and are dropped at the end.

// Conv2d of [x] (W, H, C_in, 1) with the F32 [kernel] (KW, KH, C_in, C_out), with F32 im2col:
// ggml_conv_2d of whisper.cpp's ggml would round the input to F16. Returns (W_out, H_out, C_out, 1).
ggml_tensor* Conv2d(ggml_context* c, ggml_tensor* kernel, ggml_tensor* x, int s0, int s1, int p0,
                    int p1) {
  ggml_tensor* col = ggml_im2col(c, kernel, x, s0, s1, p0, p1, 1, 1, true, GGML_TYPE_F32);
  ggml_tensor* out = ggml_mul_mat(
      c, ggml_reshape_2d(c, col, col->ne[0], col->ne[1] * col->ne[2] * col->ne[3]),
      ggml_reshape_2d(c, kernel, kernel->ne[0] * kernel->ne[1] * kernel->ne[2], kernel->ne[3]));
  return ggml_reshape_4d(c, out, col->ne[1], col->ne[2], kernel->ne[3], 1);
}

// Bias (C) added to each channel of a (W, H, C, 1) convolution output.
ggml_tensor* ConvBias(ggml_context* c, ggml_tensor* x, ggml_tensor* b) {
  return ggml_add(c, x, ggml_reshape_4d(c, b, 1, 1, b->ne[0], 1));
}

// Features [start, start + count) of a (features, T) tensor, contiguous.
ggml_tensor* Rows(ggml_context* c, ggml_tensor* x, int64_t start, int64_t count) {
  return ggml_cont(c, ggml_view_2d(c, x, count, x->ne[1], x->nb[1], (size_t)start * x->nb[0]));
}

ggml_tensor* ZapFeedForward(ggml_context* c, ggml_tensor* x, ggml_tensor* in_w, ggml_tensor* in_b,
                            ggml_tensor* out_w, ggml_tensor* out_b) {
  return Linear(c, out_w, ggml_silu(c, Linear(c, in_w, x, in_b)), out_b);
}

// The frontend and its output projection. [mel] is (T_mel, n_mels); returns (d_model, T).
ggml_tensor* ZapFrontEnd(ggml_context* c, const gigaam_context* ctx, ggml_tensor* mel) {
  const ZapFrontend& f = ctx->zap_pre;
  const int64_t n_mels = ctx->hp.n_mels, T_mel = mel->ne[0];
  ggml_tensor* x = ggml_cont(c, ggml_transpose(c, mel));  // (n_mels, T): mel is the width
  x = ggml_reshape_4d(c, x, n_mels, T_mel, 1, 1);
  x = ggml_pad_ext(c, x, 1, 1, 2, 0, 0, 0, 0, 0);  // mel ±1, two causal frames on the left
  x = ggml_silu(c, ConvBias(c, Conv2d(c, f.conv1_w, x, 1, 1, 0, 0), f.conv1_b));
  x = ggml_silu(c, ConvBias(c, Conv2d(c, f.conv2_w, x, 2, 2, 0, 1), f.conv2_b));
  x = ggml_silu(c, ConvBias(c, Conv2d(c, f.conv3_w, x, 2, 2, 0, 1), f.conv3_b));
  const int64_t bins = x->ne[0], T = x->ne[1], C = x->ne[2];  // [bins, T, C]

  // ConvNeXt: causal depthwise 3x3, then two 1x1 convolutions as products over the channels.
  ggml_tensor* y = ggml_pad_ext(c, x, 1, 1, 2, 0, 0, 0, 0, 0);
  y = ConvBias(c, ggml_conv_2d_dw_direct(c, f.dw_w, y, 1, 1, 0, 0, 1, 1), f.dw_b);
  y = ggml_cont(c, ggml_permute(c, y, 1, 2, 0, 3));  // [bins, T, C] -> [C, bins, T]
  y = ggml_reshape_2d(c, y, C, bins * T);
  y = ggml_silu(c, Linear(c, f.pw1_w, y, f.pw1_b));
  y = Linear(c, f.pw2_w, y, f.pw2_b);
  y = ggml_reshape_3d(c, y, C, bins, T);
  x = ggml_add(c, ggml_cont(c, ggml_permute(c, x, 1, 2, 0, 3)), y);  // [C, bins, T]

  // x.transpose(1, 2).flatten(2): feature c * bins + f.
  x = ggml_cont(c, ggml_permute(c, x, 1, 0, 2, 3));  // [bins, C, T]
  x = ggml_reshape_2d(c, x, bins * C, T);
  return Linear(c, f.out_w, x, f.out_b);
}

// The rotation of one stack: the table rows of its positions, or RoPE computed from [pos].
struct ZapRope {
  ggml_tensor* pos = nullptr;  // I32 (n)
  ggml_tensor* cos = nullptr;  // (qdim / 2, n), or null
  ggml_tensor* sin = nullptr;
  float base = 10000.0f;
};

// Rotates the interleaved pairs (x[2i], x[2i+1]) of [x], (qd, H, n), by the table's cos and sin,
// which modeling_gigaam.py keeps rounded to F16.
ggml_tensor* ZapRotate(ggml_context* c, ggml_tensor* x, const ZapRope& r) {
  if (r.cos == nullptr) {
    return ggml_rope_ext(c, x, r.pos, nullptr, (int)x->ne[0], GGML_ROPE_TYPE_NORMAL, 0, r.base,
                         1.0f, 0.0f, 1.0f, 0.0f, 0.0f);
  }
  const int64_t half = x->ne[0] / 2, H = x->ne[1], n = x->ne[2];
  ggml_tensor* xp = ggml_reshape_4d(c, x, 2, half, H, n);
  ggml_tensor* x0 =
      ggml_cont(c, ggml_view_4d(c, xp, 1, half, H, n, xp->nb[1], xp->nb[2], xp->nb[3], 0));
  ggml_tensor* x1 = ggml_cont(
      c, ggml_view_4d(c, xp, 1, half, H, n, xp->nb[1], xp->nb[2], xp->nb[3], xp->nb[0]));
  x0 = ggml_reshape_3d(c, x0, half, H, n);
  x1 = ggml_reshape_3d(c, x1, half, H, n);
  ggml_tensor* cs = ggml_reshape_3d(c, r.cos, half, 1, n);
  ggml_tensor* sn = ggml_reshape_3d(c, r.sin, half, 1, n);
  ggml_tensor* y0 = ggml_sub(c, ggml_mul(c, x0, cs), ggml_mul(c, x1, sn));
  ggml_tensor* y1 = ggml_add(c, ggml_mul(c, x0, sn), ggml_mul(c, x1, cs));
  ggml_tensor* y = ggml_concat(c, ggml_reshape_4d(c, y0, 1, half, H, n),
                               ggml_reshape_4d(c, y1, 1, half, H, n), 0);
  return ggml_reshape_3d(c, y, 2 * half, H, n);
}

// One Zapformer layer on [x0], (dim, n). The first [n_keys] frames are attention keys; [valid],
// (1, n), zeroes the padded frames in the conv module, or is null when there are none.
ggml_tensor* ZapLayerGraph(ggml_context* c, ggml_tensor* x0, const ZapLayer& L, const ZapStack& st,
                           const ZapRope& rope, ggml_tensor* valid, int n_keys, float eps) {
  const int64_t n = x0->ne[1];
  const int64_t H = st.n_heads, qd = st.qdim, vd = st.vdim, hv = H * vd;

  ggml_tensor* x =
      ggml_add(c, x0, ZapFeedForward(c, x0, L.ff1_in_w, L.ff1_in_b, L.ff1_out_w, L.ff1_out_b));

  // Gated attention: queries and keys from the layer input, values and gates from FF1's output.
  ggml_tensor* qk = Linear(c, L.qk_w, ggml_mul(c, ggml_rms_norm(c, x0, eps), L.attn_norm_w), L.qk_b);
  ggml_tensor* q = ggml_reshape_3d(c, Rows(c, qk, 0, H * qd), qd, H, n);
  ggml_tensor* k = ggml_reshape_3d(c, Rows(c, qk, H * qd, H * qd), qd, H, n);
  q = ZapRotate(c, q, rope);
  k = ZapRotate(c, k, rope);
  ggml_tensor* vg = Linear(c, L.vg_w, x, L.vg_b);
  ggml_tensor* v = ggml_mul(c, Rows(c, vg, 0, hv), ggml_sigmoid(c, Rows(c, vg, hv, hv)));
  ggml_tensor* gate_out = ggml_sigmoid(c, Rows(c, vg, 2 * hv, hv));
  v = ggml_reshape_3d(c, v, vd, H, n);
  if (n_keys < n) {  // padded frames are not keys
    k = ggml_view_3d(c, k, qd, H, n_keys, k->nb[1], k->nb[2], 0);
    v = ggml_view_3d(c, v, vd, H, n_keys, v->nb[1], v->nb[2], 0);
  }
  ggml_tensor* q3 = ggml_permute(c, q, 0, 2, 1, 3);                          // (qd, n, H)
  ggml_tensor* k3 = ggml_permute(c, k, 0, 2, 1, 3);                          // (qd, n_keys, H)
  ggml_tensor* scores = ggml_mul_mat(c, ggml_cont(c, k3), ggml_cont(c, q3));  // (n_keys, n, H)
  scores = ggml_soft_max_ext(c, scores, nullptr, 1.0f / std::sqrt((float)qd), 0.0f);
  ggml_tensor* v3 = ggml_cont(c, ggml_permute(c, v, 1, 2, 0, 3));  // (n_keys, vd, H)
  ggml_tensor* attn = ggml_mul_mat(c, v3, scores);                // (vd, n, H)
  attn = ggml_reshape_2d(c, ggml_cont(c, ggml_permute(c, attn, 0, 2, 1, 3)), hv, n);
  x = ggml_add(c, x, Linear(c, L.attn_out_w, ggml_mul(c, attn, gate_out), L.attn_out_b));

  if (st.conv_kernel > 0) {
    // Convolution module.
    const int64_t d = x->ne[0];
    const int K = st.conv_kernel;
    ggml_tensor* ug = Linear(c, L.conv_in_w, x, L.conv_in_b);
    ggml_tensor* u = Rows(c, ug, 0, d);
    ggml_tensor* gate = ggml_sigmoid(c, Rows(c, ug, d, d));
    if (valid != nullptr) u = ggml_mul(c, u, valid);
    ggml_tensor* ut = ggml_cont(c, ggml_transpose(c, u));  // (n, d)
    ggml_tensor* mean = ggml_reshape_2d(c, ggml_sum_rows(c, ut), d, 1);
    mean = ggml_mul(c, ggml_scale(c, mean, 1.0f / (float)n_keys), L.conv_mean_w);
    // Depthwise Conv1d(k=K, padding=(K-1)/2), as in v3's conv module.
    ggml_tensor* dw = ggml_reshape_4d(c, L.conv_dw_w, K, 1, 1, d);
    ggml_tensor* y = ggml_reshape_4d(c, ut, n, 1, d, 1);
    y = ggml_conv_2d_dw_direct(c, dw, y, 1, 1, (K - 1) / 2, 0, 1, 1);
    y = ggml_reshape_2d(c, ggml_cont(c, ggml_permute(c, y, 1, 2, 0, 3)), d, n);
    y = ggml_add(c, ggml_add(c, y, L.conv_dw_b), mean);
    y = ggml_silu(c, ggml_mul(c, y, gate));
    x = ggml_add(c, x, Linear(c, L.conv_out_w, y, L.conv_out_b));
    x = ggml_add(c, x, ZapFeedForward(c, x, L.ff2_in_w, L.ff2_in_b, L.ff2_out_w, L.ff2_out_b));
  }

  // norm(residual + 0.25 * (x - residual))
  x = ggml_add(c, x0, ggml_scale(c, ggml_sub(c, x, x0), 0.25f));
  return ggml_mul(c, ggml_rms_norm(c, x, eps), L.norm_w);
}

// The inputs of the Zapformer graph that Encode fills in.
struct ZapInputs {
  int T = 0;                    // encoder frames, before padding
  ggml_tensor* pos = nullptr;   // I32 (T_pad): 0 to T_pad - 1
  ggml_tensor* valid = nullptr;  // (1, T_pad): 1 for the T frames; null without padding
  // (1, T_pad / ds) of a downsampling stack whose frames include padding: 1 where j * ds < T.
  std::vector<std::pair<ggml_tensor*, int>> stack_valid;
};

// The Zapformer encoder on [mel], (T_mel, n_mels). Returns (d_model, T_pad), whose first T frames
// are the real ones.
ggml_tensor* Zapformer(ggml_context* c, const gigaam_context* ctx, ggml_tensor* mel, ZapInputs& in) {
  const Hparams& hp = ctx->hp;
  ggml_tensor* x = ZapFrontEnd(c, ctx, mel);
  const int T = (int)x->ne[1];
  in.T = T;
  int max_ds = 1;
  for (const ZapStack& st : ctx->zap) max_ds = std::max(max_ds, st.ds);
  const int T_pad = (T + max_ds - 1) / max_ds * max_ds;
  const int64_t embed = x->ne[0];
  if (T_pad > T) {
    x = ggml_pad(c, x, 0, T_pad - T, 0, 0);
    in.valid = ggml_new_tensor_2d(c, GGML_TYPE_F32, 1, T_pad);
    ggml_set_input(in.valid);
  }
  in.pos = ggml_new_tensor_1d(c, GGML_TYPE_I32, T_pad);
  ggml_set_input(in.pos);

  for (const ZapStack& st : ctx->zap) {
    const int n = T_pad / st.ds;
    const int n_keys = (T + st.ds - 1) / st.ds;
    if (st.ds > 1 && in.valid != nullptr) x = ggml_mul(c, x, in.valid);
    ggml_tensor* input = ggml_reshape_2d(c, ggml_cont(c, x), embed * st.ds, n);

    ggml_tensor* stack_valid = nullptr;
    if (n_keys < n) {
      if (st.ds == 1) {
        stack_valid = in.valid;
      } else {
        stack_valid = ggml_new_tensor_2d(c, GGML_TYPE_F32, 1, n);
        ggml_set_input(stack_valid);
        in.stack_valid.emplace_back(stack_valid, st.ds);
      }
    }
    ZapRope rope;
    rope.pos = ggml_view_1d(c, in.pos, n, 0);
    rope.base = hp.rope_base;
    if (ctx->zap_rope_cos != nullptr && n <= ctx->zap_rope_cos->ne[1]) {
      rope.cos = ggml_get_rows(c, ctx->zap_rope_cos, rope.pos);
      rope.sin = ggml_get_rows(c, ctx->zap_rope_sin, rope.pos);
    }

    ggml_tensor* h = ggml_scale(c, ggml_mul_mat(c, st.proj_w, input), st.proj_scale);
    ggml_tensor* bypass = ggml_scale(c, h, st.residual_scales[0]);
    ggml_tensor* cur = ggml_scale(c, h, st.input_scale);
    for (size_t i = 0; i < st.layers.size(); i++) {
      cur = ZapLayerGraph(c, cur, st.layers[i], st, rope, stack_valid, n_keys, hp.zap_norm_eps);
      bypass = ggml_add(c, bypass, ggml_scale(c, cur, st.residual_scales[i + 1]));
    }
    x = ggml_add(c, input, ggml_scale(c, ggml_mul_mat(c, st.proj_t_w, bypass), st.proj_scale));
    x = ggml_reshape_2d(c, x, embed, T_pad);
  }
  return ggml_scale(c, ggml_rms_norm(c, x, ctx->zap_out_eps * ctx->zap_out_eps),
                    ctx->zap_out_scale);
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
  ggml_cgraph* graph = ggml_new_graph_custom(c, ctx->graph_size, false);

  ggml_tensor* mel_in = ggml_new_tensor_2d(c, GGML_TYPE_F32, frames, (int64_t)hp.n_mels);
  ggml_set_input(mel_in);
  ggml_tensor* cur = nullptr;
  ggml_tensor* pos = nullptr;
  ZapInputs zap;
  if (hp.zapformer) {
    cur = Zapformer(c, ctx, mel_in, zap);
    T = zap.T;
    pos = zap.pos;
    if (T <= 0) return false;
  } else {
    cur = PreEncode(c, ctx, mel_in);
    T = (int)cur->ne[1];
    if (T <= 0) return false;
    pos = ggml_new_tensor_1d(c, GGML_TYPE_I32, T);
    ggml_set_input(pos);
    for (const Layer& layer : ctx->layers) cur = Block(c, hp, layer, cur, pos, T);
  }
  ggml_set_output(cur);
  ggml_build_forward_expand(graph, cur);

  if (!ggml_gallocr_alloc_graph(ctx->alloc, graph)) {
    GIGAAM_LOG("Could not allocate the encoder");
    return false;
  }
  ggml_backend_tensor_set(mel_in, mel.data(), 0, mel.size() * sizeof(float));
  // v4's positions cover the padded frames too. An input that the graph doesn't read has no
  // buffer.
  if (pos->buffer != nullptr) {
    std::vector<int32_t> positions((size_t)pos->ne[0]);
    for (size_t i = 0; i < positions.size(); i++) positions[i] = (int32_t)i;
    ggml_backend_tensor_set(pos, positions.data(), 0, positions.size() * sizeof(int32_t));
  }
  auto set_valid = [&](ggml_tensor* t, int ds) {
    if (t == nullptr || t->buffer == nullptr) return;
    std::vector<float> values((size_t)t->ne[1]);
    for (size_t j = 0; j < values.size(); j++) values[j] = (int64_t)j * ds < T ? 1.0f : 0.0f;
    ggml_backend_tensor_set(t, values.data(), 0, values.size() * sizeof(float));
  };
  set_valid(zap.valid, 1);
  for (const auto& stack : zap.stack_valid) set_valid(stack.first, stack.second);

  ggml_backend_cpu_set_n_threads(ctx->backend, n_threads > 0 ? n_threads : 1);
  ggml_backend_cpu_set_abort_callback(ctx->backend, abort, abort_data);
  const ggml_status status = ggml_backend_graph_compute(ctx->backend, graph);
  ggml_backend_cpu_set_abort_callback(ctx->backend, nullptr, nullptr);
  if (status != GGML_STATUS_SUCCESS) return false;

  // v4's output keeps the padded frames after the T real ones.
  out.resize((size_t)T * hp.d_model);
  if (cur->ne[0] != (int64_t)hp.d_model || cur->ne[1] < T) return false;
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
  ctx->graph_size = ctx->hp.zapformer ? kZapGraphSize : kGraphSize;
  ctx->graph_meta.resize(ggml_tensor_overhead() * (size_t)ctx->graph_size +
                         ggml_graph_overhead_custom(ctx->graph_size, false));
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
