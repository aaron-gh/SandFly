// Copyright 2026 SandFly contributors
//
// Licensed under the Apache License, Version 2.0 (the "License"); you may not
// use this file except in compliance with the License. You may obtain a copy of
// the License at
//
// http://www.apache.org/licenses/LICENSE-2.0
//
// Unless required by applicable law or agreed to in writing, software
// distributed under the License is distributed on an "AS IS" BASIS, WITHOUT
// WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the
// License for the specific language governing permissions and limitations under
// the License.

// JNI for WhisperModel: loads a whisper.cpp model, detects the language of 16 kHz mono audio and
// transcribes it with it. Built twice: for the CPU, as WhisperNative, and with the OpenCL GPU
// backend, as WhisperOpenClNative.

#include <android/log.h>
#include <jni.h>

#include <atomic>
#include <string>
#include <vector>

#include "whisper.h"

#ifndef WHISPER_JNI_CLASS
#define WHISPER_JNI_CLASS WhisperNative
#endif
#define JNI_NAME3(cls, fn) Java_io_github_aaron_1gh_sandfly_whisper_##cls##_##fn
#define JNI_NAME2(cls, fn) JNI_NAME3(cls, fn)
#define JNI_NAME(fn) JNI_NAME2(WHISPER_JNI_CLASS, fn)

namespace {

constexpr const char* kTag = "SandFlyWhisper";

struct Model {
  whisper_context* context;
  std::atomic<bool> cancelled{false};
};

void Log(ggml_log_level level, const char* text, void*) {
  if (level == GGML_LOG_LEVEL_ERROR) {
    __android_log_print(ANDROID_LOG_ERROR, kTag, "%s", text);
  } else if (level == GGML_LOG_LEVEL_WARN) {
    __android_log_print(ANDROID_LOG_WARN, kTag, "%s", text);
  }
}

bool IsCancelled(void* data) {
  return static_cast<Model*>(data)->cancelled.load();
}

}  // namespace

