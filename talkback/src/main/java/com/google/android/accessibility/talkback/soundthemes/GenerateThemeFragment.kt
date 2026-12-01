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

package com.google.android.accessibility.talkback.soundthemes

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.text.InputType
import android.view.View
import android.widget.FrameLayout
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.core.content.edit
import androidx.core.net.toUri
import androidx.preference.Preference
import androidx.preference.PreferenceCategory
import androidx.preference.PreferenceScreen
import com.google.android.accessibility.material.preference.AccessibilitySuiteCheckBoxPreference
import com.google.android.accessibility.material.preference.AccessibilitySuiteListPreference
import com.google.android.accessibility.material.preference.AccessibilitySuitePreference
import com.google.android.accessibility.talkback.R
import com.google.android.accessibility.talkback.actor.gemini.AiTextRequests
import com.google.android.accessibility.talkback.controlsounds.ControlSounds
import com.google.android.accessibility.talkback.individualfeedback.FeedbackItem
import com.google.android.accessibility.talkback.preference.base.TalkbackBaseFragment
import com.google.android.accessibility.utils.SharedPreferencesUtils
import com.google.android.accessibility.utils.preference.BasePreferencesActivity
import com.google.android.accessibility.utils.widget.KeyboardSafeEditText
import java.io.IOException
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.Future
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Generate a sound theme: the description, the ElevenLabs API key, the sounds to generate and what
 * the others play. Generating makes one theme, a draft, and opens it in [GeneratedThemeFragment].
 */
class GenerateThemeFragment : TalkbackBaseFragment() {
  private lateinit var prefs: SharedPreferences
  private val executor: ExecutorService = Executors.newSingleThreadExecutor()
  private var job: Job? = null
  private var generatePreference: Preference? = null
  private var descriptionPreference: Preference? = null
  private var keyPreference: Preference? = null
  private val selectRows = ArrayList<Pair<ThemeGenerator.Group, Preference>>()
  private val checkBoxes = ArrayList<Pair<FeedbackItem, AccessibilitySuiteCheckBoxPreference>>()

  public override fun getTitle(): CharSequence = getText(R.string.theme_generator_title)

