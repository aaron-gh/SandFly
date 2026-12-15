/* Copyright 2026 SandFly contributors. Licensed under the Apache License, Version 2.0. */
package io.github.aaron_gh.sandfly.utils.math

/**
 * Reads Nemeth Code, as Unicode braille, into a [MathNode]: the same notation [NemethWriter]
 * writes. Comparison signs must have a space on each side, as Nemeth requires; cells it doesn't
 * know are kept as they are.
 */
object NemethReader {
  /**
   * Set in a text field's EditorInfo.privateImeOptions by a field that takes braille cells rather
   * than text, such as the math editor reading Nemeth: SandFly's braille keyboard types Unicode
   * braille there whatever its braille table is.
   */
  const val BRAILLE_CELLS_IME_OPTION = "io.github.aaron_gh.sandfly.brailleCells"

  const val MAX_LENGTH = 2000
  private const val MAX_DEPTH = 64

  private const val SPACE = '\u2800'
  private const val NUMERIC = '\u283c'
  private const val CAPITAL = '\u2820'
  private const val GREEK = '\u2828'
  private const val ENGLISH_LETTER = '\u2830'
  private const val SUPERSCRIPT = '\u2818'
  private const val SUBSCRIPT = '\u2830'
  private const val BASELINE = '\u2810'
  private const val FRACTION_OPEN = '\u2839'
  private const val FRACTION_LINE = '\u280c'
  private const val FRACTION_CLOSE = '\u283c'
  private const val RADICAL = '\u281c'
  private const val TERMINATOR = '\u283b'
  private const val DIRECTLY_OVER = '\u2823'
  private const val DIRECTLY_UNDER = '\u2829'
  private const val PRIME = '\u2804'
  private const val BAR = '\u2831'
  private const val CONTRACTED_COMMA = '\u282a'
  private const val MIXED_OPEN = "\u2838\u2839"
  private const val MIXED_CLOSE = "\u2838\u283c"


  private const val MAX_ROWS = 100

  /** Enlarged opening grouping symbols, longest first, and their closing symbols. */
  private val ENLARGED_OPENERS =
    listOf("[" to "]", "{" to "", "\u2016" to "\u2016", "(" to ")", "|" to "|")
      .sortedByDescending { NemethWriter.ENLARGED.getValue(it.first).length }
      .map { (open, close) -> open to close }

  private const val DIGITS = "\u2834\u2802\u2806\u2812\u2832\u2822\u2816\u2836\u2826\u2814"

  /** Whether [text] is Nemeth to read: braille cells and spaces only, with some cells. */
  fun isBraille(text: CharSequence): Boolean =
    text.any { it in '\u2801'..'\u283f' } &&
      text.all { it in '\u2800'..'\u283f' || it == ' ' || it == '\n' }

  fun parse(braille: String): MathNode {
    val text = braille.take(MAX_LENGTH).replace(' ', SPACE).replace('\n', SPACE)
    val reader = Reader(text)
    val items = ArrayList<MathNode>()
    while (!reader.atEnd()) {
      val before = reader.pos
      items.addAll(reader.level("", emptyList()).items)
      if (reader.pos == before) items.add(reader.unknown())
    }
    return MathNode.row(items).groupBrackets()
  }

  /** Operators, longest first, as cells. */
  private val OPERATORS: List<Pair<String, String>> =
    NemethWriter.OPERATORS.entries
      .filter { it.key !in setOf("-", "*", "\u22c5", ",", "\u2032\u2032", "\u22ef", "\u230a",
        "\u230b", "\u2308", "\u2309", "\u00b0", MathSymbols.PRIME) }
      .map { it.value to it.key }
      .sortedByDescending { it.first.length }

  private val COMPARISONS: List<Pair<String, String>> =
    NemethWriter.COMPARISONS.entries.map { it.value to it.key }.sortedByDescending { it.first.length }

