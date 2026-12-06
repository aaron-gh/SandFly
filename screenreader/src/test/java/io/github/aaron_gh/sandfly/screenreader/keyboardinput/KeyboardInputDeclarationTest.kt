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

package io.github.aaron_gh.sandfly.screenreader.keyboardinput

import android.view.KeyEvent
import java.io.StringReader
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.xmlpull.v1.XmlPullParserFactory

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class KeyboardInputDeclarationTest {

  @Test
  fun readsRules() {
    val declaration =
      parse(
        """
        <keyboard-input>
            <keys activity=".RemoteActivity" />
            <keys state="connected" background="true" />
            <keys activity="*" codes="DPAD_UP, KEYCODE_SPACE 131" />
            <unknown />
            <keys background="false" codes="f1" />
        </keyboard-input>
        """
      )

    assertEquals(
      listOf(
        KeyRule("com.example.remote.RemoteActivity", null, background = false, keyCodes = null),
        KeyRule(null, "connected", background = true, keyCodes = null),
        KeyRule(
          null,
          null,
          background = false,
          keyCodes = setOf(KeyEvent.KEYCODE_DPAD_UP, KeyEvent.KEYCODE_SPACE, KeyEvent.KEYCODE_F1),
        ),
        KeyRule(null, null, background = false, keyCodes = setOf(KeyEvent.KEYCODE_F1)),
      ),
      declaration.rules,
    )
    assertTrue(declaration.namesActivities)
  }

  @Test
  fun skipsRulesWithUnknownKeysOrBadBackground() {
    val declaration =
      parse(
        """
        <keyboard-input>
            <keys codes="F1 NOT_A_KEY" />
            <keys codes="0" />
            <keys codes="" />
            <keys background="yes" />
            <keys codes="F2" />
        </keyboard-input>
        """
      )

    assertEquals(
      listOf(KeyRule(null, null, background = false, keyCodes = setOf(KeyEvent.KEYCODE_F2))),
      declaration.rules,
    )
  }

  @Test
  fun matchesActivityStateAndBackground() {
    val declaration =
      parse(
        """
        <keyboard-input>
            <keys activity=".RemoteActivity" />
            <keys state="connected" background="true" codes="F5" />
            <keys activity=".GameActivity" background="true" codes="SPACE" />
        </keyboard-input>
        """
      )
    val remote = "com.example.remote.RemoteActivity"
    val game = "com.example.remote.GameActivity"

    assertEquals(KeyTarget.ALL, declaration.target(inFront = true, remote, null))
    assertEquals(KeyTarget.NONE, declaration.target(inFront = false, remote, null))
    assertEquals(
      KeyTarget(allKeys = true, keyCodes = setOf(KeyEvent.KEYCODE_F5)),
      declaration.target(inFront = true, remote, "connected"),
    )
    assertEquals(
      KeyTarget(keyCodes = setOf(KeyEvent.KEYCODE_F5)),
      declaration.target(inFront = false, remote, "connected"),
    )
    // A rule that names an activity applies only in front, background or not.
    assertEquals(
      KeyTarget(keyCodes = setOf(KeyEvent.KEYCODE_SPACE)),
      declaration.target(inFront = true, game, null),
    )
    assertEquals(KeyTarget.NONE, declaration.target(inFront = false, game, null))
  }

  @Test
  fun allKeysLeaveVolumeKeysUnlessNamed() {
    assertTrue(KeyTarget.ALL.takes(KeyEvent.KEYCODE_A))
    assertFalse(KeyTarget.ALL.takes(KeyEvent.KEYCODE_VOLUME_UP))
    assertFalse(KeyTarget.ALL.takes(KeyEvent.KEYCODE_VOLUME_DOWN))
    val withVolume = KeyTarget.ALL + KeyTarget(keyCodes = setOf(KeyEvent.KEYCODE_VOLUME_UP))
    assertTrue(withVolume.takes(KeyEvent.KEYCODE_VOLUME_UP))
    assertFalse(withVolume.takes(KeyEvent.KEYCODE_VOLUME_DOWN))
    assertTrue(withVolume.allKeys)
  }

  @Test
  fun keepsRulesBeforeMalformedXml() {
    val declaration = parse("<keyboard-input><keys codes=\"F1\" /><keys")

    assertEquals(1, declaration.rules.size)
  }

  @Test
  fun readsAtMostMaxRules() {
    val rules = (1..100).joinToString("") { "<keys codes=\"F1\" />" }
    val declaration = parse("<keyboard-input>$rules</keyboard-input>")

    assertEquals(KeyboardInputDeclaration.MAX_RULES, declaration.rules.size)
  }

  @Test
  fun keyCodesTakeNamesAndNumbers() {
    assertEquals(
      setOf(KeyEvent.KEYCODE_ENTER, KeyEvent.KEYCODE_ESCAPE),
      KeyboardInputDeclaration.keyCodes("enter\tKEYCODE_ESCAPE"),
    )
    assertNull(KeyboardInputDeclaration.keyCodes(" , "))
    assertNull(KeyboardInputDeclaration.keyCodes("99999"))
  }

  private fun parse(xml: String): KeyboardInputDeclaration {
    val parser = XmlPullParserFactory.newInstance().newPullParser()
    parser.setInput(StringReader(xml.trimIndent()))
    return KeyboardInputDeclaration.parse(parser, "com.example.remote")
  }
}
