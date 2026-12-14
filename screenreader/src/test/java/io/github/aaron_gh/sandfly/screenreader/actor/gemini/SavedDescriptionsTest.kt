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

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Saved descriptions are found, kept within their limits, and kept across restarts. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SavedDescriptionsTest {
  @get:Rule val folder = TemporaryFolder()

  private var now = 1_000_000L
  private val file: File
    get() = File(folder.root, "saved.json")

  private fun store(maxEntries: Int = 100, maxTotalChars: Int = 100_000): SavedDescriptions =
    SavedDescriptions(
        fileProvider = { file },
        clock = { now },
        maxEntries = maxEntries,
        maxTotalChars = maxTotalChars,
        saveDelayMs = 0,
        useSaveDelayMs = 0,
      )
      .apply {
        load()
        awaitIdle()
      }

  /** Later than the time in which running a command again gets a new description. */
  private fun later() {
    now += SavedDescriptions.REPEAT_MS + 1
  }

  @Test
  fun aDescriptionIsFoundByItsKey_only() {
    val store = store()
    store.put("a", "A cat on a sofa.")

    assertEquals("A cat on a sofa.", store.find("a"))
    assertNull(store.find("b"))
  }

  @Test
  fun aNewDescriptionUnderTheSameKey_replacesTheOldOne() {
    val store = store()
    store.put("a", "A cat.")
    store.put("a", "A grey cat on a red sofa.")

    assertEquals(1, store.size())
    assertEquals("A grey cat on a red sofa.", store.find("a"))
  }

  @Test
  fun theSameKeyRightAfterASavedDescription_getsNone_soThatANewOneIsMade() {
    val store = store()
    store.put("a", "A cat.")
    assertEquals("A cat.", store.find("a"))

    // Run again at once: a new request, whose answer replaces the description.
    now += 5_000
    assertNull(store.find("a"))
    store.put("a", "A grey cat.")

    now += 5_000
    assertEquals("A grey cat.", store.find("a"))
    later()
    assertEquals("A grey cat.", store.find("a"))
  }

  @Test
  fun anotherKeyInBetween_endsTheRepeat() {
    val store = store()
    store.put("a", "A cat.")
    store.put("b", "A dog.")
    assertEquals("A cat.", store.find("a"))
    assertEquals("A dog.", store.find("b"))
    assertEquals("A cat.", store.find("a"))
  }

  @Test
  fun descriptionsAreKeptAcrossRestarts_withTheirUseCounts() {
    val first = store(maxEntries = 2)
    first.put("one", "One.")
    first.put("two", "Two.")
    first.find("one")
    later()
    first.find("one")
    first.saveNow()
    first.awaitIdle()
    assertTrue(file.exists())

    val second = store(maxEntries = 2)
    later()
    assertEquals("Two.", second.find("two"))
    later()
    assertEquals("One.", second.find("one"))
    // One was used most, so Two goes for a third description.
    second.put("three", "Three.")
    later()
    assertNull(second.find("two"))
    assertEquals("Three.", second.find("three"))
  }

  @Test
  fun whenFull_theLeastUsedDescriptionGoes_theOldestFirst_butNotTheNewest() {
    val store = store(maxEntries = 3)
    store.put("1", "One.")
    now++
    store.put("2", "Two.")
    now++
    store.put("3", "Three.")
    store.find("1")
    later()
    store.find("3")

    later()
    store.put("4", "Four.")
    assertEquals(3, store.size())
    assertNull(store.find("2"))

    // One and Three were used more than Four, but Four was just made: Four stays, until Five.
    later()
    store.find("4")
    later()
    store.find("1")
    later()
    store.find("3")
    later()
    store.find("1")
    later()
    store.find("3")
    later()
    store.put("5", "Five.")
    assertEquals(3, store.size())
    later()
    assertNull(store.find("4"))
    later()
    assertEquals("Five.", store.find("5"))
  }

  @Test
  fun descriptionsGoWhenTheyTakeTooManyCharacters() {
    val store = store(maxTotalChars = 25)
    store.put("1", "0123456789")
    now++
    store.put("2", "0123456789")
    now++
    store.put("3", "0123456789")

    assertEquals(2, store.size())
    assertNull(store.find("1"))
  }

  @Test
  fun anEmptyOrTooLongDescription_isNotSaved() {
    val store = store()
    store.put("1", "   ")
    store.put("2", "x".repeat(SavedDescriptions.MAX_TEXT_LENGTH + 1))
    assertEquals(0, store.size())
  }

  @Test
  fun beforeTheFileIsRead_nothingIsSavedOrFound() {
    val store = SavedDescriptions(fileProvider = { file }, clock = { now })
    store.put("1", "One.")
    assertNull(store.find("1"))
  }

  @Test
  fun whenTheFileCantBeReachedYet_theStoreStaysUnread_andTriesAgain() {
    var unlocked = false
    val store = SavedDescriptions(fileProvider = { if (unlocked) file else null }, clock = { now })
    store.load()
    store.awaitIdle()
    store.put("1", "One.")
    assertEquals(0, store.size())

    unlocked = true
    store.load()
    store.awaitIdle()
    store.put("1", "One.")
    assertEquals(1, store.size())
  }

  @Test
  fun clear_deletesTheDescriptionsAndTheFile_andTheStoreKeepsSaving() {
    val store = store()
    store.put("1", "One.")
    store.saveNow()
    store.awaitIdle()
    assertTrue(file.exists())

    store.clear()
    store.awaitIdle()
    assertFalse(file.exists())
    assertNull(store.find("1"))

    store.put("2", "Two.")
    assertEquals("Two.", store.find("2"))
  }

  @Test
  fun release_writesAndFreesTheDescriptions_andLoadReadsThemAgain() {
    val store = store()
    store.put("1", "One.")
    store.release()
    assertEquals(0, store.size())
    store.awaitIdle()

    store.load()
    store.awaitIdle()
    assertEquals("One.", store.find("1"))
  }

  @Test
  fun aBrokenFile_isReadAsEmpty() {
    file.writeText("{not json")
    val store = store()
    assertEquals(0, store.size())
    store.put("1", "One.")
    assertEquals("One.", store.find("1"))
  }
}
