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

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.Process
import android.os.Vibrator
import androidx.annotation.XmlRes
import androidx.preference.ListPreference
import androidx.preference.MultiSelectListPreference
import androidx.preference.Preference
import androidx.preference.PreferenceCategory
import androidx.preference.PreferenceDataStore
import androidx.preference.PreferenceGroup
import androidx.preference.PreferenceManager
import androidx.preference.TwoStatePreference
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.SandFlyService
import io.github.aaron_gh.sandfly.screenreader.actor.ImageCaptioner
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.AiProviderPreferences
import io.github.aaron_gh.sandfly.screenreader.braillecommands.BrailleCommands
import io.github.aaron_gh.sandfly.screenreader.braillecommands.BrailleCommandsFragment
import io.github.aaron_gh.sandfly.screenreader.commands.CommandFragment
import io.github.aaron_gh.sandfly.screenreader.commands.CommandMenuFragment
import io.github.aaron_gh.sandfly.screenreader.commands.Commands
import io.github.aaron_gh.sandfly.screenreader.commands.CommandsFragment
import io.github.aaron_gh.sandfly.screenreader.distribution.Distribution
import io.github.aaron_gh.sandfly.screenreader.eventprocessor.AccessibilityAudioVolumeKeys
import io.github.aaron_gh.sandfly.screenreader.eventprocessor.SpeechVolumeKeys
import io.github.aaron_gh.sandfly.screenreader.flags.FeatureFlagReader
import io.github.aaron_gh.sandfly.screenreader.gesture.AndroidGestureNavigation
import io.github.aaron_gh.sandfly.screenreader.gesture.GestureLayout
import io.github.aaron_gh.sandfly.screenreader.gesture.GestureShortcutMapping
import io.github.aaron_gh.sandfly.screenreader.keyboard.KeypadKeys
import io.github.aaron_gh.sandfly.screenreader.keyboard.MuteKey
import io.github.aaron_gh.sandfly.screenreader.keyboard.SpellDictionaries
import io.github.aaron_gh.sandfly.screenreader.keyboard.SpellingSettings
import io.github.aaron_gh.sandfly.screenreader.notificationlist.NotificationList
import io.github.aaron_gh.sandfly.screenreader.notifications.NotificationXmlFragment
import io.github.aaron_gh.sandfly.screenreader.notifications.SpokenSchedules
import io.github.aaron_gh.sandfly.screenreader.preference.SandFlyPreferenceFilter
import io.github.aaron_gh.sandfly.screenreader.preference.base.AutomaticDescriptionsFragment
import io.github.aaron_gh.sandfly.screenreader.preference.base.BrailleFragment
import io.github.aaron_gh.sandfly.screenreader.preference.base.GestureListPreference
import io.github.aaron_gh.sandfly.screenreader.preference.base.ItemListFragment
import io.github.aaron_gh.sandfly.screenreader.preference.base.SandFlyPreferenceFragment
import io.github.aaron_gh.sandfly.screenreader.preference.base.SandFlyBaseFragment
import io.github.aaron_gh.sandfly.screenreader.recognition.LiveRecognition
import io.github.aaron_gh.sandfly.screenreader.sandflyai.SandflyAi
import io.github.aaron_gh.sandfly.screenreader.selector.AiActions
import io.github.aaron_gh.sandfly.screenreader.shizuku.ArtProfileCompile
import io.github.aaron_gh.sandfly.screenreader.shizuku.ShizukuShell
import io.github.aaron_gh.sandfly.screenreader.trainingcommon.TrainingUtils
import io.github.aaron_gh.sandfly.screenreader.translation.TranslationFragment
import io.github.aaron_gh.sandfly.screenreader.translation.TranslationSettings
import io.github.aaron_gh.sandfly.screenreader.utils.SandFlyFeatureSupport
import io.github.aaron_gh.sandfly.utils.FeatureSupport
import io.github.aaron_gh.sandfly.utils.FormFactorUtils
import io.github.aaron_gh.sandfly.utils.PreferenceSettingsUtils
import io.github.aaron_gh.sandfly.utils.SettingsUtils
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import io.github.aaron_gh.sandfly.utils.monitor.InputDeviceMonitor
import io.github.aaron_gh.sandfly.utils.ocr.TesseractRecognizer
import io.github.aaron_gh.sandfly.utils.output.CapturePolicy
import io.github.aaron_gh.sandfly.utils.output.HapticPatternParser
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils
import java.util.concurrent.ExecutionException
import java.util.concurrent.FutureTask
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.ThreadPoolExecutor
import java.util.concurrent.TimeUnit

