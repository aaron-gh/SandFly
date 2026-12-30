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

import android.content.Context
import android.content.SharedPreferences
import android.text.SpannableStringBuilder
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.notifications.Replacement
import io.github.aaron_gh.sandfly.utils.output.SpeechCleanupUtils
import io.github.aaron_gh.sandfly.utils.output.SpeechControllerImpl
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.regex.Matcher
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

/**
 * A [Replacement] in the speech dictionary, used in every app, or only in [app], and with every
 * speech engine, or only with [engine], a speech engine's package name.
 */
data class DictionaryEntry(
  val replacement: Replacement,
  val app: String = "",
  val appName: String = "",
  val engine: String = "",
) {
  fun toJson(): JSONObject =
    replacement.toJson().put("app", app).put("appName", appName).also {
      if (engine.isNotEmpty()) it.put("engine", engine)
    }

  companion object {
    fun fromJson(json: JSONObject) =
      DictionaryEntry(
        Replacement.fromJson(json),
        json.optString("app"),
        json.optString("appName"),
        json.optString("engine"),
      )
  }
}

/**
 * Settings > Speech > Speech dictionary: text that all speech says differently, such as a word as
 * another word, or a symbol as a space. Entries apply in order, each to the text the one before it
 * left, and those of one app only while that app's window is the last one shown. SandFly's
 * dictionary screens are left as they are, so that the entries are read as written.
 *
 * The replaced text keeps the spans of the text around it, such as its language.
 *
 * An entry for one speech engine is used only when that engine says the text, and then in place of
 * the entries for all engines that find the same text. Entries for all engines apply to the whole
 * text before it is spoken; those for one engine, and those for all engines that one replaces,
 * apply later, to each part of the text as the engine that says it gets it.
 */
object SpeechDictionary {

  const val KEY = "pref_speech_dictionary"

  // Longer speech, such as a whole page being read, is not searched with regular expressions, so
  // that one that takes long on it can't hold up speech.
  private const val MAX_REGEX_SUBJECT = 5000

  private const val MAX_ARABIC_REPLACEMENTS = 2000

  @Volatile private var entries: List<DictionaryEntry> = emptyList()

  // Ignore Arabic diacritics and letter forms.
  @Volatile private var ignoreArabicForms: Boolean = false

  // The package of the window shown last.
  @Volatile private var app: String = ""

  private var ownPackage: String = ""

  // How many of SandFly's dictionary screens are started. One screen's onStop can come after the
  // next one's onStart.
  private var dictionaryScreens = 0

  // Whether a dictionary screen is started, where SandFly's own windows are left as they are.
  @Volatile private var dictionaryScreenShown: Boolean = false

  /**
   * Sets whether one of the speech, symbol or braille dictionary screens is shown: true from the
   * screen's onStart, false from its onStop. While one is, entries don't apply in SandFly's own
   * windows, which include the screen's entry editors. Called on the main thread.
   */
  @JvmStatic
  fun setDictionaryScreenShown(shown: Boolean) {
    dictionaryScreens = if (shown) dictionaryScreens + 1 else maxOf(0, dictionaryScreens - 1)
    val now = dictionaryScreens > 0
    if (dictionaryScreenShown != now) replacedCharacters.clear()
    dictionaryScreenShown = now
  }

  /**
   * Whether entries apply to text in [app]: in every app, and in SandFly's own windows unless a
   * dictionary screen is shown.
   */
  internal fun appliesIn(app: String, ownPackage: String, dictionaryScreenShown: Boolean): Boolean =
    app != ownPackage || !dictionaryScreenShown

