/* Copyright 2026 SandFly contributors. Licensed under the Apache License, Version 2.0. */
package io.github.aaron_gh.sandfly.utils.math

/**
 * Writes a [MathNode] in Unified English Braille technical notation, as Unicode braille: numeric
 * mode, grade 1 indicators, the general fraction indicators, superscript and subscript indicators
 * with grouping, and radicals. Symbol cells follow liblouis's en-ueb-chardefs.uti.
 */
object UebMathWriter {
  /** Unicode braille for dots such as "5-235", one cell per dash-separated group. */
  internal fun dots(spec: String): String =
    spec.split('-').joinToString("") { group ->
      var bits = 0
      for (c in group) bits = bits or (1 shl (c - '1'))
      (0x2800 + bits).toChar().toString()
    }

  private val NUMERIC = dots("3456")
  private val CAPITAL = dots("6")
  private val GREEK = dots("46")
  private val GRADE1 = dots("56")
  private val SUPERSCRIPT = dots("35")
  private val SUBSCRIPT = dots("26")
  private val GROUP_OPEN = dots("126")
  private val GROUP_CLOSE = dots("345")
  private val FRACTION_OPEN = dots("12356")
  private val FRACTION_LINE = dots("46-34")
  private val FRACTION_CLOSE = dots("23456")
  private val SIMPLE_FRACTION_LINE = dots("34")
  private val RADICAL_OPEN = dots("146")
  private val RADICAL_CLOSE = dots("346")
  private val BAR_OVER = dots("156")
  private val DIRECTLY_ABOVE = dots("5-35")
  private val DIRECTLY_BELOW = dots("5-26")
  private const val SPACE = '\u2800'

  /** Digits 0 to 9: the letters j and a to i. */
  private val DIGITS = listOf("245", "1", "12", "14", "145", "15", "124", "1245", "125", "24").map { dots(it) }

  private val LETTERS =
    listOf(
        "1", "12", "14", "145", "15", "124", "1245", "125", "24", "245", "13", "123", "134",
        "1345", "135", "1234", "12345", "1235", "234", "2345", "136", "1236", "2456", "1346",
        "13456", "1356",
      )
      .map { dots(it) }

  /** Greek letters after the Greek indicator, in [MathSymbols.GREEK_LOWER] order. */
  private val GREEK_LETTERS =
    listOf(
        "1", "12", "1245", "145", "15", "1356", "156", "1456", "24", "13", "123", "134", "1345",
        "1346", "135", "1234", "1235", "234", "2345", "136", "124", "12346", "13456", "2456",
      )
      .map { dots(it) }

  private val SYMBOLS: Map<String, String> =
    mapOf(
        "+" to "5-235",
        "-" to "5-36",
        MathSymbols.MINUS to "5-36",
        "\u00d7" to "5-236",
        "*" to "5-236",
        "\u00f7" to "5-34",
        "\u00b7" to "4-16",
        "\u22c5" to "5-256",
        "/" to "456-34",
        "=" to "5-2356",
        "<" to "4-126",
        ">" to "4-345",
        "\u2264" to "456-4-126",
        "\u2265" to "456-4-345",
        "\u2260" to "5-2356-4-156",
        "\u2248" to "45-35",
        "\u2261" to "456-123456",
        "\u00b1" to "456-235",
        "\u2213" to "456-36",
        "\u221e" to "3456-123456",
        "\u2202" to "4-145",
        "\u2207" to "45-145",
        "\u2208" to "45-15",
        "\u2209" to "45-15-4-156",
        "\u2282" to "45-126",
        "\u2286" to "456-45-126",
        "\u2283" to "45-345",
        "\u2287" to "456-45-345",
        "\u222a" to "46-235",
        "\u2229" to "46-236",
        "\u2205" to "4-245",
        "\u2200" to "45-1",
        "\u2203" to "45-26",
        "\u00ac" to "4-1456",
        "\u2227" to "4-236",
        "\u2228" to "4-235",
        "\u2192" to "56-1256-135",
        "\u2190" to "56-1256-246",
        "\u21d2" to "56-1256-2356-135",
        "\u21a6" to "56-1256-1256",
        "\u2026" to "256-256-256",
        "\u22ef" to "256-256-256",
        MathSymbols.PRIME to "2356",
        "\u2032\u2032" to "2356-2356",
        "\u00b0" to "45-245",
        "%" to "46-356",
        "!" to "235",
        "\u2220" to "456-246",
        "\u22a5" to "3456-36",
        "\u2225" to "3456-123",
        "\u25b3" to "1246-3456-14",
        "\u2211" to "6-46-234",
        "\u220f" to "6-46-1234",
        "\u222b" to "2346",
        "\u222c" to "2346-2346",
        "\u222d" to "2346-2346-2346",
        "\u222e" to "4-2346",
        "\u2218" to "5-356",
        "\u2234" to "6-16",
        "\u2235" to "4-34",
        "\u223c" to "4-35",
        "\u2245" to "5-456-35",
        "\u221d" to "456-5-2356",
        "\u2223" to "456-1256",
        "(" to "5-126",
        ")" to "5-345",
        "[" to "46-126",
        "]" to "46-345",
        "{" to "456-126",
        "}" to "456-345",
        "|" to "456-1256",
        "\u2016" to "456-1256-456-1256",
        "\u27e8" to "4-126",
        "\u27e9" to "4-345",
        "\u230a" to "46-126",
        "\u230b" to "46-345",
        "\u2308" to "46-126",
        "\u2309" to "46-345",
        "," to "2",
        "." to "256",
        ":" to "25",
        ";" to "23",
        MathSymbols.HAT to "4-26",
        MathSymbols.TILDE to "4-35",
        MathSymbols.DOT to "256",
        MathSymbols.DOUBLE_DOT to "256-256",
      )
      .mapValues { dots(it.value) }

