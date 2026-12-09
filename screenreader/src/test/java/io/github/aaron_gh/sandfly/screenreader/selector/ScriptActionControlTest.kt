/* Copyright 2026 SandFly contributors. Licensed under the Apache License, Version 2.0. */
package io.github.aaron_gh.sandfly.screenreader.selector

import android.content.Context
import android.view.accessibility.AccessibilityEvent
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.screenreader.Pipeline
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.AccessibilityFocusMonitor
import io.github.aaron_gh.sandfly.screenreader.preference.ItemOrder
import io.github.aaron_gh.sandfly.screenreader.scripting.NodeRule
import io.github.aaron_gh.sandfly.screenreader.scripting.RuleAspect
import io.github.aaron_gh.sandfly.screenreader.scripting.ScriptHost
import io.github.aaron_gh.sandfly.screenreader.scripting.ScriptItemAction
import io.github.aaron_gh.sandfly.screenreader.scripting.ScriptMenuItem
import io.github.aaron_gh.sandfly.screenreader.scripting.ScriptReadingControl
import io.github.aaron_gh.sandfly.screenreader.scripting.Scripts
import io.github.aaron_gh.sandfly.screenreader.selector.SelectorController.Setting
import io.github.aaron_gh.sandfly.utils.FormFactorUtils
import io.github.aaron_gh.sandfly.utils.monitor.CollectionState
import com.google.common.collect.ImmutableList
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.util.ReflectionHelpers

/** Reading controls of scripts that list actions for the focused item, as Actions does. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ScriptActionControlTest {
  private val context = RuntimeEnvironment.getApplication().also { FormFactorUtils.initialize(it) }
  private val prefs =
    context.getSharedPreferences("script-action-control", Context.MODE_PRIVATE).also {
      it.edit().clear().commit()
    }
  @Suppress("DEPRECATION") private val focused = AccessibilityNodeInfoCompat.obtain()
  private var actions: List<ScriptItemAction> = emptyList()
  private val ran = mutableListOf<String>()
  private val audio =
    ScriptReadingControl("my-script/control/audio", "Audio controls", actions = { actions })

  private val controller =
    (SelectorController::class.java.constructors.single { it.parameterCount == 11 }
      .newInstance(
        context,
        Pipeline.FeedbackReturner { true },
        null,
        object : AccessibilityFocusMonitor(null, null, null) {
          override fun getAccessibilityFocus(useInputFocusIfEmpty: Boolean) = focused
        },
        null,
        null,
        null,
        null,
        null,
        null,
        CollectionState(),
      ) as SelectorController)
      .apply {
        ReflectionHelpers.setField(this, "prefs", prefs)
        ReflectionHelpers.setField(this, "contextualSettings", ImmutableList.of<Any>())
        ReflectionHelpers.setField(this, "hiddenSettings", ImmutableList.of<Setting>())
      }

  init {
    val editor = prefs.edit()
    for (setting in Setting.values()) {
      editor.putBoolean(key(setting), setting == Setting.GRANULARITY_CHARACTERS || setting == Setting.GRANULARITY_WORDS)
    }
    editor.commit()
    Scripts.setHost(Host(listOf(audio)))
  }

  @After
  fun removeHost() {
    Scripts.setHost(null)
  }

  private fun key(setting: Setting) = context.getString(setting.prefKeyResId)

  private fun action(title: String) = ScriptItemAction(title) { ran += title }

  private fun entries(): List<Any> = ReflectionHelpers.callInstanceMethod(controller, "rotorEntries")

  @Test
  fun aControlIsAReadingControlOnlyForItemsWithItsActions() {
    assertEquals(listOf(Setting.GRANULARITY_CHARACTERS, Setting.GRANULARITY_WORDS), entries())
    actions = listOf(action("Seek forward"))
    assertEquals(listOf(Setting.GRANULARITY_CHARACTERS, Setting.GRANULARITY_WORDS, audio), entries())
  }

  @Test
  fun aControlTakesItsPlaceInTheOrderAndCanBeTurnedOff() {
    actions = listOf(action("Seek forward"))
    ItemOrder.save(
      prefs,
      ItemOrder.READING_CONTROLS_KEY,
      listOf(audio.key, key(Setting.GRANULARITY_WORDS), key(Setting.GRANULARITY_CHARACTERS)),
    )
    assertEquals(listOf(audio, Setting.GRANULARITY_WORDS, Setting.GRANULARITY_CHARACTERS), entries())
    prefs.edit().putBoolean(audio.key, false).commit()
    assertEquals(listOf(Setting.GRANULARITY_WORDS, Setting.GRANULARITY_CHARACTERS), entries())
  }

  @Test
  fun doubleTapRunsTheActionLastSaid() {
    actions = listOf(action("Seek forward"), action("Speed"))
    ReflectionHelpers.setField(controller, "scriptControlKey", audio.key)
    ReflectionHelpers.setField(controller, "doubleTapArmed", true)
    assertFalse(controller.activateDoubleTapSetting())
    ReflectionHelpers.setField(controller, "chosenScriptAction", "Speed")
    assertTrue(controller.activateDoubleTapSetting())
    assertEquals(listOf("Speed"), ran)
    // An action the item no longer has isn't run; double-tap activates the item.
    actions = listOf(action("Seek forward"))
    assertFalse(controller.activateDoubleTapSetting())
    assertEquals(listOf("Speed"), ran)
  }

  private class Host(private val controls: List<ScriptReadingControl>) : ScriptHost {
    override fun onAccessibilityEvent(event: AccessibilityEvent) {}

    override fun rewriteFocusSpeech(node: AccessibilityNodeInfoCompat, speech: CharSequence): CharSequence? = null

    override fun rewriteEventSpeech(event: AccessibilityEvent, speech: CharSequence): CharSequence? = null

    override fun filterSpeech(speech: CharSequence): CharSequence? = null

    override fun rule(node: AccessibilityNodeInfoCompat, aspect: RuleAspect): NodeRule? = null

    override fun isHidden(node: AccessibilityNodeInfoCompat) = false

    override fun isSilenced(node: AccessibilityNodeInfoCompat) = false

    override fun currentActivity(): String? = null

    override fun currentWindowTitle(): String? = null

    override fun onPausedChanged(paused: Boolean) {}

    override fun onGesture(name: String, fallback: Runnable) = false

    override fun onKeys(
      modifiers: Int,
      keyCode: Int,
      withSandFlyModifier: Boolean,
      repeated: Boolean,
      fallback: Runnable,
    ) = false

    override fun menuItems(): List<ScriptMenuItem> = emptyList()

    override fun readingControls(): List<ScriptReadingControl> = controls

    override fun itemActions(node: AccessibilityNodeInfoCompat): List<ScriptItemAction> = emptyList()

    override fun toggleAll(): Boolean? = null

    override fun shutdown() {}
  }
}
