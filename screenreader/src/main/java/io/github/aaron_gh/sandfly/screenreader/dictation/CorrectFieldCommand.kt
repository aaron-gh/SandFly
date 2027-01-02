/*
 * Copyright 2027 SandFly contributors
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

import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.screenreader.Feedback
import io.github.aaron_gh.sandfly.screenreader.Feedback.EditText.Action.SET_TEXT
import io.github.aaron_gh.sandfly.screenreader.Pipeline
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.SandFlyService
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.progress.DefaultProgressToneProvider
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.progress.ProgressTonePlayer
import io.github.aaron_gh.sandfly.screenreader.report.AiResponseReport
import io.github.aaron_gh.sandfly.screenreader.translation.TranslateFieldCommand
import io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoUtils
import io.github.aaron_gh.sandfly.utils.Performance.EVENT_ID_UNTRACKED
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import io.github.aaron_gh.sandfly.utils.output.FeedbackItem
import io.github.aaron_gh.sandfly.utils.output.SpeechController
import io.github.aaron_gh.sandfly.utils.output.SpeechController.SpeakOptions
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils
import java.text.NumberFormat
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.RejectedExecutionException

/**
 * The Correct text field with AI command: replaces the text of a text field, or the selected text
 * in it, with its spelling and grammar corrected by the AI service for dictation, in the text's own
 * language. Done again while the correction is still the field's text, with nothing selected, it
 * puts back the text from before. Password fields are never sent. Main thread only.
 */
