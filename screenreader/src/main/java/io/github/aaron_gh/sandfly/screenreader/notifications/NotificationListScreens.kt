/*
 * Copyright 2026 Backtalk contributors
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

package io.github.aaron_gh.sandfly.screenreader.notifications

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.InputType
import android.text.format.DateFormat
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.StringRes
import androidx.appcompat.app.AlertDialog
import androidx.core.view.ViewCompat
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat.AccessibilityActionCompat
import androidx.fragment.app.Fragment
import androidx.preference.CheckBoxPreference
import androidx.preference.Preference
import androidx.preference.PreferenceCategory
import androidx.preference.PreferenceGroup
import androidx.preference.PreferenceViewHolder
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.commands.CommandPicker
import io.github.aaron_gh.sandfly.screenreader.commands.Commands
import io.github.aaron_gh.sandfly.screenreader.commands.ListGrid
import io.github.aaron_gh.sandfly.screenreader.preference.base.SandFlyBaseFragment
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import io.github.aaron_gh.sandfly.utils.output.VoiceProfiles
import io.github.aaron_gh.sandfly.utils.widget.KeyboardFirstClose
import io.github.aaron_gh.sandfly.utils.widget.KeyboardSafeEditText
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.util.Date
import java.util.concurrent.Executors

/**
 * A notification settings screen built in code, which builds itself again each time it shows, so
 * that it shows what a screen opened from it changed.
 */
/** The kinds of rows [NotificationCodeFragment.rebuild] updates in place. */
private val PLAIN_ROWS: Set<Class<*>> =
  setOf(Preference::class.java, ActionRow::class.java, CheckBoxPreference::class.java, PreferenceCategory::class.java)

/** The accessibility action IDs of an [ActionRow]'s actions, in order. */
private val ROW_ACTION_IDS =
  intArrayOf(
    R.id.accessibility_custom_action_0,
    R.id.accessibility_custom_action_1,
    R.id.accessibility_custom_action_2,
    R.id.accessibility_custom_action_3,
    R.id.accessibility_custom_action_4,
    R.id.accessibility_custom_action_5,
  )

/** An action of an [ActionRow]. */
class RowAction(val label: CharSequence, val run: () -> Unit)

/** A row whose [actions], up to six, are also its accessibility actions. */
class ActionRow(context: Context) : Preference(context) {
  var actions: List<RowAction> = emptyList()
    set(value) {
      val relabelled = value.map { it.label.toString() } != field.map { it.label.toString() }
      field = value
      if (relabelled) notifyChanged()
    }

  override fun onBindViewHolder(holder: PreferenceViewHolder) {
    super.onBindViewHolder(holder)
    // Rows are reused for other rows, so every bind replaces all the actions.
    val row = holder.itemView
    ROW_ACTION_IDS.forEachIndexed { index, id ->
      val action = actions.getOrNull(index)
      if (action == null) {
        ViewCompat.removeAccessibilityAction(row, id)
      } else {
        ViewCompat.replaceAccessibilityAction(row, AccessibilityActionCompat(id, action.label), action.label) { _, _ ->
          // The row's action now: building the screen again replaces the actions without a bind.
          val current = actions.getOrNull(index) ?: return@replaceAccessibilityAction false
          current.run()
          true
        }
      }
    }
  }
}

abstract class NotificationCodeFragment(@StringRes private val title: Int) : SandFlyBaseFragment() {
  protected lateinit var prefs: SharedPreferences
  protected val settings: NotificationSettings
    get() = NotificationSettings.read(prefs)

  override fun getTitle(): CharSequence = getText(title)

