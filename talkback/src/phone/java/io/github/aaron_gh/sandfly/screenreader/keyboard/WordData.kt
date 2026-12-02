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
import android.os.Handler
import android.os.Looper
import android.util.AtomicFile
import androidx.core.os.UserManagerCompat
import com.google.android.accessibility.talkback.keyboard.words.ContextModel
import com.google.android.accessibility.talkback.keyboard.words.LearnedWords
import com.google.android.accessibility.talkback.keyboard.words.WordLanguage
import com.google.android.accessibility.talkback.keyboard.words.WordList
import com.google.android.accessibility.talkback.keyboard.words.WordSuggester
import com.google.android.libraries.accessibility.utils.log.LogUtils
import java.io.File
import java.security.DigestInputStream
import java.util.zip.GZIPInputStream
import java.security.MessageDigest
import java.util.concurrent.Executors
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.ThreadPoolExecutor
import java.util.concurrent.TimeUnit

/**
 * The word list, learned words and spelling check ([KeyboardSpellCheck]) of the SandFly keyboard's
 * auto-correct and word suggestions, for one language at a time. A list is read on a thread of its
 * own the first time a text field needs it, and kept until another language is needed; until then
 * there are no suggestions. Learned words are saved in the app's files,
 * `sandfly_keyboard_words_<language>.txt`, on a thread of their own.
 */
internal object WordData {
  private const val TAG = "SandFlyKeyboardWords"
  private const val LIST_DIRECTORY = "word_lists"

  private val main = Handler(Looper.getMainLooper())
  private val saver = Executors.newSingleThreadExecutor { Thread(it, "SandFlyKeyboardWordsSave") }

  /** Downloads and opens dictionaries and spell checker sessions, one at a time. */
  private val spellingThread =
    ThreadPoolExecutor(1, 1, 30, TimeUnit.SECONDS, LinkedBlockingQueue()) {
        Thread(it, "SandFlyKeyboardSpelling").apply { isDaemon = true }
      }
      .apply { allowCoreThreadTimeOut(true) }

  /** The spelling check of the language last needed. Main thread. */
  private var spell: KeyboardSpellCheck? = null

  private var loaded: WordSuggester? = null

  /** The SHA-256 of the word list of [loaded], which its context model must match. Main thread. */
  private var listSha256: ByteArray? = null

  /** When the context model file read for [loaded] was changed, or 0 without one. Main thread. */
  private var contextModified = 0L
  private var loading: WordLanguage? = null

  /**
   * The suggester for [language], with the spell checker of [spelling], or null while its list is
   * read; starts reading it. Main thread.
   */
  fun suggester(context: Context, language: WordLanguage, spelling: SpellChoice): WordSuggester? {
    loaded?.let {
      if (it.language == language) {
        it.spellCheck = spellCheck(context.applicationContext, spelling)
        readContextIfNew(context.applicationContext, it)
        return it
      }
    }
    if (loading == language) return null
    loading = language
    val app = context.applicationContext
    Thread(
        {
          var readSha256: ByteArray? = null
          var readModified = 0L
          val suggester =
            try {
              val start = System.currentTimeMillis()
              val digest = MessageDigest.getInstance("SHA-256")
              val list =
                DigestInputStream(app.assets.open("$LIST_DIRECTORY/${language.fileName}"), digest)
                  .bufferedReader()
                  .use { WordList.read(it, language) }
              val result = WordSuggester(language, list, readLearned(app, language))
              val sha256 = digest.digest()
              readSha256 = sha256
              readModified = SpellDictionaries.contextFile(app, language).lastModified()
              result.context = readContext(app, language, sha256)
              LogUtils.i(
                TAG,
                "Word list %s read: %d nodes in %d ms",
                language.code,
                list.nodeCount,
                System.currentTimeMillis() - start,
              )
              result
            } catch (e: Throwable) {
              // An out of memory or a missing asset leaves the keyboard without suggestions.
              LogUtils.e(TAG, "Can't read word list %s: %s", language.code, e)
              null
            }
          main.post {
            if (loading == language) {
              loading = null
              if (suggester != null) {
                suggester.spellCheck = spellCheck(app, spelling)
                loaded = suggester
                listSha256 = readSha256
                contextModified = readModified
                SandFlyKeyboardHost.learnedWordsDeleter = ::deleteLearned
              }
            }
          }
        },
        "SandFlyKeyboardWords",
      )
      .apply { isDaemon = true }
      .start()
    return null
  }

