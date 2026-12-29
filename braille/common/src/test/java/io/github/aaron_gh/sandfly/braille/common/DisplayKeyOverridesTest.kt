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

package io.github.aaron_gh.sandfly.braille.common

import io.github.aaron_gh.sandfly.braille.common.DisplayKeyOverrides.NONE
import io.github.aaron_gh.sandfly.braille.common.DisplayKeyOverrides.backspaceChordKey
import io.github.aaron_gh.sandfly.braille.common.DisplayKeyOverrides.chordKey
import io.github.aaron_gh.sandfly.braille.common.DisplayKeyOverrides.commandKey
import io.github.aaron_gh.sandfly.braille.common.DisplayKeyOverrides.commandTarget
import io.github.aaron_gh.sandfly.braille.common.DisplayKeyOverrides.screenReaderTarget
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DisplayKeyOverridesTest {
  // Commands without Space chords in DisplayChords.
  private val back = 800
  private val home = 801

  // BrailleInputEvent commands, and the separate keys that stand in for some of them.
  // DisplayKeysTest checks the separate keys against BrailleInputEvent.
  private val itemNext = 4
  private val panUp = 5
  private val panDown = 6
  private val enter = 70
  private val delete = 71
  private val panUpKey = 204
  private val panDownKey = 205
  private val deleteKey = 206
  private val enterKey = 207

  @Test
  fun nothingSavedKeepsTheDefaults() {
    val overrides = DisplayKeyOverrides.parse(null)
    assertTrue(overrides.isEmpty)
    assertEquals(commandTarget(back), overrides.resolve(commandKey(back)))
    assertEquals(NONE, overrides.resolve(chordKey(0b100001)))
    assertNull(overrides.get(commandKey(back)))
    assertEquals(listOf(commandKey(back)), overrides.keysFor(commandTarget(back)))
    assertFalse(overrides.isChanged(commandTarget(back)))
  }

  @Test
  fun assigningAChordMovesTheCommandOffItsOwnKey() {
    val overrides = DisplayKeyOverrides.parse(null)
    overrides.assign(commandTarget(back), chordKey(0b10010))

    assertEquals(commandTarget(back), overrides.resolve(chordKey(0b10010)))
    assertEquals(NONE, overrides.resolve(commandKey(back)))
    assertEquals(listOf(chordKey(0b10010)), overrides.keysFor(commandTarget(back)))
    assertTrue(overrides.isChanged(commandTarget(back)))
  }

  @Test
  fun assigningAnotherCommandsKeyTakesItFromThatCommand() {
    val overrides = DisplayKeyOverrides.parse(null)
    overrides.assign(commandTarget(back), commandKey(home))

    assertEquals(commandTarget(back), overrides.resolve(commandKey(home)))
    assertEquals(NONE, overrides.resolve(commandKey(back)))
    assertEquals(emptyList<String>(), overrides.keysFor(commandTarget(home)))
  }

  @Test
  fun assigningTheOwnKeyBackRemovesTheOverride() {
    val overrides = DisplayKeyOverrides.parse(null)
    overrides.assign(commandTarget(back), chordKey(0x42))
    overrides.assign(commandTarget(back), commandKey(back))

    assertEquals(commandTarget(back), overrides.resolve(commandKey(back)))
    assertEquals(NONE, overrides.resolve(chordKey(0x42)))
    assertTrue(overrides.isEmpty)
  }

  @Test
  fun screenReaderCommandsHaveNoKeysUntilAssigned() {
    val overrides = DisplayKeyOverrides.parse(null)
    val menu = screenReaderTarget("KEYCOMBO:open_menu")
    assertEquals(emptyList<String>(), overrides.keysFor(menu))

    overrides.assign(menu, chordKey(0x3F))
    assertEquals(menu, overrides.resolve(chordKey(0x3F)))
    assertEquals(listOf(chordKey(0x3F)), overrides.keysFor(menu))

    overrides.reset(menu)
    assertTrue(overrides.isEmpty)
  }

  @Test
  fun resetGivesBackTheOwnKeyAndReleasesAssignedKeys() {
    val overrides = DisplayKeyOverrides.parse(null)
    overrides.assign(commandTarget(back), commandKey(home))
    overrides.assign(commandTarget(home), chordKey(0b1011))

    overrides.reset(commandTarget(back))

    assertEquals(commandTarget(back), overrides.resolve(commandKey(back)))
    assertEquals(commandTarget(home), overrides.resolve(commandKey(home)))
    assertEquals(commandTarget(home), overrides.resolve(chordKey(0b1011)))
  }

  @Test
  fun resetTakesTheOwnKeyBackFromTheCommandItWasMovedTo() {
    val overrides = DisplayKeyOverrides.parse(null)
    overrides.assign(commandTarget(back), chordKey(0b100100))
    overrides.assign(commandTarget(home), commandKey(back))

    assertEquals(commandTarget(home), overrides.targetLosingKeyOnReset(commandTarget(back)))
    overrides.reset(commandTarget(back))

    assertEquals(commandTarget(back), overrides.resolve(commandKey(back)))
    assertEquals(NONE, overrides.resolve(chordKey(0b100100)))
    assertEquals(emptyList<String>(), overrides.keysFor(commandTarget(home)))
  }

  @Test
  fun resetTakesNoKeyWhenTheOwnKeyRunsNothingOrItsCommand() {
    val overrides = DisplayKeyOverrides.parse(null)
    assertNull(overrides.targetLosingKeyOnReset(commandTarget(back)))

    overrides.assign(commandTarget(back), chordKey(0b100100))
    assertNull(overrides.targetLosingKeyOnReset(commandTarget(back)))

    val menu = screenReaderTarget("KEYCOMBO:open_menu")
    overrides.assign(menu, commandKey(home))
    assertNull(overrides.targetLosingKeyOnReset(menu))
    assertEquals(menu, overrides.targetLosingKeyOnReset(commandTarget(home)))
  }

  @Test
  fun savedTextReadsBack() {
    val overrides = DisplayKeyOverrides.parse(null)
    overrides.assign(commandTarget(back), chordKey(0xFF))
    overrides.assign(screenReaderTarget("a;b=c%d:é"), commandKey(home))

    val read = DisplayKeyOverrides.parse(overrides.serialize())

    assertEquals(commandTarget(back), read.resolve(chordKey(0xFF)))
    assertEquals(NONE, read.resolve(commandKey(back)))
    assertEquals(screenReaderTarget("a;b=c%d:é"), read.resolve(commandKey(home)))
    assertEquals(overrides.serialize(), read.serialize())
  }

  @Test
  fun malformedEntriesAreSkipped() {
    val read =
      DisplayKeyOverrides.parse(
        "v1;c90=s3;s0=c91;s256=c91;c012=c91;c-1=c91;x=c91;=c91;s7;s8=%zz;s9=c91;s9=c92;" +
          "c91=a%3A;s10=c91"
      )

    // Only s9 (first value kept) and s10 are valid; the rest are skipped.
    assertEquals(commandTarget(91), read.resolve(chordKey(9)))
    assertEquals(commandTarget(91), read.resolve(chordKey(10)))
    assertEquals(commandTarget(90), read.resolve(commandKey(90)))
    assertEquals(commandTarget(91), read.resolve(commandKey(91)))
    assertNull(read.get(chordKey(8)))
  }

  @Test
  fun otherVersionsAndOversizedTextAreIgnored() {
    assertTrue(DisplayKeyOverrides.parse("v3;s9=c91").isEmpty)
    assertTrue(DisplayKeyOverrides.parse("s9=c91").isEmpty)
    assertTrue(DisplayKeyOverrides.parse("").isEmpty)
    assertTrue(
      DisplayKeyOverrides.parse("v1;s9=c91" + ";".repeat(DisplayKeyOverrides.MAX_LENGTH)).isEmpty
    )
  }

  @Test
  fun entriesAreBounded() {
    val text = StringBuilder("v1")
    for (command in 0 until DisplayKeyOverrides.MAX_ENTRIES + 50) {
      text.append(";c").append(command).append("=-")
    }
    val read = DisplayKeyOverrides.parse(text.toString())
    assertEquals(NONE, read.resolve(commandKey(DisplayKeyOverrides.MAX_ENTRIES - 1)))
    assertEquals(
      commandTarget(DisplayKeyOverrides.MAX_ENTRIES),
      read.resolve(commandKey(DisplayKeyOverrides.MAX_ENTRIES)),
    )
  }

  @Test
  fun overlongScreenReaderValuesAreRejected() {
    val overrides = DisplayKeyOverrides.parse(null)
    overrides.assign(
      screenReaderTarget("x".repeat(DisplayKeyOverrides.MAX_VALUE_LENGTH + 1)),
      chordKey(1),
    )
    assertTrue(overrides.isEmpty)
  }

  @Test
  fun backspaceChordsRunNothingUntilAssignedAndReadBack() {
    val overrides = DisplayKeyOverrides.parse(null)
    assertEquals(NONE, overrides.resolve(backspaceChordKey(0b11)))
    assertEquals(0b11, DisplayKeyOverrides.backspaceChordDotsOf(backspaceChordKey(0b11)))
    assertEquals(0, DisplayKeyOverrides.chordDotsOf(backspaceChordKey(0b11)))
    assertEquals(0, DisplayKeyOverrides.backspaceChordDotsOf(chordKey(0b10010)))

    overrides.assign(commandTarget(back), backspaceChordKey(0b11))
    val read = DisplayKeyOverrides.parse(overrides.serialize())

    assertEquals(commandTarget(back), read.resolve(backspaceChordKey(0b11)))
    assertEquals(NONE, read.resolve(chordKey(0b10010)))
    assertEquals(listOf(backspaceChordKey(0b11)), read.keysFor(commandTarget(back)))
  }

  @Test
  fun separateKeysRunTheCommandTheyStandInForUntilAssigned() {
    val overrides = DisplayKeyOverrides.parse(null)
    assertEquals(panUp, DisplayKeyOverrides.defaultCommandOf(panUpKey))
    assertEquals(delete, DisplayKeyOverrides.defaultCommandOf(deleteKey))
    assertEquals(back, DisplayKeyOverrides.defaultCommandOf(back))
    assertEquals(commandTarget(panUp), overrides.resolve(commandKey(panUpKey)))
    assertEquals(
      listOf(commandKey(delete), commandKey(deleteKey)),
      overrides.keysFor(commandTarget(delete)),
    )
    assertFalse(overrides.isChanged(commandTarget(delete)))
    assertEquals(enter, DisplayKeyOverrides.defaultCommandOf(enterKey))
    assertEquals(
      listOf(commandKey(enter), commandKey(enterKey)),
      overrides.keysFor(commandTarget(enter)),
    )
  }

  @Test
  fun aSeparateKeyIsAssignedApartFromTheOtherKeysOfItsCommand() {
    val overrides = DisplayKeyOverrides.parse(null)
    overrides.assign(commandTarget(itemNext), commandKey(panDownKey))

    assertEquals(commandTarget(itemNext), overrides.resolve(commandKey(panDownKey)))
    assertEquals(commandTarget(panDown), overrides.resolve(commandKey(panDown)))
    assertEquals(listOf(commandKey(panDown)), overrides.keysFor(commandTarget(panDown)))
    assertTrue(overrides.isChanged(commandTarget(panDown)))

    overrides.reset(commandTarget(itemNext))
    assertEquals(commandTarget(panDown), overrides.resolve(commandKey(panDownKey)))
    assertTrue(overrides.isEmpty)
  }

  @Test
  fun resetGivesSeparateKeysBackToTheCommandTheyStandInFor() {
    val overrides = DisplayKeyOverrides.parse(null)
    overrides.assign(commandTarget(back), commandKey(deleteKey))

    assertEquals(listOf(commandKey(delete)), overrides.keysFor(commandTarget(delete)))
    assertEquals(commandTarget(back), overrides.targetLosingKeyOnReset(commandTarget(delete)))
    overrides.reset(commandTarget(delete))

    assertEquals(commandTarget(delete), overrides.resolve(commandKey(deleteKey)))
    assertEquals(NONE, overrides.resolve(commandKey(back)))
  }

  @Test
  fun assigningASeparateKeyBackToItsCommandRemovesTheOverride() {
    val overrides = DisplayKeyOverrides.parse(null)
    overrides.assign(commandTarget(back), commandKey(deleteKey))
    overrides.assign(commandTarget(delete), commandKey(deleteKey))

    assertEquals(commandTarget(delete), overrides.resolve(commandKey(deleteKey)))
    assertNull(overrides.get(commandKey(deleteKey)))
    // Assigning makes the key the only key of the command.
    assertEquals(NONE, overrides.resolve(commandKey(delete)))
  }

  @Test
  fun spaceChordsRunTheirDefaultCommands() {
    // Space with dots 1 2 runs Back (BrailleInputEvent.CMD_GLOBAL_BACK, 90).
    val overrides = DisplayKeyOverrides.parse(null)
    assertEquals(commandTarget(90), overrides.resolve(chordKey(0b11)))
    assertEquals(listOf(commandKey(90), chordKey(0b11)), overrides.keysFor(commandTarget(90)))

    overrides.assign(commandTarget(91), chordKey(0b11))
    assertEquals(commandTarget(91), overrides.resolve(chordKey(0b11)))
    assertEquals(listOf(commandKey(90)), overrides.keysFor(commandTarget(90)))
    overrides.reset(commandTarget(90))
    assertEquals(commandTarget(90), overrides.resolve(chordKey(0b11)))
  }

  @Test
  fun version1KeysOfACommandGiveItsSpaceChordsTheSameTarget() {
    val read = DisplayKeyOverrides.parse("v1;c90=c91;c4=-;s8=c90")
    assertEquals(commandTarget(91), read.resolve(chordKey(0b11)))
    // Space with dot 4 had a target of its own.
    assertEquals(commandTarget(90), read.resolve(chordKey(0b1000)))
    assertTrue(read.serialize().startsWith("v2;"))
  }

  @Test
  fun spaceChordsCanRunScreenReaderCommandsByDefault() {
    // Space with dots 4 5 presses Tab.
    val tab = screenReaderTarget("PRESS_KEY:TAB")
    val overrides = DisplayKeyOverrides.parse(null)
    assertEquals(tab, overrides.resolve(chordKey(0b11000)))
    assertEquals(listOf(chordKey(0b11000)), overrides.keysFor(tab))
    overrides.assign(commandTarget(back), chordKey(0b11000))
    assertEquals(emptyList<String>(), overrides.keysFor(tab))
    overrides.reset(tab)
    assertEquals(tab, overrides.resolve(chordKey(0b11000)))
  }
}