class CorrectFieldCommand(
  private val service: SandFlyService,
  private val pipeline: Pipeline.FeedbackReturner,
) {
  private val prefs = SharedPreferencesUtils.getSharedPreferences(service)
  private val handler = Handler(Looper.getMainLooper())
  /** Asks the AI service, one request at a time; made when first used. */
  private var worker: ExecutorService? = null
  private val tones =
    ProgressTonePlayer(
      DefaultProgressToneProvider(),
      { tone -> pipeline.returnFeedback(EVENT_ID_UNTRACKED, tone.tone) },
      { TONES_MS },
      {},
    )
  /** Counts runs, so that the answer for one that was replaced or given up is dropped. */
  private var run = 0
  /** Gives up on the answer when the AI service takes too long, or null when none is awaited. */
  private var giveUp: Runnable? = null
  /** The last correction put in a field. */
  private var last: Replacement? = null

  private class Replacement(
    val field: AccessibilityNodeInfoCompat,
    val before: String,
    val after: String,
  )

  /** Corrects the text of [field]. Returns false, after saying why, when it can't. */
  fun correct(field: AccessibilityNodeInfoCompat?): Boolean {
    val id = ++run
    stopWaiting()
    if (field == null || !AccessibilityNodeInfoUtils.isEditField(field)) {
      return refuse(R.string.not_editable)
    }
    // A password is never sent.
    if (field.isPassword) return refuse(R.string.granular_editing_password)
    field.refresh()
    val text = textOf(field)
    val selected = field.textSelectionStart != field.textSelectionEnd
    last?.let {
      if (!selected && it.field == field && it.after == text) {
        last = null
        if (!setText(field, it.before, it.before.length)) return refuse(R.string.dictation_field_gone)
        say(service.getString(R.string.correct_field_undone))
        return true
      }
    }
    val range =
      TranslateFieldCommand.rangeToTranslate(text, field.textSelectionStart, field.textSelectionEnd)
        ?: return refuse(R.string.correct_field_nothing)
    if (range.last - range.first >= MAX_TEXT) {
      val limit = NumberFormat.getInstance().format(MAX_TEXT)
      say(service.getString(R.string.correct_field_too_long, limit))
      return false
    }
    // Only an AI service that the user set up, or On-device AI.
    val corrector =
      DictationSettings.correctingService(service, prefs)
        ?: return refuse(R.string.ai_service_not_set_up)
    val source = text.substring(range)
    val prompt = prompt(source)
    val executor =
      worker
        ?: Executors.newSingleThreadExecutor { Thread(it, "field-correction").apply { isDaemon = true } }
          .also { worker = it }
    val timeout = Runnable {
      if (id != run) return@Runnable
      run++
      giveUp = null
      tones.stop()
      LogUtils.w(TAG, "No correction in time")
      say(service.getString(R.string.correct_field_failed))
    }
    try {
      executor.execute {
        val start = SystemClock.elapsedRealtime()
        val answer =
          try {
            AiCorrections.ask(service, prefs, corrector, prompt, GEMINI_TIMEOUT_MS).also {
              LogUtils.i(TAG, "%s answered in %d ms", corrector, SystemClock.elapsedRealtime() - start)
            }
          } catch (e: Exception) {
            LogUtils.w(TAG, "No correction: %s", e)
            null
          } catch (e: OutOfMemoryError) {
            LogUtils.w(TAG, "No correction: %s", e)
            null
          }
        handler.post {
          if (id != run) return@post
          stopWaiting()
          AiResponseReport.record(answer)
          replace(field, text, range, source, answer)
        }
      }
    } catch (e: RejectedExecutionException) {
      LogUtils.w(TAG, "Not asked: %s", e)
      return refuse(R.string.correct_field_failed)
    }
    giveUp = timeout
    handler.postDelayed(timeout, timeoutMs(corrector))
    tones.play(/* playTone= */ true, /* delayPlayTone= */ false)
    return true
  }

  fun shutdown() {
    run++
    last = null
    stopWaiting()
    worker?.shutdown()
    worker = null
  }

  private fun stopWaiting() {
    giveUp?.let { handler.removeCallbacks(it) }
    giveUp = null
    tones.stop()
  }

  private fun replace(
    field: AccessibilityNodeInfoCompat,
    text: String,
    range: IntRange,
    source: String,
    answer: String?,
  ) {
    val corrected = answer?.let { AiDictation.cleanUp(it) }
    if (corrected == null || !AiDictation.isCorrection(source, corrected)) {
      if (corrected != null) {
        LogUtils.w(
          TAG,
          "Answer isn't a correction: %d characters for %d",
          corrected.length,
          source.length,
        )
      }
      say(service.getString(R.string.correct_field_failed))
      return
    }
    if (corrected == source) {
      say(service.getString(R.string.correct_field_unchanged))
      return
    }
    if (!field.refresh() || field.isPassword) {
      refuse(R.string.dictation_field_gone)
      return
    }
    if (textOf(field) != text) {
      refuse(R.string.translation_field_changed)
      return
    }
    val after = text.replaceRange(range, corrected)
    if (!setText(field, after, range.first + corrected.length)) {
      refuse(R.string.dictation_field_gone)
      return
    }
    last = Replacement(field, text, after)
    say(service.getString(R.string.correct_field_done))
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
    say(service.getString(message))
    return false
  }

  private fun say(text: String) {
    pipeline.returnFeedback(
      EVENT_ID_UNTRACKED,
      Feedback.speech(
        text,
        SpeakOptions.create()
          .setQueueMode(SpeechController.QUEUE_MODE_INTERRUPT)
          .setFlags(FeedbackItem.FLAG_NO_HISTORY or FeedbackItem.FLAG_FORCE_FEEDBACK_ALL),
      ),
    )
  }

  internal companion object {
    private const val TAG = "CorrectFieldCommand"
    /** The most characters sent at once, as for Translate text field. */
    const val MAX_TEXT = 5_000
    /** How long progress tones play at most. */
    private const val TONES_MS = 10 * 60_000L
    /** How long each Gemini model gets before the next is asked. */
    private const val GEMINI_TIMEOUT_MS = 30_000
    /** The answer is given up after this long. */
    private const val TIMEOUT_MS = 60_000L
    /** A model on the phone is slower than one in the cloud. */
    private const val DEVICE_TIMEOUT_MS = 120_000L

    fun timeoutMs(corrector: String): Long =
      if (corrector == DictationSettings.AI_DEVICE) DEVICE_TIMEOUT_MS else TIMEOUT_MS

    /** What the model is asked to do with the text. */
    const val INSTRUCTIONS =
      "Correct the spelling, grammar and punctuation of the text below, in the language it is " +
        "written in. Keep its meaning, wording, line breaks and formatting otherwise. Don't " +
        "translate, answer, add to or explain it. If it needs no correction, reply with it " +
        "unchanged. Reply with the corrected text only."

    /** Asks a model to correct [text], which is put between triple quotes. */
    fun prompt(text: String): String =
      INSTRUCTIONS + "\n\nText:\n\"\"\"" + text.replace("\"\"\"", "'''") + "\"\"\""
  }
}
