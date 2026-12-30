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

import android.text.TextUtils
import androidx.annotation.VisibleForTesting
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoUtils

/**
 * The keys of phone app dialpads, whose labels give the digit and its letters, such as "2 ABC" in
 * Samsung's Phone app or "2,ABC" in Google's. With Verbosity > Speak only the digit on dialpad keys
 * on, such a key is read as its digit alone. Only a clickable item of a phone app whose own label
 * is a digit followed by capital letters, or + on the 0 key, counts as a key.
 */
object DialpadKeys {
  /** Phone apps with a dialpad, and their call screens. */
  private val PHONE_APPS =
    setOf(
      "com.android.dialer",
      "com.google.android.dialer",
      "com.android.incallui",
      "com.samsung.android.dialer",
      "com.samsung.android.incallui",
    )

  /** Longest label checked; a key's label is short. */
  private const val MAX_LABEL = 24

  /**
   * A digit, then its letters in capitals, or + on the 0 key, maybe followed by the letters of a
   * second alphabet, separated by spaces, commas or full stops.
   */
  private val KEY_LABEL = Regex("""^\s*(\d)[\s,.]+(?:\+|\p{Lu}{3,4})(?:[\s,.]+\p{Lu}{2,5})?[\s,.]*$""")

  /** The digit of [node] when it is a dialpad key and [digitsOnly] is on, otherwise null. */
  @JvmStatic
  fun label(node: AccessibilityNodeInfoCompat?, digitsOnly: Boolean): CharSequence? {
    if (!digitsOnly || node == null) return null
    val packageName = node.packageName?.toString() ?: return null
    if (packageName !in PHONE_APPS || !AccessibilityNodeInfoUtils.isClickable(node)) return null
    val description = node.contentDescription
    val label = if (TextUtils.getTrimmedLength(description ?: "") > 0) description else node.text
    return digitOf(packageName, label)
  }

  /** The digit of a key labelled [label] in the app [packageName], or null when it isn't one. */
  @VisibleForTesting
  @JvmStatic
  fun digitOf(packageName: String?, label: CharSequence?): String? {
    if (packageName !in PHONE_APPS || label == null || label.length > MAX_LABEL) return null
    return KEY_LABEL.matchEntire(label)?.groupValues?.get(1)
  }
}