  /**
   * Reads the entries from [prefs], and applies them to speech while there are any and Use speech
   * dictionary is on.
   */
  @JvmStatic
  fun load(context: Context, prefs: SharedPreferences) {
    ownPackage = context.packageName
    entries = if (isOn(context, prefs)) read(prefs) else emptyList()
    ignoreArabicForms = ignoresArabicForms(context, prefs)
    arabicReplacements.clear()
    replacedCharacters.clear()
    val empty = entries.isEmpty() && SymbolDictionary.isEmpty
    SpeechControllerImpl.setDictionaryFilter(
      if (empty) null else SpeechControllerImpl.SpeechFilter(::apply)
    )
    SpeechControllerImpl.setEngineDictionaryFilter(
      if (entries.none { it.engine.isNotEmpty() }) null
      else SpeechControllerImpl.EngineSpeechFilter(::applyForEngine)
    )
    SpeechCleanupUtils.setCharacterReplacement(
      if (SymbolDictionary.isEmpty) null else SpeechCleanupUtils.CharacterReplacement(::replacement)
    )
  }

  @JvmStatic
  fun read(prefs: SharedPreferences): List<DictionaryEntry> = fromJson(prefs.getString(KEY, null))

  /** Returns whether Use speech dictionary is on. */
  @JvmStatic
  fun isOn(context: Context, prefs: SharedPreferences): Boolean =
    prefs.getBoolean(
      context.getString(R.string.pref_speech_dictionary_on_key),
      context.resources.getBoolean(R.bool.pref_speech_dictionary_on_default),
    )

  /**
   * Turns Use speech dictionary off, or on again, for the Turn speech dictionary on or off command,
   * and applies it to speech at once. Returns whether it is now on.
   */
  @JvmStatic
  fun toggle(context: Context, prefs: SharedPreferences): Boolean {
    val on = !isOn(context, prefs)
    prefs.edit().putBoolean(context.getString(R.string.pref_speech_dictionary_on_key), on).apply()
    load(context, prefs)
    return on
  }

  /** Returns whether Ignore Arabic diacritics and letter forms is on. */
  @JvmStatic
  fun ignoresArabicForms(context: Context, prefs: SharedPreferences): Boolean =
    prefs.getBoolean(
      context.getString(R.string.pref_speech_dictionary_arabic_forms_key),
      context.resources.getBoolean(R.bool.pref_speech_dictionary_arabic_forms_default),
    )

  fun write(prefs: SharedPreferences, list: List<DictionaryEntry>) {
    prefs.edit().putString(KEY, toJson(list)).apply()
  }

  /** Notes the app whose window is shown, for the entries of one app. */
  @JvmStatic
  fun onWindowShown(packageName: CharSequence?) {
    val shown = packageName?.toString().orEmpty()
    if (shown != app) replacedCharacters.clear()
    app = shown
  }

  // The symbol dictionary's text for each character asked about in the app shown last, or "" for
  // none. At most one entry for each character that has a spoken name.
  private val replacedCharacters = ConcurrentHashMap<Char, String>()

  /**
   * The text the symbol dictionary says [key] as, in place of its name, where SandFly names it, such
   * as when moving by character or deleting it; or null if it keeps its name. Symbol entries
   * replace a character wherever it is; a speech dictionary entry may match the character only on
   * its own, so its name stays. An entry that removes a character from speech leaves its name for
   * when it is on its own.
   */
  @JvmStatic
  fun replacement(key: Char): String? =
    replacedCharacters
      .getOrPut(key) {
        val app = app
        if (!appliesIn(app, ownPackage, dictionaryScreenShown)) ""
        else SymbolDictionary.apply(key.toString(), app)?.toString()?.takeIf { it.isNotBlank() }.orEmpty()
      }
      .ifEmpty { null }

  /**
   * Returns [text] with the entries for all engines applied, or null when none changed it. Those
   * that an entry for one engine replaces are left for [applyForEngine].
   */
  @JvmStatic
  fun apply(text: CharSequence): CharSequence? =
    applyInCurrentApp(text, entries, forSpeech = true, ignoreArabicForms = ignoreArabicForms)

