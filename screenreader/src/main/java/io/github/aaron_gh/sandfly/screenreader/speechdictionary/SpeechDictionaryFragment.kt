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

package io.github.aaron_gh.sandfly.screenreader.speechdictionary

import android.content.res.Resources
import androidx.annotation.StringRes
import androidx.preference.Preference
import androidx.preference.PreferenceGroup
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.backup.ItemFileLauncher
import io.github.aaron_gh.sandfly.screenreader.backup.ItemFiles
import io.github.aaron_gh.sandfly.screenreader.macros.Macros
import io.github.aaron_gh.sandfly.screenreader.notifications.NotificationCodeFragment
import io.github.aaron_gh.sandfly.screenreader.notifications.Replacement
import io.github.aaron_gh.sandfly.screenreader.notifications.RowAction
import io.github.aaron_gh.sandfly.screenreader.notifications.TextMatch
import io.github.aaron_gh.sandfly.screenreader.preference.base.focusAfterLayout
import io.github.aaron_gh.sandfly.utils.output.FailoverTextToSpeech
import java.util.Locale

/** Speech > Speech dictionary: the entries, each with the app and the speech engine it is used with. */
class SpeechDictionaryFragment :
  DictionaryFragment(
    R.string.title_pref_speech_dictionary,
    R.string.speech_dictionary_not_said,
    ItemFiles.Kind.SPEECH_DICTIONARY,
    engines = true,
  ) {
  override fun read(): List<DictionaryEntry> = SpeechDictionary.read(prefs)

  override fun write(entries: List<DictionaryEntry>) = SpeechDictionary.write(prefs, entries)

  /**
   * Ignore Arabic diacritics and letter forms, shown when the app or the device is in Arabic, when
   * an entry has Arabic text, or while it is on.
   */
  override fun addOptions(screen: PreferenceGroup, entries: List<DictionaryEntry>) {
    val context = requireContext()
    val key = getString(R.string.pref_speech_dictionary_arabic_forms_key)
    val on = SpeechDictionary.ignoresArabicForms(context, prefs)
    val arabic =
      on ||
        isArabic(context.resources.configuration.locales[0]) ||
        isArabic(Resources.getSystem().configuration.locales[0]) ||
        entries.any { ArabicMatching.hasArabic(it.replacement.find) }
    if (!arabic) return
    screen.switch(getString(R.string.title_pref_speech_dictionary_arabic_forms), on) {
      prefs.edit().putBoolean(key, it).apply()
    }.also {
      it.key = key
      it.summary = getString(R.string.summary_pref_speech_dictionary_arabic_forms)
    }
  }

  private fun isArabic(locale: Locale?): Boolean = locale?.language == "ar"
}

/** Braille > Braille dictionary: the entries, each with the app it is used in. */
class BrailleDictionaryFragment :
  DictionaryFragment(
    R.string.title_pref_braille_dictionary,
    R.string.braille_dictionary_not_shown,
    ItemFiles.Kind.BRAILLE_DICTIONARY,
  ) {
  override fun read(): List<DictionaryEntry> = BrailleDictionary.read(prefs)

  override fun write(entries: List<DictionaryEntry>) = BrailleDictionary.write(prefs, entries)
}

/** Symbol dictionary: the entries, each with the app it is used in. */
class SymbolDictionaryFragment :
  DictionaryFragment(
    R.string.title_pref_symbol_dictionary,
    R.string.symbol_dictionary_removed,
    ItemFiles.Kind.SYMBOL_DICTIONARY,
    findHint = R.string.symbol_dictionary_find,
    replaceHint = R.string.symbol_dictionary_replace_with,
    plainText = true,
    maxEntries = SymbolDictionary.MAX_ENTRIES,
  ) {
  override fun read(): List<DictionaryEntry> = SymbolDictionary.read(prefs)

  override fun write(entries: List<DictionaryEntry>) = SymbolDictionary.write(prefs, entries)
}

/**
 * A dictionary's entries, each with the app it is used in, and with [engines], the speech engine.
 * With [plainText], an entry has no Whole words or Regular expression option.
 *
 * The dictionary's screen lists All apps, then each app that has entries, by name, with the number
 * of entries. Each opens the same screen with [ARG_APP], which lists the entries of that app only.
 */
