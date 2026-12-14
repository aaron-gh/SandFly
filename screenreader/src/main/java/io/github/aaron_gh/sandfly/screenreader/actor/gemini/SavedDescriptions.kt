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

package io.github.aaron_gh.sandfly.screenreader.actor.gemini

import android.content.Context
import android.content.SharedPreferences
import androidx.annotation.VisibleForTesting
import androidx.core.os.UserManagerCompat
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.utils.FileReplace
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import java.io.File
import java.io.IOException
import java.util.concurrent.RejectedExecutionException
import java.util.concurrent.ScheduledFuture
import java.util.concurrent.ScheduledThreadPoolExecutor
import java.util.concurrent.TimeUnit
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

/**
 * Results of Describe image and Describe screen, kept on the phone under the [DescriptionKey] of
 * the image that was described, so that the same image is described again without a request.
 *
 * The descriptions are in a file in credential-protected storage, read once the user has unlocked
 * the phone. The store holds at most [maxEntries] descriptions of at most [MAX_TEXT_LENGTH]
 * characters and [maxTotalChars] characters in all; past that, the least used descriptions go, the
 * oldest first among equals. Reading and writing the file happen on a thread of its own, which ends
 * when idle; nothing here waits for the file.
 *
 * A description that [find] gave is not given again for the same key within [REPEAT_MS], so that
 * running the command again gets a new description, which replaces it.
 */
