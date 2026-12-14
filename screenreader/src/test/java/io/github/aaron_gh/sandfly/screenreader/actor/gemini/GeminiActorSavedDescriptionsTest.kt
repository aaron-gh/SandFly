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
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.GeminiActor.FinishReason
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.GeminiCommand.CommonRequest
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.screenqa.OverviewResponse
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.screenqa.ScreenTree
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import java.io.File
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
 * Describe image and Describe screen give a saved description of the same image without a request,
 * whatever answers requests.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class GeminiActorSavedDescriptionsTest {
  private val context: Context
    get() = RuntimeEnvironment.getApplication()

  /** The requests that would go to the AI service, SandFly Pro or the on-device model. */
  private val commands = mutableListOf<GeminiCommand>()
  private val imageResults = mutableListOf<Feedback.ImageCaptionResult>()
  private val screenResults = mutableListOf<Feedback.ScreenOverviewResult>()
  private lateinit var actor: GeminiActor
  private lateinit var store: SavedDescriptions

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

      override fun cancelCommand() {}

      override fun hasPendingTransaction(): Boolean = false
    }

  @Before
  fun setUp() {
    val file = File(context.filesDir, "saved_descriptions_test.json")
    file.delete()
    store = SavedDescriptions({ file })
    store.load()
    store.awaitIdle()
    SavedDescriptions.setForTesting(store)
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
          return true
        }
      }
    )
  }

  @After
  fun tearDown() {
    SavedDescriptions.setForTesting(null)
  }

  /** Runs the main thread until [done], while images are compressed on their own thread. */
  private fun waitFor(done: () -> Boolean) {
    repeat(500) {
      shadowOf(Looper.getMainLooper()).idle()
      if (done()) return
      Thread.sleep(10)
    }
    fail("Timed out")
  }

  private fun picture(seed: Int = 1): Bitmap {
    val bitmap = Bitmap.createBitmap(64, 48, Bitmap.Config.ARGB_8888)
    bitmap.setPixels(
      IntArray(64 * 48) { (it * seed * 2654435761L).toInt() or (0xFF shl 24) },
      0,
      64,
      0,
      0,
      64,
      48,
    )
    return bitmap
  }

  private fun describeImage(requestId: Int, seed: Int = 1) {
    actor.requestOnlineGeminiCommand(
      requestId,
      GeminiActor.Action.IMAGE_DESCRIPTION,
      context.getString(R.string.image_caption_with_gemini_prefix),
      picture(seed),
    )
  }

  private fun answerLastRequest(text: String) {
    (commands.last() as CommonRequest).listener.onResponse(FinishReason.STOP, text)
    shadowOf(Looper.getMainLooper()).idle()
  }

  @Test
  fun theSameImage_getsItsSavedDescription_withoutARequest() {
    describeImage(1)
    waitFor { commands.size == 1 }
    answerLastRequest("A cat on a sofa.")
    assertEquals("A cat on a sofa.", imageResults.last().text())

    describeImage(2)
    waitFor { imageResults.size == 2 }
    assertEquals("No request", 1, commands.size)
    assertEquals(2, imageResults.last().requestId())
    assertEquals("A cat on a sofa.", imageResults.last().text())
    assertTrue(imageResults.last().isSuccess())
  }

  @Test
  fun describingAgainRightAfterASavedDescription_getsANewOne() {
    describeImage(1)
    waitFor { commands.size == 1 }
    answerLastRequest("A cat.")
    describeImage(2)
    waitFor { imageResults.size == 2 }

    describeImage(3)
    waitFor { commands.size == 2 }
    answerLastRequest("A grey cat on a red sofa.")

    describeImage(4)
    waitFor { imageResults.size == 4 }
    assertEquals(2, commands.size)
    assertEquals("A grey cat on a red sofa.", imageResults.last().text())
  }

  @Test
  fun anotherImage_isSentAsARequest() {
    describeImage(1)
    waitFor { commands.size == 1 }
    answerLastRequest("A cat.")

    describeImage(2, seed = 7)
    waitFor { commands.size == 2 }
  }

  @Test
  fun aVoiceCommandAboutTheScreen_isNotSaved() {
    repeat(2) {
      actor.requestOnlineGeminiCommand(
        -1,
        GeminiActor.Action.IMAGE_DESCRIPTION,
        "What is the time?",
        picture(),
      )
      waitFor { commands.size == it + 1 }
      answerLastRequest("It is 10:00.")
    }
    assertEquals(0, store.size())
  }

  @Test
  fun aFailedAnswer_isNotSaved() {
    describeImage(1)
    waitFor { commands.size == 1 }
    (commands.last() as CommonRequest).listener.onResponse(FinishReason.ERROR_RESPONSE, "Busy")
    shadowOf(Looper.getMainLooper()).idle()

    describeImage(2)
    waitFor { commands.size == 2 }
  }

  @Test
  fun withSaveDescriptionsOff_everyDescriptionIsARequest_andNothingIsSaved() {
    SharedPreferencesUtils.getSharedPreferences(context)
      .edit()
      .putBoolean(context.getString(R.string.pref_save_descriptions_key), false)
      .commit()
    describeImage(1)
    waitFor { commands.size == 1 }
    answerLastRequest("A cat.")

    describeImage(2)
    waitFor { commands.size == 2 }
    assertEquals(0, store.size())
  }

  private fun node(): AccessibilityNodeInfoCompat {
    val info = AccessibilityNodeInfo(View(context))
    info.setBoundsInScreen(Rect(0, 0, 100, 100))
    info.packageName = "com.example"
    info.text = "Inbox"
    info.isVisibleToUser = true
    return AccessibilityNodeInfoCompat.wrap(info)
  }

  private fun describeScreen(requestId: Int, node: AccessibilityNodeInfoCompat, key: String) {
    actor.requestScreenOverview(
      Feedback.geminiScreenOverview(requestId, node, byteArrayOf(1, 2, 3), key)
        .build()
        .geminiRequest()!!
    )
    shadowOf(Looper.getMainLooper()).idle()
  }

  @Test
  fun theSameScreen_getsItsSavedDescription_withoutARequest() {
    val node = node()
    describeScreen(1, node, "screen-key")
    assertEquals(1, commands.size)
    val command = commands.last() as GeminiCommand.ScreenOverview
    command.listener.onResponse(
      FinishReason.STOP,
      OverviewResponse.Success(
        ScreenOverview(summary = "An inbox with three messages."),
        ScreenTree.fromNode(node),
        command.screenshot,
      ),
    )
    shadowOf(Looper.getMainLooper()).idle()

    describeScreen(2, node, "screen-key")
    assertEquals("No request", 1, commands.size)
    val saved = screenResults.last()
    assertEquals(2, saved.requestId())
    assertEquals(
      "An inbox with three messages.",
      (saved.response() as OverviewResponse.Success).overview.summary,
    )

    describeScreen(3, node, "other-screen-key")
    assertEquals(2, commands.size)
  }
}
