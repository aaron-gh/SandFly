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

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.view.accessibility.AccessibilityEvent
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AlertDialog
import androidx.core.view.AccessibilityDelegateCompat
import androidx.core.view.ViewCompat
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat.AccessibilityActionCompat
import androidx.core.view.accessibility.AccessibilityViewCommand
import androidx.preference.PreferenceCategory
import androidx.preference.PreferenceViewHolder
import com.google.android.accessibility.material.preference.AccessibilitySuitePreference
import com.google.android.accessibility.talkback.R
import com.google.android.accessibility.talkback.actor.gemini.AiTextRequests
import com.google.android.accessibility.talkback.individualfeedback.FeedbackItem
import com.google.android.accessibility.talkback.preference.base.TalkbackBaseFragment
import com.google.android.accessibility.utils.SharedPreferencesUtils
import com.google.android.accessibility.utils.preference.BasePreferencesActivity
import java.io.File
import java.io.IOException
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

/**
 * The sounds of a generated theme, before it is saved. A sound plays when it gets accessibility
 * focus and again when it is activated; its actions ask for a change or generate it again.
 */
class GeneratedThemeFragment : TalkbackBaseFragment() {
  private lateinit var draftId: String
  private lateinit var draftPrefs: SharedPreferences
  private val executor: ExecutorService = Executors.newSingleThreadExecutor()
  private var player: FolderSoundPlayer? = null
  private var ai: AiTextRequests? = null
  private var closing = false
  private var discardDialog: AlertDialog? = null

  // The sound being changed or generated again; one at a time. Main thread only.
  private var busy: String? = null
  private val rows = LinkedHashMap<String, SoundRow>()

  public override fun getTitle(): CharSequence {
    val theme = arguments?.getString(ARG_DRAFT)?.let { SoundThemes.theme(requireContext(), it) }
    return theme?.manifest?.name ?: getString(R.string.theme_generator_title)
  }

