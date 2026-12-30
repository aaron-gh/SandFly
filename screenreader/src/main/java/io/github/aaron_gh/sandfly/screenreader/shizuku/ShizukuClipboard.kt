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

package io.github.aaron_gh.sandfly.screenreader.shizuku

import android.content.Context
import android.content.res.Resources
import android.os.IBinder
import android.os.SystemClock
import android.view.accessibility.AccessibilityEvent
import androidx.annotation.VisibleForTesting
import io.github.aaron_gh.sandfly.utils.ClipboardHistory
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import java.util.Locale

/**
 * Adds every text copied in any app to the clipboard history, while Shizuku runs and allows
 * SandFly: Shizuku's service, as the shell user, may read the clipboard in the background, which
 * SandFly itself may not. Without Shizuku, the history has only what SandFly copied and what it
 * found while its own screens had focus. It also keeps what the clipboard holds, for scripts.
 */
object ShizukuClipboard {

  // How long after a copy is read Android's toast about the read may come.
  private const val READ_TOAST_MILLIS = 3_000L

  private var context: Context? = null
  @Volatile private var watching = false
  @Volatile private var lastRead = 0L
  @Volatile private var last: Clip? = null
  // How many times Shizuku told what the clipboard holds, so that a clip SandFly puts doesn't hide
  // one told of after it.
  private var told = 0
  // Grows with each clip Shizuku tells of and each one a script puts, but not when the clipboard is
  // emptied.
  private var clips = 0

  // Forgets the clip when Shizuku's service ends, and the service it is linked to.
  private val death = IBinder.DeathRecipient { forget() }
  private var linked: IBinder? = null

  private var readToast: Pair<Locale, Regex?>? = null

  /**
   * What the clipboard holds, as Shizuku told of it last or as SandFly put it since, at [time] in
   * uptime: its [text] and [html], [whole] when they are all of the clip, as one item without a
   * link, an intent or an intent sender, with its text not cut to the service's limit; or [empty];
   * or no [text] when it isn't known, such as for a password or a clip without text.
   */
  data class Clip(
    val text: String?,
    val html: String?,
    val whole: Boolean,
    val empty: Boolean,
    val time: Long,
  )

  private val watcher =
    object : IClipboardWatcher.Stub() {
      override fun onClipText(text: String?) {
        lastRead = SystemClock.uptimeMillis()
        // A copy made before the service was told to stop.
        if (!watching) return
        val context = context ?: return
        ClipboardHistory.record(context, text)
      }

      override fun onClip(text: String?, html: String?, whole: Boolean, unrecorded: Boolean) {
        val now = SystemClock.uptimeMillis()
        // Also for a clip SandFly put back, which isn't told of for the history.
        lastRead = now
        tell(Clip(text, html, whole, empty = false, time = now))
        ClipboardHistory.clipboardChanged(putBack = unrecorded, maybeEmpty = false)
      }

      override fun onClipUnread(unrecorded: Boolean) {
        tell(unknownClip())
        // A clip not read may be an empty clipboard that the service couldn't tell is empty.
        ClipboardHistory.clipboardChanged(putBack = unrecorded, maybeEmpty = !unrecorded)
      }

      override fun onClipCleared() {
        // The service may have read SandFly's empty text, which can bring Android's message.
        lastRead = SystemClock.uptimeMillis()
        tell(emptyClip())
        ClipboardHistory.clipboardChanged(putBack = false, maybeEmpty = true)
      }
    }

  private fun tell(clip: Clip) {
    synchronized(this) {
      // Told of after stop(), it could be out of date when watching starts again.
      if (!watching) return
      last = clip
      told++
      if (!clip.empty) clips++
    }
  }

  /**
   * A count that grows with each clip Shizuku tells of and each one a script puts, for telling
   * whether a clip came since an earlier count.
   */
  @JvmStatic fun clipCount(): Int = synchronized(this) { clips }

  private fun unknownClip() =
    Clip(null, null, whole = false, empty = false, time = SystemClock.uptimeMillis())

  private fun emptyClip() =
    Clip(null, null, whole = true, empty = true, time = SystemClock.uptimeMillis())

  /**
   * What the clipboard holds, as Shizuku told of it last or as SandFly put it since, while
   * [isWatching] and Shizuku's service runs; null before the service has told of any clip since it
   * started, or when it is from an older add-on, which tells only of texts for the history. A read
   * right after a copy in another app may still give the clip before it, until Shizuku tells of the
   * copy.
   */
  @JvmStatic fun lastClip(): Clip? = if (watching) last else null

