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

package io.github.aaron_gh.sandfly.utils.output

import android.content.Context
import android.text.SpannableString
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.LocaleSpan
import io.github.aaron_gh.sandfly.utils.SpannableUtils
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class LanguageDetectorTest {

  private val english = Locale.forLanguageTag("en-GB")

  private fun state(
    vararg languages: String,
    scripts: Map<String, String> = emptyMap(),
    identify: Boolean = false,
    minLetters: Int = LanguageVoices.DEFAULT_MIN_GUESS_LETTERS,
  ) =
    LanguageVoices.State(
      languages.map { Locale.forLanguageTag(it) },
      emptyMap(),
      scripts.mapValues { Locale.forLanguageTag(it.value) },
      identify,
      minLetters,
    )

  /** Each run as "text=language". */
  private fun detect(
    text: String,
    voice: Locale = english,
    state: LanguageVoices.State = state(),
    guesser: LanguageGuesser? = null,
  ): List<String> =
    LanguageDetector.detect(text, voice, state, guesser).map {
      text.substring(it.start(), it.end()) + "=" + it.locale()!!.toLanguageTag()
    }

  @Test
  fun voiceLanguageAndTextWithoutLettersHaveNoRuns() {
    assertEquals(listOf<String>(), detect("Hello world, room 5."))
    assertEquals(listOf<String>(), detect("12:30 — 😀"))
  }

  @Test
  fun anotherScriptIsItsUsualLanguage() {
    assertEquals(listOf("مرحبا بكم =ar"), detect("Hello مرحبا بكم world"))
    assertEquals(listOf("Καλημέρα=el"), detect("Καλημέρα"))
    assertEquals(listOf("שלום, =he"), detect("שלום, John"))
  }

  @Test
  fun punctuationAndDigitsGoWithTheTextBefore_orAfterAtTheStart() {
    assertEquals(listOf("مرحبا 123!=ar"), detect("Hi مرحبا 123!"))
    assertEquals(listOf("123 مرحبا =ar"), detect("123 مرحبا Hi"))
  }

  @Test
  fun scriptDigitsAreTheirScriptsLanguage() {
    assertEquals(listOf("١٢٣=ar"), detect("١٢٣"))
  }

  @Test
  fun voiceInAnotherScriptSwitchesForLatin() {
    val arabic = Locale.forLanguageTag("ar")
    assertEquals(listOf("Settings=en"), detect("الإعدادات Settings", voice = arabic))
  }

  @Test
  fun addedLanguageIsUsedForItsScript() {
    assertEquals(listOf("Привет=uk"), detect("Привет", state = state("uk")))
  }

  @Test
  fun lettersOnlyOneLanguageUsesDecide() {
    val russian = Locale.forLanguageTag("ru")
    assertEquals(listOf("Привіт, як справи=uk"), detect("Привіт, як справи", russian, state("uk")))
    assertEquals(listOf<String>(), detect("Привет, как дела", russian, state("uk")))
    val arabic = Locale.forLanguageTag("ar")
    assertEquals(listOf("این یک پیام است=fa"), detect("این یک پیام است", arabic, state("fa")))
  }

  @Test
  fun oneBorrowedWordDoesNotSwitch() {
    assertEquals(listOf<String>(), detect("I went to the café yesterday", state = state("fr")))
    assertEquals(listOf("C'est déjà l'été à Paris=fr"), detect("C'est déjà l'été à Paris", state = state("fr")))
  }

  @Test
  fun eachSentenceIsDecidedOnItsOwn() {
    assertEquals(
      listOf("Où était la gare? =fr"),
      detect("Où était la gare? Over there.", state = state("fr")),
    )
  }

  @Test
  fun aDoubleSpaceEndsASentence() {
    assertEquals(
      listOf("Où était la gare  =fr"),
      detect("Où était la gare  Over there", state = state("fr")),
    )
  }

  /** Each run of [text] as "text=language", for text with spans. */
  private fun detectSpanned(
    text: CharSequence,
    voice: Locale,
    state: LanguageVoices.State,
    guesser: LanguageGuesser?,
  ): List<String> =
    LanguageDetector.detect(text, voice, state, guesser).map {
      text.subSequence(it.start(), it.end()).toString() + "=" + it.locale()!!.toLanguageTag()
    }

  @Test
  fun joinedPartsAreDecidedOnTheirOwn() {
    // A message, its time and its status, joined as SandFly joins parts.
    val polish = Locale.forLanguageTag("pl-PL")
    val english = LanguageGuesser { text, candidates ->
      "en".takeIf { text.startsWith("Good") && it in candidates }
    }
    val identify = state("en", identify = true)
    val joined =
      SpannableStringBuilder("Good morning everyone")
        .append(SpannableUtils.wrapWithIdentifierSpan(", "))
        .append("15:58")
        .append(SpannableUtils.wrapWithIdentifierSpan(", "))
        .append("Wyświetlono")
    assertEquals(
      listOf("Good morning everyone, 15:58, =en"),
      detectSpanned(joined, polish, identify, english),
    )
    // A comma inside a sentence doesn't split it: the Polish word keeps it in Polish.
    assertEquals(
      listOf<String>(),
      detect("Good morning everyone, 15:58, Wyświetlono", polish, identify, english),
    )
  }

  @Test
  fun wordsNotIdentified_theOnlyLanguageWithItsOwnLettersIsUsed() {
    val polish = Locale.forLanguageTag("pl-PL")
    // Identifies nothing, as for words identified as a language that isn't a candidate.
    val nothing = LanguageGuesser { _, _ -> null }
    val identify = state("en", "cs", identify = true)
    // "š" is a letter only Czech has of these.
    assertEquals(
      listOf("Vše je u konce dne=cs"),
      detect("Vše je u konce dne", polish, identify, nothing),
    )
    // Too short to identify from words: the voice's language, as letters alone don't tell.
    assertEquals(listOf<String>(), detect("Vše je u konce", polish, identify, nothing))
    // Polish "ł" and Czech "ř": two languages, so the voice's.
    assertEquals(
      listOf<String>(),
      detect("Spotkałem dziś Jiřího w domu", polish, identify, nothing),
    )
    // Words identified as English keep a Czech name in English.
    val english = LanguageGuesser { _, candidates -> "en".takeIf { it in candidates } }
    assertEquals(
      listOf("I met Jiří at the station=en"),
      detect("I met Jiří at the station", polish, identify, english),
    )
    // Off with Identify languages from words off.
    assertEquals(
      listOf<String>(),
      detect("Vše je u konce dne", polish, state("en", "cs"), nothing),
    )
  }

  @Test
  fun scriptLanguageIsUsedWhenLettersDontTell() {
    val serbianForLatin = state("sr", scripts = mapOf("Latn" to "sr"))
    assertEquals(listOf("Dobar dan=sr"), detect("Dobar dan", state = serbianForLatin))
  }

  @Test
  fun guesserTellsSameScriptLanguagesApart() {
    val french = LanguageGuesser { _, candidates -> "fr".takeIf { it in candidates } }
    val text = "Bonjour tout le monde, comment allez vous"
    assertEquals(listOf<String>(), detect(text, state = state("fr"), guesser = french))
    assertEquals(listOf("$text=fr"), detect(text, state = state("fr", identify = true), guesser = french))
    // Too short to guess.
    assertEquals(listOf<String>(), detect("Bonjour", state = state("fr", identify = true), guesser = french))
  }

  @Test
  fun textWithAtLeastTheSetNumberOfLettersIsGuessed() {
    val french = LanguageGuesser { _, candidates -> "fr".takeIf { it in candidates } }
    val nineLetters = "Bon voyage"
    assertEquals(
      listOf("$nineLetters=fr"),
      detect(nineLetters, state = state("fr", identify = true, minLetters = 9), guesser = french),
    )
    assertEquals(
      listOf<String>(),
      detect(nineLetters, state = state("fr", identify = true, minLetters = 10), guesser = french),
    )
  }

  @Test
  fun numberOfLettersToGuessIsReadFromTheSettings() {
    val prefs =
      RuntimeEnvironment.getApplication().getSharedPreferences("letters", Context.MODE_PRIVATE)
    fun readWith(value: String?): Int {
      prefs.edit().putString(LanguageVoices.PREF_MIN_GUESS_LETTERS, value).commit()
      LanguageVoices.read(prefs)
      return LanguageVoices.state().minGuessLetters
    }
    assertTrue(LanguageVoices.isKey(LanguageVoices.PREF_MIN_GUESS_LETTERS))
    assertEquals(9, readWith("9"))
    assertEquals(4, readWith("1"))
    assertEquals(15, readWith("99"))
    assertEquals(12, readWith("many"))
    assertEquals(12, readWith(null))
  }

  @Test
  fun threeLetterCodesAreTheirTwoLetterLanguages() {
    assertEquals("en", LanguageVoices.languageCode("eng"))
    assertEquals("de", LanguageVoices.languageCode("ger"))
    assertEquals("de", LanguageVoices.languageCode("deu"))
    assertEquals("fil", LanguageVoices.languageCode("fil"))
    assertEquals("pl", LanguageVoices.languageCode("pl"))
    assertEquals("pl-PL", LanguageVoices.normalized(Locale("pol", "POL")).toLanguageTag())
    assertEquals("sr-Latn-RS", LanguageVoices.normalized(Locale.forLanguageTag("srp-Latn-RS")).toLanguageTag())
  }

  @Test
  fun voiceWithThreeLetterCodeIsItsLanguage() {
    // Such as RHVoice's Polish voice, which is in "pol".
    val polish = Locale("pol", "POL")
    val guesser =
      LanguageGuesser { text, candidates ->
        (if (text.startsWith("Hello")) "en" else "pl").takeIf { it in candidates }
      }
    val identify = state("en", identify = true)
    assertEquals(
      listOf<String>(),
      detect("Dzisiaj jest bardzo ladna pogoda", voice = polish, state = identify, guesser = guesser),
    )
    assertEquals(
      listOf("Hello there, how are you today=en"),
      detect("Hello there, how are you today", voice = polish, state = identify, guesser = guesser),
    )
  }

  @Test
  fun kanaMakeChineseCharactersJapanese() {
    assertEquals(listOf("東京へ行く=ja"), detect("東京へ行く"))
    assertEquals(listOf("北京欢迎你=zh"), detect("北京欢迎你"))
    assertEquals(listOf("서울에 가요=ko"), detect("서울에 가요"))
  }

  @Test
  fun sharedScriptsListLanguagesWrittenInBoth() {
    val shared =
      LanguageDetector.sharedScripts(listOf(english, Locale.forLanguageTag("fr"), Locale.forLanguageTag("ar")))
    assertEquals(setOf("Latn"), shared.keys)
    assertEquals(listOf("en-GB", "fr"), shared["Latn"]!!.map { it.toLanguageTag() })
  }

  @Test
  fun scriptWithNoKnownLanguage_lettersOnlyOneLanguageHasChooseIt() {
    val czech = Locale.forLanguageTag("cs-CZ")
    assertEquals(listOf("Привіт, як справи?=uk"), detect("Привіт, як справи?", czech))
    assertEquals(listOf("Їжак їсть яблуко.=uk"), detect("Їжак їсть яблуко.", czech))
    assertEquals(listOf("Ґанок є.=uk"), detect("Ґанок є.", czech))
    assertEquals(listOf("Ўсё добра.=be"), detect("Ўсё добра.", czech))
    assertEquals(listOf("Ђорђе ће доћи.=sr"), detect("Ђорђе ће доћи.", czech))
    assertEquals(listOf("Ѓорѓи, ѕвезда.=mk"), detect("Ѓорѓи, ѕвезда.", czech))
    assertEquals(listOf("Ұлы дала.=kk"), detect("Ұлы дала.", czech))
  }

  @Test
  fun scriptWithNoKnownLanguage_staysTheUsualLanguage() {
    val czech = Locale.forLanguageTag("cs-CZ")
    assertEquals(listOf("Добрый день.=ru"), detect("Добрый день.", czech))
    // One Ukrainian name in a Russian sentence with letters Ukrainian doesn't have.
    assertEquals(
      listOf("Мы были в Київі вчера, это было здорово.=ru"),
      detect("Мы были в Київі вчера, это было здорово.", czech),
    )
  }

  @Test
  fun scriptWithNoKnownLanguage_scriptSetForItWins() {
    val czech = Locale.forLanguageTag("cs-CZ")
    assertEquals(
      listOf("Привіт.=ru"),
      detect("Привіт.", czech, state(scripts = mapOf("Cyrl" to "ru"))),
    )
  }

  /** Each language mark of [text] after detection, as "text=language", in order. */
  private fun marks(
    text: CharSequence,
    voice: Locale = english,
    state: LanguageVoices.State = state(),
    chosen: Locale? = null,
    guesser: LanguageGuesser? = null,
  ): List<String> {
    val marked = LanguageSwitch.markDetectedLanguages(text, chosen, voice, state, guesser)
    if (marked !is Spanned) return emptyList()
    return marked
      .getSpans(0, marked.length, LocaleSpan::class.java)
      .sortedBy { marked.getSpanStart(it) }
      .map {
        marked.subSequence(marked.getSpanStart(it), marked.getSpanEnd(it)).toString() +
          "=" +
          it.locale!!.toLanguageTag()
      }
  }

  private fun markedAs(text: String, tag: String): SpannableString =
    SpannableString(text).apply {
      setSpan(LocaleSpan(Locale.forLanguageTag(tag)), 0, text.length, 0)
    }

  @Test
  fun textInAScriptTheAppsMarkIsNotWrittenInIsDetected() {
    // An app that marks all its text as English, with Mongolian and Russian added.
    val mongolianAndRussian = state("mn", "ru")
    assertEquals(
      listOf("Home: =en", "Өнөөдөр сайхан өдөр байна.=mn"),
      marks(markedAs("Home: Өнөөдөр сайхан өдөр байна.", "en"), state = mongolianAndRussian),
    )
    assertEquals(
      listOf("Добрый день.=ru"),
      marks(markedAs("Добрый день.", "en-US"), state = state("ru")),
    )
  }

  @Test
  fun textInTheScriptOfTheAppsMarkKeepsTheMark() {
    // German has letters English doesn't, but the app said the text is English.
    assertEquals(
      listOf("Grüße aus München.=en"),
      marks(markedAs("Grüße aus München.", "en"), state = state("de")),
    )
    // The language chosen from the language menu.
    assertEquals(
      listOf("Добрый день.=en"),
      marks(markedAs("Добрый день.", "en"), state = state("ru"), chosen = Locale.ENGLISH),
    )
    // Serbian is written in Cyrillic too.
    assertEquals(
      listOf("Добар дан.=sr"),
      marks(markedAs("Добар дан.", "sr"), state = state("ru")),
    )
  }

  @Test
  fun appLanguage_languagesAreFoundInItsUnmarkedText() {
    // An app set to "pl" on a device in "pl-PL", with English added.
    val polish = Locale.forLanguageTag("pl-PL")
    val app = Locale.forLanguageTag("pl")
    val english = LanguageGuesser { text, candidates ->
      (if (text.startsWith("The") || text.startsWith("Hello")) "en" else "pl").takeIf {
        it in candidates
      }
    }
    val identify = state("en", identify = true)
    assertEquals(
      listOf("The weather is nice today=en"),
      marks(
        LanguageSwitch.markDefaultLanguage("The weather is nice today", app),
        polish,
        identify,
        guesser = english,
      ),
    )
    // Text that isn't found to be in another language stays in the app's language.
    assertEquals(
      listOf("Dzisiaj jest bardzo ładna pogoda=pl"),
      marks(
        LanguageSwitch.markDefaultLanguage("Dzisiaj jest bardzo ładna pogoda", app),
        polish,
        identify,
        guesser = english,
      ),
    )
  }

  @Test
  fun appLanguage_keepsTheTextsOwnMarks() {
    val polish = Locale.forLanguageTag("pl-PL")
    val english = LanguageGuesser { text, candidates ->
      "en".takeIf { text.startsWith("Hello") && it in candidates }
    }
    val text =
      SpannableString("Guten Tag. Hello there, how are you today").apply {
        setSpan(LocaleSpan(Locale.GERMAN), 0, 11, 0)
      }
    assertEquals(
      listOf("Guten Tag. =de", "Hello there, how are you today=en"),
      marks(
        LanguageSwitch.markDefaultLanguage(text, Locale.forLanguageTag("pl")),
        polish,
        state("en", identify = true),
        guesser = english,
      ),
    )
  }

  @Test
  fun appLanguage_voicesLanguageIsFoundToo() {
    // An app set to German, with a Polish voice.
    val polish = Locale.forLanguageTag("pl-PL")
    assertEquals(
      listOf("Hallo Welt. =de", "Zażółć gęślą jaźń=pl-PL"),
      marks(
        LanguageSwitch.markDefaultLanguage("Hallo Welt. Zażółć gęślą jaźń", Locale.GERMAN),
        polish,
        state("en"),
      ),
    )
  }

  @Test
  fun appLanguage_chosenFromTheLanguageMenuIsKept() {
    val polish = Locale.forLanguageTag("pl-PL")
    val app = Locale.forLanguageTag("pl")
    val english = LanguageGuesser { _, candidates -> "en".takeIf { it in candidates } }
    assertEquals(
      listOf("The weather is nice today=pl"),
      marks(
        LanguageSwitch.markDefaultLanguage("The weather is nice today", app),
        polish,
        state("en", identify = true),
        chosen = app,
        guesser = english,
      ),
    )
    // A plain mark, as an app's mark, is only checked for other scripts.
    assertEquals(
      listOf("The weather is nice today=pl"),
      marks(markedAs("The weather is nice today", "pl"), polish, state("en", identify = true), guesser = english),
    )
  }

  @Test
  fun scriptsOfManyLanguageTags_keepsABoundedCache() {
    repeat(LanguageDetector.MAX_LANGUAGE_SCRIPTS * 3) {
      LanguageDetector.scriptsOf(Locale.forLanguageTag("en-x-tag$it"))
      LanguageDetector.scriptsOf(Locale.forLanguageTag("q${'a' + it / 26}${'a' + it % 26}"))
    }
    assertEquals(LanguageDetector.MAX_LANGUAGE_SCRIPTS, LanguageDetector.languageScriptsSize())
    assertEquals(setOf("Cyrl"), LanguageDetector.scriptsOf(Locale.forLanguageTag("ru-RU-x-private")))
    assertEquals(setOf("Arab"), LanguageDetector.scriptsOf(Locale.forLanguageTag("pa-PK")))
  }
}
