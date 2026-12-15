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
        if (stops.any { startsWith(it) }) break
        val c = at()
        if (c == SPACE) {
          if (level.isNotEmpty()) break
          pos++
          comparison()?.let { items.add(it) }
          continue
        }
        // ⠰ before a letter at the start is the English-letter indicator.
        val english = c == ENGLISH_LETTER && items.isEmpty() && isLetterCell(at(1))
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
        if (isDigitCell(c) && items.lastOrNull().let { it is MathNode.Ident && it.text.length == 1 }) {
          val digits = StringBuilder()
          while (isDigitCell(at())) digits.append(DIGITS.indexOf(text[pos++]))
          val last = items.removeAt(items.size - 1)
          items.add(MathNode.Scripts(last, MathNode.Num(digits.toString()), null))
          continue
        }
        val item = item(level, stops) ?: break
        items.add(item)
      }
      return MathNode.row(items)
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
      when {
        c == NUMERIC && isDigitCell(at(1)) -> {
          pos++
          return number()
        }
        isDigitCell(c) -> return number()
        c == GREEK && isDigitCell(at(1)) -> return number()
        c == RADICAL -> {
          pos++
          return radical(level, "", null)
        }
        c == GREEK && at(1) == RADICAL -> {
          pos += 2
          return radical(level, "\u2828", null)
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
      return MathNode.Num(sb.toString().replace(",", ""))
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
      return MathNode.UnderOver(base, under, over)
    }
  }
}
