/* Copyright 2026 SandFly contributors. Licensed under the Apache License, Version 2.0. */
package io.github.aaron_gh.sandfly.utils.math

/**
 * Writes a [MathNode] in Nemeth Code, as Unicode braille. Covers numbers, letters, Greek letters,
 * operators and comparison signs, simple and complex fractions, level indicators for scripts,
 * radicals, modified expressions (bars, hats, arrows, and limits of sums), grouping symbols,
 * function names, mixed numbers and enclosed lists, following the examples of the BANA Nemeth Code
 * book. A braille display has one line, so a matrix is written row after row, each row between
 * enlarged grouping symbols, as the rows of the spatial layout read one after another.
 */
object NemethWriter {
  private const val SPACE = '\u2800'
  private const val NUMERIC = "\u283c"
  private const val CAPITAL = "\u2820"
  private const val GREEK = "\u2828"
  private const val ENGLISH_LETTER = "\u2830"
  private const val SUPERSCRIPT = "\u2818"
  private const val SUBSCRIPT = "\u2830"
  private const val BASELINE = "\u2810"
  private const val DECIMAL = "\u2828"
  private const val MULTIPURPOSE = "\u2810"
  private const val DIRECTLY_OVER = "\u2823"
  private const val DIRECTLY_UNDER = "\u2829"
  private const val TERMINATOR = "\u283b"
  private const val RADICAL = "\u281c"
  private const val INDEX_OF_RADICAL = "\u2823"
  private const val FRACTION_OPEN = "\u2839"
  private const val FRACTION_LINE = "\u280c"
  private const val FRACTION_CLOSE = "\u283c"
  private const val COMPLEX = "\u2820"

  /** Lower-cell digits, 0 to 9. */
  private const val DIGITS = "\u2834\u2802\u2806\u2812\u2832\u2822\u2816\u2836\u2826\u2814"

  /** Letters a to z. */
  internal const val LETTERS =
    "\u2801\u2803\u2809\u2819\u2811\u280b\u281b\u2813\u280a\u281a\u2805\u2807\u280d" +
      "\u281d\u2815\u280f\u281f\u2817\u280e\u281e\u2825\u2827\u283a\u282d\u283d\u2835"

  /** Greek letters, in [MathSymbols.GREEK_LOWER] order, by the letter after the Greek indicator. */
  internal const val GREEK_LETTERS =
    "\u2801\u2803\u281b\u2819\u2811\u2835\u2831\u2839\u280a\u2805\u2807\u280d" +
      "\u281d\u282d\u2815\u280f\u2817\u280e\u281e\u2825\u280b\u282f\u283d\u283a"

  /** Signs of operation, written without spaces. */
  internal val OPERATORS =
    mapOf(
      "+" to "\u282c",
      "-" to "\u2824",
      MathSymbols.MINUS to "\u2824",
      "\u00d7" to "\u2808\u2821",
      "\u00b7" to "\u2821",
      "\u22c5" to "\u2821",
      "*" to "\u2808\u2821",
      "\u00f7" to "\u2828\u280c",
      "/" to "\u2838\u280c",
      "\u00b1" to "\u282c\u2824",
      "\u2213" to "\u2824\u282c",
      "\u221e" to "\u2820\u283f",
      "\u2202" to "\u2808\u2819",
      "\u2207" to "\u2828\u282b",
      "\u222a" to "\u2829\u2816",
      "\u2229" to "\u2828\u2816",
      "\u2205" to "\u2838\u2834",
      "!" to "\u282f",
      "%" to "\u2808\u2834",
      "\u00b0" to "\u2818\u2828\u2821",
      MathSymbols.PRIME to "\u2804",
      "\u2032\u2032" to "\u2804\u2804",
      "\u2026" to "\u2804\u2804\u2804",
      "\u22ef" to "\u2804\u2804\u2804",
      "\u2220" to "\u282b\u282a",
      "\u25b3" to "\u282b\u281e",
      "\u2211" to "\u2828\u2820\u280e",
      "\u220f" to "\u2828\u2820\u280f",
      "\u222b" to "\u282e",
      "\u222c" to "\u282e\u282e",
      "\u222d" to "\u282e\u282e\u282e",
      "\u222e" to "\u282e\u2808\u2821",
      "\u2200" to "\u2808\u2801",
      "\u2203" to "\u2808\u2811",
      "\u00ac" to "\u2808\u281c",
      "\u2227" to "\u2808\u2829",
      "\u2228" to "\u2808\u282c",
      "\u2218" to "\u282b\u2821",
      "(" to "\u2837",
      ")" to "\u283e",
      "[" to "\u2808\u2837",
      "]" to "\u2808\u283e",
      "{" to "\u2828\u2837",
      "}" to "\u2828\u283e",
      "|" to "\u2833",
      "\u2016" to "\u2833\u2833",
      "\u27e8" to "\u2828\u282a",
      "\u27e9" to "\u2828\u2815",
      "\u230a" to "\u2808\u2837",
      "\u230b" to "\u2808\u283e",
      "\u2308" to "\u2808\u2837",
      "\u2309" to "\u2808\u283e",
      "," to "\u2820",
      ":" to "\u2838\u2831",
      ";" to "\u2838\u2806",
    )

