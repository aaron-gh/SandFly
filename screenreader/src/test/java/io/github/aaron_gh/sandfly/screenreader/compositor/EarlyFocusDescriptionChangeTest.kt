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

package io.github.aaron_gh.sandfly.screenreader.compositor

import android.view.View
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/**
 * Content description changes that apps make in reaction to focus spoken early, with nodes as in
 * the logs: Samsung Gallery (report 1080) and the One UI launcher.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class EarlyFocusDescriptionChangeTest {
  private val context = RuntimeEnvironment.getApplication()

  // After any node action another test may have noted, which forgets focus spoken before it.
  private var now = 10_000_000L
  private val earlyFocusSpeech = EarlyFocusSpeech { now }

  /**
   * A picture in Samsung Gallery's grid: until it gets accessibility focus, its content description
   * is "Button", and its focus action sets the date.
   */
  private fun galleryPicture(): AccessibilityNodeInfo =
    AccessibilityNodeInfo.obtain(View(context)).apply {
      className = "android.widget.Image"
      packageName = "com.sec.android.gallery3d"
      viewIdResourceName = "com.sec.android.gallery3d:id/recycler_view_item"
      contentDescription = "Button"
      isEnabled = true
      isFocusable = true
      isClickable = true
      isLongClickable = true
      isVisibleToUser = true
    }

  /** A folder item in the One UI launcher, which adds its column to its name when focused. */
  private fun launcherFolderItem(): AccessibilityNodeInfo =
    AccessibilityNodeInfo.obtain(View(context)).apply {
      className = "android.widget.TextView"
      packageName = "com.sec.android.app.launcher"
      viewIdResourceName = "com.sec.android.app.launcher:id/icon"
      text = "Teams"
      isEnabled = true
      isFocusable = true
      isClickable = true
      isVisibleToUser = true
    }

  private fun descriptionChange(
    source: AccessibilityNodeInfo,
    description: CharSequence?,
    time: Long,
  ): AccessibilityEvent =
    AccessibilityEvent.obtain(AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED).apply {
      contentChangeTypes = AccessibilityEvent.CONTENT_CHANGE_TYPE_CONTENT_DESCRIPTION
      // The event names the view's class, not the class its node gives.
      className = "android.widget.FrameLayout"
      packageName = source.packageName
      contentDescription = description
      eventTime = time
      shadowOf(this).setSourceNode(source)
    }

  private fun focusEvent(source: AccessibilityNodeInfo, time: Long): AccessibilityEvent =
    AccessibilityEvent.obtain(AccessibilityEvent.TYPE_VIEW_ACCESSIBILITY_FOCUSED).apply {
      className = source.className
      packageName = source.packageName
      contentDescription = source.contentDescription
      eventTime = time
      shadowOf(this).setSourceNode(source)
    }

  @Test
  fun galleryDateBeforeTheFocusEventLeavesTheFocusEventToBeSpoken() {
    val picture = galleryPicture()
    earlyFocusSpeech.addSpoken(AccessibilityNodeInfoCompat.wrap(picture), now, "Button")
    // As in the log: the description change is handled before the focus event, which still says
    // "Button".
    val focus = focusEvent(picture, now + 150)
    picture.contentDescription = "August 2, 2026 2:53 PM, Image "
    assertEquals(
      DescriptionChange.REPLACES_SPOKEN_BEFORE_FOCUS_EVENT,
      earlyFocusSpeech.descriptionChangeFromFocus(
        descriptionChange(picture, "August 2, 2026 2:53 PM, Image ", now + 150)
      ),
    )
    // Spoken, from the node with its new description, without updating the state again.
    assertEquals(EarlyFocusMatch.STATE_UPDATED, earlyFocusSpeech.consume(focus))
  }

  @Test
  fun galleryDateAfterTheFocusEventIsSpoken() {
    val picture = galleryPicture()
    earlyFocusSpeech.addSpoken(AccessibilityNodeInfoCompat.wrap(picture), now, "Button")
    assertEquals(EarlyFocusMatch.SPOKEN, earlyFocusSpeech.consume(focusEvent(picture, now + 150)))
    assertEquals(
      DescriptionChange.REPLACES_SPOKEN,
      earlyFocusSpeech.descriptionChangeFromFocus(
        descriptionChange(picture, "August 2, 2026 1:59 PM, Image ", now + 150)
      ),
    )
  }

  @Test
  fun otherGalleryPicturesAreThenSpokenFromTheirFocusEvents() {
    val picture = galleryPicture()
    val next = galleryPicture()
    assertFalse(earlyFocusSpeech.isDescribedOnFocus(AccessibilityNodeInfoCompat.wrap(next)))
    earlyFocusSpeech.addSpoken(AccessibilityNodeInfoCompat.wrap(picture), now, "Button")
    earlyFocusSpeech.descriptionChangeFromFocus(
      descriptionChange(picture, "August 2, 2026 2:53 PM, Image ", now + 150)
    )
    assertTrue(earlyFocusSpeech.isDescribedOnFocus(AccessibilityNodeInfoCompat.wrap(next)))
    // Items of other kinds, and of other apps, are still spoken early.
    val launcherItem = AccessibilityNodeInfoCompat.wrap(launcherFolderItem())
    assertFalse(earlyFocusSpeech.isDescribedOnFocus(launcherItem))
    val sameIdOtherApp =
      galleryPicture().apply { packageName = "com.google.android.providers.media.module" }
    assertFalse(
      earlyFocusSpeech.isDescribedOnFocus(AccessibilityNodeInfoCompat.wrap(sameIdOtherApp))
    )
    val noId = galleryPicture().apply { viewIdResourceName = null }
    assertFalse(earlyFocusSpeech.isDescribedOnFocus(AccessibilityNodeInfoCompat.wrap(noId)))
  }

  @Test
  fun launcherColumnIsNotSpokenAgain() {
    val item = launcherFolderItem()
    earlyFocusSpeech.addSpoken(AccessibilityNodeInfoCompat.wrap(item), now, "Teams, Button")
    val focus = focusEvent(item, now + 40)
    assertEquals(
      DescriptionChange.REPEATS_SPOKEN,
      earlyFocusSpeech.descriptionChangeFromFocus(
        descriptionChange(item, "Teams, Column 2", now + 40)
      ),
    )
    assertEquals(EarlyFocusMatch.SPOKEN, earlyFocusSpeech.consume(focus))
    assertFalse(earlyFocusSpeech.isDescribedOnFocus(AccessibilityNodeInfoCompat.wrap(item)))
  }

  @Test
  fun aDescriptionMissingFromTheEventIsReadFromTheNode() {
    val picture = galleryPicture()
    earlyFocusSpeech.addSpoken(AccessibilityNodeInfoCompat.wrap(picture), now, "Button")
    picture.contentDescription = "August 2, 2026 1:48 PM, Image "
    assertEquals(
      DescriptionChange.REPLACES_SPOKEN_BEFORE_FOCUS_EVENT,
      earlyFocusSpeech.descriptionChangeFromFocus(
        descriptionChange(picture, description = null, now + 100)
      ),
    )
  }

  @Test
  fun aLaterChangeIsNoReactionToTheFocus() {
    val picture = galleryPicture()
    earlyFocusSpeech.addSpoken(AccessibilityNodeInfoCompat.wrap(picture), now, "Button")
    assertEquals(
      DescriptionChange.OTHER,
      earlyFocusSpeech.descriptionChangeFromFocus(
        descriptionChange(picture, "August 2, 2026 2:53 PM, Image ", now + 1_500)
      ),
    )
    assertFalse(earlyFocusSpeech.isDescribedOnFocus(AccessibilityNodeInfoCompat.wrap(picture)))
  }
}
