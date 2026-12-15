/* Copyright 2026 SandFly contributors. Licensed under the Apache License, Version 2.0. */
package io.github.aaron_gh.sandfly.utils.math

/**
 * Writes a [MathNode] as plain text with Unicode math characters, such as `x² + √(y + 1)`, for
 * apps that don't show LaTeX.
 */
object UnicodeMathWriter {
  fun write(node: MathNode): String = text(node).replace(Regex(" +"), " ").trim()

  private fun text(node: MathNode): String =
    when (node) {
      is MathNode.Row ->
        node.children.withIndex().joinToString("") { (i, child) ->
          // A space between a number and its units: 9.8 m/s².
          val space = i > 0 && node.children[i - 1] is MathNode.Num && LatexWriter.isUnit(child)
          (if (space) " " else "") + item(child)
        }
      is MathNode.Num -> node.text
      is MathNode.Ident -> node.text
      is MathNode.Op -> item(node)
      is MathNode.Text -> node.text
      is MathNode.Frac -> {
        val num = node.num
        val den = node.den
        val vulgar =
          MathSymbols.VULGAR_FRACTIONS.entries.firstOrNull {
            num is MathNode.Num && den is MathNode.Num && it.value == (num.text to den.text)
          }
        vulgar?.key?.toString() ?: (operand(num) + "/" + operand(den))
      }
      is MathNode.Root -> {
        val index = (node.index as? MathNode.Num)?.text
        val sign =
          when {
            node.index == null || index == "2" -> "\u221a"
            index == "3" -> "\u221b"
            index == "4" -> "\u221c"
            else -> null
          }
        if (sign != null) sign + operand(node.radicand)
        else "root(" + text(node.index!!) + ", " + text(node.radicand) + ")"
      }
      is MathNode.Scripts -> {
        val base = if (node.base is MathNode.Row || node.base is MathNode.Frac) "(" + text(node.base) + ")"
        else text(node.base)
        base + (node.sub?.let { script(it, MathSymbols.TO_SUBSCRIPT, "_") } ?: "") +
          (node.sup?.let { script(it, MathSymbols.TO_SUPERSCRIPT, "^") } ?: "")
      }
      is MathNode.UnderOver -> {
        val over = (node.over as? MathNode.Op)?.text?.let { MathSymbols.accent(it) }
        val combining =
          when (over) {
            MathSymbols.BAR -> "\u0305"
            MathSymbols.HAT -> "\u0302"
            MathSymbols.VECTOR -> "\u20d7"
            MathSymbols.DOT -> "\u0307"
            MathSymbols.DOUBLE_DOT -> "\u0308"
            MathSymbols.TILDE -> "\u0303"
            else -> null
          }
        val base = text(node.base)
        if (combining != null && node.under == null && base.length == 1) {
          base + combining
        } else {
          base + (node.under?.let { script(it, MathSymbols.TO_SUBSCRIPT, "_") } ?: "") +
            (node.over?.let { script(it, MathSymbols.TO_SUPERSCRIPT, "^") } ?: "")
        }
      }
      is MathNode.Fenced ->
        if (node.body is MathNode.Table) {
          node.open + table(node.body) + node.close
        } else {
          node.open + text(node.body) + node.close
        }
      is MathNode.Table -> "[" + table(node) + "]"
      is MathNode.Chem -> text(node.body)
      is MathNode.Unit -> node.symbol
      is MathNode.Styled ->
        if (node.style == MathNode.Style.BOLD) bold(text(node.body)) else text(node.body)
    }

  /** Mathematical bold letters, such as 𝐯 for a vector v. */
  private fun bold(text: String): String =
    buildString {
      for (c in text) {
        when (c) {
          in 'a'..'z' -> appendCodePoint(0x1D41A + (c - 'a'))
          in 'A'..'Z' -> appendCodePoint(0x1D400 + (c - 'A'))
          else -> append(c)
        }
      }
    }

  private fun table(table: MathNode.Table): String =
    table.rows.joinToString("; ") { row -> row.joinToString(", ") { text(it) } }

  private fun item(node: MathNode): String {
    if (node !is MathNode.Op) return text(node)
    val t = node.text
    return when {
      t in MathSymbols.INVISIBLE -> ""
      t in MathSymbols.RELATIONS || t in MathSymbols.SPACED_OPERATORS -> " $t "
      t == "," -> ", "
      else -> t
    }
  }

  /** An operand of `/` or a root, in brackets unless it is one item. */
  private fun operand(node: MathNode): String {
    val inner = text(node)
    return if (node.isSimple() && !inner.contains(' ') || node is MathNode.Fenced) inner else "($inner)"
  }

  /** Raised or lowered characters where every character has one, else `^(...)`. */
  private fun script(node: MathNode, map: Map<Char, Char>, marker: String): String {
    val plain = text(node).replace(" ", "").replace(MathSymbols.MINUS, "-")
    if (plain.isNotEmpty() && plain.all { it in map }) return plain.map { map.getValue(it) }.joinToString("")
    if (node is MathNode.Op && node.text.all { it.toString() == MathSymbols.PRIME }) return node.text
    return if (plain.length == 1) marker + plain else "$marker($plain)"
  }
}
