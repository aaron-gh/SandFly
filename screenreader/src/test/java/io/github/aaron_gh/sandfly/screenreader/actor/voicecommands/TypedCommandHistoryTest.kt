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

package io.github.aaron_gh.sandfly.screenreader.actor.voicecommands

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TypedCommandHistoryTest {
  @After
  fun tearDown() {
    TypedCommandHistory.clear()
  }

  @Test
  fun addKeepsTheLastCommandsWithoutCopies() {
    val list = mutableListOf<String>()
    TypedCommandHistory.add(list, " call Anna ", max = 3)
    TypedCommandHistory.add(list, "", max = 3)
    TypedCommandHistory.add(list, "open Telegram", max = 3)
    TypedCommandHistory.add(list, "call Anna", max = 3)
    assertEquals(listOf("open Telegram", "call Anna"), list)
    TypedCommandHistory.add(list, "next heading", max = 3)
    TypedCommandHistory.add(list, "read from top", max = 3)
    assertEquals(listOf("call Anna", "next heading", "read from top"), list)
  }

  @Test
  fun historyKeepsTwentyCommands() {
    for (i in 1..25) TypedCommandHistory.add("command $i")
    val commands = TypedCommandHistory.commands
    assertEquals(TypedCommandHistory.MAX, commands.size)
    assertEquals("command 6", commands.first())
    assertEquals("command 25", commands.last())
  }

  @Test
  fun recallMovesThroughCommandsAsAShellDoes() {
    val recall = TypedCommandRecall { listOf("first", "second", "third") }
    recall.reset()
    assertNull(recall.next())
    assertEquals("third", recall.previous())
    assertEquals("second", recall.previous())
    assertEquals("first", recall.previous())
    assertEquals("first", recall.previous())
    assertEquals("second", recall.next())
    assertEquals("third", recall.next())
    assertEquals("", recall.next())
    assertNull(recall.next())
    assertEquals("third", recall.previous())
  }

  @Test
  fun recallWithoutCommands() {
    val recall = TypedCommandRecall { emptyList() }
    recall.reset()
    assertNull(recall.previous())
    assertNull(recall.next())
  }

  @Test
  fun resetTakesTheCommandsTypedSince() {
    val commands = mutableListOf("first")
    val recall = TypedCommandRecall { commands.toList() }
    recall.reset()
    assertEquals("first", recall.previous())
    commands += "second"
    recall.reset()
    assertEquals("second", recall.previous())
  }
}
