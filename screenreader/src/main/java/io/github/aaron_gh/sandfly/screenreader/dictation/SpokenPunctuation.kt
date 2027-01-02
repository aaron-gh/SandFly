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

import java.text.Normalizer
import java.util.Locale

/**
 * Convert spoken punctuation: Whisper, GigaAM and Parakeet type spoken punctuation, such as "comma"
 * or "new line", as words. This replaces those words with the marks, by a table for the language of
 * the dictation, with the spacing of the marks, and with a capital letter after the end of a
 * sentence. Only whole words are replaced, and not where the word is used as a noun, such as "a
 * period of time" or "el punto de vista". A mark that the engine put beside the spoken mark, such as
 * the comma in "comma,", is dropped. Languages without a table are left unchanged.
 */
object SpokenPunctuation {
  /** How a mark joins the text around it. */
  internal enum class Kind {
    /** After a word, without a space before it, and with one after it: , . ? ! : ; ) */
    CLOSING,
    /** Before a word, with a space before it, and without one after it: ( ¿ ¡ */
    OPENING,
    /** A line break, without spaces around it. */
    BREAK,
    /** A decimal comma between two numbers, without spaces around it: 3,5. */
    JOINING,
  }

  internal class Mark(val text: String, val kind: Kind, val endsSentence: Boolean = false)

  private val COMMA = Mark(",", Kind.CLOSING)
  private val PERIOD = Mark(".", Kind.CLOSING, endsSentence = true)
  private val QUESTION = Mark("?", Kind.CLOSING, endsSentence = true)
  private val EXCLAMATION = Mark("!", Kind.CLOSING, endsSentence = true)
  private val COLON = Mark(":", Kind.CLOSING)
  private val SEMICOLON = Mark(";", Kind.CLOSING)
  private val CLOSE_PARENTHESIS = Mark(")", Kind.CLOSING)
  private val OPEN_PARENTHESIS = Mark("(", Kind.OPENING)
  private val OPEN_QUESTION = Mark("¿", Kind.OPENING)
  private val OPEN_EXCLAMATION = Mark("¡", Kind.OPENING)
  private val NEW_LINE = Mark("\n", Kind.BREAK, endsSentence = true)
  private val NEW_PARAGRAPH = Mark("\n\n", Kind.BREAK, endsSentence = true)
  private val DECIMAL_COMMA = Mark(",", Kind.JOINING)

  /**
   * Spoken [words], normalized, that become [marks], except right after a word in [notAfter] or
   * right before a word in [notBefore]. A word in those sets that ends with an apostrophe, such as
   * "d'", also matches the words that start with it.
   */
  internal class Phrase(
    val words: List<String>,
    val marks: List<Mark>,
    val notAfter: Set<String>,
    val notBefore: Set<String>,
  ) {
    /** A spoken period before a number, such as "Punkt 8 Uhr", is a word. */
    val notBeforeNumber: Boolean = marks.size == 1 && marks[0] === PERIOD
    /** A spoken comma between two numbers is a decimal comma in [Table.decimalComma] languages. */
    val isComma: Boolean = marks.size == 1 && marks[0] === COMMA
  }

  /**
   * The spoken punctuation of a language, [phrases] longest first. [spaceBeforeHighMarks] puts a
   * space before ; : ! and ?, as French does. [decimalComma] makes a spoken comma between two
   * numbers a decimal comma.
   */
  internal class Table(
    val phrases: List<Phrase>,
    val spaceBeforeHighMarks: Boolean,
    val decimalComma: Boolean,
  )

  private class TableBuilder(determiners: String) {
    private val determiners = words(determiners)
    val phrases = mutableListOf<Phrase>()

    fun add(spoken: String, vararg marks: Mark, notAfter: String = "", notBefore: String = "") {
      phrases +=
        Phrase(
          spoken.split(' ').filter { it.isNotEmpty() }.map(::normalize),
          marks.toList(),
          determiners + words(notAfter),
          words(notBefore),
        )
    }

    private fun words(list: String): Set<String> =
      list.split(' ').filter { it.isNotEmpty() }.map(::normalize).toSet()
  }

  private fun table(
    determiners: String,
    spaceBeforeHighMarks: Boolean = false,
    decimalComma: Boolean = true,
    build: TableBuilder.() -> Unit,
  ): Table {
    val builder = TableBuilder(determiners).apply(build)
    return Table(
      builder.phrases.sortedByDescending { it.words.size },
      spaceBeforeHighMarks,
      decimalComma,
    )
  }

