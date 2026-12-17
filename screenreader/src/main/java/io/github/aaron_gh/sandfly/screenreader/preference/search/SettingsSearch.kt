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

import android.content.Intent
import android.os.Bundle
import android.view.KeyEvent
import android.view.View
import android.view.accessibility.AccessibilityNodeInfo
import android.view.inputmethod.EditorInfo
import androidx.annotation.VisibleForTesting
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.preference.Preference
import androidx.preference.PreferenceFragmentCompat
import androidx.preference.PreferenceGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import io.github.aaron_gh.sandfly.material.preference.AccessibilitySuitePreferenceCategory
import io.github.aaron_gh.sandfly.screenreader.preference.SandFlyPreferencesActivity.SandFlySubSettings
import io.github.aaron_gh.sandfly.utils.preference.BasePreferencesActivity.FRAGMENT_ARGS
import io.github.aaron_gh.sandfly.utils.preference.BasePreferencesActivity.FRAGMENT_NAME
import java.text.Normalizer
import java.util.Locale
import java.util.function.Consumer
import java.util.function.Predicate
import kotlin.math.abs

/**
 * Search in settings: the search field of the main settings screen finds settings and commands on
 * every screen, and the search field of a long screen finds its rows. Each lists what has every
 * word of its text, as [LiveSearch] describes.
 */
object SettingsSearch {

  /** Argument of a settings screen: the key of the preference to scroll to and focus. */
  const val ARG_FOUND_KEY = "settings_search_found_key"

  private const val PATH_SEPARATOR = " > "
  private const val DETAILS_LENGTH = 120

  /** How many times showing a found preference looks up its row before it gives up. */
  private const val SHOW_TRIES = 3

  /**
   * Accents, and characters that show nothing, such as a zero-width space that a keyboard can
   * leave in the field where its text looks unchanged.
   */
  private val MARKS = Regex("[\\p{Mn}\\p{Cf}]+")
  private val SPACES = Regex("\\s+")

  /** Something search can find. Its texts don't change once it is made. */
  class Candidate
  @JvmOverloads
  constructor(
    /** Matched first: candidates that have every word in their name are listed first. */
    val name: CharSequence,
    /** Also matched, and listed when the name alone doesn't match, or [alwaysShowDetails]. */
    val details: List<CharSequence?> = emptyList(),
    /** Where it is, listed on its own line. */
    val path: CharSequence? = null,
    val alwaysShowDetails: Boolean = false,
  ) {
    // Made the first time a search needs them and kept: with every setting and command as
    // candidates, making them again for each change of the search field took most of its time.

    /** [name], normalized. */
    internal val normalizedName: String by lazy { normalize(name) }

    /** [details], normalized and joined. */
    internal val normalizedDetails: String by lazy { details.joinToString(" ") { normalize(it) } }

    /** The words of [normalizedName], compared for typos. */
    internal val nameWords: List<String> by lazy { splitWords(normalizedName) }

    /** The words of [normalizedDetails], compared for typos. */
    internal val detailWords: List<String> by lazy { splitWords(normalizedDetails) }
  }

  /** A settings screen that shows the preferences of its XML as rows with other keys. */
  fun interface FoundKey {
    /** Returns the key of the row that shows the XML preference [key]. */
    fun foundKey(key: String): String
  }

  /**
   * Returns [text] in lower case, without accents or invisible characters, with single spaces, for
   * matching.
   */
  @JvmStatic
  fun normalize(text: CharSequence?): String {
    if (text.isNullOrEmpty()) {
      return ""
    }
    val decomposed = Normalizer.normalize(text.toString().lowercase(Locale.ROOT), Normalizer.Form.NFKD)
    return SPACES.replace(MARKS.replace(decomposed, ""), " ").trim()
  }

  /** Returns the words of [query], normalized. */
  @JvmStatic
  fun words(query: CharSequence?): List<String> =
    normalize(query).split(' ').filter { it.isNotEmpty() }

  /** Returns whether each of [words] is somewhere in [texts], also inside a word. */
  @JvmStatic
  fun matches(words: List<String>, texts: List<CharSequence?>): Boolean =
    containsAll(texts.joinToString(" ") { normalize(it) }, words)

  /** Returns whether each of [words] is somewhere in [normalized], which is already normalized. */
  private fun containsAll(normalized: String, words: List<String>): Boolean =
    words.isNotEmpty() && words.all { normalized.contains(it) }