  override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
    preferenceManager.setStorageDeviceProtected()
    prefs = SharedPreferencesUtils.getSharedPreferences(requireContext())
    preferenceScreen = preferenceManager.createPreferenceScreen(requireContext())
  }

  override fun onResume() {
    super.onResume()
    rebuild()
  }

  override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
    super.onViewCreated(view, savedInstanceState)
    // A changed row is bound again in its own view, so accessibility focus stays on it.
    (listView?.itemAnimator as? androidx.recyclerview.widget.SimpleItemAnimator)?.supportsChangeAnimations = false
  }

  /**
   * Builds the screen again, keeping the list where it was. Rows that are still there are updated
   * in place, so that the row the person changed keeps accessibility focus instead of being read
   * again as a new item.
   */
  protected fun rebuild() {
    val screen = preferenceScreen
    if (screen.preferenceCount == 0) {
      build(screen)
      return
    }
    val fresh = preferenceManager.createPreferenceScreen(requireContext())
    build(fresh)
    // A row taken out of the screen it was built in reads as disabled, so whether each is enabled
    // is noted first.
    val enabled = java.util.IdentityHashMap<Preference, Boolean>()
    fun note(group: PreferenceGroup) {
      for (i in 0 until group.preferenceCount) {
        val preference = group.getPreference(i)
        enabled[preference] = preference.isEnabled
        if (preference is PreferenceGroup) note(preference)
      }
    }
    note(fresh)
    sync(screen, fresh, enabled)
  }

  /** Makes [old] show the rows of [new]: rows of both are updated in place, others added or removed. */
  private fun sync(old: PreferenceGroup, new: PreferenceGroup, enabled: Map<Preference, Boolean>) {
    val olds = identities(old).toMap(LinkedHashMap())
    val news = identities(new)
    for ((_, preference) in news) new.removePreference(preference)
    news.forEachIndexed { index, (identity, preference) ->
      val existing = olds[identity]?.takeIf { reusable(it, preference) }
      if (existing != null) {
        olds.remove(identity)
        copy(preference, existing, enabled)
        existing.order = index
      } else {
        preference.order = index
        old.addPreference(preference)
        if (preference !is PreferenceGroup) preference.isEnabled = enabled[preference] ?: true
      }
    }
    for (left in olds.values) old.removePreference(left)
  }

  /** Each row of [group] by its key, or its class and title, and how many such rows come before it. */
  private fun identities(group: PreferenceGroup): List<Pair<String, Preference>> {
    val seen = HashMap<String, Int>()
    return (0 until group.preferenceCount).map { i ->
      val preference = group.getPreference(i)
      val base = preference.key ?: "${preference.javaClass.name}|${preference.title}"
      val count = (seen[base] ?: 0) + 1
      seen[base] = count
      "$base#$count" to preference
    }
  }

  /**
   * Whether [existing] can show [fresh]: plain rows of the same kind. Rows of their own classes keep
   * values of their own, such as a list row's place, so they are always replaced.
   */
  private fun reusable(existing: Preference, fresh: Preference): Boolean =
    existing.javaClass == fresh.javaClass &&
      existing.javaClass in PLAIN_ROWS &&
      existing.layoutResource == fresh.layoutResource

  private fun copy(from: Preference, to: Preference, enabled: Map<Preference, Boolean>) {
    to.title = from.title
    to.summary = from.summary
    to.isSelectable = from.isSelectable
    // A category always says it isn't enabled; disabling one would disable its rows.
    if (to !is PreferenceGroup) to.isEnabled = enabled[from] ?: true
    to.isVisible = from.isVisible
    to.onPreferenceClickListener = from.onPreferenceClickListener
    to.onPreferenceChangeListener = from.onPreferenceChangeListener
    to.fragment = from.fragment
    to.extras.clear()
    to.extras.putAll(from.extras)
    to.intent = from.intent
    if (to is CheckBoxPreference && from is CheckBoxPreference) to.isChecked = from.isChecked
    if (to is ActionRow && from is ActionRow) to.actions = from.actions
    if (to is PreferenceGroup && from is PreferenceGroup) sync(to, from, enabled)
  }

  protected abstract fun build(screen: PreferenceGroup)

  protected fun PreferenceGroup.category(@StringRes title: Int): PreferenceCategory =
    PreferenceCategory(context).also {
      it.setTitle(title)
      it.isIconSpaceReserved = false
      addPreference(it)
    }

  /** Adds a row that runs [onClick] when tapped, with [actions] as its accessibility actions. */
  protected fun PreferenceGroup.action(
    title: CharSequence,
    summary: CharSequence? = null,
    actions: List<RowAction> = emptyList(),
    onClick: () -> Unit,
  ): Preference =
    (if (actions.isEmpty()) Preference(context) else ActionRow(context).also { it.actions = actions }).also {
      it.title = title
      it.summary = summary
      it.isPersistent = false
      it.isIconSpaceReserved = false
      it.layoutResource = R.layout.listitem_2texts
      it.setOnPreferenceClickListener {
        onClick()
        true
      }
      addPreference(it)
    }

  /** Adds a row that opens [screen] with [arguments], with [actions] as its accessibility actions. */
  protected fun PreferenceGroup.link(
    title: CharSequence,
    summary: CharSequence?,
    screen: Class<out Fragment>,
    actions: List<RowAction> = emptyList(),
    arguments: Bundle.() -> Unit,
  ): Preference =
    (if (actions.isEmpty()) Preference(context) else ActionRow(context).also { it.actions = actions }).also {
      it.title = title
      it.summary = summary
      it.isPersistent = false
      it.isIconSpaceReserved = false
      it.layoutResource = R.layout.listitem_2texts
      it.fragment = screen.name
      it.extras.arguments()
      addPreference(it)
    }

  protected fun PreferenceGroup.switch(
    title: CharSequence,
    checked: Boolean,
    onChange: (Boolean) -> Unit,
  ): CheckBoxPreference =
    CheckBoxPreference(context).also {
      it.title = title
      it.isChecked = checked
      it.isPersistent = false
      it.isIconSpaceReserved = false
      it.layoutResource = R.layout.listitem_2texts
      it.setOnPreferenceChangeListener { _, value ->
        onChange(value as Boolean)
        true
      }
      addPreference(it)
    }

  /**
   * Adds a row titled [title] that chooses List or Grid, with Grid chosen when [grid], and calls
   * [onChoose] with whether Grid was chosen.
   */
  protected fun PreferenceGroup.showAs(@StringRes title: Int, grid: Boolean, onChoose: (Boolean) -> Unit): Preference {
    val choices = listOf<CharSequence>(getString(R.string.value_listview), getString(R.string.value_gridview))
    val chosen = if (grid) 1 else 0
    return action(getString(title), choices[chosen]) {
      choose(getString(title), choices, chosen) { onChoose(it == 1) }
    }
  }

  /**
   * Adds a Columns row that chooses the column count of a grid from [ListGrid.choices], with
   * [columns] chosen, and calls [onChoose] with the count chosen.
   */
  protected fun PreferenceGroup.gridColumns(columns: Int, onChoose: (Int) -> Unit): Preference {
    val choices =
      ListGrid.choices.map<Int, CharSequence> {
        if (it == ListGrid.AUTOMATIC) getString(R.string.list_grid_columns_automatic) else it.toString()
      }
    val chosen = ListGrid.choices.indexOf(columns).coerceAtLeast(0)
    val title = getString(R.string.title_pref_overview_columns)
    return action(title, choices[chosen]) { choose(title, choices, chosen) { onChoose(ListGrid.choices[it]) } }
  }

  protected fun dialog(): MaterialAlertDialogBuilder = MaterialAlertDialogBuilder(requireActivity())

  /** Asks for a choice of [items], with [checked] chosen, and calls [onChoose] with its index. */
  protected fun choose(title: CharSequence, items: List<CharSequence>, checked: Int = -1, onChoose: (Int) -> Unit) {
    val builder = dialog().setTitle(title)
    if (checked >= 0) {
      builder.setSingleChoiceItems(items.toTypedArray(), checked) { dialog, which ->
        dialog.dismiss()
        onChoose(which)
      }
    } else {
      builder.setItems(items.toTypedArray()) { _, which -> onChoose(which) }
    }
    builder.setNegativeButton(android.R.string.cancel, null).show()
  }

  /**
   * Asks for one of the commands of [category], titled [title], first its group in a category with
   * groups, such as Scripts, and calls [then] with it.
   */
  protected fun chooseCommandIn(
    category: Commands.Category,
    title: CharSequence,
    then: (Commands.Command) -> Unit,
  ) =
    CommandPicker.choose(
      category,
      title,
      { listTitle, items, onChoose -> choose(listTitle, items, onChoose = onChoose) },
      then,
    )

  /**
   * Asks for one of the installed apps, and calls [then] with its package name and name. The first
   * choice, Search, lists the apps whose names contain a text. [first] names a choice listed before
   * the apps, which calls [then] with empty texts.
   */
  protected fun chooseApp(first: CharSequence? = null, then: (String, String) -> Unit) {
    val context = requireContext().applicationContext
    APP_LOADER.execute {
      val apps = installedApps(context)
      activity?.runOnUiThread {
        if (!isAdded) return@runOnUiThread
        val choices = listOfNotNull(first?.let { Triple("", "", it.toString()) }) + apps
        val search = getString(android.R.string.search_go)
        choose(getString(R.string.notification_choose_app), listOf(search) + choices.map { it.third }) { index ->
          if (index > 0) {
            choices[index - 1].let { then(it.first, it.second) }
            return@choose
          }
          askText(search, inputType = InputType.TYPE_CLASS_TEXT) { text, _, _ ->
            val found = apps.filter { it.third.contains(text, ignoreCase = true) || it.first.contains(text, ignoreCase = true) }
            if (found.isEmpty()) {
              getString(R.string.keyboard_shortcuts_no_results)
            } else {
              choose(getString(R.string.notification_choose_app), found.map { it.third }) { then(found[it].first, found[it].second) }
              null
            }
          }
        }
      }
    }
  }

  /**
   * Asks for a text, with [text] filled in, and an optional switch such as "Regular expression".
   * [onDone] gets the text and the switch, and returns an error to show, or null. The dialog
   * closes before [onDone] runs, and opens again with the error shown if there is one.
   * [inputType] and [secondInputType] are the input types of the text fields. [pick] is a button
   * shown below the text fields, and [choice] and [secondChoice] are lists shown below it. [insert]
   * is a button that types in one of the text fields.
   */
  protected fun askText(
    title: CharSequence,
    text: String = "",
    hint: CharSequence? = null,
    message: CharSequence? = null,
    checkLabels: List<CharSequence> = emptyList(),
    checked: List<Boolean> = emptyList(),
    secondHint: CharSequence? = null,
    secondText: String = "",
    inputType: Int = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE,
    secondInputType: Int = InputType.TYPE_CLASS_TEXT,
    pick: DialogPick? = null,
    choice: DialogChoice? = null,
    secondChoice: DialogChoice? = null,
    insert: InsertButton? = null,
    error: CharSequence? = null,
    onDone: (String, String, List<Boolean>) -> String?,
  ) {
    val context = requireContext()
    val padding = (20 * resources.displayMetrics.density).toInt()
    val layout =
      LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(padding, padding / 2, padding, 0)
      }
    // Enter in a single-line field that is the only one presses OK.
    val enterPressesOk = secondHint == null && inputType and InputType.TYPE_TEXT_FLAG_MULTI_LINE == 0
    // With more than one control, each has a label shown above it, as a hint is hidden by the text
    // in the field.
    val labelled = secondHint != null || pick != null || choice != null || secondChoice != null
    val edit =
      KeyboardSafeEditText(context).apply {
        id = View.generateViewId()
        setText(text)
        // The title labels the field when there is no hint.
        if (labelled && hint != null) addLabel(layout, hint, this) else this.hint = hint ?: title
        this.inputType = inputType
        if (enterPressesOk) imeOptions = EditorInfo.IME_ACTION_DONE
        setSelection(text.length)
      }
    layout.addView(edit, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
    if (insert?.inSecond == false) addInsertButton(layout, insert, edit)
    val second =
      secondHint?.let {
        KeyboardSafeEditText(context).apply {
          id = View.generateViewId()
          setText(secondText)
          addLabel(layout, it, this)
          this.inputType = secondInputType
        }.also { layout.addView(it, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT) }
      }
    if (insert?.inSecond == true && second != null) addInsertButton(layout, insert, second)
    if (pick != null) {
      // The name and the value are one item, as "App: WhatsApp".
      fun shown(value: CharSequence): String = getString(R.string.dialog_label_value, pick.label, value)
      val button =
        Button(context).apply {
          id = View.generateViewId()
          isAllCaps = false
          this.text = shown(pick.value)
        }
      button.setOnClickListener {
        pick.pick { value ->
          pick.value = value
          button.text = shown(value)
        }
      }
      layout.addView(button, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
    }
    for (list in listOfNotNull(choice, secondChoice)) {
      val spinner =
        Spinner(context).apply {
          id = View.generateViewId()
          adapter =
            object : ArrayAdapter<CharSequence>(context, android.R.layout.simple_spinner_item, list.items) {
                // With labelInValue, the chosen item shows as "Name: value"; the open list shows
                // the values alone.
                override fun getView(position: Int, convertView: View?, parent: ViewGroup): View =
                  super.getView(position, convertView, parent).also { view ->
                    if (list.labelInValue) {
                      (view as? TextView)?.text =
                        getString(R.string.dialog_label_value, list.label, list.items[position])
                    }
                  }
              }
              .apply { setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }
          setSelection(list.selected.coerceIn(0, (list.items.size - 1).coerceAtLeast(0)))
          onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {
              override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                list.selected = position
              }

              override fun onNothingSelected(parent: AdapterView<*>?) {}
            }
        }
      if (!list.labelInValue) addLabel(layout, list.label, spinner)
      layout.addView(spinner, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
    }
    val boxes =
      checkLabels.mapIndexed { index, label ->
        CheckBox(context).apply {
          this.text = label
          isChecked = checked.getOrElse(index) { false }
        }.also { layout.addView(it) }
      }
    val dialog =
      dialog()
        .setTitle(title)
        .apply { if (message != null) setMessage(message) }
        // The controls scroll, so that a dialog shorter than them, with the keyboard shown or a
        // large font, doesn't cut off the second field and the checkboxes. Screen readers skip
        // controls that are cut off.
        .setView(ScrollView(context).apply { addView(layout) })
        .setPositiveButton(android.R.string.ok, null)
        .setNegativeButton(android.R.string.cancel, null)
        .create()
    dialog.setOnShowListener {
      val ok = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
      ok?.setOnClickListener {
        val entered = edit.text.toString()
        val secondEntered = second?.text?.toString().orEmpty()
        val checks = boxes.map { it.isChecked }
        // The dialog and the keyboard close first. Saving and rebuilding the screen while the
        // keyboard was still shown held up the main thread, and with it the keyboard and speech.
        dialog.dismiss()
        Handler(Looper.getMainLooper()).post {
          if (!isAdded) return@post
          val newError = onDone(entered.trim(), secondEntered, checks) ?: return@post
          askText(
            title = title,
            text = entered,
            hint = hint,
            message = message,
            checkLabels = checkLabels,
            checked = checks,
            secondHint = secondHint,
            secondText = secondEntered,
            inputType = inputType,
            secondInputType = secondInputType,
            pick = pick,
            choice = choice,
            secondChoice = secondChoice,
            insert = insert,
            error = newError,
            onDone = onDone,
          )
        }
      }
      if (enterPressesOk) {
        edit.setOnEditorActionListener { _, actionId, event ->
          when {
            actionId == EditorInfo.IME_ACTION_DONE -> {
              ok?.let { KeyboardFirstClose.click(it) }
              true
            }
            event?.keyCode == KeyEvent.KEYCODE_ENTER -> {
              if (event.action == KeyEvent.ACTION_DOWN) ok?.let { KeyboardFirstClose.click(it) }
              true
            }
            else -> false
          }
        }
      }
    }
    dialog.show()
    edit.requestFocus()
    if (error != null) edit.error = error
  }

  /** Adds [text] to [layout] as the label shown above [view], which it names for screen readers. */
  private fun addLabel(layout: LinearLayout, text: CharSequence, view: View) {
    val label =
      TextView(layout.context).apply {
        this.text = text
        labelFor = view.id
      }
    layout.addView(label, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
  }

  /** Adds [button] to [layout], which types in [field] at the cursor, in place of selected text. */
  private fun addInsertButton(layout: LinearLayout, button: InsertButton, field: EditText) {
    layout.addView(
      Button(layout.context).apply {
        text = button.label
        setOnClickListener {
          button.choose { inserted ->
            val from = field.selectionStart.coerceAtLeast(0)
            val to = field.selectionEnd.coerceAtLeast(0)
            field.text.replace(minOf(from, to), maxOf(from, to), inserted)
            field.requestFocus()
          }
        }
      },
      ViewGroup.LayoutParams.WRAP_CONTENT,
      ViewGroup.LayoutParams.WRAP_CONTENT,
    )
  }

  /**
   * A button named [label] below the text field of a text dialog, or below its second one for
   * [inSecond]. [choose] asks for the text to type and gives it to its argument.
   */
  protected class InsertButton(
    val label: CharSequence,
    val inSecond: Boolean = false,
    val choose: (insert: (String) -> Unit) -> Unit,
  )

  /**
   * A button in a text dialog that shows its [label] and [value] as one item, and when pressed runs
   * [pick], which asks for a new value and gives it to its argument.
   */
  class DialogPick(
    val label: CharSequence,
    var value: CharSequence,
    val pick: (set: (CharSequence) -> Unit) -> Unit,
  )

  /**
   * A list in a text dialog, named [label], of which [selected] is the item chosen. With
   * [labelInValue], the list shows its name and the chosen item as one item, instead of a label
   * above it.
   */
  class DialogChoice(
    val label: CharSequence,
    val items: List<CharSequence>,
    var selected: Int = 0,
    val labelInValue: Boolean = false,
  )

  protected fun confirm(message: CharSequence, @StringRes button: Int, onYes: () -> Unit) {
    dialog()
      .setMessage(message)
      .setPositiveButton(button) { _, _ -> onYes() }
      .setNegativeButton(android.R.string.cancel, null)
      .show()
  }

  /**
   * Calls [onYes], which deletes all [count] items of a list, after asking first when there is more
   * than one.
   */
  protected fun confirmDeleteAll(count: Int, onYes: () -> Unit) {
    if (count <= 1) return onYes()
    confirm(resources.getQuantityString(R.plurals.confirm_delete_all, count, count), R.string.confirm_delete, onYes)
  }

  protected fun toast(@StringRes text: Int) {
    Toast.makeText(requireContext(), text, Toast.LENGTH_SHORT).show()
  }

  protected fun saveApps(apps: Map<String, AppSettings>) {
    prefs.edit().putString(NotificationSettings.Companion.Keys.APPS, NotificationSettings.appsToJson(apps)).apply()
  }

  protected fun setApp(packageName: String, change: (AppSettings) -> AppSettings) {
    val apps = settings.apps.toMutableMap()
    apps[packageName] = change(apps[packageName] ?: AppSettings())
    saveApps(apps)
  }

  companion object {
    private val APP_LOADER = Executors.newSingleThreadExecutor()

    /**
     * Returns every installed app as its package name, name and shown text, by name. The shown text
     * adds the package name to a name that more than one app has.
     */
    fun installedApps(context: Context): List<Triple<String, String, String>> {
      val apps =
        context.packageManager
          .getInstalledApplications(0)
          .map { it.packageName to NotificationReader.appName(context, it.packageName) }
          .sortedWith(compareBy({ it.second.lowercase() }, { it.first }))
      val repeated = apps.groupingBy { it.second }.eachCount().filterValues { it > 1 }.keys
      return apps.map { (packageName, name) ->
        Triple(packageName, name, if (name in repeated && name != packageName) "$name ($packageName)" else name)
      }
    }

    const val ARG_PACKAGE = "package"

    fun modeText(context: Context, mode: AppMode): String =
      context.getString(
        when (mode) {
          AppMode.DEFAULT -> R.string.notification_app_mode_default
          AppMode.READ -> R.string.notification_app_mode_read
          AppMode.PRIVATE -> R.string.notification_app_mode_private
          AppMode.PRIORITY -> R.string.notification_app_mode_priority
          AppMode.IGNORE -> R.string.notification_app_mode_ignore
        }
      )

    fun outcomeText(context: Context, outcome: Outcome): String =
      context.getString(
        when (outcome) {
          Outcome.READ -> R.string.notification_outcome_read
          Outcome.STOPPED -> R.string.notification_outcome_stopped
          Outcome.SPEECH_OFF -> R.string.notification_outcome_speech_off
          Outcome.DO_NOT_DISTURB -> R.string.notification_outcome_dnd
          Outcome.TOUCHING -> R.string.notification_outcome_touching
          Outcome.APP_IGNORED -> R.string.notification_outcome_app
          Outcome.ONGOING -> R.string.notification_outcome_ongoing
          Outcome.FOREGROUND_SERVICE -> R.string.notification_outcome_foreground
          Outcome.LOW_PRIORITY -> R.string.notification_outcome_low_priority
          Outcome.SYSTEM -> R.string.notification_outcome_system
          Outcome.MEDIA -> R.string.notification_outcome_media
          Outcome.GROUP_SUMMARY -> R.string.notification_outcome_group_summary
          Outcome.PROGRESS -> R.string.notification_outcome_progress
          Outcome.REQUIRED_WORDS_MISSING -> R.string.notification_outcome_required
          Outcome.BLOCKED_WORD -> R.string.notification_outcome_blocked
          Outcome.EMPTY -> R.string.notification_outcome_empty
          Outcome.REPEAT -> R.string.notification_outcome_repeat
          Outcome.COOLDOWN -> R.string.notification_outcome_cooldown
          Outcome.QUIET_HOURS -> R.string.notification_outcome_quiet_hours
          Outcome.SCREEN_ON -> R.string.notification_outcome_screen_on
          Outcome.SCREEN_OFF -> R.string.notification_outcome_screen_off
          Outcome.LOCKED -> R.string.notification_outcome_locked
          Outcome.HEADPHONES_CONNECTED -> R.string.notification_outcome_headphones
          Outcome.HEADPHONES_NOT_CONNECTED -> R.string.notification_outcome_no_headphones
          Outcome.RINGER_SILENT -> R.string.notification_outcome_silent
          Outcome.RINGER_VIBRATE -> R.string.notification_outcome_vibrate
          Outcome.MEDIA_PLAYING -> R.string.notification_outcome_media_playing
          Outcome.CAR -> R.string.notification_outcome_car
          Outcome.RULE -> R.string.notification_outcome_rule
          Outcome.BUSY -> R.string.notification_outcome_busy
          Outcome.CALL -> R.string.notification_outcome_call
          Outcome.WAITING -> R.string.notification_outcome_waiting
          Outcome.READ_IN_SANDFLY_VOICE -> R.string.notification_outcome_sandfly_voice
          Outcome.SILENCED -> R.string.notification_outcome_silenced
          Outcome.CANCELLED -> R.string.notification_outcome_cancelled
          Outcome.TOO_MANY -> R.string.notification_outcome_too_many
        }
      )
  }
}

/** Notifications > Apps: how each app's notifications are read, and other apps'. */
class NotificationAppsFragment : NotificationCodeFragment(R.string.notification_apps_title) {
  private var installed: List<Pair<String, String>>? = null

  override fun build(screen: PreferenceGroup) {
    val context = requireContext()
    val settings = settings
    val others = listOf(AppMode.READ, AppMode.PRIVATE, AppMode.IGNORE)
    screen.action(getString(R.string.notification_other_apps_title), modeText(context, settings.otherApps)) {
      choose(getString(R.string.notification_other_apps_title), others.map { modeText(context, it) }, others.indexOf(settings.otherApps)) {
        prefs.edit().putString(NotificationSettings.Companion.Keys.OTHER_APPS, others[it].name).apply()
        rebuild()
      }
    }
    val apps = screen.category(R.string.notification_apps_category)
    val list = installed
    if (list == null) {
      apps.action(getString(R.string.notification_apps_loading)) {}
      loadApps(context)
      return
    }
    val voiceNames = voiceProfileNames(context)
    for ((packageName, label) in list) {
      val app = settings.app(packageName)
      val summary =
        listOfNotNull(
            modeText(context, app.mode),
            app.spokenName.takeIf { it.isNotEmpty() }?.let { getString(R.string.notification_app_said_as, it) },
            app.voiceProfile?.let { id ->
              if (id.isEmpty()) getString(R.string.notification_action_voice_sandfly)
              else getString(R.string.notification_action_voice_value, voiceNames[id] ?: getString(R.string.notification_voice_removed))
            },
          )
          .joinToString(", ")
      apps.link(label, summary, NotificationAppFragment::class.java) { putString(ARG_PACKAGE, packageName) }
    }
  }

  /** Lists the launchable apps, the apps with settings, and those in the history, by name. */
  private fun loadApps(context: Context) {
    val appContext = context.applicationContext
    val known = settings.apps.keys + NotificationHistory.all().map { it.info.packageName }
    EXECUTOR.execute {
      val pm = appContext.packageManager
      val launchable =
        pm.queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0)
          .map { it.activityInfo.packageName }
      val list =
        (launchable + known)
          .distinct()
          .filter { it != appContext.packageName }
          .map { it to NotificationReader.appName(appContext, it) }
          .sortedBy { it.second.lowercase() }
      activity?.runOnUiThread {
        if (!isAdded) return@runOnUiThread
        installed = list
        rebuild()
      }
    }
  }

  private companion object {
    val EXECUTOR = Executors.newSingleThreadExecutor()
  }
}