/**
 * The settings that search finds: every preference of the settings screens made from XML, reached
 * from the main screen, and every command. Screens built in code, such as lists of apps or
 * profiles, are found by their entries only.
 */
object SettingsIndex {
  private const val TAG = "SettingsIndex"
  private val FORMAT = Regex("%(\\d+\\$)?[sd]")

  private val mainHandler by lazy { Handler(Looper.getMainLooper()) }

  /** Runs one build at a time, on a thread that ends when idle. */
  private val executor by lazy {
    ThreadPoolExecutor(0, 1, 10, TimeUnit.SECONDS, LinkedBlockingQueue()) { task ->
      Thread(
        {
          Process.setThreadPriority(Process.THREAD_PRIORITY_BACKGROUND)
          task.run()
        },
        TAG,
      )
    }
  }

  /**
   * A setting: its [title] and [summary], the titles of the screens and categories that lead to it,
   * and the screen that has it, opened with [args], where [key] names it. A list's [choices] are
   * its values with their names.
   */
  class Entry(
    val title: String,
    val summary: String?,
    val path: List<String>,
    val screen: String,
    val args: Bundle,
    val key: String?,
    val choices: List<Pair<String, String>>? = null,
  )

  private class Screen(val name: String, @XmlRes val xml: Int, val path: List<String>, val args: Bundle)

  /**
   * Reads the settings and keeps nothing, so that reading a screen shows what is set, such as which
   * items are in a list, and doesn't save its defaults as settings.
   */
  private class NoStorage(private val prefs: SharedPreferences) : PreferenceDataStore() {
    override fun getString(key: String, defValue: String?): String? = prefs.getString(key, defValue)

    // A multi-select setting without a value or a default would get null, which it can't take.
    override fun getStringSet(key: String, defValues: Set<String>?): Set<String> =
      prefs.getStringSet(key, defValues) ?: emptySet()

    override fun getInt(key: String, defValue: Int): Int = prefs.getInt(key, defValue)

    override fun getLong(key: String, defValue: Long): Long = prefs.getLong(key, defValue)

    override fun getFloat(key: String, defValue: Float): Float = prefs.getFloat(key, defValue)

    override fun getBoolean(key: String, defValue: Boolean): Boolean = prefs.getBoolean(key, defValue)

    override fun putString(key: String, value: String?) {}

    override fun putStringSet(key: String, values: Set<String>?) {}

    override fun putInt(key: String, value: Int) {}

    override fun putLong(key: String, value: Long) {}

    override fun putFloat(key: String, value: Float) {}

    override fun putBoolean(key: String, value: Boolean) {}
  }

  /**
   * Runs [build] on a background thread and calls [onBuilt] with its result on the main thread,
   * unless the returned [Runnable] runs first, which stops the build.
   */
  @JvmStatic
  @JvmOverloads
  fun buildInBackground(
    context: Context,
    includeHidden: Boolean = false,
    onBuilt: (List<Entry>) -> Unit,
  ): Runnable {
    // Read and written on the main thread only.
    var stopped = false
    val future =
      executor.submit(
        Runnable {
          val entries =
            try {
              build(context, includeHidden)
            } catch (e: InterruptedException) {
              return@Runnable
            } catch (e: Throwable) {
              LogUtils.e(TAG, e, "Can't read the settings screens")
              emptyList()
            }
          mainHandler.post {
            if (!stopped) {
              onBuilt(entries)
            }
          }
        }
      )
    return Runnable {
      stopped = true
      future.cancel(true)
    }
  }

