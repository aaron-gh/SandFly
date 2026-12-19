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

package io.github.aaron_gh.sandfly.screenreader.shizuku

import android.content.ClipData
import android.content.Context
import android.os.Binder
import android.os.IBinder
import android.os.PersistableBundle
import android.os.SystemClock
import io.github.aaron_gh.sandfly.utils.ClipboardHistory
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.util.ReflectionHelpers

/** What the clipboard holds as Shizuku's watcher tells of it, and what goes into the history. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ShizukuClipboardTest {
  private val context: Context = RuntimeEnvironment.getApplication()

  private val watcher: IClipboardWatcher
    get() = ReflectionHelpers.getStaticField(ShizukuClipboard::class.java, "watcher")

  private fun sensitive(text: String) =
    ClipData.newPlainText(null, text).apply {
      description.extras =
        PersistableBundle().apply { putBoolean(ClipboardHistory.EXTRA_IS_SENSITIVE, true) }
    }

  private fun setWatching(watching: Boolean) {
    ReflectionHelpers.setStaticField(ShizukuClipboard::class.java, "watching", watching)
    ReflectionHelpers.setStaticField(ShizukuClipboard::class.java, "context", context)
  }

  @Before
  fun start() {
    ClipboardHistory.clear(context)
    ReflectionHelpers.setStaticField(ShizukuClipboard::class.java, "last", null)
    ReflectionHelpers.setStaticField(ClipboardHistory::class.java, "putBack", null)
    setWatching(true)
  }

  @After
  fun stop() {
    setWatching(true)
    ShizukuClipboard.linkTo(null)
    setWatching(false)
  }

  @Test
  fun nothingIsKnownBeforeTheFirstCopy() {
    assertNull(ShizukuClipboard.lastClip())
  }

  @Test
  fun aCopyGoesIntoTheHistoryAndIsTheClip() {
    watcher.onClipText("copied")
    watcher.onClip("copied", "<b>copied</b>", true, false)
    val clip = ShizukuClipboard.lastClip()!!
    assertEquals("copied", clip.text)
    assertEquals("<b>copied</b>", clip.html)
    assertTrue(clip.whole)
    assertEquals(listOf("copied"), ClipboardHistory.entries(context))
  }

  @Test
  fun aClipPutBackForAScriptIsTheClipOutsideTheHistory() {
    // The service doesn't tell of it for the history.
    watcher.onClip("put back", null, true, true)
    assertEquals("put back", ShizukuClipboard.lastClip()!!.text)
    assertEquals(emptyList<String>(), ClipboardHistory.entries(context))
  }

  @Test
  fun aCopyToldOfLateDoesNotTakeThePlaceOfAClipPutBack() {
    ClipboardHistory.putUnrecorded(context, ClipData.newPlainText(null, "put back"))
    // A copy made just before the clip was put back, told of after it.
    watcher.onClipText("copied")
    watcher.onClip("copied", null, true, false)
    assertEquals("copied", ClipboardHistory.current(context))
    watcher.onClip("put back", null, true, true)
    assertEquals("put back", ClipboardHistory.current(context))
    assertEquals(listOf("copied"), ClipboardHistory.entries(context))
  }

  @Test
  fun aClipPutBackToldOfTwiceStaysTheCurrentClip() {
    ClipboardHistory.record(context, "copied before")
    ClipboardHistory.putUnrecorded(context, ClipData.newPlainText(null, "put back"))
    watcher.onClip("put back", null, true, true)
    watcher.onClip("put back", null, true, true)
    assertEquals("put back", ClipboardHistory.current(context))
    ClipboardHistory.putUnrecorded(context, null)
    watcher.onClipCleared()
    watcher.onClipCleared()
    assertNull(ClipboardHistory.current(context))
  }

  @Test
  fun anEmptyClipboardPutBackLongAgoIsNotTakenForALaterClip() {
    // Put back while Shizuku didn't tell of it, as when it wasn't running.
    ClipboardHistory.putUnrecorded(context, null)
    // Robolectric's clock moves on at once.
    SystemClock.sleep(5_000)
    watcher.onClipText("copied later")
    watcher.onClip("copied later", null, true, false)
    // A password, which the service doesn't read.
    watcher.onClipUnread(false)
    assertEquals("copied later", ClipboardHistory.current(context))
  }

  @Test
  fun aClipNotReadIsNotKnown() {
    watcher.onClip("copied", null, true, false)
    watcher.onClipUnread(false)
    val clip = ShizukuClipboard.lastClip()!!
    assertNull(clip.text)
    assertFalse(clip.whole)
  }

  @Test
  fun anEmptiedClipboardIsEmpty() {
    watcher.onClip("copied", null, true, false)
    watcher.onClipCleared()
    val clip = ShizukuClipboard.lastClip()!!
    assertNull(clip.text)
    assertTrue(clip.empty)
  }

  @Test
  fun aPasswordPutBackIsTheCurrentClipAgainAfterACopyToldOfLate() {
    ClipboardHistory.putUnrecorded(context, sensitive("secret"))
    watcher.onClipText("copied")
    watcher.onClip("copied", null, true, false)
    assertEquals("copied", ClipboardHistory.current(context))
    watcher.onClipUnread(true)
    assertNull(ClipboardHistory.current(context))
  }

  @Test
  fun anEmptyClipboardPutBackIsTheCurrentClipAgainAfterACopyToldOfLate() {
    ClipboardHistory.putUnrecorded(context, null)
    watcher.onClipText("copied")
    assertEquals("copied", ClipboardHistory.current(context))
    watcher.onClipCleared()
    assertNull(ClipboardHistory.current(context))
  }

  @Test
  fun anOlderServiceTellsOnlyOfTextsForTheHistory() {
    watcher.onClipText("copied")
    assertEquals(listOf("copied"), ClipboardHistory.entries(context))
    assertNull(ShizukuClipboard.lastClip())
  }

  @Test
  fun aClipSandFlyPutsIsNotKnownBeforeShizukuTellsOfAny() {
    // Before the service's first clip, or after it ended, or from an older add-on.
    ShizukuClipboard.put("put by SandFly", null, empty = false) {}
    assertNull(ShizukuClipboard.lastClip())
  }

  @Test
  fun aClipSandFlyPutsIsTheClipBeforeShizukuTellsOfIt() {
    watcher.onClip("copied before", null, true, false)
    ShizukuClipboard.put("put by SandFly", "<b>put by SandFly</b>", empty = false) {}
    val clip = ShizukuClipboard.lastClip()!!
    assertEquals("put by SandFly", clip.text)
    assertEquals("<b>put by SandFly</b>", clip.html)
    assertTrue(clip.whole)
    // A password, which Shizuku doesn't read.
    ShizukuClipboard.put(null, null, empty = false) {}
    assertNull(ShizukuClipboard.lastClip()!!.text)
    assertFalse(ShizukuClipboard.lastClip()!!.whole)
    assertFalse(ShizukuClipboard.lastClip()!!.empty)
    ShizukuClipboard.put(null, null, empty = true) {}
    assertTrue(ShizukuClipboard.lastClip()!!.empty)
  }

  @Test
  fun aClipToldOfWhileSandFlyPutsOneIsTheClip() {
    watcher.onClip("copied before", null, true, false)
    ShizukuClipboard.put("put by SandFly", null, empty = false) {
      watcher.onClip("copied meanwhile", null, true, false)
    }
    assertEquals("copied meanwhile", ShizukuClipboard.lastClip()!!.text)
  }

  @Test
  fun anEmptyClipboardPutBackStaysTheCurrentClipWhenTheServiceCannotTellItIsEmpty() {
    ClipboardHistory.record(context, "copied before")
    ClipboardHistory.putUnrecorded(context, null)
    // Android showed the service nothing, and it couldn't tell that from a clip it was refused.
    watcher.onClipUnread(false)
    assertNull(ClipboardHistory.current(context))
  }

  @Test
  fun aPasswordCopiedLongAfterAnEmptyClipboardPutBackIsNotTakenForIt() {
    ClipboardHistory.putUnrecorded(context, null)
    watcher.onClipCleared()
    assertNull(ClipboardHistory.current(context))
    // Later, the user copies a text, and then a password, which the service doesn't read.
    watcher.onClipText("copied after")
    watcher.onClip("copied after", null, true, false)
    watcher.onClipUnread(false)
    assertEquals("copied after", ClipboardHistory.current(context))
  }

  @Test
  fun aPasswordCopiedAfterAClipPutBackReplacesIt() {
    ClipboardHistory.record(context, "copied before")
    ClipboardHistory.putUnrecorded(context, ClipData.newPlainText(null, "put back"))
    assertEquals("put back", ClipboardHistory.current(context))
    watcher.onClipUnread(false)
    assertEquals("copied before", ClipboardHistory.current(context))
  }

  @Test
  fun aClipboardEmptiedAfterAClipPutBackReplacesIt() {
    ClipboardHistory.record(context, "copied before")
    ClipboardHistory.putUnrecorded(context, ClipData.newPlainText(null, "put back"))
    watcher.onClipCleared()
    assertEquals("copied before", ClipboardHistory.current(context))
  }

  @Test
  fun clipsAreCountedButNotAnEmptiedClipboard() {
    val before = ShizukuClipboard.clipCount()
    watcher.onClipCleared()
    ShizukuClipboard.put(null, null, empty = true) {}
    assertEquals(before, ShizukuClipboard.clipCount())
    watcher.onClip("copied", null, true, false)
    // A password.
    watcher.onClipUnread(false)
    ShizukuClipboard.put("put by SandFly", null, empty = false) {}
    assertEquals(before + 3, ShizukuClipboard.clipCount())
    // Also while Shizuku doesn't tell of clips.
    setWatching(false)
    ShizukuClipboard.put("put by SandFly", null, empty = false) {}
    assertEquals(before + 4, ShizukuClipboard.clipCount())
  }

  /** Shizuku's service, which counts who is told of its end. */
  private class Service : Binder() {
    val recipients = mutableListOf<IBinder.DeathRecipient>()

    override fun linkToDeath(recipient: IBinder.DeathRecipient, flags: Int) {
      recipients += recipient
    }

    override fun unlinkToDeath(recipient: IBinder.DeathRecipient, flags: Int) =
      recipients.remove(recipient)
  }

  @Test
  fun theServiceIsLinkedOnceAndUnlinkedWhenWatchingStops() {
    val service = Service()
    ShizukuClipboard.linkTo(service)
    ShizukuClipboard.linkTo(service)
    assertEquals(1, service.recipients.size)
    ShizukuClipboard.stop()
    assertEquals(0, service.recipients.size)
    // A connection told of after watching stopped.
    ShizukuClipboard.linkTo(service)
    assertEquals(0, service.recipients.size)
  }

  @Test
  fun anotherServiceTakesThePlaceOfTheOneBefore() {
    val before = Service()
    val after = Service()
    ShizukuClipboard.linkTo(before)
    ShizukuClipboard.linkTo(after)
    assertEquals(0, before.recipients.size)
    watcher.onClip("copied", null, true, false)
    after.recipients.single().binderDied()
    assertNull(ShizukuClipboard.lastClip())
  }

  @Test
  fun aClipToldOfAfterStoppingIsNotKnownWhenWatchingStartsAgain() {
    ShizukuClipboard.stop()
    watcher.onClip("copied", null, true, false)
    setWatching(true)
    assertNull(ShizukuClipboard.lastClip())
  }

  @Test
  fun nothingIsGivenWhileNotWatching() {
    watcher.onClip("copied", null, true, false)
    setWatching(false)
    assertNull(ShizukuClipboard.lastClip())
  }
}