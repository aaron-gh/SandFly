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

package io.github.aaron_gh.sandfly.screenreader.actor.gemini

import android.os.Looper
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import io.github.aaron_gh.sandfly.screenreader.R
import org.junit.Assert.assertEquals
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
class ApiKeyBoxesTest {
  private fun containerOf(editor: ApiKeyBoxes): ViewGroup =
    (editor.view as ScrollView).getChildAt(0) as ViewGroup

  private fun labelsOf(container: ViewGroup): List<TextView> =
    (0 until container.childCount).map { container.getChildAt(it) }.filter { it !is EditText }.map {
      it as TextView
    }

  private fun boxesOf(container: ViewGroup): List<EditText> =
    (0 until container.childCount).map { container.getChildAt(it) }.filterIsInstance<EditText>()

  @Test
  fun clearingBoxAndMovingFocusRemovesBoxAndKeepsSingleFocus() {
    val context = RuntimeEnvironment.getApplication()
    context.setTheme(androidx.appcompat.R.style.Theme_AppCompat_Light_Dialog)
    val editor = ApiKeyBoxes.create(context, listOf("key-1", "key-2", "key-3"))
    val dialog = AlertDialog.Builder(context).setView(editor.view).show()
    try {
      shadowOf(Looper.getMainLooper()).idle()
      val container = containerOf(editor)
      val initialBoxes = boxesOf(container)
      val initialLabels = labelsOf(container)
      assertEquals(4, initialBoxes.size)
      assertEquals(4, initialLabels.size)
      initialBoxes.zip(initialLabels).forEachIndexed { index, (box, label) ->
        assertEquals(box.id, label.labelFor)
        assertEquals(context.getString(R.string.gemini_api_key_hint_numbered, index + 1), label.text.toString())
      }

      val box1 = initialBoxes[0]
      val box2 = initialBoxes[1]
      val box3 = initialBoxes[2]
      assertTrue(box2.requestFocus())
      box2.setText("")
      assertTrue(box3.requestFocus())
      shadowOf(Looper.getMainLooper()).idle()

      val remainingBoxes = boxesOf(container)
      val remainingLabels = labelsOf(container)
      assertEquals(3, remainingBoxes.size)
      assertEquals(3, remainingLabels.size)
      assertFalse(box1.isFocused)
      assertTrue(box3.isFocused)
      remainingBoxes.zip(remainingLabels).forEachIndexed { index, (box, label) ->
        assertEquals(box.id, label.labelFor)
        assertEquals(context.getString(R.string.gemini_api_key_hint_numbered, index + 1), label.text.toString())
      }
      assertEquals(listOf("key-1", "key-3"), editor.keys())
    } finally {
      dialog.dismiss()
    }
  }

  @Test
  fun typingIntoLastBoxAppendsLabeledEmptyBox() {
    val context = RuntimeEnvironment.getApplication()
    val editor = ApiKeyBoxes.create(context, listOf("key-1"))
    val container = containerOf(editor)
    assertEquals(2, boxesOf(container).size)

    boxesOf(container)[1].setText("key-2")
    val boxes = boxesOf(container)
    val labels = labelsOf(container)
    assertEquals(3, boxes.size)
    assertEquals(3, labels.size)
    assertEquals(boxes[2].id, labels[2].labelFor)
    assertEquals(context.getString(R.string.gemini_api_key_hint_numbered, 3), labels[2].text.toString())
    assertEquals(listOf("key-1", "key-2"), editor.keys())
  }
}