abstract class DictionaryFragment(
  @StringRes private val titleRes: Int,
  @StringRes private val removedText: Int,
  private val kind: ItemFiles.Kind,
  @StringRes private val findHint: Int = R.string.notification_replace_find,
  @StringRes private val replaceHint: Int = R.string.notification_replace_with,
  private val plainText: Boolean = false,
  private val maxEntries: Int = Int.MAX_VALUE,
  private val engines: Boolean = false,
) : NotificationCodeFragment(titleRes) {

  private val files = ItemFileLauncher(this) { rebuild() }

  /** The app whose entries this screen lists, empty for All apps, or null on the dictionary's screen. */
  private val app: String? by lazy { arguments?.getString(ARG_APP) }

  /** The key of the app row whose screen was opened last, focused when this screen shows again. */
  private var openedRow: String? = null

  protected abstract fun read(): List<DictionaryEntry>

  protected abstract fun write(entries: List<DictionaryEntry>)

  /** Adds the dictionary's own settings to its screen, which lists [entries]. */
  protected open fun addOptions(screen: PreferenceGroup, entries: List<DictionaryEntry>) {}

  // The entries and their editors are read as written.
  override fun onStart() {
    super.onStart()
    SpeechDictionary.setDictionaryScreenShown(true)
  }

  override fun onStop() {
    SpeechDictionary.setDictionaryScreenShown(false)
    super.onStop()
  }

  override fun getTitle(): CharSequence =
    when (val app = app) {
      null -> super.getTitle()
      "" -> getString(R.string.speech_dictionary_all_apps)
      else -> arguments?.getString(ARG_APP_NAME).orEmpty().ifEmpty { app }
    }

  override fun onResume() {
    super.onResume()
    // Back from an app's entries, focus goes to the row of the app, if it still has entries.
    val key = openedRow ?: return
    openedRow = null
    val row = findPreference<Preference>(key) ?: return
    listView?.let { focusAfterLayout(it, row, null) }
  }

  override fun build(screen: PreferenceGroup) {
    val entries = read()
    val app = app
    if (app != null) {
      buildApp(screen, entries, app)
      return
    }
    if (entries.size < maxEntries) {
      screen.action(getString(R.string.notification_add_replacement)) { edit(entries, -1) }
    }
    if (ItemFileLauncher.isAvailable) {
      screen.action(getString(R.string.item_file_import)) { files.importFile() }
      if (entries.isNotEmpty()) {
        screen.action(getString(R.string.item_file_export)) {
          files.export(getString(titleRes)) { ItemFiles.exportDictionary(it, kind) }
        }
      }
    }
    addOptions(screen, entries)
    val byApp = entries.groupBy { it.app }
    val apps =
      byApp.filterKeys { it.isNotEmpty() }.map { (app, group) -> Triple(app, appTitle(group), group.size) }
        .sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.second })
    val allApps = getString(R.string.speech_dictionary_all_apps)
    for ((app, name, count) in listOf(Triple("", allApps, byApp[""].orEmpty().size)) + apps) {
      val key = "$APP_ROW$app"
      val summary = resources.getQuantityString(R.plurals.speech_dictionary_entry_count, count, count)
      // Accessibility actions only; a tap opens the entries.
      val actions = buildList {
        if (count > 0) {
          add(RowAction(getString(R.string.confirm_delete)) { deleteApp(app, name, count) })
          if (ItemFileLauncher.isAvailable) {
            add(RowAction(getString(R.string.item_file_export)) {
              files.export("${getString(titleRes)} - $name") { ItemFiles.exportDictionary(it, kind, app) }
            })
          }
        }
        if (app.isEmpty() && ItemFileLauncher.isAvailable) {
          add(RowAction(getString(R.string.item_file_import)) { files.importFile() })
        }
      }
      screen.link(name, summary, javaClass, actions) {
        putString(ARG_APP, app)
        if (app.isNotEmpty()) putString(ARG_APP_NAME, name)
      }.also {
        it.key = key
        // The row is noted before the app's screen opens, so that Back focuses it again.
        it.setOnPreferenceClickListener {
          openedRow = key
          false
        }
      }
    }
  }

  /**
   * Deletes the [count] entries of [app], empty for All apps, named [name], after asking. Focus goes
   * to the row of All apps again, or for an app, to the row after it, or before it for the last.
   */
  private fun deleteApp(app: String, name: String, count: Int) {
    val message = resources.getQuantityString(R.plurals.speech_dictionary_delete_entries, count, count, name)
    confirm(message, R.string.confirm_delete) {
      if (!isAdded) return@confirm
      val screen = preferenceScreen
      val rows =
        (0 until screen.preferenceCount).map { screen.getPreference(it) }.filter { it.key?.startsWith(APP_ROW) == true }
      val index = rows.indexOfFirst { it.key == "$APP_ROW$app" }
      val next = if (app.isEmpty()) rows.getOrNull(index) else rows.getOrNull(index + 1) ?: rows.getOrNull(index - 1)
      save(read().filter { it.app != app })
      // The rows that stay are the same rows, updated in place.
      val list = listView
      if (next != null && list != null) focusAfterLayout(list, next, null)
    }
  }

  /** Builds the screen of the entries of [app], empty for All apps. */
  private fun buildApp(screen: PreferenceGroup, entries: List<DictionaryEntry>, app: String) {
    if (entries.size < maxEntries) {
      screen.action(getString(R.string.notification_add_replacement)) {
        edit(entries, -1, app, arguments?.getString(ARG_APP_NAME).orEmpty())
      }
    }
    // Each engine's name is looked up once.
    val engineNames = HashMap<String, String>()
    entries.forEachIndexed { index, entry ->
      if (entry.app == app) addEntry(screen, entries, index, entry, engineNames)
    }
  }

  /** The name the app of [group], entries of one app, is listed under. */
  private fun appTitle(group: List<DictionaryEntry>): String =
    group.firstNotNullOfOrNull { it.appName.ifEmpty { null } } ?: group.first().app

  /** Adds the row of [entry], the one at [index] in [entries], to [group]. */
  private fun addEntry(
    group: PreferenceGroup,
    entries: List<DictionaryEntry>,
    index: Int,
    entry: DictionaryEntry,
    engineNames: HashMap<String, String>,
  ) {
    val title = describe(entry.replacement)
    val summary =
      listOfNotNull(
          entry.engine.takeIf { engines && it.isNotEmpty() }?.let { engine ->
            engineNames.getOrPut(engine) { FailoverTextToSpeech.getEngineDisplayName(requireContext(), engine) }
          },
          getString(R.string.notification_regex).takeIf { entry.replacement.regex },
        )
        .joinToString(", ")
        .ifEmpty { null }
    // The same actions are offered on a tap and as the row's accessibility actions.
    val actions =
      listOf(
        RowAction(getString(R.string.notification_edit)) { edit(entries, index) },
        RowAction(getString(R.string.notification_choose_app)) {
          chooseApp { app, name -> save(entries.replace(index, entry.copy(app = app, appName = name))) }
        },
        RowAction(getString(R.string.notification_remove)) {
          save(entries.filterIndexed { i, _ -> i != index })
        },
      )
    group.action(title, summary, actions) {
      choose(title, actions.map { it.label }) { actions[it].run() }
    }
  }

  private fun describe(replacement: Replacement): String =
    when {
      replacement.replace.isEmpty() -> getString(removedText, replacement.find)
      else ->
        getString(
          R.string.notification_replacement_item,
          replacement.find,
          if (replacement.replace.isBlank()) getString(R.string.granular_editing_space) else replacement.replace,
        )
    }

  /**
   * Opens the dialog of the entry at [index] in [entries], or with -1, of a new entry for [newApp],
   * empty for all apps, named [newAppName].
   */
  private fun edit(entries: List<DictionaryEntry>, index: Int, newApp: String = "", newAppName: String = "") {
    val current = entries.getOrNull(index)
    val engineChoice = if (engines) engineChoice(current?.engine.orEmpty()) else null
    val allApps = getString(R.string.speech_dictionary_all_apps)
    var app = current?.app ?: newApp
    var appName = current?.appName ?: newAppName
    val appPick =
      DialogPick(getString(R.string.macro_app), if (app.isEmpty()) allApps else appName.ifEmpty { app }) { set ->
        chooseApp { chosen, name ->
          app = chosen
          appName = name
          set(if (chosen.isEmpty()) allApps else name.ifEmpty { chosen })
        }
      }
    askText(
      getString(if (current == null) R.string.notification_add_replacement else R.string.notification_edit),
      current?.replacement?.find.orEmpty(),
      hint = getString(findHint),
      secondHint = getString(replaceHint),
      secondText = current?.replacement?.replace.orEmpty(),
      checkLabels =
        if (plainText) emptyList()
        else listOf(getString(R.string.notification_whole_words), getString(R.string.notification_regex)),
      checked =
        if (plainText) emptyList()
        else listOf(current?.replacement?.wholeWord ?: true, current?.replacement?.regex == true),
      pick = appPick,
      choice = engineChoice?.first,
    ) { find, replace, checks ->
      if (find.isEmpty()) return@askText getString(R.string.notification_enter_text)
      if (!plainText && checks[1] && !TextMatch.isValidRegex(find)) {
        return@askText getString(R.string.notification_invalid_regex)
      }
      // Speech waits for each expression, so one that can take very long is refused, as in macros
      // and imported files.
      if (!plainText && checks[1] && Macros.compilePattern(find) == null) {
        return@askText getString(R.string.macro_invalid_regex)
      }
      val replacement =
        if (plainText) Replacement(find, replace, regex = false, wholeWord = false)
        else Replacement(find, replace, regex = checks[1], wholeWord = checks[0])
      val engine = engineChoice?.let { (choice, packages) -> packages[choice.selected] }.orEmpty()
      val entry =
        current?.copy(replacement = replacement, app = app, appName = appName, engine = engine)
          ?: DictionaryEntry(replacement, app, appName, engine)
      if (SpeechDictionary.hasDuplicate(entries, index, entry)) {
        return@askText getString(R.string.speech_dictionary_entry_exists)
      }
      save(if (current == null) entries + entry else entries.replace(index, entry))
      null
    }
  }

  /** Asks for the app an entry is used in, with All apps first, and calls [then] with it. */
  private fun chooseApp(then: (String, String) -> Unit) =
    chooseApp(getString(R.string.speech_dictionary_all_apps), then)

  /**
   * The choice of the speech engine an entry is used with, All engines first, with [current]
   * chosen, and the package name of each choice, empty for all engines. An engine that is no longer
   * installed stays listed while it is chosen.
   */
  private fun engineChoice(current: String): Pair<DialogChoice, List<String>> {
    val context = requireContext()
    val installed = FailoverTextToSpeech.getInstalledTtsEngines(context.packageManager).distinct()
    val packages =
      listOf("") + installed + listOfNotNull(current.takeIf { it.isNotEmpty() && it !in installed })
    val names =
      packages.map { engine ->
        if (engine.isEmpty()) getString(R.string.speech_dictionary_all_engines)
        else FailoverTextToSpeech.getEngineDisplayName(context, engine)
      }
    return DialogChoice(
      getString(R.string.title_pref_tts_engine),
      names,
      packages.indexOf(current),
      labelInValue = true,
    ) to packages
  }

  private fun save(entries: List<DictionaryEntry>) {
    write(entries)
    rebuild()
  }

  private fun <T> List<T>.replace(index: Int, item: T): List<T> =
    mapIndexed { i, old -> if (i == index) item else old }

  companion object {
    /** The argument naming the app whose entries a screen lists, empty for All apps. */
    const val ARG_APP = "dictionary_app"

    /** The argument with the name of the app whose entries a screen lists. */
    const val ARG_APP_NAME = "dictionary_app_name"

    /** The start of the key of an app's row on the dictionary's screen. */
    private const val APP_ROW = "app_row:"
  }
}