  /** Modifier cells and the accents they stand for. */
  private val MODIFIERS =
    listOf(
      "\u282b\u2815" to MathSymbols.VECTOR,
      "\u2818\u2805" to MathSymbols.HAT,
      "\u2808\u2831" to MathSymbols.TILDE,
      "\u2821\u2821" to MathSymbols.DOUBLE_DOT,
      "\u2831" to MathSymbols.BAR,
      "\u2821" to MathSymbols.DOT,
    )

  private class Reader(val text: String) {
    var pos = 0
    var depth = 0

    fun atEnd() = pos >= text.length

    fun at(offset: Int = 0): Char = if (pos + offset < text.length) text[pos + offset] else '\u0000'

    fun startsWith(cells: String): Boolean = text.startsWith(cells, pos)

    fun unknown(): MathNode = MathNode.Text(text[pos++].toString())

    fun isLetterCell(c: Char) = NemethWriter.LETTERS.indexOf(c) >= 0

    fun isDigitCell(c: Char) = DIGITS.indexOf(c) >= 0

    /** The level indicator at the current position: ⠐ for the base line, or ⠘ and ⠰ cells. */
    fun levelIndicator(level: String): Pair<String, Int>? {
      if (at() == BASELINE && level.isNotEmpty()) return "" to 1
      var end = pos
      while (end < text.length && (text[end] == SUPERSCRIPT || text[end] == SUBSCRIPT)) end++
      if (end == pos) return null
      return text.substring(pos, end) to end - pos
    }

    /**
     * Items at [level] until a space returns to the base line, a shallower level indicator, or
     * one of [stops].
     */
    fun level(level: String, stops: List<String>): MathNode {
      val items = ArrayList<MathNode>()
      while (!atEnd()) {
        // ⠼ after a space is a numeric indicator, not the end of a fraction.
        if (!isNumericIndicator() && stops.any { startsWith(it) }) break
        val c = at()
        if (c == SPACE) {
          // The space after a function name keeps the level: e^{cos^2 x}.
          val afterFunction = isFunction(items.lastOrNull()) && comparisonAfterSpace() == null
          if (level.isNotEmpty() && !afterFunction) break
          pos++
          comparison()?.let { items.add(it) }
          continue
        }
        // ⠰ before a letter at the start is the English-letter indicator.
        val english = c == ENGLISH_LETTER && isLetterCell(at(1)) &&
          (items.isEmpty() || pos > 0 && text[pos - 1] == SPACE ||
            (items.last() as? MathNode.Op)?.text in MathNode.CLOSING_BRACKETS)
        val indicator = if (english) null else levelIndicator(level)
        if (indicator != null && (items.isNotEmpty() || indicator.first.length <= level.length)) {
          val (target, length) = indicator
          when {
            target == level -> {
              pos += length
              continue
            }
            target.length == level.length + 1 && target.startsWith(level) -> {
              pos += length
              val script = nested { this.level(target, stops) }
              val last = items.removeAt(items.size - 1)
              items.add(attach(last, script, sub = target.last() == SUBSCRIPT))
              // The baseline indicator that ends the script.
              if (level.isEmpty() && at() == BASELINE) pos++
              continue
            }
            else -> break
          }
        }
        if (english) pos++
        if (c == PRIME && items.isNotEmpty()) {
          var count = 0
          while (at() == PRIME) {
            pos++
            count++
          }
          val last = items.removeAt(items.size - 1)
          items.add(attach(last, MathNode.Op(MathSymbols.PRIME.repeat(count)), sub = false))
          continue
        }
        // Digits right after a letter: a numeric subscript, as in x1.
        if (isDigitCell(c) && items.lastOrNull().let {
            it is MathNode.Ident && (it.text.length == 1 || it.text in MathSymbols.FUNCTIONS)
          }) {
          val digits = StringBuilder()
          while (isDigitCell(at())) digits.append(DIGITS.indexOf(text[pos++]))
          val last = items.removeAt(items.size - 1)
          items.add(MathNode.Scripts(last, MathNode.Num(digits.toString()), null))
          continue
        }
        // x⠱: a bar over the single letter or digit before it.
        if (c == BAR && items.lastOrNull().let {
            it is MathNode.Ident && it.text.length == 1 || it is MathNode.Num && it.text.length == 1
          }) {
          pos++
          val last = items.removeAt(items.size - 1)
          items.add(MathNode.UnderOver(last, over = MathNode.Op(MathSymbols.BAR)))
          continue
        }
        val item = item(level, stops) ?: break
        items.add(item)
      }
      return MathNode.row(items)
    }

