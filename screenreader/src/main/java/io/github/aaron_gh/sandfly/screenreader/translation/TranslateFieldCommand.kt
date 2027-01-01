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

import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.screenreader.Feedback
import io.github.aaron_gh.sandfly.screenreader.Feedback.EditText.Action.SET_TEXT
import io.github.aaron_gh.sandfly.screenreader.Pipeline
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.SandFlyService
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.AiUse
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.local.LocalModelManager
import io.github.aaron_gh.sandfly.screenreader.contextmenu.ListMenuManager
import io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoUtils
import io.github.aaron_gh.sandfly.utils.Performance.EVENT_ID_UNTRACKED
import io.github.aaron_gh.sandfly.utils.Performance.EventId
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import java.text.NumberFormat

/**
 * The Translate text field command: replaces the text of a text field, or the selected text in it,
 * with its translation by the Translation service, into the language of Translate text fields into.
 * Done again while the translation is still the field's text, with nothing selected, it puts back
 * the text from before. Main thread only.
 */
class TranslateFieldCommand(
  private val service: SandFlyService,
  private val pipeline: Pipeline.FeedbackReturner,
  private val menuManager: ListMenuManager,
  private val translateCommand: TranslateCommand,
) {
  private val prefs = SharedPreferencesUtils.getSharedPreferences(service)
  private var translator: Translator? = null
  /** Counts runs, so that the translation of one that was replaced is dropped. */
  private var run = 0
  /** The last translation put in a field. */
  private var last: Replacement? = null
  /** The languages chosen from the list since SandFly started, the last one first. */
  private val recent = mutableListOf<String>()

  private class Replacement(
    val field: AccessibilityNodeInfoCompat,
    val before: String,
    val after: String,
  )

  /** Translates the text of [field]. Returns false, after saying why, when it can't. */
  fun translate(field: AccessibilityNodeInfoCompat?, eventId: EventId?): Boolean {
    val id = ++run
    if (field == null || !AccessibilityNodeInfoUtils.isEditField(field)) {
      return refuse(R.string.not_editable)
    }
    if (field.isPassword) return refuse(R.string.granular_editing_password)
    field.refresh()
    val text = textOf(field)
    val selected = field.textSelectionStart != field.textSelectionEnd
    last?.let {
      if (!selected && it.field == field && it.after == text) {
        last = null
        if (!setText(field, it.before, it.before.length)) return refuse(R.string.dictation_field_gone)
        translateCommand.status(service.getString(R.string.translation_field_undone))
        return true
      }
    }
    val range =
      rangeToTranslate(text, field.textSelectionStart, field.textSelectionEnd)
        ?: return refuse(R.string.translation_nothing)
    if (range.last - range.first >= TranslationApis.MAX_TEXT) {
      val limit = NumberFormat.getInstance().format(TranslationApis.MAX_TEXT)
      translateCommand.status(service.getString(R.string.translation_field_too_long, limit))
      return false
    }
    val translator = translator ?: Translator(service).also { translator = it }
    val to = TranslationSettings.fieldTarget(prefs)
    if (to != null) {
      translate(translator, id, field, text, range, to)
      return true
    }
    val languages = languages(translator)
    return menuManager.showChoices(
      service.getString(R.string.title_pref_translation_target),
      languages.map { TranslationLanguages.name(it) },
      { index ->
        val chosen = languages[index]
        recent.remove(chosen)
        recent.add(0, chosen)
        if (id == run) translate(translator, id, field, text, range, chosen)
      },
      eventId ?: EVENT_ID_UNTRACKED,
    )
  }

  fun shutdown() {
    run++
    last = null
    translator?.shutdown()
    translator = null
  }

  /** The languages the Translation service translates into, those chosen before first. */
  private fun languages(translator: Translator): List<String> {
    val chosen = translator.service()
    val supported =
      if (chosen == TranslationService.ON_DEVICE) OnDeviceTranslations.get()?.languages
      else
        TranslationLanguages.offered(
          chosen,
          LocalModelManager.get(service).answersRequests(AiUse.TRANSLATION),
        )
    val sorted = TranslationLanguages.sorted(supported)
    return recent.filter { it in sorted } + (sorted - recent.toSet())
  }

  private fun translate(
    translator: Translator,
    id: Int,
    field: AccessibilityNodeInfoCompat,
    text: String,
    range: IntRange,
    to: String,
  ) {
    val source = text.substring(range)
    translator.translateTo(source, /* from= */ null, to) { result ->
      if (id != run) return@translateTo
      if (result is Translator.Result.Done) replace(field, text, range, source, result.translation)
      else translateCommand.report(result)
    }
  }

  private fun replace(
    field: AccessibilityNodeInfoCompat,
    text: String,
    range: IntRange,
    source: String,
    translation: Translation,
  ) {
    val translated = translation.text.trim()
    if (translated.isEmpty()) return translateCommand.status(service.getString(R.string.translation_nothing))
    if (translated == source) {
      val language = TranslationLanguages.name(translation.to)
      return translateCommand.status(service.getString(R.string.translation_already_in, language))
    }
    if (!field.refresh() || field.isPassword) {
      refuse(R.string.dictation_field_gone)
      return
    }
    if (textOf(field) != text) {
      refuse(R.string.translation_field_changed)
      return
    }
    val after = text.replaceRange(range, translated)
    if (!setText(field, after, range.first + translated.length)) {
      refuse(R.string.dictation_field_gone)
      return
    }
    last = Replacement(field, text, after)
    translateCommand.say(translateCommand.inTargetVoice(translation))
  }

  /** The text typed in [field], without its hint or label. */
  private fun textOf(field: AccessibilityNodeInfoCompat): String =
    if (
      field.isShowingHintText || AccessibilityNodeInfoUtils.isEmptyEditTextRegardlessOfHint(field)
    ) {
      ""
    } else {
      service.typedText(field)
    }

  private fun setText(field: AccessibilityNodeInfoCompat, text: String, cursor: Int): Boolean =
    pipeline.returnFeedback(
      EVENT_ID_UNTRACKED,
      Feedback.edit(field, SET_TEXT).setText(text).setCursorIndex(cursor),
    )

  private fun refuse(message: Int): Boolean {
    translateCommand.status(service.getString(message))
    return false
  }

  internal companion object {
    /**
     * What is translated in [text]: the selection, or all of it when nothing is selected, without
     * the white space around it. Null when that is empty.
     */
    fun rangeToTranslate(text: String, selectionStart: Int, selectionEnd: Int): IntRange? {
      var start = minOf(selectionStart, selectionEnd)
      var end = maxOf(selectionStart, selectionEnd)
      if (start < 0 || start == end) {
        start = 0
        end = text.length
      }
      end = minOf(end, text.length)
      while (start < end && text[start].isWhitespace()) start++
      while (end > start && text[end - 1].isWhitespace()) end--
      return if (start < end) start until end else null
    }
  }
}
