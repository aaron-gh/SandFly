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

package io.github.aaron_gh.sandfly.screenreader.notificationlist

import android.app.AppOpsManager
import android.app.KeyguardManager
import android.app.Notification
import android.content.ComponentName
import android.content.Context
import android.content.res.Resources
import android.os.Build
import android.os.Bundle
import android.os.Parcelable
import android.os.Process
import android.os.SystemClock
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.view.accessibility.AccessibilityEvent
import androidx.annotation.ChecksSdkIntAtLeast
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils

/**
 * The text of notifications that Android hides from SandFly's notification list.
 *
 * From Android 15, Android hides the text of notifications that it finds sensitive, such as those
 * with a sign-in code, from notification listeners it doesn't trust: the title becomes the app's
 * name, the text "Sensitive notification content hidden", and the buttons lose their names. The
 * accessibility event of a new notification still has the whole notification, except while the
 * device is locked, when it has the notification's public version. So the text of each new
 * notification is kept from its event, while the device is unlocked, and put back into the
 * notification that the listener gets, matched by app, time and channel.
 *
 * Android trusts a listener that the app op RECEIVE_SENSITIVE_NOTIFICATIONS allows, which only adb
 * or Shizuku can set; [isAllowed] tells whether it is, for notifications without an event.
 *
 * Used on the main thread, where accessibility events and the listener's callbacks arrive.
 */
object SensitiveNotifications {
  private const val TAG = "SensitiveNotifications"

  /** The app op that makes Android trust a notification listener with sensitive notifications. */
  private const val OPSTR_RECEIVE_SENSITIVE_NOTIFICATIONS = "android:receive_sensitive_notifications"

  /** Android's text for a hidden notification, in English, for when its resource isn't found. */
  private const val REDACTED_ENGLISH = "Sensitive notification content hidden"

  /** The extras that Android replaces or removes in a hidden notification. */
  private val TEXT_EXTRAS =
    listOf(
      Notification.EXTRA_TITLE,
      Notification.EXTRA_TITLE_BIG,
      Notification.EXTRA_TEXT,
      Notification.EXTRA_BIG_TEXT,
      Notification.EXTRA_SUB_TEXT,
      Notification.EXTRA_SUMMARY_TEXT,
      Notification.EXTRA_TEXT_LINES,
      Notification.EXTRA_MESSAGES,
      Notification.EXTRA_CONVERSATION_TITLE,
      Notification.EXTRA_MESSAGING_PERSON,
    )

  /** The text of a notification: the [TEXT_EXTRAS] it has, and its buttons' names. */
  class Text(val extras: Bundle, val actionTitles: List<CharSequence?>)

  private data class Key(val packageName: String, val time: Long, val channelId: String?)

  /**
   * Texts by notification, newest last, at most [maxSize] and none older than [maxAgeMillis], so
   * that the text of notifications that went away doesn't stay in memory.
   */
  class Cache(private val maxSize: Int = MAX_SIZE, private val maxAgeMillis: Long = MAX_AGE_MS) {
    private class Kept(val text: Text, val at: Long)

    private val kept = LinkedHashMap<Key, Kept>()

    val size: Int
      get() = kept.size

    fun put(packageName: String, time: Long, channelId: String?, text: Text, now: Long) {
      val key = Key(packageName, time, channelId)
      kept.remove(key)
      kept[key] = Kept(text, now)
      trim(now)
    }

    fun get(packageName: String, time: Long, channelId: String?, now: Long): Text? {
      trim(now)
      return kept[Key(packageName, time, channelId)]?.text
    }

    private fun trim(now: Long) {
      val iterator = kept.values.iterator()
      while (iterator.hasNext()) {
        val next = iterator.next()
        if (kept.size > maxSize || now - next.at > maxAgeMillis) iterator.remove() else break
      }
    }
  }

  private const val MAX_SIZE = 50
  private const val MAX_AGE_MS = 12L * 60 * 60 * 1000

  private val cache = Cache()

  /** The ID of Android's text for a hidden notification, or 0. */
  private val redactedTextId: Int by lazy {
    @Suppress("DiscouragedApi") // Android's own string, which has no public ID.
    Resources.getSystem().getIdentifier("redacted_notification_message", "string", "android")
  }

  /** Android's text for a hidden notification, in the device's language. */
  private val redactedText: String
    get() =
      runCatching { redactedTextId.takeIf { it != 0 }?.let { Resources.getSystem().getString(it) } }
        .getOrNull() ?: REDACTED_ENGLISH

  /** Whether [extras] are those of a notification whose text Android has hidden. */
  internal fun isRedacted(extras: Bundle?, redacted: String): Boolean {
    val text = extras?.getCharSequence(Notification.EXTRA_TEXT)?.toString() ?: return false
    return text == redacted || text == REDACTED_ENGLISH
  }

