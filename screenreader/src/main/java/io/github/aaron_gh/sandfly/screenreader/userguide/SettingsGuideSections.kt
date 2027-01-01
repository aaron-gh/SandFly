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

package io.github.aaron_gh.sandfly.screenreader.userguide

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.commands.AppGesturesFragment
import io.github.aaron_gh.sandfly.screenreader.sandflyai.SandflyAi
import io.github.aaron_gh.sandfly.utils.preference.SettingsHelp

/**
 * The Help action of settings screens: opens the section of the user guide about the screen shown.
 * Screens without a section in [SECTIONS] have no Help action.
 */
object SettingsGuideSections : SettingsHelp.Provider {

  private const val SANDFLY = "io.github.aaron_gh.sandfly.screenreader"
  private const val BRAILLE = "io.github.aaron_gh.sandfly.braille"
  private const val BRAILLE_IME = "io.github.aaron_gh.sandfly.brailleime"

  /** The SandFly Pro settings screen, whose class is in the SandFly AI module. */
  const val PRO_SETTINGS = "pro-settings"

  /** The Settings sync screen, whose class is in the SandFly AI module. */
  const val PRO_SYNC = "pro-sync"

  /** The app keyboard shortcuts screen, which is the app gestures screen opened from Keyboard shortcuts. */
  const val APP_KEYBOARD_SHORTCUTS = "keyboards-app-shortcuts"

