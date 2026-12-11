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

package io.github.aaron_gh.sandfly.screenreader.utils

import android.content.Context
import android.content.SharedPreferences
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.individualfeedback.IndividualFeedbackSettings
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class TimeAnnouncementTest {
  private lateinit var context: Context
  private lateinit var prefs: SharedPreferences

  @Before
  fun setUp() {
    context = RuntimeEnvironment.getApplication()
    prefs = SharedPreferencesUtils.getSharedPreferences(context)
  }

  @After
  fun tearDown() {
    prefs
      .edit()
      .remove(TimeAnnouncement.PREF_TEXT_BEFORE)
      .remove(TimeAnnouncement.PREF_TEXT_AFTER)
      .remove(TimeAnnouncement.PREF_SOUND)
      .commit()
  }

  @Test
  fun textGoesBeforeAndAfterTheTime() {
    assertEquals("It is 2:05 PM now", TimeAnnouncement.text(" It is ", "2:05 PM", "now ").toString())
  }

  @Test
  fun blankTextIsLeftOut() {
    assertEquals("2:05 PM", TimeAnnouncement.text(null, "2:05 PM", "  ").toString())
    assertEquals("2:05 PM o'clock", TimeAnnouncement.text("", "2:05 PM", "o'clock").toString())
  }

  @Test
  fun withNothingSet_theTimeIsSpokenAloneWithoutASound() {
    val part = TimeAnnouncement.feedback(context, prefs, "2:05 PM").build()
    assertEquals("2:05 PM", part.speech()!!.text().toString())
    assertNull(part.sound())
  }

  @Test
  fun theChosenSoundPlaysWithTheTime() {
    prefs
      .edit()
      .putString(TimeAnnouncement.PREF_TEXT_BEFORE, "Time")
      .putString(TimeAnnouncement.PREF_SOUND, "chime_up")
      .commit()
    val part = TimeAnnouncement.feedback(context, prefs, "2:05 PM").build()
    assertEquals("Time 2:05 PM", part.speech()!!.text().toString())
    assertEquals(R.raw.chime_up, part.sound()!!.resourceId())
  }

  @Test
  fun aSoundThatNoLongerExists_playsNothing() {
    prefs.edit().putString(TimeAnnouncement.PREF_SOUND, "no_such_sound").commit()
    assertNull(TimeAnnouncement.feedback(context, prefs, "2:05 PM").build().sound())
  }

  @Test
  fun theChoicesAreSoundsWithAFileOfTheirOwn() {
    val choices = TimeAnnouncement.soundChoices(context).map { it.key }
    assertTrue("focus" in choices)
    assertTrue("complete" in choices)
    assertFalse(IndividualFeedbackSettings.UNLOCK in choices)
  }
}
