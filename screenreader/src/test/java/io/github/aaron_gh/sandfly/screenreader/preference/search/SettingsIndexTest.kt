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

package io.github.aaron_gh.sandfly.screenreader.preference.search

import android.app.NotificationManager
import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Looper
import android.provider.Settings
import android.view.ContextThemeWrapper
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.actor.ImageCaptioner
import io.github.aaron_gh.sandfly.screenreader.braillecommands.BrailleCommands
import io.github.aaron_gh.sandfly.screenreader.braillecommands.BrailleCommandsFragment
import io.github.aaron_gh.sandfly.screenreader.commands.CommandFragment
import io.github.aaron_gh.sandfly.screenreader.commands.Commands
import io.github.aaron_gh.sandfly.screenreader.gesture.AndroidGestureNavigation
import io.github.aaron_gh.sandfly.screenreader.gesture.GestureLayout
import io.github.aaron_gh.sandfly.screenreader.notificationlist.NotificationListService
import io.github.aaron_gh.sandfly.screenreader.notifications.NotificationXmlFragment
import io.github.aaron_gh.sandfly.screenreader.preference.base.SandFlyGestureShortcutPreferenceFragment
import io.github.aaron_gh.sandfly.screenreader.preference.base.SandFlyPreferenceFragment
import io.github.aaron_gh.sandfly.screenreader.preference.base.TextToSpeechSettingsFragment
import io.github.aaron_gh.sandfly.screenreader.translation.TranslationFragment
import io.github.aaron_gh.sandfly.screenreader.translation.TranslationSettings
import io.github.aaron_gh.sandfly.utils.FormFactorUtils
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import io.github.aaron_gh.sandfly.utils.output.CapturePolicy
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLog
import org.robolectric.util.ReflectionHelpers

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SettingsIndexTest {
  private lateinit var context: Context
  private lateinit var entries: List<SettingsIndex.Entry>

  @Before
  fun setUp() {
    val app = RuntimeEnvironment.getApplication()
    FormFactorUtils.initialize(app)
    context = ContextThemeWrapper(app, R.style.SandFlySettings)
    entries = SettingsIndex.build(context)
  }

  @Test
  fun readingTheScreensSavesNoSettings() {
    val prefs = SharedPreferencesUtils.getSharedPreferences(context)
    prefs.edit().clear().commit()
    SettingsIndex.build(context)
    assertEquals(emptyMap<String, Any?>(), prefs.all)
  }

  @Test
  fun screensWithMultiSelectSettingsAreRead() {
    val keys = entries.map { it.key }.toSet()
    assertTrue(context.getString(R.string.pref_speaker_devices_key) in keys)
    assertTrue(context.getString(R.string.pref_selector_actions_key) in keys)
  }

  @Test
  fun outputWithListedDevicesIsFoundWithItsChoices() {
    val entry =
      entries.firstOrNull { it.key == context.getString(R.string.pref_speaker_devices_output_key) }
    assertNotNull(entry)
    assertEquals(context.getString(R.string.title_pref_speaker_devices_output), entry!!.title)
    assertEquals(listOf(context.getString(R.string.title_pref_audio_output)), entry.path)
  }

  @Test
  fun anOptionOfAnItemIsFoundOnlyWhileTheItemIsInTheList() {
    val prefs = SharedPreferencesUtils.getSharedPreferences(context)
    val option = context.getString(R.string.pref_text_entities_key)
    val readingControls = context.getString(R.string.title_pref_category_selector_menu)
    val sandflyMenu = context.getString(R.string.title_pref_category_context_menu)
    fun screensWithOption() =
      SettingsIndex.build(context).filter { it.key == option }.map { it.path.first() }.toSet()

    // Addresses and numbers is in neither list by default.
    assertEquals(emptySet<String>(), screensWithOption())
    try {
      prefs
        .edit()
        .putBoolean(context.getString(R.string.pref_selector_text_entities_key), true)
        .commit()
      assertEquals(setOf(readingControls), screensWithOption())
      prefs
        .edit()
        .putBoolean(context.getString(R.string.pref_selector_text_entities_key), false)
        .putBoolean(context.getString(R.string.pref_show_context_menu_text_entities_setting_key), true)
        .commit()
      assertEquals(setOf(sandflyMenu), screensWithOption())
    } finally {
      prefs.edit().clear().commit()
    }
  }

  @Test
  fun settingIsFoundWithItsScreenAndCategory() {
    val entry = entries.firstOrNull { it.key == context.getString(R.string.pref_touch_stops_speech_key) }
    assertNotNull(entry)
    assertEquals(context.getString(R.string.title_pref_touch_stops_speech), entry!!.title)
    assertEquals(
      listOf(context.getString(R.string.title_pref_speech), context.getString(R.string.speech_category_stopping)),
      entry.path,
    )
    assertEquals(TextToSpeechSettingsFragment::class.java.name, entry.screen)
  }

  @Test
  fun brailleCommandsSwitchIsFoundOnTheBrailleCommandsScreen() {
    // With hidden settings: the Braille screen shows only where the braille activities resolve.
    val entry =
      SettingsIndex.build(context, includeHidden = true).firstOrNull {
        it.key == BrailleCommands.OVER_WINDOWS_KEY
      }
    assertNotNull(entry)
    assertEquals(context.getString(R.string.title_pref_braille_commands_over_windows), entry!!.title)
    assertEquals(BrailleCommandsFragment::class.java.name, entry.screen)
    assertEquals(context.getString(R.string.title_braille_commands), entry.path.last())
  }

  @Test
  fun mainScreenEntriesHaveNoPath() {
    val speech = entries.first { it.key == context.getString(R.string.pref_tts_settings_key) }
    assertEquals(emptyList<String>(), speech.path)
    assertEquals(SandFlyPreferenceFragment::class.java.name, speech.screen)
  }

  @Test
  fun gesturesAreFoundWithoutTheCommandsTheyRun() {
    val gestures =
      entries.filter { it.screen == SandFlyGestureShortcutPreferenceFragment::class.java.name }
    assertTrue(gestures.size > 20)
    val gestureKeys = context.resources.getStringArray(R.array.pref_shortcut_keys).toSet()
    val found = gestures.filter { it.key in gestureKeys }
    assertTrue(found.size > 20)
    assertTrue(found.all { it.summary == null })
  }

  @Test
  fun buildInBackgroundDeliversTheEntriesOnTheMainThread() {
    var built: List<SettingsIndex.Entry>? = null
    var thread: Thread? = null
    SettingsIndex.buildInBackground(context) {
      built = it
      thread = Thread.currentThread()
    }
    val deadline = System.currentTimeMillis() + 60_000
    while (built == null && System.currentTimeMillis() < deadline) {
      idleWhileTheBuildWaits()
      Thread.sleep(5)
    }
    assertNotNull("No entries within 60 s", built)
    assertEquals(
      ShadowLog.getLogsForTag("SettingsIndex").joinToString("\n") { "${it.msg} ${it.throwable}" },
      entries.map { it.screen to it.key },
      built!!.map { it.screen to it.key },
    )
    assertSame(Looper.getMainLooper().thread, thread)
  }

  /**
   * Runs the main looper only while the build's thread waits, for a screen created on the main
   * thread or for its next build. Running it while the build reads screens would run main-thread
   * messages at the same time, which Robolectric's shadows aren't made for.
   */
  private fun idleWhileTheBuildWaits() {
    val worker = Thread.getAllStackTraces().keys.firstOrNull { it.name == "SettingsIndex" }
    if (
      worker == null ||
        worker.state == Thread.State.WAITING ||
        worker.state == Thread.State.TIMED_WAITING ||
        worker.state == Thread.State.TERMINATED
    ) {
      shadowOf(Looper.getMainLooper()).idle()
    }
  }

  @Test
  fun stoppedBuildDeliversNothing() {
    var delivered = false
    val stop = SettingsIndex.buildInBackground(context) { delivered = true }
    stop.run()
    repeat(20) {
      Thread.sleep(10)
      idleWhileTheBuildWaits()
    }
    assertFalse(delivered)
  }

  @Test
  fun everyCommandIsFound() {
    val commands = entries.filter { it.screen == CommandFragment::class.java.name }
    val expected = Commands.categories(context).sumOf { it.commands.size }
    assertEquals(expected, commands.size)
    assertTrue(commands.all { it.path.first() == context.getString(R.string.title_pref_commands) })
    assertTrue(commands.all { it.args.getString(CommandFragment.ARG_COMMAND) != null })
  }

  @Test
  fun hiddenPreferencesAreNotFound() {
    val keys = entries.mapNotNull { it.key }.toSet()
    assertFalse(context.getString(R.string.pref_survey_setting_entry_point_key) in keys)
  }

  @Test
  fun settingsThatTheScreensRemoveOnThisDeviceAreNotFound() {
    val scripts = context.getString(R.string.pref_scripts_key)
    val placeMarkers = context.getString(R.string.pref_place_markers_key)
    val macros = context.getString(R.string.pref_macros_key)
    assertTrue(scripts in keys())
    assertTrue(placeMarkers in keys())
    assertTrue(macros in keys())
    // Settings screens remove these on watches.
    val app = RuntimeEnvironment.getApplication()
    shadowOf(app.packageManager).setSystemFeature(PackageManager.FEATURE_WATCH, true)
    FormFactorUtils.initialize(app)
    try {
      val all = SettingsIndex.build(context, includeHidden = true).mapNotNull { it.key }.toSet()
      assertFalse(scripts in all)
      assertFalse(placeMarkers in all)
      assertTrue(macros in all)
      assertTrue(all.size > 100)
    } finally {
      shadowOf(app.packageManager).setSystemFeature(PackageManager.FEATURE_WATCH, false)
      FormFactorUtils.initialize(app)
    }
  }

  @Test
  fun automaticIconDescriptionsAreNotFoundWithoutAnIconDetector() {
    assertFalse(ImageCaptioner.isSupportIconDetection())
    assertFalse(context.getString(R.string.pref_icon_detection_key) in keys())
  }

  @Test
  fun manageLabelsIsFoundOnlyAfterSetup() {
    val labels = context.getString(R.string.pref_manage_labels_key)
    Settings.Secure.putInt(context.contentResolver, "user_setup_complete", 0)
    assertFalse(labels in keys())
    Settings.Secure.putInt(context.contentResolver, "user_setup_complete", 1)
    assertTrue(labels in keys())
  }

  @Test
  fun notificationAccessIsFoundUntilGranted() {
    val notifications = context.getSystemService(NotificationManager::class.java)
    val listener = ComponentName(context, NotificationListService.COMPONENT_CLASS)
    shadowOf(notifications).setNotificationListenerAccessGranted(listener, false)
    assertTrue(NotificationXmlFragment.KEY_ACCESS in keys())
    shadowOf(notifications).setNotificationListenerAccessGranted(listener, true)
    assertFalse(NotificationXmlFragment.KEY_ACCESS in keys())
  }

  @Test
  fun translationSecondLanguageOrSwapIsFoundByTheSourceLanguage() {
    val prefs = SharedPreferencesUtils.getSharedPreferences(context)
    prefs.edit().remove(TranslationSettings.PREF_SOURCE).commit()
    var keys = keys()
    assertTrue(TranslationFragment.KEY_SECOND_TARGET in keys)
    assertFalse(TranslationFragment.KEY_SWAP in keys)
    prefs.edit().putString(TranslationSettings.PREF_SOURCE, "fr").commit()
    keys = keys()
    assertFalse(TranslationFragment.KEY_SECOND_TARGET in keys)
    assertTrue(TranslationFragment.KEY_SWAP in keys)
  }

  @Test
  fun hiddenSettingsAreFoundWhenAskedFor() {
    val option = context.getString(R.string.pref_text_entities_key)
    val survey = context.getString(R.string.pref_survey_setting_entry_point_key)
    assertFalse(option in keys())
    assertFalse(survey in keys())
    val all = SettingsIndex.build(context, includeHidden = true).mapNotNull { it.key }.toSet()
    assertTrue(option in all)
    assertTrue(survey in all)
  }

  private fun keys(): Set<String> = SettingsIndex.build(context).mapNotNull { it.key }.toSet()

  /** Returns [keys] as found while the device reports Android 9. */
  private fun keysOnAndroid9(): Set<String> {
    val sdk = Build.VERSION.SDK_INT
    ReflectionHelpers.setStaticField(Build.VERSION::class.java, "SDK_INT", Build.VERSION_CODES.P)
    try {
      return keys()
    } finally {
      ReflectionHelpers.setStaticField(Build.VERSION::class.java, "SDK_INT", sdk)
    }
  }

  @Test
  fun twoFingerSwipesSwitchIsFoundOnlyWithMultiFingerGestures() {
    assertTrue(GestureLayout.TWO_FINGER_SWIPES_KEY in keys())
    assertFalse(GestureLayout.TWO_FINGER_SWIPES_KEY in keysOnAndroid9())
  }

  @Test
  fun androidNavigationGesturesSwitchIsFoundFromAndroid11WhateverTheNavigation() {
    // Robolectric's Android uses three-button navigation.
    assertFalse(AndroidGestureNavigation.isGestureNavigation(context))
    val key = context.getString(R.string.pref_android_gesture_navigation_key)
    assertTrue(key in keys())
    assertFalse(key in keysOnAndroid9())
  }

  @Test
  fun keepSpeechOffCastsIsFoundFromAndroid10() {
    assertTrue(CapturePolicy.PREF_KEEP_OFF_CASTS in keys())
    assertFalse(CapturePolicy.PREF_KEEP_OFF_CASTS in keysOnAndroid9())
  }

  @Test
  fun everyScreenIsReadOnce() {
    assertTrue(entries.all { it.title.isNotBlank() })
    // Titles that the screens fill in, such as "Download %1$s", aren't listed as they are.
    assertTrue(entries.none { it.title.contains("%s") || it.title.contains("%1\$s") })
    val keyed = entries.filter { it.key != null }
    assertEquals(keyed.size, keyed.map { it.screen to it.key }.distinct().size)
    assertTrue(entries.map { it.screen }.distinct().size > 20)
  }
}
