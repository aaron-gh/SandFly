/*
 * Copyright 2027 SandFly contributors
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
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper
import org.robolectric.shadows.ShadowSpeechRecognizer

/** Block offensive words reaches Google speech recognition and Android speech recognition. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class OffensiveWordsTest {
  @Before
  fun addRecognitionService() {
    // Android speech recognition needs a recognition service chosen in Android's settings.
    val app = RuntimeEnvironment.getApplication()
    val packages = shadowOf(app.packageManager)
    packages.addServiceIfNotPresent(OTHER_SERVICE)
    packages.addIntentFilterForService(
      OTHER_SERVICE,
      IntentFilter(RecognitionService.SERVICE_INTERFACE),
    )
    Settings.Secure.putString(
      app.contentResolver,
      "voice_recognition_service",
      OTHER_SERVICE.flattenToString(),
    )
  }

  /** The intent that starts recognition with [service] and [blockOffensiveWords]. */
  private fun startIntent(service: ComponentName?, blockOffensiveWords: Boolean): Intent {
    ContinuousRecognition(
        RuntimeEnvironment.getApplication(),
        service,
        onDone = {},
        onFailed = {},
        blockOffensiveWords = blockOffensiveWords,
      )
      .start()
    ShadowLooper.idleMainLooper()
    return shadowOf(ShadowSpeechRecognizer.getLatestSpeechRecognizer()).lastRecognizerIntent
  }

  @Test
  fun androidRecognition_switchOff_doesNotMask() {
    val intent = startIntent(null, blockOffensiveWords = false)
    assertTrue(intent.hasExtra(RecognizerIntent.EXTRA_MASK_OFFENSIVE_WORDS))
    assertFalse(intent.getBooleanExtra(RecognizerIntent.EXTRA_MASK_OFFENSIVE_WORDS, true))
  }

  @Test
  fun androidRecognition_switchOn_masks() {
    val intent = startIntent(null, blockOffensiveWords = true)
    assertTrue(intent.getBooleanExtra(RecognizerIntent.EXTRA_MASK_OFFENSIVE_WORDS, false))
  }

  @Test
  fun google_switchOff_doesNotMask() {
    val intent = startIntent(DictationSettings.GOOGLE_SERVICE, blockOffensiveWords = false)
    assertFalse(intent.getBooleanExtra(RecognizerIntent.EXTRA_MASK_OFFENSIVE_WORDS, true))
  }

  @Test
  @Config(sdk = [32])
  fun androidRecognition_beforeAndroid13_hasNoExtra() {
    val intent = startIntent(null, blockOffensiveWords = false)
    assertFalse(intent.hasExtra(RecognizerIntent.EXTRA_MASK_OFFENSIVE_WORDS))
  }

  private companion object {
    val OTHER_SERVICE = ComponentName("com.example.recognizer", "com.example.recognizer.Service")
  }
}