  /** Enlarged grouping symbols for matrices. */
  private val ENLARGED =
    mapOf(
        "(" to "6-5-126",
        ")" to "6-5-345",
        "[" to "6-46-126",
        "]" to "6-46-345",
        "{" to "6-456-126",
        "}" to "6-456-345",
        "|" to "6-456-1256",
        "\u2016" to "6-456-1256-456-1256",
      )
      .mapValues { dots(it.value) }

  /** Ends a row of a matrix: dots 456 and a space. */
  private val ROW_SEPARATOR = dots("456") + SPACE

  /** Relations, written with a space on each side as in print. */
  private val SPACED = MathSymbols.RELATIONS

  fun write(node: MathNode): String = write(node, null)

  /** [node] in UEB, with the first and last cells of [highlight] marked with dots 7 and 8. */
  fun write(node: MathNode, highlight: MathNode?): String {
    val writer = Writer()
    writer.highlight = highlight
    writer.node(node)
    var text = MathBrailleMarks.mark(writer.sb.toString(), writer.marks)
      .replace(Regex("\u2800+"), "\u2800")
      .trim(SPACE)
    if (writer.hasLetters) {
      // Grade 1: a word indicator, or a passage for an expression with spaces.
      text = if (text.contains(SPACE)) "$GRADE1$GRADE1$GRADE1$text$SPACE${dots("56-3")}"
      else "$GRADE1$GRADE1$text"
    }
    return text
  }

  private class Writer {
    val sb = StringBuilder()
    var hasLetters = false

    /** Whether the last cells written are digits in numeric mode. */
    var numeric = false

    var highlight: MathNode? = null
    val marks = MathBrailleMarks()

    fun node(node: MathNode) {
      if (node === highlight) {
        marks.start(sb)
        nodeUnmarked(node)
        marks.end(sb)
      } else {
        nodeUnmarked(node)
      }
    }

    private fun nodeUnmarked(node: MathNode) {
      when (node) {
        is MathNode.Row -> node.children.forEach { node(it) }
        is MathNode.Num -> number(node.text)
        is MathNode.Ident -> ident(node.text)
        is MathNode.Op -> op(node.text)
        is MathNode.Text -> text(node.text)
        is MathNode.Frac -> fraction(node)
        is MathNode.Root -> root(node)
        is MathNode.Scripts -> scripts(node)
        is MathNode.UnderOver -> underOver(node)
        is MathNode.Fenced -> {
          val body = node.body
          if (body is MathNode.Table) {
            table(body, node.open, node.close)
          } else {
            op(node.open)
            node(body)
            if (node.close.isNotEmpty()) op(node.close)
          }
        }
        is MathNode.Table -> table(node, null, null)
        is MathNode.Chem -> node(node.body)
        is MathNode.Unit -> {
          if (numeric) cells(SPACE.toString())
          for (c in node.symbol) {
            val sign = SYMBOLS[c.toString()]
            if (sign != null && !c.isLetter()) cells(sign) else letter(c)
          }
        }
        is MathNode.Styled -> {
          when (node.style) {
            // Bold symbol indicator.
            MathNode.Style.BOLD -> cells(dots("45-23"))
            // Script symbol indicator.
            MathNode.Style.SCRIPT -> cells(dots("4-23"))
            MathNode.Style.FRAKTUR -> {}
          }
          node(node.body)
        }
      }
    }

    /**
     * A matrix or table row after row, as MathCAT writes it: between brackets, each row between
     * enlarged brackets; rows separated by dots 456 and a space; each row of cases starting with
     * an enlarged brace.
     */
    fun table(table: MathNode.Table, open: String?, close: String?) {
      val opener = open?.let { ENLARGED[it] ?: SYMBOLS[it] ?: it }
      val closer = close?.takeIf { it.isNotEmpty() }?.let { ENLARGED[it] ?: SYMBOLS[it] ?: it }
      table.rows.forEachIndexed { r, row ->
        if (r > 0 && closer != null) cells(ROW_SEPARATOR)
        if (opener != null) cells(opener)
        row.forEachIndexed { c, cell ->
          if (c > 0) cells(SPACE.toString())
          node(cell)
        }
        if (closer != null) cells(closer) else cells(ROW_SEPARATOR)
      }
    }

