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

package io.github.aaron_gh.sandfly.screenreader.translation

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.SpannableString
import android.text.Spanned
import android.text.style.LocaleSpan
import android.util.LruCache
import androidx.annotation.VisibleForTesting
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.soundthemes.EventSounds
import io.github.aaron_gh.sandfly.screenreader.SandFlyService
import io.github.aaron_gh.sandfly.screenreader.report.ReportNotes
import io.github.aaron_gh.sandfly.utils.Performance.EVENT_ID_UNTRACKED
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import io.github.aaron_gh.sandfly.utils.mlkit.RemoteLanguageIdentifier
import io.github.aaron_gh.sandfly.utils.output.FeedbackItem
import io.github.aaron_gh.sandfly.utils.output.LanguageSwitch
import io.github.aaron_gh.sandfly.utils.output.SpeechController
import io.github.aaron_gh.sandfly.utils.output.SpeechControllerImpl
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils
import com.google.mlkit.common.MlKitException
import com.google.mlkit.nl.languageid.LanguageIdentifier
import java.util.Locale
import java.util.function.Consumer

/**
 * Automatic translation: speech in another language than the target language is translated before
 * it is spoken. Each utterance's language is identified on the phone first, so speech already in
 * the target language, or in a language left untranslated, is spoken as it is and never sent to a
 * service. Utterances are spoken in their order: one that waits for a translation holds back those
 * after it, and newer speech that interrupts drops them. Main thread only.
 */
