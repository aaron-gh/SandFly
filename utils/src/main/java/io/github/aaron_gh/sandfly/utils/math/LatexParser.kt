/* Copyright 2026 SandFly contributors. Licensed under the Apache License, Version 2.0. */
package io.github.aaron_gh.sandfly.utils.math

/**
 * Reads the math part of LaTeX, without delimiters such as `$`, into a [MathNode]. Unknown
 * commands become their names; unbalanced braces end the group at the end of the text.
 */
object LatexParser {
  /** Longest LaTeX read; longer text is cut, which keeps speech and braille fast. */
  const val MAX_LENGTH = 4000

  /** Deepest nesting of groups read; deeper groups are read as text. */
  private const val MAX_DEPTH = 64

  fun parse(latex: String): MathNode {
    val source = if (latex.length > MAX_LENGTH) latex.substring(0, MAX_LENGTH) else latex
    val reader = Reader(tokenize(source).toMutableList())
    return reader.rowUntil(emptySet()).groupBrackets()
  }

  private sealed class Tok {
    data class Command(val name: String) : Tok()

    data class Chars(val text: String, val number: Boolean, val spaceBefore: Boolean = false) :
      Tok()

    data class Special(val char: Char) : Tok()
  }

  private fun tokenize(text: String): List<Tok> {
    val out = ArrayList<Tok>()
    var i = 0
    // Whether whitespace came before the next token, kept for the words of \text.
    var space = false
    while (i < text.length) {
      val c = text[i]
      if (c.isWhitespace()) {
        space = true
        i++
        continue
      }
      val spaceBefore = space
      space = false
      when {
        c == '\\' -> {
          var j = i + 1
          if (j < text.length && text[j].isLetter()) {
            while (j < text.length && text[j].isLetter()) j++
            out.add(Tok.Command(text.substring(i + 1, j)))
            // A star after a command name, as in \operatorname*, changes only the layout.
            if (j < text.length && text[j] == '*') j++
          } else if (j < text.length) {
            out.add(Tok.Command(text[j].toString()))
            j++
          }
          i = j
        }
        c == '%' -> {
          // A comment runs to the end of the line.
          while (i < text.length && text[i] != '\n') i++
        }
        c.isDigit() || c == '.' && i + 1 < text.length && text[i + 1].isDigit() -> {
          var j = i
          val number = StringBuilder()
          while (j < text.length) {
            when {
              text[j].isDigit() -> number.append(text[j++])
              text[j] == '.' && j + 1 < text.length && text[j + 1].isDigit() ->
                number.append(text[j++])
              // 123{,}456: a comma that groups digits.
              text.startsWith("{,}", j) && j + 3 < text.length && text[j + 3].isDigit() -> {
                number.append(',')
                j += 3
              }
              else -> break
            }
          }
          out.add(Tok.Chars(number.toString(), true, spaceBefore))
          i = j
        }
        c in "{}^_&'~" -> {
          out.add(Tok.Special(c))
          i++
        }
        else -> {
          val end = i + Character.charCount(text.codePointAt(i))
          out.add(Tok.Chars(text.substring(i, end), false, spaceBefore))
          i = end
        }
      }
    }
    return out
  }

  private class Reader(val toks: MutableList<Tok>) {
    var pos = 0
    var depth = 0

    fun peek(): Tok? = toks.getOrNull(pos)

    fun isSpecial(char: Char): Boolean = (peek() as? Tok.Special)?.char == char

    fun isCommand(name: String): Boolean = (peek() as? Tok.Command)?.name == name

    /** Items up to the end, a closing brace or one of [stops], which is left unread. */
    fun rowUntil(stops: Set<String>): MathNode {
      val items = ArrayList<MathNode>()
      while (pos < toks.size) {
        val tok = peek()
        if (tok is Tok.Special && tok.char == '}') break
        if (tok is Tok.Special && tok.char == '&' && "&" in stops) break
        if (tok is Tok.Command && tok.name in stops) break
        val item = scripted() ?: continue
        items.add(item)
        previousItem = item
      }
      return MathNode.row(items)
    }

