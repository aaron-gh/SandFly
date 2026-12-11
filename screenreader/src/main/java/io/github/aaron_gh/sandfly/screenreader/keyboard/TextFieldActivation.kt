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

import androidx.core.view.accessibility.AccessibilityNodeInfoCompat

/**
 * The text field that SandFly focus moved to, with a SandFly command or by touch, and that hasn't
 * been activated or typed into since. Arrow key navigation moves past such a field even where the
 * app gave it input focus: moving onto a text field reads it, and editing starts when the user
 * activates it or types into it, or reaches it with Tab where Tab starts editing.
 *
 * Also whether the user is interacting with a control that takes the arrow keys, such as a radio
 * group or a tab list in web content: activated it, or reached it with Tab where Tab starts editing,
 * and didn't move SandFly focus since. The app's own focus moves within the control, such as to the
 * next radio button, keep the interaction.
 */
class TextFieldActivation {
  /** The text field SandFly focus moved to, until it is activated or typed into. */
  private var movedTo: AccessibilityNodeInfoCompat? = null

  /** The item SandFly focus was last on. */
  private var lastFocus: AccessibilityNodeInfoCompat? = null

  /**
   * Whether an item was activated, or Tab that starts editing pressed, since the last key press or
   * touch, so that a text field the activation moves SandFly focus to, such as a search field that a
   * Search button opens, is edited.
   */
  private var activated = false

  /** Whether the user is interacting with a control that takes the arrow keys. */
  private var interacting = false

  // A native Tab can put input focus on a field while the keymap still reads it before activation.
  private var readingWebTabWindow: Int? = null

  /**
   * SandFly focus moved to [node]. [moving] is whether the user moved it, with a SandFly command or
   * by touch, rather than typed or opened a new screen since. [usesArrowKeys] says whether [node] is
   * a control that takes the arrow keys; it is asked only after an activation or Tab.
   */
  @JvmOverloads
  fun onAccessibilityFocused(
    node: AccessibilityNodeInfoCompat,
    moving: Boolean,
    usesArrowKeys: () -> Boolean = { false },
  ) {
    // SandFly focus put back on the same item, such as after the app changed the screen, isn't a
    // move.
    if (node == lastFocus) {
      return
    }
    lastFocus = node
    movedTo = node.takeIf { moving && !activated && it.isEditable }
    interacting =
      when {
        activated -> !node.isEditable && usesArrowKeys()
        // The user moved SandFly focus on, away from the control.
        moving -> false
        // The app moved focus, such as the arrow keys to the next radio button of a group.
        else -> interacting
      }
  }

  /** A key other than a modifier was pressed, or the screen touched. */
  fun onInput() {
    activated = false
    readingWebTabWindow = null
  }

  /**
   * The user ran Click, as with Enter or Up Arrow + Down Arrow. [focusUsesArrowKeys] is whether
   * SandFly focus is on a control that takes the arrow keys, which the user then interacts with.
   */
  @JvmOverloads
  fun onActivated(focusUsesArrowKeys: Boolean = false) {
    activated = true
    movedTo = null
    if (focusUsesArrowKeys) {
      interacting = true
    }
  }

  /** Tab or Shift + Tab ran where Tab starts editing: the item it reaches is activated. */
  fun onTab() {
    activated = true
  }

  fun onWebTabWithoutEditing(windowId: Int) {
    readingWebTabWindow = windowId
  }

  fun isReadingWebTab(windowId: Int): Boolean = readingWebTabWindow == windowId

  /** [node] was clicked, as by a double tap. */
  fun onClicked(node: AccessibilityNodeInfoCompat) {
    if (node == movedTo) {
      movedTo = null
    }
  }

  /** A key that types or edits went to the app. */
  fun onTyped() {
    movedTo = null
  }

  /**
   * Escape ended editing [field], or interacting with a control: the field is read again, as if
   * SandFly focus had moved to it.
   */
  fun onStopEditing(field: AccessibilityNodeInfoCompat?) {
    movedTo = field?.takeIf { it.isEditable }
    interacting = false
    activated = false
  }

  /** Whether [node] is the text field SandFly focus moved to and that is not being edited. */
  fun isMovedTo(node: AccessibilityNodeInfoCompat?): Boolean = node != null && node == movedTo

  /** Whether the user is interacting with a control that takes the arrow keys. */
  fun isInteracting(): Boolean = interacting

  fun reset() {
    readingWebTabWindow = null
    movedTo = null
    lastFocus = null
    activated = false
    interacting = false
  }
}