  /**
   * Returns the settings of every screen, in the order of the screens from the main one. [context]
   * is a settings screen's, with its theme. Off the main thread, the screens' fragments are created
   * on the main thread, and an interrupt stops the build with [InterruptedException].
   * [includeHidden] adds the settings that the screens hide now or on this device, and those that
   * can't be selected.
   */
  // The PreferenceManager constructor and inflateFromResource are what settings screens read their
  // XML with; they are restricted only to their library group.
  @SuppressLint("RestrictedApi")
  @JvmStatic
  @JvmOverloads
  fun build(context: Context, includeHidden: Boolean = false): List<Entry> {
    val manager = PreferenceManager(context)
    manager.preferenceDataStore = NoStorage(SharedPreferencesUtils.getSharedPreferences(context))
    val entries = mutableListOf<Entry>()
    val unavailable = unavailableKeys(context)
    val filter = SandFlyPreferenceFilter(context)
    val root = SandFlyPreferenceFragment::class.java.name
    val visited = mutableSetOf(root)
    val queue = ArrayDeque<Screen>()
    queue += Screen(root, R.xml.preferences, emptyList(), Bundle())
    while (queue.isNotEmpty()) {
      if (Thread.interrupted()) {
        throw InterruptedException()
      }
      val screen = queue.removeFirst()
      val preferences =
        try {
          manager.inflateFromResource(context, screen.xml, null)
        } catch (e: RuntimeException) {
          LogUtils.w(TAG, "Can't read the screen %s: %s", screen.name, e)
          continue
        }
      // What the settings screens remove is skipped instead: a preference group clears its cache of
      // removed keys on the main thread after a removal, without the lock that removing takes, so
      // removing preferences on this thread could break the group and end the build.
      val removed = filter.hiddenPreferences(preferences).mapTo(HashSet()) { it.preference }
      fun isRemoved(preference: Preference) =
        generateSequence(preference) { it.parent }.any { it in removed }
      // AI services adds a row for each service's settings in code.
      AiProviderPreferences.group(preferences)?.let { AiProviderPreferences.addRows(it, context) }
      // An option of items in a list, such as AI actions to include, shows only while one of its
      // items is in the list. Watches show the items' switches and every option.
      fun hiddenOption(preference: Preference): Boolean {
        val items = ItemListFragment.optionItems(preference) ?: return false
        if (FormFactorUtils.isAndroidWear()) return false
        return items.none { key ->
          val item = preferences.findPreference<TwoStatePreference>(key)
          item != null && !isRemoved(item) && item.isChecked
        }
      }
      fun add(group: PreferenceGroup, path: List<String>) {
        for (i in 0 until group.preferenceCount) {
          val preference = group.getPreference(i)
          if (preference in removed) {
            continue
          }
          if (
            !includeHidden &&
              (!preference.isVisible || preference.key in unavailable || hiddenOption(preference))
          ) {
            continue
          }
          val title = textOf(preference.title)
          if (preference is PreferenceCategory) {
            add(preference, if (title == null) path else path + title)
            continue
          }
          if (title == null || (!includeHidden && !preference.isSelectable)) {
            continue
          }
          entries +=
            Entry(title, summaryOf(preference), path, screen.name, screen.args, preference.key, choicesOf(preference))
          if (preference is PreferenceGroup) {
            add(preference, path + title)
          }
          val fragment = preference.fragment ?: continue
          if (!visited.add(fragment)) {
            continue
          }
          val linkPath = screen.path + title
          if (fragment == CommandsFragment::class.java.name) {
            addCommands(context, linkPath, entries)
            continue
          }
          if (fragment == BrailleCommandsFragment::class.java.name) {
            // Built in code; only its switch is a setting.
            entries +=
              Entry(
                context.getString(R.string.title_pref_braille_commands_over_windows),
                null,
                linkPath,
                fragment,
                Bundle(),
                BrailleCommands.OVER_WINDOWS_KEY,
              )
            continue
          }
          val xml = xmlOf(fragment) ?: continue
          queue += Screen(fragment, xml, linkPath, Bundle(preference.extras))
        }
      }
      add(preferences, screen.path)
      if (screen.name == root) {
        addSandflyAi(context, root, entries, visited, queue)
      }
    }
    return entries
  }

  /** The values of a list with their names, or null for other preferences. */
  private fun choicesOf(preference: Preference): List<Pair<String, String>>? {
    val (values, names) =
      when (preference) {
        is ListPreference -> preference.entryValues to preference.entries
        is MultiSelectListPreference -> preference.entryValues to preference.entries
        else -> return null
      }
    if (values == null || names == null) return null
    return values.indices.map { values[it].toString() to (names.getOrNull(it)?.toString() ?: values[it].toString()) }
  }

