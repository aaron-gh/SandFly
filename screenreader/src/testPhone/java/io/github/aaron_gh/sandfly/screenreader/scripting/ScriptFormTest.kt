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

package io.github.aaron_gh.sandfly.screenreader.scripting

import android.view.View
import android.view.ViewGroup
import android.widget.CheckedTextView
import androidx.appcompat.view.ContextThemeWrapper
import androidx.recyclerview.widget.RecyclerView
import io.github.aaron_gh.sandfly.screenreader.R
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ScriptFormTest {
  private val context =
    ContextThemeWrapper(RuntimeEnvironment.getApplication(), R.style.NotificationListTheme)
  private val events = mutableListOf<String>()

  @Test
  fun listsTakeUpTo5000Rows() {
    ScriptForm.check(JSONArray().put(list("items", 5000)))
    ScriptForm.check(JSONArray().put(list("list", 5000)))
    assertThrows(ScriptApiException::class.java) {
      ScriptForm.check(JSONArray().put(list("items", 5001)))
    }
  }

  @Test
  fun aLongListLaysOutOnlyTheRowsOnScreen() {
    val form = form(list("items", 5000))
    val rows = rowsOf(form.view)

    assertEquals(5000, rows.adapter!!.itemCount)
    assertTrue(rows.childCount in 1..100)
    assertTrue(rows.height <= HEIGHT)
  }

  @Test
  fun aRowSendsItsValue() {
    val form = form(list("items", 5000))
    rowsOf(form.view).getChildAt(0).performClick()

    assertEquals(listOf("rows select v0"), events)
  }

  @Test
  fun aChosenRowIsTheValueOfTheList() {
    val form = form(list("items", 3).put("type", "list").put("value", "v0"))
    val rows = rowsOf(form.view)
    rows.getChildAt(2).performClick()
    layOut(form.view)

    assertEquals("v2", form.values().getString("rows"))
    assertEquals(listOf("rows change v2"), events)
    val checked = (0..2).map { (rows.getChildAt(it) as CheckedTextView).isChecked }
    assertEquals(listOf(false, false, true), checked)
  }

  @Test
  fun newItemsReplaceTheRows() {
    val form = form(list("items", 2))
    form.update("rows", JSONObject().put("items", JSONArray().put("a").put("b").put("c")))
    layOut(form.view)

    assertEquals(3, rowsOf(form.view).childCount)
  }

  private fun list(type: String, count: Int): JSONObject =
    JSONObject()
      .put("type", type)
      .put("id", "rows")
      .put(
        "items",
        JSONArray().apply {
          repeat(count) { put(JSONObject().put("value", "v$it").put("label", "Row $it")) }
        },
      )

  private fun form(spec: JSONObject): ScriptForm =
    ScriptForm(context, JSONArray().put(spec), { item, event, value -> events += "$item $event $value" }) {}
      .also { layOut(it.view) }

  private fun layOut(view: View) {
    view.measure(
      View.MeasureSpec.makeMeasureSpec(WIDTH, View.MeasureSpec.EXACTLY),
      View.MeasureSpec.makeMeasureSpec(HEIGHT, View.MeasureSpec.EXACTLY),
    )
    view.layout(0, 0, WIDTH, HEIGHT)
  }

  private fun rowsOf(view: View): RecyclerView =
    when (view) {
      is RecyclerView -> view
      is ViewGroup ->
        (0..<view.childCount).firstNotNullOf {
          runCatching { rowsOf(view.getChildAt(it)) }.getOrNull()
        }
      else -> error("No list")
    }

  private companion object {
    const val WIDTH = 1080
    const val HEIGHT = 2000
  }
}
