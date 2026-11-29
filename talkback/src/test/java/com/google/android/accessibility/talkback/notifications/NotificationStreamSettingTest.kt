/*
 * Copyright 2026 Backtalk contributors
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

package com.google.android.accessibility.talkback.notifications

import android.content.Context
import android.media.AudioAttributes
import com.google.android.accessibility.talkback.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class NotificationStreamSettingTest {
  private val app = RuntimeEnvironment.getApplication()

  @Test
  fun notificationsPlayAtTheSpeechVolumeUntilAnotherIsChosen() {
    val prefs = app.getSharedPreferences("notification-stream", Context.MODE_PRIVATE)
    assertEquals(NotificationStream.SPEECH, NotificationSettings.read(prefs).stream)
    assertNull(NotificationSettings.read(prefs).stream.usage)

    prefs.edit().putString(NotificationSettings.Companion.Keys.STREAM, "ALARM").commit()
    assertEquals(NotificationStream.ALARM, NotificationSettings.read(prefs).stream)
    assertEquals(AudioAttributes.USAGE_ALARM, NotificationSettings.read(prefs).stream.usage)

    prefs.edit().putString(NotificationSettings.Companion.Keys.STREAM, "unknown").commit()
    assertEquals(NotificationStream.SPEECH, NotificationSettings.read(prefs).stream)
  }

  @Test
  fun everyChoiceIsAVolume() {
    val values = app.resources.getStringArray(R.array.notification_stream_values).toList()
    assertEquals(NotificationStream.entries.map { it.name }, values)
    assertEquals(values.size, app.resources.getStringArray(R.array.notification_stream_entries).size)
  }
}
