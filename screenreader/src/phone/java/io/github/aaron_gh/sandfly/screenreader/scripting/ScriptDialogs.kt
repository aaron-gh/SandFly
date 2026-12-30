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

package io.github.aaron_gh.sandfly.screenreader.scripting

import android.R as AndroidR
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.text.InputType
import android.view.View
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ListView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.view.ContextThemeWrapper
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.utils.material.MaterialComponentUtils
import io.github.aaron_gh.sandfly.utils.widget.DialogUtils
import org.json.JSONArray
import org.json.JSONObject
import io.github.aaron_gh.sandfly.utils.widget.KeyboardSafeEditText

class ChoiceList(
  context: Context,
  private val options: List<Pair<String, String>>,
  private val selected: String?,
  onPick: (String) -> Unit,
) {
  private var shown = options
  private val list =
    ListView(context).apply {
      choiceMode = ListView.CHOICE_MODE_SINGLE
      setOnItemClickListener { _, _, position, _ -> onPick(shown[position].first) }
    }

  val view: View =
    LinearLayout(context).apply {
      orientation = LinearLayout.VERTICAL
      if (options.size > FILTER_FROM) {
        val filter =
          KeyboardSafeEditText(context).apply {
            hint = context.getString(R.string.script_list_filter)
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
            isSingleLine = true
            doAfterTextChanged { show(it?.toString().orEmpty()) }
          }
        addView(filter, MATCH_PARENT, WRAP_CONTENT)
      }
      addView(list, MATCH_PARENT, WRAP_CONTENT)
    }

  init {
    show("")
  }

  private fun show(filter: String) {
    val wanted = filter.trim()
    shown =
      options.filter { (value, label) ->
        label.contains(wanted, ignoreCase = true) || value.contains(wanted, ignoreCase = true)
      }
    val labels = shown.map { it.second }
    list.adapter =
      ArrayAdapter(list.context, AndroidR.layout.simple_list_item_single_choice, labels)
    val checked = shown.indexOfFirst { it.first == selected }
    if (checked >= 0) {
      list.setItemChecked(checked, true)
      // In a long list, the chosen value can be far from the top.
      list.setSelection(checked)
    }
  }

  private companion object {
    const val FILTER_FROM = 10
  }
}

class ScriptDialogs(private val context: Context) {
  private interface Window {
    fun setTitle(title: String)

    fun close()
  }

  private class Open(val owner: String, val id: Int?, val window: Window, val form: ScriptForm?)

  private val mainHandler = Handler(Looper.getMainLooper())
  // Dialogs and windows on screen, the top one last. A script's confirm or prompt opens over its
  // own window, which stays open under it.
  private val open = ArrayList<Open>()
  // What the script thread reads of [open].
  @Volatile private var openOwners: Set<String> = emptySet()

  /** Whether a dialog or window of script [owner] is on screen. */
  fun hasOpen(owner: String): Boolean = owner in openOwners

  private fun updateOwners() {
    openOwners = open.mapTo(HashSet()) { it.owner }
  }

  private fun closed(window: Window) {
    open.removeAll { it.window === window }
    updateOwners()
  }

  fun choose(
    owner: String,
    title: String,
    options: List<Pair<String, String>>,
    selected: String?,
    done: (String?) -> Unit,
  ) =
    show(owner, null, title, null, cancel(), done) { finish ->
      setView(ChoiceList(context, options, selected, finish).view)
    }

  fun prompt(owner: String, title: String, text: String, hint: String, done: (String?) -> Unit) =
    show(owner, null, title, null, cancel(), done) { finish ->
      val field =
        KeyboardSafeEditText(context).apply {
          setText(text)
          this.hint = hint
          inputType = InputType.TYPE_CLASS_TEXT
          setSelectAllOnFocus(true)
          post { requestFocus() }
        }
      setView(field)
      setPositiveButton(AndroidR.string.ok) { _, _ -> finish(field.text.toString()) }
    }

  fun confirm(
    owner: String,
    title: String,
    message: String,
    ok: String?,
    cancel: String?,
    done: (Boolean) -> Unit,
  ) =
    show<Boolean>(owner, null, title, message, cancel ?: cancel(), { done(it == true) }) { finish ->
      setPositiveButton(ok ?: context.getString(AndroidR.string.ok)) { _, _ -> finish(true) }
    }

  fun alert(owner: String, title: String, message: String, done: () -> Unit) =
    show<Boolean>(owner, null, title, message, null, { done() }) { finish ->
      setPositiveButton(AndroidR.string.ok) { _, _ -> finish(true) }
    }

  fun form(
    owner: String,
    id: Int,
    title: String,
    items: JSONArray?,
    fullScreen: Boolean,
    emit: (JSONObject) -> Unit,
  ) {
    lateinit var form: ScriptForm
    val closed = { _: Unit? -> emit(closeEvent(id, form)) }
    show(owner, id, title, null, null, closed, { form }, fullScreen) { finish ->
      form = formOf(context, id, items, emit) { finish(Unit) }
      setView(form.view)
    }
  }

