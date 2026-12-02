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

package com.google.android.accessibility.utils.output;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class ReplacesEarlierTextTest {

  private static boolean replaces(int group, boolean interruptsItsGroup) {
    return SpeechControllerImpl.replacesEarlierText(group, interruptsItsGroup);
  }

  @Test
  public void commandResult_thatInterruptsItsGroup_replacesTheEarlierOne() {
    assertTrue(replaces(SpeechController.UTTERANCE_GROUP_COMMAND_FEEDBACK, true));
  }

  @Test
  public void popup_thatInterruptsItsGroup_replacesTheEarlierOne() {
    assertTrue(replaces(SpeechController.UTTERANCE_GROUP_POPUPS, true));
  }

  @Test
  public void pastedOrCutText_doesNotStopTheVoice() {
    assertFalse(replaces(SpeechController.UTTERANCE_GROUP_TEXT_SELECTION, true));
  }

  @Test
  public void commandResult_thatDoesNotInterruptItsGroup_replacesNothing() {
    assertFalse(replaces(SpeechController.UTTERANCE_GROUP_COMMAND_FEEDBACK, false));
    assertFalse(replaces(SpeechController.UTTERANCE_GROUP_POPUPS, false));
  }
}