  /** The tables by ISO 639 language code, as [Locale.getLanguage] gives it. */
  private val TABLES: Map<String, Table> by lazy {
    mapOf(
      "en" to
        table(
          "a an the each every any no my your his its our their same",
          decimalComma = false,
        ) {
          add("comma", COMMA)
          add(
            "period",
            PERIOD,
            notAfter = "grace trial waiting time short long",
            notBefore = "of",
          )
          add("full stop", PERIOD)
          add("question mark", QUESTION)
          add("exclamation mark", EXCLAMATION)
          add("exclamation point", EXCLAMATION)
          add("colon", COLON)
          add("semicolon", SEMICOLON)
          add("new line", NEW_LINE, notBefore = "of")
          add("newline", NEW_LINE)
          add("new paragraph", NEW_PARAGRAPH)
          add("open parenthesis", OPEN_PARENTHESIS)
          add("open paren", OPEN_PARENTHESIS)
          add("close parenthesis", CLOSE_PARENTHESIS)
          add("close paren", CLOSE_PARENTHESIS)
        },
      "es" to
        table(
          "el la los las un una unos unas este esta ese esa aquel aquella cada cualquier mi tu su " +
            "nuestro nuestra"
        ) {
          // "Coma" is also a form of "comer": "que coma".
          add("coma", COMMA, notAfter = "en de que no se lo le les me te nos")
          add("punto", PERIOD, notAfter = "en cierto buen", notBefore = "de del com es")
          add("punto final", PERIOD)
          add("punto y seguido", PERIOD)
          add("punto y aparte", PERIOD, NEW_LINE)
          add("punto y coma", SEMICOLON)
          add("dos puntos", COLON, notBefore = "de más menos")
          add("signo de interrogación", QUESTION)
          add("cerrar interrogación", QUESTION)
          add("cierre de interrogación", QUESTION)
          add("abrir interrogación", OPEN_QUESTION)
          add("signo de exclamación", EXCLAMATION)
          add("signo de admiración", EXCLAMATION)
          add("cerrar exclamación", EXCLAMATION)
          add("cerrar admiración", EXCLAMATION)
          add("abrir exclamación", OPEN_EXCLAMATION)
          add("abrir admiración", OPEN_EXCLAMATION)
          add("nueva línea", NEW_LINE)
          add("nuevo renglón", NEW_LINE)
          add("nuevo párrafo", NEW_PARAGRAPH)
          add("abrir paréntesis", OPEN_PARENTHESIS)
          add("cerrar paréntesis", CLOSE_PARENTHESIS)
        },
      "de" to
        table(
          "der die das den dem des ein eine einen einem einer eines kein keine keinen keinem " +
            "dieser diesen diesem dieses jeder jeden jedem welcher welchen mein meinen sein seinen " +
            "ihr ihren am im zum vom beim"
        ) {
          add("Komma", COMMA)
          add("Punkt", PERIOD, notAfter = "für", notBefore = "für com de")
          add("Fragezeichen", QUESTION)
          add("Ausrufezeichen", EXCLAMATION)
          add("Ausrufungszeichen", EXCLAMATION)
          add("Doppelpunkt", COLON)
          add("Semikolon", SEMICOLON)
          add("Strichpunkt", SEMICOLON)
          add("neue Zeile", NEW_LINE)
          add("Zeilenumbruch", NEW_LINE)
          add("neuer Absatz", NEW_PARAGRAPH)
          add("Klammer auf", OPEN_PARENTHESIS)
          add("Klammer zu", CLOSE_PARENTHESIS)
        },
      "fr" to
        table(
          "le la les l' un une des ce cet cette ces mon ma ton ta son sa notre votre leur chaque " +
            "quel quelle au du",
          spaceBeforeHighMarks = true,
        ) {
          add("virgule", COMMA)
          add("point", PERIOD, notAfter = "à", notBefore = "de d' du des sur à où com fr")
          add("point final", PERIOD)
          add("point à la ligne", PERIOD, NEW_LINE)
          add("point d'interrogation", QUESTION)
          add("point d'exclamation", EXCLAMATION)
          add("deux points", COLON)
          add("deux-points", COLON)
          add("point-virgule", SEMICOLON)
          add("point virgule", SEMICOLON)
          add("à la ligne", NEW_LINE)
          add("retour à la ligne", NEW_LINE)
          add("nouvelle ligne", NEW_LINE)
          add("nouveau paragraphe", NEW_PARAGRAPH)
          add("ouvrir la parenthèse", OPEN_PARENTHESIS)
          add("ouvrez la parenthèse", OPEN_PARENTHESIS)
          add("ouvrir parenthèse", OPEN_PARENTHESIS)
          add("fermer la parenthèse", CLOSE_PARENTHESIS)
          add("fermez la parenthèse", CLOSE_PARENTHESIS)
          add("fermer parenthèse", CLOSE_PARENTHESIS)
        },
      "it" to
        table(
          "il lo la i gli le un uno una un' questo questa quel quello quella ogni nessun nessuno " +
            "mio mia tuo tua suo sua al allo alla del dello della nel nello nella sul sullo sulla " +
            "quale che"
        ) {
          add("virgola", COMMA)
          add(
            "punto",
            PERIOD,
            notAfter = "in",
            notBefore = "di del della dello dei degli delle d' com it",
          )
          add("punto fermo", PERIOD)
          add("punto e a capo", PERIOD, NEW_LINE)
          add("punto e virgola", SEMICOLON)
          add("due punti", COLON)
          add("punto interrogativo", QUESTION)
          add("punto esclamativo", EXCLAMATION)
          add("a capo", NEW_LINE, notBefore = "di del della dello dei degli delle dell'")
          add("nuova riga", NEW_LINE)
          add("nuovo paragrafo", NEW_PARAGRAPH)
          add("apri parentesi", OPEN_PARENTHESIS)
          add("aperta parentesi", OPEN_PARENTHESIS)
          add("chiudi parentesi", CLOSE_PARENTHESIS)
          add("chiusa parentesi", CLOSE_PARENTHESIS)
        },
      "pt" to
        table(
          "o a os as um uma uns umas este esta esse essa aquele aquela cada qualquer meu minha " +
            "seu sua nosso nossa no na do da ao pelo pela num numa"
        ) {
          add("vírgula", COMMA)
          add("ponto", PERIOD, notAfter = "em", notBefore = "de do da com br pt")
          add("ponto final", PERIOD)
          add("ponto e vírgula", SEMICOLON)
          add("dois pontos", COLON)
          add("ponto de interrogação", QUESTION)
          add("ponto de exclamação", EXCLAMATION)
          add("nova linha", NEW_LINE)
          add("novo parágrafo", NEW_PARAGRAPH)
          add("abre parênteses", OPEN_PARENTHESIS)
          add("abrir parênteses", OPEN_PARENTHESIS)
          add("abre parêntese", OPEN_PARENTHESIS)
          add("fecha parênteses", CLOSE_PARENTHESIS)
          add("fechar parênteses", CLOSE_PARENTHESIS)
          add("fecha parêntese", CLOSE_PARENTHESIS)
        },
      "ru" to
        table(
          "эта эту этой та ту той одна одну каждая каждую какая какую такая такую моя мою твоя " +
            "твою наша нашу ваша вашу любая любую"
        ) {
          add("запятая", COMMA)
          add(
            "точка",
            PERIOD,
            notBefore = "зрения опоры отсчёта доступа кипения замерзания невозврата росы ру ком рф",
          )
          add("точка с запятой", SEMICOLON)
          add("двоеточие", COLON)
          add("вопросительный знак", QUESTION)
          add("знак вопроса", QUESTION)
          add("восклицательный знак", EXCLAMATION)
          add("знак восклицания", EXCLAMATION)
          add("новая строка", NEW_LINE)
          add("с новой строки", NEW_LINE)
          add("новый абзац", NEW_PARAGRAPH)
          add("с нового абзаца", NEW_PARAGRAPH)
          add("открыть скобку", OPEN_PARENTHESIS)
          add("открыть скобки", OPEN_PARENTHESIS)
          add("закрыть скобку", CLOSE_PARENTHESIS)
          add("закрыть скобки", CLOSE_PARENTHESIS)
        },
      "uk" to
        table(
          "ця цю цієї та ту тієї одна одну кожна кожну яка яку така таку моя мою твоя твою наша " +
            "нашу ваша вашу"
        ) {
          add("кома", COMMA)
          add("крапка", PERIOD, notBefore = "ком юа уа")
          add("крапка з комою", SEMICOLON)
          add("двокрапка", COLON)
          add("знак питання", QUESTION)
          add("знак оклику", EXCLAMATION)
          add("новий рядок", NEW_LINE)
          add("з нового рядка", NEW_LINE)
          add("новий абзац", NEW_PARAGRAPH)
          add("з нового абзацу", NEW_PARAGRAPH)
          add("відкрити дужку", OPEN_PARENTHESIS)
          add("закрити дужку", CLOSE_PARENTHESIS)
        },
      "pl" to
        table(
          "ta ten tę tej jedna jeden każda każdy która który jaka jaki moja mój twoja nasza wasza"
        ) {
          add("przecinek", COMMA)
          add("kropka", PERIOD, notBefore = "nad pl com")
          add("średnik", SEMICOLON)
          add("dwukropek", COLON)
          add("znak zapytania", QUESTION)
          add("pytajnik", QUESTION)
          add("wykrzyknik", EXCLAMATION)
          add("znak wykrzyknika", EXCLAMATION)
          add("nowa linia", NEW_LINE)
          add("nowy wiersz", NEW_LINE)
          add("nowa linijka", NEW_LINE)
          add("nowy akapit", NEW_PARAGRAPH)
          add("otwórz nawias", OPEN_PARENTHESIS)
          add("zamknij nawias", CLOSE_PARENTHESIS)
        },
      "tr" to
        table("bu şu o bir her hangi hiçbir") {
          add("virgül", COMMA)
          add("nokta", PERIOD, notBefore = "com tr net org")
          add("noktalı virgül", SEMICOLON)
          add("iki nokta üst üste", COLON)
          add("soru işareti", QUESTION)
          add("ünlem işareti", EXCLAMATION)
          add("yeni satır", NEW_LINE)
          add("yeni paragraf", NEW_PARAGRAPH)
          add("parantez aç", OPEN_PARENTHESIS)
          add("parantez kapat", CLOSE_PARENTHESIS)
        },
      "nl" to
        table(
          // Not "het", which is also "it": "hoe gaat het vraagteken".
          "de een dit deze elk elke ieder iedere geen mijn jouw zijn ons onze hun welk welke"
        ) {
          add("komma", COMMA, notAfter = "het")
          add("punt", PERIOD, notAfter = "het", notBefore = "van voor nl com")
          add("vraagteken", QUESTION)
          add("uitroepteken", EXCLAMATION)
          add("dubbele punt", COLON)
          add("puntkomma", SEMICOLON)
          add("nieuwe regel", NEW_LINE)
          add("nieuwe alinea", NEW_PARAGRAPH)
          add("haakje openen", OPEN_PARENTHESIS)
          add("haakje sluiten", CLOSE_PARENTHESIS)
        },
    )
  }

