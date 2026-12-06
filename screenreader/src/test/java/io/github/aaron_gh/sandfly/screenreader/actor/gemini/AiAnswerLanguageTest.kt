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

package io.github.aaron_gh.sandfly.screenreader.actor.gemini

import android.content.Context
import android.content.SharedPreferences
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.AiAnswerLanguage.Subject
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class AiAnswerLanguageTest {
  private lateinit var prefs: SharedPreferences

  @Before
  fun setUp() {
    prefs = RuntimeEnvironment.getApplication().getSharedPreferences("answer_language_test", Context.MODE_PRIVATE)
    prefs.edit().clear().commit()
  }

  @Test
  fun deviceLanguageNamesTheDeviceLanguageInEnglish() {
    assertEquals("German", AiAnswerLanguage.phrase(AiAnswerLanguage.DEVICE, Subject.SCREEN, Locale.GERMANY))
    assertEquals("German", AiAnswerLanguage.phrase(AiAnswerLanguage.DEVICE, Subject.QUESTION, Locale.GERMANY))
  }

  @Test
  fun languageOfTheQuestionOrTextFallsBackToTheDeviceLanguageForDescriptions() {
    assertEquals(
      "the language of the question",
      AiAnswerLanguage.phrase(AiAnswerLanguage.SOURCE, Subject.QUESTION, Locale.GERMANY),
    )
    assertEquals(
      "the language of the text on the screen, or German when the screen has no text",
      AiAnswerLanguage.phrase(AiAnswerLanguage.SOURCE, Subject.SCREEN, Locale.GERMANY),
    )
  }

  @Test
  fun aChosenLanguageIsNamedInEnglishForEverySubject() {
    for (subject in Subject.entries) {
      assertEquals("Persian", AiAnswerLanguage.phrase("fa", subject, Locale.GERMANY))
    }
  }

  @Test
  fun theSettingIsReadAndUnknownValuesMeanTheDeviceLanguage() {
    assertEquals(AiAnswerLanguage.DEVICE, AiAnswerLanguage.setting(prefs))
    AiAnswerLanguage.set(prefs, "fa")
    assertEquals("fa", AiAnswerLanguage.chosen(prefs))
    assertEquals("fa", AiAnswerLanguage.translationCode(prefs))
    AiAnswerLanguage.set(prefs, AiAnswerLanguage.SOURCE)
    assertNull(AiAnswerLanguage.chosen(prefs))
    prefs.edit().putString(AiAnswerLanguage.KEY, "not a language").commit()
    assertEquals(AiAnswerLanguage.DEVICE, AiAnswerLanguage.setting(prefs))
    AiAnswerLanguage.set(prefs, AiAnswerLanguage.DEVICE)
    assertNull(prefs.getString(AiAnswerLanguage.KEY, null))
  }
}