  override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
    val context = requireContext()
    draftId = requireArguments().getString(ARG_DRAFT)!!
    draftPrefs = draftPreferences(context, draftId)
    player = FolderSoundPlayer(context)
    preferenceScreen = preferenceManager.createPreferenceScreen(context)
    requireActivity().onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
      override fun handleOnBackPressed() = confirmDiscard()
    })
    rebuild()
    if (savedInstanceState == null) arguments?.getString(ARG_MESSAGE)?.let { showMessage(it) }
  }

  override fun onResume() {
    super.onResume()
    available()
  }

  override fun onPause() {
    super.onPause()
    player?.stop()
  }

  override fun onDestroy() {
    super.onDestroy()
    discardDialog?.dismiss()
    ai?.cancel()
    player?.shutdown()
    player = null
    executor.shutdownNow()
  }

  /** Whether the draft is still there, and keeps it. If it is gone, closes the screen. */
  private fun available(): Boolean {
    val context = context ?: return false
    if (SoundThemes.touchDraft(context, draftId)) return true
    if (!closing) {
      closing = true
      Toast.makeText(context, R.string.theme_create_draft_missing, Toast.LENGTH_LONG).show()
      requireActivity().finish()
    }
    return false
  }

  private fun theme(): SoundTheme? = context?.let { SoundThemes.theme(it, draftId) }

  private fun rebuild() {
    val context = context ?: return
    val screen = preferenceScreen
    screen.removeAll()
    val theme = theme() ?: return
    val plan = ThemeGenerator.plan(theme) ?: return
    screen.addPreference(
      AccessibilitySuitePreference(context).apply {
        setTitle(R.string.theme_create_save)
        isPersistent = false
        isIconSpaceReserved = false
        setOnPreferenceClickListener {
          save()
          true
        }
      }
    )
    val category =
      PreferenceCategory(context).apply {
        setTitle(R.string.theme_generator_sounds)
        isIconSpaceReserved = false
      }
    screen.addPreference(category)
    val items = SoundThemes.SOUNDS.associateBy { it.key }
    rows.clear()
    for (key in plan.sounds.keys) {
      val item = items[key] ?: continue
      val row = SoundRow(context, item)
      rows[key] = row
      category.addPreference(row)
    }
    refresh()
  }

  /** Updates the summaries in place, so that accessibility focus stays on its row. */
  private fun refresh() {
    val theme = theme() ?: return
    val plan = ThemeGenerator.plan(theme) ?: return
    val files = SoundThemes.soundFiles(theme)
    for ((key, row) in rows) {
      row.summary =
        when {
          busy == key -> getString(R.string.theme_generator_generating)
          SoundThemes.isNone(theme, row.item) -> getString(R.string.theme_sound_summary_no_sound)
          files[key] == null -> getString(R.string.theme_generator_not_generated)
          else -> plan.sounds[key]?.prompt
        }
    }
  }

  private fun fileOf(key: String): File? = theme()?.let { SoundThemes.soundFiles(it)[key] }

  private fun play(key: String) {
    val file = fileOf(key)
    if (file == null) player?.stop() else player?.play(Uri.fromFile(file))
  }

  private fun showMessage(message: CharSequence) {
    AlertDialog.Builder(requireContext()).setMessage(message).setPositiveButton(android.R.string.ok, null).show()
  }

  private fun startWork(item: FeedbackItem): Boolean {
    if (closing || !available()) return false
    if (busy != null) {
      Toast.makeText(requireContext(), R.string.theme_generator_wait, Toast.LENGTH_SHORT).show()
      return false
    }
    busy = item.key
    refresh()
    return true
  }

  /** Asks what to change about [item], has the AI service rewrite its prompt and generates it. */
  private fun askForChange(item: FeedbackItem) {
    val context = requireContext()
    val form = ThemeForm(context)
    val field = form.field(R.string.theme_generator_change_label, 1000, multiline = true)
    AlertDialog.Builder(context)
      .setTitle(getString(R.string.theme_generator_change_title, getString(item.title)))
      .setView(form.view)
      .setPositiveButton(android.R.string.ok) { _, _ ->
        val request = field.text.toString().trim()
        if (request.isNotEmpty()) change(item, request)
      }
      .setNegativeButton(android.R.string.cancel, null)
      .show()
    field.requestFocus()
  }

  private fun change(item: FeedbackItem, request: String) {
    val theme = theme() ?: return
    val plan = ThemeGenerator.plan(theme) ?: return
    if (!startWork(item)) return
    val app = requireContext().applicationContext
    val length = plan.sounds[item.key]?.maxSeconds ?: ThemeGenerator.shape(app, item).maxSeconds
    val requests = ai ?: AiTextRequests(app) { message -> if (isAdded) Toast.makeText(app, message, Toast.LENGTH_LONG).show() }
    ai = requests
    requests.ask(ThemeGenerator.changeRequest(app, plan, item, request, length), json = true) { answer, failure ->
      if (!isAdded || closing) return@ask
      val changed = answer?.let { ThemeGenerator.parseChange(it, plan.sounds[item.key]) }
      if (changed == null) {
        done(failure?.userMessage(app) ?: (if (failure == null && answer == null) null else getString(R.string.theme_generator_plan_failed)))
        return@ask
      }
      regenerate(item, plan.copy(sounds = plan.sounds + (item.key to changed)))
    }
  }

  private fun generateAgain(item: FeedbackItem) {
    val plan = theme()?.let { ThemeGenerator.plan(it) } ?: return
    if (startWork(item)) regenerate(item, plan)
  }

  // On the main thread, with [busy] set.
  private fun regenerate(item: FeedbackItem, plan: ThemeGenerator.Plan) {
    val app = requireContext().applicationContext
    val activity = requireActivity()
    val key = ElevenLabsSounds.apiKey(SharedPreferencesUtils.getSharedPreferences(app))
    executor.execute {
      val message =
        try {
          val theme = SoundThemes.theme(app, draftId) ?: throw IOException("Draft gone")
          ThemeGenerator.generate(app, draftPrefs, key, plan, item)
          ThemeGenerator.savePlan(theme, plan)
          null
        } catch (error: ElevenLabsSounds.Failure) {
          ThemeGenerator.message(app, error)
        } catch (error: IOException) {
          app.getString(R.string.theme_create_save_failed)
        } catch (error: Throwable) {
          // Also OutOfMemoryError: never take the screen reader down with a sound.
          app.getString(R.string.theme_generator_failed_other)
        }
      activity.runOnUiThread {
        if (!isAdded || closing) return@runOnUiThread
        done(message)
        if (message == null) play(item.key)
      }
    }
  }

  private fun done(message: String?) {
    busy = null
    refresh()
    message?.let { showMessage(it) }
  }

  private fun save() {
    if (closing || !available()) return
    if (busy != null) {
      Toast.makeText(requireContext(), R.string.theme_generator_wait, Toast.LENGTH_SHORT).show()
      return
    }
    closing = true
    val activity = requireActivity()
    val app = requireContext().applicationContext
    executor.execute {
      var published = false
      try {
        SoundThemes.saveSettings(app, draftPrefs)
        val saved = SoundThemes.saveDraft(app, draftId)
        published = true
        SoundThemes.activate(app, SharedPreferencesUtils.getSharedPreferences(app), saved.id)
      } catch (error: IOException) {
        if (!published) activity.runOnUiThread {
          closing = false
          if (isAdded) {
            showMessage(
              getString(
                if (error is SoundThemes.DuplicateThemeException) R.string.theme_create_duplicate
                else R.string.theme_create_save_failed
              )
            )
          }
        }
      } catch (error: RuntimeException) {
        if (!published) activity.runOnUiThread {
          closing = false
          if (isAdded) showMessage(getString(R.string.theme_create_save_failed))
        }
      } finally {
        if (published) activity.runOnUiThread { activity.finish() }
      }
    }
  }

  private fun confirmDiscard() {
    if (closing || discardDialog?.isShowing == true) return
    discardDialog =
      AlertDialog.Builder(requireContext())
        .setTitle(R.string.theme_create_discard_title)
        .setPositiveButton(R.string.theme_create_discard) { _, _ ->
          closing = true
          ai?.cancel()
          val app = requireContext().applicationContext
          val activity = requireActivity()
          // A sound being generated finishes first, so that nothing is written after deleting.
          executor.execute {
            SoundThemes.discardDraft(app, draftId)
            activity.runOnUiThread { activity.finish() }
          }
        }
        .setNegativeButton(android.R.string.cancel, null)
        .show()
  }

  /** A generated sound: plays on accessibility focus and when activated. */
  private inner class SoundRow(context: Context, val item: FeedbackItem) : AccessibilitySuitePreference(context) {
    init {
      key = "pref_generated_sound_${item.key}"
      isPersistent = false
      isIconSpaceReserved = false
      setTitle(item.title)
      setOnPreferenceClickListener {
        play(item.key)
        true
      }
    }

    override fun onBindViewHolder(holder: PreferenceViewHolder) {
      super.onBindViewHolder(holder)
      val view = holder.itemView
      // Rows are reused for other sounds, so every bind replaces the delegate and the actions.
      ViewCompat.setAccessibilityDelegate(
        view,
        object : AccessibilityDelegateCompat() {
          override fun sendAccessibilityEvent(host: View, eventType: Int) {
            super.sendAccessibilityEvent(host, eventType)
            when (eventType) {
              AccessibilityEvent.TYPE_VIEW_ACCESSIBILITY_FOCUSED -> play(item.key)
              AccessibilityEvent.TYPE_VIEW_ACCESSIBILITY_FOCUS_CLEARED -> player?.stop()
            }
          }
        },
      )
      val changeLabel = context.getString(R.string.theme_generator_change)
      ViewCompat.replaceAccessibilityAction(
        view,
        AccessibilityActionCompat(ACTION_CHANGE, changeLabel),
        changeLabel,
        AccessibilityViewCommand { _, _ ->
          askForChange(item)
          true
        },
      )
      val againLabel = context.getString(R.string.theme_generator_again)
      ViewCompat.replaceAccessibilityAction(
        view,
        AccessibilityActionCompat(ACTION_AGAIN, againLabel),
        againLabel,
        AccessibilityViewCommand { _, _ ->
          generateAgain(item)
          true
        },
      )
    }
  }

  companion object {
    const val ARG_DRAFT = "theme_draft"
    private const val ARG_MESSAGE = "message"
    private val ACTION_CHANGE = R.id.accessibility_custom_action_0
    private val ACTION_AGAIN = R.id.accessibility_custom_action_1

    /** The preferences the sounds of draft [id] are changed through. */
    fun draftPreferences(context: Context, id: String): SharedPreferences =
      context
        .createDeviceProtectedStorageContext()
        .getSharedPreferences(SoundThemes.draftPreferencesName(id), Context.MODE_PRIVATE)
        .apply { edit().putString(SoundThemes.PREF_ACTIVE, id).commit() }

    /** Opens the generated draft [id], showing [message] first if there is one. */
    fun intent(context: Context, id: String, message: String?): Intent =
      Intent(context, ThemeDraftActivity::class.java)
        .putExtra(BasePreferencesActivity.FRAGMENT_NAME, GeneratedThemeFragment::class.java.name)
        .putExtra(
          BasePreferencesActivity.FRAGMENT_ARGS,
          Bundle().apply {
            putString(ARG_DRAFT, id)
            message?.let { putString(ARG_MESSAGE, it) }
          },
        )
  }
}
