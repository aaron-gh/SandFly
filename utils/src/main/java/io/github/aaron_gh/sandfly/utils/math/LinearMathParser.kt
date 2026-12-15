/* Copyright 2026 SandFly contributors. Licensed under the Apache License, Version 2.0. */
package io.github.aaron_gh.sandfly.utils.math

import java.util.Locale

/**
 * Reads math typed on a keyboard or dictated, into a [MathNode]: symbols such as `x^2 + 1/2`,
 * Unicode math such as `x² + √(y+1)`, and English words such as "x squared plus 1 over 2".
 *
 * `/` and "over" take the single items on either side, as in ASCIIMath; brackets around a whole
 * numerator, denominator, exponent or root are dropped. "fraction ... over ... end fraction",
 * "square root of ... end root", "to the power of ... end power" and "sub ... end sub" take longer
 * parts.
 */
object LinearMathParser {
  const val MAX_LENGTH = 4000

  /** Deepest nesting read; deeper parts are left as they are. */
  private const val MAX_DEPTH = 64

  fun parse(text: String): MathNode {
    val source = if (text.length > MAX_LENGTH) text.substring(0, MAX_LENGTH) else text
    val reader = Reader(joinPhrases(tokenize(source)))
    val items = ArrayList<MathNode>()
    while (!reader.atEnd()) {
      val before = reader.pos
      items.addAll(reader.row(emptySet()).items)
      // Stray closing words or brackets.
      if (reader.pos == before) items.add(reader.stray())
    }
    return MathNode.row(items).groupBrackets()
  }

  private sealed class Tok {
    data class Number(val text: String) : Tok()

    /** Letters; [spaceBefore] tells "2 m", meters, from "2m", 2 times m. */
    data class Word(val text: String, val spaceBefore: Boolean = false) : Tok()

    data class Symbol(val text: String) : Tok()

    /** Raised or lowered characters, such as ², or a fraction character such as ½. */
    data class Scripted(val text: String, val sup: Boolean) : Tok()

    data class Fraction(val num: String, val den: String) : Tok()

    /** A keyword phrase, such as "to the power of", by its id. */
    data class Key(val id: String) : Tok()
  }

  private fun tokenize(text: String): List<Tok> {
    val out = ArrayList<Tok>()
    var i = 0
    while (i < text.length) {
      val c = text[i]
      when {
        c.isWhitespace() -> i++
        c.isDigit() || c == '.' && i + 1 < text.length && text[i + 1].isDigit() -> {
          var j = i
          while (j < text.length && (text[j].isDigit() || isNumberSeparator(text, j))) j++
          out.add(Tok.Number(text.substring(i, j).replace(",", "")))
          // An ordinal ending, as in "to the 3rd".
          val suffix = text.substring(j, minOf(text.length, j + 2)).lowercase(Locale.ROOT)
          if (suffix in setOf("st", "nd", "rd", "th") &&
            (j + 2 >= text.length || !text[j + 2].isLetter())) {
            j += 2
          }
          i = j
        }
        c.isLetter() && c !in MathSymbols.SUPERSCRIPTS && c !in MathSymbols.SUBSCRIPTS -> {
          var j = i
          while (j < text.length && text[j].isLetter() && text[j] !in MathSymbols.SUPERSCRIPTS &&
            text[j] !in MathSymbols.SUBSCRIPTS) {
            j++
          }
          // Keep an apostrophe inside a word, as in "f'" stays a prime below.
          out.add(Tok.Word(text.substring(i, j), i > 0 && text[i - 1].isWhitespace()))
          i = j
        }
        c in MathSymbols.SUPERSCRIPTS || c in MathSymbols.SUBSCRIPTS -> {
          val sup = c in MathSymbols.SUPERSCRIPTS
          val map = if (sup) MathSymbols.SUPERSCRIPTS else MathSymbols.SUBSCRIPTS
          var j = i
          val sb = StringBuilder()
          while (j < text.length && map[text[j]] != null) {
            sb.append(map[text[j]])
            j++
          }
          out.add(Tok.Scripted(sb.toString(), sup))
          i = j
        }
        c in MathSymbols.VULGAR_FRACTIONS -> {
          val (num, den) = MathSymbols.VULGAR_FRACTIONS.getValue(c)
          out.add(Tok.Fraction(num, den))
          i++
        }
        else -> {
          val two = if (i + 1 < text.length) text.substring(i, i + 2) else ""
          val symbol =
            when (two) {
              "<=" -> "\u2264"
              ">=" -> "\u2265"
              "!=", "=/" -> "\u2260"
              "+-" -> "\u00b1"
              "->" -> "\u2192"
              "=>" -> "\u21d2"
              "**" -> "^"
              ":=" -> ":="
              else -> null
            }
          if (symbol != null) {
            out.add(Tok.Symbol(symbol))
            i += 2
          } else {
            val end = i + Character.charCount(text.codePointAt(i))
            out.add(Tok.Symbol(text.substring(i, end)))
            i = end
          }
        }
      }
    }
    return out
  }