  /**
   * Returns the indexes of the [candidates] that have every one of [words], best matches first:
   * names that are the words, names that start with them, names that have each as a whole word,
   * names that have each at the start of a word, names that have each inside a word, then
   * candidates with some of the words only in their details. Last come those where a word is only
   * there with a typo, as [typoDistance] allows. Equal matches keep the order of [candidates].
   */
  @JvmStatic
  fun find(candidates: List<Candidate>, words: List<String>): List<Int> {
    if (words.isEmpty()) {
      return emptyList()
    }
    val phrase = words.joinToString(" ")
    val ranks = IntArray(candidates.size)
    val found = mutableListOf<Int>()
    candidates.forEachIndexed { index, candidate ->
      val rank = rank(candidate, words, phrase)
      if (rank != NO_MATCH) {
        ranks[index] = rank
        found += index
      }
    }
    // A stable sort, so that equal ranks stay in the order of the candidates.
    return found.sortedByDescending { ranks[it] }
  }

  private const val NO_MATCH = 0
  private const val RANK_TYPO = 1
  private const val RANK_DETAILS = 2
  private const val RANK_IN_NAME = 3
  private const val RANK_WORD_STARTS = 4
  private const val RANK_WHOLE_WORDS = 5
  private const val RANK_NAME_PREFIX = 6
  private const val RANK_NAME = 7

  private const val IN_TEXT = 1
  private const val WORD_START = 2
  private const val WHOLE_WORD = 3

  /** Query words shorter than this are only found as typed. */
  private const val MIN_TYPO_LENGTH = 4
  /** Query words this long or longer are found with up to two typos, shorter ones with one. */
  private const val TWO_TYPOS_LENGTH = 8
  /** Words longer than this aren't compared for typos, to bound the work. */
  private const val MAX_TYPO_LENGTH = 40

  private val NOT_WORD = Regex("[^\\p{L}\\p{N}]+")

  private fun rank(candidate: Candidate, words: List<String>, phrase: String): Int {
    val name = candidate.normalizedName
    var nameMatch = WHOLE_WORD
    var inDetails = false
    var typo = false
    for (word in words) {
      val match = wordMatch(name, word)
      if (match != NO_MATCH) {
        nameMatch = minOf(nameMatch, match)
        continue
      }
      if (candidate.normalizedDetails.contains(word)) {
        inDetails = true
        continue
      }
      val maxTypos = typoDistance(word)
      if (maxTypos == 0) {
        return NO_MATCH
      }
      if (candidate.nameWords.none { isTypo(word, it, maxTypos) } &&
          candidate.detailWords.none { isTypo(word, it, maxTypos) }) {
        return NO_MATCH
      }
      typo = true
    }
    return when {
      typo -> RANK_TYPO
      inDetails -> RANK_DETAILS
      name == phrase -> RANK_NAME
      name.startsWith(phrase) -> RANK_NAME_PREFIX
      nameMatch == WHOLE_WORD -> RANK_WHOLE_WORDS
      nameMatch == WORD_START -> RANK_WORD_STARTS
      else -> RANK_IN_NAME
    }
  }

  /**
   * Returns how [word] is in [text]: [WHOLE_WORD], at a [WORD_START], [IN_TEXT] inside a word, or
   * [NO_MATCH].
   */
  private fun wordMatch(text: String, word: String): Int {
    var best = NO_MATCH
    var from = text.indexOf(word)
    while (from >= 0) {
      val end = from + word.length
      val starts = from == 0 || !text[from - 1].isLetterOrDigit()
      val ends = end == text.length || !text[end].isLetterOrDigit()
      if (starts && ends) {
        return WHOLE_WORD
      }
      best = maxOf(best, if (starts) WORD_START else IN_TEXT)
      from = text.indexOf(word, from + 1)
    }
    return best
  }

  private fun splitWords(text: String): List<String> =
    text.split(NOT_WORD).filter { it.isNotEmpty() }

  /**
   * Returns how many typos [word] of a query may have and still be found: none for a word shorter
   * than [MIN_TYPO_LENGTH] or longer than [MAX_TYPO_LENGTH], two for a word of [TWO_TYPOS_LENGTH]
   * or more, one otherwise.
   */
  @VisibleForTesting
  internal fun typoDistance(word: String): Int =
    when {
      word.length < MIN_TYPO_LENGTH || word.length > MAX_TYPO_LENGTH -> 0
      word.length >= TWO_TYPOS_LENGTH -> 2
      else -> 1
    }

