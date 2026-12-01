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

package com.google.android.accessibility.talkback.keyboard

import android.text.InputType
import androidx.preference.PreferenceGroup
import com.google.android.accessibility.talkback.R
import com.google.android.accessibility.talkback.keyboard.Abbreviations.Entry
import com.google.android.accessibility.talkback.notifications.NotificationCodeFragment
import com.google.android.accessibility.talkback.notifications.RowAction

/** Typing > Physical keyboard > Abbreviations: each abbreviation with the text it stands for. */
class AbbreviationsFragment :
  NotificationCodeFragment(R.string.title_pref_sandfly_keyboard_abbreviations) {

  override fun build(screen: PreferenceGroup) {
    val entries = Abbreviations.read(prefs)
    if (entries.size < Abbreviations.MAX_ENTRIES) {
      screen.action(getString(R.string.abbreviation_add)) { edit(entries, -1) }
    }
    entries.forEachIndexed { index, entry ->
      val title = getString(R.string.abbreviation_item, entry.abbreviation, entry.text)
      val actions =
        listOf(
          RowAction(getString(R.string.notification_edit)) { edit(entries, index) },
          RowAction(getString(R.string.notification_remove)) {
            save(entries.filterIndexed { i, _ -> i != index })
          },
        )
      screen.action(title, null, actions) { choose(title, actions.map { it.label }) { actions[it].run() } }
    }
  }

  private fun edit(entries: List<Entry>, index: Int) {
    val current = entries.getOrNull(index)
    askText(
      getString(if (current == null) R.string.abbreviation_add else R.string.notification_edit),
      current?.abbreviation.orEmpty(),
      hint = getString(R.string.abbreviation_abbreviation),
      secondHint = getString(R.string.abbreviation_text),
      secondText = current?.text.orEmpty(),
      inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS,
      secondInputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS,
    ) { abbreviationText, text, _ ->
      val abbreviation =
        Abbreviations.normalizeAbbreviation(abbreviationText)
          ?: return@askText getString(R.string.abbreviation_enter_abbreviation)
      if (!Abbreviations.isValidText(text)) {
        return@askText getString(R.string.abbreviation_enter_text)
      }
      val entry = Entry(abbreviation, text)
      // An abbreviation has one entry: another entry of the same abbreviation is removed.
      save(
        if (current == null) entries.filter { it.abbreviation != abbreviation } + entry
        else
          entries.mapIndexedNotNull { i, old ->
            when {
              i == index -> entry
              old.abbreviation == abbreviation -> null
              else -> old
            }
          }
      )
      null
    }
  }

  private fun save(entries: List<Entry>) {
    Abbreviations.write(prefs, entries)
    rebuild()
  }
}
