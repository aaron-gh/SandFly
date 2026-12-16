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

import android.graphics.Rect
import android.view.View
import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/**
 * The call screen of WhatsApp, issue #456: round buttons with no label, each with a caption under
 * it that can't be clicked. Android 12, since Robolectric doesn't read children with a prefetch.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [32])
class CaptionButtonsTest {
  // Each node gets a view of its own, so that nodes don't compare equal to each other.
  private fun node(className: String, bounds: Rect) =
    AccessibilityNodeInfo.obtain().apply {
      setSource(View(RuntimeEnvironment.getApplication()))
      this.className = className
      packageName = "com.whatsapp"
      isVisibleToUser = true
      isImportantForAccessibility = true
      setBoundsInScreen(bounds)
    }

  private fun button(bounds: Rect, description: String? = null) =
    node("android.widget.ImageButton", bounds).apply {
      isClickable = true
      addAction(AccessibilityNodeInfo.ACTION_CLICK)
      contentDescription = description
    }

  private fun caption(label: String, bounds: Rect) =
    node("android.widget.TextView", bounds).apply { text = label }

  private fun group(bounds: Rect, vararg children: AccessibilityNodeInfo) =
    node("android.widget.LinearLayout", bounds).apply {
      children.forEach { shadowOf(this).addChild(it) }
    }

  private fun wrap(node: AccessibilityNodeInfo) = AccessibilityNodeInfoCompat.wrap(node)

  private fun buttonOf(node: AccessibilityNodeInfo) = CaptionButtons.buttonOf(wrap(node))

  @Test
  fun eachCaptionInARowOfColumnsActivatesTheButtonAboveIt() {
    val more = button(Rect(60, 2000, 200, 2140))
    val moreText = caption("Więcej", Rect(50, 2160, 210, 2210))
    val share = button(Rect(470, 2000, 610, 2140))
    val shareText = caption("Udostępnij", Rect(430, 2160, 650, 2210))
    val end = button(Rect(880, 2000, 1020, 2140))
    val endText = caption("Zakończ", Rect(860, 2160, 1040, 2210))
    group(
      Rect(0, 1980, 1080, 2230),
      group(Rect(0, 1980, 260, 2230), more, moreText),
      group(Rect(410, 1980, 670, 2230), share, shareText),
      group(Rect(820, 1980, 1080, 2230), end, endText),
    )

    assertEquals(wrap(more), buttonOf(moreText))
    assertEquals(wrap(share), buttonOf(shareText))
    assertEquals(wrap(end), buttonOf(endText))
  }

  @Test
  fun captionsAndButtonsUnderOneParentPairByPosition() {
    val more = button(Rect(60, 2000, 200, 2140))
    val moreText = caption("Więcej", Rect(50, 2160, 210, 2210))
    val end = button(Rect(880, 2000, 1020, 2140))
    val endText = caption("Zakończ", Rect(860, 2160, 1040, 2210))
    group(Rect(0, 1980, 1080, 2230), more, end, moreText, endText)

    assertEquals(wrap(more), buttonOf(moreText))
    assertEquals(wrap(end), buttonOf(endText))
  }

  @Test
  fun buttonInsideAWrapperIsFound() {
    val end = button(Rect(880, 2000, 1020, 2140))
    val wrapper = group(Rect(870, 1990, 1030, 2150), end)
    val endText = caption("Zakończ", Rect(860, 2160, 1040, 2210))
    group(Rect(820, 1980, 1080, 2230), wrapper, endText)

    assertEquals(wrap(end), buttonOf(endText))
  }

  @Test
  fun buttonTheCaptionIsTheLabelForIsUsed() {
    val end = button(Rect(880, 1000, 1020, 1140))
    val endText = caption("Zakończ", Rect(860, 2160, 1040, 2210))
    shadowOf(endText).setLabelFor(end)
    group(Rect(0, 0, 1080, 2230), end, endText)

    assertEquals(wrap(end), buttonOf(endText))
  }

  @Test
  fun buttonWithALabelOfItsOwnIsNotUsed() {
    val end = button(Rect(880, 2000, 1020, 2140), description = "End call")
    val endText = caption("Zakończ", Rect(860, 2160, 1040, 2210))
    group(Rect(820, 1980, 1080, 2230), end, endText)

    assertNull(buttonOf(endText))
  }

  @Test
  fun buttonBesideTheTextIsNotUsed() {
    val menu = button(Rect(900, 100, 1040, 240))
    val title = caption("Settings", Rect(40, 120, 860, 220))
    group(Rect(0, 80, 1080, 260), title, menu)

    assertNull(buttonOf(title))
  }

  @Test
  fun buttonFarAboveTheTextIsNotUsed() {
    val video = button(Rect(0, 0, 1080, 1700))
    val endText = caption("Zakończ", Rect(450, 2160, 630, 2210))
    group(Rect(0, 0, 1080, 2230), video, endText)

    assertNull(buttonOf(endText))
  }

  @Test
  fun buttonBehindTheTextIsNotUsed() {
    val background = button(Rect(0, 0, 1080, 2400))
    val endText = caption("Zakończ", Rect(450, 2160, 630, 2210))
    group(Rect(0, 0, 1080, 2400), background, endText)

    assertNull(buttonOf(endText))
  }

  @Test
  fun buttonAboveANeighbouringCaptionIsNotUsed() {
    val share = button(Rect(470, 2000, 610, 2140))
    val endText = caption("Zakończ", Rect(860, 2160, 1040, 2210))
    group(Rect(0, 1980, 1080, 2230), share, endText)

    assertNull(buttonOf(endText))
  }

  @Test
  fun textThatCanBeClickedIsNotACaption() {
    val end = button(Rect(880, 2000, 1020, 2140))
    val endText =
      caption("Zakończ", Rect(860, 2160, 1040, 2210)).apply {
        isClickable = true
        addAction(AccessibilityNodeInfo.ACTION_CLICK)
      }
    group(Rect(820, 1980, 1080, 2230), end, endText)

    assertNull(buttonOf(endText))
  }

  @Test
  fun textInsideAClickableItemIsNotACaption() {
    val end = button(Rect(880, 2000, 1020, 2140))
    val endText = caption("Zakończ", Rect(860, 2160, 1040, 2210))
    group(Rect(820, 1980, 1080, 2230), end, endText).apply {
      isClickable = true
      addAction(AccessibilityNodeInfo.ACTION_CLICK)
    }

    assertNull(buttonOf(endText))
  }

  @Test
  fun hiddenButtonIsNotUsed() {
    val end = button(Rect(880, 2000, 1020, 2140)).apply { isVisibleToUser = false }
    val endText = caption("Zakończ", Rect(860, 2160, 1040, 2210))
    group(Rect(820, 1980, 1080, 2230), end, endText)

    assertNull(buttonOf(endText))
  }

  @Test
  fun nearestButtonAboveIsUsed() {
    val upper = button(Rect(880, 1980, 1020, 2120))
    val lower = button(Rect(880, 2000, 1020, 2150))
    val endText = caption("Zakończ", Rect(860, 2160, 1040, 2210))
    group(Rect(820, 1900, 1080, 2230), upper, lower, endText)

    assertEquals(wrap(lower), buttonOf(endText))
  }
}