/** The notification settings of one app. */
class NotificationAppFragment : NotificationCodeFragment(R.string.notification_apps_title) {
  private val packageName: String by lazy { requireArguments().getString(ARG_PACKAGE).orEmpty() }

  override fun getTitle(): CharSequence = NotificationReader.appName(requireContext(), packageName)

  override fun build(screen: PreferenceGroup) {
    val context = requireContext()
    val app = settings.app(packageName)
    val modes = AppMode.entries
    screen.action(getString(R.string.notification_app_mode_title), modeText(context, app.mode)) {
      choose(getString(R.string.notification_app_mode_title), modes.map { modeText(context, it) }, modes.indexOf(app.mode)) { index ->
        setApp(packageName) { it.copy(mode = modes[index]) }
        rebuild()
      }
    }
    screen.action(
      getString(R.string.notification_app_name_title),
      app.spokenName.ifEmpty { NotificationReader.appName(context, packageName) },
    ) {
      askText(getString(R.string.notification_app_name_title), app.spokenName, NotificationReader.appName(context, packageName)) { text, _, _ ->
        setApp(packageName) { it.copy(spokenName = text) }
        rebuild()
        null
      }
    }
    val cooldowns = listOf<Int?>(null) + (NotificationChoices.of(context, NotificationSettings.Companion.Keys.COOLDOWN)?.map { it.first } ?: emptyList())
    fun cooldownText(value: Int?) =
      if (value == null) getString(R.string.notification_app_mode_default) else NotificationChoices.duration(context, value)
    screen.action(getString(R.string.notification_cooldown_title), cooldownText(app.cooldownSeconds)) {
      choose(getString(R.string.notification_cooldown_title), cooldowns.map { cooldownText(it) }, cooldowns.indexOf(app.cooldownSeconds)) { index ->
        setApp(packageName) { it.copy(cooldownSeconds = cooldowns[index]) }
        rebuild()
      }
    }
    screen.action(
      getString(R.string.notification_format_title),
      app.format.ifEmpty { getString(R.string.notification_app_mode_default) },
    ) {
      askText(
        getString(R.string.notification_format_title),
        app.format.ifEmpty { settings.format },
        message = getString(R.string.notification_format_message),
      ) { text, _, _ ->
        setApp(packageName) { it.copy(format = if (text == settings.format) "" else text) }
        rebuild()
        null
      }
    }
    // Null is the voice of every notification, empty SandFly's voice.
    val voiceNames = voiceProfileNames(context)
    val voiceIds = listOf<String?>(null, "") + voiceNames.keys
    fun voiceText(id: String?) =
      when (id) {
        null -> getString(R.string.notification_app_mode_default)
        "" -> getString(R.string.notification_voice_sandfly)
        else -> voiceNames[id] ?: getString(R.string.notification_voice_removed)
      }
    screen.action(getString(R.string.notification_voice_title), voiceText(app.voiceProfile)) {
      choose(getString(R.string.notification_voice_title), voiceIds.map { voiceText(it) }, voiceIds.indexOf(app.voiceProfile)) { index ->
        setApp(packageName) { it.copy(voiceProfile = voiceIds[index]) }
        rebuild()
      }
    }
    if (!app.isEmpty) {
      screen.action(getString(R.string.notification_app_reset)) {
        val apps = settings.apps.toMutableMap()
        apps.remove(packageName)
        saveApps(apps)
        rebuild()
      }
    }
  }
}

