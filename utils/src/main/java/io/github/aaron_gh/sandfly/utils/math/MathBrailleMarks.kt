/* Copyright 2026 SandFly contributors. Licensed under the Apache License, Version 2.0. */
package io.github.aaron_gh.sandfly.utils.math

/**
 * The cells of a part of an equation, marked with dots 7 and 8 on its first and last cells: the
 * part being explored, as MathCAT shows it on a braille display.
 */
internal class MathBrailleMarks {
  var from = -1
    private set

  var to = -1
    private set

  fun start(sb: StringBuilder) {
    // Spaces before the part aren't part of it.
    from = sb.length
  }

  fun end(sb: StringBuilder) {
    to = sb.length
  }

  companion object {
    private const val DOTS_7_AND_8 = 0xC0

    /** [cells] with the first and last non-space cells between [marks] given dots 7 and 8. */
    fun mark(cells: String, marks: MathBrailleMarks): String {
      var from = marks.from
      var to = marks.to
      if (from < 0 || to <= from || to > cells.length) return cells
      while (from < to && cells[from] == '\u2800') from++
      while (to > from && cells[to - 1] == '\u2800') to--
      if (from >= to) return cells
      val chars = cells.toCharArray()
      for (i in setOf(from, to - 1)) {
        val c = chars[i]
        if (c in '\u2800'..'\u28ff') chars[i] = (c.code or DOTS_7_AND_8).toChar()
      }
      return String(chars)
    }
  }
}

/** Which part of an equation a braille cell shows, for routing keys. */
object MathBrailleParts {
  /** Most parts tried; larger equations route to the whole. */
  private const val MAX_PARTS = 300

  /**
   * The smallest part of [root] whose cells include [cell], counted from 0 in the braille of
   * [root] that [write] gives, or null. Each part is written with its marks, as MathCAT finds a
   * routed node by brailling again.
   */
  fun partAt(root: MathNode, cell: Int, write: (MathNode, MathNode?) -> String): MathNode? {
    var best: MathNode? = null
    var bestSize = Int.MAX_VALUE
    var tried = 0
    fun visit(node: MathNode) {
      if (tried++ > MAX_PARTS) return
      val cells = write(root, node)
      val marked = cells.indices.filter { cells[it].code and 0xC0 != 0 && cells[it] in '\u2800'..'\u28ff' }
      if (marked.isNotEmpty()) {
        val from = marked.first()
        val to = marked.last()
        if (cell in from..to && to - from < bestSize) {
          best = node
          bestSize = to - from
        }
      }
      children(node).forEach { visit(it) }
    }
    children(root).forEach { visit(it) }
    return best
  }

  private fun children(node: MathNode): List<MathNode> =
    when (node) {
      is MathNode.Row -> node.children
      is MathNode.Frac -> listOf(node.num, node.den)
      is MathNode.Root -> listOfNotNull(node.index, node.radicand)
      is MathNode.Scripts -> listOfNotNull(node.base, node.sub, node.sup)
      is MathNode.UnderOver -> listOfNotNull(node.base, node.under, node.over)
      is MathNode.Fenced -> listOf(node.body)
      is MathNode.Table -> node.rows.flatten()
      is MathNode.Chem -> listOf(node.body)
      is MathNode.Styled -> listOf(node.body)
      else -> emptyList()
    }
}