  /** The text of [notification], or null if Android has hidden it there too. */
  @Suppress("UNCHECKED_CAST") // Checked with isArrayOf.
  internal fun textOf(notification: Notification, redacted: String): Text? {
    val extras = notification.extras ?: return null
    if (isRedacted(extras, redacted)) return null
    val kept = Bundle()
    for (key in TEXT_EXTRAS) {
      @Suppress("DEPRECATION") // Bundle.get is the only way to copy a value of any type.
      extras.get(key)?.let { value ->
        when (value) {
          is CharSequence -> kept.putCharSequence(key, value)
          is Array<*> ->
            when {
              value.isArrayOf<CharSequence>() -> kept.putCharSequenceArray(key, value as Array<CharSequence>)
              value.isArrayOf<Parcelable>() -> kept.putParcelableArray(key, value as Array<Parcelable>)
            }
          is Parcelable -> kept.putParcelable(key, value)
        }
      }
    }
    if (kept.isEmpty) return null
    return Text(kept, notification.actions.orEmpty().map { it.title })
  }

  /** Puts [text] into [notification], whose text Android hid. */
  internal fun putBack(notification: Notification, text: Text) {
    val extras = notification.extras ?: Bundle().also { notification.extras = it }
    for (key in TEXT_EXTRAS) extras.remove(key)
    extras.putAll(text.extras)
    val actions = notification.actions ?: return
    if (actions.size != text.actionTitles.size) return
    actions.forEachIndexed { index, action -> action.title = text.actionTitles[index] }
  }

  /**
   * Keeps the text of a new notification from its accessibility event, while the device is
   * unlocked, when the event has the whole notification.
   */
  @JvmStatic
  fun onAccessibilityEvent(context: Context, event: AccessibilityEvent) {
    if (event.eventType != AccessibilityEvent.TYPE_NOTIFICATION_STATE_CHANGED) return
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.VANILLA_ICE_CREAM) return
    val notification = event.parcelableData as? Notification ?: return
    val packageName = event.packageName?.toString() ?: return
    // Without a time, notifications of an app on one channel can't be told apart.
    if (notification.`when` == 0L) return
    if (context.getSystemService(KeyguardManager::class.java)?.isDeviceLocked != false) return
    val text = textOf(notification, redactedText) ?: return
    cache.put(packageName, notification.`when`, notification.channelId, text, SystemClock.uptimeMillis())
    NotificationList.onSensitiveTextKept(packageName, notification.`when`, notification.channelId)
  }

  /**
   * Puts the kept text back into [notification] if Android hid its text, and whether it did. The
   * notification is the listener's own copy, so it is changed in place.
   */
  fun restore(notification: StatusBarNotification): Boolean {
    val posted = notification.notification ?: return false
    if (!isRedacted(posted.extras, redactedText)) return false
    val text =
      cache.get(notification.packageName, posted.`when`, posted.channelId, SystemClock.uptimeMillis())
        ?: return false
    putBack(posted, text)
    return true
  }

  /** Whether [notification], as the listener has it, matches kept text and is hidden. */
  internal fun canRestore(packageName: String, time: Long, channelId: String?, notification: StatusBarNotification): Boolean =
    notification.packageName == packageName &&
      notification.notification?.`when` == time &&
      notification.notification?.channelId == channelId &&
      isRedacted(notification.notification?.extras, redactedText)

  /** Whether Android hides sensitive notifications from listeners: Android 15 and later. */
  @ChecksSdkIntAtLeast(api = Build.VERSION_CODES.VANILLA_ICE_CREAM)
  fun applies(): Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM

  /** Whether the app op lets SandFly's notification listener get sensitive notifications. */
  fun isAllowed(context: Context): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.VANILLA_ICE_CREAM) return false
    val appOps = context.getSystemService(AppOpsManager::class.java) ?: return false
    return try {
      appOps.unsafeCheckOpNoThrow(OPSTR_RECEIVE_SENSITIVE_NOTIFICATIONS, Process.myUid(), context.packageName) ==
        AppOpsManager.MODE_ALLOWED
    } catch (e: IllegalArgumentException) {
      // Android without the app op.
      false
    }
  }

  /** The adb command that allows the app op. */
  fun grantCommand(context: Context): String =
    "adb shell appops set ${context.packageName} RECEIVE_SENSITIVE_NOTIFICATIONS allow"

  /** Whether the listener was connected again since the app op was found allowed. */
  private var reconnectedWhileAllowed = false

  /**
   * Called with whether the app op is [allowed], each time a settings screen checks: the first
   * time it is allowed, the listener is connected again for Android to trust it.
   */
  fun onAllowedChecked(context: Context, allowed: Boolean) {
    if (allowed && !reconnectedWhileAllowed) reconnectListener(context)
    reconnectedWhileAllowed = allowed
  }

  /**
   * Connects the notification listener again, as Android checks whether it trusts a listener only
   * when the listener connects.
   */
  private fun reconnectListener(context: Context) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.VANILLA_ICE_CREAM) return
    val component = ComponentName(context.applicationContext, NotificationListService.COMPONENT_CLASS)
    try {
      NotificationListenerService.requestUnbind(component)
      NotificationListenerService.requestRebind(component)
    } catch (e: RuntimeException) {
      LogUtils.w(TAG, "Cannot reconnect the notification listener: %s", e)
    }
  }
}