extern "C" {

JNIEXPORT jlong JNICALL
JNI_NAME(nativeLoad)(
    JNIEnv* env, jobject, jstring path, jboolean gpu) {
  whisper_log_set(Log, nullptr);
  const char* file = env->GetStringUTFChars(path, nullptr);
  whisper_context_params params = whisper_context_default_params();
  params.use_gpu = gpu;
  whisper_context* context = whisper_init_from_file_with_params(file, params);
  env->ReleaseStringUTFChars(path, file);
  if (context == nullptr) return 0;
  return reinterpret_cast<jlong>(new Model{context});
}

JNIEXPORT jint JNICALL
JNI_NAME(nativeLanguageId)(
    JNIEnv* env, jobject, jstring code) {
  const char* lang = env->GetStringUTFChars(code, nullptr);
  int id = whisper_lang_id(lang);
  env->ReleaseStringUTFChars(code, lang);
  return id;
}

JNIEXPORT jboolean JNICALL
JNI_NAME(nativeIsMultilingual)(
    JNIEnv*, jobject, jlong handle) {
  auto* model = reinterpret_cast<Model*>(handle);
  return model != nullptr && whisper_is_multilingual(model->context) != 0;
}

// Returns the probability that the speech in samples is in each of the languages with the IDs in
// ids, or -1 for one the model doesn't know; null when detection failed or was cancelled. Clears an
// earlier cancel, as it starts a transcription.
JNIEXPORT jfloatArray JNICALL
JNI_NAME(nativeDetectLanguage)(
    JNIEnv* env, jobject, jlong handle, jfloatArray samples, jintArray ids, jint threads,
    jint audioContext) {
  auto* model = reinterpret_cast<Model*>(handle);
  if (model == nullptr) return nullptr;
  model->cancelled.store(false);
  if (audioContext > whisper_model_n_audio_ctx(model->context)) audioContext = 0;
  whisper_set_audio_ctx(model->context, audioContext);

  jsize count = env->GetArrayLength(samples);
  jfloat* audio = env->GetFloatArrayElements(samples, nullptr);
  if (audio == nullptr) return nullptr;
  int mel = whisper_pcm_to_mel(model->context, audio, count, threads);
  env->ReleaseFloatArrayElements(samples, audio, JNI_ABORT);
  if (mel != 0 || model->cancelled.load()) return nullptr;

  std::vector<float> probabilities(whisper_lang_max_id() + 1, 0.0f);
  int detected = whisper_lang_auto_detect_abortable(
      model->context, 0, threads, probabilities.data(), IsCancelled, model);
  if (detected < 0 || model->cancelled.load()) return nullptr;

  // Languages after the model's last one, as yue is for all but large-v3, have no token.
  int languages = whisper_model_n_vocab(model->context) - 51765 - 1;
  jsize size = env->GetArrayLength(ids);
  std::vector<jint> wanted(size);
  env->GetIntArrayRegion(ids, 0, size, wanted.data());
  std::vector<jfloat> result(size);
  for (jsize i = 0; i < size; i++) {
    int id = wanted[i];
    result[i] = id >= 0 && id < languages ? probabilities[id] : -1.0f;
  }
  jfloatArray out = env->NewFloatArray(size);
  if (out == nullptr) return nullptr;
  env->SetFloatArrayRegion(out, 0, size, result.data());
  return out;
}

JNIEXPORT void JNICALL
JNI_NAME(nativeFree)(
    JNIEnv*, jobject, jlong handle) {
  auto* model = reinterpret_cast<Model*>(handle);
  if (model == nullptr) return;
  whisper_free(model->context);
  delete model;
}

JNIEXPORT void JNICALL
JNI_NAME(nativeCancel)(
    JNIEnv*, jobject, jlong handle) {
  auto* model = reinterpret_cast<Model*>(handle);
  if (model != nullptr) model->cancelled.store(true);
}

// Returns the text as UTF-8, since JNI's own strings can't hold every character, or null when
// transcription failed or was cancelled. With detectedAudio, samples are the ones
// nativeDetectLanguage last took: their mel spectrogram is used again, and with it the encoder
// output detection left for the first window, so that window isn't encoded twice.
JNIEXPORT jbyteArray JNICALL
JNI_NAME(nativeTranscribe)(
    JNIEnv* env, jobject, jlong handle, jfloatArray samples, jstring language, jint threads,
    jint audioContext, jboolean clearCancel, jboolean detectedAudio) {
  auto* model = reinterpret_cast<Model*>(handle);
  if (model == nullptr) return nullptr;
  // After nativeDetectLanguage on the same audio, a cancel since then stays.
  if (clearCancel) model->cancelled.store(false);
  if (model->cancelled.load()) return nullptr;

  const char* lang = env->GetStringUTFChars(language, nullptr);
  whisper_full_params params = whisper_full_default_params(WHISPER_SAMPLING_GREEDY);
  params.n_threads = threads;
  params.language = lang;
  params.translate = false;
  params.no_timestamps = true;
  params.print_special = false;
  params.print_progress = false;
  params.print_realtime = false;
  params.print_timestamps = false;
  params.suppress_nst = true;
  params.abort_callback = IsCancelled;
  params.abort_callback_user_data = model;
  // One pass: a failed one isn't decoded again at higher temperatures, which multiplies the time.
  params.temperature_inc = 0.0f;
  params.max_tokens = 256;
  // 0 for the whole 30 seconds the encoder takes; models fine-tuned for it can take less.
  params.audio_ctx = audioContext;
  // Language detection, for "auto", encodes before whisper_full sets the audio context from params.
  whisper_set_audio_ctx(
      model->context,
      audioContext <= whisper_model_n_audio_ctx(model->context) ? audioContext : 0);

  int result;
  if (detectedAudio) {
    // No samples: whisper_full keeps the mel, and skips encoding a window whose encoder output the
    // state already holds.
    result = whisper_full(model->context, params, nullptr, 0);
  } else {
    jsize count = env->GetArrayLength(samples);
    jfloat* audio = env->GetFloatArrayElements(samples, nullptr);
    result = audio == nullptr ? -1 : whisper_full(model->context, params, audio, count);
    if (audio != nullptr) env->ReleaseFloatArrayElements(samples, audio, JNI_ABORT);
  }
  env->ReleaseStringUTFChars(language, lang);
  if (result != 0 || model->cancelled.load()) return nullptr;

  std::string text;
  int segments = whisper_full_n_segments(model->context);
  for (int i = 0; i < segments; i++) {
    text += whisper_full_get_segment_text(model->context, i);
  }
  jbyteArray bytes = env->NewByteArray(static_cast<jsize>(text.size()));
  if (bytes == nullptr) return nullptr;
  env->SetByteArrayRegion(bytes, 0, static_cast<jsize>(text.size()),
                          reinterpret_cast<const jbyte*>(text.data()));
  return bytes;
}

}  // extern "C"