  /** Whether [language], an ISO 639 code, has a table. */
  fun hasTable(language: String): Boolean = language in TABLES

  /** A word, or words joined by an apostrophe or hyphen, such as "don't" or "point-virgule". */
  private val WORD = Regex("[\\p{L}\\p{M}\\p{N}]+(?:['’\\-][\\p{L}\\p{M}\\p{N}]+)*")

  /** Marks that engines put in themselves, which give way to a spoken mark beside them. */
  private const val ENGINE_MARKS = ".,;:!?…"

  /** Marks that get a space before them with [Table.spaceBeforeHighMarks]. */
  private const val HIGH_MARKS = ";:!?"

  /** Characters after a closing mark that need no space between. */
  private const val NO_SPACE_BEFORE = ")]}”’»"

  /** [word] lower case, without accents, with ’ as ', for matching. */
  internal fun normalize(word: String): String {
    val lower = word.lowercase(Locale.ROOT).replace('’', '\'').replace('ı', 'i')
    return Normalizer.normalize(lower, Normalizer.Form.NFD)
      .filter { Character.getType(it) != Character.NON_SPACING_MARK.toInt() }
  }

  /**
   * [text] with its spoken punctuation in [locale]'s language replaced with the marks, or [text]
   * itself when it has none or the language has no table.
   */
  fun convert(text: String, locale: Locale): String {
    val table = TABLES[locale.language] ?: return text
    val tokens = WORD.findAll(text).toList()
    if (tokens.isEmpty()) return text
    val words = tokens.map { normalize(it.value) }
    // Whether tokens i and i + 1 have only white space between them.
    val adjacent = BooleanArray(tokens.size) { i ->
      i + 1 < tokens.size &&
        (tokens[i].range.last + 1 until tokens[i + 1].range.first).all { text[it].isWhitespace() }
    }
    val isNumber = { i: Int -> tokens[i].value.all(Char::isDigit) }
    val wordBefore = { i: Int -> if (i > 0 && adjacent[i - 1]) words[i - 1] else null }
    val wordAfter = { i: Int -> if (i < tokens.size && adjacent[i - 1]) words[i] else null }

    class Hit(val first: Int, val last: Int, val marks: List<Mark>)
    val hits = mutableListOf<Hit>()
    var i = 0
    while (i < tokens.size) {
      val phrase =
        table.phrases.firstOrNull { phrase ->
          val n = phrase.words.size
          if (i + n > tokens.size) return@firstOrNull false
          for (k in 0 until n) {
            if (words[i + k] != phrase.words[k]) return@firstOrNull false
            if (k < n - 1 && !adjacent[i + k]) return@firstOrNull false
          }
          val before = wordBefore(i)
          val after = wordAfter(i + n)
          !(before != null && inSet(before, phrase.notAfter)) &&
            !(after != null && inSet(after, phrase.notBefore)) &&
            !(phrase.notBeforeNumber && after != null && isNumber(i + n))
        }
      if (phrase == null) {
        i++
        continue
      }
      val last = i + phrase.words.size - 1
      val decimal =
        phrase.isComma &&
          table.decimalComma &&
          i > 0 &&
          adjacent[i - 1] &&
          isNumber(i - 1) &&
          last + 1 < tokens.size &&
          adjacent[last] &&
          isNumber(last + 1)
      hits += Hit(i, last, if (decimal) listOf(DECIMAL_COMMA) else phrase.marks)
      i = last + 1
    }
    if (hits.isEmpty()) return text

    val out = Writer(table, locale)
    var position = 0
    for (hit in hits) {
      out.text(text.substring(position, tokens[hit.first].range.first))
      hit.marks.forEach(out::mark)
      position = tokens[hit.last].range.last + 1
    }
    out.text(text.substring(position))
    return out.toString()
  }

