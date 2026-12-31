/*
 * Copyright 2026 SandFly contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not
 * use this file except in compliance with the License. You may obtain a copy of
 * the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS, WITHOUT
 * WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the
 * License for the specific language governing permissions and limitations under
 * the License.
 */

package io.github.aaron_gh.sandfly.screenreader.dictation

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.provider.Settings
import android.speech.RecognitionService
import android.view.inputmethod.InputMethodManager
import androidx.core.content.edit
import io.github.aaron_gh.sandfly.screenreader.BuildConfig
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.AiProvider
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.ApiKeyPool
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.GeminiApiKey
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.local.LocalModelManager
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils
import java.util.Locale

/** Dictation settings: how speech is recognized, and which AI service corrects it. */
object DictationSettings {
  private const val TAG = "DictationSettings"
  const val PREF_RECOGNITION = "pref_dictation_recognition"
  const val PREF_AI_SERVICE = "pref_dictation_ai_service"
  const val PREF_WHISPER_MODEL = "pref_dictation_whisper_model"
  const val PREF_WHISPER_GPU = "pref_dictation_whisper_gpu"
  const val PREF_GIGAAM_MODEL = "pref_dictation_gigaam_model"
  const val PREF_PARAKEET_MODEL = "pref_dictation_parakeet_model"
  const val PREF_TINYASR_MODEL = "pref_dictation_tinyasr_model"
  const val PREF_RAMBLER_LIVE = "pref_dictation_rambler_live"
  const val PREF_AUTO_STOP_MS = "pref_dictation_auto_stop_ms"
  const val PREF_SPEAK_TEXT = "pref_dictation_speak_text"
  const val PREF_LANGUAGES = "pref_dictation_languages"
  const val PREF_PUNCTUATION = "pref_dictation_punctuation"
  const val PREF_BLOCK_OFFENSIVE = "pref_dictation_block_offensive"

  /** The AI service of automatic descriptions corrects dictation too. */
  const val AI_SAME = "same"
  /** The on-device AI model corrects dictation. */
  const val AI_DEVICE = "device"

  /** How speech becomes text. */
  enum class Recognition(val id: String) {
    /** The first of these that can be used, in this order. */
    AUTOMATIC("automatic"),
    /**
     * Google's speech recognition on the phone, from the Speech Recognition & Synthesis app, with
     * the language packs downloaded there. Gboard's voice typing, Rambler included, runs on it.
     */
    GOOGLE("google"),
    /** Google's Gemini 3.5 Transcribe through the Gemini API, the model behind Rambler's cleanup. */
    RAMBLER("rambler"),
    /** Whisper on the phone, with a model downloaded in Dictation settings. */
    WHISPER("whisper"),
    /** GigaAM on the phone, for Russian only, with a model downloaded in Dictation settings. */
    GIGAAM("gigaam"),
    /**
     * Parakeet on the phone, for 25 European languages, which it tells apart itself, with a model
     * downloaded in Dictation settings.
     */
    PARAKEET("parakeet"),
    /** Telegram's TinyASR on the phone, with a model downloaded in Dictation settings. */
    TINYASR("tinyasr"),
    /** The speech recognition service chosen in Android's settings. */
    ANDROID("android");

    companion object {
      fun of(id: String?): Recognition? = entries.firstOrNull { it.id == id }
    }
  }

  fun recognition(prefs: SharedPreferences): Recognition =
    Recognition.of(prefs.getString(PREF_RECOGNITION, null)) ?: Recognition.AUTOMATIC

  fun setRecognition(prefs: SharedPreferences, recognition: Recognition) =
    prefs.edit { putString(PREF_RECOGNITION, recognition.id) }

  /** Google's on-device speech recognition service, in the Speech Recognition & Synthesis app. */
  val GOOGLE_SERVICE =
    ComponentName(
      "com.google.android.tts",
      "com.google.android.apps.speech.tts.googletts.service.GoogleTTSRecognitionService",
    )

