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

import io.github.aaron_gh.sandfly.screenreader.actor.gemini.AiProvider
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import java.io.IOException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class CorrectFieldCommandTest {
  @Test
  fun promptAsksForACorrectionOfTheTextBetweenTripleQuotes() {
    val prompt = CorrectFieldCommand.prompt("Ths is wrong.\nSecond line")
    assertTrue(prompt.startsWith(CorrectFieldCommand.INSTRUCTIONS))
    assertTrue(prompt.endsWith("Text:\n\"\"\"Ths is wrong.\nSecond line\"\"\""))
    assertTrue(CorrectFieldCommand.INSTRUCTIONS.contains("in the language it is written in"))
    assertTrue(CorrectFieldCommand.INSTRUCTIONS.contains("Don't translate"))
  }

  @Test
  fun tripleQuotesInTheTextCantEndIt() {
    val prompt = CorrectFieldCommand.prompt("a \"\"\" b")
    assertTrue(prompt.endsWith("\"\"\"a ''' b\"\"\""))
  }

  @Test
  fun onDeviceAiGetsLonger() {
    assertEquals(120_000L, CorrectFieldCommand.timeoutMs(DictationSettings.AI_DEVICE))
    assertEquals(60_000L, CorrectFieldCommand.timeoutMs(AiProvider.GEMINI.id))
  }

  @Test
  fun onlyRateLimitAnswersTryTheNextKey() {
    assertEquals("quota", AiCorrections.rateLimitBody(DictationRequests.HttpException(429, "quota")))
    assertNull(AiCorrections.rateLimitBody(DictationRequests.HttpException(503, "busy")))
    assertNull(AiCorrections.rateLimitBody(IOException("timeout")))
  }

  @Test
  fun nothingIsSentWithoutAKnownServiceOrSandFlyProLicence() {
    val context = RuntimeEnvironment.getApplication()
    val prefs = SharedPreferencesUtils.getSharedPreferences(context)
    assertNull(AiCorrections.ask(context, prefs, "unknown", "prompt", 1_000))
    assertNull(AiCorrections.ask(context, prefs, AiProvider.SANDFLY_PRO.id, "prompt", 1_000))
  }
}