  /**
   * The summary that says what a preference is, or null where it shows a value, such as the command
   * a gesture runs.
   */
  private fun summaryOf(preference: Preference): String? =
    if (
      preference is ListPreference ||
        preference is GestureListPreference ||
        preference.summaryProvider != null
    ) {
      null
    } else {
      textOf(preference.summary)
    }

  /** Returns [text], or null if it is empty or a format that the screen fills in. */
  private fun textOf(text: CharSequence?): String? =
    text?.toString()?.trim()?.takeIf { it.isNotEmpty() && !FORMAT.containsMatchIn(it) }

  /** Adds the commands, each opening its own screen, as on the Commands screen. */
  private fun addCommands(context: Context, path: List<String>, entries: MutableList<Entry>) {
    for (category in Commands.categories(context)) {
      val categoryPath = path + context.getString(category.titleRes)
      for (command in category.commands) {
        val args = Bundle().apply { putString(CommandFragment.ARG_COMMAND, command.value) }
        entries += Entry(command.label, null, categoryPath, CommandFragment::class.java.name, args, null)
      }
    }
  }

  /** Adds SandFly AI's entry and screen, which the main screen adds in builds that include it. */
  private fun addSandflyAi(
    context: Context,
    root: String,
    entries: MutableList<Entry>,
    visited: MutableSet<String>,
    queue: ArrayDeque<Screen>,
  ) {
    val features = SandflyAi.features ?: return
    val title = features.settingsTitle(context)
    entries += Entry(title, null, emptyList(), root, Bundle(), "pref_sandfly_ai_screen")
    val fragment = features.settingsFragment
    if (visited.add(fragment)) {
      xmlOf(fragment)?.let { queue += Screen(fragment, it, listOf(title), Bundle()) }
    }
    val remoteTitle = features.remoteTitle(context) ?: return
    entries += Entry(remoteTitle, null, emptyList(), root, Bundle(), "pref_sandfly_remote_screen")
  }

  /**
   * Returns the XML that the settings screen [fragment] is made from, or null for screens built in
   * code. The fragment is created on the main thread, as a fragment's fields can need its looper.
   */
  private fun xmlOf(fragment: String): Int? {
    if (Looper.myLooper() == Looper.getMainLooper()) {
      return createdXmlOf(fragment)
    }
    val task = FutureTask { createdXmlOf(fragment) }
    mainHandler.post(task)
    return try {
      task.get()
    } catch (e: InterruptedException) {
      task.cancel(false)
      throw e
    } catch (e: ExecutionException) {
      LogUtils.w(TAG, "Can't create the screen %s: %s", fragment, e.cause)
      null
    }
  }

  /** Creating a fragment doesn't attach or start it. */
  private fun createdXmlOf(fragment: String): Int? =
    if (fragment == CommandMenuFragment::class.java.name) R.xml.context_menu_preferences
    else try {
      val type = Class.forName(fragment, false, SettingsIndex::class.java.classLoader)
      if (SandFlyBaseFragment::class.java.isAssignableFrom(type)) {
        (type.getDeclaredConstructor().newInstance() as SandFlyBaseFragment).xmlResId.takeIf { it > 0 }
      } else {
        null
      }
    } catch (e: ReflectiveOperationException) {
      LogUtils.w(TAG, "Can't create the screen %s: %s", fragment, e)
      null
    } catch (e: LinkageError) {
      LogUtils.w(TAG, "Can't create the screen %s: %s", fragment, e)
      null
    } catch (e: RuntimeException) {
      LogUtils.w(TAG, "Can't create the screen %s: %s", fragment, e)
      null
    }