  private fun inSet(word: String, set: Set<String>): Boolean =
    word in set || set.any { it.endsWith('\'') && word.startsWith(it) }

  /** Puts text and marks together with the spacing of the marks. */
  private class Writer(private val table: Table, private val locale: Locale) {
    private val out = StringBuilder()
    /** The end of the last mark; the engine's marks before it stay. */
    private var markEnd = 0
    /** The spoken mark just written, until text follows it. */
    private var after: Mark? = null
    /** Whether the next word starts a sentence. */
    private var capitalize = false

    fun text(part: String) {
      var text = part
      val mark = after
      if (mark != null) {
        // The engine's own mark after a spoken one, as in "comma,", is the same mark.
        text = text.trimStart { it.isWhitespace() || it in ENGINE_MARKS }
        if (text.isEmpty()) return
        if (mark.kind == Kind.CLOSING && text[0] !in NO_SPACE_BEFORE) out.append(' ')
        after = null
      }
      if (capitalize) {
        val first = WORD.find(text)
        if (first != null) {
          capitalize = false
          val word = first.value
          // Words with capitals of their own, such as "iPhone", stay as they are.
          if (word[0].isLowerCase() && word.none { it.isUpperCase() }) {
            val index = first.range.first
            text = text.substring(0, index) + word[0].titlecase(locale) + text.substring(index + 1)
          }
        }
      }
      out.append(text)
    }

