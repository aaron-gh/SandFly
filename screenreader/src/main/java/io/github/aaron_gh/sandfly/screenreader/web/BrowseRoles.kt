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

package io.github.aaron_gh.sandfly.screenreader.web

import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoUtils

/**
 * The role of a web page's node, by Chromium's role names, from the role that the browser engine
 * reports: Chromium's own, or Gecko's in Firefox, mapped to Chromium's name for the same thing.
 */
object BrowseRoles {

  private const val GECKO_ROLE_KEY = "AccessibilityNodeInfo.geckoRole"

  /** Gecko's role names, without spaces, and the Chromium names they map to. */
  private val GECKO_ROLES =
    mapOf(
      "textleaf" to "staticText",
      "statictext" to "staticText",
      "text" to "genericContainer",
      "section" to "genericContainer",
      "paragraph" to "paragraph",
      "heading" to "heading",
      "link" to "link",
      "pushbutton" to "button",
      "button" to "button",
      "togglebutton" to "toggleButton",
      "buttonmenu" to "popUpButton",
      "checkbutton" to "checkBox",
      "checkbox" to "checkBox",
      "checkmenuitem" to "menuItemCheckBox",
      "radiobutton" to "radioButton",
      "radiomenuitem" to "menuItemRadio",
      "switch" to "switch",
      "entry" to "textField",
      "passwordtext" to "textField",
      "searchbox" to "searchBox",
      "editcombobox" to "textFieldWithComboBox",
      "combobox" to "comboBoxSelect",
      "listbox" to "listBox",
      "option" to "listBoxOption",
      "comboboxoption" to "listBoxOption",
      "richoption" to "listBoxOption",
      "listboxoption" to "listBoxOption",
      "combobox list" to "listBox",
      "comboboxlist" to "listBox",
      "list" to "list",
      "listitem" to "listItem",
      "listitemmarker" to "listMarker",
      "table" to "table",
      "grid" to "grid",
      "treetable" to "treeGrid",
      "row" to "row",
      "cell" to "cell",
      "gridcell" to "gridCell",
      "columnheader" to "columnHeader",
      "rowheader" to "rowHeader",
      "caption" to "caption",
      "graphic" to "image",
      "image" to "image",
      "figure" to "figure",
      "slider" to "slider",
      "spinbutton" to "spinButton",
      "progressbar" to "progressIndicator",
      "meter" to "meter",
      "outline" to "tree",
      "outlineitem" to "treeItem",
      "dialog" to "dialog",
      "alertdialog" to "alertDialog",
      "alert" to "alert",
      "menupopup" to "menu",
      "menubar" to "menuBar",
      "menuitem" to "menuItem",
      "pagetab" to "tab",
      "pagetablist" to "tabList",
      "propertypage" to "tabPanel",
      "toolbar" to "toolbar",
      "grouping" to "group",
      "textcontainer" to "genericContainer",
      "separator" to "splitter",
      "note" to "note",
      "term" to "term",
      "definition" to "definition",
      "blockquote" to "blockquote",
      "mark" to "mark",
      "strong" to "strong",
      "emphasis" to "emphasis",
      "code" to "code",
      "subscript" to "subscript",
      "superscript" to "superscript",
      "contentdeletion" to "contentDeletion",
      "contentinsertion" to "contentInsertion",
      "label" to "labelText",
      "landmark" to "landmark",
      "region" to "region",
      "form" to "form",
      "article" to "article",
      "document" to "rootWebArea",
      "internalframe" to "iframe",
      "math" to "mathMLMath",
      "summary" to "disclosureTriangle",
      "details" to "details",
      "status" to "status",
      "timer" to "timer",
      "log" to "log",
    )

  /**
   * Whether [node] is text, or an element that marks text within a line, such as bold or a
   * subscript, in Chromium or Gecko: its text is part of the words around it.
   */
  @JvmStatic
  fun isTextLevel(node: AccessibilityNodeInfoCompat): Boolean = of(node) in TEXT_LEVEL_ROLES

  /** Roles of text and of elements that mark text within a line. */
  private val TEXT_LEVEL_ROLES =
    setOf(
      "staticText", "inlineTextBox", "strong", "emphasis", "mark", "contentDeletion",
      "contentInsertion", "subscript", "superscript", "abbr", "code", "time", "ruby",
      "rubyAnnotation",
    )

  /** Whether Gecko, the engine of Firefox, shows [node]. */
  @JvmStatic
  fun isGecko(node: AccessibilityNodeInfoCompat): Boolean = node.extras.containsKey(GECKO_ROLE_KEY)

  /** The role of [node] by Chromium's names, or null if the engine reports none. */
  @JvmStatic
  fun of(node: AccessibilityNodeInfoCompat): String? {
    AccessibilityNodeInfoUtils.getChromeRole(node)?.let { return it.toString() }
    val gecko = node.extras.getCharSequence(GECKO_ROLE_KEY)?.toString() ?: return null
    if (gecko.isEmpty()) {
      // Gecko gives headings and some landmarks, such as navigation and named regions, no role,
      // only a description of it in the language of Firefox.
      val description = node.roleDescription?.toString().orEmpty()
      if (isGeckoHeading(node)) return "heading"
      if (description.isNotBlank()) return "landmark"
    }
    return GECKO_ROLES[gecko.replace(" ", "").lowercase()] ?: gecko
  }

  /**
   * [text], the text of [node], without the bullet that Gecko puts at its start when [node] is a
   * list item, such as a tree or menu item of a list, whose first child is the bullet.
   */
  @JvmStatic
  fun withoutBullet(node: AccessibilityNodeInfoCompat, text: CharSequence?): CharSequence? {
    if (text.isNullOrEmpty() || text[0].isLetterOrDigit()) return text
    if (node.childCount == 0 || !isGecko(node)) return text
    val first = node.getChild(0) ?: return text
    if (of(first) != "listMarker") return text
    val bullet = first.text ?: return text
    if (bullet.isEmpty() || bullet.any { it.isLetterOrDigit() }) return text
    if (!text.startsWith(bullet)) return text
    return text.subSequence(bullet.length, text.length)
  }

  /**
   * Whether [child] says nothing that its [parent]'s text doesn't: Gecko gives an item such as a
   * menu item the text of what is inside it as well as children with that text.
   */
  @JvmStatic
  fun isPartOfParentText(parent: AccessibilityNodeInfoCompat, child: AccessibilityNodeInfoCompat): Boolean {
    if (child.childCount != 0 || !child.contentDescription.isNullOrEmpty()) return false
    val parentText = parent.text
    val childText = child.text?.trim()
    if (parentText.isNullOrBlank() || childText.isNullOrEmpty()) return false
    return isGecko(parent) && parentText.contains(childText)
  }

  /**
   * Whether [node], which Gecko gives no role, is a heading: Gecko describes a heading's role only
   * as "heading level 2" or the same in the language of Firefox, and gives no other role.
   */
  private fun isGeckoHeading(node: AccessibilityNodeInfoCompat): Boolean {
    val description = node.roleDescription?.toString() ?: return false
    return description.count { it.isDigit() } == 1 && description.any { it in '1'..'6' }
  }
}