  /**
   * Returns whether [word] is [other] with up to [maxTypos] typos. With two, the first letters
   * must be the same, so that long unrelated words aren't found.
   */
  private fun isTypo(word: String, other: String, maxTypos: Int): Boolean {
    if (other.length > MAX_TYPO_LENGTH || abs(other.length - word.length) > maxTypos) {
      return false
    }
    val distance = editDistance(word, other, maxTypos)
    return distance <= 1 || (distance <= maxTypos && word[0] == other[0])
  }

  /**
   * Returns the number of letters to add, remove, change or swap with the next one that turns [a]
   * into [b] (the restricted Damerau-Levenshtein distance), or [limit] + 1 as soon as it is more
   * than [limit].
   */
  @VisibleForTesting
  internal fun editDistance(a: String, b: String, limit: Int): Int {
    if (abs(a.length - b.length) > limit) {
      return limit + 1
    }
    // Three rows of the table: the one before the previous, the previous and the current.
    var older = IntArray(b.length + 1)
    var previous = IntArray(b.length + 1) { it }
    var current = IntArray(b.length + 1)
    for (i in 1..a.length) {
      current[0] = i
      var rowMin = i
      for (j in 1..b.length) {
        val cost = if (a[i - 1] == b[j - 1]) 0 else 1
        var value = minOf(previous[j] + 1, current[j - 1] + 1, previous[j - 1] + cost)
        if (i > 1 && j > 1 && a[i - 1] == b[j - 2] && a[i - 2] == b[j - 1]) {
          value = minOf(value, older[j - 2] + 1)
        }
        current[j] = value
        rowMin = minOf(rowMin, value)
      }
      if (rowMin > limit) {
        return limit + 1
      }
      val recycled = older
      older = previous
      previous = current
      current = recycled
    }
    return minOf(previous[b.length], limit + 1)
  }

  /**
   * Returns the text under the name of [candidate] among the results for [words]: its details, when
   * the name alone doesn't match or [Candidate.alwaysShowDetails], and its path, each on a line, or
   * null without either.
   */
  @JvmStatic
  fun summary(candidate: Candidate, words: List<String>): CharSequence? {
    val lines = mutableListOf<String>()
    if (candidate.alwaysShowDetails || !containsAll(candidate.normalizedName, words)) {
      val details = candidate.details.filterNot { it.isNullOrBlank() }.joinToString(", ")
      if (details.isNotEmpty()) {
        lines +=
          if (details.length > DETAILS_LENGTH) details.take(DETAILS_LENGTH).trimEnd() + "…"
          else details
      }
    }
    candidate.path?.takeIf { it.isNotEmpty() }?.let { lines += it.toString() }
    return if (lines.isEmpty()) null else lines.joinToString("\n")
  }

  /** What the search field does with an editor action. */
  internal enum class EditorAction {
    SEARCH,
    /** Takes the action without searching. */
    CONSUME,
    /** Leaves the action to the field. */
    IGNORE,
  }

  /**
   * Returns what the search field does with the editor action [actionId], which comes with a key
   * event of [keyAction] and [repeatCount] for Enter on a physical keyboard: such an Enter
   * searches when pressed, and is consumed when released, so that it doesn't move focus.
   */
  internal fun editorAction(actionId: Int, keyAction: Int?, repeatCount: Int): EditorAction =
    when (actionId) {
      EditorInfo.IME_ACTION_SEARCH,
      EditorInfo.IME_ACTION_DONE,
      EditorInfo.IME_ACTION_GO -> EditorAction.SEARCH
      EditorInfo.IME_NULL ->
        when {
          keyAction == KeyEvent.ACTION_DOWN && repeatCount == 0 -> EditorAction.SEARCH
          keyAction == KeyEvent.ACTION_DOWN || keyAction == KeyEvent.ACTION_UP ->
            EditorAction.CONSUME
          else -> EditorAction.IGNORE
        }
      else -> EditorAction.IGNORE
    }

  /** Returns [titles] as a path of screens and categories. */
  @JvmStatic fun path(titles: List<CharSequence>): String = titles.joinToString(PATH_SEPARATOR)