  /** Signs of comparison, written with a space on each side. */
  internal val COMPARISONS =
    mapOf(
      "=" to "\u2828\u2805",
      "\u2260" to "\u280c\u2828\u2805",
      "<" to "\u2810\u2805",
      ">" to "\u2828\u2802",
      "\u2264" to "\u2810\u2805\u2831",
      "\u2265" to "\u2828\u2802\u2831",
      "\u2248" to "\u2808\u2831\u2808\u2831",
      "\u2261" to "\u2838\u2807",
      "\u223c" to "\u2808\u2831",
      "\u2245" to "\u2808\u2831\u2828\u2805",
      "\u221d" to "\u2838\u283f",
      "\u2208" to "\u2808\u2811",
      "\u2209" to "\u280c\u2808\u2811",
      "\u2282" to "\u2838\u2810\u2805",
      "\u2286" to "\u2838\u2810\u2805\u2831",
      "\u2283" to "\u2838\u2828\u2802",
      "\u2287" to "\u2838\u2828\u2802\u2831",
      "\u2192" to "\u282b\u2815",
      "\u2190" to "\u282b\u282a",
      "\u2194" to "\u282b\u282a\u2812\u2812\u2815",
      "\u21d2" to "\u282b\u2836\u2836\u2815",
      "\u21d4" to "\u282b\u282a\u2836\u2836\u2815",
      "\u21a6" to "\u282b\u2833\u2812\u2812\u2815",
      "\u21cc" to "\u282b\u282a\u2812\u2812\u2815",
      "\u2223" to "\u2833",
      "\u22a5" to "\u282b\u280f",
      "\u2225" to "\u282b\u2807",
      ":=" to "\u2838\u2831\u2828\u2805",
      "\u2234" to "\u2820\u2821",
      "\u2235" to "\u2808\u280c",
    )

  /** Modifiers above or below, by accent character. */
  private val MODIFIERS =
    mapOf(
      MathSymbols.BAR to "\u2831",
      MathSymbols.HAT to "\u2818\u2805",
      MathSymbols.VECTOR to "\u282b\u2815",
      MathSymbols.DOT to "\u2821",
      MathSymbols.DOUBLE_DOT to "\u2821\u2821",
      MathSymbols.TILDE to "\u2808\u2831",
      MathSymbols.UNDERLINE to "\u2831",
    )

  fun write(node: MathNode): String = write(node, null)

  /**
   * [node] in Nemeth, with the first and last cells of [highlight], a part of it, marked with
   * dots 7 and 8, as MathCAT marks the part being explored.
   */
  fun write(node: MathNode, highlight: MathNode?): String {
    val out = Writer()
    out.highlight = highlight
    out.node(node, level = "")
    return out.result(MathBrailleMarks.mark(out.sb.toString(), out.marks))
  }

  /** What was written last, for the indicators that depend on it. */
  private enum class Last { START, SPACE, LETTER, NUMERIC_SUBSCRIPT, DIGIT, OPERATION, OTHER }

  /** Signs of operation, which take a dot 5 between two of them, as in +−5. */
  private val OPERATION_SIGNS =
    setOf("+", "-", MathSymbols.MINUS, "±", "∓", "×", "·", "⋅", "÷")