  /** Whether Google's on-device speech recognition is installed. */
  fun googleInstalled(context: Context): Boolean =
    context.packageManager
      .queryIntentServices(Intent(RecognitionService.SERVICE_INTERFACE).setComponent(GOOGLE_SERVICE), 0)
      .isNotEmpty()

  /**
   * Whether recognition with [service], or with the service chosen in Android's settings when it is
   * null, runs on [GOOGLE_SERVICE].
   */
  fun usesGoogleService(context: Context, service: ComponentName?): Boolean {
    val used =
      service
        ?: Settings.Secure.getString(context.contentResolver, VOICE_RECOGNITION_SERVICE)
          ?.let(ComponentName::unflattenFromString)
    return used == GOOGLE_SERVICE
  }

  /** Settings.Secure.VOICE_RECOGNITION_SERVICE, which isn't in the SDK. */
  private const val VOICE_RECOGNITION_SERVICE = "voice_recognition_service"

  /** The Gemini API key Rambler uses, or empty when there is none. */
  fun ramblerKey(prefs: SharedPreferences): String =
    ApiKeyPool.preferredKey(
      AiProvider.GEMINI.id,
      GeminiApiKey.effectiveKeys(prefs, BuildConfig.GEMINI_API_KEY),
      RamblerLive.MODEL,
    )

  /** Whether Rambler transcribes while the user speaks, so that the text is ready sooner. */
  fun ramblerLive(prefs: SharedPreferences): Boolean = prefs.getBoolean(PREF_RAMBLER_LIVE, true)

  /** Whether Dictate speaks the text it types: Speak dictated text. */
  @JvmStatic
  fun speaksText(prefs: SharedPreferences): Boolean = prefs.getBoolean(PREF_SPEAK_TEXT, true)

  /** Set once [migrateSpeakTextDefault] has run. */
  const val PREF_SPEAK_TEXT_DEFAULT_ON = "pref_dictation_speak_text_default_on"

  /**
   * Speak dictated text became on by default. The settings screen saved the old default, off, when
   * it was shown, and off could only be chosen by turning the switch on and off again, so a saved
   * off is dropped once and the new default applies. A saved on stays. Runs once.
   */
  @JvmStatic
  fun migrateSpeakTextDefault(prefs: SharedPreferences) {
    if (prefs.getBoolean(PREF_SPEAK_TEXT_DEFAULT_ON, false)) return
    prefs.edit {
      if (prefs.contains(PREF_SPEAK_TEXT) && !prefs.getBoolean(PREF_SPEAK_TEXT, true)) {
        remove(PREF_SPEAK_TEXT)
      }
      putBoolean(PREF_SPEAK_TEXT_DEFAULT_ON, true)
    }
  }

  /**
   * The languages sent with AI dictation requests, by the codes of [DictationLanguages]; none by
   * default.
   */
  fun languages(prefs: SharedPreferences): Set<String> =
    DictationLanguages.known(prefs.getStringSet(PREF_LANGUAGES, null).orEmpty())

  fun setLanguages(prefs: SharedPreferences, languages: Set<String>) =
    prefs.edit { putStringSet(PREF_LANGUAGES, languages) }

  /** Whether Google speech recognition adds punctuation and capital letters: Automatic punctuation. */
  fun punctuation(prefs: SharedPreferences): Boolean = prefs.getBoolean(PREF_PUNCTUATION, true)

  /** Whether Google speech recognition masks offensive words: Block offensive words. */
  fun blocksOffensiveWords(prefs: SharedPreferences): Boolean =
    prefs.getBoolean(PREF_BLOCK_OFFENSIVE, true)

  /** How long after the last speech recording stops by itself, in milliseconds, or 0 for never. */
  fun autoStopMs(prefs: SharedPreferences): Long =
    prefs.getString(PREF_AUTO_STOP_MS, null)?.toLongOrNull()?.coerceAtLeast(0) ?: 0

  /**
   * The language of the keyboard's current input method subtype, as Gboard's language switch sets
   * it, or null when the keyboard has none or it is the phone's language.
   */
  fun keyboardLanguage(context: Context): Locale? {
    val subtype =
      try {
        context.getSystemService(InputMethodManager::class.java)?.currentInputMethodSubtype
      } catch (e: RuntimeException) {
        LogUtils.w(TAG, "No keyboard subtype: %s", e)
        null
      } ?: return null
    @Suppress("DEPRECATION") val locale = subtype.locale
    return subtypeLanguage(subtype.languageTag, locale, subtype.mode, Locale.getDefault())
  }

