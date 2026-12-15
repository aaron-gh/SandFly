/* Copyright 2026 SandFly contributors. Licensed under the Apache License, Version 2.0. */
package io.github.aaron_gh.sandfly.utils.math

/**
 * A math expression, built from MathML on screen, LaTeX, Nemeth braille or typed math, and turned
 * into speech, braille or LaTeX. The kinds follow MathML presentation markup.
 */
sealed class MathNode {
  /** Items side by side, such as the terms and operators of `x + 1`. */
  data class Row(val children: List<MathNode>) : MathNode()

  /** A number, such as `3.14`. */
  data class Num(val text: String) : MathNode()

  /** A variable or function name, such as `x`, `π` or `sin`. */
  data class Ident(val text: String) : MathNode()

  /** An operator, relation, separator or bracket, such as `+`, `=` or `(`. */
  data class Op(val text: String) : MathNode()

  /** Words inside math. */
  data class Text(val text: String) : MathNode()

  data class Frac(val num: MathNode, val den: MathNode) : MathNode()

  /** A square root when [index] is null. */
  data class Root(val radicand: MathNode, val index: MathNode? = null) : MathNode()

  /** A base with a subscript, a superscript or both. */
  data class Scripts(val base: MathNode, val sub: MathNode? = null, val sup: MathNode? = null) :
    MathNode()

  /** A base with something below it, above it or both: limits, accents and bars. */
  data class UnderOver(val base: MathNode, val under: MathNode? = null, val over: MathNode? = null) :
    MathNode()

  /** Brackets around [body]. [close] is empty for an unmatched brace, as in a cases block. */
  data class Fenced(val open: String, val close: String, val body: MathNode) : MathNode()

  /** A matrix or other grid, row by row. */
  data class Table(val rows: List<List<MathNode>>) : MathNode()

  /** A chemical formula or equation, as mhchem's \ce writes it: elements, counts, charges, arrows. */
  data class Chem(val body: MathNode) : MathNode()

  /** A unit of measure by its symbol, such as "m", "kg" or "°C". */
  data class Unit(val symbol: String) : MathNode()

  /** Letters in bold or another style, as vectors and sets are written. */
  data class Styled(val style: Style, val body: MathNode) : MathNode()

  enum class Style {
    BOLD,
    SCRIPT,
    FRAKTUR,
  }

  companion object {
    /** A row of [items], without nested rows; a single item stands for itself. */
    fun row(items: List<MathNode>): MathNode {
      val flat = ArrayList<MathNode>()
      for (item in items) {
        if (item is Row) flat.addAll(item.children) else flat.add(item)
      }
      return if (flat.size == 1) flat[0] else Row(flat)
    }

    val EMPTY: MathNode = Row(emptyList())

    /** Brackets that open a group, and the bracket that closes each. */
    val CLOSING_BRACKETS =
      mapOf(
        "(" to ")",
        "[" to "]",
        "{" to "}",
        "\u27e8" to "\u27e9",
        "|" to "|",
        "\u2016" to "\u2016",
        "\u230a" to "\u230b",
        "\u2308" to "\u2309",
      )
  }
}

/** Whether this is a single number, letter or symbol, possibly negative. */
fun MathNode.isSimple(): Boolean =
  when (this) {
    is MathNode.Num -> true
    is MathNode.Ident -> true
    is MathNode.Op -> true
    is MathNode.Text -> true
    is MathNode.Unit -> true
    is MathNode.Styled -> body.isSimple()
    is MathNode.Row ->
      children.size == 2 && children[0].isMinus() && children[1] is MathNode.Num ||
        children.size == 1 && children[0].isSimple()
    else -> false
  }

fun MathNode.isMinus(): Boolean =
  this is MathNode.Op && (text == "-" || text == "\u2212")

/** The visible items of a row, or this item alone. */
val MathNode.items: List<MathNode>
  get() = if (this is MathNode.Row) children else listOf(this)

/** The body of round brackets, which only group an operand, or this item. */
fun MathNode.withoutGroupingParens(): MathNode =
  if (this is MathNode.Fenced && open == "(" && close == ")") body else this

/**
 * Groups matching brackets in every row into [MathNode.Fenced] items, so that `( x + 1 )` is one
 * item to speak and explore. MathML and typed math both write brackets as separate operators.
 */
fun MathNode.groupBrackets(): MathNode =
  when (this) {
    is MathNode.Row -> MathNode.row(groupRow(children.map { it.groupBrackets() }))
    is MathNode.Frac -> MathNode.Frac(num.groupBrackets(), den.groupBrackets())
    is MathNode.Root -> MathNode.Root(radicand.groupBrackets(), index?.groupBrackets())
    is MathNode.Scripts ->
      MathNode.Scripts(base.groupBrackets(), sub?.groupBrackets(), sup?.groupBrackets())
    is MathNode.UnderOver ->
      MathNode.UnderOver(base.groupBrackets(), under?.groupBrackets(), over?.groupBrackets())
    is MathNode.Fenced -> MathNode.Fenced(open, close, body.groupBrackets())
    is MathNode.Table -> MathNode.Table(rows.map { row -> row.map { it.groupBrackets() } })
    is MathNode.Chem -> MathNode.Chem(body.groupBrackets())
    is MathNode.Styled -> MathNode.Styled(style, body.groupBrackets())
    else -> this
  }

private fun groupRow(items: List<MathNode>): List<MathNode> {
  val out = ArrayList<MathNode>()
  // Positions in out of brackets not yet closed.
  val open = ArrayList<Int>()
  for (item in items) {
    val text = (item as? MathNode.Op)?.text
    if (text == null) {
      out.add(item)
      continue
    }
    val top = open.lastOrNull()
    val topText = top?.let { (out[it] as MathNode.Op).text }
    if (top != null && MathNode.CLOSING_BRACKETS[topText] == text) {
      val body = MathNode.row(out.subList(top + 1, out.size).toList())
      while (out.size > top) out.removeAt(out.size - 1)
      out.add(MathNode.Fenced(topText!!, text, body))
      open.removeAt(open.size - 1)
    } else if (text in MathNode.CLOSING_BRACKETS) {
      open.add(out.size)
      out.add(item)
    } else {
      out.add(item)
    }
  }
  return out
}
