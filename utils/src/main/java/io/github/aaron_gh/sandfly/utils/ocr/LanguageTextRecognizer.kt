package io.github.aaron_gh.sandfly.utils.ocr

import android.content.Context
import android.content.res.Resources
import android.graphics.Bitmap
import android.os.SystemClock
import android.view.inputmethod.InputMethodManager
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import io.github.aaron_gh.sandfly.utils.mlkit.MlKitHelper
import io.github.aaron_gh.sandfly.utils.output.LanguageSwitch
import io.github.aaron_gh.sandfly.utils.output.LanguageVoices
import com.google.android.gms.tasks.Task
import com.google.android.gms.tasks.Tasks
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils
import com.google.mlkit.common.MlKitException
import com.google.mlkit.vision.text.Text
import java.io.Closeable
import java.util.Locale
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Recognizes text with the ML Kit recognizer for the script of the languages in use: the speech
 * language, then the system languages. When all of them are written in Latin letters, the languages
 * in Voices by language and those of the enabled keyboards choose among the Chinese, Japanese,
 * Korean and Devanagari recognizers. The recognizers other than the Latin one also read Latin
 * letters. The setting Text recognition script ([PREF_SCRIPT]) can fix the ML Kit recognizer
 * instead. The ML Kit recognizers and their models are in the app, not loaded from Google Play
 * services, so they work without it.
 *
 * ML Kit has no recognizer for other scripts, such as Cyrillic, Arabic, Hebrew, Greek and Thai:
 * their text is read with Tesseract, with the model of the language that the user downloads
 * ([TesseractOcr]). A language with a Tesseract model is read with it also when Text recognition
 * script fixes an ML Kit recognizer, since that recognizer can't read its script. Until the model
 * is downloaded, the Latin recognizer, or the one Text recognition script fixes, reads the image,
 * and [MissingModelListener] is told once. When Tesseract can't be loaded, that recognizer reads
 * the image for a minute before Tesseract is tried again.
 *
 * The recognizers run in the `:mlkit` process, through [MlKitHelper], so that a crash in their
 * native code stops only that process. Images are taken as bitmaps, not as ML Kit InputImages:
 * InputImage.fromBitmap needs ML Kit's context, which ML Kit's content provider sets up in
 * SandFly's process only after the user unlocks the phone once it has started.
 */
