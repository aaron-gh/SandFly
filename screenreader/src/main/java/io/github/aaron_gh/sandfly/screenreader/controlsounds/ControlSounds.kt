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

package io.github.aaron_gh.sandfly.screenreader.controlsounds

import android.content.Context
import android.graphics.Rect
import android.text.TextUtils
import androidx.annotation.RawRes
import androidx.annotation.VisibleForTesting
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import androidx.core.view.accessibility.AccessibilityWindowInfoCompat
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.SandFlyService
import io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoUtils
import io.github.aaron_gh.sandfly.utils.Role
import io.github.aaron_gh.sandfly.utils.traversal.ReorderedChildrenIterator
import io.github.aaron_gh.sandfly.libraries.utils.device.ScreenUtils
import java.util.Locale

/**
 * Control sounds, as in the Unspoken add-on for NVDA: each kind of control has its own sound,
 * played from where the control is on the screen, in place of the focus sound. The kinds of
 * control are Unspoken's. Each has a sound and a vibration of SandFly's own, which a sound theme
 * can replace.
 */
object ControlSounds {
  /** The sound of each kind of control, by the name of its theme sound and individual switch. */
  @JvmField
  val SOUNDS: Map<String, Int> =
    linkedMapOf(
      "control_button" to R.raw.control_button,
      "control_checkbox" to R.raw.control_checkbox,
      "control_radio_button" to R.raw.control_radio_button,
      "control_edit_text" to R.raw.control_edit_text,
      "control_combo_box" to R.raw.control_combo_box,
      "control_slider" to R.raw.control_slider,
      "control_progress_bar" to R.raw.control_progress_bar,
      "control_link" to R.raw.control_link,
      "control_image" to R.raw.control_image,
      "control_clock" to R.raw.control_clock,
      "control_tab" to R.raw.control_tab,
      "control_menu_item" to R.raw.control_menu_item,
      "control_list_item" to R.raw.control_list_item,
      "control_tree_item" to R.raw.control_tree_item,
    )

  /** Children looked at when a focused item stands for the controls inside it. */
  private const val MAX_CHILDREN_SEARCHED = 40

  /** Sounds for the roles Chrome gives web elements, as Unspoken maps NVDA's roles. */
  private val CHROME_CONTROLS =
    mapOf(
      "button" to R.raw.control_button,
      "popUpButton" to R.raw.control_button,
      "disclosureTriangle" to R.raw.control_button,
      "checkBox" to R.raw.control_checkbox,
      "switch" to R.raw.control_checkbox,
      "toggleButton" to R.raw.control_checkbox,
      "menuItemCheckBox" to R.raw.control_checkbox,
      "radioButton" to R.raw.control_radio_button,
      "menuItemRadio" to R.raw.control_radio_button,
      "textField" to R.raw.control_edit_text,
      "searchBox" to R.raw.control_edit_text,
      "comboBoxSelect" to R.raw.control_combo_box,
      "comboBoxMenuButton" to R.raw.control_combo_box,
      "comboBoxGrouping" to R.raw.control_combo_box,
      "textFieldWithComboBox" to R.raw.control_combo_box,
      "slider" to R.raw.control_slider,
      "spinButton" to R.raw.control_slider,
      "progressIndicator" to R.raw.control_progress_bar,
      "meter" to R.raw.control_progress_bar,
      "link" to R.raw.control_link,
      "image" to R.raw.control_image,
      "svgRoot" to R.raw.control_image,
      "canvas" to R.raw.control_image,
    )

  private val CHROME_ITEMS =
    mapOf(
      "tab" to R.raw.control_tab,
      "menuItem" to R.raw.control_menu_item,
      "menuListOption" to R.raw.control_menu_item,
      "listItem" to R.raw.control_list_item,
      "listBoxOption" to R.raw.control_list_item,
      "treeItem" to R.raw.control_tree_item,
    )

  /**
   * Returns the sound for the kind of control [node] is, or 0 if it has none. Controls come before
   * the items they can sit in, so a button in a list sounds like a button.
   */
  @JvmStatic
  @RawRes
  fun soundForRole(node: AccessibilityNodeInfoCompat?): Int {
    if (node == null) return 0
    return controlSound(node).takeIf { it != 0 } ?: itemSound(node)
  }

  /**
   * Returns the sound for focusing [node], or 0 if it has none. An item that is not a control
   * itself, like a row in Settings, gets the sound of the first control inside it that is read as
   * part of it, like the row's switch, and otherwise the sound of the kind of item it is, like a
   * list item. Keys on the keyboard keep the usual focus sound.
   */
  @JvmStatic
  @RawRes
  fun soundForFocus(node: AccessibilityNodeInfoCompat?): Int {
    if (node == null) return 0
    if (AccessibilityNodeInfoUtils.getWindowType(node) ==
      AccessibilityWindowInfoCompat.TYPE_INPUT_METHOD
    ) {
      return 0
    }
    controlSound(node).let { if (it != 0) return it }
    soundOfChildren(node, intArrayOf(MAX_CHILDREN_SEARCHED)).let { if (it != 0) return it }
    return itemSound(node)
  }

