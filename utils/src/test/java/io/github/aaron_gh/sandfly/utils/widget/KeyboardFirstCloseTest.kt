/*
 * Copyright 2026 Backtalk contributors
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

package io.github.aaron_gh.sandfly.utils.widget

import android.app.Activity
import android.os.Bundle
import android.os.IBinder
import android.os.Looper
import android.os.ResultReceiver
import android.view.View
import android.view.WindowManager
import android.view.accessibility.AccessibilityNodeInfo
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.LinearLayout
import androidx.appcompat.R
import io.github.aaron_gh.sandfly.utils.KeyboardUtils
import java.time.Duration
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.Implementation
import org.robolectric.annotation.Implements
import org.robolectric.shadows.ShadowInputMethodManager

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class KeyboardFirstCloseTest {
  /** A keyboard connected to the focused field, which reports when it is hidden. */
  @Implements(InputMethodManager::class)
  class ConnectedKeyboard : ShadowInputMethodManager() {
    @Implementation
    override fun isActive(view: View): Boolean = true

    @Implementation
    override fun hideSoftInputFromWindow(
      windowToken: IBinder?,
      flags: Int,
      resultReceiver: ResultReceiver?,
    ): Boolean {
      hideRequests++
      receiver = resultReceiver
      return true
    }

    companion object {
      var hideRequests = 0
      var receiver: ResultReceiver? = null
    }
  }

  private class Screen(activity: Activity) {
    val field = KeyboardSafeEditText(activity)
    val ok = Button(activity).apply { id = android.R.id.button1 }
    val cancel = Button(activity).apply { id = android.R.id.button2 }
    var clicks = 0

    init {
      ok.setOnClickListener { clicks++ }
      activity.setContentView(
        LinearLayout(activity).apply {
          addView(field)
          addView(ok)
          addView(cancel)
        }
      )
    }
  }

  private fun screen(): Screen {
    val activity = Robolectric.buildActivity(Activity::class.java).setup().get()
    activity.setTheme(R.style.Theme_AppCompat)
    return Screen(activity).also { shadowOf(Looper.getMainLooper()).idle() }
  }

  @Test
  fun dialogButtonsInTheFieldsWindowAreCovered() {
    val screen = screen()

    assertTrue(screen.ok.getTag(io.github.aaron_gh.sandfly.utils.R.id.keyboard_first_close_installed) == true)
    assertTrue(
      screen.cancel.getTag(io.github.aaron_gh.sandfly.utils.R.id.keyboard_first_close_installed) == true
    )
  }

  @Test
  fun clickWithoutAKeyboardRunsAtOnce() {
    val screen = screen()

    assertTrue(screen.ok.performAccessibilityAction(AccessibilityNodeInfo.ACTION_CLICK, null))
    KeyboardFirstClose.click(screen.ok)

    assertEquals(2, screen.clicks)
  }

  @Test
  fun runWithoutAKeyboardRunsAtOnce() {
    val screen = screen()
    var ran = false

    KeyboardFirstClose.run(screen.field) { ran = true }

    assertTrue(ran)
  }

  @Test
  fun secondInstallKeepsTheFirstDelegate() {
    val screen = screen()
    val delegate = screen.ok.accessibilityDelegate

    KeyboardFirstClose.installOnButtons(screen.field)

    assertSame(delegate, screen.ok.accessibilityDelegate)
  }

  @Test
  fun previousDelegateStillAnswers() {
    val activity = Robolectric.buildActivity(Activity::class.java).setup().get()
    var asked: Int? = null
    val ok =
      Button(activity).apply {
        id = android.R.id.button1
        accessibilityDelegate =
          object : View.AccessibilityDelegate() {
            override fun performAccessibilityAction(host: View, action: Int, args: Bundle?): Boolean {
              asked = action
              return true
            }
          }
      }
    activity.setContentView(LinearLayout(activity).apply { addView(ok) })
    activity.setTheme(R.style.Theme_AppCompat)
    (ok.parent as LinearLayout).addView(KeyboardSafeEditText(activity))
    shadowOf(Looper.getMainLooper()).idle()

    assertTrue(ok.performAccessibilityAction(AccessibilityNodeInfo.ACTION_LONG_CLICK, null))
    assertEquals(AccessibilityNodeInfo.ACTION_LONG_CLICK, asked)
    assertTrue(ok.performAccessibilityAction(AccessibilityNodeInfo.ACTION_CLICK, null))
    assertEquals(AccessibilityNodeInfo.ACTION_CLICK, asked)
  }

  /** A screen in a window above the keyboard, as the screen reader's overlay dialogs are. */
  private fun overlayScreen(): Screen {
    ConnectedKeyboard.hideRequests = 0
    ConnectedKeyboard.receiver = null
    val activity = Robolectric.buildActivity(Activity::class.java).setup().get()
    activity.setTheme(R.style.Theme_AppCompat)
    activity.window.attributes =
      activity.window.attributes.apply { type = WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY }
    val screen = Screen(activity)
    shadowOf(Looper.getMainLooper()).idle()
    screen.field.requestFocus()
    return screen
  }

  @Test
  @Config(shadows = [ConnectedKeyboard::class])
  fun clickWaitsUntilTheKeyboardIsHidden() {
    val screen = overlayScreen()

    assertTrue(screen.ok.performAccessibilityAction(AccessibilityNodeInfo.ACTION_CLICK, null))
    // A second click while the keyboard is being hidden is dropped.
    assertTrue(screen.ok.performAccessibilityAction(AccessibilityNodeInfo.ACTION_CLICK, null))
    assertEquals(0, screen.clicks)
    assertEquals(1, ConnectedKeyboard.hideRequests)

    ConnectedKeyboard.receiver!!.send(InputMethodManager.RESULT_HIDDEN, null)
    shadowOf(Looper.getMainLooper()).idle()
    assertEquals(1, screen.clicks)

    // The timeout that was set doesn't click again.
    shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(KeyboardFirstClose.TIMEOUT_MS))
    assertEquals(1, screen.clicks)
  }

  @Test
  @Config(shadows = [ConnectedKeyboard::class])
  fun clickRunsAfterTheTimeoutWithoutAnAnswer() {
    val screen = overlayScreen()

    KeyboardFirstClose.click(screen.ok)
    shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(KeyboardFirstClose.TIMEOUT_MS - 1))
    assertEquals(0, screen.clicks)
    shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(1))
    assertEquals(1, screen.clicks)
  }

  @Test
  fun onlyApplicationWindowsAreToldOfTheKeyboard() {
    assertTrue(KeyboardFirstClose.isBelowKeyboard(WindowManager.LayoutParams.TYPE_APPLICATION))
    assertTrue(
      KeyboardFirstClose.isBelowKeyboard(WindowManager.LayoutParams.TYPE_APPLICATION_ATTACHED_DIALOG)
    )
    assertFalse(
      KeyboardFirstClose.isBelowKeyboard(WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY)
    )
  }

  @Test
  fun packageOfInputMethodId() {
    assertEquals(
      "com.touchtype.swiftkey",
      KeyboardUtils.packageOfInputMethodId("com.touchtype.swiftkey/com.touchtype.KeyboardService"),
    )
    assertEquals("com.example", KeyboardUtils.packageOfInputMethodId("com.example/.Keyboard"))
    assertNull(KeyboardUtils.packageOfInputMethodId(null))
    assertNull(KeyboardUtils.packageOfInputMethodId(""))
    assertNull(KeyboardUtils.packageOfInputMethodId("no-slash"))
  }
}