  /**
   * Whether the character at [i] joins digits into one number: a decimal point, or a comma
   * followed by exactly three digits, as in 1,000. Other commas separate items.
   */
  private fun isNumberSeparator(text: String, i: Int): Boolean {
    if (i == 0 || !text[i - 1].isDigit() || i + 1 >= text.length || !text[i + 1].isDigit()) {
      return false
    }
    if (text[i] == '.') return true
    if (text[i] != ',') return false
    var j = i + 1
    while (j < text.length && text[j].isDigit()) j++
    return j - i - 1 == 3
  }

  /** Keyword phrases, longest first within each start word. */
  private val PHRASES: List<Pair<List<String>, String>> =
    listOf(
      "plus or minus" to "pm",
      "minus or plus" to "mp",
      "plus" to "+",
      "minus" to "-",
      "negative" to "neg",
      "times" to "times",
      "multiplied by" to "times",
      "divided by" to "div",
      "is not equal to" to "ne",
      "not equal to" to "ne",
      "does not equal" to "ne",
      "is less than or equal to" to "le",
      "less than or equal to" to "le",
      "is greater than or equal to" to "ge",
      "greater than or equal to" to "ge",
      "is less than" to "lt",
      "less than" to "lt",
      "is greater than" to "gt",
      "greater than" to "gt",
      "is approximately equal to" to "approx",
      "approximately equal to" to "approx",
      "is approximately" to "approx",
      "approximately" to "approx",
      "is equal to" to "eq",
      "equal to" to "eq",
      "equals" to "eq",
      "equal" to "eq",
      "over" to "over",
      "start fraction" to "fraction",
      "the fraction" to "fraction",
      "fraction" to "fraction",
      "end fraction" to "endfraction",
      "squared" to "squared",
      "cubed" to "cubed",
      "raised to the power of" to "pow",
      "to the power of" to "pow",
      "to the power" to "pow",
      "raised to the" to "pow",
      "raised to" to "pow",
      "to the" to "pow",
      "power of" to "pow",
      "superscript" to "pow",
      "end power" to "endpow",
      "end exponent" to "endpow",
      "end superscript" to "endpow",
      "subscript" to "sub",
      "sub" to "sub",
      "end subscript" to "endsub",
      "end sub" to "endsub",
      "the square root of" to "sqrt",
      "square root of" to "sqrt",
      "square root" to "sqrt",
      "root of" to "sqrt",
      "sqrt" to "sqrt",
      "the cube root of" to "cbrt",
      "cube root of" to "cbrt",
      "cube root" to "cbrt",
      "the fourth root of" to "root4",
      "fourth root of" to "root4",
      "end root" to "endroot",
      "the absolute value of" to "abs",
      "absolute value of" to "abs",
      "absolute value" to "abs",
      "end absolute value" to "endabs",
      "open parenthesis" to "(",
      "open paren" to "(",
      "left parenthesis" to "(",
      "left paren" to "(",
      "close parenthesis" to ")",
      "close paren" to ")",
      "closed paren" to ")",
      "closed parenthesis" to ")",
      "right parenthesis" to ")",
      "right paren" to ")",
      "open bracket" to "[",
      "left bracket" to "[",
      "close bracket" to "]",
      "closed bracket" to "]",
      "right bracket" to "]",
      "open brace" to "{",
      "left brace" to "{",
      "close brace" to "}",
      "closed brace" to "}",
      "right brace" to "}",
      "factorial" to "!",
      "percent" to "%",
      "degrees" to "deg",
      "degree" to "deg",
      "double prime" to "dprime",
      "prime" to "prime",
      "comma" to ",",
      "dot dot dot" to "dots",
      "ellipsis" to "dots",
      "infinity" to "inf",
      "natural log of" to "ln",
      "natural log" to "ln",
      "natural logarithm of" to "ln",
      "log of" to "log",
      "logarithm of" to "log",
      "logarithm" to "log",
      "sine of" to "sin",
      "sine" to "sin",
      "cosine of" to "cos",
      "cosine" to "cos",
      "tangent of" to "tan",
      "tangent" to "tan",
      "the limit as" to "lim",
      "limit as" to "lim",
      "approaches" to "to",
      "goes to" to "to",
      "tends to" to "to",
      "the sum from" to "sum",
      "sum from" to "sum",
      "the sum of" to "sumof",
      "sum of" to "sumof",
      "the integral from" to "int",
      "integral from" to "int",
      "the integral of" to "intof",
      "integral of" to "intof",
      "the product from" to "prod",
      "product from" to "prod",
      "end sum" to "endbig",
      "end integral" to "endbig",
      "end product" to "endbig",
      "end limit" to "endbig",
      "capital" to "capital",
      "cap" to "capital",
      "uppercase" to "capital",
      "half" to "half",
      "halves" to "half",
      "thirds" to "third",
      "third" to "third",
      "quarters" to "quarter",
      "quarter" to "quarter",
      "fourths" to "quarter",
      "fourth" to "quarter",
      "element of" to "in",
      "is in" to "in",
      "union" to "cup",
      "intersection" to "cap",
      "implies" to "implies",
      "if and only if" to "iff",
      "therefore" to "therefore",
      "unit vector" to "unitvector",
      "vector" to "vector",
      "bold" to "bold",
      "hat" to "hat",
      "cross product" to "cross",
      "cross" to "cross",
      "dot product" to "dot",
      "dot" to "dot",
      "the magnitude of" to "abs",
      "magnitude of" to "abs",
      "end magnitude" to "endabs",
      "for all" to "forall",
      "there exists" to "exists",
    ).map { (phrase, id) -> phrase.split(' ') to id }.sortedByDescending { it.first.size }