  /**
   * The language of a keyboard subtype with [languageTag] or, without one, [locale] such as uk_UA,
   * in [mode]; null when it has none, isn't a keyboard, or has [phone]'s language.
   */
  fun subtypeLanguage(languageTag: String?, locale: String?, mode: String?, phone: Locale): Locale? {
    if (!mode.isNullOrEmpty() && mode != "keyboard") return null
    val language =
      languageTag?.takeIf { it.isNotEmpty() }?.let(Locale::forLanguageTag)
        ?: locale?.takeIf { it.isNotEmpty() }?.let { Locale.forLanguageTag(it.replace('_', '-')) }
        ?: return null
    // "zz" is the subtype of keyboards for no particular language, such as emoji; "mul" of
    // keyboards for several languages at once, such as Yandex Keyboard's Russian/English layout.
    if (language.language.isEmpty() || language.language in NO_SINGLE_LANGUAGE) return null
    return language.takeIf { it.language != phone.language }
  }

  /**
   * The language a dictation into a field recognizes instead of the phone's, or null for the
   * phone's: the keyboard's language [keyboard], unless Dictation languages, [languages], are
   * chosen and leave it out. Then null when they include the phone's language, [phone], else
   * their only language, else [keyboard] as without them.
   */
  fun fieldLanguage(keyboard: Locale?, languages: Set<String>, phone: Locale): Locale? {
    if (languages.isEmpty()) return keyboard
    if (keyboard != null && DictationLanguages.includes(languages, keyboard)) return keyboard
    if (DictationLanguages.includes(languages, phone)) return null
    val only = languages.singleOrNull()?.let(Locale::forLanguageTag) ?: return keyboard
    return only.takeIf { it.language != phone.language }
  }

  /** Subtype language codes that name no single language a recognizer can be set to. */
  private val NO_SINGLE_LANGUAGE = setOf("zz", "und", "mul", "mis", "zxx")

  /** Whether Rambler recognizes [locale]'s language. */
  fun ramblerSupports(locale: Locale): Boolean = locale.language in RAMBLER_LANGUAGES

  /**
   * The way speech is recognized now: the chosen one when it can be used, otherwise the first of
   * Google on-device, Rambler, GigaAM, Parakeet, Whisper and Android speech recognition that can
   * recognize [language], other than [skip]: one that failed, such as Google on-device without a
   * language pack for it, or Rambler for a password.
   */
  fun effectiveRecognition(
    context: Context,
    prefs: SharedPreferences,
    skip: Set<Recognition> = emptySet(),
    language: Locale = Locale.getDefault(),
  ): Recognition {
    val usable = { recognition: Recognition ->
      recognition !in skip &&
        when (recognition) {
          Recognition.GOOGLE ->
            googleInstalled(context) && GoogleSpeechLanguages.hasLanguage(language) != false
          Recognition.RAMBLER -> ramblerKey(prefs).isNotEmpty()
          Recognition.WHISPER -> WhisperModels.get(context).activeWhisper() != null
          Recognition.GIGAAM -> gigaamFile(context, language) != null
          Recognition.PARAKEET -> parakeetModel(context, language) != null
          Recognition.TINYASR -> tinyAsrModel(context, language) != null
          Recognition.ANDROID -> true
          Recognition.AUTOMATIC -> false
        }
    }
    val chosen = recognition(prefs)
    if (usable(chosen)) return chosen
    return when {
      usable(Recognition.GOOGLE) -> Recognition.GOOGLE
      usable(Recognition.RAMBLER) && ramblerSupports(language) -> Recognition.RAMBLER
      usable(Recognition.GIGAAM) -> Recognition.GIGAAM
      usable(Recognition.PARAKEET) -> Recognition.PARAKEET
      usable(Recognition.TINYASR) -> Recognition.TINYASR
      usable(Recognition.WHISPER) -> Recognition.WHISPER
      else -> Recognition.ANDROID
    }
  }

