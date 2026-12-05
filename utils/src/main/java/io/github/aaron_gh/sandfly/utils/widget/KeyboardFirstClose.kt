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

import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.ResultReceiver
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.WindowInsets
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.view.accessibility.AccessibilityNodeProvider
import android.view.inputmethod.InputMethodManager
import androidx.annotation.VisibleForTesting
import androidx.core.view.ViewCompat
import io.github.aaron_gh.sandfly.utils.R

/**
 * Hides the keyboard of a text field in one of the screen reader's own dialogs before a dialog
 * button runs, and runs it once the keyboard is hidden or after [TIMEOUT_MS].
 *
 * A dialog closed while another app's keyboard, such as SwiftKey, was shown for its field held up
 * that keyboard's main thread for Android's 2 s input connection timeouts, one or more times. The
 * screen reader asks the keyboard's window about its contents, and waited as long (report #866).
 * With the keyboard hidden first, the dialog closes without the wait.
 *
 * [installOnButtons] is called by [KeyboardSafeEditText] for the window it is in, so each dialog
 * with such a field has its OK, Cancel and neutral buttons covered: clicks through accessibility
 * actions and touch are held until the keyboard is hidden. Code that closes a dialog itself, such
 * as for the Done key of the keyboard, uses [run] or [click].
 */
object KeyboardFirstClose {
  /** The longest wait for the keyboard to be hidden. */
  const val TIMEOUT_MS = 300L

  private val BUTTON_IDS = intArrayOf(android.R.id.button1, android.R.id.button2, android.R.id.button3)

  /** Holds the buttons of the window that [field] is in until the keyboard is hidden. */
  @JvmStatic
  fun installOnButtons(field: View) {
    val root = field.rootView ?: return
    for (id in BUTTON_IDS) {
      val button = root.findViewById<View>(id) ?: continue
      if (button.getTag(R.id.keyboard_first_close_installed) != null) continue
      button.setTag(R.id.keyboard_first_close_installed, true)
      installAccessibilityClick(button)
      installTouchClick(button)
    }
  }

  /** Clicks [button] once the keyboard of the text field in its window is hidden. */
  @JvmStatic
  fun click(button: View) {
    run(button) { button.performClick() }
  }

  /**
   * Runs [action] once the keyboard of the focused text field in the window of [view] is hidden,
   * or at once if no keyboard is shown for it. Returns at once; while the keyboard is being hidden,
   * further calls for the same window are dropped. [action] doesn't run if the window closes first.
   */
  @JvmStatic
  fun run(view: View, action: Runnable) {
    val root = view.rootView
    if (root?.getTag(R.id.keyboard_first_close_pending) != null) return
    if (root == null || !keyboardMayBeShown(root)) {
      action.run()
      return
    }
    val imm = view.context.getSystemService(InputMethodManager::class.java)
    val handler = Handler(Looper.getMainLooper())
    var done = false
    lateinit var timeout: Runnable
    val finish = {
      if (!done) {
        done = true
        handler.removeCallbacks(timeout)
        root.setTag(R.id.keyboard_first_close_pending, null)
        if (view.isAttachedToWindow) action.run()
      }
    }
    timeout = Runnable { finish() }
    val receiver =
      object : ResultReceiver(handler) {
        override fun onReceiveResult(resultCode: Int, resultData: Bundle?) {
          finish()
        }
      }
    root.setTag(R.id.keyboard_first_close_pending, true)
    val sent =
      try {
        imm?.hideSoftInputFromWindow(root.windowToken, 0, receiver) == true
      } catch (e: RuntimeException) {
        false
      }
    if (!sent) {
      finish()
      return
    }
    handler.postDelayed(timeout, TIMEOUT_MS)
  }