  /** English number words that dictation may leave as words. */
  private val NUMBER_WORDS =
    listOf(
      "zero", "one", "two", "three", "four", "five", "six", "seven", "eight", "nine", "ten",
      "eleven", "twelve",
    )

  /** Replaces runs of words that form a keyword phrase with one [Tok.Key]. */
  private fun joinPhrases(toks: List<Tok>): List<Tok> {
    val out = ArrayList<Tok>()
    var i = 0
    while (i < toks.size) {
      val tok = toks[i]
      if (tok !is Tok.Word) {
        out.add(tok)
        i++
        continue
      }
      var matched: Pair<List<String>, String>? = null
      for (phrase in PHRASES) {
        val words = phrase.first
        if (i + words.size > toks.size) continue
        var ok = true
        for (k in words.indices) {
          val w = toks[i + k] as? Tok.Word
          if (w == null || !w.text.equals(words[k], ignoreCase = true)) {
            ok = false
            break
          }
        }
        if (ok) {
          matched = phrase
          break
        }
      }
      if (matched != null) {
        out.add(Tok.Key(matched.second))
        i += matched.first.size
        continue
      }
      val lower = tok.text.lowercase(Locale.ROOT)
      val number = NUMBER_WORDS.indexOf(lower)
      when {
        number >= 0 -> out.add(Tok.Number(number.toString()))
        lower == "the" || lower == "quantity" || lower == "of" && out.lastOrNull().isPrefixKey() -> {}
        else -> out.add(tok)
      }
      i++
    }
    return out
  }

