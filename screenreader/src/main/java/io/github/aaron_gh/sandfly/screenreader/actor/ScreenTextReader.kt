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

package io.github.aaron_gh.sandfly.screenreader.actor

import android.accessibilityservice.AccessibilityService
import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.Rect
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.Base64
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils
import io.github.aaron_gh.sandfly.screenreader.Feedback
import io.github.aaron_gh.sandfly.screenreader.Pipeline
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.AiTextRequests
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.AiUse
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.DataFieldUtils
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.GeminiActor
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.local.LocalModelManager
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.progress.DefaultProgressToneProvider
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.progress.ProgressTonePlayer
import io.github.aaron_gh.sandfly.utils.NetworkUtils
import io.github.aaron_gh.sandfly.utils.Performance.EVENT_ID_UNTRACKED
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import io.github.aaron_gh.sandfly.utils.ocr.LanguageTextRecognizer
import io.github.aaron_gh.sandfly.utils.ocr.OcrController
import io.github.aaron_gh.sandfly.utils.ocr.TesseractOcr
import io.github.aaron_gh.sandfly.utils.ocr.TesseractRecognizer
import io.github.aaron_gh.sandfly.utils.output.FeedbackItem
import io.github.aaron_gh.sandfly.utils.output.LanguageSwitch
import io.github.aaron_gh.sandfly.utils.output.SpeechController.SpeakOptions
import java.util.Locale

/**
 * Read text in image and Read text on screen: take a screenshot of the focused item or of the
 * screen and speak the text in it, in reading order. The text is recognized on the device, as for
 * automatic text recognition, with the Tesseract models, such as Arabic or Cyrillic, that are
 * downloaded. The AI service for descriptions transcribes the image instead when nothing usable is
 * recognized, or first when a language in use is written in a script the device can't read, such
 * as Arabic without its model. It is asked only
 * when on-device AI answers or the user has agreed to send images or screenshots to it, as Describe
 * image and Describe screen ask. Main thread only.
 */
