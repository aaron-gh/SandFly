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

import android.app.Notification
import android.app.PendingIntent
import android.content.Intent
import android.os.Bundle
import android.os.Process
import android.service.notification.StatusBarNotification
import android.view.accessibility.AccessibilityEvent
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class SensitiveNotificationsTest {
  private val context = RuntimeEnvironment.getApplication()
  private val redacted = "Sensitive notification content hidden"
  private val time = 1_700_000_000_000L

  @After
  fun disconnect() {
    NotificationList.onDisconnected()
  }

  private fun original(): Notification {
    val intent = PendingIntent.getActivity(context, 0, Intent(), PendingIntent.FLAG_IMMUTABLE)
    return Notification.Builder(context, "codes")
      .setWhen(time)
      .setContentTitle("Bank")
      .setContentText("Your code is 123456")
      .setStyle(Notification.BigTextStyle().bigText("Your code is 123456. Don't share it."))
      .addAction(Notification.Action.Builder(null, "Copy code", intent).build())
      .build()
  }

  /** The notification as Android gives it to an untrusted listener. */
  private fun hidden(): Notification {
    val notification = original()
    notification.extras.putCharSequence(Notification.EXTRA_TITLE, "Bank app")
    notification.extras.putCharSequence(Notification.EXTRA_TEXT, redacted)
    notification.extras.putCharSequence(Notification.EXTRA_BIG_TEXT, redacted)
    notification.extras.putCharSequence(Notification.EXTRA_TITLE_BIG, "")
    notification.actions.forEach { it.title = "" }
    return notification
  }

  private fun posted(notification: Notification) =
    @Suppress("DEPRECATION")
    StatusBarNotification("com.example.bank", "com.example.bank", 7, null, 0, 0, 0, notification, Process.myUserHandle(), 0L)

  @Test
  fun hiddenText_isFound_andPutBack() {
    assertTrue(SensitiveNotifications.isRedacted(hidden().extras, redacted))
    assertFalse(SensitiveNotifications.isRedacted(original().extras, redacted))
    // A notification hidden in the event too has nothing to keep.
    assertNull(SensitiveNotifications.textOf(hidden(), redacted))

    val text = SensitiveNotifications.textOf(original(), redacted)
    assertNotNull(text)
    val listed = hidden()
    SensitiveNotifications.putBack(listed, text!!)
    val entry = NotificationEntry.from(posted(listed), "Bank app")
    assertEquals("Bank", entry.title.toString())
    assertEquals("Your code is 123456. Don't share it.", entry.text.toString())
    assertEquals("Copy code", listed.actions.single().title)
  }

  @Test
  fun cache_keepsAtMostItsSize_andForgetsOldText() {
    val cache = SensitiveNotifications.Cache(maxSize = 2, maxAgeMillis = 1_000)
    val text = SensitiveNotifications.Text(Bundle(), emptyList())
    cache.put("a", 1, "c", text, now = 0)
    cache.put("a", 2, "c", text, now = 100)
    cache.put("a", 3, "c", text, now = 200)
    assertEquals(2, cache.size)
    assertNull(cache.get("a", 1, "c", now = 200))
    assertNotNull(cache.get("a", 2, "c", now = 200))
    // Another channel or app is another notification.
    assertNull(cache.get("a", 2, "other", now = 200))
    assertNull(cache.get("b", 2, "c", now = 200))
    assertNull(cache.get("a", 2, "c", now = 1_101))
    assertNotNull(cache.get("a", 3, "c", now = 1_101))
    assertEquals(1, cache.size)
  }

  @Test
  fun theListShowsTheTextOfTheAccessibilityEvent() {
    NotificationList.onConnected(arrayOf(posted(hidden())), null)
    assertEquals(redacted, NotificationList.items(context).single().entries.single().text.toString())

    @Suppress("DEPRECATION")
    val event =
      AccessibilityEvent.obtain(AccessibilityEvent.TYPE_NOTIFICATION_STATE_CHANGED).apply {
        packageName = "com.example.bank"
        parcelableData = original()
      }
    SensitiveNotifications.onAccessibilityEvent(context, event)

    val entry = NotificationList.items(context).single().entries.single()
    assertEquals("Bank", entry.title.toString())
    assertEquals("Your code is 123456. Don't share it.", entry.text.toString())
  }
}