  /** Letters read as functions before "of": f of x. */
  private val FUNCTION_LETTERS = setOf("f", "g", "h", "F", "G", "H")

  private fun Tok?.isPrefixKey(): Boolean =
    this is Tok.Key && id in setOf("sqrt", "cbrt", "root4", "abs", "log", "ln", "sin", "cos", "tan")

  private class Reader(val toks: List<Tok>) {
    var pos = 0
    var depth = 0

    fun atEnd() = pos >= toks.size

    fun peek(): Tok? = toks.getOrNull(pos)

    fun peekKey(): String? = (peek() as? Tok.Key)?.id

    fun peekSymbol(): String? = (peek() as? Tok.Symbol)?.text

    /** Reads an unexpected token as itself, so nothing typed is lost. */
    fun stray(): MathNode = stray(toks[pos++])

    fun stray(tok: Tok): MathNode {
      return when (tok) {
        is Tok.Key -> MathNode.Text(tok.id)
        is Tok.Symbol -> MathNode.Op(tok.text)
        is Tok.Word -> MathNode.Text(tok.text)
        is Tok.Number -> MathNode.Num(tok.text)
        else -> MathNode.EMPTY
      }
    }

    /** Whether the key [end] comes later, closing a part opened by [open] at this level. */
    fun hasEnd(open: Set<String>, end: String): Boolean {
      var level = 0
      for (k in pos until toks.size) {
        val id = (toks[k] as? Tok.Key)?.id ?: continue
        if (id in open) level++
        if (id == end) {
          if (level == 0) return true
          level--
        }
      }
      return false
    }

    /** Items until the end, a closing bracket or one of [stops] (keys or symbols), left unread. */
    fun row(stops: Set<String>): MathNode {
      val items = ArrayList<MathNode>()
      while (!atEnd()) {
        val key = peekKey()
        val symbol = peekSymbol()
        val word = (peek() as? Tok.Word)?.text?.lowercase(Locale.ROOT)
        if (key != null && key in stops || symbol != null && symbol in stops ||
          word != null && word in stops) {
          break
        }
        if (symbol == ")" || symbol == "]" || symbol == "}" || key == ")" || key == "]" ||
          key == "}") {
          if (stops.isNotEmpty() || depth > 0) break
        }
        if (key != null && key.startsWith("end")) {
          if (stops.isNotEmpty() || depth > 0) break
          pos++
          continue
        }
        val item = unit() ?: break
        // Binary fraction: the items on either side.
        var current = item
        while (peekSymbol() == "/" || peekSymbol() == "\u2215" || peekKey() == "over" &&
          !stops.contains("over")) {
          pos++
          val den = unit() ?: break
          current = MathNode.Frac(current.withoutGroupingParens(), den.withoutGroupingParens())
        }
        items.add(current)
        // Units after a number: 9.8 m/s^2, 3 meters per second.
        if (current is MathNode.Num) measureUnits()?.let { items.addAll(it.items) }
      }
      return MathNode.row(items)
    }

