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

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.os.Handler;
import android.os.Looper;
import io.github.aaron_gh.sandfly.utils.output.VoiceProfiles.VoiceProfile;
import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

/** Which engine says emoji fragments when emoji have a voice profile of their own. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class EmojiVoiceTest {
  private static final VoiceProfile ENGLISH =
      new VoiceProfile("1", "English", "eloquence", "en-US", "", 100, 1f, 1f, false);
  private static final VoiceProfile BENGALI =
      new VoiceProfile("2", "Bengali", "google", "bn-IN", "", 100, 1f, 1f, false);

  private final ProfileVoice voice =
      new ProfileVoice(
          RuntimeEnvironment.getApplication(),
          new Handler(Looper.getMainLooper()),
          new ProfileVoice.Listener() {
            @Override
            public void onStart(String utteranceId) {}

            @Override
            public void onDone(String utteranceId, boolean success) {}
          },
          "EmojiVoiceTest");

  @After
  public void tearDown() {
    VoiceProfiles.setActive(null);
  }

  @Test
  public void emojiVoiceOfTheProfileInUse_isTheMainEngine() {
    VoiceProfiles.setActive(ENGLISH);
    voice.setProfile(ENGLISH, /* values= */ null);
    assertFalse(voice.isInUse());
    // Emoji in text in another language are not said by that language's voice.
    assertTrue(voice.isActiveVoice());
  }

  @Test
  public void emojiVoiceOfAnotherProfile_saysEmojiItself() {
    VoiceProfiles.setActive(BENGALI);
    voice.setProfile(ENGLISH, /* values= */ null);
    assertTrue(voice.isInUse());
    assertFalse(voice.isActiveVoice());
  }

  @Test
  public void noEmojiVoice_isNeither() {
    VoiceProfiles.setActive(ENGLISH);
    voice.setProfile(null, /* values= */ null);
    assertFalse(voice.isInUse());
    assertFalse(voice.isActiveVoice());
  }
}