  /**
   * The ID of the guide heading about each settings screen, by the class name of its fragment, or of
   * its activity for screens without a fragment. Nested classes are named Outer$Inner.
   */
  val SECTIONS: Map<String, String> =
    mapOf(
      // Main settings screen.
      "$SANDFLY.preference.base.SandFlyPreferenceFragment" to "getting-started-settings",
      // Speech.
      "$SANDFLY.preference.base.TextToSpeechSettingsFragment" to "speech",
      "$SANDFLY.preference.base.VoiceProfilesFragment" to "speech-voice-profiles",
      "$SANDFLY.preference.base.VoiceProfileFragment" to "speech-voice-profile-settings",
      "$SANDFLY.preference.base.SpeechEqualizerFragment" to "voice-effects",
      "$SANDFLY.preference.base.BeforeUnlockSpeechFragment" to "speech-before-first-unlock",
      "$SANDFLY.preference.base.LanguageVoicesFragment" to "speech-voices-by-language",
      "$SANDFLY.speechdictionary.SpeechDictionaryFragment" to "speech-dictionary",
      "$SANDFLY.speechdictionary.SymbolDictionaryFragment" to "speech-symbol-dictionary",
      "$SANDFLY.speechcontrol.SpeechControlFragment" to "speech-other-apps",
      "$SANDFLY.speechhistory.SpeechHistoryFragment" to "speech-history",
      // Verbosity.
      "$SANDFLY.preference.base.VerbosityPrefFragment" to "verbosity",
      "$SANDFLY.preference.base.ItemDetailsOrderFragment" to "verbosity-item-order",
      "$SANDFLY.preference.base.TextFormattingDetailFragment" to "verbosity-text-formatting",
      "$SANDFLY.preference.base.TextFormattingAnnouncementModeFragment" to "verbosity-text-formatting",
      "$SANDFLY.preference.base.ScreenAnnouncementsFragment" to "verbosity-screen-on-off",
      "$SANDFLY.status.StatusReadoutFragment" to "verbosity-status-readout",
      // Its section, Read new items in a list, is under Lists and tables, which every guide has.
      "$SANDFLY.listreading.ListReadingFragment" to "reading-new-list-items",
      "$SANDFLY.feedbackpolicy.SpeakUserFocusAppsFragment" to "verbosity-own-speech",
      "$SANDFLY.feedbackpolicy.KeyboardsWithOwnSpeechFragment" to "verbosity-own-speech",
      // Sound and vibration, Audio output.
      "$SANDFLY.preference.base.SoundAndVibrationFragment" to "sound",
      "$SANDFLY.soundthemes.SoundThemesFragment" to "sound-themes",
      "$SANDFLY.soundthemes.SoundThemeFragment" to "sound-themes-manage",
      "$SANDFLY.soundthemes.ThemeSoundsFragment" to "sound-themes-replace",
      "$SANDFLY.scripting.SoundThemeSourcesFragment" to "sound-themes-install",
      "$SANDFLY.scripting.SoundThemeSourceFragment" to "sound-themes-install",
      "$SANDFLY.scripting.ThemeDirectoryFragment" to "sound-themes-install",
      "$SANDFLY.individualfeedback.IndividualFeedbackFragment" to "sound-individual",
      "$SANDFLY.preference.base.AudioOutputFragment" to "sound-audio-output",
      // Touch.
      "$SANDFLY.preference.base.TouchActivationFragment" to "touch",
      "$SANDFLY.preference.base.FocusDelayPrefFragment" to "touch-focus-delay",
      "$SANDFLY.directtouch.DirectTouchFragment" to "touch-direct-touch",
      "$SANDFLY.doubletaptaps.DoubleTapTapsFragment" to "touch-activate-with-tap",
      // Gestures.
      "$SANDFLY.preference.base.SandFlyGestureShortcutPreferenceFragment" to "gestures-screen",
      "$SANDFLY.commands.AppGesturesFragment" to "gestures-in-apps",
      "$SANDFLY.commands.AppGestureFragment" to "gestures-in-apps",
      "$SANDFLY.commands.ItemGesturesFragment" to "gestures-on-items",
      "$SANDFLY.commands.ItemGestureRuleFragment" to "gestures-on-items",
      "$SANDFLY.commands.ItemGestureConditionFragment" to "gestures-on-items",
      "$SANDFLY.commands.GestureProfilesFragment" to "gestures-profiles",
      "$SANDFLY.commands.GestureProfileFragment" to "gestures-profiles",
      "$SANDFLY.commands.GestureOrderFragment" to "gestures-order",
      "$SANDFLY.commands.QuickTasksFragment" to "gestures-quick-tasks",
      "$SANDFLY.commands.AppShortcutsFragment" to "gestures-app-shortcuts",
      "$SANDFLY.commands.EdgeMenuFragment" to "gestures-edge-menus",
      "$SANDFLY.commands.EdgeMenuAddCommandFragment" to "gestures-edge-menus",
      "$SANDFLY.commands.GestureListFragment" to "gestures-list",
      // Keyboard shortcuts.
      "$SANDFLY.preference.base.SandFlyKeyboardShortcutPreferenceFragment" to "keyboards-settings",
      // Volume keys.
      "$SANDFLY.preference.base.VolumeKeysFragment" to "buttons",
      "$SANDFLY.eventprocessor.VolumeKeyIgnoredAppsFragment" to "buttons-ignored-apps",
      // Commands and menus.
      "$SANDFLY.commands.CommandsFragment" to "commands-list",
      "$SANDFLY.commands.CommandCategoryFragment" to "commands-categories",
      "$SANDFLY.commands.CommandFragment" to "commands-assign",
      "$SANDFLY.preference.base.SelectorMenuFragment" to "commands-reading-controls",
      "$SANDFLY.selector.ReadingControlLettersFragment" to "commands-handwriting-letters",
      "$SANDFLY.commands.CustomReadingControlsFragment" to "commands-custom-reading-controls",
      "$SANDFLY.selector.ReadingControlListsFragment" to "commands-reading-control-lists",
      "$SANDFLY.selector.ReadingControlListFragment" to "commands-reading-control-lists",
      "$SANDFLY.commands.CommandMenuFragment" to "commands-edit-menu",
      "$SANDFLY.commands.MenuAddCommandFragment" to "commands-edit-menu",
      "$SANDFLY.preference.base.ContextMenuFragment" to "commands-edit-menu",
      "$SANDFLY.preference.base.NavigationMenuFragment" to "commands-edit-menu",
      "$SANDFLY.commands.CustomMenusFragment" to "commands-custom-menus",
      // Macros.
      "$SANDFLY.macros.MacrosFragment" to "macros-screen",
      "$SANDFLY.macros.MacroFragment" to "macros-macro-screen",
      "$SANDFLY.macros.MacroConditionFragment" to "macros-conditions",
      // Voice commands.
      "$SANDFLY.actor.voicecommands.VoiceCommandsFragment" to "voice-commands",
      // Navigation.
      "$SANDFLY.preference.base.NavigationPrefFragment" to "reading-navigation-settings",
      "$SANDFLY.placemarkers.PlaceMarkersFragment" to "reading-place-markers-manage",
      "$SANDFLY.appwidgets.AppWidgetsFragment" to "reading-app-widgets",
      "$SANDFLY.screengrid.ScreenGridFragment" to "touch-screen-grid-settings",
      "$SANDFLY.screengrid.ScreenGridPointsFragment" to "touch-screen-grid-saved-points",
      "$SANDFLY.placemarkers.PlaceMarkerScreenFragment" to "reading-place-markers-manage",
      // Typing.
      "$SANDFLY.preference.base.TypingFragment" to "typing-settings",
      "$SANDFLY.keyboardecho.KeyboardEchoFragment" to "typing-keyboard-echo",
      "$SANDFLY.preference.base.TypingMethodPrefFragment" to "typing-method",
      "$SANDFLY.preference.base.TypingFocusDelayPrefFragment" to "typing-focus-delay",
      "$SANDFLY.keyboard.CtrlToAppsFragment" to "keyboards-ctrl-in-apps",
      "$SANDFLY.keyboard.KeymapBehaviorFragment" to "keyboards-keymap-behavior",
      "$SANDFLY.keyboardinput.KeyboardInputAppsFragment" to "keyboards-apps-take-keys",
      "$SANDFLY.keyboard.DoublePressCharactersFragment" to "keyboards-double-press",
      "$SANDFLY.keyboard.AbbreviationsFragment" to "keyboards-abbreviations",
      "$SANDFLY.dictation.DictationFragment" to "typing-dictation",
      "$SANDFLY.dictation.TinyAsrModelsFragment" to "typing-tinyasr-models",
      "$SANDFLY.handwriting.HandwritingGesturesFragment" to "typing-handwriting-gestures",
      // Braille.
      "$SANDFLY.preference.base.BrailleFragment" to "braille",
      "$SANDFLY.braillecommands.BrailleCommandsFragment" to "braille-commands",
      "$SANDFLY.braillecommands.BrailleCommandSetFragment" to "braille-commands-cells",
      "$SANDFLY.braillecommands.BrailleCommandAppsFragment" to "braille-commands-profiles",
      "$SANDFLY.braillecommands.BrailleCommandProfilesFragment" to "braille-commands-profiles",
      "$SANDFLY.speechdictionary.BrailleDictionaryFragment" to "braille-dictionaries",
      "$SANDFLY.braille.CustomBrailleCharactersFragment" to "braille-keyboard-custom-characters",
      "$SANDFLY.braille.ImportedBrailleTablesFragment" to "braille-keyboard-languages",
      "$BRAILLE_IME.settings.BrailleImePreferencesActivity\$BrailleImePrefFragment" to "braille-keyboard",
      "$BRAILLE_IME.settings.BrailleImeGestureActivity\$BrailleImeGestureFragment" to "braille-keyboard-gestures",
      "$BRAILLE_IME.settings.BrailleImeGestureCommandActivity\$BrailleImeGestureCommandFragment" to "braille-keyboard-gestures",
      "$BRAILLE.common.settings.BrailleLanguagesActivity\$BrailleLanguageFragment" to "braille-keyboard-languages",
      "$BRAILLE.common.settings.AddLanguageActivity\$AddLanguageFragment" to "braille-keyboard-languages",
      "$BRAILLE.common.settings.LocaleLanguageActivity\$PreferredLocaleLanguageFragment" to "braille-keyboard-languages",
      "$BRAILLE.brailledisplay.settings.BrailleDisplaySettingsFragment" to "braille-displays-settings",
      "$BRAILLE.brailledisplay.settings.AdvancedSettingsActivity\$AdvancedSettingsFragment" to "braille-displays-settings",
      "$BRAILLE.brailledisplay.settings.AutoScrollActivity\$AutoScrollFragment" to "braille-displays-settings",
      "$BRAILLE.brailledisplay.settings.BrailleElementsActivity\$BrailleElementsFragment" to "braille-displays-settings",
      "$BRAILLE.brailledisplay.settings.BrailleGradeActivity\$BrailleGradeFragment" to "braille-displays-settings",
      "$BRAILLE.brailledisplay.settings.BrailleLearningModeActivity\$BrailleLearningModeFragment" to "braille-displays-settings",
      "$BRAILLE.brailledisplay.settings.KeyBindingsActivity\$KeyBindingsFragment" to "braille-displays-keys",
      "$BRAILLE.brailledisplay.settings.KeyBindingsCommandActivity\$KeyBindingsCommandFragment" to "braille-displays-keys",
      "$BRAILLE.brailledisplay.settings.ScreenReaderCommandKeysActivity\$ScreenReaderCommandKeysFragment" to "braille-displays-keys",
      "$BRAILLE.brailledisplay.settings.ExternalDisplaysActivity\$ExternalDisplaysFragment" to "braille-displays-other-apps",
      "$BRAILLE.brailledisplay.settings.DisplayAccessAppsActivity\$DisplayAccessAppsFragment" to "braille-display-for-apps",
      // Display, quick settings, overview.
      "$SANDFLY.preference.base.DisplayFragment" to "display",
      "$SANDFLY.preference.base.FocusIndicatorPrefFragment" to "display-focus-indicator",
      "$SANDFLY.preference.base.QuickSettingsFragment" to "display-quick-settings",
      "$SANDFLY.quicksettings.QuickSettingsItemsFragment" to "display-quick-settings-edit",
      "$SANDFLY.preference.base.OverviewFragment" to "display-overview",
      // Notifications.
      "$SANDFLY.notifications.NotificationsFragment" to "notifications",
      "$SANDFLY.notifications.NotificationReadingFragment" to "notifications-reading",
      "$SANDFLY.notifications.NotificationAppsFragment" to "notifications-apps",
      "$SANDFLY.notifications.NotificationAppFragment" to "notifications-apps",
      "$SANDFLY.notifications.NotificationWordsFragment" to "notifications-words",
      "$SANDFLY.notifications.NotificationKindsFragment" to "notifications-kinds",
      "$SANDFLY.notifications.NotificationWhenFragment" to "notifications-when",
      "$SANDFLY.notifications.NotificationRulesFragment" to "notifications-rules",
      "$SANDFLY.notifications.NotificationRuleFragment" to "notifications-rules",
      "$SANDFLY.notifications.NotificationRepeatsFragment" to "notifications-repeats",
      "$SANDFLY.notifications.NotificationStopFragment" to "notifications-stop",
      "$SANDFLY.notifications.NotificationSchedulesFragment" to "notifications-summary",
      "$SANDFLY.notifications.NotificationHistoryFragment" to "notifications-history",
      "$SANDFLY.notificationlist.NotificationPartsFragment" to "notifications-list",
      // Translation.
      "$SANDFLY.translation.TranslationFragment" to "translation",
      // Image and screen descriptions, AI services.
      "$SANDFLY.preference.base.AutomaticDescriptionsFragment" to "descriptions-settings",
      "$SANDFLY.preference.base.GeminiSettingsFragment" to "descriptions-gemini",
      "$SANDFLY.actor.gemini.GeminiSettingsFragment" to "descriptions-gemini",
      "$SANDFLY.actor.gemini.AiServicesFragment" to "descriptions-ai-services",
      "$SANDFLY.actor.gemini.AiProviderFragment" to "descriptions-set-up-service",
      "$SANDFLY.actor.gemini.local.OnDeviceAiFragment" to "descriptions-on-device",
      "$SANDFLY.actor.gemini.local.ManageModelsFragment" to "descriptions-on-device-settings",
      "$SANDFLY.textrecognition.TextRecognitionModelsFragment" to "descriptions-text-models",
      // NVDA Remote.
      "$SANDFLY.nvdaremote.NvdaRemoteFragment" to "nvda-remote",
      "$SANDFLY.nvdaremote.GestureKeysFragment" to "nvda-remote-gesture-keys",
      "$SANDFLY.nvdaremote.ConnectionProfilesFragment" to "nvda-remote-profiles",
      "$SANDFLY.nvdaremote.ConnectionProfileFragment" to "nvda-remote-profiles",
      // Scripts and custom labels.
      "$SANDFLY.scripting.ScriptsFragment" to "scripts",
      "$SANDFLY.scripting.ScriptSourcesFragment" to "scripts-sources",
      "$SANDFLY.scripting.ScriptSourceFragment" to "scripts-sources",
      "$SANDFLY.scripting.ScriptDetailFragment" to "scripts-manage",
      "$SANDFLY.scripting.ScriptSettingsFragment" to "scripts-manage",
      "$SANDFLY.scripting.ScriptCommandFragment" to "scripts-commands",
      "$SANDFLY.scripting.ScriptLogFragment" to "scripts-log",
      "$SANDFLY.scripting.ScriptBuilderFragment" to "scripts-builder",
      "$SANDFLY.scripting.ScriptRuleFragment" to "scripts-builder-rules",
      "$SANDFLY.scripting.ScriptRulePickFragment" to "scripts-builder-rules",
      "$SANDFLY.scripting.ScriptQueryFragment" to "scripts-builder-rules",
      "$SANDFLY.scripting.ScriptReadFragment" to "scripts-builder-rules",
      "$SANDFLY.scripting.ScriptBuiltCommandFragment" to "scripts-builder-commands",
      "$SANDFLY.scripting.ScriptSpeechChangeFragment" to "scripts-builder-speech",
      "$SANDFLY.scripting.ScriptDirectoryFragment" to "scripts-directory",
      "$SANDFLY.scripting.DirectoryUploadsFragment" to "scripts-directory",
      "$SANDFLY.scripting.DirectoryReviewsFragment" to "scripts-directory-reviews",
      "$SANDFLY.scripting.DirectoryReviewFragment" to "scripts-directory-reviews",
      "$SANDFLY.scripting.DirectoryNotificationsFragment" to "scripts-directory-reviews",
      "$SANDFLY.labeling.LabelManagerSummaryActivity" to "scripts-labels-manage",
      "$SANDFLY.labeling.LabelManagerPackageActivity" to "scripts-labels-manage",
      // Pause, profiles, backup.
      "$SANDFLY.preference.base.PauseFragment" to "pause",
      "$SANDFLY.backup.SettingsProfilesFragment" to "profiles-settings-profiles",
      "$SANDFLY.backup.SettingsProfileFragment" to "profiles-change-settings",
      "$SANDFLY.preference.base.BackupFragment" to "profiles-backup",
      "$SANDFLY.backup.ItemDirectoryFragment" to "profiles-item-directory",
      // Updates, Shizuku and root.
      "$SANDFLY.preference.base.UpdatesFragment" to "updates",
      "$SANDFLY.preference.base.ShizukuRootFragment" to "updates-shizuku",
      // Help and feedback.
      "$SANDFLY.preference.base.HelpFragment" to "help",
      "$SANDFLY.preference.base.TutorialAndHelpFragment" to "help-tutorial",
      "$SANDFLY.report.ProblemReportFragment" to "help-feedback-send",
      "$SANDFLY.report.ReportsFragment" to "help-feedback-inbox",
      "$SANDFLY.report.ReportThreadFragment" to "help-feedback-inbox",
      "$SANDFLY.preference.base.DeveloperPrefFragment" to "help-developer",
      "$SANDFLY.preference.base.SandFlyDumpAccessibilityEventFragment" to "help-developer",
    )

  /** Returns the ID of the guide heading about the screen [className], or null. */
  fun section(className: String, arguments: Bundle?): String? {
    if (className == AppGesturesFragment::class.java.name &&
      arguments?.getString(AppGesturesFragment.ARG_SHOWN_FROM) == AppGesturesFragment.FROM_KEYBOARD_SHORTCUTS) {
      return APP_KEYBOARD_SHORTCUTS
    }
    SECTIONS[className]?.let { return it }
    return when (className) {
      SandflyAi.features?.settingsFragment -> PRO_SETTINGS
      SandflyAi.features?.syncFragment -> PRO_SYNC
      else -> SandflyAi.features?.guideSection(className)
    }
  }

  override fun helpIntent(activity: Activity, screen: Fragment?): Intent? {
    if (!UserGuideActivity.isAvailable()) return null
    val section =
      section(screen?.javaClass?.name ?: activity.javaClass.name, screen?.arguments) ?: return null
    return UserGuideActivity.intent(activity, section)
  }

  override fun title(context: Context): CharSequence = context.getString(R.string.title_pref_help)
}