    /** Units of measure here, or null, reading nothing. */
    private fun measureUnits(): MathNode? {
      val start = pos
      val out = ArrayList<MathNode>()
      var first = true
      while (true) {
        val unit = unitHere(first) ?: break
        first = false
        var node: MathNode = unit
        val next = peek()
        when {
          peekKey() == "squared" -> {
            pos++
            node = MathNode.Scripts(unit, sup = MathNode.Num("2"))
          }
          peekKey() == "cubed" -> {
            pos++
            node = MathNode.Scripts(unit, sup = MathNode.Num("3"))
          }
          peekSymbol() == "^" -> {
            pos++
            node = MathNode.Scripts(unit, sup = operand())
          }
          next is Tok.Scripted && next.sup -> {
            pos++
            node = MathNode.Scripts(unit, sup = LinearMathParser.parse(next.text))
          }
        }
        out.add(node)
        val per = peekSymbol() == "/" || (peek() as? Tok.Word)?.text.equals("per", ignoreCase = true)
        if (per) {
          val before = pos
          pos++
          if (unitHere(false, look = true) != null) {
            out.add(MathNode.Op("/"))
            continue
          }
          pos = before
          break
        }
        if (unitHere(false, look = true) != null && (peek() as? Tok.Word)?.spaceBefore == true) {
          out.add(MathNode.Op("\u00b7"))
          continue
        }
        break
      }
      if (out.isEmpty()) {
        pos = start
        return null
      }
      return MathNode.row(out)
    }

    /**
     * The unit here, read unless [look]: a unit word such as "meters", or a symbol such as "kg";
     * a one-letter symbol right after the number only with a space before it.
     */
    private fun unitHere(afterNumber: Boolean, look: Boolean = false): MathNode.Unit? {
      val tok = peek()
      val symbol =
        when {
          tok is Tok.Word -> {
            ScienceNotation.unitForWord(tok.text)
              ?: tok.text.takeIf {
                it in ScienceNotation.UNIT_SYMBOLS && (it.length > 1 || !afterNumber || tok.spaceBefore)
              }
          }
          tok is Tok.Symbol && tok.text == "\u00b0" -> {
            val letter = (toks.getOrNull(pos + 1) as? Tok.Word)?.text
            if (letter == "C" || letter == "F") "\u00b0$letter" else null
          }
          else -> null
        } ?: return null
      if (!look) pos += if (symbol.startsWith("\u00b0")) 2 else 1
      return MathNode.Unit(symbol)
    }

    /** One operand with its scripts, primes and factorials. */
    fun unit(): MathNode? {
      var base = primary() ?: return null
      while (true) {
        val key = peekKey()
        val symbol = peekSymbol()
        val tok = peek()
        when {
          key == "squared" -> {
            pos++
            base = withSup(base, MathNode.Num("2"))
          }
          key == "cubed" -> {
            pos++
            base = withSup(base, MathNode.Num("3"))
          }
          symbol == "^" || key == "pow" -> {
            pos++
            val exponent =
              if (key == "pow" && hasEnd(setOf("pow"), "endpow")) {
                partUntil("endpow")
              } else {
                operand()
              }
            base = withSup(base, exponent.withoutGroupingParens())
          }
          symbol == "_" || key == "sub" -> {
            pos++
            val sub =
              if (key == "sub" && hasEnd(setOf("sub"), "endsub")) partUntil("endsub") else operand()
            base = withSub(base, sub.withoutGroupingParens())
          }
          tok is Tok.Scripted -> {
            pos++
            val node = LinearMathParser.parse(tok.text)
            base = if (tok.sup) withSup(base, node) else withSub(base, node)
          }
          symbol == "'" || symbol == MathSymbols.PRIME || key == "prime" -> {
            pos++
            base = withSup(base, MathNode.Op(MathSymbols.PRIME))
          }
          key == "dprime" || symbol == "\u2033" -> {
            pos++
            base = withSup(base, MathNode.Op(MathSymbols.PRIME + MathSymbols.PRIME))
          }
          key == "hat" -> {
            pos++
            base = MathNode.UnderOver(base, over = MathNode.Op(MathSymbols.HAT))
          }
          // ° before C or F is a temperature unit, read with the units.
          (key == "deg" || symbol == "\u00b0") &&
            (toks.getOrNull(pos + 1) as? Tok.Word)?.text.let { it != "C" && it != "F" } -> {
            pos++
            base = MathNode.row(listOf(base, MathNode.Op("\u00b0")))
          }
          key == "half" || key == "third" || key == "quarter" -> {
            if (base !is MathNode.Num) return base
            pos++
            val den = when (key) {
              "half" -> "2"
              "third" -> "3"
              else -> "4"
            }
            base = MathNode.Frac(base, MathNode.Num(den))
          }
          else -> return base
        }
      }
    }

