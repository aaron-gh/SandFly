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
import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.screenreader.SandFlyService
import io.github.aaron_gh.sandfly.utils.monitor.CollectionState
import io.github.aaron_gh.sandfly.utils.monitor.InputModeTracker
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/** R1215: Samsung's Phone app labels its dialpad keys "2 ABC". */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class DialpadKeysTest {
  private fun key(
    description: String?,
    text: String? = null,
    packageName: String = SAMSUNG,
    clickable: Boolean = true,
  ): AccessibilityNodeInfoCompat =
    AccessibilityNodeInfoCompat.wrap(
      AccessibilityNodeInfo.obtain().apply {
        setSource(View(RuntimeEnvironment.getApplication()))
        className = "android.widget.FrameLayout"
        this.packageName = packageName
        isVisibleToUser = true
        isImportantForAccessibility = true
        contentDescription = description
        this.text = text
        if (clickable) {
          isClickable = true
          addAction(AccessibilityNodeInfo.ACTION_CLICK)
        }
      }
    )

  @Test
  fun digitOf_keysOfPhoneApps() {
    assertEquals("2", DialpadKeys.digitOf(SAMSUNG, "2 ABC"))
    assertEquals("2", DialpadKeys.digitOf("com.google.android.dialer", "2,ABC"))
    assertEquals("7", DialpadKeys.digitOf(SAMSUNG, "7 PQRS"))
    assertEquals("0", DialpadKeys.digitOf(SAMSUNG, "0 +"))
    assertEquals("2", DialpadKeys.digitOf(SAMSUNG, "2 ABC АБВГ"))
    assertEquals("5", DialpadKeys.digitOf("com.android.incallui", " 5, JKL "))
  }

  @Test
  fun digitOf_otherLabelsAndAppsAreLeft() {
    assertNull(DialpadKeys.digitOf(SAMSUNG, "1"))
    assertNull(DialpadKeys.digitOf(SAMSUNG, "1 Voicemail"))
    assertNull(DialpadKeys.digitOf(SAMSUNG, "5 min ago"))
    assertNull(DialpadKeys.digitOf(SAMSUNG, "12 ABC"))
    assertNull(DialpadKeys.digitOf(SAMSUNG, "Call 2 ABC"))
    assertNull(DialpadKeys.digitOf(SAMSUNG, "2 AB"))
    assertNull(DialpadKeys.digitOf("com.example.notes", "2 ABC"))
    assertNull(DialpadKeys.digitOf(null, "2 ABC"))
  }

  @Test
  fun label_onlyWithTheSettingOnAndForClickableKeys() {
    assertEquals("2", DialpadKeys.label(key("2 ABC"), digitsOnly = true))
    assertEquals("3", DialpadKeys.label(key(null, text = "3 DEF"), digitsOnly = true))
    assertNull(DialpadKeys.label(key("2 ABC"), digitsOnly = false))
    assertNull(DialpadKeys.label(key("2 ABC", clickable = false), digitsOnly = true))
    assertNull(DialpadKeys.label(key("2 ABC", packageName = "com.example"), digitsOnly = true))
  }

  @Test
  fun spokenName_isTheDigit() {
    val service = Robolectric.buildService(SandFlyService::class.java).get()
    val globalVariables = GlobalVariables(service, InputModeTracker(), CollectionState(), null)
    val context = RuntimeEnvironment.getApplication()
    assertEquals(
      "2 ABC",
      AccessibilityNodeFeedbackUtils.getNodeTextDescription(key("2 ABC"), context, globalVariables)
        .toString(),
    )
    globalVariables.setDialpadDigitsOnly(true)
    assertEquals(
      "2",
      AccessibilityNodeFeedbackUtils.getNodeTextDescription(key("2 ABC"), context, globalVariables)
        .toString(),
    )
  }

  private companion object {
    const val SAMSUNG = "com.samsung.android.dialer"
  }
}
