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

package io.github.aaron_gh.sandfly.screenreader.appwidgets

import android.content.Context
import android.view.View
import android.widget.ArrayAdapter
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.TextView
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class AppWidgetTextTest {
  private val context: Context = RuntimeEnvironment.getApplication()

  private fun text(value: CharSequence?, visibility: Int = View.VISIBLE) =
    TextView(context).apply {
      text = value
      this.visibility = visibility
    }

  private fun group(vararg views: View) = LinearLayout(context).apply { views.forEach { addView(it) } }

  @Test
  fun shownTextIsReadInTheOrderOfTheViews() {
    val root =
      group(
        text("Next bus"),
        text("Hidden", View.GONE),
        group(text("12:05"), text("   "), text("Line\n 4")),
        text("Invisible", View.INVISIBLE),
        text("Transparent").apply { alpha = 0f },
      )
    assertEquals(listOf("Next bus", "12:05", "Line 4"), AppWidgetText.extract(root))
  }

  @Test
  fun iconsAreReadByTheirDescription() {
    val root = group(ImageView(context).apply { contentDescription = "Cloudy" }, text("20°"))
    assertEquals(listOf("Cloudy", "20°"), AppWidgetText.extract(root))
  }

  @Test
  fun aGroupDescriptionStandsOnlyForViewsWithoutText() {
    val withText = group(text("Play")).apply { contentDescription = "Player" }
    val withoutText = FrameLayout(context).apply { contentDescription = "Refresh"; addView(ImageView(context)) }
    assertEquals(listOf("Play", "Refresh"), AppWidgetText.extract(group(withText, withoutText)))
  }

  @Test
  fun viewsHiddenFromAccessibilityAreLeftOut() {
    val hidden = group(text("Decoration")).apply {
      importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
    }
    assertEquals(listOf("Shown"), AppWidgetText.extract(group(hidden, text("Shown"))))
  }

  @Test
  fun textRepeatedRightAfterItselfIsReadOnce() {
    assertEquals(listOf("Rain", "Sun", "Rain"), AppWidgetText.extract(group(text("Rain"), text("Rain"), text("Sun"), text("Rain"))))
  }

  @Test
  fun everyItemOfAListIsReadUpToTheMost() {
    val items = (1..50).map { "Departure $it" }
    val list = ListView(context).apply { adapter = ArrayAdapter(context, android.R.layout.simple_list_item_1, items) }
    val parts = AppWidgetText.extract(group(text("Stop A"), list))
    assertEquals(listOf("Stop A") + items.take(AppWidgetText.MAX_ITEMS), parts)
  }

  @Test
  fun longTextIsCut() {
    val parts = AppWidgetText.extract(group(*Array(20) { text("${'a' + it}".repeat(1_000)) }))
    assertTrue(parts.all { it.length <= AppWidgetText.MAX_PART })
    assertTrue(parts.sumOf { it.length } <= AppWidgetText.MAX_TOTAL)
  }

  @Test
  fun aDeepTreeStopsAtTheMostDepth() {
    var root: View = text("Deep")
    repeat(AppWidgetText.MAX_DEPTH + 5) { root = group(root) }
    assertTrue(AppWidgetText.extract(root).isEmpty())
  }
}