  /**
   * The extra of a row that names it in [rowFinder] in place of its title, such as the name of a
   * script's command with the script's name, where the row is in the script's group.
   */
  const val EXTRA_SEARCH_NAME = "search_name"

  /**
   * Returns what finds the rows of [fragment]'s screen that [include] accepts, by title, or
   * [EXTRA_SEARCH_NAME], and summary. Choosing one calls [open] with the row.
   */
  @JvmStatic
  fun rowFinder(
    fragment: PreferenceFragmentCompat,
    include: Predicate<Preference>,
    open: Consumer<Preference>,
  ): LiveSearch.Finder =
    LiveSearch.Finder { words ->
      val rows = mutableListOf<Preference>()
      fragment.preferenceScreen?.let { collectRows(it, include, rows) }
      val candidates =
        rows.map { row ->
          Candidate(
            row.peekExtras()?.getString(EXTRA_SEARCH_NAME) ?: row.title ?: "",
            listOf(row.summary),
            alwaysShowDetails = true,
          )
        }
      find(candidates, words).map { index ->
        val row = rows[index]
        LiveSearch.Result(
          row.key ?: "row $index",
          candidates[index].name,
          summary(candidates[index], words),
          { if (fragment.isAdded) open.accept(row) },
        )
      }
    }

  @VisibleForTesting
  internal fun collectRows(
    group: PreferenceGroup,
    include: Predicate<Preference>,
    rows: MutableList<Preference>,
  ) {
    for (i in 0 until group.preferenceCount) {
      val preference = group.getPreference(i)
      // Rows of a collapsed category are found too; showing one expands the category.
      val hiddenByCollapse =
        group is AccessibilitySuitePreferenceCategory && group.isHiddenByCollapse(preference)
      if (!preference.isVisible && !hiddenByCollapse) {
        continue
      }
      if (preference is PreferenceGroup) {
        collectRows(preference, include, rows)
      } else if (preference.isEnabled && !preference.title.isNullOrEmpty() && include.test(preference)) {
        rows += preference
      }
    }
  }

  /**
   * Finds settings and commands on every settings screen, for [fragment], the main settings screen.
   * The settings are read in the background the first time it searches, and again when it searches
   * after its screen was stopped, since settings can change on the screens it opens; until then,
   * the settings read before are searched.
   */
  class SettingsFinder(private val fragment: PreferenceFragmentCompat) : LiveSearch.Finder {
    /** The search to refresh when the settings are read. */
    var search: LiveSearch? = null

    private var entries: List<SettingsIndex.Entry>? = null
    private var candidates: List<Candidate> = emptyList()
    private var stale = false
    private var stop: Runnable? = null

    init {
      fragment.lifecycle.addObserver(
        LifecycleEventObserver { _, event ->
          when (event) {
            Lifecycle.Event.ON_STOP -> stale = true
            Lifecycle.Event.ON_DESTROY -> {
              stop?.run()
              stop = null
            }
            else -> {}
          }
        }
      )
    }

    override fun find(words: List<String>): List<LiveSearch.Result>? {
      val read = entries
      if (read == null || stale) {
        read()
      }
      read ?: return null
      return find(candidates, words).map { index ->
        val entry = read[index]
        LiveSearch.Result(
          listOf(entry.screen, entry.key ?: entry.title, path(entry.path)).joinToString("|"),
          entry.title,
          summary(candidates[index], words),
          { if (fragment.isAdded) open(fragment, entry, search) },
        )
      }
    }

    private fun read() {
      if (stop != null) {
        return
      }
      stale = false
      stop =
        SettingsIndex.buildInBackground(fragment.requireContext()) { built ->
          stop = null
          entries = built
          candidates = built.map { Candidate(it.title, listOfNotNull(it.summary), path(it.path)) }
          if (fragment.isAdded) {
            search?.refresh()
          }
        }
    }
  }

  /**
   * Opens the screen of [entry], with its preference focused. A preference of [fragment]'s own
   * screen is focused in its list, after [search] is cleared to show the list.
   */
  private fun open(fragment: PreferenceFragmentCompat, entry: SettingsIndex.Entry, search: LiveSearch?) {
    if (entry.screen == fragment.javaClass.name && entry.args.isEmpty && entry.key != null) {
      search?.clear()
      show(fragment, entry.key)
      return
    }
    val args = Bundle(entry.args)
    entry.key?.let { args.putString(ARG_FOUND_KEY, it) }
    fragment.startActivity(
      Intent(fragment.requireContext(), SandFlySubSettings::class.java)
        .putExtra(FRAGMENT_NAME, entry.screen)
        .putExtra(FRAGMENT_ARGS, args)
    )
  }

