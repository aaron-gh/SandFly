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

package io.github.aaron_gh.sandfly.screenreader.gesture

import android.content.Context
import android.view.KeyEvent
import io.github.aaron_gh.sandfly.screenreader.keyboard.KeyCombo
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/** Checks that gestures run an app's own commands only in that app. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AppGesturesTest {

  private val prefs =
    RuntimeEnvironment.getApplication().getSharedPreferences("app_gestures_test", Context.MODE_PRIVATE)

  @After
  fun forget() {
    prefs.edit().clear().apply()
    AppGestures.load(prefs)
    AppGestures.onWindowShown(null)
    AppGestures.setFrontAppRefresh(null)
    AppGestures.setSystemUiActive(null)
  }

  @Test
  fun systemUiGesturesRunWhileItsWindowIsActive() {
    AppGestures.write(
      prefs,
      mapOf(
        "com.example.player" to AppGestures.App("Player", mapOf("pref_shortcut_up" to "FAST_FORWARD")),
        AppGestures.SYSTEM_UI to AppGestures.App("System UI", mapOf("pref_shortcut_down" to "HOME")),
      ),
    )
    AppGestures.load(prefs)
    // The notification shade is over the player, which stays the app in front.
    AppGestures.onWindowShown("com.example.player")
    var shadeActive = true
    AppGestures.setSystemUiActive { shadeActive }
    assertEquals("HOME", AppGestures.action("pref_shortcut_down"))
    assertNull(AppGestures.action("pref_shortcut_up"))
    shadeActive = false
    assertNull(AppGestures.action("pref_shortcut_down"))
    assertEquals("FAST_FORWARD", AppGestures.action("pref_shortcut_up"))
  }

  @Test
  fun appGesturesStayUnderSystemUiWithoutItsOwn() {
    AppGestures.write(
      prefs,
      mapOf("com.example.player" to AppGestures.App("Player", mapOf("pref_shortcut_up" to "FAST_FORWARD"))),
    )
    AppGestures.load(prefs)
    AppGestures.onWindowShown("com.example.player")
    AppGestures.setSystemUiActive { true }
    assertEquals("FAST_FORWARD", AppGestures.action("pref_shortcut_up"))
  }

  @Test
  fun gestureLooksUpTheAppInFrontAgain() {
    AppGestures.write(
      prefs,
      mapOf("com.example.player" to AppGestures.App("Player", mapOf("pref_shortcut_up" to "FAST_FORWARD"))),
    )
    AppGestures.load(prefs)
    // The app was taken from a menu window that closed without an event for the app under it.
    AppGestures.onWindowShown("io.github.aaron_gh.sandfly")
    AppGestures.setFrontAppRefresh { AppGestures.onWindowShown("com.example.player") }
    assertEquals("FAST_FORWARD", AppGestures.action("pref_shortcut_up"))
  }

  @Test
  fun gestureRunsTheAppsCommandOnlyInThatApp() {
    AppGestures.write(
      prefs,
      mapOf("com.example.player" to AppGestures.App("Player", mapOf("pref_shortcut_up" to "FAST_FORWARD"))),
    )
    AppGestures.load(prefs)
    AppGestures.onWindowShown("com.example.player")
    assertEquals("FAST_FORWARD", AppGestures.action("pref_shortcut_up"))
    assertNull(AppGestures.action("pref_shortcut_down"))
    AppGestures.onWindowShown("com.example.mail")
    assertNull(AppGestures.action("pref_shortcut_up"))
  }

  @Test
  fun appsSurviveSaving() {
    val apps =
      mapOf("com.example" to AppGestures.App("Example", mapOf("a" to "B", "c" to "UNASSIGNED"), mapOf("1:true" to "D")))
    assertEquals(apps, AppGestures.fromJson(AppGestures.toJson(apps)))
  }

  @Test
  fun keyboardShortcutsRunTheAppsCommandOnlyInThatApp() {
    val keys = KeyCombo(KeyEvent.META_META_ON, KeyEvent.KEYCODE_K, /* triggerModifierUsed= */ true)
    AppGestures.write(
      prefs,
      mapOf(
        "com.example.player" to
          AppGestures.App("Player", emptyMap(), mapOf(AppGestures.keyName(keys) to "FAST_FORWARD"))
      ),
    )
    AppGestures.load(prefs)
    AppGestures.onWindowShown("com.example.player")
    assertEquals(listOf(keys to "FAST_FORWARD"), AppGestures.keys())
    AppGestures.onWindowShown("com.example.mail")
    assertEquals(emptyList<Pair<KeyCombo, String>>(), AppGestures.keys())
  }

  @Test
  fun keyNamesKeepTheKeys() {
    val keys = KeyCombo(KeyEvent.META_CTRL_ON, KeyEvent.KEYCODE_J, /* triggerModifierUsed= */ false)
    assertEquals(keys, AppGestures.keyCombo(AppGestures.keyName(keys)))
    assertNull(AppGestures.keyCombo("not keys"))
  }

  @Test
  fun rowsChangeTheGesturesOfTheirApp() {
    val context = RuntimeEnvironment.getApplication()
    val up = AppGestures.rowKey("com.example.player", "pref_shortcut_up")
    val down = AppGestures.rowKey("com.example.player", "pref_shortcut_down")
    assertTrue(AppGestures.isRowKey(up))
    assertFalse(AppGestures.isRowKey("pref_shortcut_up"))
    assertFalse(AppGestures.isRowKey(GestureProfiles.rowKey("id", "pref_shortcut_up")))
    assertEquals("pref_shortcut_up", AppGestures.rowGestureKey(up))
    assertNull(AppGestures.rowGestureKey("pref_shortcut_up"))

    // An app without gestures of its own.
    assertEquals(GestureProfiles.DEFAULT_VALUE, AppGestures.rowValue(prefs, up))
    assertNull(AppGestures.rowValue(prefs, "pref_shortcut_up"))
    assertTrue(AppGestures.setRowValue(context, prefs, down, GestureProfiles.DEFAULT_VALUE))
    assertEquals(emptyMap<String, AppGestures.App>(), AppGestures.read(prefs))

    // Setting a row adds the app.
    assertTrue(AppGestures.setRowValue(context, prefs, up, "FAST_FORWARD"))
    assertTrue(AppGestures.setRowValue(context, prefs, down, "HOME"))
    assertFalse(AppGestures.setRowValue(context, prefs, "pref_shortcut_up", "HOME"))
    assertEquals("FAST_FORWARD", AppGestures.rowValue(prefs, up))
    assertEquals(
      mapOf("pref_shortcut_up" to "FAST_FORWARD", "pref_shortcut_down" to "HOME"),
      AppGestures.read(prefs)["com.example.player"]?.gestures,
    )

    // Default takes the gesture out of the app, which keeps its other gestures.
    assertTrue(AppGestures.setRowValue(context, prefs, up, GestureProfiles.DEFAULT_VALUE))
    assertEquals(GestureProfiles.DEFAULT_VALUE, AppGestures.rowValue(prefs, up))
    assertEquals(
      mapOf("pref_shortcut_down" to "HOME"),
      AppGestures.read(prefs)["com.example.player"]?.gestures,
    )
  }

  @Test
  fun gesturesRunningACommandFollowTheApp() {
    val app =
      AppGestures.App(
        "Player",
        mapOf("pref_shortcut_up" to "MACRO:a", "pref_shortcut_down" to "HOME", "pref_shortcut_left" to "MACRO:a"),
      )
    val elsewhere = mapOf("pref_shortcut_down" to "MACRO:a", "pref_shortcut_right" to "MACRO:a")
    val keys = listOf("pref_shortcut_right", "pref_shortcut_left", "pref_shortcut_down", "pref_shortcut_up")
    // The app's own gestures, and those it leaves out that run the command elsewhere, in order.
    assertEquals(
      listOf("pref_shortcut_right", "pref_shortcut_left", "pref_shortcut_up"),
      AppGestures.gesturesRunning(app, keys, "MACRO:a") { elsewhere[it] ?: "UNASSIGNED" },
    )
    // Without gestures of its own, the app runs what runs elsewhere.
    assertEquals(
      listOf("pref_shortcut_right", "pref_shortcut_down"),
      AppGestures.gesturesRunning(null, keys, "MACRO:a") { elsewhere[it] ?: "UNASSIGNED" },
    )
  }

  @Test
  fun keysRunningACommandFollowTheApp() {
    val app = AppGestures.App("Player", emptyMap(), keys = mapOf("1:true" to "MACRO:a", "2:true" to "HOME"))
    assertEquals(listOf("1:true", "3:false"), AppGestures.keysRunning(app, "MACRO:a", "3:false"))
    // Keys the app gives another command don't run it there.
    assertEquals(listOf("1:true"), AppGestures.keysRunning(app, "MACRO:a", "2:true"))
    // Keys the app gives the same command are listed once.
    assertEquals(listOf("1:true"), AppGestures.keysRunning(app, "MACRO:a", "1:true"))
    assertEquals(listOf("3:false"), AppGestures.keysRunning(null, "MACRO:a", "3:false"))
    assertEquals(emptyList<String>(), AppGestures.keysRunning(null, "MACRO:a", null))
  }

  @Test
  fun brokenSettingIsNoApps() {
    assertEquals(emptyMap<String, AppGestures.App>(), AppGestures.fromJson("{"))
  }
}
