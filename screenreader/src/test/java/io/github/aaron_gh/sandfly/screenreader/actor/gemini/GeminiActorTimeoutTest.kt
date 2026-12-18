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

package io.github.aaron_gh.sandfly.screenreader.actor.gemini

import android.content.Context
import android.content.ContextWrapper
import android.graphics.Bitmap
import android.graphics.Rect
import android.os.Looper
import android.view.View
import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.gemineye.screenoverview.json.ScreenOverview
import io.github.aaron_gh.sandfly.screenreader.Feedback
import io.github.aaron_gh.sandfly.screenreader.Pipeline
import io.github.aaron_gh.sandfly.screenreader.PrimesController
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.SandFlyAnalyticsImpl
import io.github.aaron_gh.sandfly.screenreader.SandFlyService
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.GeminiActor.ErrorReason
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.GeminiActor.FinishReason
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.GeminiCommand.CommonRequest
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.screenqa.OverviewResponse
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.screenqa.ScreenTree
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import java.io.File
import java.time.Duration
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Every request that waits with the progress tones says that the AI service took too long when
 * their time limit passes, once: an answer or cancel that arrives after it is dropped.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class GeminiActorTimeoutTest {
  private val context: Context
    get() = RuntimeEnvironment.getApplication()

  private val commands = mutableListOf<GeminiCommand>()
  private val textListeners = mutableListOf<GeminiActor.GeminiResponseListener>()
  private val imageResults = mutableListOf<Feedback.ImageCaptionResult>()
  private val screenResults = mutableListOf<Feedback.ScreenOverviewResult>()
  private val spoken = mutableListOf<String>()
  private var timeoutCancels = 0
  private lateinit var actor: GeminiActor

  private val endpoint =
    object : GeminiActor.GeminiEndpoint {
      override fun createRequestGeminiCommand(
        text: String,
        image: Bitmap,
        manualTrigger: Boolean,
        geminiResponseListener: GeminiActor.GeminiResponseListener,
      ): Boolean = false

      override fun createRequestGeminiCommand(command: GeminiCommand): Boolean {
        commands += command
        return true
      }

      override fun requestText(
        prompt: String,
        listener: GeminiActor.GeminiResponseListener,
      ): Boolean {
        textListeners += listener
        return true
      }

      override fun cancelCommand() {}

      override fun cancelOnTimeout() {
        timeoutCancels++
      }

      override fun hasPendingTransaction(): Boolean = false
    }

  private val timeoutMessage: String
    get() = context.getString(R.string.gemini_error_timeout)

  @Before
  fun setUp() {
    // No saved description answers a request in place of the endpoint.
    val file = File(context.filesDir, "timeout_test_saved_descriptions.json")
    file.delete()
    val store = SavedDescriptions({ file })
    SavedDescriptions.setForTesting(store)
    SharedPreferencesUtils.getSharedPreferences(context)
      .edit()
      .putBoolean(context.getString(R.string.pref_save_descriptions_key), false)
      .commit()
    val sandFly = SandFlyService()
    ContextWrapper::class
      .java
      .getDeclaredMethod("attachBaseContext", Context::class.java)
      .apply { isAccessible = true }
      .invoke(sandFly, context)
    actor =
      GeminiActor(
        sandFly,
        SandFlyAnalyticsImpl(context),
        PrimesController(),
        endpoint,
        AiCoreEndpoint(context),
      )
    actor.setPipeline(
      object : Pipeline.FeedbackReturner {
        override fun returnFeedback(feedback: Feedback): Boolean {
          val part = feedback.failovers().first()
          part.imageCaptionResult()?.let { imageResults += it }
          part.screenOverviewResult()?.let { screenResults += it }
          part.speech()?.text()?.let { spoken += it.toString() }
          return true
        }
      }
    )
  }

  @After
  fun tearDown() {
    SavedDescriptions.setForTesting(null)
  }

  private fun idle() = shadowOf(Looper.getMainLooper()).idle()

  /** Runs the main thread past the progress tones' time limit for Gemini. */
  private fun waitPastTimeLimit() =
    shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(36))

  /** Runs the main thread until [done], while images are compressed on their own thread. */
  private fun waitFor(done: () -> Boolean) {
    repeat(500) {
      idle()
      if (done()) return
      Thread.sleep(10)
    }
    fail("Timed out")
  }

  private fun node(): AccessibilityNodeInfoCompat {
    val info = AccessibilityNodeInfo(View(context))
    info.setBoundsInScreen(Rect(0, 0, 100, 100))
    info.packageName = "com.example"
    info.text = "Inbox"
    info.isVisibleToUser = true
    return AccessibilityNodeInfoCompat.wrap(info)
  }

  private fun describeScreen(node: AccessibilityNodeInfoCompat) {
    actor.requestScreenOverview(
      Feedback.geminiScreenOverview(1, node, byteArrayOf(1, 2, 3), "screen-key")
        .build()
        .geminiRequest()!!
    )
    idle()
  }

  @Test
  fun describeScreen_thatTimesOut_endsWithTheTimeoutMessage_once() {
    val node = node()
    describeScreen(node)
    val command = commands.single() as GeminiCommand.ScreenOverview

    waitPastTimeLimit()
    assertEquals(1, timeoutCancels)
    val error = screenResults.single().response() as OverviewResponse.Error
    assertEquals(timeoutMessage, error.message)

    // The answer of a service that answered after the time limit, and the cancel, are dropped.
    command.listener.onResponse(
      FinishReason.STOP,
      OverviewResponse.Success(
        ScreenOverview(summary = "An inbox."),
        ScreenTree.fromNode(node),
        command.screenshot,
      ),
    )
    command.listener.onError(ErrorReason.JOB_CANCELLED)
    idle()
    assertEquals(1, screenResults.size)
  }

  @Test
  fun describeScreen_answeredInTime_doesNotTimeOut() {
    val node = node()
    describeScreen(node)
    val command = commands.single() as GeminiCommand.ScreenOverview
    command.listener.onResponse(
      FinishReason.STOP,
      OverviewResponse.Success(
        ScreenOverview(summary = "An inbox."),
        ScreenTree.fromNode(node),
        command.screenshot,
      ),
    )
    idle()

    waitPastTimeLimit()
    assertEquals(0, timeoutCancels)
    assertTrue(screenResults.single().response() is OverviewResponse.Success)
  }

  @Test
  fun aQuestionAboutAnImage_thatTimesOut_saysTheTimeoutMessage_once() {
    actor.requestImageQna(
      GeminiActor.Action.IMAGE_QNA,
      "What colour is it?",
      /* history= */ null,
      byteArrayOf(1, 2, 3),
    )
    idle()
    val request = commands.single() as CommonRequest

    waitPastTimeLimit()
    assertEquals(listOf(timeoutMessage), spoken)

    request.listener.onResponse(FinishReason.STOP, "Red.")
    request.listener.onError(ErrorReason.JOB_CANCELLED)
    idle()
    assertEquals(listOf(timeoutMessage), spoken)
  }

  @Test
  fun aTextRequest_thatTimesOut_getsTheTimeoutMessage_once() {
    val answers = mutableListOf<Pair<FinishReason, String?>>()
    actor.requestText(
      "Hello",
      object : GeminiActor.GeminiResponseListener {
        override fun onResponse(finishReason: FinishReason, response: String?) {
          answers += finishReason to response
        }

        override fun onError(errorReason: ErrorReason) {
          answers += FinishReason.ERROR_NOT_FINISHED to errorReason.name
        }
      },
    )
    idle()

    waitPastTimeLimit()
    assertEquals(listOf(FinishReason.ERROR_RESPONSE to timeoutMessage), answers)

    textListeners.single().onResponse(FinishReason.STOP, "Hi.")
    idle()
    assertEquals(1, answers.size)
  }

  @Test
  fun describeImage_thatTimesOut_endsWithTheTimeoutMessage_once() {
    val picture = Bitmap.createBitmap(16, 16, Bitmap.Config.ARGB_8888)
    actor.requestOnlineGeminiCommand(
      1,
      GeminiActor.Action.IMAGE_DESCRIPTION,
      context.getString(R.string.image_caption_with_gemini_prefix),
      picture,
    )
    waitFor { commands.size == 1 }
    val request = commands.single() as CommonRequest

    waitPastTimeLimit()
    assertEquals(timeoutMessage, imageResults.single().text())

    request.listener.onResponse(FinishReason.STOP, "A cat.")
    idle()
    assertEquals(1, imageResults.size)
  }

  @Test
  fun anotherAiService_isWaitedForAsLongAsItsFirstAttempt() {
    val prefs = SharedPreferencesUtils.getSharedPreferences(context)
    assertEquals(35_000L, GeminiActor.keepWaitingTimeMs(context))
    AiProvider.CLAUDE.setApiKey(prefs, "key")
    AiProvider.CLAUDE.setModel(prefs, "claude-model")
    AiProvider.setActive(prefs, AiProvider.CLAUDE)
    assertTrue(AiService.isSetUp(prefs, AiUse.DESCRIPTIONS))
    assertTrue(GeminiActor.keepWaitingTimeMs(context) > AiServiceRequestPerformer.TIMEOUT_MS)
    assertEquals(
      context.getString(R.string.ai_service_error_timeout),
      GeminiActor.timeoutMessage(context),
    )
  }
}
