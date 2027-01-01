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
package io.github.aaron_gh.sandfly.screenreader.applauncher

import android.accessibilityservice.AccessibilityService
import android.os.Handler
import android.os.Looper
import androidx.annotation.StringRes
import io.github.aaron_gh.sandfly.screenreader.Feedback
import io.github.aaron_gh.sandfly.screenreader.Pipeline
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.gesture.AppShortcutActions
import io.github.aaron_gh.sandfly.screenreader.gesture.OpenAppActions
import io.github.aaron_gh.sandfly.screenreader.overview.RecentTasks
import io.github.aaron_gh.sandfly.screenreader.shizuku.ShizukuShell
import io.github.aaron_gh.sandfly.utils.Performance.EVENT_ID_UNTRACKED
import io.github.aaron_gh.sandfly.utils.output.FeedbackItem
import io.github.aaron_gh.sandfly.utils.output.SpeechController
import io.github.aaron_gh.sandfly.utils.output.SpeechController.SpeakOptions
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils
import java.text.Normalizer
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.ThreadPoolExecutor
import java.util.concurrent.TimeUnit

/**
 * Finds the apps on the home screen whose name starts with letters typed or written, says them,
 * and opens the one chosen. The surfaces that take the letters, such as handwriting, braille and
 * the keyboard, use it.
 */
