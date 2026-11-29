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

package com.google.android.accessibility.utils

import android.annotation.SuppressLint
import android.graphics.Rect
import android.os.Build
import android.text.SpannableStringBuilder
import android.text.TextUtils
import android.view.accessibility.AccessibilityNodeInfo
import androidx.annotation.VisibleForTesting
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat

/**
 * Cards of apps built with Lynx, such as the flash sale cards of TikTok Shop. Lynx exposes such a
 * card as a clickable view of a Lynx class with no text, description, state or children, and the
 * texts drawn on it, such as a price and a product name, as the views after it under the same
 * parent. A card is named by those texts: the Lynx text views after it, up to the next card, that
 * lie within its bounds, in their order. They are not focused on their own, and touching one
 * focuses its card. With text inside items focused separately, cards and texts are left as Lynx
 * exposes them.
 *
 * The children of a parent are read once and kept until an event can change them, see [clear], for
 * at most [MAX_PARENTS] parents.
 */
object LynxCards {
  private const val CLASS_PREFIX = "com.lynx.tasm.behavior.ui."

  /** Most children of a parent read. Cards and texts after them are left as they are. */
  @VisibleForTesting const val MAX_CHILDREN = 200

  /** Most views after a card checked for its texts. */
  @VisibleForTesting const val MAX_SIBLINGS = 12

  /** Most parents whose cards are kept. */
  private const val MAX_PARENTS = 8

  /** Reads a child with its siblings, on Android 13 and later. */
  @SuppressLint("InlinedApi")
  private const val PREFETCH_SIBLINGS =
    AccessibilityNodeInfo.FLAG_PREFETCH_SIBLINGS or AccessibilityNodeInfo.FLAG_PREFETCH_UNINTERRUPTIBLE

  private val SEPARATOR: CharSequence = ", "

  /** The cards among the children of a parent: each card's texts, and each text's card. */
  private class Cards(
    val texts: Map<AccessibilityNodeInfoCompat, List<AccessibilityNodeInfoCompat>>,
    val cards: Map<AccessibilityNodeInfoCompat, AccessibilityNodeInfoCompat>,
  )

  private val parents =
    object : LinkedHashMap<AccessibilityNodeInfoCompat, Cards>(MAX_PARENTS * 2, 0.75f, true) {
      override fun removeEldestEntry(
        eldest: MutableMap.MutableEntry<AccessibilityNodeInfoCompat, Cards>?
      ): Boolean = size > MAX_PARENTS
    }

  /** The texts that name [node], joined, or null when it is not a card with texts. */
  @JvmStatic
  fun label(node: AccessibilityNodeInfoCompat): CharSequence? {
    if (!isCard(node) || AccessibilityNodeInfoUtils.focusesTextInsideItems()) return null
    val texts = cardsUnder(node.parent)?.texts?.get(node) ?: return null
    val label = SpannableStringBuilder()
    for (text in texts) {
      val said = text.contentDescription?.takeIf { TextUtils.getTrimmedLength(it) > 0 } ?: text.text
      if (said.isNullOrEmpty() || TextUtils.getTrimmedLength(said) == 0) continue
      if (label.isNotEmpty()) label.append(SEPARATOR)
      label.append(said)
    }
    return label.takeIf { it.isNotEmpty() }
  }

  /** The card that [node] is a text of, which is focused in its place, or null. */
  @JvmStatic
  fun cardOf(node: AccessibilityNodeInfoCompat): AccessibilityNodeInfoCompat? {
    if (!isText(node) || AccessibilityNodeInfoUtils.focusesTextInsideItems()) return null
    return cardsUnder(node.parent)?.cards?.get(node)
  }

  /** Forgets the cards read, after an event that can change the nodes. */
  @JvmStatic
  fun clear() {
    synchronized(parents) { parents.clear() }
  }

  @VisibleForTesting
  @JvmStatic
  fun isCard(node: AccessibilityNodeInfoCompat): Boolean =
    isLynx(node) &&
      node.childCount == 0 &&
      AccessibilityNodeInfoUtils.isClickable(node) &&
      TextUtils.isEmpty(node.text) &&
      TextUtils.isEmpty(node.contentDescription) &&
      TextUtils.isEmpty(node.stateDescription)

  private fun isText(node: AccessibilityNodeInfoCompat): Boolean =
    isLynx(node) &&
      node.childCount == 0 &&
      !AccessibilityNodeInfoUtils.takesFocusWhenVisible(node) &&
      (hasWords(node.text) || hasWords(node.contentDescription))

  private fun hasWords(text: CharSequence?): Boolean =
    text != null && TextUtils.getTrimmedLength(text) > 0

  private fun isLynx(node: AccessibilityNodeInfoCompat): Boolean =
    node.className?.startsWith(CLASS_PREFIX) == true

  private fun cardsUnder(parent: AccessibilityNodeInfoCompat?): Cards? {
    if (parent == null) return null
    synchronized(parents) { parents[parent] }?.let {
      return it
    }
    val cards = read(parent)
    synchronized(parents) { parents[parent] = cards }
    return cards
  }

  private fun read(parent: AccessibilityNodeInfoCompat): Cards {
    val texts = HashMap<AccessibilityNodeInfoCompat, MutableList<AccessibilityNodeInfoCompat>>()
    val cards = HashMap<AccessibilityNodeInfoCompat, AccessibilityNodeInfoCompat>()
    val count = minOf(parent.childCount, MAX_CHILDREN)
    if (count > 0 && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      parent.unwrap().getChild(0, PREFETCH_SIBLINGS)
    }
    var card: AccessibilityNodeInfoCompat? = null
    val cardBounds = Rect()
    val bounds = Rect()
    var checked = 0
    for (i in 0 until count) {
      val child = parent.getChild(i) ?: continue
      if (isCard(child)) {
        // A card that isn't on screen isn't focused, and its texts aren't another card's.
        card = child.takeIf { AccessibilityNodeInfoUtils.isVisible(it) }
        child.getBoundsInScreen(cardBounds)
        checked = 0
        continue
      }
      val current = card ?: continue
      if (++checked > MAX_SIBLINGS) {
        card = null
        continue
      }
      if (!isText(child) || !AccessibilityNodeInfoUtils.isVisible(child)) continue
      child.getBoundsInScreen(bounds)
      if (bounds.isEmpty || !cardBounds.contains(bounds)) continue
      texts.getOrPut(current) { ArrayList() }.add(child)
      cards[child] = current
    }
    return Cards(texts, cards)
  }
}
