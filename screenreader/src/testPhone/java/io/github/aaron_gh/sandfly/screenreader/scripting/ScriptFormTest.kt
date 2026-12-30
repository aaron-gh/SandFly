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
import android.widget.Button
import android.widget.CheckedTextView
import android.widget.CompoundButton
import android.widget.TextView
import androidx.appcompat.view.ContextThemeWrapper
import androidx.appcompat.widget.SwitchCompat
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

  @Test
  fun aRowTakes2To5ItemsOfSmallTypes() {
    ScriptForm.check(JSONArray().put(row("r", button("a"), button("b"))))
    ScriptForm.check(JSONArray().put(row("r", *Array(5) { button("b$it") })))
    for (bad in
      listOf(
        row("r", button("a")),
        row("r", *Array(6) { button("b$it") }),
        row("r", button("a"), list("list", 2)),
        row("r", button("a"), row("inner", button("b"), button("c"))),
        row("r", button("a"), button("a")),
      )) {
      assertThrows(ScriptApiException::class.java) { ScriptForm.check(JSONArray().put(bad)) }
    }
  }

  @Test
  fun idsInARowAreUniqueInTheForm() {
    assertThrows(ScriptApiException::class.java) {
      ScriptForm.check(JSONArray().put(button("a")).put(row("r", button("a"), button("b"))))
    }
  }

  @Test
  fun aRowAndEachItemInItCount() {
    val items = JSONArray().put(button("a")).put(row("r", button("b"), button("c"), button("d")))

    assertEquals(5, ScriptForm.count(items))
    assertEquals(4, ScriptForm.count(items.getJSONObject(1)))
  }

  @Test
  fun theItemsOfARowAreSideBySideAndKeepTheirIds() {
    val switch = JSONObject().put("type", "switch").put("id", "loop").put("label", "Loop")
    val form = form(row("controls", button("play"), button("stop"), switch))
    val buttons = buttonsOf(form.view)
    val items = buttons + viewsOf(form.view).filterIsInstance<SwitchCompat>()
    val places = items.map { placeOf(it, form.view) }

    assertEquals(2, buttons.size)
    assertTrue(places[0].first < places[1].first && places[1].first < places[2].first)
    // The switch may sit lower, as a row lines up the baselines of its texts.
    assertEquals(places[0].second, places[1].second)
    assertEquals(4, form.size)
    buttons[1].performClick()
    assertEquals(listOf("stop click null"), events)
    form.update("play", JSONObject().put("label", "Pause"))
    assertEquals("Pause", buttons[0].text.toString())
    form.update("loop", JSONObject().put("value", true))
    assertEquals(true, form.values().get("loop"))
  }

  @Test
  fun theRowTurnsItsItemsOffAndRemovesThem() {
    val form = form(row("controls", button("play"), button("stop")))
    form.update("controls", JSONObject().put("enabled", false))
    assertTrue(buttonsOf(form.view).none { it.isEnabled })

    form.remove("controls")
    assertEquals(0, form.size)
    assertTrue(buttonsOf(form.view).isEmpty())
  }

  @Test
  fun anItemAddedAfterAnItemInARowFollowsTheRow() {
    val form = form(row("controls", button("play"), button("stop")))
    form.add(JSONObject().put("type", "label").put("id", "status").put("label", "Status"), "stop")
    layOut(form.view)
    val status = viewsOf(form.view).single { (it as? TextView)?.text?.toString() == "Status" }
    val play = buttonsOf(form.view).first()

    assertTrue(placeOf(status, form.view).second > placeOf(play, form.view).second)
    assertEquals(4, form.size)
  }

  private fun button(id: String): JSONObject =
    JSONObject().put("type", "button").put("id", id).put("label", id)

  private fun row(id: String, vararg items: JSONObject): JSONObject =
    JSONObject().put("type", "row").put("id", id).put("items", JSONArray(items.toList()))

  private fun viewsOf(view: View): List<View> =
    listOf(view) +
      ((view as? ViewGroup)?.let { group -> (0..<group.childCount).flatMap { viewsOf(group.getChildAt(it)) } }
        ?: emptyList())

  private fun buttonsOf(view: View): List<Button> =
    viewsOf(view).filterIsInstance<Button>().filter { it !is CompoundButton }

  /** The left and top of [view] in [root]. */
  private fun placeOf(view: View, root: View): Pair<Int, Int> {
    var left = 0
    var top = 0
    var current = view
    while (current !== root) {
      left += current.left
      top += current.top
      current = current.parent as View
    }
    return left to top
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