    fun cells(text: String) {
      sb.append(text)
      numeric = false
    }

    fun number(text: String) {
      if (!numeric) sb.append(NUMERIC)
      for (c in text) {
        when {
          c.isDigit() -> sb.append(DIGITS[c - '0'])
          c == '.' -> sb.append(dots("256"))
          c == ',' -> sb.append(dots("2"))
        }
      }
      numeric = true
    }

    fun ident(text: String) {
      for (c in text) letter(c)
    }

    fun letter(c: Char) {
      hasLetters = true
      val lower = c.lowercaseChar()
      when {
        lower in 'a'..'z' -> {
          // A letter a to j after digits would read as a digit.
          if (numeric && lower in 'a'..'j' && !c.isUpperCase()) sb.append(GRADE1)
          if (c.isUpperCase()) sb.append(CAPITAL)
          sb.append(LETTERS[lower - 'a'])
        }
        MathSymbols.GREEK_LOWER.indexOf(lower) >= 0 -> {
          if (c.isUpperCase()) sb.append(CAPITAL)
          sb.append(GREEK).append(GREEK_LETTERS[MathSymbols.GREEK_LOWER.indexOf(lower)])
        }
        else -> {
          val doubleStruck = MathSymbols.DOUBLE_STRUCK.entries.firstOrNull { it.value == c.toString() }
          if (doubleStruck != null) {
            sb.append(CAPITAL).append(LETTERS[doubleStruck.key.lowercaseChar() - 'a'])
          } else {
            sb.append(c)
          }
        }
      }
      numeric = false
    }

    fun op(text: String) {
      if (text in MathSymbols.INVISIBLE) return
      val symbol = SYMBOLS[text] ?: text
      if (text in SPACED) {
        if (sb.isNotEmpty() && sb.last() != SPACE) sb.append(SPACE)
        cells(symbol + SPACE)
      } else {
        cells(symbol)
      }
    }

    fun text(text: String) {
      if (sb.isNotEmpty() && sb.last() != SPACE) sb.append(SPACE)
      for (c in text) if (c == ' ') sb.append(SPACE) else letter(c)
      cells(SPACE.toString())
    }

    fun fraction(node: MathNode.Frac) {
      val num = node.num
      val den = node.den
      if (num is MathNode.Num && den is MathNode.Num && num.text.all { it.isDigit() } &&
        den.text.all { it.isDigit() }) {
        // A numeric fraction: 3/4 as digits around a fraction line in numeric mode.
        number(num.text)
        sb.append(SIMPLE_FRACTION_LINE)
        for (c in den.text) sb.append(DIGITS[c - '0'])
        numeric = true
        return
      }
      cells(FRACTION_OPEN)
      node(num)
      cells(FRACTION_LINE)
      node(den)
      cells(FRACTION_CLOSE)
    }

    fun root(node: MathNode.Root) {
      cells(RADICAL_OPEN)
      val index = node.index
      if (index != null && !(index is MathNode.Num && index.text == "2")) {
        cells(SUPERSCRIPT)
        item(index)
      }
      node(node.radicand)
      cells(RADICAL_CLOSE)
    }

    /** One item after a level or modifier indicator, grouped when it is more than one item. */
    fun item(node: MathNode) {
      if (isSingleItem(node)) {
        node(node)
      } else {
        cells(GROUP_OPEN)
        node(node)
        cells(GROUP_CLOSE)
      }
    }

    private fun isSingleItem(node: MathNode): Boolean =
      when (node) {
        is MathNode.Num, is MathNode.Frac, is MathNode.Root, is MathNode.Fenced -> true
        is MathNode.Ident -> node.text.length == 1 || node.text.codePointCount(0, node.text.length) == 1
        is MathNode.Op -> true
        is MathNode.Row -> node.children.size == 1 && isSingleItem(node.children[0])
        else -> false
      }

    fun scripts(node: MathNode.Scripts) {
      if (node.base != MathNode.EMPTY) node(node.base)
      node.sub?.let {
        cells(SUBSCRIPT)
        item(it)
      }
      node.sup?.let { sup ->
        if (sup is MathNode.Op && sup.text.all { it.toString() == MathSymbols.PRIME }) {
          cells(SYMBOLS[sup.text] ?: SYMBOLS.getValue(MathSymbols.PRIME).repeat(sup.text.length))
        } else {
          cells(SUPERSCRIPT)
          item(sup)
        }
      }
    }

    fun underOver(node: MathNode.UnderOver) {
      val over = (node.over as? MathNode.Op)?.text?.let { MathSymbols.accent(it) }
      if (node.under == null && over == MathSymbols.BAR) {
        item(node.base)
        cells(BAR_OVER)
        return
      }
      node(node.base)
      node.under?.let {
        cells(DIRECTLY_BELOW)
        item(it)
      }
      node.over?.let {
        cells(DIRECTLY_ABOVE)
        item(it)
      }
    }
  }
}