  /** Opens a form in the activity of the script [owner], named [name]. */
  fun activityForm(
    owner: String,
    name: String,
    id: Int,
    title: String,
    items: JSONArray?,
    emit: (JSONObject) -> Unit,
  ) = onMain {
    if (open.size >= MAX_OPEN) open.removeAt(0).window.close()
    lateinit var page: ScriptWindows.Page
    val window =
      object : Window {
        override fun setTitle(title: String) = ScriptWindows.setTitle(page, title)

        override fun close() = ScriptWindows.close(context, page)
      }
    // Not the activity, which the form can outlive.
    val themed = ContextThemeWrapper(context, R.style.NotificationListTheme)
    val form = formOf(themed, id, items, emit, window::close)
    page =
      ScriptWindows.Page(title, form.view) {
        closed(window)
        emit(closeEvent(id, form))
      }
    open.add(Open(owner, id, window, form))
    updateOwners()
    ScriptWindows.open(context, owner, name, page)
  }

  private fun formOf(
    context: Context,
    id: Int,
    items: JSONArray?,
    emit: (JSONObject) -> Unit,
    close: () -> Unit,
  ): ScriptForm {
    lateinit var form: ScriptForm
    form =
      ScriptForm(
        context,
        items,
        { item, event, value ->
          val sent = jsonObject("item" to item, "event" to event, "value" to value)
          emit(sent.put("dialog", id).put("values", form.values()))
        },
        close,
      )
    return form
  }

  private fun closeEvent(id: Int, form: ScriptForm): JSONObject =
    jsonObject("event" to "close", "dialog" to id, "values" to form.values())

  fun update(owner: String, id: Int, item: String, props: JSONObject) = onMain {
    formOf(owner, id)?.update(item, props)
  }

  fun add(owner: String, id: Int, item: JSONObject, after: String?) = onMain {
    formOf(owner, id)?.takeIf { it.size + ScriptForm.count(item) <= MAX_ITEMS }?.add(item, after)
  }

  fun remove(owner: String, id: Int, item: String) = onMain { formOf(owner, id)?.remove(item) }

  fun focus(owner: String, id: Int, item: String) = onMain { formOf(owner, id)?.focus(item) }

  fun setTitle(owner: String, id: Int, title: String) = onMain {
    open.firstOrNull { it.owner == owner && it.id == id }?.window?.setTitle(title)
  }

  fun close(owner: String? = null, id: Int? = null) = onMain {
    open
      .filter { (owner == null || it.owner == owner) && (id == null || it.id == id) }
      .asReversed()
      .forEach { it.window.close() }
  }

  private fun formOf(owner: String, id: Int): ScriptForm? =
    open.firstOrNull { it.owner == owner && it.id == id }?.form

  private fun cancel(): String = context.getString(AndroidR.string.cancel)

  private fun onMain(action: () -> Unit) {
    mainHandler.post(action)
  }

  private fun <T> show(
    owner: String,
    id: Int?,
    title: String,
    message: String?,
    cancel: String?,
    done: (T?) -> Unit,
    form: () -> ScriptForm? = { null },
    fullScreen: Boolean = false,
    build: AlertDialog.Builder.(finish: (T) -> Unit) -> Unit,
  ) = onMain {
    // Scripts that open dialogs without closing them can't fill the screen with windows.
    // Taken out now: its dismiss listener runs later, after other dialogs queued at once.
    if (open.size >= MAX_OPEN) open.removeAt(0).window.close()
    // Over the activity of the script, dialogs are part of it, so that pages opened from it cover
    // them too.
    val activity = ScriptWindows.frontActivity(owner)
    var result: T? = null
    lateinit var dialog: AlertDialog
    val builder =
      MaterialComponentUtils.alertDialogBuilder(activity ?: context).setTitle(title).setMessage(message)
    builder.build { value ->
      result = value
      dialog.dismiss()
    }
    cancel?.let { builder.setNegativeButton(it, null) }
    val window =
      object : Window {
        override fun setTitle(title: String) = dialog.setTitle(title)

        override fun close() = dialog.dismiss()
      }
    val closeWithActivity = LifecycleEventObserver { _, event ->
      if (event == Lifecycle.Event.ON_DESTROY) dialog.dismiss()
    }
    builder.setOnDismissListener {
      activity?.lifecycle?.removeObserver(closeWithActivity)
      closed(window)
      done(result)
    }
    dialog = builder.create()
    if (activity == null) {
      dialog.window?.let(DialogUtils::setWindowTypeToDialog)
    } else {
      activity.lifecycle.addObserver(closeWithActivity)
    }
    open.add(Open(owner, id, window, form()))
    updateOwners()
    dialog.show()
    // Not before: AppCompat can't set up a window that has its decor view.
    if (activity != null) dialog.window?.let { ScriptWindows.track(it.decorView) }
    if (fullScreen) dialog.window?.setLayout(MATCH_PARENT, MATCH_PARENT)
  }

  private companion object {
    const val MAX_OPEN = 8
    const val MAX_ITEMS = 50
  }
}