  /** Enlarged grouping symbols for matrices, by bracket. */
  internal val ENLARGED =
    mapOf(
      "(" to "⠠⠷",
      ")" to "⠠⠾",
      "[" to "⠠⠈⠷",
      "]" to "⠠⠈⠾",
      "{" to "⠠⠨⠷",
      "}" to "⠠⠨⠾",
      "|" to "⠠⠳",
      "‖" to "⠠⠳⠳",
    )

  private class Writer {
    val sb = StringBuilder()
    var last = Last.START

    /** Inside an enclosed list, where numerals take no numeric indicator. */
    var inList = false

    /** At the start of a row of a matrix, where a numeral takes the numeric indicator. */
    var rowStart = false

    /** How many radicals the current one is inside. */
    var radicalDepth = 0

    /** [cells], the marked output, with runs of spaces made one and no space at the ends. */
    fun result(cells: String): String {
      pendingLevel = null
      var text = cells.replace(Regex("\u2800+"), "\u2800").trim(SPACE)
      // A single letter standing alone takes the English-letter indicator.
      if (text.length == 1 && text[0] in LETTERS) text = ENGLISH_LETTER + text
      return text
    }

    /** Whether a numeral written next needs the numeric indicator. */
    fun atNumericPosition(): Boolean {
      if (inList) return false
      if (sb.isEmpty() || sb.last() == SPACE) return true
      // After a minus sign that starts the expression or follows a space.
      if (sb.last() == '⠤' && (sb.length == 1 || sb[sb.length - 2] == SPACE)) return true
      return false
    }

    fun space() {
      if (sb.isNotEmpty() && sb.last() != SPACE) sb.append(SPACE)
      last = Last.SPACE
    }

    /** The level to return to after a script, written before whatever comes next on it. */
    var pendingLevel: String? = null

    /** Writes the indicator for the level after a script, before more on that level. */
    fun flushLevel() {
      val level = pendingLevel ?: return
      pendingLevel = null
      sb.append(level.ifEmpty { BASELINE })
      last = Last.OTHER
    }

    var highlight: MathNode? = null

    /** Positions of the highlighted part, with marks where the result cuts spaces. */
    val marks = MathBrailleMarks()

    fun node(node: MathNode, level: String) {
      if (node === highlight) {
        marks.start(sb)
        nodeUnmarked(node, level)
        marks.end(sb)
      } else {
        nodeUnmarked(node, level)
      }
    }

    private fun nodeUnmarked(node: MathNode, level: String) {
      if (node !is MathNode.Row && node !is MathNode.Num && !node.isMinus()) rowStart = false
      if (pendingLevel != null) {
        val invisible = node is MathNode.Op && node.text in MathSymbols.INVISIBLE
        val comparison = node is MathNode.Op && node.text in COMPARISONS
        when {
          // A space before a comparison sign returns to the base line.
          comparison -> pendingLevel = null
          node is MathNode.Row || invisible -> {}
          else -> flushLevel()
        }
      }
      when (node) {
        is MathNode.Row -> row(node.children, level)
        is MathNode.Num -> number(node.text, level)
        is MathNode.Ident -> ident(node.text)
        is MathNode.Op -> op(node.text, level)
        is MathNode.Text -> text(node.text)
        is MathNode.Frac -> fraction(node, level)
        is MathNode.Root -> root(node, level)
        is MathNode.Scripts -> scripts(node, level)
        is MathNode.UnderOver -> underOver(node, level)
        is MathNode.Fenced -> fenced(node, level)
        is MathNode.Table -> table(node, level, null)
        is MathNode.Chem -> node(node.body, level)
        is MathNode.Unit -> {
          // Units are written after a space, as abbreviations.
          if (last == Last.DIGIT) space()
          for (c in node.symbol) {
            val sign = OPERATORS[c.toString()]
            if (sign != null && !c.isLetter()) sb.append(sign) else letter(c)
          }
          last = Last.OTHER
        }
        is MathNode.Styled -> {
          when (node.style) {
            // Boldface type indicator.
            MathNode.Style.BOLD -> sb.append("\u2838")
            // Script type indicator.
            MathNode.Style.SCRIPT -> sb.append("\u2808")
            MathNode.Style.FRAKTUR -> {}
          }
          node(node.body, level)
        }
      }
    }