/** Notifications > Words: words that are needed, that block, that keep private, and replacements. */
class NotificationWordsFragment : NotificationCodeFragment(R.string.notification_words_title) {
  override fun build(screen: PreferenceGroup) {
    val settings = settings
    matchList(screen, R.string.notification_required_title, NotificationSettings.Companion.Keys.REQUIRED, settings.requiredWords)
    matchList(screen, R.string.notification_blocked_title, NotificationSettings.Companion.Keys.BLOCKED, settings.blockedWords)
    matchList(screen, R.string.notification_private_title, NotificationSettings.Companion.Keys.PRIVATE, settings.privateWords)
    val replacements = screen.category(R.string.notification_replacements_title)
    replacements.action(getString(R.string.notification_add_replacement)) { editReplacement(settings.replacements, -1) }
    settings.replacements.forEachIndexed { index, replacement ->
      val title = getString(R.string.notification_replacement_item, replacement.find, replacement.replace)
      replacements.action(title, if (replacement.regex) getString(R.string.notification_regex) else null) {
        choose(title, listOf(getString(R.string.notification_edit), getString(R.string.notification_remove))) {
          if (it == 0) editReplacement(settings.replacements, index)
          else saveReplacements(settings.replacements.filterIndexed { i, _ -> i != index })
        }
      }
    }
  }