  /**
   * Returns [text], about to be said by speech engine [engine], with the entries for that engine
   * applied, and the entries for all engines that entries for other engines replace; or null when
   * none changed it.
   */
  @JvmStatic
  fun applyForEngine(text: CharSequence, engine: String): CharSequence? {
    val app = app
    if (!appliesIn(app, ownPackage, dictionaryScreenShown)) return null
    return apply(text, entries, app, engine, ignoreArabicForms)
  }

  /**
   * Returns [text] with [entries], such as the braille dictionary's, and then the symbol dictionary
   * applied for the app shown last, or null when none changed it. Text in SandFly's own windows is
   * left as it is while a dictionary screen is shown. With [ignoreArabicForms], entries match Arabic
   * text as [ArabicMatching] normalizes it.
   */
  fun applyInCurrentApp(
    text: CharSequence,
    entries: List<DictionaryEntry>,
    forSpeech: Boolean = false,
    ignoreArabicForms: Boolean = false,
  ): CharSequence? {
    val app = app
    if (!appliesIn(app, ownPackage, dictionaryScreenShown)) return null
    val changed = apply(text, entries, app, ignoreArabicForms = ignoreArabicForms)
    return SymbolDictionary.apply(changed ?: text, app, forSpeech) ?: changed
  }

  /**
   * Returns [text] with [entries] applied in [app], or null when none changed it.
   *
   * With [engine] null, the text isn't with an engine yet: the entries for all engines apply,
   * except those that an entry for some engine replaces. With an [engine], the text is about to be
   * said by it: its own entries apply, and those for all engines that an entry for another engine
   * replaced, unless one of its own replaces them too.
   *
   * With [ignoreArabicForms], an entry without Regular expression whose text has Arabic letters
   * matches the text with diacritics and tatweel left out and the alef and ya forms as one letter.
   * Text outside each match stays as it was; a match includes the removed characters right after
   * it, such as the diacritics of its last letter.
   */
  internal fun apply(
    text: CharSequence,
    entries: List<DictionaryEntry>,
    app: String,
    engine: String? = null,
    ignoreArabicForms: Boolean = false,
  ): CharSequence? {
    fun key(entry: DictionaryEntry) = findKey(entry, ignoreArabicForms)
    val inApp = entries.filter { it.app.isEmpty() || it.app == app }
    // What the entries for one engine find, so that the entries for all engines that find the
    // same are replaced. Most dictionaries have none.
    val forSomeEngine: Set<String> =
      if (inApp.none { it.engine.isNotEmpty() }) emptySet()
      else inApp.filter { it.engine.isNotEmpty() }.mapTo(HashSet()) { key(it) }
    if (engine != null && forSomeEngine.isEmpty()) return null
    val forThisEngine: Set<String> =
      if (engine == null) emptySet()
      else inApp.filter { it.engine == engine }.mapTo(HashSet()) { key(it) }
    var builder: SpannableStringBuilder? = null
    // The text normalized for Arabic matching, for as long as no entry changes it.
    var normalized: ArabicMatching.Normalized? = null
    for (entry in inApp) {
      val used =
        if (engine == null) {
          entry.engine.isEmpty() && (forSomeEngine.isEmpty() || key(entry) !in forSomeEngine)
        } else if (entry.engine.isEmpty()) {
          key(entry) in forSomeEngine && key(entry) !in forThisEngine
        } else {
          entry.engine == engine
        }
      if (!used) continue
      val replacement = entry.replacement
      if (replacement.find.isEmpty()) continue
      val current = builder ?: text
      if (replacement.regex && current.length > MAX_REGEX_SUBJECT) continue
      val arabic = if (ignoreArabicForms && !replacement.regex) arabicReplacement(replacement) else null
      val changes =
        if (arabic != null) {
          val subject = normalized ?: ArabicMatching.normalize(current.toString()).also { normalized = it }
          matches(subject.text, arabic).map {
            Change(subject.originalStart(it.start), subject.originalEnd(it.end), it.text)
          }
        } else {
          matches(current.toString(), replacement)
        }
      if (changes.isEmpty()) continue
      normalized = null
      val target = builder ?: SpannableStringBuilder(text).also { builder = it }
      // From the end, so that earlier positions stay where they were.
      for (change in changes.asReversed()) {
        target.replace(change.start, change.end, change.text)
      }
    }
    return builder
  }

