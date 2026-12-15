/* Copyright 2026 SandFly contributors. Licensed under the Apache License, Version 2.0. */
package io.github.aaron_gh.sandfly.utils.math

/** Writes a [MathNode] as LaTeX math, without delimiters. */
object LatexWriter {
  fun write(node: MathNode): String = StringBuilder().also { append(it, node) }.toString().trim()

  private fun append(sb: StringBuilder, node: MathNode) {
    when (node) {
      is MathNode.Row -> {
        var previous: MathNode? = null
        for (child in node.children) {
          // 9.8\,\mathrm{m}: a thin space between a number and its units.
          if (previous is MathNode.Num && isUnit(child)) sb.append("\\,")
          // x^2 y and \frac{1}{2} x: a space after a script or structure keeps items apart.
          if (previous != null && child !is MathNode.Op && child !is MathNode.Fenced &&
            sb.isNotEmpty() && sb.last() != ' ' &&
            (previous is MathNode.Scripts || previous is MathNode.UnderOver ||
              previous is MathNode.Frac || previous is MathNode.Root || previous is MathNode.Text ||
              previous is MathNode.Ident && previous.text.length > 1)) {
            sb.append(' ')
          }
          previous = child
          val spaced = child is MathNode.Op && (child.text in MathSymbols.RELATIONS ||
            child.text in MathSymbols.SPACED_OPERATORS) && sb.isNotEmpty()
          if (spaced) sb.trimEndSpaces().append(' ')
          appendPiece(sb, child)
          if (spaced || child is MathNode.Op && child.text == ",") sb.append(' ')
        }
      }
      is MathNode.Num -> appendPiece(sb, node.text.replace(",", "{,}"))
      is MathNode.Ident -> appendPiece(sb, ident(node.text))
      is MathNode.Op -> appendPiece(sb, op(node.text))
      is MathNode.Text -> appendPiece(sb, "\\text{" + escapeText(node.text) + "}")
      is MathNode.Frac -> {
        appendPiece(sb, "\\frac")
        braced(sb, node.num)
        braced(sb, node.den)
      }
      is MathNode.Root -> {
        appendPiece(sb, "\\sqrt")
        node.index?.let {
          sb.append('[')
          append(sb, it)
          sb.append(']')
        }
        braced(sb, node.radicand)
      }
      is MathNode.Scripts -> {
        if (node.base is MathNode.Scripts || node.base is MathNode.Frac) braced(sb, node.base)
        else append(sb, node.base)
        if (node.base == MathNode.EMPTY) sb.append("{}")
        node.sub?.let {
          sb.append('_')
          script(sb, it)
        }
        node.sup?.let {
          if (it is MathNode.Op && it.text.all { c -> c.toString() == MathSymbols.PRIME }) {
            sb.append("'".repeat(it.text.length))
          } else {
            sb.append('^')
            script(sb, it)
          }
        }
      }
      is MathNode.UnderOver -> underOver(sb, node)
      is MathNode.Fenced -> fenced(sb, node)
      is MathNode.Table -> environment(sb, "matrix", node)
      is MathNode.Chem -> appendPiece(sb, "\\ce{" + chemistry(node.body).trim() + "}")
      is MathNode.Unit -> appendPiece(sb, "\\mathrm{" + escapeText(node.symbol) + "}")
      is MathNode.Styled -> {
        appendPiece(
          sb,
          when (node.style) {
            MathNode.Style.BOLD -> "\\mathbf"
            MathNode.Style.SCRIPT -> "\\mathcal"
            MathNode.Style.FRAKTUR -> "\\mathfrak"
          },
        )
        braced(sb, node.body)
      }
    }
  }

