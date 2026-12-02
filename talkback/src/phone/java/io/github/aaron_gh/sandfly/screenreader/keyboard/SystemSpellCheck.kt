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
package com.google.android.accessibility.talkback.keyboard

import android.content.Context
import android.os.Build
import android.os.Handler
import android.os.HandlerThread
import android.os.SystemClock
import android.view.textservice.SentenceSuggestionsInfo
import android.view.textservice.SpellCheckerSession
import android.view.textservice.SuggestionsInfo
import android.view.textservice.TextInfo
import android.view.textservice.TextServicesManager
import com.google.android.libraries.accessibility.utils.log.LogUtils
import java.io.Closeable
import java.util.Locale
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/**
 * A session with Android's spell checker (Settings > System > Languages > Spell checker), such as
 * Gboard's, for one language. Answers come on a thread of this session's own; a check waits for its
 * answer for at most a set time, and answers are kept for the words checked last.
 */
internal class SystemSpellCheck private constructor(private val thread: HandlerThread) :
  Closeable, SpellCheckerSession.SpellCheckerSessionListener {

  @Volatile private var session: SpellCheckerSession? = null

  private val lock = Object()

  private class Request(val word: String, val sequence: Int, val time: Long) {
    val answered = CountDownLatch(1)
  }

  /** Words sent and not answered, oldest first. */
  private val sent = ArrayList<Request>()

  private var nextSequence = 1

  private val answers =
    object : LinkedHashMap<String, Boolean>(MAX_ANSWERS, 0.75f, true) {
      override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, Boolean>?) =
        size > MAX_ANSWERS
    }

  /** Checks in a row that got no answer in time; after a few, the checker isn't asked again. */
  private var missed = 0

  /** The answer for [word] if there is one, without asking the checker. */
  fun cached(word: String): Boolean? = synchronized(lock) { answers[word] }

  /**
   * Whether [word] is spelled right, asking the checker and waiting up to [waitMs] for its answer;
   * null without one.
   */
  fun check(word: String, waitMs: Long): Boolean? {
    val request: Request
    synchronized(lock) {
      answers[word]?.let {
        return it
      }
      if (missed >= MAX_MISSED) return null
      // A request the checker dropped is given up.
      val now = SystemClock.elapsedRealtime()
      sent.removeAll { now - it.time > STALE_MS }
      val existing = sent.firstOrNull { it.word == word }
      if (existing != null) {
        request = existing
      } else {
        val current = session ?: return null
        if (sent.size >= MAX_SENT) return null
        request = Request(word, nextSequence++, now)
        sent += request
        try {
          current.getSentenceSuggestions(arrayOf(TextInfo(word, 0, request.sequence)), 1)
        } catch (e: RuntimeException) {
          sent -= request
          return null
        }
      }
    }
    val answered =
      try {
        request.answered.await(waitMs, TimeUnit.MILLISECONDS)
      } catch (_: InterruptedException) {
        false
      }
    synchronized(lock) {
      if (!answered) {
        missed++
        return null
      }
      missed = 0
      return answers[word]
    }
  }

  override fun onGetSentenceSuggestions(results: Array<out SentenceSuggestionsInfo?>?) {
    val info = results?.firstOrNull()
    val infos =
      (0 until (info?.suggestionsCount ?: 0)).mapNotNull { info?.getSuggestionsInfoAt(it) }
    // As for text fields: a word is misspelled where the checker says it looks like a typo.
    val typo = SuggestionsInfo.RESULT_ATTR_LOOKS_LIKE_TYPO
    val correct = infos.none { it.suggestionsAttributes and typo != 0 }
    val request =
      synchronized(lock) {
        // A late answer shows the checker answers after all.
        missed = 0
        // An answer without words, for a word spelled right, has no sequence: it is the oldest's.
        val sequence = infos.firstOrNull()?.sequence
        val request =
          if (sequence != null) sent.firstOrNull { it.sequence == sequence } else sent.firstOrNull()
        if (request == null) return
        sent -= request
        answers[request.word] = correct
        request
      }
    request.answered.countDown()
  }

  override fun onGetSuggestions(results: Array<out SuggestionsInfo?>?) {}

  override fun close() {
    val current = session
    session = null
    val handler = Handler(thread.looper)
    handler.post {
      try {
        current?.close()
      } catch (_: RuntimeException) {}
      thread.quitSafely()
    }
    synchronized(lock) {
      sent.forEach { it.answered.countDown() }
      sent.clear()
    }
  }

  companion object {
    private const val TAG = "SandFlyKeyboardSpelling"
    private const val MAX_ANSWERS = 256
    private const val MAX_SENT = 16
    private const val MAX_MISSED = 3
    private const val STALE_MS = 2000L
    private const val OPEN_WAIT_MS = 1000L
    private const val PROBE_WAIT_MS = 1000L

    /**
     * A word of no language, in the script of [locale]: a checker that accepts it accepts every
     * word. Samsung's spell checker does, and Gboard's does while another keyboard, such as the
     * SandFly keyboard, is the current one.
     */
    private fun probeWord(locale: Locale): String =
      when (locale.language) {
        "ru",
        "uk" -> "щжщжщж"
        "ar" -> "ظظظضضض"
        else -> "xqzwvkj"
      }

    /**
     * A session with the spell checker for [locale], or null where it is off, has no such language
     * or accepts every word. Waits up to two seconds; don't call it on the main thread.
     */
    fun open(context: Context, locale: Locale): SystemSpellCheck? {
      val manager = context.getSystemService(TextServicesManager::class.java) ?: return null
      if (Build.VERSION.SDK_INT >= 31 && !manager.isSpellCheckerEnabled) return null
      val thread = HandlerThread("SandFlyKeyboardSpelling").apply { start() }
      val check = SystemSpellCheck(thread)
      val opened = CountDownLatch(1)
      // Before Android 12, a session answers on the looper of the thread that opens it.
      Handler(thread.looper).post {
        try {
          check.session =
            if (Build.VERSION.SDK_INT >= 31) {
              val params =
                SpellCheckerSession.SpellCheckerSessionParams.Builder()
                  .setLocale(locale)
                  .setShouldReferToSpellCheckerLanguageSettings(false)
                  .setSupportedAttributes(SuggestionsInfo.RESULT_ATTR_LOOKS_LIKE_TYPO)
                  .build()
              val handler = Handler(thread.looper)
              manager.newSpellCheckerSession(params, { handler.post(it) }, check)
            } else {
              @Suppress("DEPRECATION") manager.newSpellCheckerSession(null, locale, check, false)
            }
        } catch (e: RuntimeException) {
          LogUtils.w(TAG, "Can't open a spell checker session: %s", e)
        }
        opened.countDown()
      }
      try {
        opened.await(OPEN_WAIT_MS, TimeUnit.MILLISECONDS)
      } catch (_: InterruptedException) {}
      if (check.session == null) {
        check.close()
        return null
      }
      val probe = probeWord(locale)
      if (check.check(probe, PROBE_WAIT_MS) != false) {
        LogUtils.i(TAG, "Android's spell checker accepts every word for %s; not used", locale)
        check.close()
        return null
      }
      return check
    }
  }
}