    /** The item read last in the row being read, to tell units after a number. */
    var previousItem: MathNode? = null

    /** [text] as units when it follows a number, as in 9.8\,\mathrm{m/s^2}, else null. */
    private fun unitsAfterNumber(text: String): MathNode? {
      val previous = previousItem
      val afterNumber = previous is MathNode.Num ||
        previous is MathNode.Row && previous.children.lastOrNull() is MathNode.Num
      return if (afterNumber) ScienceNotation.parseUnits(text) else null
    }

    /** An item with any subscripts, superscripts and primes after it. */
    fun scripted(): MathNode? {
      val base = atom() ?: return null
      var sub: MathNode? = null
      var sup: MathNode? = null
      var primes = 0
      // \limits puts the limits of an integral below and above it.
      var limits = false
      while (true) {
        when {
          isSpecial('_') && sub == null -> {
            pos++
            sub = argument()
          }
          isSpecial('^') && sup == null -> {
            pos++
            sup = argument()
          }
          isSpecial('\'') -> {
            pos++
            primes++
          }
          isCommand("limits") -> {
            pos++
            limits = true
          }
          isCommand("nolimits") -> pos++
          else -> break
        }
      }
      if (primes > 0) {
        val primeOp = MathNode.Op(MathSymbols.PRIME.repeat(primes))
        sup = if (sup == null) primeOp else MathNode.row(listOf(primeOp, sup))
      }
      if (sub == null && sup == null) return base
      if (limits && primes == 0) return MathNode.UnderOver(base, sub, sup)
      return MathNode.Scripts(base, sub, sup)
    }

    /** A braced group or a single item, as taken by `^`, `_` and commands. */
    fun argument(): MathNode {
      if (isSpecial('{')) return group()
      // An unbraced argument is one character: \frac12 is 1 over 2.
      val tok = peek()
      if (tok is Tok.Chars && tok.number && tok.text.length > 1) {
        toks[pos] = Tok.Chars(tok.text.substring(1), true)
        return MathNode.Num(tok.text.substring(0, 1))
      }
      return atom() ?: MathNode.EMPTY
    }

    fun group(): MathNode {
      pos++ // {
      if (depth >= MAX_DEPTH) {
        val text = rawGroupContent()
        return MathNode.Text(text)
      }
      depth++
      val row = rowUntil(emptySet())
      depth--
      if (isSpecial('}')) pos++
      return row
    }

    /** The text of a braced group, for \text and environment names, with the braces read. */
    /**
     * The text of a braced group, for \text and environment names, with the braces read.
     * [verbatim] keeps commands and inner braces, for chemistry and units.
     */
    fun rawBraced(verbatim: Boolean = false): String {
      if (!isSpecial('{')) return (atom() as? MathNode.Ident)?.text ?: ""
      pos++
      return rawGroupContent(verbatim)
    }

    private fun rawGroupContent(verbatim: Boolean = false): String {
      val sb = StringBuilder()
      var level = 0
      while (pos < toks.size) {
        when (val tok = toks[pos]) {
          is Tok.Special ->
            when (tok.char) {
              '{' -> {
                level++
                if (verbatim) sb.append('{')
              }
              '}' -> {
                if (level == 0) {
                  pos++
                  return sb.toString()
                }
                level--
                if (verbatim) sb.append('}')
              }
              '~' -> sb.append(' ')
              else -> sb.append(tok.char)
            }
          is Tok.Chars -> {
            if (tok.spaceBefore && sb.isNotEmpty()) sb.append(' ')
            sb.append(tok.text)
          }
          is Tok.Command ->
            when {
              verbatim -> {
                sb.append('\\').append(tok.name)
              }
              tok.name in setOf(" ", ",", ";", ":", "quad", "qquad") -> sb.append(' ')
              else ->
                sb.append(
                  if (tok.name.length == 1 && !tok.name[0].isLetter()) tok.name else " "
                )
            }
        }
        pos++
      }
      return sb.toString()
    }

