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

package io.github.aaron_gh.sandfly.screenreader.shizuku

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ShizukuCommandTest {

  @Test
  fun switchesTakeOnAndOff() {
    assertEquals(
      listOf("cmd", "wifi", "set-wifi-enabled", "enabled"),
      ShizukuCommand.WIFI.shellCommand(ShizukuCommand.ON),
    )
    assertEquals(
      listOf("cmd", "location", "set-location-enabled", "false"),
      ShizukuCommand.LOCATION.shellCommand(ShizukuCommand.OFF),
    )
    assertNull(ShizukuCommand.WIFI.shellCommand("com.example/.Tile"))
  }

  @Test
  fun sensorSwitchesTakeAUser() {
    assertEquals(
      listOf("cmd", "sensor_privacy", "enable", "10", "microphone"),
      ShizukuCommand.MICROPHONE_BLOCKED.shellCommand(ShizukuCommand.argument(true, 10)),
    )
    assertNull(ShizukuCommand.CAMERA_BLOCKED.shellCommand(ShizukuCommand.OFF))
    assertNull(ShizukuCommand.CAMERA_BLOCKED.shellCommand("off@0; reboot"))
  }

  @Test
  fun tilesTakeComponentNames() {
    assertEquals(
      listOf("cmd", "statusbar", "click-tile", "com.google.android.gms/.nearby.sharing.SharingTileService"),
      ShizukuCommand.CLICK_TILE.shellCommand("com.google.android.gms/.nearby.sharing.SharingTileService"),
    )
    assertEquals(
      listOf("cmd", "statusbar", "add-tile", "com.example.app/com.example.app.Tile\$Inner"),
      ShizukuCommand.ADD_TILE.shellCommand("com.example.app/com.example.app.Tile\$Inner"),
    )
  }

  @Test
  fun tilesRejectAnythingElse() {
    assertNull(ShizukuCommand.CLICK_TILE.shellCommand(ShizukuCommand.ON))
    assertNull(ShizukuCommand.CLICK_TILE.shellCommand("com.example/.Tile; reboot"))
    assertNull(ShizukuCommand.CLICK_TILE.shellCommand("com.example/.Tile extra"))
    assertNull(ShizukuCommand.CLICK_TILE.shellCommand(""))
  }

  @Test
  fun inputTextTypesSpacesAsPercentS() {
    assertEquals(
      listOf("input", "text", "new%sgame;%sreboot"),
      ShizukuCommand.INPUT_TEXT.shellCommand("new game; reboot"),
    )
    assertNull(ShizukuCommand.INPUT_TEXT.shellCommand(""))
    assertNull(ShizukuCommand.INPUT_TEXT.shellCommand("a\nb"))
  }

  @Test
  fun rebootAndPowerOffTakeNoArgument() {
    assertEquals(listOf("svc", "power", "reboot"), ShizukuCommand.REBOOT.shellCommand(""))
    assertEquals(listOf("svc", "power", "shutdown"), ShizukuCommand.POWER_OFF.shellCommand(""))
    assertNull(ShizukuCommand.REBOOT.shellCommand("recovery"))
    assertNull(ShizukuCommand.POWER_OFF.shellCommand(ShizukuCommand.ON))
  }

  @Test
  fun inputKeyeventTakesOnlyKeyCodes() {
    assertEquals(
      listOf("input", "keyevent", "KEYCODE_ENTER", "KEYCODE_DEL"),
      ShizukuCommand.INPUT_KEYEVENT.shellCommand("KEYCODE_ENTER KEYCODE_DEL"),
    )
    assertNull(ShizukuCommand.INPUT_KEYEVENT.shellCommand("KEYCODE_ENTER; reboot"))
    assertNull(ShizukuCommand.INPUT_KEYEVENT.shellCommand("66"))
  }

  @Test
  fun displayDensityTakesADensityOrReset() {
    assertEquals(listOf("wm", "density", "384"), ShizukuCommand.DISPLAY_DENSITY.shellCommand("384"))
    assertEquals(listOf("wm", "density", "reset"), ShizukuCommand.DISPLAY_DENSITY.shellCommand(ShizukuCommand.RESET))
    assertNull(ShizukuCommand.DISPLAY_DENSITY.shellCommand("99"))
    assertNull(ShizukuCommand.DISPLAY_DENSITY.shellCommand("1001"))
    assertNull(ShizukuCommand.DISPLAY_DENSITY.shellCommand("0384"))
    assertNull(ShizukuCommand.DISPLAY_DENSITY.shellCommand("384 -d 1"))
    assertNull(ShizukuCommand.DISPLAY_DENSITY.shellCommand("384; reboot"))
    assertNull(ShizukuCommand.DISPLAY_DENSITY.shellCommand(""))
  }

  @Test
  fun compileSpeedProfileTakesAPackageName() {
    assertEquals(
      listOf("cmd", "package", "compile", "-m", "speed-profile", "io.github.aaron_gh.sandfly"),
      ShizukuCommand.COMPILE_SPEED_PROFILE.shellCommand("io.github.aaron_gh.sandfly"),
    )
    assertNull(ShizukuCommand.COMPILE_SPEED_PROFILE.shellCommand(""))
    assertNull(ShizukuCommand.COMPILE_SPEED_PROFILE.shellCommand("sandfly"))
    assertNull(ShizukuCommand.COMPILE_SPEED_PROFILE.shellCommand("io.github.aaron_gh.sandfly; reboot"))
    assertNull(ShizukuCommand.COMPILE_SPEED_PROFILE.shellCommand("io.github.aaron_gh.sandfly -f"))
    assertNull(ShizukuCommand.COMPILE_SPEED_PROFILE.shellCommand("-f io.github.aaron_gh.sandfly"))
    assertNull(ShizukuCommand.COMPILE_SPEED_PROFILE.shellCommand("a." + "b".repeat(300)))
  }

  /**
   * The service gets commands and grants by ordinal, and the SandFly add-on's service can be older
   * or newer than SandFly, so the order must not change. Add new ones at the end of this list.
   */
  @Test
  fun ordinalsDoNotChange() {
    assertEquals(
      listOf(
        "WIFI",
        "BLUETOOTH",
        "MOBILE_DATA",
        "AIRPLANE_MODE",
        "LOCATION",
        "BATTERY_SAVER",
        "DARK_THEME",
        "NFC",
        "DATA_SAVER",
        "HOTSPOT",
        "MICROPHONE_BLOCKED",
        "CAMERA_BLOCKED",
        "ADD_TILE",
        "CLICK_TILE",
        "INPUT_TEXT",
        "INPUT_KEYEVENT",
        "START_SHORTCUT_ACTIVITY",
        "ACCESSIBILITY_SHORTCUT",
        "RESET_ACCESSIBILITY_AUDIO",
        "DISPLAY_DENSITY",
        "REBOOT",
        "POWER_OFF",
        "COMPILE_SPEED_PROFILE",
      ),
      ShizukuCommand.entries.map { it.name },
    )
    assertEquals(
      listOf(
        "DUMP",
        "MANAGE_ONGOING_CALLS",
        "WRITE_SETTINGS",
        "USAGE_STATS",
        "WRITE_SECURE_SETTINGS",
        "RECEIVE_SENSITIVE_NOTIFICATIONS",
      ),
      ShellGrant.entries.map { it.name },
    )
  }
}