  /** Controls: things that do something when activated, and images. */
  @RawRes
  private fun controlSound(node: AccessibilityNodeInfoCompat): Int {
    CHROME_CONTROLS[chromeRole(node)]?.let { return it }
    val sound =
      when (Role.getRole(node)) {
        Role.ROLE_BUTTON,
        Role.ROLE_IMAGE_BUTTON,
        Role.ROLE_FLOATING_ACTION_BUTTON,
        Role.ROLE_VOICE_DICTATION_BUTTON -> R.raw.control_button
        // Unspoken plays the checkbox sound for toggle buttons, and switches are the same thing.
        Role.ROLE_CHECK_BOX,
        Role.ROLE_SWITCH,
        Role.ROLE_TOGGLE_BUTTON -> R.raw.control_checkbox
        Role.ROLE_RADIO_BUTTON,
        Role.ROLE_CHECKED_TEXT_VIEW -> R.raw.control_radio_button
        Role.ROLE_EDIT_TEXT -> R.raw.control_edit_text
        Role.ROLE_DROP_DOWN_LIST -> R.raw.control_combo_box
        Role.ROLE_SEEK_CONTROL,
        Role.ROLE_NUMBER_PICKER -> R.raw.control_slider
        Role.ROLE_PROGRESS_BAR -> R.raw.control_progress_bar
        Role.ROLE_IMAGE -> R.raw.control_image
        else -> 0
      }
    if (sound != 0) return sound
    return if (className(node).contains("TextClock")) R.raw.control_clock else 0
  }

  /** Items: the parts of tab bars, menus and lists, which are often not controls of their own. */
  @RawRes
  private fun itemSound(node: AccessibilityNodeInfoCompat): Int {
    CHROME_ITEMS[chromeRole(node)]?.let { return it }
    val className = className(node)
    val parent = node.parent
    val parentClassName = parent?.let { className(it) } ?: ""
    val parentRole = Role.getRole(parent)
    return when {
      isTab(node, parent) -> R.raw.control_tab
      className.contains("ListMenuItemView") ||
        parentClassName.contains("MenuDropDownListView") -> R.raw.control_menu_item
      node.collectionItemInfo != null ||
        parentRole == Role.ROLE_LIST ||
        parentRole == Role.ROLE_GRID ||
        parentRole == Role.ROLE_STAGGERED_GRID -> R.raw.control_list_item
      else -> 0
    }
  }

  /** Whether [node], with the parent [parent], is a tab of a native tab bar. */
  @JvmStatic
  fun isTab(node: AccessibilityNodeInfoCompat, parent: AccessibilityNodeInfoCompat?): Boolean =
    Role.getRole(node) == Role.ROLE_ACTION_BAR_TAB ||
      className(node).contains("TabView") ||
      Role.getRole(parent) == Role.ROLE_TAB_BAR ||
      (parent?.let { className(it) } ?: "").contains("TabLayout") ||
      isTabDescription(node.roleDescription, SandFlyService.getInstance())

  /**
   * Whether [description] is the role description of a tab. Compose, and apps such as Instagram,
   * describe their tabs only by it, in the language of the phone: "Tab" in English, "Karta" in
   * Slovak. Android has no other way to tell. The word of the phone's language is SandFly's own
   * name of the item type, from [context], which matches the apps' where the translations agree.
   */
  @VisibleForTesting(otherwise = VisibleForTesting.PRIVATE)
  fun isTabDescription(description: CharSequence?, context: Context?): Boolean {
    if (description.isNullOrEmpty()) return false
    if (description.toString().equals("tab", ignoreCase = true)) return true
    return context != null && description.toString().equals(tabWord(context), ignoreCase = true)
  }

  /** SandFly's word for a tab and the language it is in, kept until the language changes. */
  @Volatile private var tabWord: Pair<Locale, String>? = null

  private fun tabWord(context: Context): String {
    val locale = context.resources.configuration.locales[0]
    tabWord?.let { (kept, word) -> if (kept == locale) return word }
    val word = context.getString(R.string.item_type_tab)
    tabWord = locale to word
    return word
  }

  private fun chromeRole(node: AccessibilityNodeInfoCompat): String? =
    AccessibilityNodeInfoUtils.getChromeRole(node)?.toString()

  private fun className(node: AccessibilityNodeInfoCompat): String =
    node.className?.toString() ?: ""

  /**
   * Searches the children that are read as part of [node], in reading order, for a control. The
   * descriptions only include children when the node has no content description of its own, and
   * never inside a web view. Images are skipped, because rows often start with an icon before
   * their control, and so are progress bars, which show something about the row, such as a
   * download, rather than being what it does.
   */
  private fun soundOfChildren(node: AccessibilityNodeInfoCompat, budget: IntArray): Int {
    if (Role.getRole(node) == Role.ROLE_WEB_VIEW ||
      !TextUtils.isEmpty(node.contentDescription)
    ) {
      return 0
    }
    val children = ReorderedChildrenIterator.createAscendingIterator(node)
    while (children.hasNext() && budget[0] > 0) {
      val child = children.next() ?: continue
      budget[0]--
      if (!AccessibilityNodeInfoUtils.isVisible(child) ||
        AccessibilityNodeInfoUtils.isAccessibilityFocusable(child)
      ) {
        continue
      }
      val own = controlSound(child)
      if (own != 0 && own != R.raw.control_image && own != R.raw.control_progress_bar) return own
      val sound = soundOfChildren(child, budget)
      if (sound != 0) return sound
    }
    return 0
  }

  /**
   * Returns where the middle of [node] is, as fractions of the screen from its left and top
   * edges, or null if the node has no place on the screen.
   */
  @JvmStatic
  fun screenPosition(node: AccessibilityNodeInfoCompat, context: Context): FloatArray? {
    val bounds = Rect()
    node.getBoundsInScreen(bounds)
    val screen = ScreenUtils.getRealScreenSize(context)
    if (bounds.isEmpty || screen.x <= 0 || screen.y <= 0) return null
    return floatArrayOf(
      (bounds.exactCenterX() / screen.x).coerceIn(0f, 1f),
      (bounds.exactCenterY() / screen.y).coerceIn(0f, 1f),
    )
  }
}