  /**
   * Keys of the preferences that the screens' fragments hide on this device, besides those that
   * [SandFlyPreferenceFilter] removes. Keep in step with the fragments named.
   */
  private fun unavailableKeys(context: Context): Set<String> {
    val keys = mutableSetOf<String>()
    fun hideIf(hidden: Boolean, key: String) {
      if (hidden) {
        keys += key
      }
    }
    fun hideIf(hidden: Boolean, keyRes: Int) = hideIf(hidden, context.getString(keyRes))
    val wear = FormFactorUtils.isAndroidWear()
    val tv = FormFactorUtils.isAndroidTv()
    val prefs = SharedPreferencesUtils.getSharedPreferences(context)

    // SandFlyPreferenceFragment: the survey shows only while one is offered.
    hideIf(true, R.string.pref_survey_setting_entry_point_key)
    hideIf(!BrailleFragment.isSupported(context), "pref_braille_screen")
    hideIf(Distribution.IS_PLAY, "pref_updates_screen")
    hideIf(Distribution.IS_PLAY, "pref_shizuku_root_screen")
    hideIf(!ImageCaptioner.supportsImageCaption(context), R.string.pref_auto_image_captioning_key)
    // AutomaticDescriptionsFragment: watch builds have no Tesseract.
    hideIf(
      !TesseractRecognizer.IS_AVAILABLE,
      AutomaticDescriptionsFragment.KEY_TEXT_RECOGNITION_MODELS,
    )
    // During setup.
    hideIf(!SettingsUtils.allowLinksOutOfSettings(context), R.string.pref_manage_labels_key)
    hideIf(
      !SandFlyPreferenceFragment.isAccessibilitySettingsAvailable(
        context,
        TrainingUtils.getAccessibilitySettingsAndHighLightSandFlyIntent(),
      ),
      SandFlyPreferenceFragment.KEY_ANDROID_ACCESSIBILITY_SETTINGS,
    )

    // NotificationXmlFragment: shown until access is granted.
    hideIf(NotificationList.isAccessGranted(context), NotificationXmlFragment.KEY_ACCESS)
    hideIf(!SpokenSchedules.needsExactAlarms(context), NotificationXmlFragment.KEY_EXACT_ALARMS)

    // TranslationFragment: a second language while the source language is detected, otherwise
    // swapping the languages.
    val translationSource = TranslationSettings.source(prefs)
    hideIf(translationSource != null, TranslationFragment.KEY_SECOND_TARGET)
    hideIf(translationSource == null, TranslationFragment.KEY_SWAP)

    // BrailleFragment.
    hideIf(!FeatureSupport.supportBrailleDisplay(context), R.string.pref_brailledisplay_key)
    hideIf(!FeatureSupport.supportBrailleKeyboard(context), R.string.pref_brailleime_key)

    // NavigationPrefFragment.
    hideIf(!FeatureFlagReader.enableSmartBrowseMode(context), R.string.pref_smart_browse_mode_key)
    hideIf(!FeatureFlagReader.enableBrowseMode(context), R.string.pref_browse_mode_per_app_key)

    // AdvancedSettingFragment and SettingsBackup.
    hideIf(
      !SandFlyFeatureSupport.supportSandFlyExitBanner(context),
      R.string.pref_show_exit_watermark_key,
    )
    hideIf(wear || tv, "pref_practice_gestures_help")
    hideIf(wear, "pref_key_practice_help")
    hideIf(wear, "pref_user_guide")
    hideIf(wear, R.string.pref_export_settings_key)
    hideIf(wear, R.string.pref_import_settings_key)

    // TextToSpeechSettingsFragment.
    hideIf(
      tv ||
        !SettingsUtils.allowLinksOutOfSettings(context) ||
        !PreferenceSettingsUtils.canHandleIntent(context, Intent(SandFlyService.INTENT_TTS_SETTINGS)),
      R.string.pref_system_tts_settings_key,
    )
    hideIf(wear, "pref_speech_equalizer_screen")

    // TypingFragment: shown while a physical keyboard is connected.
    val physicalKeyboard = InputDeviceMonitor(context).hasPhysicalKeyboard()
    hideIf(!physicalKeyboard, R.string.pref_physical_keyboard_key)
    hideIf(!physicalKeyboard, R.string.pref_enter_sends_messages_key)
    hideIf(!physicalKeyboard || wear || tv, R.string.pref_sandfly_keyboard_key)
    hideIf(!physicalKeyboard || wear || tv, R.string.pref_sandfly_keyboard_held_keys_key)
    hideIf(!physicalKeyboard || wear || tv, R.string.pref_sandfly_keyboard_double_press_key)
    hideIf(!physicalKeyboard || wear || tv, R.string.pref_sandfly_keyboard_double_space_period_key)
    hideIf(!physicalKeyboard || wear || tv, R.string.pref_sandfly_keyboard_braille_input_key)
    hideIf(!physicalKeyboard || wear || tv, R.string.pref_sandfly_keyboard_braille_presses_key)
    hideIf(!physicalKeyboard || wear || tv, R.string.pref_sandfly_keyboard_braille_keys_key)
    hideIf(!physicalKeyboard || wear || tv, R.string.pref_sandfly_keyboard_ueb_contractions_key)
    hideIf(!physicalKeyboard || wear || tv, R.string.pref_sandfly_keyboard_abbreviations_key)
    hideIf(!physicalKeyboard || wear || tv, R.string.pref_speak_password_characters_key)
    hideIf(!physicalKeyboard || wear || tv, R.string.pref_sandfly_keyboard_autocorrect_key)
    hideIf(!physicalKeyboard || wear || tv, R.string.pref_sandfly_keyboard_suggestions_key)
    hideIf(!physicalKeyboard || wear || tv, R.string.pref_sandfly_keyboard_next_words_key)
    hideIf(!physicalKeyboard || wear || tv, R.string.pref_sandfly_keyboard_suggestion_pause_key)
    hideIf(
      !physicalKeyboard || wear || tv,
      R.string.pref_sandfly_keyboard_enter_types_suggestion_key,
    )
    hideIf(!physicalKeyboard || wear || tv, R.string.pref_sandfly_keyboard_word_language_key)
    hideIf(!physicalKeyboard || wear || tv, R.string.pref_sandfly_keyboard_languages_key)
    hideIf(
      !physicalKeyboard || wear || tv,
      R.string.pref_sandfly_keyboard_delete_learned_words_key,
    )
    // Spelling applies to the braille and handwriting keyboards and proofreading too.
    hideIf(wear || tv, R.string.pref_sandfly_keyboard_spell_checker_key)
    hideIf(wear || tv, R.string.pref_sandfly_keyboard_spell_language_key)
    // As TypingFragment shows them: with the downloaded dictionary chosen, Download dictionary
    // until it is downloaded, then Delete dictionary.
    val spellPrefs = SharedPreferencesUtils.getSharedPreferences(context)
    val spellLanguage = SpellingSettings.language(context, spellPrefs)
    val dictionaryChosen =
      SpellingSettings.checker(context, spellPrefs) == SpellingSettings.Checker.DICTIONARY &&
        spellLanguage != null
    val dictionaryDownloaded =
      dictionaryChosen && SpellDictionaries.isComplete(context, spellLanguage!!)
    hideIf(
      wear || tv || !dictionaryChosen || dictionaryDownloaded,
      R.string.pref_sandfly_keyboard_download_dictionary_key,
    )
    hideIf(
      wear || tv || !dictionaryDownloaded,
      R.string.pref_sandfly_keyboard_delete_dictionary_key,
    )
    hideIf(!physicalKeyboard || !KeypadKeys.isAvailable(), R.string.pref_keypad_letter_keys_key)

    // VolumeKeysFragment.
    hideIf(
      !AccessibilityAudioVolumeKeys.isSamsung() && !SpeechVolumeKeys.isSupported(context),
      R.string.pref_volume_keys_speech_volume_while_speaking_key,
    )
    hideIf(!MuteKey.isAvailable(), R.string.pref_mute_key_dictates_key)
    hideIf(!MuteKey.isAvailable(), R.string.pref_mute_key_press_key)

    // SoundAndVibrationFragment.
    hideIf(Build.VERSION.SDK_INT < Build.VERSION_CODES.S, R.string.pref_speakerphone_away_from_ear_key)
    hideIf(Build.VERSION.SDK_INT < Build.VERSION_CODES.Q, CapturePolicy.PREF_KEEP_OFF_CASTS)
    hideIf(
      Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU || !ShizukuShell.isAvailable(context),
      R.string.pref_reset_accessibility_audio_key,
    )
    val vibrator = context.getSystemService(Vibrator::class.java)
    hideIf(
      vibrator == null || !vibrator.hasVibrator() || !vibrator.hasAmplitudeControl(),
      R.string.pref_vibration_strength_key,
    )
    hideIf(HapticPatternParser.availableTypes(vibrator).size < 2, R.string.pref_vibration_type_key)

    // AutomaticDescriptionsFragment.
    hideIf(!LiveRecognition.isSupported(context), "pref_live_recognition_screen")
    hideIf(!ImageCaptioner.supportsIconDetection(context), R.string.pref_icon_detection_key)
    hideIf(!ImageCaptioner.supportsImageDescription(context), R.string.pref_image_description_key)

    // SelectorMenuFragment.
    hideIf(
      !LiveRecognition.isSupported(context) || !FeatureSupport.doesServiceHandleDoubleTap(),
      R.string.pref_selector_live_recognition_key,
    )
    val noAiActions = !FeatureSupport.doesServiceHandleDoubleTap() || AiActions.all(context).isEmpty()
    hideIf(noAiActions, R.string.pref_selector_ai_actions_key)
    hideIf(noAiActions, R.string.pref_ai_actions_included_key)
    hideIf(!FeatureSupport.doesServiceHandleDoubleTap(), R.string.pref_selector_text_entities_key)
    hideIf(!FeatureSupport.doesServiceHandleDoubleTap(), R.string.pref_selector_clipboard_history_key)
    hideIf(
      !FeatureSupport.doesServiceHandleDoubleTap() || wear || tv,
      R.string.pref_selector_word_suggestions_key,
    )

    // ContextMenuFragment.
    hideIf(
      !ImageCaptioner.supportsImageCaption(context),
      R.string.pref_show_context_menu_summarize_view_setting_key,
    )
    hideIf(
      !ImageCaptioner.supportsImageCaption(context),
      R.string.pref_show_context_menu_image_caption_setting_key,
    )
    hideIf(
      !FeatureFlagReader.enableShowKeyboardShortcutsDialog(context),
      R.string.pref_show_context_menu_show_keyboard_shortcuts_setting_key,
    )
    val proCommands = SandflyAi.features?.commands(context).orEmpty()
    hideIf(
      SandflyAi.COMMAND_RECOGNIZE_SCREEN !in proCommands,
      R.string.pref_show_context_menu_recognize_screen_setting_key,
    )
    hideIf(
      SandflyAi.COMMAND_SCREEN_RECOGNITION_IN_APP !in proCommands,
      R.string.pref_show_context_menu_screen_recognition_app_setting_key,
    )
    hideIf(
      SandflyAi.COMMAND_SCREEN_RECOGNITION_REPLACE !in proCommands,
      R.string.pref_show_context_menu_screen_recognition_replace_setting_key,
    )
    hideIf(
      SandflyAi.COMMAND_EXPLORE_SCREEN !in proCommands,
      R.string.pref_show_context_menu_explore_screen_setting_key,
    )
    hideIf(
      SandflyAi.COMMAND_EXPLORE_IMAGE !in proCommands,
      R.string.pref_show_context_menu_explore_image_setting_key,
    )
    hideIf(
      SandflyAi.COMMAND_REMOTE_CONTROL_SETTINGS !in proCommands,
      R.string.pref_show_context_menu_remote_control_setting_key,
    )

    // DeveloperPrefFragment. The version is shown there, or as the screen's subtitle.
    hideIf(true, R.string.pref_developer_version_code_key)
    hideIf(!FeatureSupport.supportGestureDetection(), R.string.pref_talkback_gesture_detection_key)
    hideIf(!ArtProfileCompile.isAvailable(context), R.string.pref_compile_art_profile_key)
    hideIf(
      !(FeatureSupport.supportMultipleGestureSet() && FeatureFlagReader.useMultipleGestureSet(context)),
      R.string.pref_multiple_gesture_set_key,
    )

    // SandFlyGestureShortcutPreferenceFragment.
    hideIf(
      !GestureShortcutMapping.isGestureSetEnabled(
        context,
        prefs,
        R.string.pref_multiple_gesture_set_key,
        R.bool.pref_multiple_gesture_set_default,
      ),
      R.string.pref_gesture_set_key,
    )
    hideIf(!wear, R.string.pref_reserve_vibration_watch_gestures_key)
    hideIf(!FeatureSupport.isMultiFingerGestureSupported(), GestureLayout.TWO_FINGER_SWIPES_KEY)
    hideIf(!AndroidGestureNavigation.isSupported(), R.string.pref_android_gesture_navigation_key)
    return keys
  }
}