  /**
   * Whether a keyboard may be shown for the focused text field in the window of [root]. A window
   * below the keyboard, such as an activity's dialog, is told whether the keyboard is shown; a
   * window above it, such as an accessibility overlay, isn't, so a connected field counts there.
   */
  private fun keyboardMayBeShown(root: View): Boolean {
    val focused = root.findFocus() ?: return false
    if (!focused.onCheckIsTextEditor()) return false
    val imm = root.context.getSystemService(InputMethodManager::class.java) ?: return false
    if (!imm.isActive(focused)) return false
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
      val insets = root.rootWindowInsets ?: return true
      if (insets.isVisible(WindowInsets.Type.ime())) return true
      val type = (root.layoutParams as? WindowManager.LayoutParams)?.type ?: return true
      return !isBelowKeyboard(type)
    }
    return true
  }

  /** Whether a window of [type] is below the keyboard, and so told whether it is shown. */
  @VisibleForTesting
  @JvmStatic
  fun isBelowKeyboard(type: Int): Boolean = type < WindowManager.LayoutParams.FIRST_SYSTEM_WINDOW

  private fun installAccessibilityClick(button: View) {
    val previous: View.AccessibilityDelegate? =
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        button.accessibilityDelegate
      } else if (ViewCompat.hasAccessibilityDelegate(button)) {
        // Can't be read before Android 10, so it is kept.
        return
      } else {
        null
      }
    button.accessibilityDelegate = HeldClickDelegate(previous)
  }

  private fun installTouchClick(button: View) {
    button.setOnTouchListener { view, event ->
      if (
        event.actionMasked != MotionEvent.ACTION_UP ||
          !view.isEnabled ||
          !view.isClickable ||
          event.x < 0 ||
          event.y < 0 ||
          event.x >= view.width ||
          event.y >= view.height ||
          !keyboardMayBeShownFor(view)
      ) {
        return@setOnTouchListener false
      }
      // The button's own press ends here, and the click runs once the keyboard is hidden.
      val cancel = MotionEvent.obtain(event).apply { action = MotionEvent.ACTION_CANCEL }
      view.onTouchEvent(cancel)
      cancel.recycle()
      run(view) { view.performClick() }
      true
    }
  }

  private fun keyboardMayBeShownFor(view: View): Boolean {
    val root = view.rootView ?: return false
    return root.getTag(R.id.keyboard_first_close_pending) != null || keyboardMayBeShown(root)
  }

  /** Holds a click by an accessibility action, and passes everything else to [previous]. */
  private class HeldClickDelegate(private val previous: View.AccessibilityDelegate?) :
    View.AccessibilityDelegate() {

    override fun performAccessibilityAction(host: View, action: Int, args: Bundle?): Boolean {
      if (action == AccessibilityNodeInfo.ACTION_CLICK && host.isEnabled && keyboardMayBeShownFor(host)) {
        run(host) { clickNow(host, args) }
        return true
      }
      return clickNow(host, args, action)
    }

    private fun clickNow(
      host: View,
      args: Bundle?,
      action: Int = AccessibilityNodeInfo.ACTION_CLICK,
    ): Boolean =
      previous?.performAccessibilityAction(host, action, args)
        ?: super.performAccessibilityAction(host, action, args)

    override fun sendAccessibilityEvent(host: View, eventType: Int) {
      previous?.sendAccessibilityEvent(host, eventType)
        ?: super.sendAccessibilityEvent(host, eventType)
    }

    override fun sendAccessibilityEventUnchecked(host: View, event: AccessibilityEvent) {
      previous?.sendAccessibilityEventUnchecked(host, event)
        ?: super.sendAccessibilityEventUnchecked(host, event)
    }

    override fun dispatchPopulateAccessibilityEvent(host: View, event: AccessibilityEvent): Boolean =
      previous?.dispatchPopulateAccessibilityEvent(host, event)
        ?: super.dispatchPopulateAccessibilityEvent(host, event)

    override fun onPopulateAccessibilityEvent(host: View, event: AccessibilityEvent) {
      previous?.onPopulateAccessibilityEvent(host, event)
        ?: super.onPopulateAccessibilityEvent(host, event)
    }

    override fun onInitializeAccessibilityEvent(host: View, event: AccessibilityEvent) {
      previous?.onInitializeAccessibilityEvent(host, event)
        ?: super.onInitializeAccessibilityEvent(host, event)
    }

    override fun onInitializeAccessibilityNodeInfo(host: View, info: AccessibilityNodeInfo) {
      previous?.onInitializeAccessibilityNodeInfo(host, info)
        ?: super.onInitializeAccessibilityNodeInfo(host, info)
    }

    override fun addExtraDataToAccessibilityNodeInfo(
      host: View,
      info: AccessibilityNodeInfo,
      extraDataKey: String,
      arguments: Bundle?,
    ) {
      previous?.addExtraDataToAccessibilityNodeInfo(host, info, extraDataKey, arguments)
        ?: super.addExtraDataToAccessibilityNodeInfo(host, info, extraDataKey, arguments)
    }

    override fun onRequestSendAccessibilityEvent(
      host: ViewGroup,
      child: View,
      event: AccessibilityEvent,
    ): Boolean =
      previous?.onRequestSendAccessibilityEvent(host, child, event)
        ?: super.onRequestSendAccessibilityEvent(host, child, event)

    override fun getAccessibilityNodeProvider(host: View): AccessibilityNodeProvider? =
      if (previous != null) previous.getAccessibilityNodeProvider(host)
      else super.getAccessibilityNodeProvider(host)
  }
}