  /**
   * Runs [put], which puts [text] and [html] on the clipboard, or empties it for [empty], and takes
   * that for what the clipboard holds until Shizuku tells of it, so that a read right after doesn't
   * give the clip before. Null [text] that isn't [empty] is a clip Shizuku doesn't read, such as a
   * password.
   */
  @JvmStatic
  fun put(text: String?, html: String?, empty: Boolean, put: () -> Unit) {
    val clip =
      when {
        empty -> emptyClip()
        text == null -> unknownClip()
        else -> Clip(text, html, whole = true, empty = false, time = SystemClock.uptimeMillis())
      }
    val toldBefore = synchronized(this) { told }
    put()
    synchronized(this) {
      if (!empty) clips++
      // Only while the service tells of clips, which replace it: not before it has told of any,
      // nor after it ended, nor from an older add-on, which never does. A clip told of meanwhile,
      // this one or a newer one, is what the clipboard holds.
      if (watching && last != null && told == toldBefore) last = clip
    }
  }

  private fun forget() {
    synchronized(this) { last = null }
  }

  private val onConnected: (IShizukuGrants) -> Unit = { connected ->
    // Copies made while Shizuku's service was gone weren't told of, nor are copies after it ends
    // until it connects again.
    forget()
    linkTo(connected.asBinder())
    connected.watchClipboard(watcher)
  }

  /** Has [death] told when [service] ends, and no longer of the one before; of none for null. */
  @VisibleForTesting
  internal fun linkTo(service: IBinder?) {
    synchronized(this) {
      // A connection is told of on the commands thread, so stop() may have come before it.
      val next = service.takeIf { watching }
      if (next === linked) return
      linked?.unlinkToDeath(death, 0)
      linked = null
      next?.linkToDeath(death, 0)
      linked = next
    }
  }

  /** Starts watching the clipboard, if Shizuku runs and allows SandFly already. */
  @JvmStatic
  fun start(context: Context) {
    if (watching || !ShizukuShell.isAllowed() || !isWanted(context)) return
    this.context = context.applicationContext
    watching = true
    ShizukuShell.addConnectListener(onConnected)
    ShizukuShell.hold(context)
  }

  /** Whether copies in other apps go into the history, which the person can turn off. */
  @JvmStatic
  fun isWanted(context: Context): Boolean =
    SharedPreferencesUtils.getSharedPreferences(context).getBoolean(KEY_OTHER_APPS, true)

  @JvmStatic
  fun setWanted(context: Context, wanted: Boolean) {
    SharedPreferencesUtils.getSharedPreferences(context).edit().putBoolean(KEY_OTHER_APPS, wanted).apply()
    if (wanted) start(context) else stop()
  }

  private const val KEY_OTHER_APPS = "pref_clipboard_history_other_apps"

  /** Whether every copy goes into the history as it is made. */
  @JvmStatic fun isWatching(): Boolean = watching

  /** Stops watching, such as when Shizuku stops, which ends its service. */
  @JvmStatic
  fun stop() {
    if (!watching) return
    watching = false
    forget()
    linkTo(null)
    ShizukuShell.removeConnectListener(onConnected)
    ShizukuShell.release()
    // The service goes on running while another feature holds it, such as the volume key shortcuts
    // with the screen off.
    ShizukuShell.tellConnected { it.watchClipboard(null) }
  }

  /**
   * Whether [event] is Android's toast saying that the shell pasted from the clipboard, which
   * Android shows each time a copy is read for the history.
   */
  @JvmStatic
  fun isReadToast(event: AccessibilityEvent): Boolean {
    if (event.eventType != AccessibilityEvent.TYPE_NOTIFICATION_STATE_CHANGED) return false
    if (SystemClock.uptimeMillis() - lastRead > READ_TOAST_MILLIS) return false
    val text = event.text.joinToString(" ")
    return readToastPattern()?.matches(text) == true
  }

  /** Android's "%1$s pasted from your clipboard", in the system's language, with any app name. */
  private fun readToastPattern(): Regex? {
    val locale = Resources.getSystem().configuration.locales[0]
    readToast?.let { (cached, pattern) -> if (cached == locale) return pattern }
    val pattern =
      try {
        val resources = Resources.getSystem()
        val id = resources.getIdentifier("pasted_from_clipboard", "string", "android")
        val format = if (id == 0) null else resources.getString(id)
        val parts = format?.split("%1\$s", "%s")?.takeIf { it.size == 2 }
        parts?.let { Regex(Regex.escape(it[0]) + ".+" + Regex.escape(it[1])) }
      } catch (e: RuntimeException) {
        null
      }
    readToast = locale to pattern
    return pattern
  }
}