  /**
   * Scrolls to and focuses the preference that search opened [fragment]'s screen for, if it did.
   * Call once the fragment's view is created.
   */
  @JvmStatic
  fun showFound(fragment: PreferenceFragmentCompat) {
    val args = fragment.arguments ?: return
    val key = args.getString(ARG_FOUND_KEY) ?: return
    // Only when the screen first opens, not when it is created again.
    args.remove(ARG_FOUND_KEY)
    show(fragment, key)
  }

  private fun show(fragment: PreferenceFragmentCompat, key: String) {
    val preference =
      fragment.findPreference<Preference>((fragment as? FoundKey)?.foundKey(key) ?: key) ?: return
    var parent = preference.parent
    while (parent != null) {
      if (parent is AccessibilitySuitePreferenceCategory) {
        parent.setCollapsed(false)
      }
      parent = parent.parent
    }
    val list = fragment.listView ?: return
    // After the list shows the rows that expanding the categories showed.
    list.post { scrollToAndFocus(list, preference, SHOW_TRIES) }
  }

  /**
   * Expands the categories holding [preference] and focuses its row: at once when the row is on the
   * screen and no category was expanded, otherwise after scrolling to it.
   */
  @JvmStatic
  fun showRow(fragment: PreferenceFragmentCompat, preference: Preference) {
    var expanded = false
    var parent = preference.parent
    while (parent != null) {
      if (parent is AccessibilitySuitePreferenceCategory && parent.isCollapsed) {
        parent.setCollapsed(false)
        expanded = true
      }
      parent = parent.parent
    }
    val list = fragment.listView ?: return
    if (!expanded) {
      val adapter = list.adapter as? PreferenceGroup.PreferencePositionCallback
      val position = adapter?.getPreferenceAdapterPosition(preference) ?: -1
      val row = if (position >= 0) list.findViewHolderForAdapterPosition(position)?.itemView else null
      if (row != null && row.isAttachedToWindow) {
        row.performAccessibilityAction(AccessibilityNodeInfo.ACTION_ACCESSIBILITY_FOCUS, null)
        return
      }
    }
    list.post { scrollToAndFocus(list, preference, SHOW_TRIES) }
  }

  /**
   * Scrolls [list] to the row of [preference] and focuses the row once a layout shows it. The rows
   * can still change while the screen opens, which moves the row or keeps it out of the layout, so
   * its position is looked up again and the scroll repeated, at most [triesLeft] times in all.
   */
  private fun scrollToAndFocus(list: RecyclerView, preference: Preference, triesLeft: Int) {
    val adapter = list.adapter as? PreferenceGroup.PreferencePositionCallback ?: return
    val position = adapter.getPreferenceAdapterPosition(preference)
    if (position < 0) {
      // The rows of the expanded categories are not in the list yet.
      if (triesLeft > 1) list.post { scrollToAndFocus(list, preference, triesLeft - 1) }
      return
    }
    list.addOnLayoutChangeListener(
      object : View.OnLayoutChangeListener {
        override fun onLayoutChange(
          v: View,
          left: Int,
          top: Int,
          right: Int,
          bottom: Int,
          oldLeft: Int,
          oldTop: Int,
          oldRight: Int,
          oldBottom: Int,
        ) {
          list.removeOnLayoutChangeListener(this)
          val row =
            list
              .findViewHolderForAdapterPosition(adapter.getPreferenceAdapterPosition(preference))
              ?.itemView
          if (row != null) {
            row.performAccessibilityAction(AccessibilityNodeInfo.ACTION_ACCESSIBILITY_FOCUS, null)
          } else if (triesLeft > 1) {
            list.post { scrollToAndFocus(list, preference, triesLeft - 1) }
          }
        }
      }
    )
    val layoutManager = list.layoutManager
    if (layoutManager is LinearLayoutManager) {
      layoutManager.scrollToPositionWithOffset(position, 0)
    } else {
      list.scrollToPosition(position)
    }
    list.requestLayout()
  }
}