class SavedDescriptions
@VisibleForTesting
internal constructor(
  private val fileProvider: () -> File?,
  private val clock: () -> Long = System::currentTimeMillis,
  private val maxEntries: Int = MAX_ENTRIES,
  private val maxTotalChars: Int = MAX_TOTAL_CHARS,
  private val saveDelayMs: Long = SAVE_DELAY_MS,
  private val useSaveDelayMs: Long = USE_SAVE_DELAY_MS,
) {
  private class Entry(val key: String, var text: String, var uses: Int, var lastUsed: Long)

  private val entries = HashMap<String, Entry>()
  private var totalChars = 0
  private var loaded = false
  private var loading = false
  private var pendingSave: ScheduledFuture<*>? = null
  // Changed since the last load or save.
  private var dirty = false
  // Counts load requests, so that a load that a release or clear overtook is dropped.
  private var generation = 0
  // The key that find() last gave a description for, and when.
  private var lastFoundKey: String? = null
  private var lastFoundAt = 0L

  private val executor =
    ScheduledThreadPoolExecutor(1) { runnable ->
        Thread(runnable, "SavedDescriptions").apply {
          isDaemon = true
          priority = Thread.NORM_PRIORITY - 1
        }
      }
      .apply {
        setKeepAliveTime(KEEP_ALIVE_SECONDS, TimeUnit.SECONDS)
        allowCoreThreadTimeOut(true)
        removeOnCancelPolicy = true
      }

  /** Reads the file on the store thread, unless it is read or being read. */
  @Synchronized
  fun load() {
    if (loaded || loading) return
    loading = true
    val loadGeneration = ++generation
    execute {
      val read =
        try {
          readFile()
        } catch (t: Throwable) {
          // OutOfMemoryError included. The next load() tries again.
          LogUtils.e(TAG, "Cannot read descriptions: %s", t)
          null
        }
      synchronized(this) {
        if (generation != loadGeneration) return@execute
        loading = false
        // Before the first unlock the file can't be read, so nothing is saved over it.
        if (read == null) return@execute
        loaded = true
        read.forEach { add(it) }
        evict()
      }
    }
  }

  /**
   * The description saved under [key], which counts as used, or null. Null too when the same key
   * got its description less than [REPEAT_MS] ago: the command was run again for a new one.
   */
  @Synchronized
  fun find(key: String): String? {
    val now = clock()
    // Only the same command right after counts as asking again.
    val repeated = key == lastFoundKey && now - lastFoundAt in 0..REPEAT_MS
    lastFoundKey = null
    if (repeated) return null
    val entry = entries[key] ?: return null
    lastFoundKey = key
    lastFoundAt = now
    entry.uses++
    entry.lastUsed = now
    // Only counts changed, so they are written less often.
    changed(useSaveDelayMs)
    return entry.text
  }

  /**
   * Saves [text] under [key], replacing what was there. Ignored before the file is read and for an
   * empty or too long text.
   */
  @Synchronized
  fun put(key: String, text: String) {
    val trimmed = text.trim()
    if (!loaded || trimmed.isEmpty() || trimmed.length > MAX_TEXT_LENGTH) return
    val now = clock()
    val entry = entries[key]
    if (entry != null) {
      totalChars += trimmed.length - entry.text.length
      entry.text = trimmed
      entry.uses++
      entry.lastUsed = now
      evict(entry)
    } else {
      val added = Entry(key, trimmed, uses = 1, lastUsed = now)
      add(added)
      // The description just made stays, even when every other one was used more.
      evict(added)
    }
    changed(saveDelayMs)
  }

  /** Deletes every description, and the file. */
  @Synchronized
  fun clear() {
    // A store that is read, or being read, stays in use, empty.
    val inUse = loaded || loading
    clearMemory()
    loaded = inUse
    dirty = false
    pendingSave?.cancel(false)
    pendingSave = null
    execute { fileProvider()?.delete() }
  }

  /**
   * Writes the changes, then frees the memory, as when Save descriptions is turned off or the
   * service stops. A later [load] reads the file again.
   */
  @Synchronized
  fun release() {
    pendingSave?.cancel(false)
    pendingSave = null
    val snapshot = if (dirty && loaded) snapshot() else null
    clearMemory()
    dirty = false
    if (snapshot != null) execute { write(snapshot) }
  }

  /** Writes the changes now, on the store thread. */
  @VisibleForTesting
  @Synchronized
  internal fun saveNow() {
    pendingSave?.cancel(false)
    pendingSave = null
    if (dirty) execute { save() }
  }

  @VisibleForTesting @Synchronized internal fun size(): Int = entries.size

  /** Waits until the store thread has done what was asked of it so far. */
  @VisibleForTesting
  internal fun awaitIdle() {
    executor.submit {}.get(10, TimeUnit.SECONDS)
  }

  private fun clearMemory() {
    entries.clear()
    totalChars = 0
    loaded = false
    loading = false
    lastFoundKey = null
    generation++
  }

  private fun add(entry: Entry) {
    entries.put(entry.key, entry)?.let { totalChars -= it.text.length }
    totalChars += entry.text.length
  }

  /**
   * Drops the least used descriptions, the oldest first, until the limits are kept. [keep] isn't
   * dropped.
   */
  private fun evict(keep: Entry? = null) {
    if (entries.size <= maxEntries && totalChars <= maxTotalChars) return
    val order =
      entries.values.sortedWith(compareBy<Entry> { it.uses }.thenBy { it.lastUsed }).iterator()
    while ((entries.size > maxEntries || totalChars > maxTotalChars) && order.hasNext()) {
      val entry = order.next()
      if (entry === keep) continue
      entries.remove(entry.key)
      totalChars -= entry.text.length
    }
  }

  /** Marks the store changed, and writes it within [delayMs]. */
  private fun changed(delayMs: Long) {
    dirty = true
    val pending = pendingSave
    if (pending != null && pending.getDelay(TimeUnit.MILLISECONDS) <= delayMs) return
    pending?.cancel(false)
    pendingSave =
      try {
        executor.schedule(
          {
            try {
              save()
            } catch (t: Throwable) {
              LogUtils.e(TAG, "Cannot save descriptions: %s", t)
            }
          },
          delayMs,
          TimeUnit.MILLISECONDS,
        )
      } catch (e: RejectedExecutionException) {
        null
      }
  }

  private fun execute(task: () -> Unit) {
    try {
      executor.execute {
        try {
          task()
        } catch (t: Throwable) {
          // OutOfMemoryError included: a large file must not stop the service.
          LogUtils.e(TAG, "Saved descriptions: %s", t)
        }
      }
    } catch (e: RejectedExecutionException) {
      LogUtils.e(TAG, "Saved descriptions: %s", e)
    }
  }

  /** Writes the descriptions to the file. Runs on the store thread. */
  private fun save() {
    val snapshot: List<JSONObject>
    synchronized(this) {
      pendingSave = null
      if (!dirty || !loaded) return
      dirty = false
      snapshot = snapshot()
    }
    write(snapshot)
  }

  /** The descriptions as they are written. */
  private fun snapshot(): List<JSONObject> =
    entries.values.map { entry ->
      JSONObject()
        .put(KEY_KEY, entry.key)
        .put(KEY_TEXT, entry.text)
        .put(KEY_USES, entry.uses)
        .put(KEY_LAST_USED, entry.lastUsed)
    }

  /** Replaces the file with [snapshot]. Runs on the store thread. */
  private fun write(snapshot: List<JSONObject>) {
    try {
      val file = fileProvider() ?: return
      val root = JSONObject().put(KEY_VERSION, VERSION).put(KEY_ENTRIES, JSONArray(snapshot))
      val temporary = File(file.parentFile, "${file.name}.tmp")
      temporary.writeText(root.toString())
      if (!FileReplace.replace(temporary, file)) throw IOException("Cannot replace ${file.name}")
    } catch (e: IOException) {
      LogUtils.e(TAG, "Cannot save descriptions: %s", e)
    } catch (e: JSONException) {
      LogUtils.e(TAG, "Cannot save descriptions: %s", e)
    }
  }

  /**
   * Reads the descriptions in the file, keeping those that are valid, or returns null when the file
   * can't be reached yet. Runs on the store thread.
   */
  private fun readFile(): List<Entry>? {
    val file = fileProvider() ?: return null
    if (!file.exists()) return emptyList()
    if (file.length() > MAX_FILE_BYTES) {
      LogUtils.e(TAG, "Saved descriptions file too large: %d bytes", file.length())
      file.delete()
      return emptyList()
    }
    return try {
      val array = JSONObject(file.readText()).optJSONArray(KEY_ENTRIES) ?: return emptyList()
      val read = ArrayList<Entry>()
      for (i in 0 until array.length()) {
        val item = array.optJSONObject(i) ?: continue
        val key = item.optString(KEY_KEY)
        val text = item.optString(KEY_TEXT).trim()
        if (key.isEmpty() || key.length > MAX_KEY_LENGTH) continue
        if (text.isEmpty() || text.length > MAX_TEXT_LENGTH) continue
        read +=
          Entry(
            key,
            text,
            item.optInt(KEY_USES, 1).coerceAtLeast(1),
            item.optLong(KEY_LAST_USED, 0L),
          )
      }
      read
    } catch (e: IOException) {
      LogUtils.e(TAG, "Cannot read descriptions: %s", e)
      emptyList()
    } catch (e: JSONException) {
      LogUtils.e(TAG, "Cannot read descriptions: %s", e)
      emptyList()
    }
  }

  companion object {
    private const val TAG = "SavedDescriptions"
    private const val FILE_NAME = "saved_descriptions.json"

    const val MAX_ENTRIES = 2000
    /** Longer descriptions aren't saved. A screen description is JSON, with its items listed. */
    const val MAX_TEXT_LENGTH = 16_000
    /** About 4 MB in memory. */
    const val MAX_TOTAL_CHARS = 2_000_000
    /** How long after a saved description is given the same command gets a new one. */
    const val REPEAT_MS = 2 * 60 * 1000L
    private const val MAX_FILE_BYTES = 12L * 1024 * 1024
    private const val MAX_KEY_LENGTH = 100
    private const val SAVE_DELAY_MS = 2000L
    private const val USE_SAVE_DELAY_MS = 60_000L
    private const val KEEP_ALIVE_SECONDS = 10L

    private const val VERSION = 1
    private const val KEY_VERSION = "version"
    private const val KEY_ENTRIES = "entries"
    private const val KEY_KEY = "k"
    private const val KEY_TEXT = "t"
    private const val KEY_USES = "u"
    private const val KEY_LAST_USED = "l"

    @Volatile private var instance: SavedDescriptions? = null

    /** The store of this process. Reading it starts with [load]. */
    @JvmStatic
    fun get(context: Context): SavedDescriptions =
      instance
        ?: synchronized(this) {
          instance
            ?: run {
              val app = context.applicationContext
              SavedDescriptions({
                  // Credential-protected storage can't be read before the first unlock.
                  if (UserManagerCompat.isUserUnlocked(app)) File(app.noBackupFilesDir, FILE_NAME)
                  else null
                })
                .also { instance = it }
            }
        }

    /** Whether Save descriptions is on. */
    @JvmStatic
    fun isOn(context: Context, prefs: SharedPreferences): Boolean =
      SharedPreferencesUtils.getBooleanPref(
        prefs,
        context.resources,
        R.string.pref_save_descriptions_key,
        R.bool.pref_save_descriptions_default,
      )

    @VisibleForTesting
    @JvmStatic
    fun setForTesting(store: SavedDescriptions?) {
      instance = store
    }
  }
}
