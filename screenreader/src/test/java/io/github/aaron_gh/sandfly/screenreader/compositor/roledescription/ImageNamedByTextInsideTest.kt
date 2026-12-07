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

package io.github.aaron_gh.sandfly.screenreader.compositor.roledescription

import android.view.View
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.SandFlyService
import io.github.aaron_gh.sandfly.screenreader.compositor.GlobalVariables
import io.github.aaron_gh.sandfly.utils.monitor.CollectionState
import io.github.aaron_gh.sandfly.utils.monitor.InputModeTracker
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RuntimeEnvironment
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/**
 * A file row of Samsung My Files, report #920: the app reports the row as an image with no
 * description until it has focus, and its texts are inside it. Android 12, since Robolectric doesn't
 * read children with a prefetch, which is used on Android 13 and later.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [32])
class ImageNamedByTextInsideTest {
  private val context = RuntimeEnvironment.getApplication()
  private lateinit var globalVariables: GlobalVariables
  private val description = NonTextViewsDescription(null)

  @Before
  fun setUp() {
    val service = Robolectric.buildService(SandFlyService::class.java).get()
    globalVariables = GlobalVariables(service, InputModeTracker(), CollectionState(), null)
    globalVariables.setSpeakElementIds(true)
    globalVariables.setSpeakRoles(true)
  }

  // Each node gets a view of its own, so that nodes don't compare equal to each other.
  private fun node(className: String) =
    AccessibilityNodeInfo.obtain().apply {
      setSource(View(context))
      this.className = className
      packageName = PACKAGE
      isVisibleToUser = true
      isImportantForAccessibility = true
    }

  private fun row(vararg texts: String) =
    node("android.widget.Image").apply {
      viewIdResourceName = "$PACKAGE:id/contents_container"
      isFocusable = true
      isClickable = true
      addAction(AccessibilityNodeInfo.ACTION_CLICK)
      texts.forEach { shadowOf(this).addChild(node("android.widget.TextView").apply { text = it }) }
    }

  private fun name(node: AccessibilityNodeInfo) =
    description
      .nodeName(AccessibilityNodeInfoCompat.wrap(node), context, globalVariables)
      .toString()

  private fun state(node: AccessibilityNodeInfo) =
    description
      .nodeState(
        AccessibilityEvent.obtain(),
        AccessibilityNodeInfoCompat.wrap(node),
        context,
        globalVariables,
      )
      .toString()

  private fun role(node: AccessibilityNodeInfo) =
    description
      .nodeRole(AccessibilityNodeInfoCompat.wrap(node), context, globalVariables)
      .toString()

  private fun button() = context.getString(R.string.value_button)

  @Test
  fun rowNamedByItsTextsIsNotNamedByItsId() {
    val row = row("Transcription guidelines (Bengali).zip", "600 KB")

    assertEquals("", name(row))
    assertEquals("", state(row))
  }

  @Test
  fun rowWithItsDescriptionIsNamedByIt() {
    val row = row("Transcription guidelines (Bengali).zip").apply {
      contentDescription = "Transcription guidelines (Bengali).zip, 600 KB"
    }

    assertEquals("Transcription guidelines (Bengali).zip, 600 KB", name(row))
  }

  @Test
  fun imageWithoutTextsIsStillNamedByItsId() {
    val image = row()

    assertEquals("contents container", name(image))
    assertEquals("", state(image))
  }

  @Test
  fun imageWithOnlyAButtonInsideIsStillNamedByItsId() {
    val image =
      row().apply {
        shadowOf(this)
          .addChild(
            node("android.widget.Button").apply {
              text = "Share"
              isClickable = true
              addAction(AccessibilityNodeInfo.ACTION_CLICK)
            }
          )
      }

    assertEquals("contents container", name(image))
  }

  @Test
  fun withoutElementIdsAnImageWithoutTextsIsUnlabelledButARowIsNot() {
    globalVariables.setSpeakElementIds(false)

    assertEquals(context.getString(R.string.value_unlabelled), state(row()))
    assertEquals("", state(row("Transcription guidelines (Bengali).zip")))
  }

  @Test
  fun rowNamedOnlyByItsTextsHasNoRole() {
    assertEquals("", role(row("Transcription guidelines (Bengali).zip", "600 KB")))
    globalVariables.setSpeakElementIds(false)
    assertEquals("", role(row("Transcription guidelines (Bengali).zip")))
  }

  @Test
  fun rowWithItsOwnDescriptionKeepsItsRole() {
    val row = row("Transcription guidelines (Bengali).zip").apply {
      contentDescription = "Transcription guidelines (Bengali).zip, 600 KB"
    }

    assertEquals(button(), role(row))
  }

  @Test
  fun imageButtonWithoutTextsInsideKeepsItsRole() {
    assertEquals(button(), role(row()))
    val withButtonInside =
      row().apply {
        shadowOf(this)
          .addChild(
            node("android.widget.Button").apply {
              text = "Share"
              isClickable = true
              addAction(AccessibilityNodeInfo.ACTION_CLICK)
            }
          )
      }
    assertEquals(button(), role(withButtonInside))
  }

  private companion object {
    const val PACKAGE = "com.sec.android.app.myfiles"
  }
}
