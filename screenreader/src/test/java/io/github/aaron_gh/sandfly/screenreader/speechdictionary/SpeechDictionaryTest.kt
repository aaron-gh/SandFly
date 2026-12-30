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

package io.github.aaron_gh.sandfly.screenreader.speechdictionary

import android.content.Context
import android.text.SpannableString
import android.text.Spanned
import android.text.style.LocaleSpan
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.notifications.Replacement
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/** Checks how the speech dictionary changes speech. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SpeechDictionaryTest {

  private fun entry(
    find: String,
    replace: String,
    regex: Boolean = false,
    wholeWord: Boolean = true,
    app: String = "",
    engine: String = "",
  ) = DictionaryEntry(Replacement(find, replace, regex, wholeWord), app, engine = engine)

  private fun say(text: CharSequence, vararg entries: DictionaryEntry, app: String = "") =
    SpeechDictionary.apply(text, entries.toList(), app)?.toString()

  /** [text] as [engine] says it: the entries for all engines first, then those left for it. */
  private fun sayWith(engine: String, text: String, vararg entries: DictionaryEntry, app: String = ""): String {
    val first = SpeechDictionary.apply(text, entries.toList(), app) ?: text
    return (SpeechDictionary.apply(first, entries.toList(), app, engine) ?: first).toString()
  }

  @Test
  fun wordIsSaidAsAnotherWord() {
    assertEquals("laughing out loud, ok", say("LOL, ok", entry("lol", "laughing out loud")))
  }

  @Test
  fun partOfAWordIsLeftAloneForWholeWords() {
    assertNull(say("lollipop", entry("lol", "laughing")))
    assertEquals("laughinglipop", say("lollipop", entry("lol", "laughing", wholeWord = false)))
  }

  @Test
  fun symbolIsSaidAsASpaceOrLeftOut() {
    assertEquals("snake case name", say("snake_case_name", entry("_", " ", wholeWord = false)))
    assertEquals("Heading", say("## Heading", entry("#", "", wholeWord = false), entry(" ", "", wholeWord = false)))
  }

  @Test
  fun regularExpressionFillsInGroups() {
    assertEquals("3 minutes", say("3m", entry("(\\d+)m", "$1 minutes", regex = true)))
  }

  @Test
  fun replacementTextIsSaidAsWritten() {
    assertEquals("cost \$5", say("cost five", entry("five", "\$5")))
  }

  @Test
  fun entriesApplyInOrder() {
    assertEquals("c", say("a", entry("a", "b"), entry("b", "c")))
  }

  @Test
  fun appEntriesApplyOnlyInTheirApp() {
    val entry = entry("msg", "message", app = "com.example.chat")
    assertNull(say("msg", entry, app = "com.example.mail"))
    assertEquals("message", say("msg", entry, app = "com.example.chat"))
  }

  @Test
  fun unchangedSpeechIsLeftAsItIs() {
    assertNull(say("hello", entry("bye", "goodbye")))
  }

  @Test
  fun toggleTurnsTheEntriesOffAndOnAgain() {
    val context = RuntimeEnvironment.getApplication()
    val prefs = context.getSharedPreferences("speech-dictionary-toggle", Context.MODE_PRIVATE)
    try {
      SpeechDictionary.write(prefs, listOf(entry("lol", "laughing out loud")))
      SpeechDictionary.load(context, prefs)
      SpeechDictionary.onWindowShown("com.example")
      assertTrue(SpeechDictionary.isOn(context, prefs))
      assertEquals("laughing out loud", SpeechDictionary.apply("lol")?.toString())

      assertFalse(SpeechDictionary.toggle(context, prefs))
      assertNull(SpeechDictionary.apply("lol"))

      assertTrue(SpeechDictionary.toggle(context, prefs))
      assertEquals("laughing out loud", SpeechDictionary.apply("lol")?.toString())
    } finally {
      prefs.edit().clear().commit()
      SpeechDictionary.load(context, prefs)
    }
  }

  @Test
  fun entriesApplyInSandFlyWindowsExceptOnDictionaryScreens() {
    assertTrue(SpeechDictionary.appliesIn("com.example", "own", dictionaryScreenShown = false))
    assertTrue(SpeechDictionary.appliesIn("com.example", "own", dictionaryScreenShown = true))
    assertTrue(SpeechDictionary.appliesIn("own", "own", dictionaryScreenShown = false))
    assertFalse(SpeechDictionary.appliesIn("own", "own", dictionaryScreenShown = true))
  }

  @Test
  fun dictionaryScreenLeavesSandFlyWindowsAsTheyAre() {
    val context = RuntimeEnvironment.getApplication()
    val prefs = context.getSharedPreferences("speech-dictionary-own-windows", Context.MODE_PRIVATE)
    try {
      SpeechDictionary.write(prefs, listOf(entry("SandFly", "Sand Fly")))
      SpeechDictionary.load(context, prefs)
      SpeechDictionary.onWindowShown(context.packageName)
      assertEquals("Sand Fly settings", SpeechDictionary.apply("SandFly settings")?.toString())

      // One screen's onStop can come after the next one's onStart.
      SpeechDictionary.setDictionaryScreenShown(true)
      SpeechDictionary.setDictionaryScreenShown(true)
      SpeechDictionary.setDictionaryScreenShown(false)
      assertNull(SpeechDictionary.apply("SandFly settings"))

      SpeechDictionary.onWindowShown("com.example")
      assertEquals("Sand Fly", SpeechDictionary.apply("SandFly")?.toString())

      SpeechDictionary.onWindowShown(context.packageName)
      SpeechDictionary.setDictionaryScreenShown(false)
      assertEquals("Sand Fly", SpeechDictionary.apply("SandFly")?.toString())

      // An extra onStop leaves the count at none.
      SpeechDictionary.setDictionaryScreenShown(false)
      assertEquals("Sand Fly", SpeechDictionary.apply("SandFly")?.toString())
    } finally {
      prefs.edit().clear().commit()
      SpeechDictionary.load(context, prefs)
      SpeechDictionary.onWindowShown("")
    }
  }

  @Test
  fun spansOfTheTextAroundAreKept() {
    val text = SpannableString("one lol two")
    text.setSpan(LocaleSpan(Locale.FRENCH), 8, 11, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
    val said = SpeechDictionary.apply(text, listOf(entry("lol", "laughing")), "") as Spanned
    assertEquals("one laughing two", said.toString())
    val span = said.getSpans(0, said.length, LocaleSpan::class.java).single()
    assertEquals("two", said.subSequence(said.getSpanStart(span), said.getSpanEnd(span)).toString())
  }

  @Test
  fun entriesSurviveSaving() {
    val entries =
      listOf(
        entry("a", "b", regex = true, wholeWord = false, app = "com.example"),
        entry("c", "d", engine = "com.example.tts"),
      )
    assertEquals(entries, SpeechDictionary.fromJson(SpeechDictionary.toJson(entries)))
  }

  @Test
  fun entriesSavedBeforeEnginesAreForAllEngines() {
    val entry = SpeechDictionary.fromJson("""[{"find":"gif","replace":"jif","regex":false,"word":true,"app":"","appName":""}]""").single()
    assertEquals("", entry.engine)
    // Entries for all engines are saved as before.
    assertFalse(SpeechDictionary.toJson(listOf(entry)).contains("engine"))
  }

  @Test
  fun entryForAnEngineReplacesTheEntryForAllEnginesOnlyWithThatEngine() {
    val all = entry("gif", "jif")
    val forEspeak = entry("GIF", "gift", engine = ESPEAK)
    assertEquals("a gift", sayWith(ESPEAK, "a gif", all, forEspeak))
    assertEquals("a jif", sayWith(GOOGLE, "a gif", all, forEspeak))
    // Before an engine gets the text, neither applies.
    assertNull(say("a gif", all, forEspeak))
  }

  @Test
  fun entriesForOtherEnginesAreIgnored() {
    val forEspeak = entry("tomato", "tomahto", engine = ESPEAK)
    assertEquals("tomato", sayWith(GOOGLE, "tomato", forEspeak))
    assertEquals("tomahto", sayWith(ESPEAK, "tomato", forEspeak))
  }

  @Test
  fun entriesForAllEnginesThatNoEngineReplacesApplyFirst() {
    val all = entry("lol", "laughing out loud")
    val forEspeak = entry("gif", "gift", engine = ESPEAK)
    assertEquals("laughing out loud gif", say("lol gif", all, forEspeak))
    assertEquals("laughing out loud gift", sayWith(ESPEAK, "lol gif", all, forEspeak))
    assertEquals("laughing out loud gif", sayWith(GOOGLE, "lol gif", all, forEspeak))
  }

  @Test
  fun regularExpressionsReplaceOnlyTheSameExpression() {
    val all = entry("colou?r", "colour", regex = true)
    // The text "color" isn't the expression "colou?r": the expression applies first.
    assertEquals("colour", sayWith(ESPEAK, "color", all, entry("color", "kuhler", engine = ESPEAK)))
    val sameExpression = entry("colou?r", "kuhler", regex = true, engine = ESPEAK)
    assertEquals("kuhler", sayWith(ESPEAK, "color", all, sameExpression))
    assertEquals("colour", sayWith(GOOGLE, "color", all, sameExpression))
  }

  @Test
  fun entryForAnEngineInOneAppReplacesOnlyInThatApp() {
    val all = entry("gif", "jif")
    val forEspeakInChat = entry("gif", "gift", app = "com.example.chat", engine = ESPEAK)
    assertEquals("gift", sayWith(ESPEAK, "gif", all, forEspeakInChat, app = "com.example.chat"))
    assertEquals("jif", sayWith(ESPEAK, "gif", all, forEspeakInChat, app = "com.example.mail"))
  }

  @Test
  fun engineFilterIsSetOnlyWithEntriesForOneEngine() {
    val context = RuntimeEnvironment.getApplication()
    val prefs = context.getSharedPreferences("speech-dictionary-engines", Context.MODE_PRIVATE)
    try {
      SpeechDictionary.write(prefs, listOf(entry("gif", "jif"), entry("gif", "gift", engine = ESPEAK)))
      SpeechDictionary.load(context, prefs)
      SpeechDictionary.onWindowShown("com.example")
      assertNull(SpeechDictionary.apply("gif"))
      assertEquals("gift", SpeechDictionary.applyForEngine("gif", ESPEAK)?.toString())
      assertEquals("jif", SpeechDictionary.applyForEngine("gif", GOOGLE)?.toString())
    } finally {
      prefs.edit().clear().commit()
      SpeechDictionary.load(context, prefs)
      SpeechDictionary.onWindowShown("")
    }
  }

  private fun sayArabic(text: CharSequence, vararg entries: DictionaryEntry, engine: String? = null) =
    SpeechDictionary.apply(text, entries.toList(), "", engine, ignoreArabicForms = true)?.toString()

  @Test
  fun arabicFormsAreDistinctWithTheSettingOff() {
    assertNull(say("أَحْمَد", entry("احمد", "Ahmad")))
    assertNull(say("مستشفي", entry("مستشفى", "hospital")))
  }

  @Test
  fun arabicEntryMatchesTextWithDiacritics() {
    assertEquals("Ahmad", sayArabic("أَحْمَد", entry("احمد", "Ahmad")))
    // Diacritics in the entry are ignored too.
    assertEquals("Ahmad", sayArabic("احمد", entry("أَحْمَد", "Ahmad")))
  }

  @Test
  fun alefFormsAreOneLetter() {
    val entry = entry("أحمد", "Ahmad")
    for (text in listOf("أحمد", "احمد", "إحمد", "آحمد", "ٱحمد")) {
      assertEquals(text, "Ahmad", sayArabic(text, entry))
    }
    // Decomposed alef with hamza above (U+0627 U+0654).
    assertEquals("Ahmad", sayArabic("\u0627\u0654حمد", entry))
  }

  @Test
  fun alefMaqsuraAndYaAreOneLetter() {
    assertEquals("hospital", sayArabic("مستشفي", entry("مستشفى", "hospital")))
    assertEquals("hospital", sayArabic("مستشفى", entry("مستشفي", "hospital")))
  }

  @Test
  fun tatweelIsIgnored() {
    assertEquals("book", sayArabic("كتـــاب", entry("كتاب", "book")))
  }

  @Test
  fun textAroundAnArabicMatchKeepsItsDiacritics() {
    // The damma after the last letter of the match is part of it; the words around keep theirs.
    assertEquals(
      "قَالَ Ahmad شُكْرًا",
      sayArabic("قَالَ أَحْمَدُ شُكْرًا", entry("احمد", "Ahmad")),
    )
    assertEquals("Ahmad، Ahmad.", sayArabic("أَحْمَدُ، إِحْمَدَ.", entry("احمد", "Ahmad")))
  }

  @Test
  fun arabicEntryStillMatchesWholeWordsOnly() {
    assertNull(sayArabic("الأحمدي", entry("احمد", "Ahmad")))
    assertEquals("الAhmadي", sayArabic("الأَحمدي", entry("احمد", "Ahmad", wholeWord = false)))
  }

  @Test
  fun arabicEntriesApplyInOrderToTheChangedText() {
    assertEquals(
      "Ahmad hospital",
      sayArabic("أَحْمَد مُسْتَشْفَى", entry("احمد", "Ahmad"), entry("مستشفي", "hospital")),
    )
    assertEquals("c", sayArabic("أَ", entry("ا", "ب"), entry("ب", "c")))
  }

  @Test
  fun regularExpressionsAndOtherTextAreMatchedAsWritten() {
    assertNull(sayArabic("أحمد", entry("احمد", "Ahmad", regex = true)))
    assertEquals("laughing out loud أَحْمَد", sayArabic("lol أَحْمَد", entry("lol", "laughing out loud")))
  }

  @Test
  fun arabicEntryOfDiacriticsOnlyIsFoundAsWritten() {
    assertEquals("ب", sayArabic("بّ", entry("ّ", "", wholeWord = false)))
  }

  @Test
  fun spansAfterAnArabicMatchKeepTheirPlace() {
    val text = SpannableString("أَحْمَدُ two")
    text.setSpan(LocaleSpan(Locale.FRENCH), 9, 12, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
    val said =
      SpeechDictionary.apply(text, listOf(entry("احمد", "Ahmad")), "", ignoreArabicForms = true) as Spanned
    assertEquals("Ahmad two", said.toString())
    val span = said.getSpans(0, said.length, LocaleSpan::class.java).single()
    assertEquals("two", said.subSequence(said.getSpanStart(span), said.getSpanEnd(span)).toString())
  }

  @Test
  fun arabicEntryForAnEngineReplacesAnotherFormForAllEngines() {
    val all = entry("أحمد", "Ahmed")
    val forEspeak = entry("احمد", "Ahmad", engine = ESPEAK)
    val first = sayArabic("إِحْمَد", all, forEspeak)
    assertNull(first)
    assertEquals("Ahmad", sayArabic("إِحْمَد", all, forEspeak, engine = ESPEAK))
    assertEquals("Ahmed", sayArabic("إِحْمَد", all, forEspeak, engine = GOOGLE))
  }

  @Test
  fun settingIsReadOnLoad() {
    val context = RuntimeEnvironment.getApplication()
    val prefs = context.getSharedPreferences("speech-dictionary-arabic", Context.MODE_PRIVATE)
    try {
      SpeechDictionary.write(prefs, listOf(entry("احمد", "Ahmad")))
      SpeechDictionary.load(context, prefs)
      SpeechDictionary.onWindowShown("com.example")
      assertFalse(SpeechDictionary.ignoresArabicForms(context, prefs))
      assertNull(SpeechDictionary.apply("أَحْمَد"))

      prefs.edit().putBoolean(context.getString(R.string.pref_speech_dictionary_arabic_forms_key), true).commit()
      SpeechDictionary.load(context, prefs)
      assertEquals("Ahmad", SpeechDictionary.apply("أَحْمَد")?.toString())
    } finally {
      prefs.edit().clear().commit()
      SpeechDictionary.load(context, prefs)
      SpeechDictionary.onWindowShown("")
    }
  }

  /** Report #1139: a word added again for the same apps was accepted as a second entry. */
  @Test
  fun anEntryForTheSameTextAppAndEngine_isADuplicate() {
    val entries = listOf(entry("مرحبا", "أهلا"), entry("Lol", "laughing out loud", app = "app"))

    assertTrue(SpeechDictionary.hasDuplicate(entries, -1, entry("مرحبا", "سلام")))
    assertTrue(SpeechDictionary.hasDuplicate(entries, -1, entry("lol", "lots of love", app = "app")))
    // Another app, all apps, another engine, or an expression is another entry.
    assertFalse(SpeechDictionary.hasDuplicate(entries, -1, entry("مرحبا", "أهلا", app = "app")))
    assertFalse(SpeechDictionary.hasDuplicate(entries, -1, entry("lol", "laughing out loud")))
    assertFalse(SpeechDictionary.hasDuplicate(entries, -1, entry("مرحبا", "أهلا", engine = GOOGLE)))
    assertFalse(SpeechDictionary.hasDuplicate(entries, -1, entry("مرحبا", "أهلا", regex = true)))
    // An entry edited keeps its own text.
    assertFalse(SpeechDictionary.hasDuplicate(entries, 0, entry("مرحبا", "سلام")))
    assertTrue(SpeechDictionary.hasDuplicate(entries, 1, entry("مرحبا", "سلام")))
  }

  private companion object {
    const val ESPEAK = "com.reecedunn.espeak"
    const val GOOGLE = "com.google.android.tts"
  }
}
