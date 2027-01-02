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

import android.icu.text.ListFormatter
import android.text.SpannableString
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.LocaleSpan
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoUtils
import io.github.aaron_gh.sandfly.utils.ClipboardHistory
import io.github.aaron_gh.sandfly.screenreader.SandFlyService
import io.github.aaron_gh.sandfly.screenreader.granularediting.GranularEditing
import io.github.aaron_gh.sandfly.screenreader.translation.TranslationFailure.Kind
import io.github.aaron_gh.sandfly.utils.Performance.EVENT_ID_UNTRACKED
import io.github.aaron_gh.sandfly.utils.Role
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import io.github.aaron_gh.sandfly.utils.SpannableUtils
import io.github.aaron_gh.sandfly.utils.output.EmojiSpeech
import io.github.aaron_gh.sandfly.utils.output.FeedbackItem
import io.github.aaron_gh.sandfly.utils.output.SpeechController
import java.util.Locale

/**
 * The Translate last spoken phrase gesture action: translates the text of the focused text field,
 * or otherwise what SandFly said last, as Translation settings say, and speaks the translation.
 * Done again right after, it translates the same text again rather than the translation, so that a
 * change of language in between takes effect.
 */
class TranslateCommand(private val service: SandFlyService) {
  private val prefs = SharedPreferencesUtils.getSharedPreferences(service)
  private var translator: Translator? = null

  /** The text last translated, and what was spoken for its translation. */
  private var original: String? = null
  private var spoken: String? = null
  /** The last translation, and the settings and text it was made with. */
  private var cached: Translation? = null
  private var cachedFor: String? = null
  /**
   * The last message about translating, and the last spoken phrase before it, which is translated
   * in its place.
   */
  private var statusSpoken: String? = null
  private var statusSource = ""

  /** Translates the text of the text field [focus], or the last spoken phrase if there is none. */
  fun translateLast(focus: AccessibilityNodeInfoCompat?) {
    val field = fieldTextToTranslate(focus)
    val text = field ?: lastSpokenText()
    val again = field == null && text.isNotEmpty() && (text == spoken || text == cached?.text)
    val source = if (again) original ?: text else text
    if (source.isEmpty()) return status(service.getString(R.string.translation_nothing))
    val translator = translator ?: Translator(service).also { translator = it }
    val key = settingsKey(translator.service()) + "\n" + source
    cached?.let { if (key == cachedFor) return speak(source, it) }
    translator.translate(source) { result ->
      when (result) {
        is Translator.Result.Done -> {
          cached = result.translation
          cachedFor = key
          speak(source, result.translation)
        }
        else -> report(result)
      }
    }
  }

  /** Says why there is no translation, or not yet. */
  internal fun report(result: Translator.Result) {
    when (result) {
      is Translator.Result.Done -> {}
      is Translator.Result.Downloading ->
        status(service.getString(R.string.translation_downloading, names(result.languages)))
      is Translator.Result.Failed -> status(failureText(result.failure, result.service))
    }
  }

  fun shutdown() {
    translator?.shutdown()
    translator = null
  }

  private fun speak(source: String, translation: Translation) {
    if (TranslationLanguages.same(translation.from, translation.to) && translation.text == source) {
      return status(service.getString(R.string.translation_already_in, TranslationLanguages.name(translation.to)))
    }
    val text = inTargetVoice(translation)
    val speech = SpannableStringBuilder()
    val from = translation.from
    if (TranslationSettings.saySource(prefs) && from != null) {
      speech.append(service.getString(R.string.translation_from, TranslationLanguages.name(from))).append(' ')
    }
    speech.append(text)
    original = source
    spoken = speech.toString()
    if (TranslationSettings.copy(prefs)) {
      ClipboardHistory.copy(service, translation.text)
    }
    say(speech)
  }

