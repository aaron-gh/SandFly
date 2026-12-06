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

package io.github.aaron_gh.sandfly.screenreader.translation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MixedScriptsTest {
  @Test
  fun englishItemWithArabicRole_keepsEnglish() {
    assertEquals("Sign in, ،", MixedScripts.majorityScriptText("Sign in, رابط، "))
    assertEquals("Settings، ، 3 5", MixedScripts.majorityScriptText("Settings، زر، 3 من 5"))
  }

  @Test
  fun arabicTextWithEnglishName_keepsArabic() {
    assertEquals("مرحبا بك في", MixedScripts.majorityScriptText("مرحبا بك في Chrome"))
  }

  @Test
  fun oneScript_null() {
    assertNull(MixedScripts.majorityScriptText("Hello world, 3 of 5"))
    assertNull(MixedScripts.majorityScriptText("مرحبا بالعالم"))
    assertNull(MixedScripts.majorityScriptText("123 !?"))
    assertNull(MixedScripts.majorityScriptText(""))
  }

  @Test
  fun noMajority_null() {
    assertNull(MixedScripts.majorityScriptText("abcd ابتث"))
  }

  @Test
  fun japaneseKanaAndHan_oneScript() {
    assertNull(MixedScripts.majorityScriptText("日本語のテキスト"))
    assertEquals("日本語のテキスト", MixedScripts.majorityScriptText("日本語のテキスト OK"))
  }
}
