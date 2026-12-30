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

package io.github.aaron_gh.sandfly.screenreader.commands

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import androidx.core.view.accessibility.AccessibilityWindowInfoCompat
import androidx.preference.Preference
import androidx.preference.PreferenceGroup
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.gesture.ItemGestures
import io.github.aaron_gh.sandfly.screenreader.gesture.SwipesBeforeLift
import io.github.aaron_gh.sandfly.screenreader.gesture.TwoFingerSwipes
import io.github.aaron_gh.sandfly.screenreader.macros.ConditionEditorFragment
import io.github.aaron_gh.sandfly.screenreader.macros.Macros
import io.github.aaron_gh.sandfly.screenreader.notifications.NotificationCodeFragment
import io.github.aaron_gh.sandfly.screenreader.preference.SandFlyPreferencesActivity
import io.github.aaron_gh.sandfly.screenreader.preference.SettingsScreenLauncher
import io.github.aaron_gh.sandfly.utils.SettingsUtils
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import io.github.aaron_gh.sandfly.utils.monitor.ScreenMonitor
import io.github.aaron_gh.sandfly.utils.preference.BasePreferencesActivity

/** Gestures > Gestures on items: the rules, each with its condition and gestures. */
class ItemGesturesFragment : NotificationCodeFragment(R.string.title_pref_item_gestures) {

  override fun build(screen: PreferenceGroup) {
    val rules = ItemGestures.read(prefs)
    if (rules.size < ItemGestures.MAX_RULES) {
      screen.action(getString(R.string.item_gestures_add_rule)) { add() }
    }
    val context = requireContext()
    for (rule in rules) {
      screen.link(rule.name, Macros.describe(context, rule.condition), ItemGestureRuleFragment::class.java) {
        putString(ItemGestureRuleFragment.ARG_ID, rule.id)
      }
    }
  }

  private fun add() {
    val suggested = newName(ItemGestures.read(prefs))
    askText(getString(R.string.item_gestures_add_rule), hint = suggested) { entered, _, _ ->
      val all = ItemGestures.read(prefs)
      if (all.size >= ItemGestures.MAX_RULES) return@askText null
      val rule = ItemGestures.Rule(ItemGestures.newId(), entered.ifEmpty { suggested }.take(ItemGestures.MAX_NAME), Macros.Condition())
      ItemGestures.write(prefs, all + rule)
      rebuild()
      onPreferenceTreeClick(
        Preference(requireContext()).apply {
          fragment = ItemGestureRuleFragment::class.java.name
          extras.putString(ItemGestureRuleFragment.ARG_ID, rule.id)
        }
      )
      null
    }
  }

  private fun newName(rules: List<ItemGestures.Rule>): String = newName(requireContext(), rules)

  companion object {
    /** Rule 1, Rule 2 and so on: the first such name no rule has. */
    internal fun newName(context: Context, rules: List<ItemGestures.Rule>): String {
      val names = rules.mapTo(HashSet()) { it.name.lowercase() }
      var number = rules.size + 1
      while (context.getString(R.string.item_gestures_new_name, number).lowercase() in names) number++
      return context.getString(R.string.item_gestures_new_name, number)
    }
  }
}

/** One rule of Gestures on items: its condition, name, place in the list and gestures. */
class ItemGestureRuleFragment : GestureCommandsFragment(R.string.title_pref_item_gestures) {

  private val id: String by lazy { requireArguments().getString(ARG_ID).orEmpty() }

  private val rule: ItemGestures.Rule?
    get() = ItemGestures.read(prefs).firstOrNull { it.id == id }

  override fun handlesTwoFingerSwipes(): Boolean =
    TwoFingerSwipes.isOnIn(requireContext(), rule?.twoFingerSwipes)

  override fun getTitle(): CharSequence = rule?.name ?: getText(R.string.title_pref_item_gestures)

  override fun build(screen: PreferenceGroup) {
    val rule = rule
    if (rule == null) {
      // Deleted, or restored settings without it.
      activity?.onBackPressedDispatcher?.onBackPressed()
      return
    }
    val all = ItemGestures.read(prefs)
    val index = all.indexOfFirst { it.id == id }
    screen.link(
      getString(R.string.item_gestures_applies_when),
      Macros.describe(requireContext(), rule.condition),
      ItemGestureConditionFragment::class.java,
    ) {
      putString(ARG_ID, id)
    }
    screen.action(getString(R.string.voice_profile_rename)) { rename() }
    if (index > 0) {
      screen.action(getString(R.string.voice_profile_move_up)) { move(-1) }
    }
    if (index < all.size - 1) {
      screen.action(getString(R.string.voice_profile_move_down)) { move(1) }
    }
    screen.action(getString(R.string.item_gestures_delete_rule)) {
      confirm(getString(R.string.voice_profile_delete_confirm, rule.name), R.string.voice_profile_delete) {
        ItemGestures.write(prefs, ItemGestures.read(prefs).filterNot { it.id == id })
        activity?.onBackPressedDispatcher?.onBackPressed()
      }
    }
    if (SwipesBeforeLift.isSupported()) {
      screen.addPreference(
        SwipeHoldOnLiftSwitch.create(requireContext(), rule.swipeHoldOnLift) { value ->
          update { it.copy(swipeHoldOnLift = value) }
        }
      )
      screen.addPreference(
        HeldTouchExploresSwitch.create(requireContext(), rule.heldTouchExplores) { value ->
          update { it.copy(heldTouchExplores = value) }
        }
      )
    }
    if (TwoFingerSwipes.isSupported()) {
      screen.addPreference(
        TwoFingerSwipesSwitch.create(requireContext(), rule.twoFingerSwipes) { value ->
          update { it.copy(twoFingerSwipes = value) }
        }
      )
    }
    addGestures(screen.category(R.string.command_gestures), rule.gestures) { gestures ->
      update { it.copy(gestures = gestures) }
    }
  }