  /** The text of [translation], marked with its language when the voice follows it. */
  internal fun inTargetVoice(translation: Translation): CharSequence {
    val text = SpannableString(translation.text)
    if (TranslationSettings.targetVoice(prefs)) {
      text.setSpan(LocaleSpan(Locale.forLanguageTag(translation.to)), 0, text.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
    }
    return text
  }

  /**
   * Speaks [text], which isn't translated, and keeps it in the speech history, so that Repeat, Spell
   * and Copy last spoken phrase have it.
   */
  internal fun say(text: CharSequence) {
    service.speechController.speak(text, EVENT_ID_UNTRACKED, options(FeedbackItem.FLAG_FORCE_FEEDBACK_ALL))
  }

  /**
   * Speaks a message about translating, such as why a translation failed. It is kept in the speech
   * history, so that Repeat, Spell and Copy last spoken phrase have it; translating right after it
   * translates the last spoken phrase before it instead.
   */
  internal fun status(text: String) {
    statusSource = lastSpokenText()
    statusSpoken = text.trim()
    service.speechController.speak(text, EVENT_ID_UNTRACKED, options(FeedbackItem.FLAG_FORCE_FEEDBACK_ALL))
  }

  /**
   * The last spoken phrase as it was on screen, such as emoji, not the words speech used for it, as
   * Copy does; for the last message about translating, the last spoken phrase before it.
   */
  private fun lastSpokenText(): String {
    val last = service.speechController.lastUtterance
    val text =
      last
        ?.let { EmojiSpeech.restoreOriginalText(SpannableUtils.getCopyableText(it.aggregateText)) }
        ?.toString()
        ?.trim()
        .orEmpty()
    return textInPlaceOfStatus(text, statusSpoken, statusSource)
  }

  private fun options(flags: Int): SpeechController.SpeakOptions =
    SpeechController.SpeakOptions.create()
      .setQueueMode(SpeechController.QUEUE_MODE_INTERRUPT)
      .setFlags(flags)
      .setSpeechParams(AutomaticTranslation.untranslated())

  private fun settingsKey(translationService: TranslationService): String =
    listOf(
        translationService.id,
        TranslationSettings.source(prefs),
        TranslationSettings.target(prefs),
        TranslationSettings.secondTarget(prefs),
      )
      .joinToString("|")

  private fun names(languages: List<String>): String =
    ListFormatter.getInstance().format(languages.map { TranslationLanguages.name(it) })

  private fun failureText(failure: TranslationFailure, translationService: TranslationService): String {
    val name = service.getString(translationService.label)
    return when (failure.kind) {
      Kind.NOT_SET_UP ->
        when {
          translationService == TranslationService.AI -> service.getString(R.string.ai_service_not_set_up)
          translationService.needsKey -> service.getString(R.string.translation_error_no_key, name)
          else -> service.getString(R.string.translation_error_no_address, name)
        }
      Kind.CONNECTION ->
        if (translationService == TranslationService.ON_DEVICE) service.getString(R.string.translation_error_download)
        else service.getString(R.string.translation_error_connection, name)
      Kind.API_KEY -> service.getString(R.string.translation_error_api_key, name)
      Kind.QUOTA -> service.getString(R.string.translation_error_quota, name)
      Kind.LANGUAGE ->
        service.getString(R.string.translation_error_language, name, TranslationLanguages.name(failure.detail))
      Kind.NOT_DETECTED -> service.getString(R.string.translation_error_not_detected)
      Kind.DOWNLOADING -> service.getString(R.string.translation_error_downloading)
      Kind.DETECTION_DOWNLOADING -> service.getString(R.string.translation_error_detection_downloading)
      Kind.OTHER ->
        when {
          // The AI service's failures come in words already, as Describe image speaks them.
          translationService == TranslationService.AI && failure.detail.isNotEmpty() -> failure.detail
          failure.detail.isEmpty() -> service.getString(R.string.translation_error, name)
          else -> service.getString(R.string.translation_error_details, name, failure.detail)
        }
    }
  }

  internal companion object {
    /**
     * [last], the last spoken phrase, or [statusSource] when [last] is the message about
     * translating [statusSpoken].
     */
    fun textInPlaceOfStatus(last: String, statusSpoken: String?, statusSource: String): String =
      if (last.isNotEmpty() && last == statusSpoken) statusSource else last

    /**
     * The text typed in [node], or null when [node] isn't a text field, is a password field, shows
     * only its hint or nothing, or may include its label. Telling text from a label takes moving
     * the cursor, which would be spoken and interrupt the translation.
     */
    fun fieldTextToTranslate(node: AccessibilityNodeInfoCompat?): String? {
      if (node == null || node.isPassword) return null
      if (!node.isEditable && Role.getRole(node) != Role.ROLE_EDIT_TEXT) return null
      if (node.isShowingHintText || AccessibilityNodeInfoUtils.isEmptyEditTextRegardlessOfHint(node)) return null
      if (GranularEditing.mayHaveLabel(node)) return null
      return node.text?.toString()?.trim()?.ifEmpty { null }
    }
  }
}
