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

package io.github.aaron_gh.sandfly.screenreader.scripting

import android.app.KeyguardManager
import android.app.PendingIntent
import android.content.ClipData
import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.ContentResolver
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.net.Uri
import android.os.PersistableBundle
import io.github.aaron_gh.sandfly.screenreader.shizuku.IClipboardWatcher
import io.github.aaron_gh.sandfly.screenreader.shizuku.ShizukuClipboard
import io.github.aaron_gh.sandfly.utils.ClipboardHistory
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.util.ReflectionHelpers

/** What sf.clipboard.save() keeps of a clipboard, and what restore() puts back. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ScriptClipboardTest {
  private val context: Context = RuntimeEnvironment.getApplication()
  private val clipboard = context.getSystemService(ClipboardManager::class.java)

  private val watcher: IClipboardWatcher
    get() = ReflectionHelpers.getStaticField(ShizukuClipboard::class.java, "watcher")

  private val forShop = manifest(""","apps":["com.example.shop"]""")
  private val forAllApps = manifest("")

  private fun manifest(apps: String) =
    ScriptManifest.parse(
      """{"id":"s","name":"n","author":"a","minApiVersion":1,"testedApiVersion":1$apps}"""
    )

  private fun clipboardOf(manifest: ScriptManifest, front: String?) =
    ScriptClipboard(context, passwords = false, manifest) { front }

  private fun setWatching(watching: Boolean) {
    ReflectionHelpers.setStaticField(ShizukuClipboard::class.java, "last", null)
    ReflectionHelpers.setStaticField(ShizukuClipboard::class.java, "watching", watching)
    ReflectionHelpers.setStaticField(ShizukuClipboard::class.java, "context", context)
  }

  @Before
  fun startWatching() {
    setWatching(true)
  }

  @After
  fun stopWatching() {
    setWatching(false)
  }

  private fun sensitive(clip: ClipData) =
    clip.apply {
      description.extras =
        PersistableBundle().apply { putBoolean(ClipboardHistory.EXTRA_IS_SENSITIVE, true) }
    }

  private fun shizuku(
    text: String? = null,
    html: String? = null,
    whole: Boolean = true,
    empty: Boolean = false,
  ) = ShizukuClipboard.Clip(text, html, whole, empty, time = 1L)

  @Test
  fun onlyAScriptForTheAppInFrontMaySeeWhatOtherAppsCopied() {
    assertTrue(ScriptClipboard.maySeeOtherApps(forShop) { "com.example.shop" })
    assertFalse(ScriptClipboard.maySeeOtherApps(forShop) { "com.example.mail" })
    assertFalse(ScriptClipboard.maySeeOtherApps(forShop) { null })
    assertFalse(ScriptClipboard.maySeeOtherApps(forAllApps) { "com.example.shop" })
    assertFalse(ScriptClipboard.maySeeOtherApps(forAllApps) { null })
  }

  @Test
  fun aCopyInAnotherAppIsGivenOnlyToAScriptForTheAppInFront() {
    watcher.onClip("copied", null, true, false)
    val inShop = clipboardOf(forShop, front = "com.example.shop")
    assertEquals("copied", inShop.text())
    assertEquals("copied", inShop.save()!!.getString("text"))
    for (other in
      listOf(
        clipboardOf(forShop, front = "com.example.mail"),
        clipboardOf(forShop, front = null),
        clipboardOf(forAllApps, front = "com.example.shop"),
      )) {
      assertNull(other.text())
      assertNull(other.save())
    }
    // Nor that the clipboard is empty.
    watcher.onClipCleared()
    assertTrue(inShop.save()!!.getBoolean("empty"))
    assertNull(clipboardOf(forAllApps, front = "com.example.shop").save())
  }

  @Test
  fun aCopyInAnotherAppIsNotGivenOnTheLockScreen() {
    watcher.onClip("copied", null, true, false)
    val inShop = clipboardOf(forShop, front = "com.example.shop")
    val keyguard = shadowOf(context.getSystemService(KeyguardManager::class.java))
    keyguard.setKeyguardLocked(true)
    assertNull(inShop.text())
    assertNull(inShop.save())
    keyguard.setKeyguardLocked(false)
    assertEquals("copied", inShop.text())
  }

  @Test
  fun whatAndroidShowsSandFlyIsGivenToEveryScript() {
    clipboard.setPrimaryClip(ClipData.newPlainText(null, "shown"))
    val everywhere = clipboardOf(forAllApps, front = "com.example.shop")
    assertEquals("shown", everywhere.text())
    assertEquals("shown", everywhere.save()!!.getString("text"))
  }

  // Later Android versions catch the exception.
  @Test
  @Config(sdk = [26])
  fun aLinkThatFailsToOpenHasNoText() {
    clipboard.setPrimaryClip(ClipData.newRawUri(null, Uri.parse("content://example/note")))
    val broken =
      object : ContextWrapper(context) {
        override fun getContentResolver(): ContentResolver = throw IllegalStateException("broken")
      }
    val inShop = ScriptClipboard(broken, passwords = false, forShop) { "com.example.shop" }
    assertNull(inShop.text())
  }
  @Test
  fun aClipTakenForAnEmptyClipboardIsNotEmptied() {
    val inShop = clipboardOf(forShop, front = "com.example.shop")
    watcher.onClipCleared()
    val saved = inShop.save()
    assertTrue(saved!!.getBoolean("empty"))
    // The clip Android didn't show Shizuku, which took the clipboard for empty, and does again.
    clipboard.setPrimaryClip(ClipData.newPlainText(null, "refused"))
    watcher.onClipCleared()
    assertFalse(inShop.restore(saved))
    assertEquals("refused", clipboard.primaryClip!!.getItemAt(0).text)
  }

  @Test
  fun anEmptyClipboardIsEmptiedAgainAfterAClipCameToIt() {
    val inShop = clipboardOf(forShop, front = "com.example.shop")
    watcher.onClipCleared()
    val savedBeforeSet = inShop.save()
    inShop.set("put by the script") { ClipboardHistory.copy(context, it) }
    assertEquals("put by the script", clipboard.primaryClip!!.getItemAt(0).text)
    assertTrue(inShop.restore(savedBeforeSet))
    assertFalse(clipboard.hasPrimaryClip())
    watcher.onClipCleared()
    val savedBeforeCopy = inShop.save()
    clipboard.setPrimaryClip(ClipData.newPlainText(null, "copied"))
    watcher.onClip("copied", null, true, false)
    assertTrue(inShop.restore(savedBeforeCopy))
    assertFalse(clipboard.hasPrimaryClip())
  }

  @Test
  fun aClipCameOnlyWhenMoreAreCounted() {
    val saved = ScriptClipboard.savedEmpty(clips = 3)
    assertFalse(ScriptClipboard.clipCameSince(saved, clips = 3))
    assertTrue(ScriptClipboard.clipCameSince(saved, clips = 4))
    // SandFly started again since, which counts from 0.
    assertFalse(ScriptClipboard.clipCameSince(saved, clips = 1))
  }

  @Test
  fun aTextClipIsSavedWithItsText() {
    val saved = ScriptClipboard.savedOf(ClipData.newPlainText(null, "copied"))!!
    assertEquals("copied", saved.getString("text"))
    assertFalse(saved.has("html"))
    assertFalse(saved.has("sensitive"))
  }

  @Test
  fun anHtmlClipKeepsItsFormatting() {
    val saved = ScriptClipboard.savedOf(ClipData.newHtmlText(null, "bold", "<b>bold</b>"))!!
    assertEquals("bold", saved.getString("text"))
    assertEquals("<b>bold</b>", saved.getString("html"))
  }

  @Test
  fun aSensitiveClipKeepsItsMark() {
    val saved = ScriptClipboard.savedOf(sensitive(ClipData.newPlainText(null, "secret")))!!
    assertEquals("secret", saved.getString("text"))
    assertTrue(saved.getBoolean("sensitive"))
  }

  @Test
  fun aSensitiveClipsTextIsGivenOnlyWithThePasswordsPermission() {
    val secret = sensitive(ClipData.newPlainText(null, "secret"))
    assertNull(ScriptClipboard.textOf(secret, passwords = false, context))
    assertEquals("secret", ScriptClipboard.textOf(secret, passwords = true, context))
    val copied = ClipData.newPlainText(null, "copied")
    assertEquals("copied", ScriptClipboard.textOf(copied, passwords = false, context))
    assertTrue(ClipboardHistory.isSensitive(secret))
    assertFalse(ClipboardHistory.isSensitive(copied))
  }

  @Test
  fun aClipWithoutTextCanNotBeSaved() {
    val link = ClipData.newRawUri(null, Uri.parse("content://example/picture"))
    assertNull(ScriptClipboard.savedOf(link))
  }

  @Test
  fun aClipWithMoreThanItsTextCanNotBeSaved() {
    val picture = Uri.parse("content://example/picture")
    val captioned =
      ClipData(
        ClipDescription("captioned", arrayOf("text/plain", "image/png")),
        ClipData.Item("caption", null, picture),
      )
    assertNull(ScriptClipboard.savedOf(captioned))
    val twoTexts = ClipData.newPlainText(null, "first").apply { addItem(ClipData.Item("second")) }
    assertNull(ScriptClipboard.savedOf(twoTexts))
    val sender =
      PendingIntent.getActivity(context, 0, Intent(), PendingIntent.FLAG_IMMUTABLE).intentSender
    // Item.Builder asks the sender whether it is immutable, which Robolectric can't tell.
    val withSender =
      ClipData.newPlainText(null, "text").apply {
        ReflectionHelpers.setField(getItemAt(0), "mIntentSender", sender)
      }
    assertNull(ScriptClipboard.savedOf(withSender))
  }

  @Test
  fun whatShizukuToldOfIsSavedOnlyWhenItIsKnown() {
    assertNull(ScriptClipboard.savedOf(null as ShizukuClipboard.Clip?, clips = 1))
    // A password or a picture, which Shizuku doesn't read.
    assertNull(ScriptClipboard.savedOf(shizuku(whole = false), clips = 1))
    val empty = ScriptClipboard.savedOf(shizuku(empty = true), clips = 1)!!
    assertTrue(empty.getBoolean("empty"))
    assertEquals(1, empty.getInt("clips"))
    // Put back cut short, the clip would lose its end.
    assertNull(ScriptClipboard.savedOf(shizuku(text = "long", whole = false), clips = 1))
    val saved =
      ScriptClipboard.savedOf(shizuku(text = "copied", html = "<i>copied</i>"), clips = 1)!!
    assertEquals("copied", saved.getString("text"))
    assertEquals("<i>copied</i>", saved.getString("html"))
  }

  @Test
  fun aSensitiveClipIsKeptWithoutItsTextForAScriptWithoutPasswords() {
    val kept = ScriptClipboard.Kept(max = 2)
    val secret = sensitive(ClipData.newPlainText(null, "secret"))
    val saved = kept.keep(secret)
    assertFalse(saved.has("text"))
    assertTrue(saved.getBoolean("sensitive"))
    assertEquals(secret, kept.clipOf(saved))
    // Only the newest are kept.
    kept.keep(sensitive(ClipData.newPlainText(null, "second")))
    kept.keep(sensitive(ClipData.newPlainText(null, "third")))
    assertNull(kept.clipOf(saved))
    // Nor is one kept before the script was loaded again taken for another.
    val loadedAgain = ScriptClipboard.Kept()
    val savedAgain = loadedAgain.keep(sensitive(ClipData.newPlainText(null, "another")))
    assertNull(loadedAgain.clipOf(saved))
    assertNull(kept.clipOf(savedAgain))
  }

  @Test
  fun anEmptySavedClipboardIsEmptiedAgain() {
    assertNull(ScriptClipboard.clipOf(ScriptClipboard.savedEmpty(clips = 1)))
  }

  @Test
  fun aSavedClipComesBackAsItWas() {
    for (clip in
      listOf(
        ClipData.newPlainText(null, "copied"),
        ClipData.newHtmlText(null, "bold", "<b>bold</b>"),
        sensitive(ClipData.newPlainText(null, "secret")),
      )) {
      val saved = ScriptClipboard.savedOf(clip)!!
      val back = ScriptClipboard.clipOf(saved)!!
      assertEquals(saved.toString(), ScriptClipboard.savedOf(back).toString())
    }
  }

  @Test
  fun anythingElseIsRefused() {
    for (other in listOf(JSONObject(), JSONObject().put("text", 3))) {
      try {
        ScriptClipboard.clipOf(other)
        fail("restore took $other")
      } catch (e: ScriptApiException) {
        assertEquals(ScriptClipboard.NOT_SAVED, e.message)
      }
    }
    try {
      ScriptClipboard.clipCameSince(JSONObject().put("empty", true), clips = 1)
      fail("restore took an empty clipboard that save didn't give")
    } catch (e: ScriptApiException) {
      assertEquals(ScriptClipboard.NOT_SAVED, e.message)
    }
  }
}