class ScreenTextReader(
  private val service: AccessibilityService,
  private val pipeline: Pipeline.FeedbackReturner,
) {
  private val handler = Handler(Looper.getMainLooper())
  private var recognizer: LanguageTextRecognizer? = null
  private var ai: AiTextRequests? = null
  private val tones =
    ProgressTonePlayer(
      DefaultProgressToneProvider(),
      { tone -> pipeline.returnFeedback(EVENT_ID_UNTRACKED, tone.tone) },
      { GeminiActor.keepWaitingTimeMs(service) },
      ::onTimeout,
    )

  // Counts the reads; the screenshot and results of an earlier one are dropped.
  private var generation = 0
  private var closed = false

  /**
   * Reads the text in the image of [node], or on the whole screen when [wholeScreen] is true.
   * Returns false when no screenshot is taken.
   */
  fun read(node: AccessibilityNodeInfoCompat?, wholeScreen: Boolean): Boolean {
    if (closed) return false
    // The screenshot being taken is for the read that asked for it.
    if (ImageSharer.isCapturing()) return true
    val id = ++generation
    stopAi()
    return ImageSharer.capture(service, node, wholeScreen, ::speak) { screenshot, bounds ->
      if (id != generation) {
        screenshot.recycle()
      } else {
        crop(id, screenshot, bounds, wholeScreen)
      }
    }
  }

  /** Stops the request that is running and drops what comes after. */
  fun shutdown() {
    closed = true
    generation++
    stopAi()
    recognizer?.close()
    recognizer = null
  }

  /**
   * Crops [screenshot] and copies it out of graphics memory on its own thread, as both take a
   * while for a hardware bitmap. Text recognition and JPEG compression read the copy.
   */
  private fun crop(id: Int, screenshot: Bitmap, bounds: Rect?, wholeScreen: Boolean) {
    Thread(
        {
          var part: Bitmap? = null
          var image: Bitmap? = null
          try {
            part = ImageSharer.crop(screenshot, bounds)
            image = part?.let { software(it) }
          } catch (e: Throwable) {
            // Such as an OutOfMemoryError, which would otherwise stop SandFly.
            LogUtils.w(TAG, "Screenshot not cropped: %s", e)
          } finally {
            if (part != null && part !== image && part !== screenshot) part.recycle()
            if (image !== screenshot) screenshot.recycle()
          }
          val cropped = image
          handler.post {
            when {
              id != generation -> cropped?.recycle()
              cropped == null -> speak(service.getString(R.string.share_image_failed))
              else -> recognize(id, cropped, wholeScreen)
            }
          }
        },
        TAG,
      )
      .start()
  }

  /** Returns [image], or a copy of it in memory when it is a hardware bitmap. */
  private fun software(image: Bitmap): Bitmap =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && image.config == Bitmap.Config.HARDWARE) {
      image.copy(Bitmap.Config.ARGB_8888, /* isMutable= */ false) ?: image
    } else {
      image
    }

  private fun recognize(id: Int, image: Bitmap, wholeScreen: Boolean) {
    if (TextReading.asksAiFirst(languagesInUse(), ::tesseractRead, aiAvailable(wholeScreen))) {
      askAi(id, image)
      return
    }
    val recognizer = recognizer ?: LanguageTextRecognizer(service).also { recognizer = it }
    // The image stays as it is until recognition ends. The listener runs on the main thread.
    recognizer.process(image, /* rotation= */ 0).addOnCompleteListener { task ->
      if (id != generation) {
        image.recycle()
        return@addOnCompleteListener
      }
      val text =
        if (task.isSuccessful) {
          OcrController.getTextFromBlocks(
            OcrController.ocrResultToSortedList(task.result.textBlocks),
            TextReading.MIN_CONFIDENCE,
          )
        } else {
          LogUtils.w(TAG, "Text not recognized: %s", task.exception)
          null
        }
      when (TextReading.next(text, aiAvailable(wholeScreen))) {
        TextReading.Next.SPEAK -> {
          image.recycle()
          speak(text.orEmpty())
        }
        TextReading.Next.ASK_AI -> askAi(id, image)
        TextReading.Next.NO_TEXT -> {
          image.recycle()
          speak(service.getString(R.string.read_text_none))
        }
      }
    }
  }

  /** Has the AI service for descriptions transcribe [image], which this recycles. */
  private fun askAi(id: Int, image: Bitmap) {
    val requests =
      ai ?: AiTextRequests(service, use = AiUse.DESCRIPTIONS, announce = ::speak).also { ai = it }
    tones.play(/* playTone= */ true, /* delayPlayTone= */ false)
    DataFieldUtils.encodeImageInBackground(image, /* recycle= */ true) { jpeg ->
      if (id != generation) return@encodeImageInBackground
      if (jpeg == null) {
        tones.stop()
        speak(service.getString(R.string.share_image_failed))
        return@encodeImageInBackground
      }
      requests.askAboutImage(PROMPT, Base64.encodeToString(jpeg, Base64.NO_WRAP)) {
        answer,
        failure ->
        if (id != generation) return@askAboutImage
        tones.stop()
        when {
          answer != null ->
            speak(answer.ifEmpty { service.getString(R.string.read_text_none) })
          // A cancelled request ends without a word.
          failure != null -> speak(failure.userMessage(service))
        }
      }
    }
  }

  private fun onTimeout() {
    generation++
    ai?.cancel()
    speak(GeminiActor.timeoutMessage(service))
  }

  private fun stopAi() {
    tones.stop()
    ai?.cancel()
  }

  /**
   * Whether the AI service for descriptions can be asked: on-device AI answers, or another service
   * is set up, the user agreed to send images, or screenshots for [wholeScreen], and there is a
   * network.
   */
  private fun aiAvailable(wholeScreen: Boolean): Boolean {
    if (!AiTextRequests.isSetUp(service, AiUse.DESCRIPTIONS)) return false
    if (LocalModelManager.get(service).answersRequests()) return true
    val agreed =
      SharedPreferencesUtils.getBooleanPref(
        SharedPreferencesUtils.getSharedPreferences(service),
        service.resources,
        if (wholeScreen) R.string.pref_opt_in_screen_overview_key
        else R.string.pref_detailed_image_description_key,
        if (wholeScreen) R.bool.pref_opt_in_screen_overview_default
        else R.bool.pref_detailed_image_description_default,
      )
    return agreed && NetworkUtils.isNetworkConnected(service)
  }

  /** The speech language, SandFly's language and the device language. */
  private fun languagesInUse(): List<Locale> =
    listOf(
        LanguageSwitch.voiceLanguage(),
        service.resources.configuration.locales[0],
        Resources.getSystem().configuration.locales[0],
      )
      .distinct()

  private fun tesseractRead(language: Locale): Boolean =
    TesseractRecognizer.IS_AVAILABLE &&
      TesseractOcr.modelFor(language)?.let { TesseractOcr.isInstalled(service, it) } == true

  private fun speak(text: String) {
    pipeline.returnFeedback(
      EVENT_ID_UNTRACKED,
      Feedback.speech(text, SpeakOptions.create().setFlags(FeedbackItem.FLAG_FORCE_FEEDBACK_ALL)),
    )
  }

  companion object {
    private const val TAG = "ScreenTextReader"

    private const val PROMPT =
      "Transcribe all text in the image exactly, in reading order, in its original language. " +
        "Output only the text. If the image has no text, output nothing."
  }
}