  private fun rename() {
    val rule = rule ?: return
    askText(getString(R.string.voice_profile_rename), rule.name, hint = getString(R.string.title_pref_voice_profile_name)) {
      name, _, _ ->
      if (name.isEmpty()) {
        ""
      } else {
        val saved = name.take(ItemGestures.MAX_NAME)
        update { it.copy(name = saved) }
        requireActivity().title = saved
        null
      }
    }
  }

  private fun move(by: Int) {
    val all = ItemGestures.read(prefs).toMutableList()
    val index = all.indexOfFirst { it.id == id }
    val target = index + by
    if (index < 0 || target !in all.indices) return
    all.add(target, all.removeAt(index))
    ItemGestures.write(prefs, all)
    rebuild()
    val neighbour = all[target - by].name
    listView?.announceForAccessibility(
      getString(if (by < 0) R.string.voice_profile_moved_above else R.string.voice_profile_moved_below, neighbour)
    )
  }

  private fun update(change: (ItemGestures.Rule) -> ItemGestures.Rule) {
    ItemGestures.write(prefs, ItemGestures.read(prefs).map { if (it.id == id) change(it) else it })
    rebuild()
  }

  companion object {
    const val ARG_ID = "id"

    // How many items above the focused item are looked at for the list it is in.
    private const val MAX_LIST_LEVELS = 8

    /**
     * Opens the rule for [node], the focused item, for Gestures for this item: the rule whose
     * condition is the one made from the item, or a new one with that condition. Returns false
     * when there is no item, it is SandFly's own, the device is locked or setup isn't complete.
     */
    @JvmStatic
    fun openForItem(context: Context, node: AccessibilityNodeInfoCompat?): Boolean {
      if (
        node == null ||
          node.packageName?.toString() == context.packageName ||
          ScreenMonitor.isDeviceLocked(context) ||
          !SettingsUtils.allowLinksOutOfSettings(context)
      ) {
        return false
      }
      val item = itemOf(node)
      val condition = ItemGestures.conditionFor(item)
      if (condition.clauses.isEmpty()) return false
      val prefs = SharedPreferencesUtils.getSharedPreferences(context)
      val all = ItemGestures.read(prefs)
      val rule =
        all.firstOrNull { it.condition == condition }
          ?: run {
            if (all.size >= ItemGestures.MAX_RULES) return false
            ItemGestures.Rule(
              ItemGestures.newId(),
              ItemGestures.nameFor(item, ItemGesturesFragment.newName(context, all)),
              condition,
            ).also { ItemGestures.write(prefs, all + it) }
          }
      SettingsScreenLauncher.start(
        context,
        Intent(context, SandFlyPreferencesActivity::class.java)
          .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
          .putExtra(BasePreferencesActivity.FRAGMENT_NAME, ItemGestureRuleFragment::class.java.name)
          .putExtra(BasePreferencesActivity.FRAGMENT_ARGS, Bundle().apply { putString(ARG_ID, rule.id) })
      )
      return true
    }

    /** What the condition of a rule for [node] is made from. */
    private fun itemOf(node: AccessibilityNodeInfoCompat): ItemGestures.Item {
      val window = node.window
      val inApp = window != null && window.type == AccessibilityWindowInfoCompat.TYPE_APPLICATION
      val listId =
        generateSequence(node.parent) { it.parent }
          .take(MAX_LIST_LEVELS)
          .firstOrNull { (it.collectionInfo != null || it.isScrollable) && !it.viewIdResourceName.isNullOrEmpty() }
          ?.viewIdResourceName
      return ItemGestures.Item(
        appPackage = if (inApp) node.packageName?.toString() else null,
        viewId = node.viewIdResourceName,
        description = node.contentDescription,
        text = node.text,
        listId = listId,
      )
    }
  }
}

/** The condition of a rule of Gestures on items: tests of the focused item, the app and the screen. */
class ItemGestureConditionFragment : ConditionEditorFragment() {

  private val id: String by lazy { requireArguments().getString(ItemGestureRuleFragment.ARG_ID).orEmpty() }

  override val testKinds: List<Int> =
    listOf(
      R.string.macro_test_focused,
      R.string.macro_test_focus_inside,
      R.string.macro_test_app,
      R.string.macro_test_keyboard,
      R.string.macro_test_locked,
    )

  override fun getTitle(): CharSequence = getText(R.string.item_gestures_applies_when)

  override fun condition(): Macros.Condition? =
    ItemGestures.read(prefs).firstOrNull { it.id == id }?.condition

  override fun saveCondition(condition: Macros.Condition) {
    ItemGestures.write(
      prefs,
      ItemGestures.read(prefs).map { if (it.id == id) it.copy(condition = condition) else it },
    )
  }
}