  /**
   * The GigaAM model file that recognizes [language], when it is Russian and a model is downloaded
   * or the user's own model file is added.
   */
  fun gigaamFile(context: Context, language: Locale): java.io.File? =
    if (language.language == GIGAAM_LANGUAGE) WhisperModels.get(context).activeGigaamFile() else null

  /** The language of GigaAM's models. */
  private const val GIGAAM_LANGUAGE = "ru"

  /**
   * The Parakeet model that recognizes [language], when it is one of Parakeet's and a model is
   * downloaded. Parakeet finds the spoken language itself, so speech in another of its languages
   * is recognized too.
   */
  fun parakeetModel(context: Context, language: Locale): WhisperModels.Model? =
    if (language.language in PARAKEET_LANGUAGES) WhisperModels.get(context).activeParakeet()
    else null

  /** The TinyASR model that recognizes [language], when a compatible model is downloaded. */
  fun tinyAsrModel(context: Context, language: Locale): WhisperModels.Model? {
    val active = WhisperModels.get(context).activeTinyAsr() ?: return null
    val langs = TINYASR_MODEL_LANGUAGES[active] ?: return null
    return active.takeIf { language.language in langs }
  }

  private val TINYASR_MODEL_LANGUAGES =
    mapOf(
      WhisperModels.Model.TINYASR_AM to setOf("am"),
      WhisperModels.Model.TINYASR_AR to setOf("ar"),
      WhisperModels.Model.TINYASR_BE to setOf("be"),
      WhisperModels.Model.TINYASR_BG_SR_HR_BS_SL_MK to setOf("bg", "sr", "hr", "bs", "sl", "mk"),
      WhisperModels.Model.TINYASR_BN to setOf("bn"),
      WhisperModels.Model.TINYASR_EL to setOf("el"),
      WhisperModels.Model.TINYASR_EN_ES_IT_PT to setOf("en", "es", "it", "pt"),
      WhisperModels.Model.TINYASR_EN_FA to setOf("en", "fa"),
      WhisperModels.Model.TINYASR_EN_KM to setOf("en", "km"),
      WhisperModels.Model.TINYASR_EN_RU_UK to setOf("en", "ru", "uk"),
      WhisperModels.Model.TINYASR_FA to setOf("fa"),
      WhisperModels.Model.TINYASR_FR_DE to setOf("fr", "de"),
      WhisperModels.Model.TINYASR_GU_BN_PA_SI_OR_AS to setOf("gu", "bn", "pa", "si", "or", "as"),
      WhisperModels.Model.TINYASR_HE to setOf("he", "iw"),
      WhisperModels.Model.TINYASR_HI_MR_UR to setOf("hi", "mr", "ur"),
      WhisperModels.Model.TINYASR_HU_FI_ET to setOf("hu", "fi", "et"),
      WhisperModels.Model.TINYASR_ID_MS to setOf("id", "in", "ms"),
      WhisperModels.Model.TINYASR_JA to setOf("ja"),
      WhisperModels.Model.TINYASR_KA_HY to setOf("ka", "hy"),
      WhisperModels.Model.TINYASR_KK_KY to setOf("kk", "ky"),
      WhisperModels.Model.TINYASR_KO to setOf("ko"),
      WhisperModels.Model.TINYASR_KU to setOf("ku"),
      WhisperModels.Model.TINYASR_LT_LV to setOf("lt", "lv"),
      WhisperModels.Model.TINYASR_MN to setOf("mn"),
      WhisperModels.Model.TINYASR_MY to setOf("my"),
      WhisperModels.Model.TINYASR_NL_SV_NO_DA_IS_AF to setOf("nl", "sv", "no", "nb", "nn", "da", "is", "af"),
      WhisperModels.Model.TINYASR_PL_CS_SK to setOf("pl", "cs", "sk"),
      WhisperModels.Model.TINYASR_RO_SQ to setOf("ro", "sq"),
      WhisperModels.Model.TINYASR_TA_TE_KN_ML to setOf("ta", "te", "kn", "ml"),
      WhisperModels.Model.TINYASR_TG to setOf("tg"),
      WhisperModels.Model.TINYASR_TH_LO to setOf("th", "lo"),
      WhisperModels.Model.TINYASR_TK to setOf("tk"),
      WhisperModels.Model.TINYASR_TR_AZ to setOf("tr", "az"),
      WhisperModels.Model.TINYASR_TT_BA to setOf("tt", "ba"),
      WhisperModels.Model.TINYASR_UZ to setOf("uz"),
      WhisperModels.Model.TINYASR_VI to setOf("vi"),
      WhisperModels.Model.TINYASR_YUE to setOf("yue"),
      WhisperModels.Model.TINYASR_ZH to setOf("zh"),
    )

