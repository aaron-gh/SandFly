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

package com.google.android.accessibility.talkback.braille

import android.graphics.Rect
import android.view.View
import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/**
 * What a problem report says about a field's window when the braille keyboard's submit gesture
 * finds no send button (report #710). Android 12, since Robolectric doesn't read children with a
 * prefetch, which is used on Android 13 and later.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [32])
class SendButtonMissTest {
  private val sendWords = listOf("Send")

  // Each node gets a view of its own, so that nodes don't compare equal to each other.
  private fun node(className: String, bounds: Rect, label: String? = null) =
    AccessibilityNodeInfo.obtain().apply {
      setSource(View(RuntimeEnvironment.getApplication()))
      this.className = className
      packageName = "com.openai.chatgpt"
      isVisibleToUser = true
      isEnabled = true
      setBoundsInScreen(bounds)
      contentDescription = label
    }

  @Test
  fun windowWithoutASendButton_namesTheFieldAndTheViewsNearIt() {
    val field =
      node("android.widget.EditText", Rect(0, 1500, 1000, 1600)).apply {
        isEditable = true
        isFocused = true
        viewIdResourceName = "composer"
      }
    val voice =
      node("android.view.View", Rect(900, 1650, 1000, 1750), "Start voice mode").apply {
        isClickable = true
      }
    val sendIcon = node("android.widget.ImageView", Rect(800, 1650, 900, 1750), "Send")
    val root =
      node("android.widget.FrameLayout", Rect(0, 0, 1000, 2000)).apply {
        listOf(field, voice, sendIcon).forEach { shadowOf(this).addChild(it) }
      }
    val fieldCompat = AccessibilityNodeInfoCompat.wrap(field)
    assertTrue(AccessibilityNodeInfoCompat.wrap(root).childCount == 3)

    assertNull(SendButtonFinder.find(fieldCompat, sendWords))
    val note = SendButtonFinder.describeMiss(fieldCompat, sendWords)

    assertTrue(note, note.startsWith("No send button for a field in com.openai.chatgpt"))
    assertTrue(note, note.contains("class EditText, view ID composer"))
    assertTrue(note, note.contains("send words [Send]"))
    assertTrue(note, note.contains("; 2 views; "))
    assertTrue(note, note.contains("\"Start voice mode\" NONE, view ID null, class View"))
    assertTrue(note, note.contains("\"Send\" STRONG, view ID null, class ImageView, no click"))
  }
}
