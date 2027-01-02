/*
 * Copyright 2027 SandFly contributors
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

package io.github.aaron_gh.sandfly.screenreader.dictation

import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class SpokenPunctuationTest {
  private fun en(text: String) = SpokenPunctuation.convert(text, Locale.ENGLISH)

  private fun convert(language: String, text: String) =
    SpokenPunctuation.convert(text, Locale.forLanguageTag(language))

  @Test
  fun spokenMarksBecomeMarksWithoutASpaceBefore() {
    assertEquals("Hello, how are you?", en("Hello comma how are you question mark"))
    assertEquals("Stop. Now!", en("Stop period now exclamation mark"))
    assertEquals("Wait! Now", en("Wait exclamation point now"))
    assertEquals("Done.", en("Done full stop"))
    assertEquals("Note: one; two", en("Note colon one semicolon two"))
  }

  @Test
  fun aCapitalLetterFollowsTheEndOfASentence() {
    assertEquals("really? Yes.", en("really question mark yes period"))
    assertEquals("One. Two, three", en("One period two comma three"))
  }

  @Test
  fun wordsWithCapitalsOfTheirOwnKeepThem() {
    assertEquals("Done. iPhone is here", en("Done period iPhone is here"))
  }

  @Test
  fun capitalWordsOfTheEngineStillMatch() {
    assertEquals("Hello.", en("Hello Period"))
    assertEquals("Hello?", en("Hello Question Mark"))
  }

  @Test
  fun lineBreaksHaveNoSpacesAround() {
    assertEquals("First line\nSecond line", en("First line new line second line"))
    assertEquals("First.\n\nSecond", en("First period new paragraph second"))
    assertEquals("First\nSecond", en("First newline second"))
  }

  @Test
  fun parenthesesJoinTheTextInside() {
    assertEquals("See (page 5) now", en("See open parenthesis page 5 close parenthesis now"))
    assertEquals("See (page 5)", en("See open paren page 5 close paren"))
  }

  @Test
  fun markAfterAnotherMark() {
    assertEquals("Hello, (world)", en("Hello comma open parenthesis world close parenthesis"))
    assertEquals("End.\n", en("End period new line"))
  }

  @Test
  fun marksAloneAreTheMarks() {
    assertEquals(".", en("period"))
    assertEquals("\n", en("new line"))
    assertEquals(",", en("comma"))
  }

  @Test
  fun theEnginesOwnMarkBesideASpokenMarkGivesWay() {
    // Parakeet and Whisper punctuate too.
    assertEquals("Hello, how are you.", en("Hello comma, how are you period."))
    assertEquals("Thanks.", en("Thanks, period."))
    assertEquals("Hello, how are you?", en("Hello, comma, how are you? Question mark."))
    assertEquals("How are you? Fine", en("How are you? Question mark. Fine"))
    // A line break keeps the engine's mark before it.
    assertEquals("Hello.\nWorld", en("Hello. New line. World"))
  }

  @Test
  fun theEnginesMarksElsewhereStay() {
    assertEquals("Yes, it works. Really, yes.", en("Yes, it works. Really comma yes."))
    assertEquals("Hello world.", en("Hello world."))
  }

  @Test
  fun onlyWholeWordsAreReplaced() {
    assertEquals("commas and periods", en("commas and periods"))
    assertEquals("a comma-separated list", en("a comma-separated list"))
    assertEquals("periodic colonial newlines", en("periodic colonial newlines"))
    assertEquals("the period's end", en("the period's end"))
  }

  @Test
  fun pronounsBeforeASpokenMarkDontStopIt() {
    assertEquals("What is this?", en("What is this question mark"))
    assertEquals("I know that.", en("I know that period"))
    assertEquals("I saw her.", en("I saw her period"))
  }

  @Test
  fun wordsUsedAsNounsStayWords() {
    assertEquals("I waited for a period of time.", en("I waited for a period of time."))
    assertEquals("The grace period ended", en("The grace period ended"))
    assertEquals("Put a comma here", en("Put a comma here"))
    assertEquals("The colon is long", en("The colon is long"))
    assertEquals("A new line of phones", en("A new line of phones"))
    assertEquals("It came to a full stop", en("It came to a full stop"))
  }

  @Test
  fun aPeriodBeforeANumberIsAWord() {
    assertEquals("Maths is period 3", en("Maths is period 3"))
  }

  @Test
  fun englishCommasBetweenNumbersSeparateThem() {
    assertEquals("5, 6, 7", en("5 comma 6 comma 7"))
  }

  @Test
  fun phrasesOnlyMatchAcrossSpaces() {
    assertEquals("question, mark", en("question, mark"))
    assertEquals("new. Line", en("new. Line"))
  }

  @Test
  fun textWithoutSpokenPunctuationIsUnchanged() {
    val text = "Nothing to change here, at all."
    assertSame(text, en(text))
    assertEquals("", en(""))
    assertEquals("  ", en("  "))
  }

  @Test
  fun languagesWithoutATableAreUnchanged() {
    assertEquals("hello comma world", convert("ja", "hello comma world"))
    assertEquals("hello comma world", convert("sv", "hello comma world"))
    assertFalse(SpokenPunctuation.hasTable("ja"))
  }

  @Test
  fun everyRequiredLanguageHasATable() {
    for (language in listOf("en", "es", "de", "fr", "it", "pt", "ru", "pl", "tr", "uk", "nl")) {
      assertTrue(language, SpokenPunctuation.hasTable(language))
    }
  }

  @Test
  fun onlyTheTableOfTheLanguageIsUsed() {
    // "point" is a French period, but an English word.
    assertEquals("the point is", en("the point is"))
    assertEquals("What is the point", en("What is the point"))
    assertEquals("one comma two", convert("de", "one comma two"))
  }

  @Test
  fun regionalLocalesUseTheirLanguage() {
    assertEquals("Hello, world", convert("en-GB", "Hello comma world"))
    assertEquals("Olá, tudo bem?", convert("pt-BR", "Olá vírgula tudo bem ponto de interrogação"))
  }

  @Test
  fun spanish() {
    assertEquals("Hola, qué tal?", convert("es", "Hola coma qué tal signo de interrogación"))
    assertEquals("Hola.\nAdiós", convert("es", "Hola punto y aparte adiós"))
    assertEquals("Uno; dos: tres.", convert("es", "Uno punto y coma dos dos puntos tres punto final"))
    assertEquals("¿qué hora es?", convert("es", "abrir interrogación qué hora es cerrar interrogación"))
    assertEquals("¡hola!", convert("es", "abrir exclamación hola cerrar exclamación"))
    assertEquals("Desde mi punto de vista", convert("es", "Desde mi punto de vista"))
    assertEquals("A las tres en punto", convert("es", "A las tres en punto"))
    assertEquals("Entró en coma", convert("es", "Entró en coma"))
    assertEquals("Está a punto de llegar", convert("es", "Está a punto de llegar"))
    assertEquals("Quiero que coma bien", convert("es", "Quiero que coma bien"))
    assertEquals("Línea uno\nLínea dos", convert("es", "Línea uno nueva línea línea dos"))
  }

  @Test
  fun spanishWithoutAccentsFromTheEngine() {
    assertEquals("Uno\nDos", convert("es", "Uno nueva linea dos"))
    assertEquals("Hola?", convert("es", "Hola signo de interrogacion"))
  }

  @Test
  fun decimalCommas() {
    assertEquals("3,5 Prozent", convert("de", "3 Komma 5 Prozent"))
    assertEquals("Il fait 3,5 degrés", convert("fr", "Il fait 3 virgule 5 degrés"))
    assertEquals("3,5", convert("ru", "3 запятая 5"))
    // Not between two numbers, it is a comma.
    assertEquals("Ja, 5 Stück", convert("de", "Ja Komma 5 Stück"))
  }

  @Test
  fun german() {
    assertEquals("Das ist gut, aber teuer.", convert("de", "Das ist gut Komma aber teuer Punkt"))
    assertEquals("Wie geht es dir?", convert("de", "Wie geht es dir Fragezeichen"))
    assertEquals("Achtung! Los", convert("de", "Achtung Ausrufezeichen los"))
    assertEquals("Liste: eins", convert("de", "Liste Doppelpunkt eins"))
    assertEquals("Eins\nZwei", convert("de", "Eins neue Zeile zwei"))
    assertEquals("Eins\n\nZwei", convert("de", "Eins neuer Absatz zwei"))
    assertEquals("Siehe (oben)", convert("de", "Siehe Klammer auf oben Klammer zu"))
    assertEquals("Der Punkt ist wichtig", convert("de", "Der Punkt ist wichtig"))
    assertEquals("Punkt für Punkt", convert("de", "Punkt für Punkt"))
    assertEquals("um Punkt 8 Uhr", convert("de", "um Punkt 8 Uhr"))
  }

  @Test
  fun frenchPutsASpaceBeforeHighMarks() {
    assertEquals(
      "Bonjour, comment allez-vous ?",
      convert("fr", "Bonjour virgule comment allez-vous point d'interrogation"),
    )
    assertEquals("Bonjour ?", convert("fr", "Bonjour point d’interrogation"))
    assertEquals("Voici : la liste", convert("fr", "Voici deux-points la liste"))
    assertEquals("Voici : la liste", convert("fr", "Voici deux points la liste"))
    assertEquals("Oui ; non", convert("fr", "Oui point-virgule non"))
    assertEquals("Super !", convert("fr", "Super point d'exclamation"))
    // The engine's own space before the mark isn't doubled.
    assertEquals("Bonjour ?", convert("fr", "Bonjour ? point d'interrogation"))
  }

  @Test
  fun french() {
    assertEquals("Il est midi.", convert("fr", "Il est midi point final"))
    assertEquals("Fin.\nSuite", convert("fr", "Fin point à la ligne suite"))
    assertEquals("Bonjour\nMerci", convert("fr", "Bonjour à la ligne merci"))
    assertEquals("C'est mon point de vue", convert("fr", "C'est mon point de vue"))
    assertEquals("Un point d'accord", convert("fr", "Un point d'accord"))
    assertEquals("Fin.", convert("fr", "Fin point"))
  }

  @Test
  fun italian() {
    assertEquals("Ciao, come stai?", convert("it", "Ciao virgola come stai punto interrogativo"))
    assertEquals("Sì; no", convert("it", "Sì punto e virgola no"))
    assertEquals("Fine.\nPoi", convert("it", "Fine punto e a capo poi"))
    assertEquals("Ciao\nGrazie", convert("it", "Ciao a capo grazie"))
    assertEquals("dal mio punto di vista", convert("it", "dal mio punto di vista"))
    assertEquals("è a capo dell'azienda", convert("it", "è a capo dell'azienda"))
    assertEquals("alle tre in punto", convert("it", "alle tre in punto"))
  }

  @Test
  fun portuguese() {
    assertEquals("Olá, tudo bem?", convert("pt", "Olá vírgula tudo bem ponto de interrogação"))
    assertEquals("Olá, tudo bem", convert("pt", "Olá virgula tudo bem"))
    assertEquals("ponto de vista", convert("pt", "ponto de vista"))
    assertEquals("às três em ponto", convert("pt", "às três em ponto"))
    assertEquals("Fim.", convert("pt", "Fim ponto final"))
    assertEquals("Sim; não", convert("pt", "Sim ponto e vírgula não"))
  }

  @Test
  fun russian() {
    assertEquals("Привет, как дела?", convert("ru", "Привет запятая как дела вопросительный знак"))
    assertEquals("Да. Нет", convert("ru", "Да точка нет"))
    assertEquals("Раз; два", convert("ru", "Раз точка с запятой два"))
    assertEquals("Раз\nДва", convert("ru", "Раз новая строка два"))
    assertEquals("Это точка зрения автора", convert("ru", "Это точка зрения автора"))
    assertEquals("Я видел его.", convert("ru", "Я видел его точка"))
    assertEquals("сайт точка ру", convert("ru", "сайт точка ру"))
    assertEquals("Эта точка важна", convert("ru", "Эта точка важна"))
  }

  @Test
  fun ukrainian() {
    assertEquals("Привіт, як справи?", convert("uk", "Привіт кома як справи знак питання"))
    assertEquals("Так. Ні", convert("uk", "Так крапка ні"))
  }

  @Test
  fun polish() {
    assertEquals("Cześć, co słychać?", convert("pl", "Cześć przecinek co słychać znak zapytania"))
    assertEquals("kropka nad i", convert("pl", "kropka nad i"))
    assertEquals("Tak. Nie", convert("pl", "Tak kropka nie"))
  }

  @Test
  fun turkish() {
    assertEquals("Merhaba, nasılsın?", convert("tr", "Merhaba virgül nasılsın soru işareti"))
    assertEquals("Merhaba?", convert("tr", "Merhaba Soru İşareti"))
    // A Turkish capital i.
    assertEquals("Tamam. İyi", convert("tr", "Tamam nokta iyi"))
    assertEquals("bu nokta önemli", convert("tr", "bu nokta önemli"))
  }

  @Test
  fun dutch() {
    assertEquals("Hallo, hoe gaat het?", convert("nl", "Hallo komma hoe gaat het vraagteken"))
    assertEquals("het punt is", convert("nl", "het punt is"))
    assertEquals("Dat is een punt", convert("nl", "Dat is een punt"))
  }

  @Test
  fun normalizedWordsIgnoreCaseAccentsAndApostropheShape() {
    assertEquals("interrogacion", SpokenPunctuation.normalize("Interrogación"))
    assertEquals("d'interrogation", SpokenPunctuation.normalize("d’interrogation"))
    assertEquals("isareti", SpokenPunctuation.normalize("İşareti"))
    assertEquals("isareti", SpokenPunctuation.normalize("işareti"))
  }
}
