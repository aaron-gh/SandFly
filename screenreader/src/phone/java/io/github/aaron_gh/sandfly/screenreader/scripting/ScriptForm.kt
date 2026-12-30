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
import android.text.InputType
import android.util.TypedValue
import android.view.View
import android.view.View.MeasureSpec
import android.view.ViewGroup
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.widget.Button
import android.widget.CheckedTextView
import android.widget.EditText
import android.view.inputmethod.EditorInfo
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView
import androidx.appcompat.widget.SwitchCompat
import androidx.core.view.ViewCompat
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat.CollectionInfoCompat
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat.CollectionItemInfoCompat
import androidx.core.view.isVisible
import androidx.core.view.setPadding
import androidx.core.widget.NestedScrollView
import androidx.core.widget.doAfterTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import org.json.JSONArray
import io.github.aaron_gh.sandfly.utils.widget.KeyboardSafeEditText
import kotlin.math.roundToInt
import org.json.JSONObject

class ScriptForm(
  private val context: Context,
  items: JSONArray?,
  private val emit: (item: String, event: String, value: Any?) -> Unit,
  private val close: () -> Unit,
) {
  private val controls = LinkedHashMap<String, Control>()
  private val column =
    LinearLayout(context).apply {
      orientation = LinearLayout.VERTICAL
      setPadding(dp(PADDING_DP))
    }

  // The height that the form shows at once, for the height of its lists.
  private var viewport = 0

  val view: View =
    object : NestedScrollView(context) {
        override fun onMeasure(widthSpec: Int, heightSpec: Int) {
          if (MeasureSpec.getMode(heightSpec) != MeasureSpec.UNSPECIFIED) {
            viewport = MeasureSpec.getSize(heightSpec)
          }
          super.onMeasure(widthSpec, heightSpec)
        }
      }
      .apply {
        for (spec in items.items().filterIsInstance<JSONObject>()) {
          add(spec, after = null)
        }
        addView(column)
      }

  val size: Int
    get() = controls.size

  fun values(): JSONObject =
    JSONObject().apply {
      controls.forEach { (id, control) -> control.value()?.let { put(id, it) } }
    }

  fun update(id: String, props: JSONObject) = controls[id]?.update(props)

  /**
   * Adds an item after the one with id [after], or at the end; after an item in a row, after the
   * row. Ignores an id already used, also for the items of a row.
   */
  fun add(spec: JSONObject, after: String?) {
    val control = controlOf(spec)
    if (control.id in controls) return
    val index =
      after?.let { controls[it] }?.let { column.indexOfChild(inColumn(it.view)) + 1 } ?: -1
    controls[control.id] = control
    column.addView(control.view, index)
    if (control is Group) {
      for (childSpec in spec.optJSONArray("items").items().filterIsInstance<JSONObject>()) {
        val child = controlOf(childSpec)
        if (child.id in controls) continue
        controls[child.id] = child
        control.add(child)
        child.update(childSpec)
      }
    }
    control.update(spec)
  }

  /** Removes an item; a row with its items. */
  fun remove(id: String) {
    val control = controls.remove(id) ?: return
    (control.view.parent as? ViewGroup)?.removeView(control.view)
    if (control is Group) control.children.forEach { controls.remove(it.id) }
    controls.values.filterIsInstance<Group>().forEach { it.children.remove(control) }
  }

  /** [view], or the row that holds it: the view that is a child of the column. */
  private fun inColumn(view: View): View {
    var current = view
    while (true) {
      val parent = current.parent as? View ?: return current
      if (parent === column) return current
      current = parent
    }
  }

  /** Moves SandFly's focus to the item, or to its first row. */
  fun focus(id: String) = controls[id]?.focus()

  /** The most a list is high: the height of the form, or of the screen before it has one. */
  private fun maxListHeight(): Int {
    val shown = viewport.takeIf { it > 0 } ?: context.resources.displayMetrics.heightPixels
    return (shown - 2 * dp(PADDING_DP) - 2 * dp(GAP_DP)).coerceAtLeast(dp(MIN_LIST_DP))
  }

  private fun controlOf(spec: JSONObject): Control {
    val id = spec.optString("id")
    return when (val type = spec.optString("type")) {
      "label" -> Label(id, spec)
      "heading" -> Label(id, spec, heading = true)
      "items" -> Rows(id)
      "slider" -> Slider(id)
      "edit" -> Edit(id, spec)
      "switch" -> Switch(id)
      "button" -> Action(id, spec.optBoolean("close"))
      "row" -> Group(id)
      else -> Choices(id, spec.has("value") || spec.optBoolean("notify"))
    }
  }

  private fun dp(value: Int): Int =
    TypedValue.applyDimension(
        TypedValue.COMPLEX_UNIT_DIP,
        value.toFloat(),
        context.resources.displayMetrics,
      )
      .toInt()

  private abstract inner class Control(val id: String) {
    abstract val view: View
    protected var updating = false

    open fun value(): Any? = null

    open fun focusTarget(): View = view

    open fun focus() {
      val target = focusTarget()
      target.post {
        target.performAccessibilityAction(AccessibilityNodeInfoCompat.ACTION_ACCESSIBILITY_FOCUS, null)
      }
    }

    protected abstract fun apply(props: JSONObject)

    fun update(props: JSONObject) {
      updating = true
      try {
        apply(props)
        if (props.has("enabled")) setEnabled(view, props.optBoolean("enabled", true))
        if (props.has("visible")) view.isVisible = props.optBoolean("visible", true)
      } finally {
        updating = false
      }
    }

    protected fun changed(value: Any?) {
      if (!updating) emit(id, "change", value)
    }

    private fun setEnabled(view: View, enabled: Boolean) {
      view.isEnabled = enabled
      (view as? LinearLayout)?.let { group ->
        (0..<group.childCount).forEach { setEnabled(group.getChildAt(it), enabled) }
      }
    }
  }

  private inner class Label(id: String, spec: JSONObject, heading: Boolean = false) : Control(id) {
    override val view =
      TextView(context).apply {
        setPadding(0, dp(GAP_DP), 0, dp(GAP_DP))
        if (heading) {
          ViewCompat.setAccessibilityHeading(this, true)
          setTextAppearance(AndroidR.style.TextAppearance_Medium)
        }
        // Text to read by character, word or line, and to select and copy.
        if (spec.optBoolean("selectable")) setTextIsSelectable(true)
      }

    override fun apply(props: JSONObject) {
      props.text("label")?.let { view.text = it }
    }
  }

  private inner class Edit(id: String, spec: JSONObject) : Control(id) {
    private val label = TextView(context)
    private val field =
      KeyboardSafeEditText(context).apply {
        this.id = View.generateViewId()
        inputType = inputTypeOf(spec)
        if (spec.optBoolean("readOnly")) {
          // Text to read and select, not to change.
          showSoftInputOnFocus = false
          keyListener = null
          setTextIsSelectable(true)
        }
        if (spec.optBoolean("notify")) doAfterTextChanged { changed(it?.toString().orEmpty()) }
        if (spec.optBoolean("submit")) {
          if (!spec.optBoolean("multiline")) imeOptions = EditorInfo.IME_ACTION_DONE
          setOnEditorActionListener { _, _, _ ->
            emit(this@Edit.id, "submit", text.toString())
            true
          }
        }
      }
    override val view =
      LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        label.labelFor = field.id
        addView(label)
        addView(field)
      }

    override fun value(): Any = field.text.toString()

    override fun focusTarget(): View = field

    override fun apply(props: JSONObject) {
      props.text("label")?.let { label.text = it }
      props.text("hint")?.let { field.hint = it }
      props.text("value")?.takeIf { it != field.text.toString() }?.let(field::setText)
    }

    private fun inputTypeOf(spec: JSONObject): Int =
      when {
        spec.optBoolean("number") ->
          InputType.TYPE_CLASS_NUMBER or
            InputType.TYPE_NUMBER_FLAG_DECIMAL or
            InputType.TYPE_NUMBER_FLAG_SIGNED
        spec.optBoolean("password") ->
          InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        spec.optBoolean("multiline") ->
          InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE
        else -> InputType.TYPE_CLASS_TEXT
      }
  }

  /** A slider from min to max in steps. */
  private inner class Slider(id: String) : Control(id) {
    private val label = TextView(context)
    private var min = 0.0
    private var max = 100.0
    private var step = 1.0
    private val bar =
      SeekBar(context).apply {
        this.id = View.generateViewId()
        setOnSeekBarChangeListener(
          object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(bar: SeekBar, progress: Int, fromUser: Boolean) {
              if (fromUser) changed(value())
            }

            override fun onStartTrackingTouch(bar: SeekBar) {}

            override fun onStopTrackingTouch(bar: SeekBar) {}
          }
        )
      }
    override val view =
      LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(0, dp(GAP_DP), 0, dp(GAP_DP))
        label.labelFor = bar.id
        addView(label)
        addView(bar)
      }

    override fun value(): Any = min + bar.progress * step

    override fun focusTarget(): View = bar

    override fun apply(props: JSONObject) {
      props.text("label")?.let { label.text = it }
      val current = value() as Double
      // optDouble reads "NaN" and "Infinity", and roundToInt throws on them.
      if (props.has("min")) min = props.optDouble("min", min).takeIf { it.isFinite() } ?: min
      if (props.has("max")) max = props.optDouble("max", max).takeIf { it.isFinite() } ?: max
      if (props.has("step")) {
        step = props.optDouble("step", step).takeIf { it > 0 && it.isFinite() } ?: 1.0
      }
      bar.max = ((max - min) / step).toInt().coerceIn(1, MAX_STEPS)
      bar.keyProgressIncrement = 1
      val wanted =
        props.optDouble("value", current).takeIf { props.has("value") && it.isFinite() } ?: current
      bar.progress = ((wanted - min) / step).roundToInt().coerceIn(0, bar.max)
    }
  }

  /**
   * Rows of a list, laid out only as far as they are on screen, so that a long list doesn't build
   * thousands of views. Inside the form's scroll view, the list is at most as high as the form.
   */
  private abstract inner class RowList(id: String) : Control(id) {
    protected val label = TextView(context).apply { isVisible = false }
    protected var options: List<Pair<String, String>> = emptyList()
    private var enabled = true
    protected val list =
      object : RecyclerView(context) {
        override fun onMeasure(widthSpec: Int, heightSpec: Int) {
          // Without a limit, as in the form's scroll view, it would lay out every row.
          val most = maxListHeight()
          val mode = MeasureSpec.getMode(heightSpec)
          val unlimited =
            mode == MeasureSpec.UNSPECIFIED ||
              (mode == MeasureSpec.AT_MOST && MeasureSpec.getSize(heightSpec) > most)
          val capped =
            if (unlimited) MeasureSpec.makeMeasureSpec(most, MeasureSpec.AT_MOST) else heightSpec
          super.onMeasure(widthSpec, capped)
        }
      }
    override val view =
      LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(0, dp(GAP_DP), 0, dp(GAP_DP))
        addView(label)
      }

    init {
      list.layoutManager =
        object : LinearLayoutManager(context) {
          override fun getSelectionModeForAccessibility(
            recycler: RecyclerView.Recycler,
            state: RecyclerView.State,
          ): Int = selectionMode()

          override fun onInitializeAccessibilityNodeInfoForItem(
            recycler: RecyclerView.Recycler,
            state: RecyclerView.State,
            host: View,
            info: AccessibilityNodeInfoCompat,
          ) {
            val index = getPosition(host)
            info.setCollectionItemInfo(
              CollectionItemInfoCompat.obtain(index, 1, 0, 1, false, isSelected(index))
            )
          }
        }
      list.itemAnimator = null
      list.adapter =
        object : RecyclerView.Adapter<Row>() {
          override fun getItemCount(): Int = options.size

          override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Row =
            Row(rowView()).also { row ->
              row.itemView.layoutParams = RecyclerView.LayoutParams(MATCH_PARENT, WRAP_CONTENT)
              row.itemView.isFocusable = true
              row.itemView.setPadding(dp(GAP_DP), dp(ROW_DP), dp(GAP_DP), dp(ROW_DP))
              onCreated(row)
            }

          override fun onBindViewHolder(row: Row, position: Int) {
            row.itemView.isEnabled = enabled
            onBind(row, position, options[position].first)
          }
        }
      view.addView(list, LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT))
    }

    /** The value of the row that [row] shows, or null while it shows none. */
    protected fun valueOf(row: Row): String? =
      row.bindingAdapterPosition.takeIf { it in options.indices }?.let { options[it].first }

    protected fun showRows() {
      @Suppress("NotifyDataSetChanged") // The whole list is new.
      list.adapter?.notifyDataSetChanged()
    }

    protected abstract fun rowView(): TextView

    protected open fun onCreated(row: Row) {}

    protected abstract fun onBind(row: Row, index: Int, value: String)

    protected open fun selectionMode(): Int = CollectionInfoCompat.SELECTION_MODE_NONE

    protected open fun isSelected(index: Int): Boolean = false

    override fun apply(props: JSONObject) {
      props.text("label")?.let {
        label.text = it
        label.isVisible = it.isNotEmpty()
      }
      if (props.has("enabled") && props.optBoolean("enabled", true) != enabled) {
        enabled = !enabled
        showRows()
      }
    }
  }

  private class Row(view: TextView) : RecyclerView.ViewHolder(view) {
    val text = view
    // The ids of the row's actions in SandFly's Actions menu.
    val actionIds = ArrayList<Int>()
  }

  /**
   * Rows to activate, such as the notes of a notepad. Double-tapping a row sends its value, and
   * the row's actions are in SandFly's Actions menu.
   */
  private inner class Rows(id: String) : RowList(id) {
    private val emptyText = TextView(context).apply { isVisible = false }
    private var actions: List<String> = emptyList()
    private var empty = ""

    init {
      view.addView(emptyText)
    }

    override fun focus() {
      if (options.isEmpty()) return super.focus()
      list.scrollToPosition(0)
      list.post {
        val first = list.findViewHolderForAdapterPosition(0)?.itemView ?: view
        first.performAccessibilityAction(AccessibilityNodeInfoCompat.ACTION_ACCESSIBILITY_FOCUS, null)
      }
    }

    override fun rowView(): TextView =
      TextView(context).apply {
        setBackgroundResource(
          TypedValue()
            .also {
              context.theme.resolveAttribute(AndroidR.attr.selectableItemBackground, it, true)
            }
            .resourceId
        )
      }

    override fun onCreated(row: Row) {
      row.itemView.setOnClickListener { valueOf(row)?.let { emit(id, "select", it) } }
      row.itemView.setOnLongClickListener {
        valueOf(row)?.let { emit(id, "longPress", it) }
        true
      }
    }

    override fun onBind(row: Row, index: Int, value: String) {
      row.text.text = options[index].second
      row.actionIds.forEach { ViewCompat.removeAccessibilityAction(row.itemView, it) }
      row.actionIds.clear()
      for (action in actions) {
        val actionId =
          ViewCompat.addAccessibilityAction(row.itemView, action) { _, _ ->
            valueOf(row)?.let {
              emit(id, "action", jsonObject("value" to it, "action" to action))
            }
            true
          }
        if (actionId != View.NO_ID) row.actionIds += actionId
      }
    }

    override fun apply(props: JSONObject) {
      super.apply(props)
      props.text("empty")?.let { empty = it }
      if (props.has("actions")) actions = props.optJSONArray("actions").strings()
      if (props.has("items")) options = props.optJSONArray("items").options()
      if (props.has("items") || props.has("actions")) showRows()
      emptyText.text = empty
      emptyText.isVisible = options.isEmpty() && empty.isNotEmpty()
    }
  }

  private inner class Switch(id: String) : Control(id) {
    override val view =
      SwitchCompat(context).apply { setOnCheckedChangeListener { _, checked -> changed(checked) } }

    override fun value(): Any = view.isChecked

    override fun apply(props: JSONObject) {
      props.text("label")?.let { view.text = it }
      if (props.has("value")) view.isChecked = props.optBoolean("value")
    }
  }

  private inner class Action(id: String, private val closes: Boolean) : Control(id) {
    override val view =
      Button(context).apply {
        setOnClickListener {
          emit(this@Action.id, "click", null)
          if (closes) close()
        }
      }

    override fun apply(props: JSONObject) {
      props.text("label")?.let { view.text = it }
    }
  }

  /** Items side by side in one row, read from left to right before the next row. */
  private inner class Group(id: String) : Control(id) {
    val children = ArrayList<Control>()
    override val view =
      LinearLayout(context).apply {
        orientation = LinearLayout.HORIZONTAL
        setPadding(0, dp(GAP_DP), 0, dp(GAP_DP))
      }

    fun add(child: Control) {
      val params = LinearLayout.LayoutParams(0, WRAP_CONTENT, 1f)
      if (children.isNotEmpty()) params.marginStart = dp(GAP_DP)
      children += child
      view.addView(child.view, params)
    }

    override fun focusTarget(): View =
      children.firstOrNull { it.view.isVisible }?.focusTarget() ?: view

    override fun apply(props: JSONObject) {}
  }

  private inner class Choices(id: String, private val selectable: Boolean) : RowList(id) {
    private var selected: String? = null

    override fun value(): Any? = selected.takeIf { selectable }

    override fun rowView(): TextView =
      if (selectable) CheckedTextView(context).apply { setCheckMarkDrawable(checkMark()) }
      else TextView(context)

    override fun onCreated(row: Row) {
      if (!selectable) return
      row.itemView.setOnClickListener {
        val value = valueOf(row) ?: return@setOnClickListener
        val before = options.indexOfFirst { it.first == selected }
        selected = value
        if (before >= 0) list.adapter?.notifyItemChanged(before)
        list.adapter?.notifyItemChanged(row.bindingAdapterPosition)
        changed(value)
      }
    }

    override fun onBind(row: Row, index: Int, value: String) {
      row.text.text = options[index].second
      (row.text as? CheckedTextView)?.isChecked = value == selected
    }

    override fun selectionMode(): Int =
      if (selectable) CollectionInfoCompat.SELECTION_MODE_SINGLE
      else CollectionInfoCompat.SELECTION_MODE_NONE

    override fun isSelected(index: Int): Boolean = options.getOrNull(index)?.first == selected

    override fun apply(props: JSONObject) {
      super.apply(props)
      if (props.has("value")) selected = props.text("value")
      if (props.has("items")) options = props.optJSONArray("items").options()
      if (props.has("items") || props.has("value")) showRows()
    }

    private fun checkMark(): Int =
      TypedValue()
        .also { context.theme.resolveAttribute(AndroidR.attr.listChoiceIndicatorSingle, it, true) }
        .resourceId
  }

  companion object {
    private const val PADDING_DP = 16
    private const val GAP_DP = 8
    private const val ROW_DP = 12
    private const val MAX_STEPS = 10_000
    private const val MIN_LIST_DP = 200
    const val MAX_ROWS = 5000
    const val MIN_IN_ROW = 2
    const val MAX_IN_ROW = 5
    private val TYPES =
      setOf("label", "heading", "edit", "switch", "button", "list", "items", "slider", "row")
    private val ROW_TYPES = setOf("label", "edit", "switch", "button")

    fun check(items: JSONArray?) {
      val ids = HashSet<String>()
      for (item in items.items()) {
        checkItem(item)
        for (id in idsOf(item as JSONObject)) {
          apiCheck(ids.add(id)) { "Dialog item ids must be unique" }
        }
      }
    }

    fun checkItem(item: Any?) {
      apiCheck(item is JSONObject) { "Each dialog item is an object" }
      val type = (item as JSONObject).optString("type")
      apiCheck(type in TYPES) { "Unknown dialog item type $type. Types: ${TYPES.joinToString()}" }
      apiCheck(item.optJSONArray("items").items().size <= MAX_ROWS) {
        "A list has at most $MAX_ROWS items"
      }
      if (type != "row") return
      val children = item.optJSONArray("items").items()
      apiCheck(children.size in MIN_IN_ROW..MAX_IN_ROW) {
        "A row has $MIN_IN_ROW to $MAX_IN_ROW items"
      }
      for (child in children) {
        apiCheck(child is JSONObject) { "Each item in a row is an object" }
        val childType = (child as JSONObject).optString("type")
        apiCheck(childType in ROW_TYPES) {
          "Unknown type $childType in a row. Types: ${ROW_TYPES.joinToString()}"
        }
      }
      val ids = idsOf(item)
      apiCheck(ids.toSet().size == ids.size) { "Dialog item ids must be unique" }
    }

    /** The number of items [item] takes of the limit of a form: a row and each item in it. */
    fun count(item: JSONObject): Int = idsOf(item).size

    fun count(items: JSONArray?): Int =
      items.items().sumOf { (it as? JSONObject)?.let(::count) ?: 1 }

    private fun idsOf(item: JSONObject): List<String> =
      listOf(item.optString("id")) +
        if (item.optString("type") == "row") {
          item.optJSONArray("items").items().map { (it as? JSONObject)?.optString("id").orEmpty() }
        } else {
          emptyList()
        }

    private fun JSONObject.text(key: String): String? =
      if (has(key) && !isNull(key)) get(key).toString() else null
  }
}