  private fun matchList(screen: PreferenceGroup, @StringRes title: Int, key: String, list: List<TextMatch>) {
    val category = screen.category(title)
    category.action(getString(R.string.notification_add_word)) { editMatch(key, list, -1) }
    list.forEachIndexed { index, match ->
      category.action(match.text, if (match.regex) getString(R.string.notification_regex) else null) {
        choose(match.text, listOf(getString(R.string.notification_edit), getString(R.string.notification_remove))) {
          if (it == 0) editMatch(key, list, index)
          else saveMatches(key, list.filterIndexed { i, _ -> i != index })
        }
      }
    }
  }

  private fun editMatch(key: String, list: List<TextMatch>, index: Int) {
    val current = list.getOrNull(index)
    askText(
      getString(if (current == null) R.string.notification_add_word else R.string.notification_edit),
      current?.text.orEmpty(),
      checkLabels = listOf(getString(R.string.notification_regex)),
      checked = listOf(current?.regex == true),
    ) { text, _, checks ->
      if (text.isEmpty()) return@askText getString(R.string.notification_enter_text)
      if (checks[0] && !TextMatch.isValidRegex(text)) return@askText getString(R.string.notification_invalid_regex)
      val match = TextMatch(text, checks[0])
      saveMatches(key, if (index < 0) list + match else list.mapIndexed { i, m -> if (i == index) match else m })
      null
    }
  }

