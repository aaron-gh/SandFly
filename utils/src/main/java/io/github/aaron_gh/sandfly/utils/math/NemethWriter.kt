/* Copyright 2026 SandFly contributors. Licensed under the Apache License, Version 2.0. */
package io.github.aaron_gh.sandfly.utils.math

/**
 * Writes a [MathNode] in Nemeth Code, as Unicode braille. Covers numbers, letters, Greek letters,
 * operators and comparison signs, simple and complex fractions, level indicators for scripts,
 * radicals, modified expressions (bars, hats and arrows), grouping symbols and function names.
 * Matrices are written row after row, not spatially.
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
      "\u2207" to "\u2828\u2862",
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

  fun write(node: MathNode): String {
    val out = Writer()
    out.node(node, level = "")
    return out.result()
  }

  private class Writer {
    val sb = StringBuilder()

    fun result(): String {
      pendingLevel = null
      var text = sb.toString().replace(Regex("\u2800+"), "\u2800").trim(SPACE)
      // A single letter standing alone takes the English-letter indicator.
      if (text.length == 1 && text[0] in LETTERS) text = ENGLISH_LETTER + text
      return text
    }

    /** Whether a numeral written next needs the numeric indicator. */
    fun atNumericPosition(): Boolean {
      if (sb.isEmpty() || sb.last() == SPACE) return true
      // After a minus sign that starts the expression or follows a space.
      if (sb.last() == '\u2824' && (sb.length == 1 || sb[sb.length - 2] == SPACE)) return true
      return false
    }

    fun space() {
      if (sb.isNotEmpty() && sb.last() != SPACE) sb.append(SPACE)
    }

    /** The level to return to after a script, written before whatever comes next on it. */
    var pendingLevel: String? = null

    /** Writes the indicator for the level after a script, before more on that level. */
    fun flushLevel() {
      val level = pendingLevel ?: return
      pendingLevel = null
      sb.append(level.ifEmpty { BASELINE })
    }

    fun node(node: MathNode, level: String) {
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
        is MathNode.Num -> number(node.text)
        is MathNode.Ident -> ident(node.text)
        is MathNode.Op -> op(node.text, level)
        is MathNode.Text -> text(node.text)
        is MathNode.Frac -> fraction(node, level)
        is MathNode.Root -> root(node, level, depth = 0)
        is MathNode.Scripts -> scripts(node, level)
        is MathNode.UnderOver -> underOver(node, level)
        is MathNode.Fenced -> fenced(node, level)
        is MathNode.Table -> table(node, level)
      }
    }

    fun row(items: List<MathNode>, level: String) {
      for ((i, item) in items.withIndex()) {
        node(item, level)
        // Abbreviated function names are followed by a space.
        if (item is MathNode.Ident && item.text in MathSymbols.FUNCTIONS && i + 1 < items.size) {
          val next = items[i + 1]
          if (!(next is MathNode.Op && next.text in MathSymbols.INVISIBLE && i + 2 >= items.size)) {
            space()
          }
        }
      }
    }

    fun number(text: String) {
      if (atNumericPosition()) sb.append(NUMERIC)
      for (c in text) {
        when {
          c.isDigit() -> sb.append(DIGITS[c - '0'])
          c == '.' -> sb.append(DECIMAL)
          c == ',' -> sb.append('\u2820')
          else -> sb.append(c)
        }
      }
    }

    fun ident(text: String) {
      if (text.length > 1 && text in MathSymbols.FUNCTIONS) {
        text.forEach { letter(it) }
        return
      }
      for (c in text) letter(c)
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
        c == '\u03c2' -> sb.append(GREEK).append(GREEK_LETTERS[MathSymbols.GREEK_LOWER.indexOf('\u03c3')])
        else -> {
          val doubleStruck = MathSymbols.DOUBLE_STRUCK.entries.firstOrNull { it.value == c.toString() }
          if (doubleStruck != null) {
            // Boldface type indicator and capital letter.
            sb.append("\u2838\u2820").append(LETTERS[doubleStruck.key.lowercaseChar() - 'a'])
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
        sb.append(SPACE)
        return
      }
      if (text == ",") {
        sb.append('\u2820').append(SPACE)
        return
      }
      sb.append(OPERATORS[text] ?: text)
    }

    fun text(text: String) {
      space()
      for (c in text) {
        if (c == ' ') sb.append(SPACE) else letter(c)
      }
      sb.append(SPACE)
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
      node(node.num, level)
      flushLevel()
      sb.append(prefix).append(FRACTION_LINE)
      node(node.den, level)
      flushLevel()
      sb.append(prefix).append(FRACTION_CLOSE)
    }

    fun root(node: MathNode.Root, level: String, depth: Int) {
      val index = node.index
      if (index != null && !(index is MathNode.Num && index.text == "2")) {
        sb.append(INDEX_OF_RADICAL)
        node(index, level)
      }
      val nesting = "\u2828".repeat(depth)
      sb.append(nesting).append(RADICAL)
      val radicand = node.radicand
      if (radicand is MathNode.Root) root(radicand, level, depth + 1) else node(radicand, level)
      flushLevel()
      sb.append(nesting).append(TERMINATOR)
    }

    fun scripts(node: MathNode.Scripts, level: String) {
      val base = node.base
      if (base != MathNode.EMPTY) node(base, level)
      flushLevel()
      val sub = node.sub
      val sup = node.sup
      // A prime goes on the base line, before any level indicator.
      val (primes, rest) = splitPrimes(sup)
      if (primes > 0) sb.append("\u2804".repeat(primes))
      var changed = false
      if (sub != null) {
        val numericSubscript = sub is MathNode.Num && !sub.text.contains('.') &&
          base is MathNode.Ident && base.text.length == 1 && level.isEmpty() && rest == null
        if (numericSubscript) {
          // x1: a first-level numeric subscript needs no indicator.
          for (c in (sub as MathNode.Num).text) sb.append(DIGITS[c - '0'])
        } else {
          val newLevel = level + SUBSCRIPT
          sb.append(newLevel)
          node(sub, newLevel)
          changed = true
        }
      }
      if (rest != null) {
        val newLevel = level + SUPERSCRIPT
        sb.append(newLevel)
        node(rest, newLevel)
        changed = true
      }
      if (changed) pendingLevel = level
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
      val baseText = (node.base as? MathNode.Op)?.text ?: (node.base as? MathNode.Ident)?.text
      if (baseText in MathSymbols.LARGE_OPERATORS || baseText in MathSymbols.LIMIT_FUNCTIONS) {
        // Limits written as modifiers, as Nemeth does for sums and limits.
        sb.append(MULTIPURPOSE)
        node(node.base, level)
        node.under?.let {
          flushLevel()
          sb.append(DIRECTLY_UNDER)
          node(it, level)
        }
        node.over?.let {
          flushLevel()
          sb.append(DIRECTLY_OVER)
          node(it, level)
        }
        flushLevel()
        sb.append(TERMINATOR)
        return
      }
      sb.append(MULTIPURPOSE)
      node(node.base, level)
      node.under?.let { under ->
        sb.append(DIRECTLY_UNDER)
        modifier(under, level)
      }
      node.over?.let { over ->
        sb.append(DIRECTLY_OVER)
        modifier(over, level)
      }
      sb.append(TERMINATOR)
    }

    private fun modifier(node: MathNode, level: String) {
      val accent = (node as? MathNode.Op)?.text?.let { MathSymbols.accent(it) }
      val cells = accent?.let { MODIFIERS[it] }
      if (cells != null) sb.append(cells) else node(node, level)
    }

    fun fenced(node: MathNode.Fenced, level: String) {
      op(node.open, level)
      node(node.body, level)
      if (node.close.isNotEmpty()) op(node.close, level)
    }

    fun table(node: MathNode.Table, level: String) {
      node.rows.forEachIndexed { r, row ->
        if (r > 0) sb.append(SPACE).append(SPACE)
        row.forEachIndexed { c, cell ->
          if (c > 0) sb.append(SPACE)
          node(cell, level)
        }
      }
    }
  }
}