    /** The operand of a script or root: one unit, possibly negative. */
    fun operand(): MathNode {
      if (peekSymbol() == "-" || peekSymbol() == MathSymbols.MINUS || peekKey() == "-" ||
        peekKey() == "neg") {
        pos++
        val next = unit() ?: return MathNode.Op(MathSymbols.MINUS)
        return MathNode.row(listOf(MathNode.Op(MathSymbols.MINUS), next))
      }
      return unit() ?: MathNode.EMPTY
    }

    /** Items up to the key [end], which is read. */
    fun partUntil(end: String): MathNode {
      if (depth >= MAX_DEPTH) return operand()
      depth++
      val row = row(setOf(end))
      depth--
      if (peekKey() == end) pos++
      return row
    }

    fun withSup(base: MathNode, sup: MathNode): MathNode =
      if (base is MathNode.Scripts && base.sup == null) {
        MathNode.Scripts(base.base, base.sub, sup)
      } else if (base is MathNode.Scripts && sup is MathNode.Op && base.sup is MathNode.Op &&
        sup.text.all { it.toString() == MathSymbols.PRIME } &&
        (base.sup as MathNode.Op).text.all { it.toString() == MathSymbols.PRIME }) {
        MathNode.Scripts(base.base, base.sub, MathNode.Op((base.sup as MathNode.Op).text + sup.text))
      } else {
        MathNode.Scripts(base, null, sup)
      }

    fun withSub(base: MathNode, sub: MathNode): MathNode =
      if (base is MathNode.Scripts && base.sub == null) {
        MathNode.Scripts(base.base, sub, base.sup)
      } else {
        MathNode.Scripts(base, sub, null)
      }

    /** A group in brackets, read up to its closing bracket. */
    fun bracketed(open: String): MathNode {
      val close = MathNode.CLOSING_BRACKETS.getValue(open)
      if (depth >= MAX_DEPTH) return MathNode.Op(open)
      depth++
      val body = row(emptySet())
      depth--
      val closed = peekSymbol() == close || peekKey() == close
      if (closed) pos++
      return if (closed) MathNode.Fenced(open, close, body) else MathNode.row(listOf(MathNode.Op(open), body))
    }

    fun primary(): MathNode? {
      val tok = peek() ?: return null
      pos++
      // Operands that take operands: sqrt sqrt sqrt...
      if (depth >= MAX_DEPTH) return stray(tok)
      depth++
      val node = primaryOf(tok)
      depth--
      return node
    }

    private fun primaryOf(tok: Tok): MathNode? {
      return when (tok) {
        is Tok.Number -> MathNode.Num(tok.text)
        is Tok.Fraction -> MathNode.Frac(MathNode.Num(tok.num), MathNode.Num(tok.den))
        is Tok.Scripted -> {
          // Raised text with nothing before it.
          val node = LinearMathParser.parse(tok.text)
          if (tok.sup) MathNode.Scripts(MathNode.EMPTY, null, node)
          else MathNode.Scripts(MathNode.EMPTY, node, null)
        }
        is Tok.Word -> word(tok.text)
        is Tok.Symbol -> symbol(tok.text)
        is Tok.Key -> key(tok.id)
      }
    }