    /** Whether ⠼ here starts a numeral: at the start, after a space, or after a minus there. */
    private fun isNumericIndicator(): Boolean {
      if (at() != NUMERIC || !(isDigitCell(at(1)) || at(1) == GREEK && isDigitCell(at(2)))) {
        return false
      }
      val before = if (pos > 0) text[pos - 1] else SPACE
      if (before == SPACE) return true
      return before == '\u2824' && (pos < 2 || text[pos - 2] == SPACE)
    }

    private fun isFunction(item: MathNode?): Boolean =
      item is MathNode.Ident && item.text in MathSymbols.FUNCTIONS ||
        item is MathNode.Scripts && (item.base as? MathNode.Ident)?.text in MathSymbols.FUNCTIONS

    /** The comparison sign after the space here, if any, without reading it. */
    private fun comparisonAfterSpace(): String? {
      val start = pos + 1
      return COMPARISONS.firstOrNull { (cells, _) ->
        val end = start + cells.length
        text.startsWith(cells, start) && (end >= text.length || text[end] == SPACE)
      }?.second
    }

    private fun <T : MathNode> nested(read: () -> T): MathNode {
      if (depth >= MAX_DEPTH) return MathNode.EMPTY
      depth++
      val result = read()
      depth--
      return result
    }

    private fun attach(base: MathNode, script: MathNode, sub: Boolean): MathNode {
      if (base is MathNode.Scripts) {
        if (sub && base.sub == null) return MathNode.Scripts(base.base, script, base.sup)
        if (!sub && base.sup == null) return MathNode.Scripts(base.base, base.sub, script)
      }
      return if (sub) MathNode.Scripts(base, script, null) else MathNode.Scripts(base, null, script)
    }

    /** A comparison sign after a space, with the space after it read too. */
    private fun comparison(): MathNode? {
      for ((cells, symbol) in COMPARISONS) {
        val end = pos + cells.length
        if (startsWith(cells) && (end >= text.length || text[end] == SPACE)) {
          pos = end
          if (at() == SPACE) pos++
          return MathNode.Op(symbol)
        }
      }
      return null
    }

