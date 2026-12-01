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

// JNI for GigaamModel: loads a GigaAM model and transcribes 16 kHz mono audio with it.

#include <jni.h>

#include <atomic>
#include <cstdlib>
#include <cstring>
#include <vector>

#include "gigaam.h"

#define JNI_NAME(fn) Java_com_google_android_accessibility_whisper_GigaamNative_##fn

namespace {

struct Model {
  gigaam_context* context;
  std::atomic<bool> cancelled{false};
};

bool IsCancelled(void* data) {
  return static_cast<Model*>(data)->cancelled.load();
}

}  // namespace

extern "C" {

JNIEXPORT jlong JNICALL JNI_NAME(nativeLoad)(JNIEnv* env, jobject, jstring path) {
  const char* file = env->GetStringUTFChars(path, nullptr);
  if (file == nullptr) return 0;
  gigaam_context* context = gigaam_init_from_file(file);
  env->ReleaseStringUTFChars(path, file);
  if (context == nullptr) return 0;
  return reinterpret_cast<jlong>(new Model{context});
}

JNIEXPORT void JNICALL JNI_NAME(nativeFree)(JNIEnv*, jobject, jlong handle) {
  auto* model = reinterpret_cast<Model*>(handle);
  if (model == nullptr) return;
  gigaam_free(model->context);
  delete model;
}

JNIEXPORT void JNICALL JNI_NAME(nativeCancel)(JNIEnv*, jobject, jlong handle) {
  auto* model = reinterpret_cast<Model*>(handle);
  if (model != nullptr) model->cancelled.store(true);
}

JNIEXPORT void JNICALL JNI_NAME(nativeResetCancel)(JNIEnv*, jobject, jlong handle) {
  auto* model = reinterpret_cast<Model*>(handle);
  if (model != nullptr) model->cancelled.store(false);
}

// Returns the text as UTF-8, since JNI's own strings can't hold every character, or null when
// transcription failed or was cancelled.
JNIEXPORT jbyteArray JNICALL JNI_NAME(nativeTranscribe)(
    JNIEnv* env, jobject, jlong handle, jfloatArray samples, jint offset, jint count,
    jint threads) {
  auto* model = reinterpret_cast<Model*>(handle);
  if (model == nullptr || model->cancelled.load()) return nullptr;
  const jsize length = env->GetArrayLength(samples);
  if (offset < 0 || count <= 0 || offset > length - count) return nullptr;
  std::vector<float> audio(static_cast<size_t>(count));
  env->GetFloatArrayRegion(samples, offset, count, audio.data());
  char* text = gigaam_transcribe(model->context, audio.data(), count, threads, IsCancelled, model);
  if (text == nullptr) return nullptr;
  const jsize size = static_cast<jsize>(std::strlen(text));
  jbyteArray bytes = env->NewByteArray(size);
  if (bytes != nullptr) {
    env->SetByteArrayRegion(bytes, 0, size, reinterpret_cast<const jbyte*>(text));
  }
  std::free(text);
  return bytes;
}

}  // extern "C"