  private fun editReplacement(list: List<Replacement>, index: Int) {
    val current = list.getOrNull(index)
    askText(
      getString(if (current == null) R.string.notification_add_replacement else R.string.notification_edit),
      current?.find.orEmpty(),
      hint = getString(R.string.notification_replace_find),
      secondHint = getString(R.string.notification_replace_with),
      secondText = current?.replace.orEmpty(),
      checkLabels = listOf(getString(R.string.notification_whole_words), getString(R.string.notification_regex)),
      checked = listOf(current?.wholeWord ?: true, current?.regex == true),
    ) { find, replace, checks ->
      if (find.isEmpty()) return@askText getString(R.string.notification_enter_text)
      if (checks[1] && !TextMatch.isValidRegex(find)) return@askText getString(R.string.notification_invalid_regex)
      val replacement = Replacement(find, replace, regex = checks[1], wholeWord = checks[0])
      saveReplacements(if (index < 0) list + replacement else list.mapIndexed { i, r -> if (i == index) replacement else r })
      null
    }
  }

  private fun saveMatches(key: String, list: List<TextMatch>) {
    prefs.edit().putString(key, NotificationSettings.matchesToJson(list)).apply()
    rebuild()
  }

  private fun saveReplacements(list: List<Replacement>) {
    prefs.edit().putString(NotificationSettings.Companion.Keys.REPLACEMENTS, NotificationSettings.replacementsToJson(list)).apply()
    rebuild()
  }
}