  /**
   * Whether [entries] has an entry, other than the one at [index], that finds what [entry] finds in
   * the same app and with the same speech engine. Of two such entries, only the first changes text.
   */
  internal fun hasDuplicate(entries: List<DictionaryEntry>, index: Int, entry: DictionaryEntry): Boolean {
    val key = findKey(entry)
    return entries.withIndex().any { (i, other) ->
      i != index && other.app == entry.app && other.engine == entry.engine && findKey(other) == key
    }
  }

  /**
   * What [entry] finds: its regular expression as written, or its text in any case, as text is
   * found in any case.
   */
  private fun findKey(entry: DictionaryEntry, ignoreArabicForms: Boolean = false): String {
    val replacement = entry.replacement
    if (replacement.regex) return "regex:" + replacement.find
    val text = replacement.find.lowercase(Locale.ROOT)
    return "text:" + if (ignoreArabicForms) ArabicMatching.normalized(text).ifEmpty { text } else text
  }

  // Each entry's text normalized for Arabic matching, so that its expression is made once.
  private val arabicReplacements = ConcurrentHashMap<Replacement, ArabicReplacement>()

  /** An entry with its text normalized, or null when its text has no Arabic letter to normalize. */
  private class ArabicReplacement(val replacement: Replacement?)

  /**
   * [replacement], an entry without Regular expression, with its text normalized, or null when its
   * text has no Arabic letter to normalize.
   */
  private fun arabicReplacement(replacement: Replacement): Replacement? {
    arabicReplacements[replacement]?.let { return it.replacement }
    // The map is cleared when the dictionary is loaded; this keeps other lists from growing it.
    if (arabicReplacements.size >= MAX_ARABIC_REPLACEMENTS) arabicReplacements.clear()
    val normalized = ArabicMatching.normalized(replacement.find)
    // Text of diacritics or tatweel only is found as written.
    val made = if (ArabicMatching.hasArabic(normalized)) replacement.copy(find = normalized) else null
    arabicReplacements[replacement] = ArabicReplacement(made)
    return made
  }

  private class Change(val start: Int, val end: Int, val text: String)

  /** Where [replacement] matches [subject], and the text that each match is said as. */
  private fun matches(subject: String, replacement: Replacement): List<Change> {
    val pattern = replacement.pattern ?: return emptyList()
    val with = if (replacement.regex) replacement.replace else Matcher.quoteReplacement(replacement.replace)
    val matcher = pattern.toPattern().matcher(subject)
    val changes = ArrayList<Change>()
    var appended = 0
    try {
      while (matcher.find()) {
        // appendReplacement adds the text since the last match, then this match's replacement,
        // with any groups it names filled in.
        val buffer = StringBuffer()
        matcher.appendReplacement(buffer, with)
        changes += Change(matcher.start(), matcher.end(), buffer.substring(matcher.start() - appended))
        appended = matcher.end()
      }
    } catch (e: RuntimeException) {
      // A replacement that names a group the expression doesn't have.
      return emptyList()
    }
    return changes
  }

  fun fromJson(json: String?): List<DictionaryEntry> {
    if (json.isNullOrEmpty()) return emptyList()
    return try {
      val array = JSONArray(json)
      (0 until array.length()).mapNotNull { array.optJSONObject(it)?.let(DictionaryEntry::fromJson) }
    } catch (e: JSONException) {
      emptyList()
    }
  }

  fun toJson(list: List<DictionaryEntry>): String =
    JSONArray().also { array -> list.forEach { array.put(it.toJson()) } }.toString()
}
