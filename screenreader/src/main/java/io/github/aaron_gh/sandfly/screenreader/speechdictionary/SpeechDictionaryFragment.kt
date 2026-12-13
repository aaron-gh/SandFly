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

import androidx.annotation.StringRes
import androidx.preference.PreferenceCategory
import androidx.preference.PreferenceGroup
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.backup.ItemFileLauncher
import io.github.aaron_gh.sandfly.screenreader.backup.ItemFiles
import io.github.aaron_gh.sandfly.screenreader.macros.Macros
import io.github.aaron_gh.sandfly.screenreader.notifications.NotificationCodeFragment
import io.github.aaron_gh.sandfly.screenreader.notifications.Replacement
import io.github.aaron_gh.sandfly.screenreader.notifications.RowAction
import io.github.aaron_gh.sandfly.screenreader.notifications.TextMatch
import io.github.aaron_gh.sandfly.utils.output.FailoverTextToSpeech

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
 * With [plainText], an entry has no Whole words or Regular expression option. When some entries
 * are for one app, the entries for all apps are listed first, then those of each app under its
 * name.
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

  protected abstract fun read(): List<DictionaryEntry>

  protected abstract fun write(entries: List<DictionaryEntry>)

  // The entries and their editors are read as written.
  override fun onStart() {
    super.onStart()
    SpeechDictionary.setDictionaryScreenShown(true)
  }

  override fun onStop() {
    SpeechDictionary.setDictionaryScreenShown(false)
    super.onStop()
  }

  override fun build(screen: PreferenceGroup) {
    val entries = read()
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
    // Each engine's name is looked up once.
    val engineNames = HashMap<String, String>()
    val byApp = entries.withIndex().groupBy { it.value.app }
    if (byApp.keys.all { it.isEmpty() }) {
      entries.forEachIndexed { index, entry -> addEntry(screen, entries, index, entry, engineNames) }
      return
    }
    val allApps = byApp[""].orEmpty()
    val apps =
      byApp.filterKeys { it.isNotEmpty() }.values.sortedWith(
        compareBy(String.CASE_INSENSITIVE_ORDER) { group -> appTitle(group.first().value) }
      )
    for (group in listOf(allApps) + apps) {
      if (group.isEmpty()) continue
      val first = group.first().value
      val category =
        PreferenceCategory(screen.context).also {
          it.title = if (first.app.isEmpty()) getString(R.string.speech_dictionary_all_apps) else appTitle(first)
          it.isIconSpaceReserved = false
          screen.addPreference(it)
        }
      for ((index, entry) in group) addEntry(category, entries, index, entry, engineNames)
    }
  }

  /** The name an entry's app is listed under. */
  private fun appTitle(entry: DictionaryEntry): String = entry.appName.ifEmpty { entry.app }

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

  private fun edit(entries: List<DictionaryEntry>, index: Int) {
    val current = entries.getOrNull(index)
    val engineChoice = if (engines) engineChoice(current?.engine.orEmpty()) else null
    val allApps = getString(R.string.speech_dictionary_all_apps)
    var app = current?.app.orEmpty()
    var appName = current?.appName.orEmpty()
    val appPick =
      DialogPick(getString(R.string.macro_app), if (current == null || app.isEmpty()) allApps else appTitle(current)) { set ->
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
      save(
        if (current == null) entries + DictionaryEntry(replacement, app, appName, engine)
        else entries.replace(index, current.copy(replacement = replacement, app = app, appName = appName, engine = engine))
      )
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
    return DialogChoice(getString(R.string.title_pref_tts_engine), names, packages.indexOf(current)) to packages
  }

  private fun save(entries: List<DictionaryEntry>) {
    write(entries)
    rebuild()
  }

  private fun <T> List<T>.replace(index: Int, item: T): List<T> =
    mapIndexed { i, old -> if (i == index) item else old }
}
