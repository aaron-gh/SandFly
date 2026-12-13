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

package io.github.aaron_gh.sandfly.screenreader.speechdictionary

import android.content.Intent
import android.os.Looper
import android.view.View
import android.view.accessibility.AccessibilityNodeInfo
import androidx.preference.PreferenceFragmentCompat
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.notifications.Replacement
import io.github.aaron_gh.sandfly.screenreader.preference.SandFlyPreferencesActivity
import io.github.aaron_gh.sandfly.utils.FormFactorUtils
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import io.github.aaron_gh.sandfly.utils.preference.BasePreferencesActivity
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.android.controller.ActivityController
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class DictionaryRowActionsTest {
  private val context = RuntimeEnvironment.getApplication()
  private val prefs by lazy { SharedPreferencesUtils.getSharedPreferences(context) }
  private lateinit var controller: ActivityController<SandFlyPreferencesActivity.SandFlySubSettings>
  private lateinit var fragment: PreferenceFragmentCompat

  @Before
  fun setUp() {
    FormFactorUtils.initialize(context)
    prefs.edit().clear().commit()
  }

  @After
  fun tearDown() {
    if (::controller.isInitialized) controller.pause().stop().destroy()
    prefs.edit().clear().commit()
  }

  private fun open(fragmentClass: Class<out DictionaryFragment>) {
    val intent =
      Intent(context, SandFlyPreferencesActivity.SandFlySubSettings::class.java)
        .putExtra(BasePreferencesActivity.FRAGMENT_NAME, fragmentClass.name)
    controller =
      Robolectric.buildActivity(SandFlyPreferencesActivity.SandFlySubSettings::class.java, intent).setup()
    fragment =
      controller.get().supportFragmentManager.findFragmentById(
        io.github.aaron_gh.sandfly.utils.R.id.preference_root
      ) as PreferenceFragmentCompat
    layOut()
  }

  private fun layOut() {
    shadowOf(Looper.getMainLooper()).idle()
    val list = fragment.listView
    list.measure(
      View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY),
      View.MeasureSpec.makeMeasureSpec(4000, View.MeasureSpec.EXACTLY),
    )
    list.layout(0, 0, 1080, 4000)
    shadowOf(Looper.getMainLooper()).idle()
  }

  /** The shown row whose text includes [text]. */
  private fun row(text: String): View {
    val list = fragment.listView
    return (0 until list.childCount)
      .map { list.getChildAt(it) }
      .first { view ->
        val texts = mutableListOf<CharSequence?>()
        fun collect(v: View) {
          if (v is android.widget.TextView) texts += v.text
          if (v is android.view.ViewGroup) (0 until v.childCount).forEach { collect(v.getChildAt(it)) }
        }
        collect(view)
        texts.any { it?.contains(text) == true }
      }
  }

  private fun actions(view: View): Map<String, Int> {
    val info = AccessibilityNodeInfo.obtain()
    view.onInitializeAccessibilityNodeInfo(info)
    return info.actionList.filter { it.label != null }.associate { it.label.toString() to it.id }
  }

  private fun entry(find: String, replace: String) =
    DictionaryEntry(Replacement(find, replace, regex = false, wholeWord = false))

  /** The titles of the headings and rows of the open screen, in order, headings in brackets. */
  private fun titles(group: androidx.preference.PreferenceGroup = fragment.preferenceScreen): List<String> =
    (0 until group.preferenceCount).flatMap { i ->
      val preference = group.getPreference(i)
      if (preference is androidx.preference.PreferenceCategory) listOf("[${preference.title}]") + titles(preference)
      else listOf(preference.title.toString())
    }

  /** The views of [view] and every view inside it. */
  private fun views(view: View): List<View> =
    listOf(view) + if (view is android.view.ViewGroup) (0 until view.childCount).flatMap { views(view.getChildAt(it)) } else emptyList()

  @Test
  fun entriesOfOneAppAreListedUnderItsNameAfterThoseForAllApps() {
    SpeechDictionary.write(
      prefs,
      listOf(
        entry("one", "first").copy(app = "com.z", appName = "Zeta"),
        entry("two", "second"),
        entry("three", "third").copy(app = "com.a", appName = "alpha"),
        entry("four", "fourth").copy(app = "com.z", appName = "Zeta"),
      ),
    )
    open(SpeechDictionaryFragment::class.java)
    val allApps = context.getString(R.string.speech_dictionary_all_apps)
    val rows = titles().dropWhile { !it.startsWith("[") }
    assertEquals(
      listOf("[$allApps]", "two", "[alpha]", "three", "[Zeta]", "one", "four"),
      rows.map { if (it.startsWith("[")) it else it.substringBefore(' ').substringBefore(',') },
    )
  }

  @Test
  fun entriesForAllAppsOnlyHaveNoHeadings() {
    SpeechDictionary.write(prefs, listOf(entry("one", "first"), entry("two", "second")))
    open(SpeechDictionaryFragment::class.java)
    assertTrue(titles().toString(), titles().none { it.startsWith("[") })
  }

  @Test
  fun editDialogShowsTheAppAndKeepsIt() {
    SpeechDictionary.write(prefs, listOf(entry("one", "first").copy(app = "com.z", appName = "Zeta")))
    open(SpeechDictionaryFragment::class.java)
    val row = row("first")
    assertTrue(row.performAccessibilityAction(actions(row).getValue(context.getString(R.string.notification_edit)), null))
    shadowOf(Looper.getMainLooper()).idle()
    val dialog = org.robolectric.shadows.ShadowDialog.getLatestDialog() as androidx.appcompat.app.AlertDialog
    val appButton =
      views(dialog.window!!.decorView).filterIsInstance<android.widget.Button>().first { it.text.toString() == "Zeta" }
    assertTrue(appButton.isShown)
    dialog.getButton(android.content.DialogInterface.BUTTON_POSITIVE).performClick()
    shadowOf(Looper.getMainLooper()).idle()
    val saved = SpeechDictionary.read(prefs).single()
    assertEquals("com.z", saved.app)
    assertEquals("Zeta", saved.appName)
  }

  @Test
  fun addDialogShowsAllApps() {
    open(SpeechDictionaryFragment::class.java)
    val add = row(context.getString(R.string.notification_add_replacement))
    add.performClick()
    shadowOf(Looper.getMainLooper()).idle()
    val dialog = org.robolectric.shadows.ShadowDialog.getLatestDialog() as androidx.appcompat.app.AlertDialog
    val allApps = context.getString(R.string.speech_dictionary_all_apps)
    assertTrue(views(dialog.window!!.decorView).filterIsInstance<android.widget.Button>().any { it.text.toString() == allApps })
  }

  /** Enters [find] in the Add a replacement dialog, with Regular expression on, and chooses OK. */
  private fun addRegex(find: String): androidx.appcompat.app.AlertDialog {
    row(context.getString(R.string.notification_add_replacement)).performClick()
    shadowOf(Looper.getMainLooper()).idle()
    val dialog = org.robolectric.shadows.ShadowDialog.getLatestDialog() as androidx.appcompat.app.AlertDialog
    val views = views(dialog.window!!.decorView)
    views.filterIsInstance<android.widget.EditText>().first().setText(find)
    views.filterIsInstance<android.widget.CheckBox>()
      .first { it.text.toString() == context.getString(R.string.notification_regex) }
      .isChecked = true
    dialog.getButton(android.content.DialogInterface.BUTTON_POSITIVE).performClick()
    shadowOf(Looper.getMainLooper()).idle()
    return org.robolectric.shadows.ShadowDialog.getLatestDialog() as androidx.appcompat.app.AlertDialog
  }

  @Test
  fun editorRefusesSlowExpressionsAsImportDoes() {
    open(SpeechDictionaryFragment::class.java)
    val reopened = addRegex("(a+)+")
    assertTrue(SpeechDictionary.read(prefs).isEmpty())
    val field = views(reopened.window!!.decorView).filterIsInstance<android.widget.EditText>().first()
    assertEquals(context.getString(R.string.macro_invalid_regex), field.error?.toString())
    reopened.dismiss()

    addRegex("colou?r")
    assertEquals(listOf("colou?r"), SpeechDictionary.read(prefs).map { it.replacement.find })
  }

  @Test
  fun symbolRowsOfferEditChooseAppAndRemove() {
    SymbolDictionary.write(prefs, listOf(entry("#", "hash")))
    open(SymbolDictionaryFragment::class.java)
    val labels = actions(row("hash")).keys
    assertTrue(labels.toString(), context.getString(R.string.notification_edit) in labels)
    assertTrue(labels.toString(), context.getString(R.string.notification_choose_app) in labels)
    assertTrue(labels.toString(), context.getString(R.string.notification_remove) in labels)
  }

  @Test
  fun removeActsOnItsOwnRowAfterTheListChanged() {
    SpeechDictionary.write(prefs, listOf(entry("one", "first"), entry("two", "second"), entry("three", "third")))
    open(SpeechDictionaryFragment::class.java)
    val remove = context.getString(R.string.notification_remove)

    val second = row("second")
    assertTrue(second.performAccessibilityAction(actions(second).getValue(remove), null))
    layOut()
    assertEquals(listOf("one", "three"), SpeechDictionary.read(prefs).map { it.replacement.find })

    // The third entry is now second; its action removes it, not the entry that was second before.
    val third = row("third")
    assertTrue(third.performAccessibilityAction(actions(third).getValue(remove), null))
    layOut()
    assertEquals(listOf("one"), SpeechDictionary.read(prefs).map { it.replacement.find })
  }
}
