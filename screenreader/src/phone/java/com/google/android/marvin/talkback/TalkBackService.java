/*
 * Copyright (C) 2017 The Android Open Source Project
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

package com.google.android.marvin.talkback;

/** An {@link AccessibilityService} that provides spoken, haptic, and audible feedback. */
public class TalkBackService extends io.github.aaron_gh.sandfly.screenreader.SandFlyService {

  @Override
  public void onCreate() {
    super.onCreate();
    // Proofreading and the braille keyboard use the SandFly keyboard's downloaded dictionary.
    io.github.aaron_gh.sandfly.utils.SpellChecker.setLocalChecker(
        new io.github.aaron_gh.sandfly.screenreader.keyboard.SandFlySpelling.Proofreading(this));
    // So do the word suggestions of the braille keyboard.
    io.github.aaron_gh.sandfly.screenreader.keyboard.BrailleWordSource.setInstance(
        io.github.aaron_gh.sandfly.screenreader.keyboard.BrailleKeyboardWords.INSTANCE);
  }

  @Override
  public void onDestroy() {
    io.github.aaron_gh.sandfly.utils.SpellChecker.setLocalChecker(null);
    io.github.aaron_gh.sandfly.screenreader.keyboard.BrailleWordSource.setInstance(null);
    super.onDestroy();
  }
}