  /** mhchem's text for a chemical formula or equation, such as 2H2 + O2 -> 2H2O. */
  private fun chemistry(node: MathNode): String =
    when (node) {
      is MathNode.Row -> node.children.joinToString("") { chemistry(it) }
      is MathNode.Num, is MathNode.Ident, is MathNode.Text ->
        (node as? MathNode.Num)?.text ?: (node as? MathNode.Ident)?.text ?: (node as MathNode.Text).text
      is MathNode.Op ->
        when (node.text) {
          "+" -> " + "
          "\u2192" -> " -> "
          "\u2190" -> " <- "
          "\u21cc" -> " <=> "
          "\u2194" -> " <-> "
          "\u00b7" -> "*"
          MathSymbols.MINUS -> "-"
          else -> node.text
        }
      is MathNode.Scripts -> {
        val base = chemistry(node.base)
        val sub = node.sub?.let { chemistry(it) }.orEmpty()
        val sup = node.sup?.let { "^{" + chemistry(it).trim() + "}" }.orEmpty()
        base + sub + sup
      }
      is MathNode.Fenced -> node.open + chemistry(node.body) + node.close
      else -> write(node)
    }

  private fun underOver(sb: StringBuilder, node: MathNode.UnderOver) {
    val base = node.base
    val baseText = (base as? MathNode.Op)?.text ?: (base as? MathNode.Ident)?.text
    if (baseText in MathSymbols.LARGE_OPERATORS || baseText in MathSymbols.LIMIT_FUNCTIONS) {
      append(sb, base)
      // An integral with its limits below and above it.
      if (baseText in MathSymbols.INTEGRALS) sb.append("\\limits")
      node.under?.let {
        sb.append('_')
        script(sb, it)
      }
      node.over?.let {
        sb.append('^')
        script(sb, it)
      }
      return
    }
    val over = (node.over as? MathNode.Op)?.text?.let { MathSymbols.accent(it) }
    val under = (node.under as? MathNode.Op)?.text?.let { MathSymbols.accent(it) }
    val single = base is MathNode.Ident && base.text.length == 1
    val accent =
      when {
        node.under != null && under != MathSymbols.UNDERLINE -> null
        node.under != null && node.over != null -> null
        node.under != null -> "underline"
        over == MathSymbols.BAR -> if (single) "bar" else "overline"
        over == MathSymbols.HAT -> if (single) "hat" else "widehat"
        over == MathSymbols.VECTOR -> if (single) "vec" else "overrightarrow"
        over == MathSymbols.DOT -> "dot"
        over == MathSymbols.DOUBLE_DOT -> "ddot"
        over == MathSymbols.TILDE -> if (single) "tilde" else "widetilde"
        else -> null
      }
    if (accent != null) {
      appendPiece(sb, "\\$accent")
      braced(sb, base)
      return
    }
    var inner = StringBuilder()
    append(inner, base)
    node.over?.let {
      val wrapped = StringBuilder("\\overset")
      braced(wrapped, it)
      wrapped.append('{').append(inner).append('}')
      inner = wrapped
    }
    node.under?.let {
      val wrapped = StringBuilder("\\underset")
      braced(wrapped, it)
      wrapped.append('{').append(inner).append('}')
      inner = wrapped
    }
    appendPiece(sb, inner.toString())
  }

  private fun fenced(sb: StringBuilder, node: MathNode.Fenced) {
    val body = node.body
    if (body is MathNode.Table) {
      val env =
        when {
          node.open == "(" && node.close == ")" -> "pmatrix"
          node.open == "[" && node.close == "]" -> "bmatrix"
          node.open == "{" && node.close == "}" -> "Bmatrix"
          node.open == "|" && node.close == "|" -> "vmatrix"
          node.open == "\u2016" -> "Vmatrix"
          node.open == "{" && node.close.isEmpty() -> "cases"
          else -> null
        }
      if (env != null) {
        environment(sb, env, body)
        return
      }
    }
    val tall = containsTall(body)
    appendPiece(sb, if (tall) "\\left" + delimiter(node.open) else delimiter(node.open, plain = true))
    append(sb, body)
    appendPiece(
      sb,
      if (tall) "\\right" + delimiter(node.close) else delimiter(node.close, plain = true),
    )
  }

  private fun delimiter(text: String, plain: Boolean = false): String =
    when (text) {
      "" -> if (plain) "" else "."
      "{" -> "\\{"
      "}" -> "\\}"
      "\u2016" -> "\\|"
      "\u27e8" -> "\\langle "
      "\u27e9" -> "\\rangle "
      "\u230a" -> "\\lfloor "
      "\u230b" -> "\\rfloor "
      "\u2308" -> "\\lceil "
      "\u2309" -> "\\rceil "
      else -> text
    }