  /** The languages of Parakeet TDT v3, by ISO 639 code. */
  val PARAKEET_LANGUAGES =
    setOf(
      "bg", "hr", "cs", "da", "nl", "en", "et", "fi", "fr", "de", "el", "hu", "it", "lv", "lt",
      "mt", "pl", "pt", "ro", "sk", "sl", "es", "sv", "ru", "uk",
    )

  /** Whether Whisper runs on the GPU: chosen, on a phone whose GPU it can use. */
  fun whisperOnGpu(prefs: SharedPreferences): Boolean =
    WhisperEngines.gpuAvailable() && prefs.getBoolean(PREF_WHISPER_GPU, false)

  fun setWhisperOnGpu(prefs: SharedPreferences, gpu: Boolean) =
    prefs.edit { putBoolean(PREF_WHISPER_GPU, gpu) }

  fun correctsWithAi(context: Context, prefs: SharedPreferences): Boolean =
    prefs.getBoolean(
      context.getString(R.string.pref_ai_dictation_key),
      context.resources.getBoolean(R.bool.pref_ai_dictation_default),
    )

  /** [AI_SAME], [AI_DEVICE] or an [AiProvider] id. */
  fun aiService(prefs: SharedPreferences): String =
    prefs.getString(PREF_AI_SERVICE, null)?.takeIf { it.isNotEmpty() } ?: AI_SAME

  fun setAiService(prefs: SharedPreferences, service: String) =
    prefs.edit { putString(PREF_AI_SERVICE, service) }

  /**
   * The AI service that corrects dictation: an [AiProvider] that is set up, [AI_DEVICE] when the
   * on-device model is installed, or null when none can.
   */
  fun correctingService(context: Context, prefs: SharedPreferences): String? {
    val chosen = aiService(prefs)
    if (chosen == AI_SAME) {
      if (LocalModelManager.get(context).answersRequests()) return AI_DEVICE
      val active = AiProvider.active(prefs)
      return active.id.takeIf { active != AiProvider.NONE && active.isReady(prefs) }
    }
    if (chosen == AI_DEVICE) return AI_DEVICE.takeIf { LocalModelManager.get(context).isReady() }
    val provider = AiProvider.of(chosen) ?: return null
    return provider.id.takeIf { provider != AiProvider.NONE && provider.isReady(prefs) }
  }

  /** The languages of Gemini 3.5 Transcribe, by ISO 639 code as Java's [Locale] gives them. */
  private val RAMBLER_LANGUAGES =
    setOf(
      "af", "am", "ar", "hy", "as", "az", "be", "bn", "bs", "bg", "my", "yue", "ca", "ceb", "km",
      "hr", "cs", "da", "nl", "en", "et", "fa", "fil", "tl", "fi", "fr", "gl", "ka", "de", "el",
      "gu", "ha", "he", "iw", "hi", "hu", "is", "id", "in", "it", "ja", "jv", "kea", "kn", "kk",
      "ko", "ky", "lv", "ln", "lt", "mk", "ms", "ml", "mt", "zh", "mr", "mn", "ne", "nb", "no",
      "or", "pl", "pt", "pa", "ro", "ru", "sr", "sd", "sk", "sl", "es", "sw", "sv", "tg", "te",
      "th", "tr", "uk", "uz", "vi",
    )
}