    fun atom(): MathNode? {
      val tok = peek() ?: return null
      pos++
      return when (tok) {
        is Tok.Chars ->
          when {
            tok.number -> MathNode.Num(tok.text)
            tok.text[0].isLetter() -> MathNode.Ident(tok.text)
            tok.text == "-" -> MathNode.Op(MathSymbols.MINUS)
            else -> MathNode.Op(tok.text)
          }
        is Tok.Special ->
          when (tok.char) {
            '{' -> {
              pos--
              group()
            }
            '}' -> null
            '~' -> null
            '&' -> null
            // A script with no base, as in {}^{14}C or a stray ^.
            '^', '_' -> {
              pos--
              MathNode.EMPTY
            }
            else -> MathNode.Op(tok.char.toString())
          }
        is Tok.Command -> {
          // Commands take arguments that can be commands: \sqrt\sqrt\sqrt...
          if (depth >= MAX_DEPTH) return MathNode.Ident(tok.name)
          depth++
          val node = command(tok.name)
          depth--
          node
        }
      }
    }

    fun command(name: String): MathNode? {
      MathSymbols.GREEK[name]?.let {
        return MathNode.Ident(it)
      }
      MathSymbols.COMMAND_SYMBOLS[name]?.let {
        return MathNode.Op(it)
      }
      if (name in MathSymbols.FUNCTIONS) return MathNode.Ident(name)
      return when (name) {
        "frac", "dfrac", "tfrac", "cfrac" -> {
          val num = argument()
          val den = argument()
          MathNode.Frac(num, den)
        }
        "binom", "dbinom", "tbinom", "choose" -> {
          val top = argument()
          val bottom = argument()
          MathNode.Fenced("(", ")", MathNode.Table(listOf(listOf(top), listOf(bottom))))
        }
        "sqrt" -> {
          var index: MathNode? = null
          if ((peek() as? Tok.Chars)?.text == "[") {
            pos++
            index = rowUntilBracket()
          }
          MathNode.Root(argument(), index)
        }
        "left", "bigl", "Bigl", "biggl", "Biggl" -> {
          val open = delimiter()
          val body = rowUntil(setOf("right", "bigr", "Bigr", "biggr", "Biggr"))
          val close = if (pos < toks.size && peek() is Tok.Command) {
            pos++
            delimiter()
          } else {
            ""
          }
          if (open.isEmpty() && close.isEmpty()) body else MathNode.Fenced(open, close, body)
        }
        "right", "bigr", "Bigr", "biggr", "Biggr", "middle", "big", "Big", "bigg", "Bigg" -> {
          val d = delimiter()
          if (d.isEmpty()) null else MathNode.Op(d)
        }
        "text", "textrm", "textit", "textbf", "mbox", "textnormal", "hbox" -> {
          val text = rawBraced().trim()
          unitsAfterNumber(text) ?: MathNode.Text(text)
        }
        "mathrm", "operatorname", "mathit", "mathsf", "mathtt" -> {
          val text = rawBraced().trim()
          unitsAfterNumber(text)?.let {
            return it
          }
          when {
            text.isEmpty() -> null
            text.all { it.isDigit() || it == '.' } -> MathNode.Num(text)
            else -> MathNode.Ident(text)
          }
        }
        "mathbb", "Bbb", "mathbbm" -> {
          val text = rawBraced().trim()
          val letter = text.singleOrNull()
          MathNode.Ident(letter?.let { MathSymbols.DOUBLE_STRUCK[it] } ?: text)
        }
        "mathbf", "boldsymbol", "bm", "pmb", "vb", "vec*", "symbf", "mathbfit" ->
          MathNode.Styled(MathNode.Style.BOLD, argument())
        "mathcal", "mathscr", "symscr" -> MathNode.Styled(MathNode.Style.SCRIPT, argument())
        "mathfrak", "symfrak" -> MathNode.Styled(MathNode.Style.FRAKTUR, argument())
        // physics package: a unit vector, bold with a hat.
        "vu" ->
          MathNode.UnderOver(
            MathNode.Styled(MathNode.Style.BOLD, argument()),
            over = MathNode.Op(MathSymbols.HAT),
          )
        "displaystyle" -> null
        // physics package: derivatives, bars and Dirac notation.
        "dv", "dd", "odv", "pdv", "pd" -> derivative(if (name.startsWith("p")) MathSymbols.PARTIAL else "d")
        "abs", "Abs" -> MathNode.Fenced("|", "|", argument())
        "norm", "Norm" -> MathNode.Fenced("\u2016", "\u2016", argument())
        "bra" -> MathNode.Fenced("\u27e8", "|", argument())
        "ket" -> MathNode.Fenced("|", "\u27e9", argument())
        "braket", "ip", "innerproduct" -> {
          val left = argument()
          val right = if (isSpecial('{')) argument() else left
          MathNode.Fenced("\u27e8", "\u27e9", MathNode.Row(listOf(left, MathNode.Op("|"), right)))
        }
        "expval", "ev" -> MathNode.Fenced("\u27e8", "\u27e9", argument())
        // mhchem chemistry, and its physical units.
        "ce" -> ScienceNotation.parseChemistry(rawBraced(verbatim = true))
        "pu", "si", "unit" -> {
          val text = rawBraced(verbatim = true)
          ScienceNotation.parseUnits(text) ?: MathNode.Text(text)
        }
        // siunitx quantities: a number and its units.
        "SI", "qty", "SIrange", "qtyrange" -> {
          val number = LatexParser.parse(rawBraced(verbatim = true))
          val text = rawBraced(verbatim = true)
          val units = ScienceNotation.parseUnits(text) ?: MathNode.Text(text)
          MathNode.row(listOf(number, units))
        }
        "num" -> MathNode.Num(rawBraced().trim().replace(" ", ""))
        "bar", "overline" -> MathNode.UnderOver(argument(), over = MathNode.Op(MathSymbols.BAR))
        "hat", "widehat" -> MathNode.UnderOver(argument(), over = MathNode.Op(MathSymbols.HAT))
        "vec", "overrightarrow" ->
          MathNode.UnderOver(argument(), over = MathNode.Op(MathSymbols.VECTOR))
        "dot" -> MathNode.UnderOver(argument(), over = MathNode.Op(MathSymbols.DOT))
        "ddot" -> MathNode.UnderOver(argument(), over = MathNode.Op(MathSymbols.DOUBLE_DOT))
        "tilde", "widetilde" -> MathNode.UnderOver(argument(), over = MathNode.Op(MathSymbols.TILDE))
        "underline" -> MathNode.UnderOver(argument(), under = MathNode.Op(MathSymbols.UNDERLINE))
        "overset", "stackrel" -> {
          val over = argument()
          MathNode.UnderOver(argument(), over = over)
        }
        "underset" -> {
          val under = argument()
          MathNode.UnderOver(argument(), under = under)
        }
        "overbrace", "underbrace" -> argument()
        "begin" -> environment(rawBraced().trim())
        "end" -> {
          rawBraced()
          null
        }
        "pmod" -> MathNode.Fenced("(", ")", MathNode.row(listOf(MathNode.Ident("mod"), argument())))
        "bmod", "mod" -> MathNode.Ident("mod")
        "not" -> {
          val next = atom()
          if (next is MathNode.Op && next.text == "=") MathNode.Op("\u2260") else next
        }
        "{" -> MathNode.Op("{")
        "}" -> MathNode.Op("}")
        "|" -> MathNode.Op("\u2016")
        "%", "$", "&", "#", "_" -> MathNode.Op(name)
        // Spacing and style commands.
        ",", ";", ":", "!", " ", "quad", "qquad", "textstyle", "scriptstyle",
        "scriptscriptstyle", "nonumber", "notag", "label", "tag", "limits", "nolimits",
        "left.", "right.", "hfill", "\\", "cr", "newline", "hline", "hspace", "vspace",
        "phantom", "hphantom", "vphantom" -> {
          if (name in setOf("label", "tag", "hspace", "vspace", "phantom", "hphantom", "vphantom")) {
            rawBraced()
          }
          null
        }
        else -> MathNode.Ident(name)
      }
    }