/**
 * Notifications > History: the notifications that arrived since SandFly started, whether each
 * was read, and settings made from one.
 */
class NotificationHistoryFragment : NotificationCodeFragment(R.string.notification_history_title) {
  private val onChange: () -> Unit = { if (isResumed) rebuild() }

  override fun onResume() {
    super.onResume()
    NotificationHistory.addListener(onChange)
  }

  override fun onPause() {
    NotificationHistory.removeListener(onChange)
    super.onPause()
  }

  override fun build(screen: PreferenceGroup) {
    val context = requireContext()
    screen.switch(getString(R.string.notification_history_keep), settings.history) {
      prefs.edit().putBoolean(NotificationSettings.Companion.Keys.HISTORY, it).apply()
      if (!it) NotificationHistory.clear()
    }
    val entries = NotificationHistory.all()
    if (entries.isNotEmpty()) {
      screen.action(getString(R.string.notification_history_clear)) {
        confirmDeleteAll(entries.size) { NotificationHistory.clear() }
      }
    }
    val list = screen.category(R.string.notification_history_category)
    if (entries.isEmpty()) {
      list.action(getString(R.string.notification_history_empty)) {}
      return
    }
    val time = DateFormat.getTimeFormat(context)
    for (entry in entries) {
      val title = listOf(entry.info.appName, entry.info.title).filter { it.isNotBlank() }.joinToString(": ")
      val summary =
        listOf(time.format(Date(entry.arrivedAtMillis)), outcomeText(context, entry.outcome), entry.spoken)
          .filter { it.isNotBlank() }
          .joinToString(". ")
      list.action(title, summary) { entryActions(entry) }
    }
  }