    fun row(items: List<MathNode>, level: String) {
      var i = 0
      while (i < items.size) {
        val item = items[i]
        val previous = items.getOrNull(i - 1)
        val next = items.getOrNull(i + 1)
        if (level.isEmpty() && needsEnglishLetterIndicator(item, previous, next)) {
          flushLevel()
          sb.append(ENGLISH_LETTER)
        }
        node(item, level)
        if (isMixedNumber(item, next)) {
          mixedFraction(next as MathNode.Frac)
          i += 2
          continue
        }
        // Abbreviated function names are followed by a space, which keeps the level.
        if (isFunction(item) && next != null &&
          !(next is MathNode.Op && next.text in MathSymbols.INVISIBLE && i + 2 >= items.size)) {
          space()
          pendingLevel = null
        }
        i++
      }
    }

    /**
     * A single letter standing alone in a list, as in "n, n1": between the start or a comma and
     * the end or a comma, but not when grouping symbols touch it on both sides.
     */
    private fun needsEnglishLetterIndicator(
      item: MathNode,
      previous: MathNode?,
      next: MathNode?,
    ): Boolean {
      if (item !is MathNode.Ident || item.text.length != 1 || item.text[0].lowercaseChar() !in 'a'..'z') {
        return false
      }
      val afterBoundary = previous == null || previous is MathNode.Op && previous.text == ","
      val beforeBoundary = next == null || next is MathNode.Op && next.text == ","
      // Alone, the letter takes it in result(); between grouping symbols, not at all.
      return afterBoundary && beforeBoundary && !(previous == null && next == null)
    }

    private fun isMixedNumber(item: MathNode, next: MathNode?): Boolean =
      item is MathNode.Num && item.text.all { it.isDigit() } && next is MathNode.Frac &&
        (next.num as? MathNode.Num)?.text?.all { it.isDigit() } == true &&
        (next.den as? MathNode.Num)?.text?.all { it.isDigit() } == true

    /** The fraction of a mixed number: ⠸⠹ 3 ⠌ 8 ⠸⠼. */
    private fun mixedFraction(fraction: MathNode.Frac) {
      sb.append("⠸").append(FRACTION_OPEN)
      digits((fraction.num as MathNode.Num).text)
      sb.append(FRACTION_LINE)
      digits((fraction.den as MathNode.Num).text)
      sb.append("⠸").append(FRACTION_CLOSE)
      last = Last.OTHER
    }

    private fun isFunction(item: MathNode): Boolean =
      item is MathNode.Ident && item.text in MathSymbols.FUNCTIONS ||
        item is MathNode.Scripts && (item.base as? MathNode.Ident)?.text in MathSymbols.FUNCTIONS ||
        item is MathNode.UnderOver &&
        (item.base as? MathNode.Ident)?.text in MathSymbols.FUNCTIONS

    private fun digits(text: String) {
      for (c in text) {
        when {
          c.isDigit() -> sb.append(DIGITS[c - '0'])
          c == '.' -> sb.append(DECIMAL)
          c == ',' -> sb.append('⠠')
          else -> sb.append(c)
        }
      }
    }

    fun number(text: String, level: String) {
      // x5: a numeral after a letter would read as its subscript.
      if (level.isEmpty() && (last == Last.LETTER || last == Last.NUMERIC_SUBSCRIPT)) {
        sb.append(BASELINE)
      } else if (rowStart || atNumericPosition()) {
        sb.append(NUMERIC)
      }
      rowStart = false
      digits(text)
      last = Last.DIGIT
    }

    fun ident(text: String) {
      for (c in text) letter(c)
      last = if (text.length == 1) Last.LETTER else Last.OTHER
    }

    fun letter(c: Char) {
      val lower = c.lowercaseChar()
      when {
        lower in 'a'..'z' -> {
          if (c.isUpperCase()) sb.append(CAPITAL)
          sb.append(LETTERS[lower - 'a'])
        }
        MathSymbols.GREEK_LOWER.indexOf(lower) >= 0 -> {
          sb.append(GREEK)
          if (c.isUpperCase()) sb.append(CAPITAL)
          sb.append(GREEK_LETTERS[MathSymbols.GREEK_LOWER.indexOf(lower)])
        }
        c == 'ς' -> sb.append(GREEK).append(GREEK_LETTERS[MathSymbols.GREEK_LOWER.indexOf('σ')])
        else -> {
          val doubleStruck = MathSymbols.DOUBLE_STRUCK.entries.firstOrNull { it.value == c.toString() }
          if (doubleStruck != null) {
            // Boldface type indicator and capital letter.
            sb.append("⠸⠠").append(LETTERS[doubleStruck.key.lowercaseChar() - 'a'])
          } else {
            sb.append(c)
          }
        }
      }
    }

