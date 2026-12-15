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
