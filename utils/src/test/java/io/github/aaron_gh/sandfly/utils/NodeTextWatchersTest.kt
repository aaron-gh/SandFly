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

package io.github.aaron_gh.sandfly.utils

import android.graphics.Typeface
import android.text.Editable
import android.text.Spanned
import android.text.TextUtils
import android.text.TextWatcher
import android.text.style.StyleSpan
import android.widget.EditText
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertSame
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * The text of a field in SandFly's own process is the field's own text object. Describing it, such
 * as appending its role, must not run the field's listeners (settings search results disappeared).
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class NodeTextWatchersTest {

  private fun field(changes: MutableList<String>): EditText =
    EditText(RuntimeEnvironment.getApplication()).apply {
      setText("voice")
      text.setSpan(StyleSpan(Typeface.BOLD), 0, 2, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
      addTextChangedListener(
        object : TextWatcher {
          override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

          override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

          override fun afterTextChanged(s: Editable?) {
            changes.add(s.toString())
          }
        }
      )
    }

  @Test
  fun appendingToTheFieldsOwnTextObjectRunsItsListeners() {
    val changes = mutableListOf<String>()
    val field = field(changes)

    TextUtils.concat(field.text, " ", "Edit box")

    assertEquals(listOf("voice ", "voice Edit box"), changes)
  }

  @Test
  fun appendingToTheCopyDoesNotRunTheFieldsListeners() {
    val changes = mutableListOf<String>()
    val field = field(changes)

    val text = AccessibilityNodeInfoUtils.withoutWatchers(field.text)!!
    val described = TextUtils.concat(text, " ", "Edit box")

    assertEquals("voice Edit box", described.toString())
    assertEquals(emptyList<String>(), changes)
    assertEquals("voice", field.text.toString())
    // Other spans are kept.
    assertNotNull((text as Spanned).getSpans(0, text.length, StyleSpan::class.java).singleOrNull())
  }

  @Test
  fun textWithoutWatchersIsReturnedAsItIs() {
    val text = "voice"
    assertSame(text, AccessibilityNodeInfoUtils.withoutWatchers(text))
  }
}
