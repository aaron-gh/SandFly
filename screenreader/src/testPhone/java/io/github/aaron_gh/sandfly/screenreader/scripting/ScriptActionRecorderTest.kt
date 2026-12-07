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

import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.utils.PerformActionUtils
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowSystemClock
import java.time.Duration

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ScriptActionRecorderTest {
  private val context = RuntimeEnvironment.getApplication()

  private fun node(className: String, text: String? = null, description: String? = null) =
    AccessibilityNodeInfo.obtain().apply {
      this.className = className
      this.text = text
      contentDescription = description
      packageName = "com.example.podcasts"
      isVisibleToUser = true
      isClickable = true
      isLongClickable = true
      addAction(AccessibilityNodeInfo.ACTION_CLICK)
      addAction(AccessibilityNodeInfo.ACTION_LONG_CLICK)
    }

  @Test
  fun longPressAndMenuEntry_becomeStepsForAnyEpisode() {
    val list = node("androidx.recyclerview.widget.RecyclerView")
    val row = node("android.view.ViewGroup", description = "Episode 12: The tide, 41 minutes")
    val download = node("android.widget.ImageButton", description = "Download Episode 12: The tide")
    shadowOf(row).addChild(download)
    shadowOf(list).addChild(row)
    val menu = node("android.widget.TextView", text = "Add to queue")

    ScriptActionRecorder.start(context, "podcasts", 0, "Add to queue", JSONObject().put("contains", "minutes"))
    PerformActionUtils.performAction(AccessibilityNodeInfoCompat.wrap(list.getChild(0)), AccessibilityNodeInfo.ACTION_LONG_CLICK, null)
    PerformActionUtils.performAction(AccessibilityNodeInfoCompat.wrap(menu), AccessibilityNodeInfo.ACTION_CLICK, null)
    val steps = ScriptActionRecorder.stop(context)

    assertEquals(2, steps.size)
    assertEquals("{}", steps[0].getJSONObject("longClick").toString())
    assertEquals("item", steps[0].getString("where"))
    assertEquals("Add to queue", steps[1].getJSONObject("click").getString("text"))
    assertEquals("screen", steps[1].getString("where"))

    // The steps make an action SandFly takes.
    val rule =
      ManifestParser(strict = true).rule(
        JSONObject()
          .put("match", JSONObject().put("contains", "minutes"))
          .put("actions", JSONArray().put(JSONObject().put("title", "Add to queue").put("steps", JSONArray(steps))))
      )
    val action = rule.actions.single()
    assertEquals(2, action.steps.size)
    assertEquals(RuleItemAction.Verb.LONG_CLICK, action.steps[0].verb)
    assertEquals(true, action.steps[1].onScreen)

    // In main.lua an empty table reads as an empty list, which is the item too.
    val fromLua =
      ManifestParser(strict = true).rule(
        JSONObject()
          .put("match", JSONObject().put("contains", "minutes"))
          .put("actions", JSONArray().put(JSONObject().put("title", "Queue").put("steps", JSONArray().put(JSONObject().put("longClick", JSONArray())))))
      )
    assertEquals(RuleItemAction.Verb.LONG_CLICK, fromLua.actions.single().steps.single().verb)
  }

  @Test
  fun pressesInOtherApps_areKept_butNotInSystemUi_andUnnamedItemsAreCounted() {
    val row = node("android.view.ViewGroup", description = "Episode 12: The tide, 41 minutes")
    val more = node("android.widget.ImageButton", description = "More options")
    shadowOf(row).addChild(more)
    val icon = node("android.widget.ImageView")
    val share = node("android.widget.TextView", text = "Share")
    val chooser = node("android.widget.TextView", text = "Messages").apply { packageName = "android" }
    val shade = node("android.widget.TextView", text = "Recording an action: Share").apply { packageName = "com.android.systemui" }

    ScriptActionRecorder.start(context, "podcasts", 0, "Share", JSONObject().put("contains", "minutes"))
    // Presses before the press on the item of the rule aren't steps.
    for (pressed in listOf(share, more, icon, share, chooser, shade)) {
      PerformActionUtils.performAction(AccessibilityNodeInfoCompat.wrap(pressed), AccessibilityNodeInfo.ACTION_CLICK, null)
    }
    val recording = ScriptActionRecorder.recordingFor("podcasts", 0)!!
    val steps = ScriptActionRecorder.stop(context)

    assertEquals(steps.toString(), listOf("item", "screen", "screen"), steps.map { it.getString("where") })
    assertEquals("Share", steps[1].getJSONObject("click").getString("text"))
    assertEquals("Messages", steps[2].getJSONObject("click").getString("text"))
    assertEquals(1, recording.unnamed)
  }

  @Test
  fun itemInSystemUi_keepsSystemUiPresses_butNotThePressOnTheRecordingNotification() {
    fun systemUi(node: AccessibilityNodeInfo) = node.apply { packageName = "com.android.systemui" }
    val icon = systemUi(node("android.widget.ImageView", description = "Wi-Fi signal full"))
    val tile = systemUi(node("android.widget.Switch", description = "Hotspot"))
    val notification = systemUi(node("android.widget.FrameLayout"))
    val content = systemUi(node("android.widget.LinearLayout"))
    shadowOf(content).addChild(systemUi(node("android.widget.TextView", text = "Recording an action: Hotspot")))
    shadowOf(notification).addChild(content)

    ScriptActionRecorder.start(context, "systemui", 0, "Hotspot", JSONObject().put("contains", "Wi-Fi signal"))
    for (pressed in listOf(icon, tile, notification)) {
      PerformActionUtils.performAction(AccessibilityNodeInfoCompat.wrap(pressed), AccessibilityNodeInfo.ACTION_CLICK, null)
      ShadowSystemClock.advanceBy(Duration.ofSeconds(1))
    }
    val steps = ScriptActionRecorder.stop(context)

    assertEquals(steps.toString(), listOf("item", "screen"), steps.map { it.getString("where") })
    assertTrue(steps[1].getJSONObject("click").toString(), "Hotspot" in steps[1].getJSONObject("click").toString())
  }

  @Test
  fun aRecordingWithoutAPressOnTheItem_hasNoItem() {
    val tile = node("android.widget.Switch", description = "Hotspot").apply { packageName = "com.android.systemui" }
    ScriptActionRecorder.start(context, "systemui", 0, "Hotspot", JSONObject().put("contains", "Wi-Fi signal"))
    PerformActionUtils.performAction(AccessibilityNodeInfoCompat.wrap(tile), AccessibilityNodeInfo.ACTION_CLICK, null)
    val recording = ScriptActionRecorder.recordingFor("systemui", 0)!!
    assertEquals(emptyList<JSONObject>(), ScriptActionRecorder.stop(context))
    assertNull(recording.item)
  }

  @Test
  fun itemThatCantBePressed_startsTheStepsAtTheFirstCommand_andEndingCommandsAreLeftOut() {
    fun systemUi(node: AccessibilityNodeInfo) = node.apply { packageName = "com.android.systemui" }
    val statusBar = systemUi(node("android.widget.FrameLayout")).apply { isClickable = false; isLongClickable = false }
    val icon = systemUi(node("android.widget.ImageView", description = "Wi-Fi signal full")).apply { isClickable = false; isLongClickable = false }
    shadowOf(statusBar).addChild(icon)
    val tile = systemUi(node("android.widget.Switch", description = "Hotspot"))
    val notification = systemUi(node("android.widget.TextView", text = "Recording an action: Hotspot"))
    val saved = ScriptActionRecorder.windowRoots
    ScriptActionRecorder.windowRoots = { listOf(AccessibilityNodeInfoCompat.wrap(statusBar)) }
    try {
      ScriptActionRecorder.start(context, "systemui", 0, "Hotspot", JSONObject().put("contains", "Wi-Fi signal"))
      ScriptActionRecorder.onCommand("QUICK_SETTINGS")
      PerformActionUtils.performAction(AccessibilityNodeInfoCompat.wrap(tile), AccessibilityNodeInfo.ACTION_CLICK, null)
      ShadowSystemClock.advanceBy(Duration.ofSeconds(1))
      // Moving through Quick Settings isn't a step; closing it is.
      ScriptActionRecorder.onCommand("NEXT")
      ScriptActionRecorder.onCommand("BACK")
      // How the recording is ended.
      ScriptActionRecorder.onCommand("NOTIFICATIONS")
      PerformActionUtils.performAction(AccessibilityNodeInfoCompat.wrap(notification), AccessibilityNodeInfo.ACTION_CLICK, null)
      val steps = ScriptActionRecorder.stop(context)

      assertEquals(steps.toString(), 3, steps.size)
      assertEquals("QUICK_SETTINGS", steps[0].getString("command"))
      assertEquals("screen", steps[1].getString("where"))
      assertTrue(steps[1].toString(), "Hotspot" in steps[1].getJSONObject("click").toString())
      assertEquals("BACK", steps[2].getString("command"))

      val action =
        ManifestParser(strict = true).rule(
          JSONObject()
            .put("match", JSONObject().put("contains", "Wi-Fi signal"))
            .put("actions", JSONArray().put(JSONObject().put("title", "Hotspot").put("steps", JSONArray(steps))))
        ).actions.single()
      assertEquals(listOf("QUICK_SETTINGS", null, "BACK"), action.steps.map { it.command })
      assertEquals(emptyList<NodeQuery>(), action.steps[0].targets)
    } finally {
      ScriptActionRecorder.windowRoots = saved
    }
  }

  @Test
  fun commandsBeforeAPressOnAnItemThatCanBePressed_arentSteps_andQuickSettingsKeepsSystemUiPresses() {
    val screen = node("android.widget.FrameLayout").apply { isClickable = false; isLongClickable = false }
    val row = node("android.view.ViewGroup", description = "Episode 12: The tide, 41 minutes")
    shadowOf(screen).addChild(row)
    val tile = node("android.widget.Switch", description = "Do not disturb").apply { packageName = "com.android.systemui" }
    val saved = ScriptActionRecorder.windowRoots
    ScriptActionRecorder.windowRoots = { listOf(AccessibilityNodeInfoCompat.wrap(screen)) }
    try {
      ScriptActionRecorder.start(context, "podcasts", 0, "Quiet", JSONObject().put("contains", "minutes"))
      ScriptActionRecorder.onCommand("BACK")
      PerformActionUtils.performAction(AccessibilityNodeInfoCompat.wrap(tile), AccessibilityNodeInfo.ACTION_CLICK, null)
      ShadowSystemClock.advanceBy(Duration.ofSeconds(1))
      PerformActionUtils.performAction(AccessibilityNodeInfoCompat.wrap(screen.getChild(0)), AccessibilityNodeInfo.ACTION_CLICK, null)
      ShadowSystemClock.advanceBy(Duration.ofSeconds(1))
      ScriptActionRecorder.onCommand("QUICK_SETTINGS")
      PerformActionUtils.performAction(AccessibilityNodeInfoCompat.wrap(tile), AccessibilityNodeInfo.ACTION_CLICK, null)
      val steps = ScriptActionRecorder.stop(context)

      assertEquals(steps.toString(), 3, steps.size)
      assertEquals("item", steps[0].getString("where"))
      assertEquals("QUICK_SETTINGS", steps[1].getString("command"))
      assertTrue(steps[2].toString(), "Do not disturb" in steps[2].getJSONObject("click").toString())
    } finally {
      ScriptActionRecorder.windowRoots = saved
    }
  }

  @Test
  fun backThatEndsTheRecording_andLeavingTheBuilder_arentSteps() {
    val statusBar = node("android.widget.FrameLayout").apply { isClickable = false; isLongClickable = false }
    shadowOf(statusBar).addChild(node("android.widget.ImageView", description = "Wi-Fi signal full").apply { isClickable = false; isLongClickable = false })
    val savedRoots = ScriptActionRecorder.windowRoots
    val savedFront = ScriptActionRecorder.frontPackage
    ScriptActionRecorder.windowRoots = { listOf(AccessibilityNodeInfoCompat.wrap(statusBar)) }
    ScriptActionRecorder.frontPackage = { context.packageName }
    try {
      ScriptActionRecorder.start(context, "systemui", 0, "Wi-Fi", JSONObject().put("contains", "Wi-Fi signal"))
      // Leaving the builder isn't a step; Quick Settings opens over it, and starts the steps.
      ScriptActionRecorder.onCommand("HOME")
      ScriptActionRecorder.onCommand("QUICK_SETTINGS")
      ScriptActionRecorder.onCommand("BACK")
      ShadowSystemClock.advanceBy(Duration.ofSeconds(3))
      ScriptActionRecorder.onCommand("BACK")
      assertEquals(listOf("QUICK_SETTINGS", "BACK"), ScriptActionRecorder.stop(context).map { it.getString("command") })
    } finally {
      ScriptActionRecorder.windowRoots = savedRoots
      ScriptActionRecorder.frontPackage = savedFront
    }
  }

  @Test
  fun commandStep_hasOnlyACommand() {
    fun parse(step: JSONObject) =
      ManifestParser(strict = true).rule(
        JSONObject()
          .put("match", JSONObject().put("id", "row"))
          .put("actions", JSONArray().put(JSONObject().put("title", "Back").put("steps", JSONArray().put(step))))
      )
    assertEquals("BACK", parse(JSONObject().put("command", "BACK")).actions.single().steps.single().command)
    for (bad in listOf(JSONObject().put("command", ""), JSONObject().put("command", "BACK").put("where", "screen"), JSONObject().put("command", 3))) {
      assertTrue(bad.toString(), runCatching { parse(bad) }.exceptionOrNull() is ManifestException)
    }
    // Commands that open the shade need system, as sf.commands.run does.
    val rules = listOf(JSONObject().put("actions", JSONArray().put(JSONObject().put("steps", JSONArray().put(JSONObject().put("command", "QUICK_SETTINGS"))))))
    assertTrue(ScriptPermission.SYSTEM in ScriptBuilder.permissionsOf(rules, emptyList()))
  }

  @Test
  fun anItemStep_looksOnScreenOnlyAfterTheFirstStep_onceTheItemIsGone() {
    val row = node("android.view.ViewGroup", description = "Episode 12, 41 minutes")
    shadowOf(row).addChild(node("android.widget.Button", text = "Download"))
    val screen = node("android.widget.FrameLayout")
    val onScreen = node("android.widget.Button", text = "Download")
    shadowOf(screen).addChild(onScreen)
    val item = AccessibilityNodeInfoCompat.wrap(row)
    val roots = { listOf(AccessibilityNodeInfoCompat.wrap(screen)) }
    val download = NodeQuery.of(JSONObject().put("text", "Download"))

    shadowOf(row).setRefreshReturnValue(true)
    assertEquals(row.getChild(0), findStepTarget(item, false, 1, download, roots, Long.MAX_VALUE)?.unwrap())

    shadowOf(row).setRefreshReturnValue(false)
    assertEquals(onScreen, findStepTarget(item, false, 1, download, roots, Long.MAX_VALUE)?.unwrap())
    // The first step, and a step on the item itself, would press another row.
    assertNull(findStepTarget(item, false, 0, download, roots, Long.MAX_VALUE))
    assertNull(findStepTarget(item, false, 1, NodeQuery(), roots, Long.MAX_VALUE))
  }

  @Test
  fun touchHold_isAnActionAndAStep() {
    val rule =
      ManifestParser(strict = true).rule(
        JSONObject()
          .put("match", JSONObject().put("id", "comment"))
          .put(
            "actions",
            JSONArray()
              .put(JSONObject().put("title", "React").put("touchHold", JSONObject().put("matches", "^Like.+")))
              .put(JSONObject().put("title", "Menu").put("steps", JSONArray().put(JSONObject().put("touchHold", JSONArray())))),
          )
      )
    assertEquals(RuleItemAction.Verb.TOUCH_HOLD, rule.actions[0].verb)
    assertEquals(RuleItemAction.Verb.TOUCH_HOLD, rule.actions[1].steps.single().verb)
  }

  @Test
  fun buttonInTheItem_isFoundWithoutTheEpisodesName() {
    val row = JSONObject().put("description", "Episode 12: The tide, 41 minutes")
    val target = ItemPattern.target(row, JSONObject().put("description", "Download Episode 12: The tide"))!!
    assertEquals("^Download.+", target.getString("matches"))
  }
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class RuleButtonsTest {
  private fun node(description: String? = null, text: String? = null, clickable: Boolean = false) =
    AccessibilityNodeInfo.obtain().apply {
      contentDescription = description
      this.text = text
      isClickable = clickable
      isVisibleToUser = true
    }

  @Test
  fun buttonsIn_areTheOutermostButtonsByTheirNames() {
    val row = node(description = "Episode 12, 41 minutes", clickable = true)
    val download = node(description = "Download", clickable = true)
    shadowOf(download).addChild(node(text = "Download"))
    val more = node(clickable = true)
    shadowOf(more).addChild(node(text = "More options"))
    val group = node()
    shadowOf(group).addChild(node(description = "Like", clickable = true))
    shadowOf(group).addChild(node(description = "Share", clickable = true))
    shadowOf(row).addChild(download)
    shadowOf(row).addChild(more)
    shadowOf(row).addChild(group)
    val buttons = buttonsIn(AccessibilityNodeInfoCompat.wrap(row), listOf("share"))
    assertEquals(listOf("Download", "More options", "Like"), buttons.map { it.first })
  }

  @Test
  fun buttonActions_makeARuleWithoutOtherChanges() {
    val rule = ManifestParser(strict = true).rule(JSONObject().put("match", JSONObject().put("id", "row")).put("buttonActions", true).put("skipButtons", JSONArray().put("Share")))
    assertEquals(true, rule.buttonActions)
    assertEquals(listOf("Share"), rule.skipButtons)
  }
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ReadPartsTest {
  private fun node(description: String? = null, text: String? = null) =
    AccessibilityNodeInfo.obtain().apply {
      contentDescription = description
      this.text = text
      isVisibleToUser = true
    }

  private fun message(sender: String?, body: String, quote: String?): AccessibilityNodeInfo {
    val row = node()
    shadowOf(row).addChild(node(text = sender ?: ""))
    shadowOf(row).addChild(node(text = body))
    shadowOf(row).addChild(node(text = quote ?: ""))
    return row
  }

  private val parts =
    listOf(
      ReadPart(path = listOf(1), fromAbove = true),
      ReadPart(path = listOf(2)),
      ReadPart(path = listOf(3), before = "in reply to"),
    )

  @Test
  fun compose_takesPartsInOrder_withTextBefore_andTheSenderFromAbove() {
    val list = node()
    shadowOf(list).addChild(message("Alex", "Are you coming?", null))
    shadowOf(list).addChild(message(null, "Running late", "Are you coming?"))
    val second = AccessibilityNodeInfoCompat.wrap(list.getChild(1))
    assertEquals("Alex, Running late, in reply to Are you coming?", ScriptReadParts.compose(second, parts))
  }

  @Test
  fun readParts_parseFromAManifest_andPreviewOnASample() {
    val json =
      JSONArray()
        .put(JSONObject().put("path", JSONArray().put(1)).put("fromAbove", true))
        .put(JSONObject().put("path", JSONArray().put(2)))
        .put(JSONObject().put("from", JSONArray()).put("before", "row"))
    val rule = ManifestParser(strict = true).rule(JSONObject().put("match", JSONObject().put("id", "row")).put("read", json))
    assertEquals(3, rule.read.size)
    assertEquals(listOf(1), rule.read[0].path)
    val item =
      JSONObject()
        .put("description", "Message")
        .put("children", JSONArray().put(JSONObject().put("text", "Alex")).put(JSONObject().put("text", "Hi")))
    json.getJSONObject(2).put("from", JSONObject())
    assertEquals("Alex, Hi, row Message", ItemPattern.readText(item, json))
    assertEquals(listOf(listOf(1) to "Alex", listOf(2) to "Hi"), ItemPattern.readChoices(item))
  }
}
