package io.github.aaron_gh.sandfly.screenreader.eventprocessor

import android.view.KeyEvent.ACTION_DOWN
import android.view.KeyEvent.ACTION_UP
import android.view.KeyEvent.KEYCODE_ENTER
import android.view.KeyEvent.KEYCODE_VOLUME_DOWN
import android.view.KeyEvent.KEYCODE_VOLUME_UP
import io.github.aaron_gh.sandfly.screenreader.directtouch.FakeSharedPreferences
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class VolumeKeyIgnoredAppsTest {
  private val prefs = FakeSharedPreferences()
  private val apps = VolumeKeyIgnoredApps()

  @Before
  fun setUp() {
    VolumeKeyIgnoredApps.setOn(prefs, CORVUS, true)
    apps.reload(prefs)
  }

  private fun down(keyCode: Int, app: String?, repeat: Int = 0) =
    apps.passes(keyCode, ACTION_DOWN, repeat, app)

  private fun up(keyCode: Int, app: String?) = apps.passes(keyCode, ACTION_UP, 0, app)

  @Test
  fun pressAndReleaseInChosenAppGoToAndroid() {
    assertTrue(down(KEYCODE_VOLUME_UP, CORVUS))
    assertTrue(up(KEYCODE_VOLUME_UP, CORVUS))
    assertTrue(down(KEYCODE_VOLUME_DOWN, CORVUS))
    assertTrue(down(KEYCODE_VOLUME_DOWN, CORVUS, repeat = 1))
    assertTrue(up(KEYCODE_VOLUME_DOWN, CORVUS))
  }

  @Test
  fun otherAppsKeepTheKeysInSandFly() {
    assertFalse(down(KEYCODE_VOLUME_UP, OTHER))
    assertFalse(up(KEYCODE_VOLUME_UP, OTHER))
    assertFalse(down(KEYCODE_VOLUME_UP, null))
    assertFalse(up(KEYCODE_VOLUME_UP, null))
  }

  @Test
  fun otherKeysNeverPass() {
    assertFalse(down(KEYCODE_ENTER, CORVUS))
    assertFalse(up(KEYCODE_ENTER, CORVUS))
  }

  @Test
  fun pressDecidesForItsRepeatsAndRelease() {
    // A press in the chosen app is released to Android after another app comes to the front.
    assertTrue(down(KEYCODE_VOLUME_UP, CORVUS))
    assertTrue(down(KEYCODE_VOLUME_UP, OTHER, repeat = 1))
    assertTrue(up(KEYCODE_VOLUME_UP, OTHER))
    // A press that SandFly took is released in SandFly after the chosen app comes to the front.
    assertFalse(down(KEYCODE_VOLUME_DOWN, OTHER))
    assertFalse(down(KEYCODE_VOLUME_DOWN, CORVUS, repeat = 1))
    assertFalse(up(KEYCODE_VOLUME_DOWN, CORVUS))
  }

  @Test
  fun keysAreTrackedSeparately() {
    assertTrue(down(KEYCODE_VOLUME_UP, CORVUS))
    assertFalse(down(KEYCODE_VOLUME_DOWN, OTHER))
    assertFalse(up(KEYCODE_VOLUME_DOWN, OTHER))
    assertTrue(up(KEYCODE_VOLUME_UP, OTHER))
  }

  @Test
  fun pausedSandFlyKeepsTheKeys() {
    // The service gives no app while SandFly is paused, so the resume key still works.
    assertFalse(down(KEYCODE_VOLUME_DOWN, null))
    assertFalse(up(KEYCODE_VOLUME_DOWN, CORVUS))
  }

  @Test
  fun releaseWithoutPressStaysInSandFly() {
    assertFalse(up(KEYCODE_VOLUME_UP, CORVUS))
    assertTrue(down(KEYCODE_VOLUME_UP, CORVUS))
    assertTrue(up(KEYCODE_VOLUME_UP, CORVUS))
    // The press ended, so a second release isn't passed.
    assertFalse(up(KEYCODE_VOLUME_UP, CORVUS))
  }

  @Test
  fun listIsReadOnReload() {
    VolumeKeyIgnoredApps.setOn(prefs, CORVUS, false)
    assertTrue(down(KEYCODE_VOLUME_UP, CORVUS))
    assertTrue(up(KEYCODE_VOLUME_UP, CORVUS))
    apps.reload(prefs)
    assertFalse(down(KEYCODE_VOLUME_UP, CORVUS))
    assertFalse(up(KEYCODE_VOLUME_UP, CORVUS))
  }

  @Test
  fun setOnKeepsOtherApps() {
    VolumeKeyIgnoredApps.setOn(prefs, OTHER, true)
    VolumeKeyIgnoredApps.setOn(prefs, CORVUS, false)
    assertEquals(setOf(OTHER), prefs.getStringSet(VolumeKeyIgnoredApps.PREF_APPS, null))
    assertTrue(VolumeKeyIgnoredApps.isOn(prefs, OTHER))
    assertFalse(VolumeKeyIgnoredApps.isOn(prefs, CORVUS))
    assertFalse(VolumeKeyIgnoredApps.isOn(prefs, null))
  }

  private companion object {
    const val CORVUS = "sk.stopka.corvus"
    const val OTHER = "com.android.chrome"
  }
}