class AutomaticTranslation
@VisibleForTesting
internal constructor(context: Context, private val engine: Engine) : SpeechControllerImpl.SpeechHold {
  private val appContext = context.applicationContext
  private val prefs = SharedPreferencesUtils.getSharedPreferences(appContext)
  private val handler = Handler(Looper.getMainLooper())
  /** The language of recent text, [NO_LANGUAGE] for none. */
  private val languages = LruCache<String, Detection>(MAX_LANGUAGES)
  /** Recent translations, by [translationKey]. */
  private val translations = LruCache<String, String>(MAX_TRANSLATIONS)
  private val pending = ArrayDeque<Held>()
  /** The timeouts of the translations under way, which end them untranslated. */
  private val inFlight = LinkedHashSet<Runnable>()
  /** Texts identified less surely in each language, up to [DOWNLOAD_AFTER_TEXTS], by hash. */
  private val sightings = mutableMapOf<String, MutableSet<Int>>()
  /**
   * The text of the item the user came to last, by moving or reading on, to say its translation
   * once a model is downloaded.
   */
  private var lastSeen: String? = null
  /** Languages whose download was announced, so that it is said once. */
  private val announcedDownloads = mutableSetOf<String>()
  private var announcedNotSetUp = false

  private inner class Held(
    val text: CharSequence,
    /** Speech that newer speech can't interrupt, such as notifications, which is never dropped. */
    val uninterruptible: Boolean,
    val release: Consumer<CharSequence?>,
  ) {
    var result: CharSequence? = null
    var dropped = false
    val done: Boolean
      get() = result != null || dropped

    fun ready(spoken: CharSequence) {
      if (done) return
      // The translation, not the text itself, which it gets when it isn't translated.
      if (spoken !== text) EventSounds.play(R.id.speech_translated)
      result = spoken
      releaseReady()
    }
  }

  override fun hold(
    text: CharSequence,
    queueMode: Int,
    flags: Int,
    release: Consumer<CharSequence?>,
  ): Boolean {
    if (queueMode and SpeechController.QUEUE_MODE_BIT_INTERRUPT != 0) dropPending()
    val plain = text.toString()
    // Speech queued behind an item, such as its usage hint, leaves the user on that item.
    val moved = queueMode and SpeechController.QUEUE_MODE_BIT_INTERRUPT != 0 ||
      flags and FeedbackItem.FLAG_ADVANCE_CONTINUOUS_READING != 0
    if (moved || lastSeen == null) lastSeen = plain
    val leftAsItIs = isLeftAsItIs(text)
    val known = if (leftAsItIs) NO_LANGUAGE else languages.get(plain)?.language
    if (pending.isEmpty() && known != null && !translates(known)) {
      if (leftAsItIs) noteMarked(text)
      return false
    }
    val held =
      Held(text, queueMode and SpeechController.QUEUE_MODE_BIT_UNINTERRUPTIBLE_BY_NEW_SPEECH != 0, release)
    pending.addLast(held)
    process(text, notification = false) { held.ready(it) }
    return true
  }

  /**
   * Gives [done] the translation of [text], or [text] when it isn't translated, isn't translated
   * in time or can't be translated, on the main thread. A [notification] waits for a language
   * model that is downloading, since it isn't what the user is moving through.
   */
  private fun process(text: CharSequence, notification: Boolean, done: (CharSequence) -> Unit) {
    val plain = text.toString()
    var finished = false
    val timeout =
      object : Runnable {
        override fun run() {
          inFlight.remove(this)
          if (!finished) {
            finished = true
            note("Spoken untranslated: no answer in time")
            done(text)
          }
        }
      }
    val finish = { result: CharSequence ->
      if (!finished) {
        finished = true
        handler.removeCallbacks(timeout)
        inFlight.remove(timeout)
        done(result)
      }
    }
    if (isLeftAsItIs(text)) {
      noteMarked(text)
      return finish(text)
    }
    inFlight += timeout
    handler.postDelayed(timeout, MAX_WAIT_MS)
    val waitForDownload = {
      handler.removeCallbacks(timeout)
      handler.postDelayed(timeout, MAX_DOWNLOAD_WAIT_MS)
      Unit
    }
    val withLanguage = { detection: Detection? ->
      if (detection != null && translates(detection.language)) {
        translate(plain, detection, notification, waitForDownload) { finish(it ?: text) }
      } else {
        note(
          when {
            detection == null -> "Language not identified"
            detection.language == NO_LANGUAGE -> "No language found"
            else -> "${detection.language}: ${untranslatedReason(detection.language)}"
          }
        )
        finish(text)
      }
    }
    val known = languages.get(plain)
    if (known != null) return withLanguage(known)
    engine.detect(plain) { detection ->
      if (detection != null) languages.put(plain, detection)
      if (!finished) withLanguage(detection)
    }
  }

  /** Gives [done] the translation of a notification's [text], as [process] does. */
  @VisibleForTesting
  internal fun translateNotification(text: CharSequence, done: (CharSequence) -> Unit) =
    process(text, notification = true, done)

  /**
   * Whether [text] is spoken as it is without identifying its language: it has fewer than
   * [MIN_LETTERS] letters, or its letters are marked with languages that aren't translated, apart
   * from fewer than [MIN_LETTERS] unmarked ones. Keyboards mark their keys with the keyboard's
   * language and SandFly marks phonetic words with theirs; identification of such short text is
   * unsure, and took the Gboard key "o, oscar" for another language. An app's own language, a
   * [LanguageSwitch.DefaultLanguageSpan], says what the app's controls are in, not what each text
   * is in, so text with it counts as unmarked.
   */
  private fun isLeftAsItIs(text: CharSequence): Boolean {
    if (letters(text.toString()) < MIN_LETTERS) return true
    if (text !is Spanned) return false
    var marked = 0
    var unmarked = 0
    var start = 0
    while (start < text.length) {
      val end = text.nextSpanTransition(start, text.length, LocaleSpan::class.java)
      val locale = markOf(text, start, end)
      val count = letters(text.substring(start, end))
      if (locale == null) {
        unmarked += count
      } else if (count > 0) {
        // A language translation doesn't know can't be translated from.
        val language = TranslationLanguages.normalize(locale.toLanguageTag())
        if (language != null && translates(language)) return false
        marked += count
      }
      start = end
    }
    return marked > 0 && unmarked < MIN_LETTERS
  }

  /** The language [text] is marked as from [start] to [end], or null when it has no mark. */
  private fun markOf(text: Spanned, start: Int, end: Int): Locale? =
    text.getSpans(start, end, LocaleSpan::class.java)
      .firstOrNull { it !is LanguageSwitch.DefaultLanguageSpan }
      ?.locale

  /** Whether text in [language] is translated: it isn't the target or a language left as it is. */
  private fun translates(language: String): Boolean =
    language != NO_LANGUAGE && untranslatedReason(language) == null

  /** Why text in [language] isn't translated, for the report notes, or null when it is. */
  private fun untranslatedReason(language: String): String? {
    val source = TranslationSettings.source(prefs)
    val target = TranslationSettings.target(prefs)
    return when {
      TranslationLanguages.same(language, target) -> "target language"
      source != null && !TranslationLanguages.same(language, source) -> "not the source language $source"
      TranslationSettings.untranslated(prefs).any { TranslationLanguages.same(it, language) } ->
        "left untranslated"
      else -> null
    }
  }

  /** Notes the languages [text] is marked with when it is left as it is for its marks. */
  private fun noteMarked(text: CharSequence) {
    if (text !is Spanned || letters(text.toString()) < MIN_LETTERS) return
    val marks =
      text.getSpans(0, text.length, LocaleSpan::class.java)
        .filter { it !is LanguageSwitch.DefaultLanguageSpan }
        .mapNotNull { it.locale?.toLanguageTag() }
        .distinct()
    note("Left as it is: marked ${marks.joinToString()}")
  }

  /**
   * Gives [done] the translation of [text] to speak, or null when it failed. A language model that
   * isn't downloaded is downloaded for text identified surely enough, and then a [notification]
   * waits for it, through [waitForDownload], and other speech is said again translated, when
   * nothing has been said since.
   */
  private fun translate(
    text: String,
    detection: Detection,
    notification: Boolean,
    waitForDownload: () -> Unit,
    done: (CharSequence?) -> Unit,
  ) {
    val from = detection.language
    val service = TranslationSettings.autoService(prefs, engine.onDeviceAvailable)
    val to = TranslationSettings.target(prefs)
    val key = translationKey(service, from, to, text)
    translations.get(key)?.let {
      LogUtils.d(TAG, "Speech translated from %s to %s, as before", from, to)
      note("$from to $to with ${service.id}: translated before")
      return done(spoken(it, to))
    }
    val downloads =
      when {
        !downloadsFor(text, detection) -> Translator.Downloads.NONE
        notification -> Translator.Downloads.WAIT
        else -> Translator.Downloads.START
      }
    val onDownloaded = { if (lastSeen == text) sayAgain(text, from) }
    engine.translate(text, service, from, to, downloads, onDownloaded) { result ->
      when (result) {
        is Translator.Result.Done -> {
          translations.put(key, result.translation.text)
          LogUtils.d(TAG, "Speech translated from %s to %s", from, to)
          note("$from to $to with ${service.id}: translated")
          done(spoken(result.translation.text, to))
        }
        is Translator.Result.Downloading -> {
          note("$from to $to with ${service.id}: downloading ${result.languages.joinToString()}")
          announceDownload(result.languages)
          if (downloads == Translator.Downloads.WAIT) waitForDownload()
        }
        is Translator.Result.Failed -> {
          val kind = result.failure.kind
          val language = if (kind == TranslationFailure.Kind.LANGUAGE) " ${result.failure.detail}" else ""
          note("$from to $to with ${service.id}: $kind$language, models $downloads")
          if (result.failure.kind == TranslationFailure.Kind.NOT_SET_UP) announceNotSetUp(service)
          else if (result.failure.kind != TranslationFailure.Kind.DOWNLOADING) {
            LogUtils.w(TAG, "Not translated: %s %s", result.failure.kind, result.failure.detail)
          }
          done(null)
        }
      }
    }
  }

  /**
   * Whether text in a language whose model isn't downloaded downloads it: text identified surely,
   * at once, and text identified less surely only once it is the second such text in the language,
   * so that one phrase taken for another language doesn't download a model.
   */
  private fun downloadsFor(text: String, detection: Detection): Boolean {
    if (detection.confidence >= SURE_CONFIDENCE && letters(text) >= SURE_LETTERS) return true
    val seen = sightings.getOrPut(detection.language) { mutableSetOf() }
    if (seen.size < DOWNLOAD_AFTER_TEXTS) seen += text.hashCode()
    return seen.size >= DOWNLOAD_AFTER_TEXTS
  }

  /** Says the translation of [text], which was said untranslated while its model downloaded. */
  private fun sayAgain(text: String, from: String) {
    val service = TranslationSettings.autoService(prefs, engine.onDeviceAvailable)
    val to = TranslationSettings.target(prefs)
    engine.translate(text, service, from, to, Translator.Downloads.NONE, {}) { result ->
      if (result !is Translator.Result.Done || lastSeen != text) return@translate
      translations.put(translationKey(service, from, to, text), result.translation.text)
      engine.speak(spoken(result.translation.text, to), history = true)
    }
  }

  private fun spoken(translation: String, to: String): CharSequence {
    if (!TranslationSettings.targetVoice(prefs)) return translation
    val text = SpannableString(translation)
    text.setSpan(LocaleSpan(Locale.forLanguageTag(to)), 0, text.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
    return text
  }

  /** Speaks the utterances at the front that are ready, in order. */
  private fun releaseReady() {
    while (pending.isNotEmpty()) {
      val first = pending.first()
      if (!first.done) return
      pending.removeFirst()
      if (!first.dropped) first.release.accept(first.result)
    }
  }

  /** Drops what newer speech interrupts: everything held that is not yet spoken, but notifications. */
  private fun dropPending() {
    val dropped = pending.filter { !it.uninterruptible }
    pending.removeAll { !it.uninterruptible }
    for (held in dropped) {
      held.dropped = true
      held.release.accept(null)
    }
    releaseReady()
  }

  private fun announceDownload(languages: List<String>) {
    if (!announcedDownloads.addAll(languages)) return
    val names = android.icu.text.ListFormatter.getInstance().format(languages.map { TranslationLanguages.name(it) })
    status(appContext.getString(R.string.translation_downloading, names))
  }

  private fun announceNotSetUp(service: TranslationService) {
    if (announcedNotSetUp) return
    announcedNotSetUp = true
    val name = appContext.getString(service.label)
    status(
      appContext.getString(
        if (service.needsKey) R.string.translation_error_no_key else R.string.translation_error_no_address,
        name,
      )
    )
  }

  private fun status(text: String) = engine.speak(text, history = false)

  @VisibleForTesting
  internal fun close() {
    handler.removeCallbacksAndMessages(null)
    // What is held is spoken untranslated, so that nothing waiting for it is left waiting.
    val held = pending.toList()
    pending.clear()
    for (item in held) if (!item.done) item.release.accept(item.text)
    // Translations under way end untranslated too, such as notifications, which are read then.
    val translating = inFlight.toList()
    inFlight.clear()
    translating.forEach { it.run() }
    engine.close()
  }

  /** Identifies languages and translates. Callbacks come on the main thread. */
  internal interface Engine {
    val onDeviceAvailable: Boolean

    /** The language of [text], [NO_LANGUAGE] when it has none, or null when it can't be told now. */
    fun detect(text: String, done: (Detection?) -> Unit)

    /** Translates [text], as [Translator.translateNow] does. */
    fun translate(
      text: String,
      service: TranslationService,
      from: String,
      to: String,
      downloads: Translator.Downloads,
      onDownloaded: () -> Unit,
      done: (Translator.Result) -> Unit,
    )

    /** Says [text], which is never translated; in the speech history when [history]. */
    fun speak(text: CharSequence, history: Boolean)

    fun close()
  }

  /** A language, and how sure its identification was, from 0 to 1. */
  internal data class Detection(val language: String, val confidence: Float)

  /** ML Kit language identification on the phone, and [Translator]. */
  private class PhoneEngine(context: Context) : Engine {
    private val translator = Translator(context)
    private var identifier: LanguageIdentifier? = null
    override val onDeviceAvailable = OnDeviceTranslations.isAvailable

    override fun detect(text: String, done: (Detection?) -> Unit) {
      val client =
        identifier
          ?: try {
            RemoteLanguageIdentifier(MIN_CONFIDENCE).also { identifier = it }
          } catch (e: IllegalStateException) {
            LogUtils.w(TAG, "No language identification: %s", e)
            null
          }
      if (client == null) return done(null)
      client
        .identifyPossibleLanguages(text)
        .addOnSuccessListener { found ->
          val best = found.maxByOrNull { it.confidence }
          val code = best?.languageTag.orEmpty()
          // Romanized text, such as "ja-Latn", is not in its language's script.
          val language = (if (code.endsWith("-Latn")) null else TranslationLanguages.normalize(code)) ?: NO_LANGUAGE
          done(Detection(language, if (language == NO_LANGUAGE) 0f else best!!.confidence))
        }
        .addOnFailureListener { e ->
          // Google Play services downloads language identification when it is first asked for.
          if ((e as? MlKitException)?.errorCode != MlKitException.UNAVAILABLE) {
            LogUtils.w(TAG, "Language not identified: %s", e)
          }
          done(null)
        }
    }

    override fun translate(
      text: String,
      service: TranslationService,
      from: String,
      to: String,
      downloads: Translator.Downloads,
      onDownloaded: () -> Unit,
      done: (Translator.Result) -> Unit,
    ) = translator.translateNow(text, service, from, to, downloads, onDownloaded, done)

    override fun speak(text: CharSequence, history: Boolean) {
      val flags = if (history) 0 else FeedbackItem.FLAG_FORCE_FEEDBACK_ALL or FeedbackItem.FLAG_NO_HISTORY
      SandFlyService.getInstance()
        ?.speechController
        ?.speak(
          text,
          EVENT_ID_UNTRACKED,
          SpeechController.SpeakOptions.create()
            .setQueueMode(SpeechController.QUEUE_MODE_QUEUE)
            .setFlags(flags)
            .setSpeechParams(untranslated()),
        )
    }

    override fun close() {
      translator.shutdown()
      identifier?.close()
      identifier = null
    }
  }

  companion object {
    private const val TAG = "AutomaticTranslation"
    internal const val NO_LANGUAGE = ""
    /** Shorter text, such as a letter typed, is spoken as it is. */
    private const val MIN_LETTERS = 3
    /** Identification has to be this sure, since translating the target language garbles it. */
    private const val MIN_CONFIDENCE = 0.7f
    /** Speech is spoken untranslated when its translation takes longer. */
    private const val MAX_WAIT_MS = 3_000L
    /** How long a notification waits for a language model that downloads for it. */
    private const val MAX_DOWNLOAD_WAIT_MS = 30_000L
    /** Identification this sure, of text this long, downloads a language model at once. */
    private const val SURE_CONFIDENCE = 0.9f
    private const val SURE_LETTERS = 12
    private const val MAX_LANGUAGES = 500
    private const val MAX_TRANSLATIONS = 300
    /** How many less surely identified texts in a language download its on-device model. */
    private const val DOWNLOAD_AFTER_TEXTS = 2

    private var instance: AutomaticTranslation? = null

    /** The settings last noted by [update]. */
    private var notedSettings: String? = null

    /**
     * Starts or stops translation as the switches say: Automatic translation takes all speech,
     * Translate notifications only notifications. Main thread only.
     */
    @JvmStatic
    fun update(context: Context) {
      val prefs = SharedPreferencesUtils.getSharedPreferences(context)
      val auto = TranslationSettings.auto(prefs)
      noteSettings(prefs, auto)
      if (!auto && !TranslationSettings.notifications(prefs)) return stop()
      val translation =
        instance ?: AutomaticTranslation(context, PhoneEngine(context.applicationContext)).also { instance = it }
      SpeechControllerImpl.setSpeechHold(if (auto) translation else null)
    }

    /** Whether notifications are translated: Automatic translation or Translate notifications is on. */
    @JvmStatic
    fun translatesNotifications(): Boolean = instance != null

    /**
     * Gives [done] the translation of [text], or [text] itself when it isn't translated or
     * translation is off, on the main thread. For notifications, which are translated before they
     * are queued.
     */
    @JvmStatic
    fun translate(text: CharSequence, done: (CharSequence) -> Unit) {
      val translation = instance ?: return done(text)
      translation.translateNotification(text) { spoken ->
        if (spoken !== text) EventSounds.play(R.id.speech_translated)
        done(spoken)
      }
    }

    @JvmStatic
    fun stop() {
      SpeechControllerImpl.setSpeechHold(null)
      instance?.close()
      instance = null
    }

    /** Speech parameters for speech that is never translated, such as translations. */
    @JvmStatic
    fun untranslated(): Bundle = Bundle().apply { putBoolean(SpeechControllerImpl.SPEECH_PARAM_RELEASED, true) }

    fun letters(text: String): Int = text.count { it.isLetter() }

    private fun note(text: String) = ReportNotes.translation.add(text)

    private fun noteSettings(prefs: SharedPreferences, auto: Boolean) {
      val untranslated = TranslationSettings.untranslated(prefs)
      val settings =
        "Automatic translation ${if (auto) "on" else "off"}, " +
          "Translate notifications ${if (TranslationSettings.notifications(prefs)) "on" else "off"}, " +
          "service ${TranslationSettings.autoService(prefs, OnDeviceTranslations.isAvailable).id}, " +
          "source ${TranslationSettings.source(prefs) ?: TranslationSettings.DETECT}, " +
          "target ${TranslationSettings.target(prefs)}, " +
          "left untranslated: ${if (untranslated.isEmpty()) "none" else untranslated.sorted().joinToString()}"
      if (settings == notedSettings) return
      notedSettings = settings
      note(settings)
    }

    fun translationKey(service: TranslationService, from: String, to: String, text: String): String =
      "${service.id}|$from|$to|$text"
  }
}