  private fun containsTall(node: MathNode): Boolean =
    when (node) {
      is MathNode.Frac, is MathNode.Table -> true
      is MathNode.Row -> node.children.any { containsTall(it) }
      is MathNode.Scripts -> containsTall(node.base)
      is MathNode.Root -> containsTall(node.radicand)
      is MathNode.Fenced -> containsTall(node.body)
      is MathNode.UnderOver ->
        (node.base as? MathNode.Op)?.text in MathSymbols.LARGE_OPERATORS || containsTall(node.base)
      else -> false
    }

  private fun environment(sb: StringBuilder, name: String, table: MathNode.Table) {
    appendPiece(sb, "\\begin{$name}")
    table.rows.forEachIndexed { r, row ->
      if (r > 0) sb.append(" \\\\")
      row.forEachIndexed { c, cell ->
        if (c > 0) sb.append(" &")
        sb.append(' ')
        append(sb, cell)
      }
    }
    sb.append(" \\end{$name}")
  }

  private fun braced(sb: StringBuilder, node: MathNode) {
    sb.append('{')
    append(sb, node)
    sb.trimEndSpaces()
    sb.append('}')
  }

  /** A script: a single character needs no braces. */
  private fun script(sb: StringBuilder, node: MathNode) {
    val text = StringBuilder().also { append(it, node) }.toString().trim()
    if (text.length == 1 && text[0] != '{') sb.append(text) else sb.append('{').append(text).append('}')
  }

  private fun ident(text: String): String {
    if (text.length == 1 || Character.charCount(text.codePointAt(0)) == text.length) {
      MathSymbols.GREEK_COMMAND[text]?.let {
        return "\\$it"
      }
      MathSymbols.DOUBLE_STRUCK.entries.firstOrNull { it.value == text }?.let {
        return "\\mathbb{${it.key}}"
      }
      MathSymbols.SYMBOL_COMMAND[text]?.let {
        return "\\$it"
      }
      return text
    }
    if (text in MathSymbols.FUNCTIONS) return "\\$text"
    return "\\mathrm{" + escapeText(text) + "}"
  }

  private fun op(text: String): String {
    if (text in MathSymbols.INVISIBLE) return ""
    if (text == MathSymbols.MINUS) return "-"
    if (text.isNotEmpty() && text.all { it.toString() == MathSymbols.PRIME }) {
      return "'".repeat(text.length)
    }
    MathSymbols.SYMBOL_COMMAND[text]?.let {
      return "\\$it"
    }
    return when (text) {
      "{" -> "\\{"
      "}" -> "\\}"
      "%" -> "\\%"
      "#" -> "\\#"
      "&" -> "\\&"
      "$" -> "\\$"
      "_" -> "\\_"
      "\u2016" -> "\\|"
      else -> text
    }
  }

  private fun escapeText(text: String): String =
    text.replace("\\", "\\textbackslash ").replace("{", "\\{").replace("}", "\\}")
      .replace("%", "\\%").replace("$", "\\$").replace("&", "\\&").replace("#", "\\#")
      .replace("_", "\\_")

  /** Appends [piece], with a space when a command name would otherwise run into a letter. */
  private fun appendPiece(sb: StringBuilder, piece: String) {
    if (piece.isEmpty()) return
    if (endsWithCommandName(sb) && (piece[0].isLetter())) sb.append(' ')
    sb.append(piece)
  }

  private fun appendPiece(sb: StringBuilder, node: MathNode) = append(sb, node)

  internal fun isUnit(node: MathNode): Boolean =
    node is MathNode.Unit || node is MathNode.Scripts && node.base is MathNode.Unit

  private fun endsWithCommandName(sb: StringBuilder): Boolean {
    var i = sb.length - 1
    if (i < 0 || !sb[i].isLetter()) return false
    while (i >= 0 && sb[i].isLetter()) i--
    return i >= 0 && sb[i] == '\\'
  }

  private fun StringBuilder.trimEndSpaces(): StringBuilder {
    while (isNotEmpty() && this[length - 1] == ' ') setLength(length - 1)
    return this
  }
}