class AppNameSearch(
  private val service: AccessibilityService,
  private val pipeline: Pipeline.FeedbackReturner,
  /** Spoken when there are no letters yet. */
  @StringRes private val promptRes: Int,
  /** Closes the surface before an app opens. */
  private val onOpen: () -> Unit,
) {
  private val handler = Handler(Looper.getMainLooper())

  /** The apps on the home screen, read when the surface shows. */
  private var apps: List<OpenAppActions.App> = emptyList()
  /**
   * Whether [apps] is loaded. Loading reads every launcher app's label, which takes up to seconds
   * and is done off the main thread; letters that come before then wait in [waiting].
   */
  private var loaded = false
  private val waiting = ArrayDeque<() -> Unit>()
  private var loads = 0
  private val loader =
    ThreadPoolExecutor(0, 1, 30, TimeUnit.SECONDS, LinkedBlockingQueue<Runnable>()) {
      Thread(it, "app-name-search").apply { isDaemon = true }
    }

  /** The letters so far, the apps that match them, and the one said last. */
  var letters = ""
    private set
  private var matches: List<OpenAppActions.App> = emptyList()
  private var index = 0

  /** The shortcuts of the app said, while they are listed, and the one said last. */
  private var shortcuts: List<AppShortcutActions.Shortcut>? = null
  private var shortcutIndex = 0
  /** Counts shortcut lists asked for, so that one read for another app or letters is dropped. */
  private var shortcutLoads = 0
  private var shortcutTimeout: Runnable? = null

  /** Whether the shortcuts of an app are listed, which swipes move through and open. */
  val inShortcuts: Boolean
    get() = shortcuts != null

  /** Whether an app is said, which opening would open. */
  val hasApp: Boolean
    get() = matches.getOrNull(index) != null

  /** The app said last, or null when none matches. */
  val app: OpenAppActions.App?
    get() = matches.getOrNull(index)

  /** The number of [app] among the matches, from 1. */
  val position: Int
    get() = index + 1

  /** How many apps match the letters. */
  val count: Int
    get() = matches.size

  /** Forgets the letters and reads the apps again, when the surface shows. */
  fun start() {
    leaveShortcutList()
    letters = ""
    matches = emptyList()
    index = 0
    val load = ++loads
    loaded = false
    waiting.clear()
    loader.execute {
      val list =
        try {
          OpenAppActions.apps(service)
        } catch (e: Throwable) {
          LogUtils.e(TAG, "Could not list the apps: %s", e)
          emptyList()
        }
      handler.post {
        if (load != loads) return@post
        apps = list
        loaded = true
        while (loaded && waiting.isNotEmpty()) waiting.removeFirst()()
      }
    }
  }

  /** Forgets the apps and letters, when the surface closes. */
  fun stop() {
    leaveShortcutList()
    loads++
    loaded = false
    waiting.clear()
    apps = emptyList()
    matches = emptyList()
  }

  fun shutdown() {
    stop()
    loader.shutdown()
  }

  /** Runs [action] once the apps are loaded: now, or when they are, in order. */
  fun whenLoaded(action: () -> Unit) {
    if (loaded) action() else if (waiting.size < MAX_WAITING) waiting.addLast(action)
  }

  /**
   * Takes the first of [candidates], whole letters from the start, that some app's name starts
   * with, and says the first app, after [echo] when there is one. Opening is left to the user, even
   * when only one app matches. Returns false, and says "No apps", when no app's name starts with any
   * of them.
   */
  fun find(candidates: List<String>, echo: String? = null): Boolean {
    leaveShortcutList()
    for (candidate in candidates) {
      val found = matching(apps, candidate)
      if (found.isEmpty()) continue
      letters = candidate
      matches = found
      index = 0
      if (echo != null) speak(echo)
      sayApp(queue = echo != null)
      return true
    }
    speak(service.getString(R.string.app_search_no_apps))
    return false
  }

  /** Sets the letters to fewer, such as after a delete, and the apps that match them. */
  fun shorten(text: String) {
    leaveShortcutList()
    letters = text
    matches = matching(apps, text)
    index = 0
  }

  fun nextApp(forward: Boolean = true) {
    leaveShortcutList()
    if (matches.size < 2) {
      speak(service.getString(R.string.handwriting_no_alternatives))
      return
    }
    index = (index + (if (forward) 1 else matches.size - 1)) % matches.size
    sayApp()
  }

  /** Says the app that opening would open, or that there is none yet. */
  fun sayApp(queue: Boolean = false) {
    val app = matches.getOrNull(index)
    val text =
      when {
        app != null -> service.getString(R.string.handwriting_alternative, app.label, index + 1, matches.size)
        normalize(letters).isEmpty() -> service.getString(promptRes)
        else -> service.getString(R.string.app_search_no_apps)
      }
    speak(text, queue)
  }

  fun open() {
    val app = matches.getOrNull(index)
    if (app == null) {
      sayApp()
      return
    }
    onOpen()
    // The app's window says its name when it opens.
    if (!OpenAppActions.open(service, app.value)) {
      speak(service.getString(R.string.handwriting_app_not_opened, app.label))
    }
  }

  /** Opens the app said in split screen beside the most recent other app. */
  fun openInSplit() {
    val app = matches.getOrNull(index)
    if (app == null) {
      sayApp()
      return
    }
    onOpen()
    openInSplit(service, pipeline, app)
  }

  /**
   * Lists the shortcuts of the app said, as a long press on its icon on the home screen offers, and
   * says the first, or "No shortcuts". Shortcuts that apps publish while they run are listed through
   * Shizuku from Android 12, which is asked for them first, for at most [SHORTCUTS_WAIT_MS].
   */
  fun showShortcuts() {
    val app = matches.getOrNull(index)
    if (app == null) {
      sayApp()
      return
    }
    leaveShortcutList()
    val load = shortcutLoads
    val packageName = OpenAppActions.packageName(app.value)
    if (packageName == null) {
      speak(service.getString(R.string.app_shortcuts_none))
      return
    }
    var read = false
    val readShortcuts = {
      if (!read && load == shortcutLoads) {
        read = true
        shortcutTimeout?.let { handler.removeCallbacks(it) }
        shortcutTimeout = null
        loader.execute {
          val list =
            try {
              AppShortcutActions.shortcutsOf(service, packageName)
            } catch (e: RuntimeException) {
              LogUtils.e(TAG, "Could not list the shortcuts of %s: %s", packageName, e)
              emptyList()
            }
          handler.post { if (load == shortcutLoads) showShortcutList(list) }
        }
      }
    }
    val timeout = Runnable { readShortcuts() }
    shortcutTimeout = timeout
    handler.postDelayed(timeout, SHORTCUTS_WAIT_MS)
    AppShortcutActions.refreshThen(service) { readShortcuts() }
  }

  private fun showShortcutList(list: List<AppShortcutActions.Shortcut>) {
    if (list.isEmpty()) {
      speak(service.getString(R.string.app_shortcuts_none))
      return
    }
    shortcuts = list
    shortcutIndex = 0
    sayShortcut()
  }

  /** Says the next or previous shortcut listed. */
  fun nextShortcut(forward: Boolean = true) {
    val list = shortcuts ?: return
    if (list.size < 2) {
      speak(service.getString(R.string.handwriting_no_alternatives))
      return
    }
    shortcutIndex = (shortcutIndex + (if (forward) 1 else list.size - 1)) % list.size
    sayShortcut()
  }

  private fun sayShortcut() {
    val list = shortcuts ?: return
    val shortcut = list.getOrNull(shortcutIndex) ?: return
    speak(service.getString(R.string.handwriting_alternative, shortcut.label, shortcutIndex + 1, list.size))
  }

  /** Opens the shortcut said. */
  fun openShortcut() {
    val shortcut = shortcuts?.getOrNull(shortcutIndex) ?: return
    onOpen()
    AppShortcutActions.open(service, shortcut.value) { opened ->
      if (opened != AppShortcutActions.Opened.YES) {
        speak(
          service.getString(
            if (opened == AppShortcutActions.Opened.NEEDS_SHIZUKU) R.string.app_shortcut_needs_shizuku
            else R.string.app_shortcut_not_opened
          )
        )
      }
    }
  }

  /** Leaves the shortcuts listed, and says the app again. */
  fun closeShortcuts() {
    leaveShortcutList()
    sayApp()
  }

  /** Forgets the shortcuts listed, and drops a list still being read. */
  private fun leaveShortcutList() {
    shortcutLoads++
    shortcutTimeout?.let { handler.removeCallbacks(it) }
    shortcutTimeout = null
    shortcuts = null
    shortcutIndex = 0
  }

  private fun speak(text: String, queue: Boolean = false) {
    pipeline.returnFeedback(
      EVENT_ID_UNTRACKED,
      Feedback.speech(
        text,
        speakOptions(if (queue) SpeechController.QUEUE_MODE_QUEUE else SpeechController.QUEUE_MODE_INTERRUPT),
      ),
    )
  }

  companion object {
    private const val TAG = "AppNameSearch"
    private const val MAX_WAITING = 100
    /** How long the shortcut list waits for Shizuku to list the shortcuts apps published. */
    private const val SHORTCUTS_WAIT_MS = 2_000L

    /** Opens [app] in split screen beside the most recent other app, or says why it can't. */
    @JvmStatic
    fun openInSplit(
      service: AccessibilityService,
      pipeline: Pipeline.FeedbackReturner,
      app: OpenAppActions.App,
    ) {
      val say = { text: String ->
        pipeline.returnFeedback(
          EVENT_ID_UNTRACKED,
          Feedback.speech(text, speakOptions(SpeechController.QUEUE_MODE_INTERRUPT)),
        )
      }
      if (!RecentTasks.isAvailable(service)) {
        say(
          service.getString(
            if (ShizukuShell.usesRoot()) R.string.no_root_access else R.string.split_screen_needs_shizuku
          )
        )
        return
      }
      RecentTasks.openBeside(service, app) { worked ->
        if (!worked) say(service.getString(R.string.overview_split_failed))
      }
    }

    fun speakOptions(queueMode: Int): SpeakOptions =
      SpeakOptions.create()
        .setQueueMode(queueMode)
        .setFlags(FeedbackItem.FLAG_NO_HISTORY or FeedbackItem.FLAG_FORCE_FEEDBACK_ALL)

    /**
     * The apps whose name starts with [letters], then those with a later word that does, such as
     * Google Maps for "ma", then those with a capitalised part of a word that does, such as YouTube
     * for "tube". Case, spaces and accents don't count.
     */
    fun matching(apps: List<OpenAppActions.App>, letters: String): List<OpenAppActions.App> =
      matching(apps, letters) { it.label }

    /** The [items] whose name, which [label] gives, matches [letters], as [matching] apps. */
    fun <T> matching(items: List<T>, letters: String, label: (T) -> String): List<T> {
      val key = normalize(letters)
      if (key.isEmpty()) return emptyList()
      val (starts, others) = items.partition { normalize(label(it)).startsWith(key) }
      val (laterWords, rest) =
        others.partition { item ->
          wordsOf(label(item)).drop(1).any { normalize(it).startsWith(key) }
        }
      val camelCase =
        rest.filter { item ->
          wordsOf(label(item)).any { word ->
            camelCaseParts(word).drop(1).any { normalize(it).startsWith(key) }
          }
        }
      return starts + laterWords + camelCase
    }

    private fun wordsOf(label: String): List<String> =
      label.split(' ', '-', '_', '.').filter { it.isNotEmpty() }

    /**
     * [word] split where a capital letter follows a small letter or a digit, or starts a capitalised
     * part after other capitals: "YouTube" gives You and Tube, "GPay" gives G and Pay.
     */
    private fun camelCaseParts(word: String): List<String> {
      val parts = mutableListOf<String>()
      var start = 0
      for (i in 1 until word.length) {
        val ch = word[i]
        if (!ch.isUpperCase()) continue
        val prev = word[i - 1]
        val nextIsLower = i + 1 < word.length && word[i + 1].isLowerCase()
        if (prev.isLowerCase() || prev.isDigit() || (prev.isUpperCase() && nextIsLower)) {
          parts.add(word.substring(start, i))
          start = i
        }
      }
      parts.add(word.substring(start))
      return parts
    }

    /** [text] without case, accents, spaces or punctuation, as names are compared. */
    fun normalize(text: String): String =
      Normalizer.normalize(text, Normalizer.Form.NFD).filter { it.isLetterOrDigit() }.lowercase()
  }
}