    fun mark(mark: Mark) {
      when (mark.kind) {
        Kind.CLOSING,
        Kind.JOINING -> {
          // Spaces before the mark, and a mark that the engine put there, give way to it.
          while (out.length > markEnd) {
            val last = out[out.length - 1]
            if ((last.isWhitespace() && last != '\n') || last in ENGINE_MARKS) {
              out.setLength(out.length - 1)
            } else {
              break
            }
          }
          if (
            mark.kind == Kind.CLOSING &&
              table.spaceBeforeHighMarks &&
              mark.text in HIGH_MARKS &&
              out.isNotEmpty() &&
              !out[out.length - 1].isWhitespace()
          ) {
            out.append(' ')
          }
        }
        Kind.OPENING -> {
          trimSpaces()
          if (out.isNotEmpty() && !out[out.length - 1].isWhitespace() && after?.kind != Kind.OPENING) {
            out.append(' ')
          }
        }
        Kind.BREAK -> trimSpaces()
      }
      out.append(mark.text)
      markEnd = out.length
      after = mark
      if (mark.endsSentence) capitalize = true
    }

    /** Removes the spaces at the end, but not line breaks. */
    private fun trimSpaces() {
      while (out.length > markEnd && out[out.length - 1].let { it.isWhitespace() && it != '\n' }) {
        out.setLength(out.length - 1)
      }
    }

    override fun toString(): String = out.toString()
  }
}
