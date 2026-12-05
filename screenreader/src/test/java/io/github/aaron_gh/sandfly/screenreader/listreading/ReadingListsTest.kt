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

package io.github.aaron_gh.sandfly.screenreader.listreading

import android.content.Context
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ReadingListsTest {
  private val context: Context = RuntimeEnvironment.getApplication()

  private val chat =
    ReadingList("com.zhiliaoapp.musically", "com.zhiliaoapp.musically:id/chat", "androidx.recyclerview.widget.RecyclerView", emptyList(), "chat")
  private val noId =
    ReadingList("com.example", null, "android.widget.ListView", listOf("android.widget.FrameLayout#", "android.widget.LinearLayout#com.example:id/root"), null)

  @Before
  @After
  fun clear() {
    context.getSharedPreferences(ReadingLists.FILE, Context.MODE_PRIVATE).edit().clear().commit()
  }

  @Test
  fun listsAreSavedAndReadBack() {
    val parsed = ReadingLists.parse(ReadingLists.serialize(listOf(chat, noId)))
    assertEquals(listOf(chat, noId), parsed)
  }

  @Test
  fun theNameDoesntMakeAnotherList() {
    assertTrue(chat.sameAs(chat.copy(name = "other")))
    assertFalse(noId.sameAs(noId.copy(ancestors = listOf("android.widget.FrameLayout#"))))
    // With a resource ID, the nodes above don't matter.
    assertTrue(chat.sameAs(chat.copy(ancestors = listOf("x#"))))
  }

  @Test
  fun addRemoveAndFind() {
    val version = ReadingLists.version
    assertTrue(ReadingLists.add(context, chat))
    assertNotEquals(version, ReadingLists.version)
    ReadingLists.add(context, noId)
    // Adding it again moves it first without a second entry.
    ReadingLists.add(context, chat.copy(name = "renamed"))
    assertEquals(listOf("renamed", null), ReadingLists.lists(context).map { it.name })
    assertEquals("renamed", ReadingLists.find(context, chat)?.name)
    assertTrue(ReadingLists.remove(context, chat))
    assertFalse(ReadingLists.remove(context, chat))
    assertNull(ReadingLists.find(context, chat))
    assertEquals(1, ReadingLists.removeAll(context))
    assertTrue(ReadingLists.lists(context).isEmpty())
  }

  @Test
  fun aFileChangedElsewhereIsReadAgain() {
    ReadingLists.add(context, chat)
    context
      .getSharedPreferences(ReadingLists.FILE, Context.MODE_PRIVATE)
      .edit()
      .putString("lists", ReadingLists.serialize(listOf(noId)))
      .commit()
    assertEquals(listOf(noId), ReadingLists.lists(context))
  }

  @Test
  fun badEntriesAreLeftOut() {
    assertTrue(ReadingLists.parse("not json").isEmpty())
    assertEquals(1, ReadingLists.parse("""[{"class":"x"},{"package":"a"},5]""").size)
  }
}