  private fun entryActions(entry: NotificationHistory.Entry) {
    val context = requireContext()
    val app = entry.info.appName
    val packageName = entry.info.packageName
    val similar = entry.info.text.ifBlank { entry.info.title }
    val actions =
      listOf<Pair<CharSequence, () -> Unit>>(
        getString(R.string.notification_history_ignore_app, app) to {
          setApp(packageName) { it.copy(mode = AppMode.IGNORE) }
          toast(R.string.notification_saved)
        },
        getString(R.string.notification_history_private_app, app) to {
          setApp(packageName) { it.copy(mode = AppMode.PRIVATE) }
          toast(R.string.notification_saved)
        },
        getString(R.string.notification_history_priority_app, app) to {
          setApp(packageName) { it.copy(mode = AppMode.PRIORITY) }
          toast(R.string.notification_saved)
        },
        getString(R.string.notification_history_block_similar) to {
          val pattern = NotificationText.similarPattern(similar)
          val blocked = settings.blockedWords + TextMatch(pattern, regex = true)
          prefs.edit().putString(NotificationSettings.Companion.Keys.BLOCKED, NotificationSettings.matchesToJson(blocked)).apply()
          toast(R.string.notification_saved)
        },
        getString(R.string.notification_history_copy) to {
          context.getSystemService(ClipboardManager::class.java)
            ?.setPrimaryClip(ClipData.newPlainText(app, listOf(entry.info.title, entry.info.content).filter { it.isNotBlank() }.joinToString("\n")))
          toast(R.string.notification_copied)
        },
      )
    choose(listOf(app, entry.info.title).filter { it.isNotBlank() }.joinToString(": "), actions.map { it.first }) {
      actions[it].second()
    }
  }
}

/** The names of the voice profiles, by ID, as the voice profile settings show them. */
internal fun voiceProfileNames(context: Context): Map<String, String> =
  VoiceProfiles.names(
    SharedPreferencesUtils.getSharedPreferences(context),
    context.getString(R.string.voice_profile_default),
  ) {
    context.getString(R.string.voice_profile_new_name, it)
  }
