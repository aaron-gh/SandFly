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

package com.google.android.accessibility.talkback.recognition

import android.app.Activity
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import androidx.core.content.edit
import com.google.android.accessibility.talkback.R
import com.google.android.accessibility.utils.SharedPreferencesUtils
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class PictureDescriptionActivityTest {
  private val prefs =
    SharedPreferencesUtils.getSharedPreferences(RuntimeEnvironment.getApplication())

  @Test
  fun checkBoxShowsTheSetting() {
    prefs.edit { putBoolean(PictureFraming.GUIDANCE_PREF, true) }
    val controller = Robolectric.buildActivity(PictureDescriptionActivity::class.java).setup()
    assertTrue(framing(controller.get()).isChecked)
    controller.pause().stop().destroy()
  }

  @Test
  fun checkBoxTurnsTheSettingOnAndOff() {
    prefs.edit { putBoolean(PictureFraming.GUIDANCE_PREF, false) }
    val controller = Robolectric.buildActivity(PictureDescriptionActivity::class.java).setup()
    val box = framing(controller.get())
    assertFalse(box.isChecked)
    box.performClick()
    assertTrue(PictureFraming.isOn(prefs))
    box.performClick()
    assertFalse(PictureFraming.isOn(prefs))
    controller.pause().stop().destroy()
  }

  @Test
  fun checkBoxFollowsAChangeMadeWhileTheScreenIsInTheBackground() {
    prefs.edit { putBoolean(PictureFraming.GUIDANCE_PREF, false) }
    val controller = Robolectric.buildActivity(PictureDescriptionActivity::class.java).setup()
    controller.pause()
    prefs.edit { putBoolean(PictureFraming.GUIDANCE_PREF, true) }
    controller.resume()
    assertTrue(framing(controller.get()).isChecked)
    controller.pause().stop().destroy()
  }

  private fun framing(activity: Activity): CheckBox {
    val box =
      descendants(activity.window.decorView).filterIsInstance<CheckBox>().firstOrNull {
        it.text == activity.getString(R.string.title_pref_picture_framing_guidance)
      }
    assertNotNull(box)
    return box!!
  }

  private fun descendants(view: View): Sequence<View> = sequence {
    yield(view)
    if (view is ViewGroup) {
      for (index in 0 until view.childCount) yieldAll(descendants(view.getChildAt(index)))
    }
  }
}