    fun item(level: String, stops: List<String>): MathNode? {
      val c = at()
      // Fractions: ⠹, or ⠠⠹ and so on for complex ones.
      var complex = 0
      while (at(complex) == CAPITAL) complex++
      if (at(complex) == FRACTION_OPEN) {
        pos += complex + 1
        return fraction(level, "\u2820".repeat(complex))
      }
      // A matrix between enlarged grouping symbols.
      ENLARGED_OPENERS.firstOrNull { startsWith(NemethWriter.ENLARGED.getValue(it.first)) }?.let {
        return matrix(level, it.first, it.second)
      }
      if (startsWith(MIXED_OPEN)) {
        pos += MIXED_OPEN.length
        return mixedFraction()
      }
      // Radicals inside radicals: ⠨⠜, or ⠨⠣ for one with an index.
      var nesting = 0
      while (at(nesting) == GREEK) nesting++
      if (nesting > 0 && (at(nesting) == RADICAL || at(nesting) == DIRECTLY_OVER)) {
        val prefix = "\u2828".repeat(nesting)
        pos += nesting
        var index: MathNode? = null
        if (at() == DIRECTLY_OVER) {
          pos++
          index = nested { level(level, listOf(RADICAL.toString())) }
        }
        if (at() == RADICAL) pos++
        return radical(level, prefix, index)
      }
      when {
        c == NUMERIC && (isDigitCell(at(1)) || at(1) == GREEK && isDigitCell(at(2))) -> {
          pos++
          return number()
        }
        c == CONTRACTED_COMMA && level.isNotEmpty() -> {
          pos++
          return MathNode.Op(",")
        }
        // A dot 5 between signs of operation, or between a letter and a numeral.
        c == BASELINE && (isDigitCell(at(1)) || at(1) == '\u2824' || at(1) == '\u282c') -> {
          pos++
          return if (isDigitCell(at())) number() else item(level, stops)
        }
        isDigitCell(c) -> return number()
        c == GREEK && isDigitCell(at(1)) -> return number()
        c == RADICAL -> {
          pos++
          return radical(level, "", null)
        }
        c == DIRECTLY_OVER -> {
          // Index of a radical: ⠣ index ⠜ radicand ⠻.
          pos++
          val index = nested { level(level, listOf(RADICAL.toString())) }
          if (at() == RADICAL) pos++
          return radical(level, "", index)
        }
        c == BASELINE && level.isEmpty() -> {
          pos++
          return modified(level)
        }
        c == CAPITAL && isLetterCell(at(1)) -> {
          pos++
          return MathNode.Ident(letter(text[pos++]).uppercaseChar().toString())
        }
        c == CAPITAL && at(1) == SPACE -> {
          pos++
          return MathNode.Op(",")
        }
        c == GREEK && greekAt(1) != null -> {
          pos++
          return MathNode.Ident(greekAt(0)!!.toString().also { pos++ })
        }
        c == GREEK && at(1) == CAPITAL && greekAt(2) != null -> {
          pos += 2
          return MathNode.Ident(greekAt(0)!!.uppercaseChar().toString().also { pos++ })
        }
        isLetterCell(c) -> return letters()
      }
      for ((cells, symbol) in OPERATORS) {
        if (startsWith(cells)) {
          pos += cells.length
          return MathNode.Op(symbol)
        }
      }
      if (stops.isNotEmpty() || level.isNotEmpty()) {
        // A terminator or line of an enclosing part: let it end the part.
        if (c == TERMINATOR || c == FRACTION_LINE || c == FRACTION_CLOSE) return null
      }
      pos++
      return MathNode.Text(c.toString())
    }

    private fun greekAt(offset: Int): Char? {
      val index = NemethWriter.GREEK_LETTERS.indexOf(at(offset))
      return if (index >= 0) MathSymbols.GREEK_LOWER[index] else null
    }

    private fun letter(cell: Char): Char = 'a' + NemethWriter.LETTERS.indexOf(cell)

    /** A function name followed by a space, or a single letter. */
    private fun letters(): MathNode {
      var end = pos
      while (end < text.length && isLetterCell(text[end])) end++
      val word = text.substring(pos, end).map { letter(it) }.joinToString("")
      if (word.length > 1 && word in MathSymbols.FUNCTIONS) {
        pos = end
        if (at() == SPACE) pos++
        return MathNode.Ident(word)
      }
      pos++
      return MathNode.Ident(word.first().toString())
    }

    private fun number(): MathNode {
      val sb = StringBuilder()
      while (!atEnd()) {
        val c = at()
        when {
          isDigitCell(c) -> sb.append(DIGITS.indexOf(c))
          c == GREEK && isDigitCell(at(1)) -> sb.append('.')
          c == CAPITAL && isDigitCell(at(1)) && sb.isNotEmpty() -> sb.append(',')
          else -> break
        }
        pos++
      }
      return MathNode.Num(sb.toString())
    }

    private fun fraction(level: String, prefix: String): MathNode {
      val line = prefix + FRACTION_LINE
      val close = prefix + FRACTION_CLOSE
      val num = nested { level(level, listOf(line, close)) }
      var den: MathNode = MathNode.EMPTY
      if (startsWith(line)) {
        pos += line.length
        den = nested { level(level, listOf(close)) }
      }
      if (startsWith(close)) pos += close.length
      return MathNode.Frac(num, den)
    }