class LanguageTextRecognizer
@JvmOverloads
constructor(
  context: Context,
  private val languages: () -> List<Locale> = ::languagesInUse,
  private val clock: () -> Long = SystemClock::elapsedRealtime,
  private val helper: MlKitHelper = MlKitHelper.get(context),
  /** Whether a Tesseract model, such as "rus", is downloaded. */
  private val modelInstalled: (String) -> Boolean = { TesseractOcr.isInstalled(context, it) },
  /** The languages the user reads besides [languages], which only choose an ML Kit recognizer. */
  private val otherLanguages: () -> List<Locale> = { otherLanguagesOf(context) },
  /** The ML Kit recognizer fixed in Text recognition script, or null for Automatic. */
  private val fixedScript: () -> Script? = { fixedScriptOf(context) },
) : Closeable {

  /**
   * The text recognizers: ML Kit's for its scripts, and Tesseract, with the model of the language,
   * for the scripts [TesseractOcr] has models for.
   */
  enum class Script {
    LATIN,
    CHINESE,
    DEVANAGARI,
    JAPANESE,
    KOREAN,
    TESSERACT,
  }

  /** Told when text is read with an ML Kit recognizer, since its Tesseract model is missing. */
  fun interface MissingModelListener {
    /** [language] is the language whose model is missing. */
    fun onMissingModel(language: Locale)
  }

  /** The recognizer chosen, the Tesseract models, and the language without a model. */
  private class Choice(val script: Script, val models: String? = null, val missing: Locale? = null)

  private var latinUntil = 0L
  private var closed = false

  /**
   * The script recognized next, which is the Latin one, or the one Text recognition script fixes,
   * while Tesseract can't read the text.
   */
  @Synchronized fun script(): Script = choose().script

  @Synchronized
  private fun choose(): Choice {
    val languages = languages()
    val wanted = scriptFor(languages)
    val fixed = fixedScript()
    if (wanted != Script.TESSERACT && fixed != null) return Choice(fixed)
    if (wanted == Script.LATIN) return Choice(mlKitScriptFor(otherLanguages()) ?: Script.LATIN)
    if (wanted != Script.TESSERACT) return Choice(wanted)
    val standIn = fixed ?: Script.LATIN
    if (clock() < latinUntil) return Choice(standIn)
    val language = languages.first { scriptOf(it) == Script.TESSERACT }
    val model = TesseractOcr.modelFor(language)
    if (!TesseractRecognizer.IS_AVAILABLE || model == null || !modelInstalled(model)) {
      return Choice(standIn, missing = language.takeIf { TesseractRecognizer.IS_AVAILABLE })
    }
    return Choice(
      Script.TESSERACT,
      TesseractOcr.languages(model, modelInstalled(TesseractOcr.LATIN_MODEL)),
    )
  }

  /**
   * Recognizes text in [bitmap], turned by [rotation] degrees. The task fails if no recognizer can
   * be made or used.
   */
  fun process(bitmap: Bitmap, rotation: Int): Task<Text> {
    val choice: Choice
    synchronized(this) {
      if (closed) return Tasks.forException(IllegalStateException("Text recognizer closed"))
      choice = choose()
    }
    choice.missing?.let { reportMissingModel(it) }
    val task = helper.recognizeText(bitmap, rotation, choice.script, choice.models)
    if (choice.script != Script.TESSERACT) return task
    return task.continueWithTask { result ->
      if (result.isSuccessful || !isUnavailable(result.exception)) return@continueWithTask result
      val standIn: Script
      synchronized(this) {
        if (closed) return@continueWithTask result
        standIn = fixedScript() ?: Script.LATIN
        LogUtils.w(TAG, "Tesseract not available, %s is used", standIn)
        latinUntil = clock() + TESSERACT_RETRY_MS
      }
      helper.recognizeText(bitmap, rotation, standIn)
    }
  }

  /** Stops new requests. The recognizers in the other process stay until it is unbound. */
  @Synchronized
  override fun close() {
    closed = true
  }

  companion object {
    private const val TAG = "LanguageTextRecognizer"

    /**
     * The setting Text recognition script: "automatic", the default, or the ML Kit recognizer
     * used for every language without a Tesseract model, such as "devanagari".
     */
    const val PREF_SCRIPT = "pref_text_recognition_script"

    /** How long an ML Kit recognizer stands in after Tesseract couldn't be loaded. */
    private const val TESSERACT_RETRY_MS = 60_000L

    @Volatile private var missingModelListener: MissingModelListener? = null
    private val missingModelReported = AtomicBoolean(false)

    /**
     * Sets what is told, once, the first time text is read without the model of its language, such
     * as the screen reader, which says so. Each call allows one report again; null stops them.
     */
    @JvmStatic
    fun setMissingModelListener(listener: MissingModelListener?) {
      missingModelListener = listener
      missingModelReported.set(false)
    }

    private fun reportMissingModel(language: Locale) {
      val listener = missingModelListener ?: return
      if (!missingModelReported.compareAndSet(false, true)) return
      try {
        listener.onMissingModel(language)
      } catch (e: RuntimeException) {
        LogUtils.w(TAG, "Missing model not reported: %s", e)
      }
    }

    /** The ML Kit recognizer fixed in Text recognition script, or null for Automatic. */
    @JvmStatic
    fun fixedScriptOf(context: Context): Script? =
      fixedScript(SharedPreferencesUtils.getSharedPreferences(context).getString(PREF_SCRIPT, null))

    /** The ML Kit recognizer of the value of Text recognition script, or null for Automatic. */
    @JvmStatic
    fun fixedScript(value: String?): Script? =
      when (value) {
        "latin" -> Script.LATIN
        "chinese" -> Script.CHINESE
        "devanagari" -> Script.DEVANAGARI
        "japanese" -> Script.JAPANESE
        "korean" -> Script.KOREAN
        else -> null
      }

    /** The speech language, then the system languages. */
    @JvmStatic
    fun languagesInUse(): List<Locale> {
      val languages = ArrayList<Locale>()
      languages.add(LanguageSwitch.voiceLanguage())
      val system = Resources.getSystem().configuration.locales
      for (i in 0 until system.size()) {
        languages.add(system.get(i))
      }
      return languages
    }

    /**
     * The languages in Voices by language, then those of the enabled keyboards, such as Nepali for a
     * reader who speaks Nepali with automatic language switching but keeps English as the speech
     * and system language.
     */
    @JvmStatic
    fun otherLanguagesOf(context: Context): List<Locale> {
      val languages = ArrayList<Locale>(LanguageVoices.state().languages)
      try {
        val keyboards = context.getSystemService(InputMethodManager::class.java) ?: return languages
        for (keyboard in keyboards.enabledInputMethodList) {
          for (subtype in keyboards.getEnabledInputMethodSubtypeList(keyboard, true)) {
            val tag = subtype.languageTag
            if (tag.isNotEmpty()) languages.add(Locale.forLanguageTag(tag))
          }
        }
      } catch (e: RuntimeException) {
        LogUtils.w(TAG, "Keyboard languages not read: %s", e)
      }
      return languages
    }

    /**
     * The ML Kit recognizer of the first of [languages] written in Chinese, Japanese, Korean or
     * Devanagari, or null. Those recognizers also read Latin letters and take no download, so a
     * language the user reads chooses one even when it isn't the speech or system language.
     */
    @JvmStatic
    fun mlKitScriptFor(languages: List<Locale>): Script? =
      languages.firstNotNullOfOrNull { language ->
        scriptOf(language).takeIf { it != Script.LATIN && it != Script.TESSERACT }
      }

    /**
     * The script of the first language that isn't written in Latin letters, or Latin. The other
     * recognizers also read Latin letters, so a second language in another script is read too.
     */
    @JvmStatic
    fun scriptFor(languages: List<Locale>): Script =
      languages.firstNotNullOfOrNull { scriptOf(it).takeIf { script -> script != Script.LATIN } }
        ?: Script.LATIN

    /**
     * The recognizer for the script [language] is written in: ML Kit's, Tesseract when
     * [TesseractOcr] has a model for the language, or Latin when there is none.
     */
    @JvmStatic
    fun scriptOf(language: Locale): Script {
      val mlKit =
        when (language.script) {
          "Hans",
          "Hant",
          "Hani" -> Script.CHINESE
          "Jpan",
          "Hira",
          "Kana",
          "Hrkt" -> Script.JAPANESE
          "Kore",
          "Hang" -> Script.KOREAN
          "Deva" -> Script.DEVANAGARI
          "" -> scriptOfLanguage(language.language)
          else -> null
        }
      return mlKit
        ?: if (TesseractOcr.modelFor(language) != null) Script.TESSERACT else Script.LATIN
    }

    /** The ML Kit recognizer of a language written in Chinese, Japanese, Korean or Devanagari. */
    private fun scriptOfLanguage(language: String): Script? =
      when (language) {
        "zh",
        "yue",
        "wuu",
        "nan",
        "hak",
        "gan",
        "hsn",
        "cmn" -> Script.CHINESE
        "ja" -> Script.JAPANESE
        "ko" -> Script.KOREAN
        // Languages written in Devanagari.
        "hi",
        "mr",
        "ne",
        "sa",
        "kok",
        "mai",
        "bho",
        "doi",
        "brx",
        "mag",
        "awa",
        "new" -> Script.DEVANAGARI
        else -> null
      }

    /** Whether [e] says the recognizer can't be used, as when Tesseract's library isn't loaded. */
    @JvmStatic
    fun isUnavailable(e: Exception?): Boolean =
      e is MlKitException && e.errorCode == MlKitException.UNAVAILABLE
  }
}