    fun op(text: String, level: String) {
      if (text in MathSymbols.INVISIBLE) return
      COMPARISONS[text]?.let {
        space()
        sb.append(it)
        space()
        return
      }
      if (text == ",") {
        if (level.isNotEmpty()) {
          // In a script, the contracted comma, without a space.
          sb.append('⠪')
          last = Last.OTHER
        } else {
          sb.append('⠠')
          space()
        }
        return
      }
      val operation = text in OPERATION_SIGNS
      // −3+−5: a dot 5 between two signs of operation.
      if (operation && last == Last.OPERATION) sb.append(BASELINE)
      sb.append(OPERATORS[text] ?: text)
      last = if (operation) Last.OPERATION else Last.OTHER
    }

    fun text(text: String) {
      space()
      for (c in text) {
        if (c == ' ') sb.append(SPACE) else letter(c)
      }
      space()
    }

    /** Fraction order: 0 for a simple fraction, 1 when it contains a fraction, and so on. */
    fun fractionOrder(node: MathNode): Int =
      when (node) {
        is MathNode.Frac -> 1 + maxOf(innerOrder(node.num), innerOrder(node.den))
        else -> 0
      }

    private fun innerOrder(node: MathNode): Int =
      when (node) {
        is MathNode.Frac -> fractionOrder(node)
        is MathNode.Row -> node.children.maxOfOrNull { innerOrder(it) } ?: 0
        is MathNode.Fenced -> innerOrder(node.body)
        is MathNode.Root -> innerOrder(node.radicand)
        is MathNode.Scripts -> innerOrder(node.base)
        else -> 0
      }

    fun fraction(node: MathNode.Frac, level: String) {
      val prefix = COMPLEX.repeat(fractionOrder(node) - 1)
      sb.append(prefix).append(FRACTION_OPEN)
      last = Last.OTHER
      node(node.num, level)
      flushLevel()
      sb.append(prefix).append(FRACTION_LINE)
      last = Last.OTHER
      node(node.den, level)
      flushLevel()
      sb.append(prefix).append(FRACTION_CLOSE)
      last = Last.OTHER
    }

    fun root(node: MathNode.Root, level: String) {
      // A radical inside another has one dot 46 per radical around it.
      val nesting = "⠨".repeat(radicalDepth)
      val index = node.index
      if (index != null && !(index is MathNode.Num && index.text == "2")) {
        sb.append(nesting).append(INDEX_OF_RADICAL)
        last = Last.OTHER
        node(index, level)
        flushLevel()
        sb.append(RADICAL)
      } else {
        sb.append(nesting).append(RADICAL)
      }
      last = Last.OTHER
      radicalDepth++
      node(node.radicand, level)
      radicalDepth--
      flushLevel()
      sb.append(nesting).append(TERMINATOR)
      last = Last.OTHER
    }

    fun scripts(node: MathNode.Scripts, level: String) {
      val base = node.base
      val baseText = (base as? MathNode.Op)?.text ?: (base as? MathNode.Ident)?.text
      // Sums, products and limits take their limits below and above, as modified expressions.
      if ((baseText in MathSymbols.LARGE_OPERATORS && baseText !in MathSymbols.INTEGRALS ||
          baseText in MathSymbols.LIMIT_FUNCTIONS) && node.sub != null) {
        underOver(MathNode.UnderOver(base, node.sub, node.sup), level)
        return
      }
      if (base != MathNode.EMPTY) node(base, level)
      flushLevel()
      val sub = node.sub
      val sup = node.sup
      // A prime goes on the base line, before any level indicator.
      val (primes, rest) = splitPrimes(sup)
      if (primes > 0) sb.append("⠄".repeat(primes))
      var changed = false
      if (sub != null) {
        val numericSubscript = sub is MathNode.Num && sub.text.all { it.isDigit() } &&
          level.isEmpty() &&
          (base is MathNode.Ident &&
            (base.text.length == 1 || base.text in MathSymbols.FUNCTIONS || base.text.all { it.isLetter() }))
        if (numericSubscript) {
          // x1 and log10: a first-level numeric subscript needs no indicator.
          digits((sub as MathNode.Num).text)
          last = Last.NUMERIC_SUBSCRIPT
        } else {
          val newLevel = level + SUBSCRIPT
          sb.append(newLevel)
          last = Last.OTHER
          node(sub, newLevel)
          changed = true
        }
      }
      if (rest != null) {
        val newLevel = level + SUPERSCRIPT
        if (changed) pendingLevel = null
        sb.append(newLevel)
        last = Last.OTHER
        node(rest, newLevel)
        changed = true
      }
      if (changed) {
        pendingLevel = level
        last = Last.OTHER
      }
    }

