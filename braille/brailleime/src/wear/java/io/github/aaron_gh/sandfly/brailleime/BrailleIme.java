/*
 * Copyright (C) 2023 Google Inc.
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

package io.github.aaron_gh.sandfly.brailleime;

import android.content.Context;
import io.github.aaron_gh.sandfly.braille.interfaces.BrailleDisplayForBrailleIme;
import io.github.aaron_gh.sandfly.braille.interfaces.BrailleImeForBrailleDisplay;
import io.github.aaron_gh.sandfly.braille.interfaces.SandFlyForBrailleCommon;
import io.github.aaron_gh.sandfly.braille.interfaces.SandFlyForBrailleIme;

/** A stub implementation of BrailleIme. */
public class BrailleIme {

  public static void initialize(
      Context context,
      SandFlyForBrailleIme sandFlyForBrailleIme,
      SandFlyForBrailleCommon sandFlyForBrailleCommon,
      BrailleDisplayForBrailleIme brailleDisplayForBrailleIme) {
    // Stub
  }

  public static void shutdown() {
    // Stub
  }

  public static BrailleImeForBrailleDisplay accessibilityTypingForBrailleDisplay() {
    return null;
  }

  public static final int TYPING_NONE = 0;
  public static final int TYPING_FROM_SCREEN = 1;
  public static final int TYPING_FROM_DISPLAY = 2;

  public static int accessibilityTypingInput(long eventTime) {
    return TYPING_NONE;
  }
}
