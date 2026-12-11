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

package io.github.aaron_gh.sandfly.screenreader.keyboard

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.view.KeyEvent
import android.view.View
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.screenreader.Feedback
import io.github.aaron_gh.sandfly.screenreader.Pipeline
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.AccessibilityFocusMonitor
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.NavigationTarget
import io.github.aaron_gh.sandfly.utils.FormFactorUtils
import io.github.aaron_gh.sandfly.utils.Performance.EventId
import io.github.aaron_gh.sandfly.utils.ServiceStateListener
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import io.github.aaron_gh.sandfly.utils.traversal.TraversalStrategy
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.util.ReflectionHelpers
import org.robolectric.util.ReflectionHelpers.ClassParameter

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class WebTabKeyEventTest {
  private val context: Context = RuntimeEnvironment.getApplication()
  private lateinit var manager: KeyComboManager
  private var sandFlyFocus: AccessibilityNodeInfoCompat? = null
  private var inputFocusNode: AccessibilityNodeInfoCompat? = null
  private var time = 1_000L
  private val searches = mutableListOf<Feedback.WebAction>()
  private val activation = mutableListOf<String>()

  @Before
  fun setUp() {
    FormFactorUtils.initialize(context)
    val keymap = context.getString(Keymap.NVDA.valueRes)
    SharedPreferencesUtils.getSharedPreferences(context)
      .edit()
      .clear()
      .putString(context.getString(R.string.pref_select_keymap_key), keymap)
      .putBoolean(context.getString(R.string.pref_smart_browse_mode_key), true)
      .putString(
        KeymapBehaviors.prefKey(KeymapSetting.TEXT_FIELDS, keymap),
        TextFieldEditing.ON_ACTIVATION.value,
      )
      .commit()

    val monitor =
      object : AccessibilityFocusMonitor(null, null, null) {
        override fun getInputFocus() = inputFocusNode

        override fun getAccessibilityFocus(useInputFocusIfEmpty: Boolean) = sandFlyFocus
      }
    val service = Robolectric.buildService(TestService::class.java).create().get()
    val pipeline = Pipeline.FeedbackReturner { feedback ->
      for (part in feedback.failovers()) {
        part.webAction()?.let { searches += it }
      }
      true
    }
    val mapper =
      object : KeyComboMapper(
        service,
        pipeline,
        null,
        null,
        null,
        null,
        null,
        null,
        null,
        null,
        monitor,
        null,
        null,
        null,
      ) {
        override fun interruptByKeyCombo(performedAction: SandFlyPhysicalKeyboardShortcut) {}

        override fun performKeyComboAction(
          action: SandFlyPhysicalKeyboardShortcut,
          eventId: EventId?,
        ): Boolean {
          if (action == SandFlyPhysicalKeyboardShortcut.PERFORM_CLICK) {
            activation += "click"
            return true
          }
          return super.performKeyComboAction(action, eventId)
        }
      }
    manager = KeyComboManager.create(context)
    manager.onServiceStateChanged(ServiceStateListener.SERVICE_STATE_ACTIVE)
    manager.testing_setKeyComboMapper(mapper)
    ReflectionHelpers.setField(manager, "accessibilityFocusMonitor", monitor)
    ReflectionHelpers.setField(manager, "analytics", object : SandFlyAnalytics {})
  }

  @Test
  fun tabGoesToThePageFromTheSharedFocus() {
    val link = webNode()
    setInputFocus(link)
    setSandFlyFocus(link)

    assertEquals(false to false, press(KeyEvent.KEYCODE_TAB))
    assertTrue(searches.isEmpty())
  }

  @Test
  fun shiftTabGoesToThePageFromTheSharedFocus() {
    val link = webNode()
    setInputFocus(link)
    setSandFlyFocus(link)

    key(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_SHIFT_LEFT, KeyEvent.META_SHIFT_ON)
    assertEquals(false to false, press(KeyEvent.KEYCODE_TAB, KeyEvent.META_SHIFT_ON))
    key(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_SHIFT_LEFT)
    assertTrue(searches.isEmpty())
  }

  @Test
  fun tabSearchesFromSandFlyFocusWhenInputFocusIsElsewhere() {
    val readingPosition = webNode()
    setInputFocus(webNode())
    setSandFlyFocus(readingPosition)

    assertEquals(true to true, press(KeyEvent.KEYCODE_TAB))
    val request = searches.single()
    assertEquals(Feedback.WebAction.Action.HTML_DIRECTION, request.action())
    assertEquals(readingPosition, request.target())
    val navigation = requireNotNull(request.navigationAction())
    assertEquals(NavigationTarget.TARGET_HTML_ELEMENT_FOCUSABLE_ITEM, navigation.targetType)
    assertEquals(TraversalStrategy.SEARCH_FOCUS_FORWARD, navigation.searchDirection)
  }

  @Test
  fun nativeTabReadsWebFieldUntilEnterWithOnActivation() {
    val link = webNode()
    val field = webNode(editable = true)
    setInputFocus(link)
    setSandFlyFocus(link)
    assertTrue(manager.isBrowseModeEnabled)

    assertEquals(false to false, press(KeyEvent.KEYCODE_TAB))
    setInputFocus(field)
    setSandFlyFocus(field)
    assertTrue(manager.isBrowseModeEnabled)
    assertTrue(activation.isEmpty())

    assertEquals(true to true, press(KeyEvent.KEYCODE_ENTER))
    assertEquals(listOf("click"), activation)
    assertFalse(manager.isBrowseModeEnabled)
    assertEquals(false to false, press(KeyEvent.KEYCODE_DPAD_DOWN))
  }

  @Test
  fun enterRequestsInputFocusBeforeClickingWebField() {
    val field = webNode(editable = true)
    shadowOf(field.unwrap()).setOnPerformActionListener { action, _ ->
      if (action == AccessibilityNodeInfo.ACTION_FOCUS) {
        activation += "request input focus"
        true
      } else {
        false
      }
    }
    setInputFocus(webNode())
    setSandFlyFocus(field)

    assertEquals(true to true, press(KeyEvent.KEYCODE_ENTER))
    assertEquals(listOf("request input focus", "click"), activation)
  }

  private fun webNode(editable: Boolean = false): AccessibilityNodeInfoCompat =
    AccessibilityNodeInfoCompat.wrap(
      AccessibilityNodeInfo.obtain(View(context)).apply {
        className = "android.webkit.WebView"
        isEnabled = true
        isFocusable = true
        isEditable = editable
        addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_NEXT_HTML_ELEMENT)
        addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_PREVIOUS_HTML_ELEMENT)
      }
    ).also { it.seal(true) }

  private fun AccessibilityNodeInfoCompat.seal(sealed: Boolean) {
    ReflectionHelpers.callInstanceMethod<Void>(
      unwrap(),
      "setSealed",
      ClassParameter.from(java.lang.Boolean.TYPE, sealed),
    )
  }

  private fun AccessibilityNodeInfoCompat.setInputFocused(focused: Boolean) {
    seal(false)
    isFocused = focused
    seal(true)
  }

  private fun setInputFocus(node: AccessibilityNodeInfoCompat) {
    inputFocusNode?.setInputFocused(false)
    inputFocusNode = node
    node.setInputFocused(true)
    sendFocusEvent(AccessibilityEvent.TYPE_VIEW_FOCUSED, node)
  }

  private fun setSandFlyFocus(node: AccessibilityNodeInfoCompat) {
    sandFlyFocus = node
    sendFocusEvent(AccessibilityEvent.TYPE_VIEW_ACCESSIBILITY_FOCUSED, node)
  }

  private fun sendFocusEvent(type: Int, source: AccessibilityNodeInfoCompat) {
    val event = AccessibilityEvent.obtain(type)
    shadowOf(event).setSourceNode(source.unwrap())
    manager.onAccessibilityEvent(event, null)
  }

  private fun key(action: Int, keyCode: Int, modifiers: Int = 0): Boolean {
    time += 10
    return manager.onKeyEvent(KeyEvent(time, time, action, keyCode, 0, modifiers), null)
  }

  private fun press(keyCode: Int, modifiers: Int = 0) =
    key(KeyEvent.ACTION_DOWN, keyCode, modifiers) to key(KeyEvent.ACTION_UP, keyCode, modifiers)

  class TestService : AccessibilityService() {
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}

    override fun onInterrupt() {}
  }
}