    fun symbol(text: String): MathNode? =
      when (text) {
        "(", "[", "{" -> bracketed(text)
        "|" -> {
          // An absolute value when another bar follows.
          val start = pos
          depth++
          val body = row(setOf("|"))
          depth--
          if (peekSymbol() == "|") {
            pos++
            MathNode.Fenced("|", "|", body)
          } else {
            pos = start
            MathNode.Op("|")
          }
        }
        "\u221a" -> MathNode.Root(operand().withoutGroupingParens())
        "\u221b" -> MathNode.Root(operand().withoutGroupingParens(), MathNode.Num("3"))
        "\u221c" -> MathNode.Root(operand().withoutGroupingParens(), MathNode.Num("4"))
        "-" -> MathNode.Op(MathSymbols.MINUS)
        "*", "\u2217", "\u2219" -> MathNode.Op("\u00d7")
        "\u2026" -> MathNode.Op("\u2026")
        else -> MathNode.Op(text)
      }

    fun word(text: String): MathNode? {
      val lower = text.lowercase(Locale.ROOT)
      MathSymbols.GREEK[lower]?.let {
        return MathNode.Ident(it)
      }
      if (lower in MathSymbols.FUNCTIONS) return function(lower)
      when (lower) {
        "sqrt" -> return MathNode.Root(operand().withoutGroupingParens())
        "pi" -> return MathNode.Ident("\u03c0")
        "inf", "infinity" -> return MathNode.Op("\u221e")
        // Dropped between parts.
        "and", "of" -> return primary()
      }
      // A letter used as a function: f of x.
      if (text in FUNCTION_LETTERS && (peek() as? Tok.Word)?.text.equals("of", ignoreCase = true)) {
        pos++
        val arg = operand()
        return MathNode.row(listOf(MathNode.Ident(text), MathNode.Fenced("(", ")", arg.withoutGroupingParens())))
      }
      if (text.length <= 3) {
        // Short runs of letters are products of variables: 2xy.
        return MathNode.row(text.map { MathNode.Ident(it.toString()) })
      }
      return MathNode.Text(text)
    }

    /** A named function and its argument, when the argument follows without brackets. */
    fun function(name: String): MathNode {
      val ident = MathNode.Ident(name)
      if (name in MathSymbols.LIMIT_FUNCTIONS) return ident
      val next = peek() ?: return ident
      val takesOperand =
        next is Tok.Word && !next.text.equals("to", ignoreCase = true) ||
          next is Tok.Number ||
          next is Tok.Key && next.id in setOf("sqrt", "cbrt", "neg", "-", "capital", "abs") ||
          next is Tok.Symbol && next.text in setOf("\u221a", "-")
      return if (takesOperand) MathNode.row(listOf(ident, operand())) else ident
    }