    /**
     * \dv{f}{x}, \dv[2]{f}{x} and \dv{x}: a derivative as the fraction it stands for, d f over
     * d x, which speech reads as "the derivative of f with respect to x".
     */
    private fun derivative(d: String): MathNode {
      var order: MathNode? = null
      if ((peek() as? Tok.Chars)?.text == "[") {
        pos++
        order = rowUntilBracket()
      }
      val first = argument()
      val second = if (isSpecial('{')) argument() else null
      val dNode = MathNode.Ident(d)
      val top = if (order != null) MathNode.Scripts(dNode, sup = order) else dNode
      val (function, variable) = if (second != null) first to second else null to first
      val bottom =
        MathNode.Row(listOf(dNode, if (order != null) MathNode.Scripts(variable, sup = order) else variable))
      return MathNode.Frac(
        if (function != null) MathNode.Row(listOf(top, function)) else top,
        bottom,
      )
    }

    /** Items up to an unbraced `]`, for the index of \sqrt[n]. */
    private fun rowUntilBracket(): MathNode {
      val items = ArrayList<MathNode>()
      while (pos < toks.size) {
        val tok = peek()
        if (tok is Tok.Chars && tok.text == "]") {
          pos++
          break
        }
        if (tok is Tok.Special && tok.char == '}') break
        val item = scripted() ?: continue
        items.add(item)
      }
      return MathNode.row(items)
    }

