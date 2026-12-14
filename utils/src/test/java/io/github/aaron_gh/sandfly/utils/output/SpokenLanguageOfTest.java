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

package io.github.aaron_gh.sandfly.utils.output;

import static org.junit.Assert.assertEquals;

import java.util.Locale;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/** {@link LanguageSwitch#spokenLanguageOf}, for text spoken on its own, such as a letter. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class SpokenLanguageOfTest {
  private static final Locale MONGOLIAN = Locale.forLanguageTag("mn-MN");
  // Every language has a voice, so languages found in text switch.
  private final LanguageSwitch.VoiceCheck everyVoice = language -> true;

  @Before
  public void setUp() {
    LanguageSwitch.setVoiceLanguage(MONGOLIAN);
    LanguageSwitch.setVoiceCheck(everyVoice);
  }

  @After
  public void tearDown() {
    LanguageSwitch.clearVoiceCheck(everyVoice);
    LanguageSwitch.setSwitches(/* languages= */ true, /* dialects= */ true);
    LanguageSwitch.setVoiceLanguage(Locale.getDefault());
  }

  @Test
  public void kanaIsSpokenInJapanese() {
    assertEquals("ja", LanguageSwitch.spokenLanguageOf("あ").getLanguage());
  }

  @Test
  public void letterOfTheVoicesScriptIsInTheVoicesLanguage() {
    assertEquals(MONGOLIAN, LanguageSwitch.spokenLanguageOf("ө"));
  }

  @Test
  public void withoutLanguageSwitchingEveryLetterIsInTheVoicesLanguage() {
    LanguageSwitch.setSwitches(/* languages= */ false, /* dialects= */ true);
    assertEquals(MONGOLIAN, LanguageSwitch.spokenLanguageOf("あ"));
  }
}