    fun key(id: String): MathNode? =
      when (id) {
        "+" -> MathNode.Op("+")
        "-", "neg" -> MathNode.Op(MathSymbols.MINUS)
        "pm" -> MathNode.Op("\u00b1")
        "mp" -> MathNode.Op("\u2213")
        "times" -> MathNode.Op("\u00d7")
        "div" -> MathNode.Op("\u00f7")
        "eq" -> MathNode.Op("=")
        "ne" -> MathNode.Op("\u2260")
        "lt" -> MathNode.Op("<")
        "gt" -> MathNode.Op(">")
        "le" -> MathNode.Op("\u2264")
        "ge" -> MathNode.Op("\u2265")
        "approx" -> MathNode.Op("\u2248")
        "!" -> MathNode.Op("!")
        "%" -> MathNode.Op("%")
        "," -> MathNode.Op(",")
        "dots" -> MathNode.Op("\u2026")
        "inf" -> MathNode.Op("\u221e")
        "to" -> MathNode.Op("\u2192")
        "in" -> MathNode.Op("\u2208")
        "cup" -> MathNode.Op("\u222a")
        "cap" -> MathNode.Op("\u2229")
        "implies" -> MathNode.Op("\u21d2")
        "iff" -> MathNode.Op("\u21d4")
        "therefore" -> MathNode.Op("\u2234")
        "vector" -> MathNode.UnderOver(operand(), over = MathNode.Op(MathSymbols.VECTOR))
        "unitvector" -> MathNode.UnderOver(operand(), over = MathNode.Op(MathSymbols.HAT))
        "bold" -> MathNode.Styled(MathNode.Style.BOLD, operand())
        "cross" -> MathNode.Op("\u00d7")
        "dot" -> MathNode.Op("\u00b7")
        "forall" -> MathNode.Op("\u2200")
        "exists" -> MathNode.Op("\u2203")
        "(", "[", "{" -> bracketed(id)
        "sqrt" -> root(null)
        "cbrt" -> root(MathNode.Num("3"))
        "root4" -> root(MathNode.Num("4"))
        "abs" -> {
          val body = if (hasEnd(setOf("abs"), "endabs")) partUntil("endabs") else operand()
          MathNode.Fenced("|", "|", body.withoutGroupingParens())
        }
        "fraction" -> {
          if (depth >= MAX_DEPTH) return null
          depth++
          val num = row(setOf("over", "endfraction"))
          val den =
            if (peekKey() == "over") {
              pos++
              row(setOf("endfraction"))
            } else {
              MathNode.EMPTY
            }
          depth--
          if (peekKey() == "endfraction") pos++
          MathNode.Frac(num.withoutGroupingParens(), den.withoutGroupingParens())
        }
        "log", "ln", "sin", "cos", "tan" -> function(id)
        "capital" -> {
          val next = peek()
          if (next is Tok.Word) {
            pos++
            val lower = next.text.lowercase(Locale.ROOT)
            val greek = MathSymbols.GREEK[lower]
            when {
              greek != null -> MathNode.Ident(greek.uppercase(Locale.ROOT))
              next.text.length == 1 -> MathNode.Ident(next.text.uppercase(Locale.ROOT))
              else -> word(next.text)
            }
          } else {
            null
          }
        }
        "lim" -> {
          // limit as x approaches a [of]
          val under = row(setOf("of", "endbig", "eq"))
          if ((peek() as? Tok.Word)?.text.equals("of", ignoreCase = true)) pos++
          MathNode.UnderOver(MathNode.Ident("lim"), under = under)
        }
        "sum", "int", "prod" -> {
          val symbol = when (id) {
            "sum" -> "\u2211"
            "int" -> "\u222b"
            else -> "\u220f"
          }
          val lower = row(setOf("to"))
          var upper: MathNode? = null
          if ((peek() as? Tok.Word)?.text.equals("to", ignoreCase = true) || peekKey() == "to") {
            pos++
            upper = if (hasWordAhead("of")) row(setOf("of")) else operand()
          }
          if ((peek() as? Tok.Word)?.text.equals("of", ignoreCase = true)) pos++
          if (id == "int") {
            MathNode.Scripts(MathNode.Op(symbol), lower, upper)
          } else {
            MathNode.UnderOver(MathNode.Op(symbol), lower, upper)
          }
        }
        "sumof" -> MathNode.Op("\u2211")
        "intof" -> MathNode.Op("\u222b")
        "over" -> MathNode.Op("/")
        else -> null
      }

    private fun hasWordAhead(word: String): Boolean {
      for (k in pos until toks.size) {
        val tok = toks[k]
        if (tok is Tok.Word && tok.text.equals(word, ignoreCase = true)) return true
        if (tok is Tok.Key && tok.id in setOf("eq", "endbig")) return false
      }
      return false
    }

    private fun root(index: MathNode?): MathNode {
      val body = if (hasEnd(setOf("sqrt", "cbrt", "root4"), "endroot")) partUntil("endroot")
      else operand()
      return MathNode.Root(body.withoutGroupingParens(), index)
    }
  }
}