    private fun splitPrimes(sup: MathNode?): Pair<Int, MathNode?> {
      if (sup == null) return 0 to null
      val items = sup.items
      val first = items.firstOrNull()
      if (first is MathNode.Op && first.text.isNotEmpty() &&
        first.text.all { it.toString() == MathSymbols.PRIME }) {
        val rest = items.drop(1)
        return first.text.length to (if (rest.isEmpty()) null else MathNode.row(rest))
      }
      return 0 to sup
    }

    fun underOver(node: MathNode.UnderOver, level: String) {
      val over = (node.over as? MathNode.Op)?.text?.let { MathSymbols.accent(it) }
      val base = node.base
      // x̄: a bar over a single letter or digit is written after it.
      if (node.under == null && over == MathSymbols.BAR &&
        (base is MathNode.Ident && base.text.length == 1 || base is MathNode.Num && base.text.length == 1)) {
        node(base, level)
        sb.append(MODIFIERS.getValue(MathSymbols.BAR))
        last = Last.OTHER
        return
      }
      sb.append(MULTIPURPOSE)
      last = Last.OTHER
      node(base, level)
      // What is under is written before what is over.
      node.under?.let { under ->
        flushLevel()
        sb.append(DIRECTLY_UNDER)
        last = Last.OTHER
        modifier(under, level)
      }
      node.over?.let { o ->
        flushLevel()
        sb.append(DIRECTLY_OVER)
        last = Last.OTHER
        modifier(o, level)
      }
      flushLevel()
      sb.append(TERMINATOR)
      last = Last.OTHER
    }

    private fun modifier(node: MathNode, level: String) {
      val accent = (node as? MathNode.Op)?.text?.let { MathSymbols.accent(it) }
      val cells = accent?.let { MODIFIERS[it] }
      if (cells != null) sb.append(cells) else node(node, level)
    }

    fun fenced(node: MathNode.Fenced, level: String) {
      val body = node.body
      if (body is MathNode.Table) {
        table(body, level, node)
        return
      }
      op(node.open, level)
      last = Last.OTHER
      // An enclosed list: items separated by commas, with no comparison sign.
      val items = body.items
      val list = items.any { it is MathNode.Op && it.text == "," } &&
        items.none { it is MathNode.Op && it.text in COMPARISONS }
      val wasList = inList
      inList = list
      if (body is MathNode.Row) row(body.children, level) else node(body, level)
      inList = wasList
      flushLevel()
      if (node.close.isNotEmpty()) op(node.close, level)
      last = Last.OTHER
    }

    /**
     * A matrix or table, row after row. Between brackets, each row of more than one is between
     * enlarged grouping symbols; a row of cases starts with an enlarged brace.
     */
    fun table(node: MathNode.Table, level: String, fence: MathNode.Fenced?) {
      val open = fence?.open
      val close = fence?.close
      val enlarged = node.rows.size > 1
      node.rows.forEachIndexed { r, row ->
        if (r > 0) sb.append(SPACE)
        if (open != null) {
          sb.append(if (enlarged) ENLARGED[open] ?: (OPERATORS[open] ?: open) else OPERATORS[open] ?: open)
          last = Last.OTHER
        }
        row.forEachIndexed { c, cell ->
          if (c > 0) space()
          // A row starts a braille line of the spatial layout: a numeral there takes the
          // numeric indicator, even after the enlarged grouping symbol.
          if (c == 0 && enlarged) rowStart = true
          node(cell, level)
          flushLevel()
        }
        if (!close.isNullOrEmpty()) {
          sb.append(if (enlarged) ENLARGED[close] ?: (OPERATORS[close] ?: close) else OPERATORS[close] ?: close)
          last = Last.OTHER
        }
      }
    }
  }
}
