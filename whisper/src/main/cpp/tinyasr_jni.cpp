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

// JNI for TinyAsrModel: loads a TinyASR model (.tzf) and Silero VAD (.onnx) and transcribes
// 16 kHz mono audio with it.

#include <android/log.h>
#include <jni.h>

#include <algorithm>
#include <atomic>
#include <cstdint>
#include <string>
#include <vector>

#ifdef HAVE_TINYASR
#include "tinyasr.h"
#endif

#define JNI_NAME(fn) Java_io_github_aaron_1gh_sandfly_whisper_TinyAsrNative_##fn
#define LOG_TAG "TinyAsrNative"

namespace {

#ifdef HAVE_TINYASR
struct Model {
  tinyasr_models* models;
  std::atomic<bool> cancelled{false};
};

void DrainPieces(tinyasr_file* file, std::string& out, const std::atomic<bool>& cancelled) {
  while (!cancelled.load()) {
    const char* piece = tinyasr_file_next(file);
    if (piece == nullptr) break;
    if (!out.empty()) out.push_back('\n');
    out.append(piece);
  }
}
#endif

}  // namespace

extern "C" {

JNIEXPORT jboolean JNICALL JNI_NAME(nativeIsSupported)(JNIEnv*, jobject) {
#ifdef HAVE_TINYASR
  return JNI_TRUE;
#else
  return JNI_FALSE;
#endif
}

JNIEXPORT jlong JNICALL JNI_NAME(nativeLoad)(
    JNIEnv* env, jobject, jstring asr_path, jstring vad_path) {
#ifdef HAVE_TINYASR
  const char* asr = env->GetStringUTFChars(asr_path, nullptr);
  const char* vad = env->GetStringUTFChars(vad_path, nullptr);
  if (asr == nullptr || vad == nullptr) {
    if (asr != nullptr) env->ReleaseStringUTFChars(asr_path, asr);
    if (vad != nullptr) env->ReleaseStringUTFChars(vad_path, vad);
    return 0;
  }
  char err[512] = {};
  tinyasr_models* models = tinyasr_load_file(asr, vad, err, sizeof(err));
  env->ReleaseStringUTFChars(asr_path, asr);
  env->ReleaseStringUTFChars(vad_path, vad);
  if (models == nullptr) {
    __android_log_print(ANDROID_LOG_ERROR, LOG_TAG, "tinyasr_load_file failed: %s", err);
    return 0;
  }
  return reinterpret_cast<jlong>(new Model{models});
#else
  (void)env;
  (void)asr_path;
  (void)vad_path;
  return 0;
#endif
}

JNIEXPORT void JNICALL JNI_NAME(nativeFree)(JNIEnv*, jobject, jlong handle) {
#ifdef HAVE_TINYASR
  auto* model = reinterpret_cast<Model*>(handle);
  if (model == nullptr) return;
  tinyasr_free(model->models);
  delete model;
#else
  (void)handle;
#endif
}

JNIEXPORT void JNICALL JNI_NAME(nativeCancel)(JNIEnv*, jobject, jlong handle) {
#ifdef HAVE_TINYASR
  auto* model = reinterpret_cast<Model*>(handle);
  if (model != nullptr) model->cancelled.store(true);
#else
  (void)handle;
#endif
}

JNIEXPORT void JNICALL JNI_NAME(nativeResetCancel)(JNIEnv*, jobject, jlong handle) {
#ifdef HAVE_TINYASR
  auto* model = reinterpret_cast<Model*>(handle);
  if (model != nullptr) model->cancelled.store(false);
#else
  (void)handle;
#endif
}

JNIEXPORT jbyteArray JNICALL JNI_NAME(nativeTranscribe)(
    JNIEnv* env, jobject, jlong handle, jfloatArray samples, jstring lang, jint threads) {
#ifdef HAVE_TINYASR
  auto* model = reinterpret_cast<Model*>(handle);
  if (model == nullptr || model->cancelled.load()) return nullptr;
  const jsize total = env->GetArrayLength(samples);
  if (total <= 0) return nullptr;

  tinyasr_set_threads(model->models, threads > 0 ? static_cast<uint32_t>(threads) : 1);

  const char* req_lang = lang != nullptr ? env->GetStringUTFChars(lang, nullptr) : nullptr;
  char err[512] = {};
  tinyasr_file* file = nullptr;
  if (req_lang != nullptr && req_lang[0] != '\0') {
    file = tinyasr_file_new(model->models, req_lang, 0, err, sizeof(err));
  }
  if (req_lang != nullptr) env->ReleaseStringUTFChars(lang, req_lang);

  // If the requested language isn't in this model, fall back to its first language.
  if (file == nullptr && tinyasr_lang_count(model->models) > 0) {
    const char* fallback = tinyasr_lang(model->models, 0);
    if (fallback != nullptr) {
      err[0] = '\0';
      file = tinyasr_file_new(model->models, fallback, 0, err, sizeof(err));
    }
  }
  if (file == nullptr) {
    __android_log_print(ANDROID_LOG_ERROR, LOG_TAG, "tinyasr_file_new failed: %s", err);
    return nullptr;
  }

  std::string out;
  constexpr jsize kChunkSamples = 80000;  // 5 seconds at 16 kHz
  std::vector<float> chunk(static_cast<size_t>(std::min(total, kChunkSamples)));
  for (jsize offset = 0; offset < total && !model->cancelled.load(); offset += kChunkSamples) {
    const jsize count = std::min(kChunkSamples, total - offset);
    env->GetFloatArrayRegion(samples, offset, count, chunk.data());
    tinyasr_file_push(file, chunk.data(), static_cast<size_t>(count));
    DrainPieces(file, out, model->cancelled);
  }

  if (!model->cancelled.load()) {
    tinyasr_file_finish(file);
    DrainPieces(file, out, model->cancelled);
  }
  const bool was_cancelled = model->cancelled.load();
  tinyasr_file_free(file);
  if (was_cancelled) return nullptr;

  const jsize size = static_cast<jsize>(out.size());
  jbyteArray bytes = env->NewByteArray(size);
  if (bytes != nullptr && size > 0) {
    env->SetByteArrayRegion(bytes, 0, size, reinterpret_cast<const jbyte*>(out.data()));
  }
  return bytes;
#else
  (void)env;
  (void)handle;
  (void)samples;
  (void)lang;
  (void)threads;
  return nullptr;
#endif
}

}  // extern "C"
