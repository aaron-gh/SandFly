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

package io.github.aaron_gh.sandfly.screenreader.screengrid

import android.content.Context
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ScreenGridPointsTest {
  private val context: Context = RuntimeEnvironment.getApplication()

  @Before
  @After
  fun clear() {
    SharedPreferencesUtils.getSharedPreferences(context, ScreenGridPoints.FILE).edit().clear().commit()
    SharedPreferencesUtils.getSharedPreferences(context).edit().clear().commit()
  }

  @Test
  fun savedPointsAreReadBackInOrder() {
    assertTrue(ScreenGridPoints.save(context, "app.one", SavedPoint("Play", 0.25f, 0.5f)))
    assertTrue(ScreenGridPoints.save(context, "app.one", SavedPoint(" Menu ", 0.75f, 0.1f)))

    assertEquals(
      listOf(SavedPoint("Play", 0.25f, 0.5f), SavedPoint("Menu", 0.75f, 0.1f)),
      ScreenGridPoints.points(context, "app.one"),
    )
    assertTrue(ScreenGridPoints.points(context, "app.two").isEmpty())
  }

  @Test
  fun pointAtTheSamePlaceIsReplaced() {
    ScreenGridPoints.save(context, "app.one", SavedPoint("Play", 0.25f, 0.5f))
    ScreenGridPoints.save(context, "app.one", SavedPoint("Start", 0.2500001f, 0.5f))

    assertEquals(listOf(SavedPoint("Start", 0.2500001f, 0.5f)), ScreenGridPoints.points(context, "app.one"))
  }

  @Test
  fun pointsAreKeptByScreen() {
    ScreenGridPoints.save(context, "app.one", SavedPoint("Play", 0.25f, 0.5f, "app.one.Main"))
    ScreenGridPoints.save(context, "app.one", SavedPoint("Send", 0.25f, 0.5f, "app.one.Chat"))
    ScreenGridPoints.save(context, "app.one", SavedPoint("Back", 0.1f, 0.1f))
    val points = ScreenGridPoints.points(context, "app.one")

    // A point at the same place of another screen is a point of its own.
    assertEquals(listOf("Play", "Send", "Back"), points.map { it.name })
    assertEquals(listOf("Play", "Back"), ScreenGridPoints.onScreen(points, "app.one.Main").map { it.name })
    assertEquals(listOf("Send", "Back"), ScreenGridPoints.onScreen(points, "app.one.Chat").map { it.name })
    assertEquals(listOf("Back"), ScreenGridPoints.onScreen(points, "app.one.Other").map { it.name })
    // Where the screen isn't known, every point of the app.
    assertEquals(points, ScreenGridPoints.onScreen(points, null))
  }

  @Test
  fun pointOfAScreenTakesThePlaceOfOneOfEveryScreen() {
    ScreenGridPoints.save(context, "app.one", SavedPoint("Old", 0.25f, 0.5f))
    ScreenGridPoints.save(context, "app.one", SavedPoint("New", 0.25f, 0.5f, "app.one.Main"))
    val points = ScreenGridPoints.points(context, "app.one")

    // The point of every screen is kept, and still shown on other screens.
    assertEquals(listOf("Old", "New"), points.map { it.name })
    assertEquals(listOf("New"), ScreenGridPoints.onScreen(points, "app.one.Main").map { it.name })
    assertEquals(listOf("Old"), ScreenGridPoints.onScreen(points, "app.one.Chat").map { it.name })
  }

  @Test
  fun pointOfTheSameScreenAndPlaceIsReplaced() {
    ScreenGridPoints.save(context, "app.one", SavedPoint("Play", 0.25f, 0.5f, "app.one.Main"))
    ScreenGridPoints.save(context, "app.one", SavedPoint("Start", 0.25f, 0.5f, "app.one.Main"))

    assertEquals(
      listOf(SavedPoint("Start", 0.25f, 0.5f, "app.one.Main")),
      ScreenGridPoints.points(context, "app.one"),
    )
  }

  @Test
  fun renameKeepsTheScreen() {
    ScreenGridPoints.save(context, "app.one", SavedPoint("Play", 0.25f, 0.5f, "app.one.Main"))
    ScreenGridPoints.rename(context, "app.one", 0, "Start")

    assertEquals(
      listOf(SavedPoint("Start", 0.25f, 0.5f, "app.one.Main")),
      ScreenGridPoints.points(context, "app.one"),
    )
  }

  @Test
  fun pointsSavedWithoutScreensAreOfEveryScreen() {
    // As saved and backed up before points were kept by screen.
    SharedPreferencesUtils.getSharedPreferences(context, ScreenGridPoints.FILE)
      .edit()
      .putString("apps", """[{"app": "app.one", "points": [{"name": "Play", "x": 0.25, "y": 0.5}]}]""")
      .commit()

    val points = ScreenGridPoints.points(context, "app.one")
    assertEquals(listOf(SavedPoint("Play", 0.25f, 0.5f)), points)
    assertEquals(points, ScreenGridPoints.onScreen(points, "app.one.Main"))
    assertEquals(points, ScreenGridPoints.onScreen(points, "app.one.Chat"))
    // Saving another point keeps it, without a screen.
    ScreenGridPoints.save(context, "app.one", SavedPoint("Menu", 0.75f, 0.1f, "app.one.Main"))
    assertEquals(
      listOf(SavedPoint("Play", 0.25f, 0.5f), SavedPoint("Menu", 0.75f, 0.1f, "app.one.Main")),
      ScreenGridPoints.points(context, "app.one"),
    )
  }

  @Test
  fun parseLeavesOutBadScreens() {
    val long = "a".repeat(501)
    val apps =
      ScreenGridPoints.parse(
        """[{"app": "a", "points": [{"name": "main", "x": 0.5, "y": 0.5, "screen": "a.Main"},
           {"name": "null", "x": 0.1, "y": 0.1, "screen": null},
           {"name": "empty", "x": 0.2, "y": 0.2, "screen": " "},
           {"name": "long", "x": 0.3, "y": 0.3, "screen": "$long"}]}]"""
      )
    assertEquals(
      mapOf("a" to listOf(SavedPoint("main", 0.5f, 0.5f, "a.Main"), SavedPoint("null", 0.1f, 0.1f))),
      apps,
    )
  }

  @Test
  fun blankNameIsNotSaved() {
    assertFalse(ScreenGridPoints.save(context, "app.one", SavedPoint("  ", 0.5f, 0.5f)))
    assertTrue(ScreenGridPoints.apps(context).isEmpty())
  }

  @Test
  fun appWithTheMostPointsTakesNoMore() {
    var apps: Map<String, List<SavedPoint>> = emptyMap()
    for (i in 0 until ScreenGridPoints.MAX_POINTS) {
      apps = ScreenGridPoints.withPoint(apps, "app", SavedPoint("p$i", i / 100f, 0f))!!
    }
    assertNull(ScreenGridPoints.withPoint(apps, "app", SavedPoint("more", 0.5f, 0.9f)))
    // A point at the place of one it has still replaces it.
    assertEquals("again", ScreenGridPoints.withPoint(apps, "app", SavedPoint("again", 0f, 0f))!!["app"]!![0].name)
  }

  @Test
  fun appSavedToLongestAgoGoesPastTheMostApps() {
    var apps: Map<String, List<SavedPoint>> = emptyMap()
    for (i in 0..ScreenGridPoints.MAX_APPS) {
      apps = ScreenGridPoints.withPoint(apps, "app$i", SavedPoint("p", 0.5f, 0.5f))!!
    }
    assertEquals(ScreenGridPoints.MAX_APPS, apps.size)
    assertEquals("app${ScreenGridPoints.MAX_APPS}", apps.keys.first())
    assertFalse("app0" in apps)
  }

  @Test
  fun positionIsKeptOnTheScreen() {
    val apps = ScreenGridPoints.withPoint(emptyMap(), "app", SavedPoint("p", 1.5f, -0.2f))!!
    assertEquals(SavedPoint("p", 1f, 0f), apps["app"]!![0])
    assertEquals(1079f, SavedPoint("p", 1f, 0f).pixelX(1080))
  }

  @Test
  fun renameAndRemove() {
    ScreenGridPoints.save(context, "app.one", SavedPoint("Play", 0.25f, 0.5f))
    ScreenGridPoints.save(context, "app.one", SavedPoint("Menu", 0.75f, 0.1f))

    ScreenGridPoints.rename(context, "app.one", 1, " Settings ")
    assertEquals("Settings", ScreenGridPoints.points(context, "app.one")[1].name)
    ScreenGridPoints.rename(context, "app.one", 1, " ")
    assertEquals("Settings", ScreenGridPoints.points(context, "app.one")[1].name)

    ScreenGridPoints.remove(context, "app.one", 0)
    assertEquals(listOf("Settings"), ScreenGridPoints.points(context, "app.one").map { it.name })
    ScreenGridPoints.remove(context, "app.one", 0)
    assertFalse("app.one" in ScreenGridPoints.apps(context))
  }

  @Test
  fun parseLeavesOutBadEntries() {
    val apps =
      ScreenGridPoints.parse(
        """[{"app": "a", "points": [{"name": "ok", "x": 0.5, "y": 0.5}, {"name": "", "x": 0.1, "y": 0.1},
           {"name": "out", "x": 1.5, "y": 0.1}, {"name": "none"}]},
           {"app": "", "points": [{"name": "n", "x": 0.1, "y": 0.1}]},
           {"app": "b", "points": []}, 3]"""
      )
    assertEquals(mapOf("a" to listOf(SavedPoint("ok", 0.5f, 0.5f))), apps)
    assertTrue(ScreenGridPoints.parse("not json").isEmpty())
  }

  @Test
  fun serializeAndParseRoundTrip() {
    val apps =
      mapOf(
        "a" to listOf(SavedPoint("One", 0.125f, 0.875f)),
        "b" to listOf(SavedPoint("Two", 0f, 1f, "b.Main"), SavedPoint("Three, \"quoted\"", 0.5f, 0.5f)),
      )
    assertEquals(apps, ScreenGridPoints.parse(ScreenGridPoints.serialize(apps)))
  }

  @Test
  fun pointsInAreaUsePixels() {
    val points = listOf(SavedPoint("left", 0.1f, 0.1f), SavedPoint("right", 0.6f, 0.1f))
    assertEquals(
      listOf("left"),
      ScreenGridPoints.inArea(points, 1000, 2000, 0, 0, 500, 500).map { it.name },
    )
    assertEquals(
      listOf("right"),
      ScreenGridPoints.inArea(points, 1000, 2000, 500, 0, 1000, 500).map { it.name },
    )
  }

  @Test
  fun gridSizeComesFromTheSettingsWithinLimits() {
    val prefs = SharedPreferencesUtils.getSharedPreferences(context)
    assertEquals(4, ScreenGrid.columns(context, prefs))
    assertEquals(8, ScreenGrid.rows(context, prefs))
    prefs
      .edit()
      .putString(context.getString(R.string.pref_screen_grid_columns_key), "50")
      .putString(context.getString(R.string.pref_screen_grid_rows_key), "x")
      .commit()
    assertEquals(10, ScreenGrid.columns(context, prefs))
    assertEquals(8, ScreenGrid.rows(context, prefs))
  }
}
