// JNI for Hunspell.kt: opens a dictionary and checks words, in UTF-8.

#include <jni.h>

#include <new>
#include <string>

#include "hunspell.hxx"

namespace {

Hunspell* handle(jlong pointer) { return reinterpret_cast<Hunspell*>(pointer); }

std::string chars(JNIEnv* env, jstring text) {
  const char* utf = env->GetStringUTFChars(text, nullptr);
  if (utf == nullptr) return {};
  std::string result(utf);
  env->ReleaseStringUTFChars(text, utf);
  return result;
}

}  // namespace

extern "C" JNIEXPORT jlong JNICALL
Java_com_google_android_accessibility_hunspell_Hunspell_nativeOpen(JNIEnv* env, jclass, jstring aff,
                                                                    jstring dic) {
  try {
    std::string affPath = chars(env, aff);
    std::string dicPath = chars(env, dic);
    if (affPath.empty() || dicPath.empty()) return 0;
    auto* hunspell = new Hunspell(affPath.c_str(), dicPath.c_str());
    // Only UTF-8 dictionaries: words come as UTF-8.
    if (hunspell->get_dict_encoding() != "UTF-8") {
      delete hunspell;
      return 0;
    }
    return reinterpret_cast<jlong>(hunspell);
  } catch (...) {
    return 0;
  }
}

extern "C" JNIEXPORT jboolean JNICALL
Java_com_google_android_accessibility_hunspell_Hunspell_nativeSpell(JNIEnv* env, jclass,
                                                                     jlong pointer,
                                                                     jbyteArray utf8) {
  if (pointer == 0 || utf8 == nullptr) return JNI_FALSE;
  try {
    jsize length = env->GetArrayLength(utf8);
    std::string word(static_cast<size_t>(length), '\0');
    env->GetByteArrayRegion(utf8, 0, length, reinterpret_cast<jbyte*>(&word[0]));
    if (env->ExceptionCheck()) return JNI_FALSE;
    return handle(pointer)->spell(word) ? JNI_TRUE : JNI_FALSE;
  } catch (...) {
    return JNI_FALSE;
  }
}

extern "C" JNIEXPORT void JNICALL
Java_com_google_android_accessibility_hunspell_Hunspell_nativeClose(JNIEnv*, jclass,
                                                                     jlong pointer) {
  delete handle(pointer);
}
