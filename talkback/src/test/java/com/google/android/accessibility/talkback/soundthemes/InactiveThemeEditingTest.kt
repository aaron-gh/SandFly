package com.google.android.accessibility.talkback.soundthemes

import android.content.Context
import com.google.android.accessibility.talkback.controlsounds.ControlSoundsSettings
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/** Changing the settings and sounds of an installed theme that isn't in use. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class InactiveThemeEditingTest {
  private val context: Context
    get() = RuntimeEnvironment.getApplication()

  private fun installed(name: String): SoundTheme =
    SoundThemes.saveDraft(context, SoundThemes.createDraft(context, SoundThemeManifest(name)).id)

  @Test
  fun soundsChangedThroughEditorPreferences_leaveTheThemeInUse() {
    val settings = context.getSharedPreferences("inactive-test", Context.MODE_PRIVATE)
    val theme = installed("Other")
    val item = SoundThemes.SOUNDS.first()

    val editor = SoundThemes.editorPreferences(context, theme.id)
    SoundThemes.setNone(context, editor, item)

    assertEquals(SoundThemes.BACKTALK, SoundThemes.activeId(settings))
    assertTrue(SoundThemes.isNone(SoundThemes.theme(context, theme.id)!!, item))
    assertFalse(SoundThemes.isNone(SoundThemes.active(context, settings), item))
    assertTrue(SoundThemes.isNone(context, editor, item))
    assertFalse(settings.contains(SoundThemes.PREF_CHANGED))
  }

  @Test
  fun settingsSavedToAnInactiveTheme_areUsedWhenItIsPutInUse() {
    val settings = context.getSharedPreferences("inactive-settings-test", Context.MODE_PRIVATE)
    val theme = installed("Placed")

    SoundThemes.setSettings(
      context,
      theme.id,
      SoundThemes.ThemeSettings(true, ControlSoundsSettings.VALUE_3D_WITH_HEADPHONES, true),
    )
    assertEquals(SoundThemes.BACKTALK, SoundThemes.activeId(settings))
    SoundThemes.activate(context, settings, theme.id)

    assertTrue(ControlSoundsSettings.isOn(settings))
    assertTrue(settings.getBoolean(ControlSoundsSettings.PREF_SPEAK_ROLES, false))
  }

  @Test
  fun settingsOf_derivesControlSoundsFromTheSounds() {
    val theme = installed("Controls")
    File(theme.directory, SoundThemes.fileName("control_button", "wav", 1)).writeBytes(byteArrayOf(1))

    assertTrue(SoundThemes.settingsOf(SoundThemes.theme(context, theme.id)!!).controlSounds)
    assertFalse(SoundThemes.settingsOf(installed("Plain")).controlSounds)
  }

  @Test
  fun removingATheme_removesItsEditorPreferences() {
    val settings = context.getSharedPreferences("inactive-remove-test", Context.MODE_PRIVATE)
    val theme = installed("Removed")
    SoundThemes.editorPreferences(context, theme.id)

    SoundThemes.delete(context, settings, theme.id)

    val file =
      File(
        context.createDeviceProtectedStorageContext().dataDir,
        "shared_prefs/${SoundThemes.draftPreferencesName(theme.id)}.xml",
      )
    assertFalse(file.exists())
    assertNull(SoundThemes.theme(context, theme.id))
  }
}