  /**
   * The spell checker of [spelling], which opens on a thread of its own, or null for none. A
   * dictionary is used only once downloaded. Main thread.
   */
  private fun spellCheck(app: Context, spelling: SpellChoice): KeyboardSpellCheck? {
    spell?.let {
      if (it.choice == spelling && !it.isClosed) return it
      it.close()
      spell = null
    }
    val language = spelling.language ?: return null
    when (spelling.checker) {
      SpellingSettings.Checker.OFF -> return null
      SpellingSettings.Checker.DICTIONARY -> if (!spelling.downloaded) return null
      SpellingSettings.Checker.SYSTEM -> {}
    }
    val check = KeyboardSpellCheck(spelling)
    spell = check
    spellingThread.execute {
      try {
        if (check.isClosed) return@execute
        if (spelling.checker == SpellingSettings.Checker.DICTIONARY) {
          KeyboardSpellCheck.openDictionary(app, language)?.let(check::useDictionary)
        } else {
          SystemSpellCheck.open(app, language.locale)?.let(check::useSystem)
        }
      } catch (e: Throwable) {
        LogUtils.e(TAG, "Can't open the spell checker of %s: %s", language.code, e)
      }
    }
    return check
  }

  /**
   * Closes the spelling check and its dictionary until the word list is needed again.
   * Main thread.
   */
  fun closeSpellCheck() {
    val check = spell ?: return
    spell = null
    if (loaded?.spellCheck === check) loaded?.spellCheck = null
    check.close()
  }

  /** The suggester for [language] if its list is read, without starting to read it. */
  fun loaded(language: WordLanguage): WordSuggester? = loaded?.takeIf { it.language == language }

  /** Saves the learned words of [suggester] if they changed. Main thread. */
  fun save(context: Context, suggester: WordSuggester) {
    val learned = suggester.learned
    if (!learned.changed || !UserManagerCompat.isUserUnlocked(context)) return
    val text = learned.text()
    val file = learnedFile(context, suggester.language)
    saver.execute {
      val atomic = AtomicFile(file)
      try {
        val out = atomic.startWrite()
        try {
          out.write(text.toByteArray())
          atomic.finishWrite(out)
        } catch (e: Throwable) {
          atomic.failWrite(out)
          throw e
        }
      } catch (e: Throwable) {
        LogUtils.e(TAG, "Can't save learned words: %s", e)
      }
    }
  }

  /** Deletes the learned words of every language, and forgets those of the list in use. */
  fun deleteLearned(context: Context) {
    loaded?.learned?.clear()
    loaded?.let { save(context, it) }
    // The words added to the list go too: it is read again when next needed.
    loaded = null
    val files = context.filesDir.listFiles { _, name -> name.startsWith(LEARNED_PREFIX) }
    saver.execute { files?.forEach { AtomicFile(it).delete() } }
  }

  private const val LEARNED_PREFIX = SandFlyKeyboardHost.LEARNED_WORDS_PREFIX

  /** Saved learned words are far smaller; a bigger file isn't read. */
  private const val MAX_LEARNED_BYTES = 1L shl 20

  private fun learnedFile(context: Context, language: WordLanguage) =
    File(context.filesDir, "$LEARNED_PREFIX${language.code}.txt")

  /**
   * Reads the context model of [suggester] on a thread of its own where its file has appeared or
   * changed since the list was read, as after Download dictionary. Main thread.
   */
  private fun readContextIfNew(app: Context, suggester: WordSuggester) {
    val language = suggester.language
    val file = SpellDictionaries.contextFile(app, language)
    val modified = file.lastModified()
    if (modified == contextModified) return
    contextModified = modified
    val sha256 = listSha256 ?: return
    spellingThread.execute {
      val model = readContext(app, language, sha256)
      main.post { if (loaded === suggester) suggester.context = model }
    }
  }

  /**
   * The downloaded context model of [language], if it was made for the word list whose SHA-256 is
   * [listSha256], or null.
   */
  private fun readContext(
    context: Context,
    language: WordLanguage,
    listSha256: ByteArray,
  ): ContextModel? {
    val file = SpellDictionaries.contextFile(context, language)
    if (!file.isFile) return null
    return try {
      val model = GZIPInputStream(file.inputStream().buffered()).use { ContextModel.read(it) }
      if (model.listSha256.contentEquals(listSha256)) {
        LogUtils.i(TAG, "Context model %s read: %d pairs", language.code, model.pairCount)
        model
      } else {
        LogUtils.w(TAG, "Context model %s is for another word list", language.code)
        null
      }
    } catch (e: Throwable) {
      // A damaged file or an out of memory leaves the word list to rank alone.
      LogUtils.e(TAG, "Can't read context model %s: %s", language.code, e)
      null
    }
  }

  private fun readLearned(context: Context, language: WordLanguage): LearnedWords {
    if (!UserManagerCompat.isUserUnlocked(context)) return LearnedWords()
    val file = learnedFile(context, language)
    if (!file.exists() || file.length() > MAX_LEARNED_BYTES) return LearnedWords()
    return try {
      LearnedWords.parse(String(AtomicFile(file).readFully()))
    } catch (e: Throwable) {
      LogUtils.e(TAG, "Can't read learned words: %s", e)
      LearnedWords()
    }
  }
}