  override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
    val context = requireContext()
    prefs = SharedPreferencesUtils.getSharedPreferences(context)
    preferenceScreen = preferenceManager.createPreferenceScreen(context)
    rebuild()
  }

  override fun onDestroy() {
    super.onDestroy()
    job?.cancel()
    executor.shutdown()
  }

  private fun rebuild() {
    val context = requireContext()
    val screen: PreferenceScreen = preferenceScreen
    screen.removeAll()
    descriptionPreference =
      action(context, getString(R.string.theme_generator_description), null) { askDescription() }.also {
        screen.addPreference(it)
      }
    keyPreference =
      action(context, getString(R.string.theme_generator_key), null) { askKey() }.also { screen.addPreference(it) }
    showSetUp()
    screen.addPreference(
      AccessibilitySuiteListPreference(context).apply {
        title = getString(R.string.theme_generator_others)
        isPersistent = false
        isIconSpaceReserved = false
        entries = arrayOf(getString(R.string.theme_generator_others_default), getString(R.string.theme_generator_others_none))
        entryValues = arrayOf(ThemeGenerator.OTHERS_DEFAULT, ThemeGenerator.OTHERS_NONE)
        value = others()
        summary = "%s"
        setOnPreferenceChangeListener { _, value ->
          prefs.edit { putString(ThemeGenerator.PREF_OTHERS, value as String) }
          true
        }
      }
    )
    generatePreference =
      action(context, getString(R.string.theme_generator_generate), null) { generate() }.also {
        screen.addPreference(it)
      }
    selectRows.clear()
    checkBoxes.clear()
    for (group in ThemeGenerator.groups()) {
      val category =
        PreferenceCategory(context).apply {
          title = getString(group.title)
          isIconSpaceReserved = false
        }
      screen.addPreference(category)
      val select =
        action(context, "", null) {
          val keys = group.items.map { it.key }.toSet()
          val now = ThemeGenerator.chosen(prefs)
          setChosen(if (now.containsAll(keys)) now - keys else now + keys)
        }
      category.addPreference(select)
      selectRows += group to select
      for (item in group.items) {
        val box =
          AccessibilitySuiteCheckBoxPreference(context).apply {
            title = getString(item.title)
            isPersistent = false
            isIconSpaceReserved = false
            setOnPreferenceChangeListener { _, value ->
              val now = ThemeGenerator.chosen(prefs)
              setChosen(if (value as Boolean) now + item.key else now - item.key)
              true
            }
          }
        category.addPreference(box)
        checkBoxes += item to box
      }
    }
    showSelection()
  }

  private fun showSetUp() {
    val description = prefs.getString(ThemeGenerator.PREF_DESCRIPTION, null).orEmpty()
    descriptionPreference?.summary = description.ifEmpty { getString(R.string.ai_provider_not_set) }
    keyPreference?.summary =
      getString(if (ElevenLabsSounds.apiKey(prefs).isEmpty()) R.string.ai_provider_not_set else R.string.ai_provider_set)
  }

  /** Updates the rows that show the selection in place, so that accessibility focus stays. */
  private fun showSelection() {
    val context = context ?: return
    val selected = ThemeGenerator.chosen(prefs)
    val chosen = chosenItems()
    generatePreference?.summary =
      resources.getQuantityString(
        R.plurals.theme_generator_generate_summary,
        chosen.size,
        chosen.size,
        ThemeGenerator.credits(context, chosen),
      )
    for ((group, row) in selectRows) {
      val all = group.items.all { it.key in selected }
      row.title = getString(if (all) R.string.theme_generator_select_none else R.string.theme_generator_select_all)
    }
    for ((item, box) in checkBoxes) box.isChecked = item.key in selected
  }

  private fun others(): String =
    prefs.getString(ThemeGenerator.PREF_OTHERS, null) ?: ThemeGenerator.OTHERS_DEFAULT

  private fun chosenItems(): List<FeedbackItem> {
    val chosen = ThemeGenerator.chosen(prefs)
    return ThemeGenerator.sounds().filter { it.key in chosen }
  }

  private fun setChosen(keys: Set<String>) {
    prefs.edit { putStringSet(ThemeGenerator.PREF_SOUNDS, keys) }
    // After the check box has taken its new state.
    view?.post { if (isAdded) showSelection() }
  }

  private fun action(context: Context, title: CharSequence, summary: CharSequence?, click: () -> Unit): Preference =
    AccessibilitySuitePreference(context).apply {
      this.title = title
      this.summary = summary
      isPersistent = false
      isIconSpaceReserved = false
      setOnPreferenceClickListener {
        click()
        true
      }
    }

  private fun padded(view: View): FrameLayout {
    val padding = (24 * resources.displayMetrics.density).toInt()
    return FrameLayout(requireContext()).apply {
      setPadding(padding, 0, padding, 0)
      addView(view)
    }
  }

  private fun askDescription() {
    val context = requireContext()
    val form = ThemeForm(context)
    val field = form.field(R.string.theme_generator_description_label, 1000, multiline = true)
    field.setText(prefs.getString(ThemeGenerator.PREF_DESCRIPTION, null))
    AlertDialog.Builder(context)
      .setTitle(R.string.theme_generator_description)
      .setView(form.view)
      .setPositiveButton(android.R.string.ok) { _, _ ->
        val text = field.text.toString().trim()
        prefs.edit { if (text.isEmpty()) remove(ThemeGenerator.PREF_DESCRIPTION) else putString(ThemeGenerator.PREF_DESCRIPTION, text) }
        showSetUp()
      }
      .setNegativeButton(android.R.string.cancel, null)
      .show()
    field.requestFocus()
  }

  private fun askKey() {
    // A visible password field, so that the key is not learned by the keyboard or offered as a
    // suggestion, but can still be read back after pasting it.
    val key =
      KeyboardSafeEditText(requireContext()).apply {
        inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
        isSingleLine = true
        setHint(R.string.gemini_api_key_hint)
        setText(ElevenLabsSounds.apiKey(prefs))
        post { requestFocus() }
      }
    AlertDialog.Builder(requireContext())
      .setTitle(R.string.theme_generator_key)
      .setMessage(R.string.theme_generator_key_message)
      .setView(padded(key))
      .setPositiveButton(R.string.gemini_api_key_save) { _, _ ->
        ElevenLabsSounds.setApiKey(prefs, key.text.toString())
        showSetUp()
      }
      .setNegativeButton(android.R.string.cancel, null)
      .setNeutralButton(R.string.gemini_api_key_get) { _, _ ->
        try {
          startActivity(Intent(Intent.ACTION_VIEW, ElevenLabsSounds.KEY_URL.toUri()))
        } catch (e: ActivityNotFoundException) {
          // No browser.
        }
      }
      .show()
  }

  private fun showMessage(message: CharSequence) {
    AlertDialog.Builder(requireContext()).setMessage(message).setPositiveButton(android.R.string.ok, null).show()
  }

  private fun generate() {
    if (job != null) return
    val context = requireContext()
    val description = prefs.getString(ThemeGenerator.PREF_DESCRIPTION, null).orEmpty()
    val key = ElevenLabsSounds.apiKey(prefs)
    val items = chosenItems()
    when {
      description.isEmpty() -> return showMessage(getString(R.string.theme_generator_needs_description))
      key.isEmpty() -> return showMessage(getString(R.string.theme_generator_needs_key))
      items.isEmpty() -> return showMessage(getString(R.string.theme_generator_needs_sounds))
      !AiTextRequests.isSetUp(context) -> return showMessage(getString(R.string.theme_generator_needs_ai))
    }
    job = Job(description, key, items, others()).also { it.start() }
  }

  /** A line of status that screen readers read out when it changes. */
  private fun statusView(): TextView {
    val padding = (24 * resources.displayMetrics.density).toInt()
    return TextView(requireContext()).apply {
      accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
      setPadding(padding, padding / 2, padding, 0)
    }
  }

  /** Generating one theme: the plan, the draft, then each sound, with a dialog that says how far. */
  private inner class Job(
    private val description: String,
    private val key: String,
    private val items: List<FeedbackItem>,
    private val others: String,
  ) {
    private val app = requireContext().applicationContext
    private val cancelled = AtomicBoolean(false)
    private val status = statusView()
    private val dialog =
      AlertDialog.Builder(requireContext())
        .setTitle(R.string.theme_generator_title)
        .setView(status)
        .setCancelable(false)
        .setNegativeButton(android.R.string.cancel) { _, _ -> cancel() }
        .create()
    private var ai: AiTextRequests? = null
    private var work: Future<*>? = null

    fun start() {
      setStatus(getString(R.string.theme_generator_planning))
      dialog.show()
      val requests = AiTextRequests(app) { setStatus(it) }
      ai = requests
      requests.ask(ThemeGenerator.planRequest(app, description, items), json = true) { answer, failure ->
        if (cancelled.get()) return@ask
        val plan = answer?.let { ThemeGenerator.parsePlan(it, items, description) }
        if (plan == null) {
          finish(failure?.userMessage(app) ?: app.getString(R.string.theme_generator_plan_failed), null)
          return@ask
        }
        work = executor.submit { build(plan) }
      }
    }

    fun cancel() {
      if (!cancelled.compareAndSet(false, true)) return
      ai?.cancel()
      work?.cancel(true)
      dialog.dismiss()
      job = null
    }

    private fun setStatus(text: String) {
      activity?.runOnUiThread { if (!cancelled.get()) status.text = text }
    }

    // On the executor.
    private fun build(plan: ThemeGenerator.Plan) {
      var draft: SoundTheme? = null
      try {
        val name = uniqueName(plan.name)
        val chosen = items.map { it.key }.toSet()
        val silent =
          if (others == ThemeGenerator.OTHERS_NONE) {
            ThemeGenerator.sounds().map { it.key }.filter { it !in chosen }.associateWith { SoundThemeManifest.NONE }
          } else emptyMap()
        val manifest =
          SoundThemeManifest(
            name = name,
            description = plan.description.ifEmpty { null },
            controlSounds = items.any { it.key in ControlSounds.SOUNDS },
            sounds = silent,
          )
        draft = SoundThemes.createDraft(app, manifest)
        ThemeGenerator.savePlan(draft, plan.copy(name = name))
        val draftPrefs = GeneratedThemeFragment.draftPreferences(app, draft.id)
        val failed = ArrayList<String>()
        var fatal: Throwable? = null
        for ((index, item) in items.withIndex()) {
          if (cancelled.get() || Thread.currentThread().isInterrupted) break
          setStatus(app.getString(R.string.theme_generator_progress, index + 1, items.size, app.getString(item.title)))
          try {
            ThemeGenerator.generate(app, draftPrefs, key, plan, item)
          } catch (error: ElevenLabsSounds.Failure) {
            failed += app.getString(item.title)
            // A key ElevenLabs refuses, or no credits left, fails every sound.
            if (error.status == 0 && error.code == "cancelled") break
            if (error.status == 401 || error.code == "quota_exceeded" || error.code == "invalid_api_key") {
              fatal = error
              break
            }
          }
        }
        if (cancelled.get()) {
          SoundThemes.discardDraft(app, draft.id)
          return
        }
        if (fatal != null || failed.size == items.size) {
          SoundThemes.discardDraft(app, draft.id)
          finish(fatal?.let { ThemeGenerator.message(app, it) } ?: app.getString(R.string.theme_generator_all_failed), null)
          return
        }
        val message =
          if (failed.isEmpty()) null else app.getString(R.string.theme_generator_some_failed, failed.joinToString(", "))
        finish(message, draft.id)
      } catch (error: IOException) {
        draft?.let { SoundThemes.discardDraft(app, it.id) }
        finish(app.getString(R.string.theme_create_save_failed), null)
      } catch (error: Throwable) {
        // Also OutOfMemoryError: never take the screen reader down with a sound.
        draft?.let { SoundThemes.discardDraft(app, it.id) }
        finish(app.getString(R.string.theme_generator_failed_other), null)
      }
    }

    private fun uniqueName(name: String): String {
      if (SoundThemes.theme(app, SoundThemes.idFor(name)) == null) return name
      var number = 2
      while (SoundThemes.theme(app, SoundThemes.idFor("$name $number")) != null) number++
      return "$name $number"
    }

    private fun finish(message: String?, draftId: String?) {
      val activity = activity
      if (activity == null) {
        draftId?.let { SoundThemes.discardDraft(app, it) }
        return
      }
      activity.runOnUiThread {
        if (cancelled.get() || !isAdded) {
          draftId?.let { id -> executor.execute { SoundThemes.discardDraft(app, id) } }
          return@runOnUiThread
        }
        dialog.dismiss()
        job = null
        if (draftId != null) {
          startActivity(GeneratedThemeFragment.intent(requireContext(), draftId, message))
        } else if (message != null) {
          showMessage(message)
        }
      }
    }
  }
}
