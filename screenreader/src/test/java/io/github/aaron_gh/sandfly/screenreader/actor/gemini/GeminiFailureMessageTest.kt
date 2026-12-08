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

import io.github.aaron_gh.sandfly.screenreader.actor.gemini.GeminiFailure.Kind
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class GeminiFailureMessageTest {
  private val context = RuntimeEnvironment.getApplication()

  @Test
  fun httpErrorFromGeminiNamesGemini() {
    assertEquals(
      "Gemini couldn't answer, error 400.",
      GeminiFailure(Kind.OTHER, statusCode = 400).userMessage(context),
    )
  }

  @Test
  fun httpErrorFromAnotherServiceNamesTheAiService() {
    assertEquals(
      "The AI service couldn't answer, error 400.",
      GeminiFailure(Kind.OTHER, statusCode = 400).fromAiService().userMessage(context),
    )
    assertEquals(
      "The AI service couldn't answer, error 400: Image input is not supported.",
      GeminiFailure(Kind.OTHER, statusCode = 400, message = "Image input is not supported.")
        .fromAiService()
        .userMessage(context),
    )
  }
}