    private fun radical(level: String, nesting: String, index: MathNode?): MathNode {
      val end = nesting + TERMINATOR
      val radicand = nested { level(level, listOf(end)) }
      if (startsWith(end)) pos += end.length
      return MathNode.Root(radicand, index)
    }

    /** ⠐ base ⠣ over ⠻ or ⠐ base ⠩ under ⠻: bars, arrows and limits. */
    private fun modified(level: String): MathNode {
      val stops = listOf(DIRECTLY_OVER.toString(), DIRECTLY_UNDER.toString(), TERMINATOR.toString())
      val base = nested { level(level, stops) }
      var under: MathNode? = null
      var over: MathNode? = null
      while (at() == DIRECTLY_OVER || at() == DIRECTLY_UNDER) {
        val isOver = at() == DIRECTLY_OVER
        pos++
        val modifier =
          MODIFIERS.firstOrNull { (cells, _) ->
            val after = pos + cells.length
            startsWith(cells) && after < text.length &&
              text[after] in setOf(TERMINATOR, DIRECTLY_OVER, DIRECTLY_UNDER)
          }
        val part =
          if (modifier != null) {
            pos += modifier.first.length
            MathNode.Op(modifier.second)
          } else {
            nested { level(level, stops) }
          }
        if (isOver) over = part else under = part
      }
      if (at() == TERMINATOR) pos++
      if (under == null && over == null) return base
      // A capital sigma or pi with limits is a sum or a product.
      val operator =
        when ((base as? MathNode.Ident)?.text) {
          "\u03a3" -> MathNode.Op("\u2211")
          "\u03a0" -> MathNode.Op("\u220f")
          else -> base
        }
      return MathNode.UnderOver(operator, under, over)
    }

    /** ⠸⠹ 3 ⠌ 8 ⠸⠼, the fraction of a mixed number. */
    private fun mixedFraction(): MathNode {
      val num = StringBuilder()
      while (isDigitCell(at())) num.append(DIGITS.indexOf(text[pos++]))
      if (at() == FRACTION_LINE) pos++
      val den = StringBuilder()
      while (isDigitCell(at())) den.append(DIGITS.indexOf(text[pos++]))
      if (startsWith(MIXED_CLOSE)) pos += MIXED_CLOSE.length
      return MathNode.Frac(MathNode.Num(num.toString()), MathNode.Num(den.toString()))
    }

    /**
     * Rows between enlarged grouping symbols, as NemethWriter writes a matrix; or rows each
     * starting with an enlarged brace, for cases.
     */
    private fun matrix(level: String, open: String, close: String): MathNode {
      val rows = ArrayList<List<MathNode>>()
      val closeCells = NemethWriter.ENLARGED[close].orEmpty()
      val openCells = NemethWriter.ENLARGED.getValue(open)
      while (startsWith(openCells) && rows.size < MAX_ROWS) {
        pos += openCells.length
        val cells = ArrayList<MathNode>()
        while (!atEnd()) {
          val stops = listOfNotNull(closeCells.ifEmpty { null }, SPACE.toString())
          // A space before a comparison sign is inside the cell; others separate cells.
          val cell = ArrayList<MathNode>()
          while (true) {
            cell.addAll(nested { level(level, stops) }.items)
            if (at() == SPACE && comparisonAfterSpace() != null) {
              pos++
              comparison()?.let { cell.add(it) }
              continue
            }
            break
          }
          cells.add(MathNode.row(cell))
          if (closeCells.isNotEmpty() && startsWith(closeCells)) {
            pos += closeCells.length
            break
          }
          if (at() == SPACE) {
            pos++
            // Cases: the next row starts with its enlarged brace.
            if (closeCells.isEmpty() && startsWith(openCells)) break
            continue
          }
          break
        }
        rows.add(cells)
        if (at() == SPACE && text.startsWith(openCells, pos + 1)) pos++
      }
      return MathNode.Fenced(open, close, MathNode.Table(rows))
    }
  }
}