    /** The bracket after \left or \right: empty for `.`. */
    private fun delimiter(): String {
      val tok = peek() ?: return ""
      pos++
      return when (tok) {
        is Tok.Chars -> if (tok.text == ".") "" else tok.text
        is Tok.Command ->
          when (tok.name) {
            "{", "lbrace" -> "{"
            "}", "rbrace" -> "}"
            "|", "Vert", "lVert", "rVert" -> "\u2016"
            "vert", "lvert", "rvert" -> "|"
            else -> MathSymbols.COMMAND_SYMBOLS[tok.name] ?: ""
          }
        is Tok.Special -> ""
      }
    }

    private fun environment(name: String): MathNode {
      if (name == "array" || name == "alignedat" || name == "alignat") {
        // Column layout argument.
        if (isSpecial('{')) rawBraced()
      }
      val rows = ArrayList<List<MathNode>>()
      var cells = ArrayList<MathNode>()
      while (pos < toks.size) {
        if (isCommand("end")) {
          pos++
          rawBraced()
          break
        }
        val cell = rowUntil(setOf("&", "\\", "cr", "end", "hline"))
        cells.add(cell)
        when {
          isSpecial('&') -> pos++
          isCommand("\\") || isCommand("cr") -> {
            pos++
            // An optional row gap, as in \\[2pt].
            if ((peek() as? Tok.Chars)?.text == "[") {
              while (pos < toks.size && (peek() as? Tok.Chars)?.text != "]") pos++
              pos++
            }
            rows.add(cells)
            cells = ArrayList()
          }
          isCommand("hline") -> pos++
          isSpecial('}') -> pos++
        }
      }
      if (cells.any { it != MathNode.EMPTY }) rows.add(cells)
      val table = MathNode.Table(rows.filter { row -> row.any { it != MathNode.EMPTY } })
      return when (name.removeSuffix("*")) {
        "pmatrix" -> MathNode.Fenced("(", ")", table)
        "bmatrix" -> MathNode.Fenced("[", "]", table)
        "Bmatrix" -> MathNode.Fenced("{", "}", table)
        "vmatrix" -> MathNode.Fenced("|", "|", table)
        "Vmatrix" -> MathNode.Fenced("\u2016", "\u2016", table)
        "cases", "dcases" -> MathNode.Fenced("{", "", table)
        else -> if (table.rows.size == 1 && table.rows[0].size == 1) table.rows[0][0] else table
      }
    }
  }
}
