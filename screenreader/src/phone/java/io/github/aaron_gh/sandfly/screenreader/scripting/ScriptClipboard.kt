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

package io.github.aaron_gh.sandfly.screenreader.scripting

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import android.os.PersistableBundle
import android.text.Html
import androidx.annotation.VisibleForTesting
import io.github.aaron_gh.sandfly.screenreader.shizuku.ShizukuClipboard
import io.github.aaron_gh.sandfly.utils.ClipboardHistory
import io.github.aaron_gh.sandfly.utils.monitor.ScreenMonitor
import kotlin.random.Random
import org.json.JSONObject

/**
 * The clipboard of sf.clipboard. From Android 10, Android lets SandFly read the clipboard only
 * while one of its windows has focus or its keyboard is in use, and shows it nothing otherwise, as
 * for an empty clipboard. When it shows nothing, what the clipboard holds comes from Shizuku's
 * watcher of the clipboard, while it runs, for a script that [maySeeOtherApps] with its [manifest]
 * and [frontPackage], the app in front now, and is otherwise not known. [save] and [restore] keep
 * the clipboard history as it is. Without [passwords], the script gets no text of a clip marked as
 * sensitive, such as a password, from [text] or [save].
 */
internal class ScriptClipboard(
  private val context: Context,
  private val passwords: Boolean,
  private val manifest: ScriptManifest,
  private val frontPackage: () -> String?,
) {

  private val kept = Kept()

  private val clipboard: ClipboardManager?
    get() = context.getSystemService(ClipboardManager::class.java)

  /** The text on the clipboard, or null, as for a clip marked as sensitive without [passwords]. */
  fun text(): String? =
    when (val read = read()) {
      is Read.Found ->
        try {
          textOf(read.clip, passwords, context)
        } catch (e: RuntimeException) {
          // A link to content that its app failed to open: Android 8 doesn't catch that.
          null
        }
      Read.Failed -> null
      Read.Nothing -> lastClip()?.text
    }

  /** What [restore] takes to put the clipboard back, or null when it isn't known. */
  fun save(): JSONObject? =
    when (val read = read()) {
      is Read.Found ->
        savedOf(read.clip)?.let {
          if (isSensitive(read.clip) && !passwords) kept.keep(read.clip) else it
        }
      Read.Failed -> null
      Read.Nothing -> {
        // Counted first, so that a clip told of meanwhile counts as one that came since.
        val clips = ShizukuClipboard.clipCount()
        savedOf(lastClip(), clips)
      }
    }

  /**
   * Puts [text] on the clipboard and in the history with [copy], or empties the clipboard, keeping
   * the history as it is, for an empty text.
   */
  fun set(text: String, copy: (String) -> Boolean) {
    if (text.isEmpty()) {
      put(null)
    } else {
      ShizukuClipboard.put(text, null, empty = false) { apiCheck(copy(text)) { NO_CLIPBOARD } }
    }
  }

  /**
   * Puts back the clipboard that [saved] describes, without adding it to the history, and returns
   * true. Returns false, and leaves the clipboard as it is, for null, which [save] gives for a
   * clipboard it doesn't know, for a clip marked as sensitive that SandFly no longer keeps, and for
   * an empty clipboard that no clip came to since.
   */
  fun restore(saved: JSONObject?): Boolean {
    if (saved == null) return false
    // Shizuku can take the clipboard for empty when it was refused the clip. With no clip since,
    // that clip would still be there.
    if (isEmpty(saved) && !clipCameSince(saved, ShizukuClipboard.clipCount())) return false
    val clip = if (saved.has(KEY_KEPT)) kept.clipOf(saved) ?: return false else clipOf(saved)
    put(clip)
    return true
  }

  /** Puts [clip] on the clipboard, or empties it for null, without adding it to the history. */
  private fun put(clip: ClipData?) {
    val item = clip?.getItemAt(0)
    // Shizuku doesn't read a password.
    val text = if (clip != null && isSensitive(clip)) null else item?.text?.toString()
    ShizukuClipboard.put(text, item?.htmlText, empty = clip == null) {
      apiCheck(ClipboardHistory.putUnrecorded(context, clip)) { NO_CLIPBOARD }
    }
  }

  /**
   * Shizuku's last clip, for a script that [maySeeOtherApps], but not on the lock screen, where
   * Android shows no app the clipboard.
   */
  private fun lastClip(): ShizukuClipboard.Clip? =
    ShizukuClipboard.lastClip()?.takeIf {
      maySeeOtherApps(manifest, frontPackage) && !ScreenMonitor.isDeviceLocked(context)
    }

  /** What reading the clipboard gave. */
  private sealed interface Read {
    class Found(val clip: ClipData) : Read

    /** An empty clipboard, or one Android doesn't show SandFly now. */
    object Nothing : Read

    /** The read failed, as for some clips with links to content. */
    object Failed : Read
  }

  private fun read(): Read =
    try {
      clipboard?.primaryClip?.takeIf { it.itemCount > 0 }?.let { Read.Found(it) } ?: Read.Nothing
    } catch (e: RuntimeException) {
      Read.Failed
    }

  /**
   * Clips marked as sensitive, such as passwords, that [save] gave a script without the passwords
   * permission as a number, so that it never gets their text, kept for [restore]: the [max] newest.
   */
  @VisibleForTesting
  internal class Kept(private val max: Int = MAX_KEPT) {
    private val clips =
      object : LinkedHashMap<Int, ClipData>() {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<Int, ClipData>) =
          size > max
      }

    /** What [save] gives for [clip], which is kept. */
    fun keep(clip: ClipData): JSONObject {
      // Random, as a script can store the number, and be loaded again with other clips kept.
      val id = Random.nextInt(Int.MAX_VALUE)
      clips[id] = clip
      return JSONObject().put(KEY_KEPT, id).put(KEY_SENSITIVE, true)
    }

    /** The clip kept for [saved], or null when it is no longer kept. */
    fun clipOf(saved: JSONObject): ClipData? = clips[saved.optInt(KEY_KEPT)]
  }

  companion object {
    const val NO_CLIPBOARD = "There is no clipboard"
    const val NOT_SAVED = "restore takes what sf.clipboard.save() gave"

    /** The most clips marked as sensitive kept for [restore]. */
    const val MAX_KEPT = 16

    private const val KEY_EMPTY = "empty"
    private const val KEY_TEXT = "text"
    private const val KEY_HTML = "html"
    private const val KEY_SENSITIVE = "sensitive"
    private const val KEY_KEPT = "kept"
    private const val KEY_CLIPS = "clips"

    /**
     * Whether the script of [manifest] may get what other apps copied: only a script for specific
     * apps, while one of them is in front. A script for all apps would get every copy made.
     */
    @VisibleForTesting
    @JvmStatic
    fun maySeeOtherApps(manifest: ScriptManifest, frontPackage: () -> String?): Boolean =
      !manifest.isGlobal && manifest.runsIn(frontPackage())

    /** What [save] gives for an empty clipboard, with [clips], the count of clips then. */
    @VisibleForTesting
    @JvmStatic
    fun savedEmpty(clips: Int): JSONObject = JSONObject().put(KEY_EMPTY, true).put(KEY_CLIPS, clips)

    private fun isEmpty(saved: JSONObject): Boolean = saved.optBoolean(KEY_EMPTY)

    /** Whether a clip came since [saved] was saved as empty. [clips] is the count of clips now. */
    @VisibleForTesting
    @JvmStatic
    fun clipCameSince(saved: JSONObject, clips: Int): Boolean =
      clips > ((saved.opt(KEY_CLIPS) as? Number)?.toInt() ?: apiError(NOT_SAVED))

    /**
     * The text of [clip] for a script, or null for a clip marked as sensitive without [passwords].
     */
    @VisibleForTesting
    @JvmStatic
    fun textOf(clip: ClipData, passwords: Boolean, context: Context): String? =
      if (isSensitive(clip) && !passwords) {
        null
      } else {
        clip.getItemAt(0).coerceToText(context)?.toString()
      }

    /** Whether [clip] is marked as sensitive, such as a password. */
    @VisibleForTesting
    @JvmStatic
    fun isSensitive(clip: ClipData): Boolean =
      clip.description.extras?.getBoolean(ClipboardHistory.EXTRA_IS_SENSITIVE) == true

    /**
     * What [restore] takes for [clip]: its text and HTML, and whether it is marked as sensitive.
     * Null for a clip that can't be put back from them: one without text, such as a picture, one
     * with a link to content, an intent or an intent sender, or one of more items.
     */
    @VisibleForTesting
    @JvmStatic
    fun savedOf(clip: ClipData): JSONObject? {
      // The rest of a clip of more items, or with a link, an intent or an intent sender, would be
      // lost.
      if (clip.itemCount > 1) return null
      val item = clip.getItemAt(0)
      val intentSender =
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM && item.intentSender != null
      if (item.uri != null || item.intent != null || intentSender) return null
      val html = item.htmlText
      val text =
        item.text?.toString()
          ?: html?.let { Html.fromHtml(it, Html.FROM_HTML_MODE_LEGACY).toString() }
          ?: return null
      return JSONObject().put(KEY_TEXT, text).apply {
        if (html != null) put(KEY_HTML, html)
        if (isSensitive(clip)) put(KEY_SENSITIVE, true)
      }
    }

    /**
     * What [restore] takes for the clip Shizuku told of last, with [clips], the count of clips, or
     * null when it isn't known: a password, a clip without text or with more than its text, a text
     * cut short, which put back would lose its end, or nothing told yet.
     */
    @VisibleForTesting
    @JvmStatic
    fun savedOf(last: ShizukuClipboard.Clip?, clips: Int): JSONObject? =
      when {
        last == null -> null
        last.empty -> savedEmpty(clips)
        last.text == null || !last.whole -> null
        else -> JSONObject().put(KEY_TEXT, last.text).apply { last.html?.let { put(KEY_HTML, it) } }
      }

    /**
     * The clip that [saved] describes, or null for an empty clipboard. Throws for anything [save]
     * doesn't give.
     */
    @VisibleForTesting
    @JvmStatic
    fun clipOf(saved: JSONObject): ClipData? {
      if (isEmpty(saved)) return null
      val text = saved.opt(KEY_TEXT) as? String ?: apiError(NOT_SAVED)
      val html = saved.opt(KEY_HTML) as? String
      val clip =
        if (html != null) {
          ClipData.newHtmlText(null, text, html)
        } else {
          ClipData.newPlainText(null, text)
        }
      if (saved.optBoolean(KEY_SENSITIVE)) {
        clip.description.extras =
          PersistableBundle().apply { putBoolean(ClipboardHistory.EXTRA_IS_SENSITIVE, true) }
      }
      return clip
    }
  }
}
