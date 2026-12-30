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

package io.github.aaron_gh.sandfly.screenreader.dictation

import android.content.ComponentName
import android.content.Intent
import android.content.IntentFilter
import android.provider.Settings
import android.speech.RecognitionService
import android.speech.RecognizerIntent
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper
import org.robolectric.shadows.ShadowSpeechRecognizer

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class GoogleLanguageSwitchTest {
  /** The intent that starts recognition with [service] and [switchLanguages]. */
  private fun startIntent(service: ComponentName?, switchLanguages: List<String>): Intent {
    ContinuousRecognition(
        RuntimeEnvironment.getApplication(),
        service,
        onDone = {},
        onFailed = {},
        language = Locale.US,
        switchLanguages = switchLanguages,
      )
      .start()
    ShadowLooper.idleMainLooper()
    return shadowOf(ShadowSpeechRecognizer.getLatestSpeechRecognizer()).lastRecognizerIntent
  }

  @Test
  fun google_switchesAmongTheLanguages() {
    val intent = startIntent(DictationSettings.GOOGLE_SERVICE, listOf("en-US", "fil-PH"))
    assertEquals(
      RecognizerIntent.LANGUAGE_SWITCH_BALANCED,
      intent.getStringExtra(RecognizerIntent.EXTRA_ENABLE_LANGUAGE_SWITCH),
    )
    assertEquals(
      arrayListOf("en-US", "fil-PH"),
      intent.getStringArrayListExtra(RecognizerIntent.EXTRA_LANGUAGE_SWITCH_ALLOWED_LANGUAGES),
    )
    assertEquals("en-US", intent.getStringExtra(RecognizerIntent.EXTRA_LANGUAGE))
  }

  @Test
  fun google_doesNotSwitchWithOneLanguage() {
    val intent = startIntent(DictationSettings.GOOGLE_SERVICE, listOf("en-US"))
    assertFalse(intent.hasExtra(RecognizerIntent.EXTRA_ENABLE_LANGUAGE_SWITCH))
    assertFalse(intent.hasExtra(RecognizerIntent.EXTRA_LANGUAGE_SWITCH_ALLOWED_LANGUAGES))
  }

  @Test
  fun androidRecognition_doesNotSwitch() {
    val packages = shadowOf(RuntimeEnvironment.getApplication().packageManager)
    packages.addServiceIfNotPresent(DictationSettings.GOOGLE_SERVICE)
    packages.addIntentFilterForService(
      DictationSettings.GOOGLE_SERVICE,
      IntentFilter(RecognitionService.SERVICE_INTERFACE),
    )
    Settings.Secure.putString(
      RuntimeEnvironment.getApplication().contentResolver,
      "voice_recognition_service",
      DictationSettings.GOOGLE_SERVICE.flattenToString(),
    )
    val intent = startIntent(null, listOf("en-US", "fil-PH"))
    assertFalse(intent.hasExtra(RecognizerIntent.EXTRA_ENABLE_LANGUAGE_SWITCH))
  }

  @Test
  @Config(sdk = [33])
  fun google_doesNotSwitchBeforeAndroid14() {
    val intent = startIntent(DictationSettings.GOOGLE_SERVICE, listOf("en-US", "fil-PH"))
    assertFalse(intent.hasExtra(RecognizerIntent.EXTRA_ENABLE_LANGUAGE_SWITCH))
  }
}
