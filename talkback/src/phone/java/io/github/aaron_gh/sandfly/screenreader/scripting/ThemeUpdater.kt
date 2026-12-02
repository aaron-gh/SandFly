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

package com.google.android.accessibility.talkback.scripting

import android.content.Context
import android.os.Handler
import android.os.Looper
import com.google.android.accessibility.talkback.soundthemes.SoundThemeOrigins
import com.google.android.accessibility.talkback.soundthemes.SoundThemes
import com.google.android.accessibility.talkback.soundthemes.ThemeLinks
import com.google.android.accessibility.utils.SharedPreferencesUtils
import com.google.android.libraries.accessibility.utils.log.LogUtils
import java.io.File
import java.io.IOException
import java.util.UUID
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Keeps sound themes up to date from where they were installed: a theme source or the SandFly
 * directory. A theme is newer when its theme.json has a higher version. Newer versions install on
 * their own when updates are automatic, as a theme can't run code; otherwise they are listed in
 * Sound themes. A theme from a source is downloaded only when the source lists a changed file.
 */
object ThemeUpdater {
  data class Result(val updated: List<String>, val available: Int, val failed: Int, val checked: Int)

  private const val TAG = "ThemeUpdater"
  private const val CHECK_EVERY_MS = 24 * 60 * 60 * 1000L
  private const val RETRY_MS = 60 * 60 * 1000L
  private const val MAX_DOWNLOADS = 20

  private val executor = Executors.newSingleThreadExecutor()
  private val main by lazy { Handler(Looper.getMainLooper()) }
  private val checking = AtomicBoolean(false)

  /** Checks when updates are automatic and the last check is a day old. */
  @JvmStatic
  fun checkIfDue(context: Context) {
    val app = context.applicationContext
    if (!SoundThemeOrigins.isAutomatic(app) || SoundThemeOrigins.all(app).isEmpty()) return
    if (System.currentTimeMillis() - SoundThemeOrigins.lastCheck(app) in 0 until CHECK_EVERY_MS) return
    check(app, install = true, done = null)
  }

  /** Checks now, and calls [done] on the main thread. Returns false when a check is running. */
  fun check(context: Context, install: Boolean, done: ((Result) -> Unit)?): Boolean {
    val app = context.applicationContext
    if (!checking.compareAndSet(false, true)) return false
    executor.execute {
      val result =
        try {
          run(app, install)
        } catch (e: Throwable) {
          // A theme file can be made to throw anything, and this runs in the screen reader.
          LogUtils.e(TAG, "Checking for sound theme updates failed: %s", e)
          Result(emptyList(), 0, 1, 0)
        } finally {
          checking.set(false)
        }
      if (result.checked > 0) {
        val reachedNone = result.failed > 0 && result.updated.isEmpty() && result.available == 0
        SoundThemeOrigins.setLastCheck(
          app,
          System.currentTimeMillis() - if (reachedNone) CHECK_EVERY_MS - RETRY_MS else 0L,
        )
      }
      if (done != null) main.post { done(result) }
    }
    return true
  }

  private class Candidate(val url: String, val tag: String?, val listedVersion: String?)

  private fun run(context: Context, install: Boolean): Result {
    val prefs = SharedPreferencesUtils.getSharedPreferences(context)
    val origins =
      SoundThemeOrigins.all(context).filter { (id, _) ->
        (SoundThemes.theme(context, id) != null).also { if (!it) SoundThemeOrigins.remove(context, id) }
      }
    if (origins.isEmpty()) return Result(emptyList(), 0, 0, 0)
    var failed = 0
    val directoryIds = origins.values.mapNotNull { SandflyDirectory.itemOf(it.origin) }
    val directory =
      if (directoryIds.isEmpty()) emptyMap()
      else
        try {
          SandflyDirectory.versions(directoryIds)
        } catch (e: IOException) {
          failed++
          null
        }
    val listings = mutableMapOf<String, List<SourceScript>?>()
    val updated = mutableListOf<String>()
    val available = mutableListOf<SoundThemeOrigins.Available>()
    val unchecked = mutableSetOf<String>()
    var downloads = 0
    for ((id, origin) in origins) {
      val theme = SoundThemes.theme(context, id) ?: continue
      val installedVersion = theme.manifest.version.orEmpty()
      val itemId = SandflyDirectory.itemOf(origin.origin)
      if (itemId != null && directory == null) {
        unchecked += id
        continue
      }
      val candidate =
        if (itemId != null) {
          // Deleted from the directory: nothing to update to.
          val item = directory?.get(itemId) ?: continue
          if (ScriptUpdater.compareVersions(item.version, installedVersion) <= 0) continue
          Candidate(SandflyDirectory.fileUrl(itemId, count = false), null, item.version)
        } else {
          val address = origin.origin.substringBefore('\n')
          val file = origin.origin.substringAfter('\n')
          val source = ScriptSource.parse(address) ?: continue
          val listing =
            listings.getOrPut(source.address) {
              try {
                ScriptSources.list(source, SourceKind.SOUND_THEMES)
              } catch (e: IOException) {
                LogUtils.w(TAG, "Could not list %s: %s", source.address, e.message)
                failed++
                null
              }
            }
          if (listing == null) {
            unchecked += id
            continue
          }
          val entry = listing.firstOrNull { it.file == file } ?: continue
          if (entry.tag != null && entry.tag == origin.tag) continue
          Candidate(entry.url, entry.tag, null)
        }
      // The directory lists versions, so a theme to approve isn't downloaded until it is.
      if (!install && candidate.listedVersion != null) {
        available += SoundThemeOrigins.Available(id, theme.manifest.name, candidate.listedVersion, origin.origin, candidate.url, null)
        continue
      }
      if (downloads++ >= MAX_DOWNLOADS) {
        unchecked += id
        continue
      }
      val download = File(context.cacheDir, "sound_theme_update_${UUID.randomUUID()}.zip")
      try {
        ThemeLinks.fetch(candidate.url, download)
        val staged = SoundThemes.stage(context, download, theme.manifest.name)
        val version = staged.manifest.version.orEmpty()
        if (staged.id != id || ScriptUpdater.compareVersions(version, installedVersion) <= 0) {
          SoundThemes.discard(staged)
          // The file changed without a newer version: not downloaded again until it changes.
          if (candidate.tag != null) SoundThemeOrigins.set(context, id, origin.origin, candidate.tag)
          continue
        }
        if (install) {
          SoundThemes.install(context, prefs, staged, use = false)
          SoundThemeOrigins.set(context, id, origin.origin, candidate.tag)
          updated += staged.manifest.name
        } else {
          SoundThemes.discard(staged)
          available += SoundThemeOrigins.Available(id, staged.manifest.name, version, origin.origin, candidate.url, candidate.tag)
        }
      } catch (e: SoundThemes.NotAThemeException) {
        LogUtils.w(TAG, "Update of %s is not a theme: %s", id, e.message)
      } catch (e: IOException) {
        failed++
        unchecked += id
      } finally {
        download.delete()
      }
    }
    SoundThemeOrigins.saveAvailable(
      context,
      available +
        SoundThemeOrigins.available(context).filter { old ->
          old.id in unchecked && available.none { it.id == old.id }
        },
    )
    return Result(updated, available.size, failed, origins.size)
  }

  /** The newer versions found that wait for the user, without those since installed. */
  fun available(context: Context): List<SoundThemeOrigins.Available> =
    SoundThemeOrigins.available(context).filter { found ->
      val theme = SoundThemes.theme(context, found.id) ?: return@filter false
      ScriptUpdater.compareVersions(found.version, theme.manifest.version.orEmpty()) > 0
    }
}
