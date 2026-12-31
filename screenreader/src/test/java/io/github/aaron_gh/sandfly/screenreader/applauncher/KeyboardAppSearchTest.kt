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

package io.github.aaron_gh.sandfly.screenreader.applauncher

import android.view.KeyCharacterMap
import android.view.KeyEvent
import io.github.aaron_gh.sandfly.screenreader.applauncher.KeyboardAppSearch.Key
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class KeyboardAppSearchTest {
  private fun classify(
    keyCode: Int,
    char: Int = 0,
    withShortcutKey: Boolean = false,
    isSystemKey: Boolean = false,
  ) = KeyboardAppSearch.classify(keyCode, char, withShortcutKey, isSystemKey)

  private fun classifyCommandLine(
    keyCode: Int,
    char: Int = 0,
    withShortcutKey: Boolean = false,
    isSystemKey: Boolean = false,
  ) = KeyboardAppSearch.classifyCommandLine(keyCode, char, withShortcutKey, isSystemKey)

  @Test
  fun lettersAndDigitsAreTyped() {
    assertEquals(Key.Letter('g'), classify(KeyEvent.KEYCODE_G, 'g'.code))
    assertEquals(Key.Letter('G'), classify(KeyEvent.KEYCODE_G, 'G'.code))
    assertEquals(Key.Letter('7'), classify(KeyEvent.KEYCODE_7, '7'.code))
    // Typed with AltGr, which isn't a shortcut key.
    assertEquals(Key.Letter('ą'), classify(KeyEvent.KEYCODE_A, 'ą'.code))
  }

  @Test
  fun otherCharactersAndDeadKeysAreTakenWithoutTyping() {
    assertEquals(Key.Ignore, classify(KeyEvent.KEYCODE_SPACE, ' '.code))
    assertEquals(Key.Ignore, classify(KeyEvent.KEYCODE_PERIOD, '.'.code))
    assertEquals(
      Key.Ignore,
      classify(KeyEvent.KEYCODE_GRAVE, 0x0300 or KeyCharacterMap.COMBINING_ACCENT),
    )
    assertEquals(Key.Ignore, classify(KeyEvent.KEYCODE_TAB))
    assertEquals(Key.Ignore, classify(KeyEvent.KEYCODE_DPAD_LEFT))
  }

  @Test
  fun keysOfTheSearch() {
    assertEquals(Key.Previous, classify(KeyEvent.KEYCODE_DPAD_UP))
    assertEquals(Key.Next, classify(KeyEvent.KEYCODE_DPAD_DOWN))
    assertEquals(Key.Open, classify(KeyEvent.KEYCODE_ENTER, '\n'.code))
    assertEquals(Key.Open, classify(KeyEvent.KEYCODE_NUMPAD_ENTER))
    assertEquals(Key.Delete, classify(KeyEvent.KEYCODE_DEL))
    assertEquals(Key.Close, classify(KeyEvent.KEYCODE_ESCAPE))
    assertEquals(Key.Close, classify(KeyEvent.KEYCODE_BACK, isSystemKey = true))
  }

  @Test
  fun shortcutsModifiersAndSystemKeysPass() {
    assertEquals(Key.Pass, classify(KeyEvent.KEYCODE_G, 'g'.code, withShortcutKey = true))
    assertEquals(Key.Pass, classify(KeyEvent.KEYCODE_DPAD_DOWN, withShortcutKey = true))
    assertEquals(Key.Pass, classify(KeyEvent.KEYCODE_ESCAPE, withShortcutKey = true))
    assertEquals(Key.Pass, classify(KeyEvent.KEYCODE_SHIFT_LEFT))
    assertEquals(Key.Pass, classify(KeyEvent.KEYCODE_ALT_RIGHT))
    assertEquals(Key.Pass, classify(KeyEvent.KEYCODE_VOLUME_UP, isSystemKey = true))
    assertEquals(Key.Close, classify(KeyEvent.KEYCODE_BACK, withShortcutKey = true, isSystemKey = true))
  }

  @Test
  fun commandLineTypesSpacesAndPunctuation() {
    assertEquals(Key.Letter('c'), classifyCommandLine(KeyEvent.KEYCODE_C, 'c'.code))
    assertEquals(Key.Letter(' '), classifyCommandLine(KeyEvent.KEYCODE_SPACE, ' '.code))
    assertEquals(Key.Letter('.'), classifyCommandLine(KeyEvent.KEYCODE_PERIOD, '.'.code))
    assertEquals(Key.Letter('?'), classifyCommandLine(KeyEvent.KEYCODE_SLASH, '?'.code))
    assertEquals(
      Key.Ignore,
      classifyCommandLine(KeyEvent.KEYCODE_GRAVE, 0x0300 or KeyCharacterMap.COMBINING_ACCENT),
    )
    assertEquals(Key.Ignore, classifyCommandLine(KeyEvent.KEYCODE_TAB, '\t'.code))
    assertEquals(Key.Ignore, classifyCommandLine(KeyEvent.KEYCODE_DPAD_LEFT))
  }

  @Test
  fun commandLineKeys() {
    assertEquals(Key.Previous, classifyCommandLine(KeyEvent.KEYCODE_DPAD_UP))
    assertEquals(Key.Next, classifyCommandLine(KeyEvent.KEYCODE_DPAD_DOWN))
    assertEquals(Key.Open, classifyCommandLine(KeyEvent.KEYCODE_ENTER, '\n'.code))
    assertEquals(Key.Delete, classifyCommandLine(KeyEvent.KEYCODE_DEL))
    assertEquals(Key.Close, classifyCommandLine(KeyEvent.KEYCODE_ESCAPE))
    assertEquals(Key.Pass, classifyCommandLine(KeyEvent.KEYCODE_C, 'c'.code, withShortcutKey = true))
    assertEquals(Key.Pass, classifyCommandLine(KeyEvent.KEYCODE_VOLUME_UP, isSystemKey = true))
  }
}
