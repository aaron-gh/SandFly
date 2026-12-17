package io.github.aaron_gh.sandfly.screenreader.interpreters

import android.view.View
import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.action.NavigationAction
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.record.FocusActionInfo
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.record.FocusActionRecord
import io.github.aaron_gh.sandfly.utils.monitor.InputModeTracker
import io.github.aaron_gh.sandfly.utils.output.ScrollActionRecord
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class StaleListSelectionTest {
  private fun node(parent: AccessibilityNodeInfoCompat? = null): AccessibilityNodeInfoCompat {
    val raw = AccessibilityNodeInfo.obtain(View(RuntimeEnvironment.getApplication()))
    raw.isVisibleToUser = true
    if (parent != null) shadowOf(parent.unwrap()).addChild(raw)
    return AccessibilityNodeInfoCompat.wrap(raw)
  }

  private val list = node()
  private val tab = node(node(list))
  private val row = node(list)
  private val scroll =
    ScrollActionRecord(1, null, list, ScrollActionRecord.ACTION_AUTO_SCROLL, 100,
      ScrollActionRecord.FOCUS)

  private fun superseded(
    target: AccessibilityNodeInfoCompat = tab,
    time: Long = 205,
    focus: AccessibilityNodeInfoCompat = row,
    moved: Long = 222,
    key: Long = 0,
    mode: Int = InputModeTracker.INPUT_MODE_TOUCH,
    source: Int = FocusActionInfo.LOGICAL_NAVIGATION,
    record: ScrollActionRecord? = scroll,
  ): Boolean {
    val action = NavigationAction.Builder().setInputMode(mode)
      .setAction(NavigationAction.DIRECTIONAL_NAVIGATION).build()
    val info = FocusActionInfo.builder().setSourceAction(source).setNavigationAction(action).build()
    return InputFocusInterpreter.selectionSuperseded(
      time, target, key, FocusActionRecord(focus, info, moved), record)
  }

  @Test fun anOlderSelectionInTheListCannotUndoTheNewerSwipe() {
    assertTrue(superseded())
    assertFalse(superseded(time = 222))
    assertFalse(superseded(time = 223))
    assertFalse(superseded(time = 99))
    assertFalse(superseded(time = 1100, moved = 1120))
    assertFalse(superseded(record = null))
    assertFalse(superseded(record =
      ScrollActionRecord(1, null, list, ScrollActionRecord.ACTION_SCROLL_COMMAND, 100,
        ScrollActionRecord.FOCUS)))
  }

  @Test fun leavesOtherListsAndTheCurrentItemAlone() {
    assertFalse(superseded(target = row))
    assertFalse(superseded(target = node(node())))
    assertFalse(superseded(focus = node(node())))
  }

  @Test fun keepsKeyboardEditingAndOtherFocusChanges() {
    assertFalse(superseded(key = 103))
    assertFalse(superseded(mode = InputModeTracker.INPUT_MODE_KEYBOARD))
    assertFalse(superseded(source = FocusActionInfo.FOCUS_SYNCHRONIZATION))
    tab.isFocused = true
    assertFalse(superseded())
    tab.isFocused = false
    tab.isEditable = true
    assertFalse(superseded())
  }
}
