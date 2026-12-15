/* Copyright 2026 SandFly contributors. Licensed under the Apache License, Version 2.0. */
package io.github.aaron_gh.sandfly.utils.math

import android.content.Context
import io.github.aaron_gh.sandfly.utils.R

/**
 * Moves through the parts of an equation, as MathCAT does for NVDA: next and previous move between
 * the items on one level, such as the terms of a sum, and past the last item of a part out to the
 * level above ("out of numerator"); in moves into an item, such as from a fraction to its numerator
 * ("in numerator"), and out moves back. A number or name of several characters can be entered
 * character by character. Each move returns what to say.
 */
class MathNavigator(private val context: Context, val root: MathNode) : PartExplorer {
  private val speech = MathSpeech(context)

  /**
   * A part to move to, the name of its place in its parent, and its own parts when they are not
   * those of [node], as for a table row.
   */
  data class Part(val node: MathNode, val place: String?, val parts: List<Part>? = null)

  private class Level(val parts: List<Part>, var index: Int) {
    val current: Part
      get() = parts[index]
  }

  private val levels = ArrayList<Level>()

  private companion object {
    /** Deepest a routing key search goes. */
    const val MAX_DEPTH = 64
  }

  init {
    // The items of a row, or the whole of anything else, such as a lone fraction or matrix.
    val top = if (root is MathNode.Row) partsOf(root) else emptyList()
    levels.add(Level(top.ifEmpty { listOf(Part(root, null)) }, 0))
  }

  val current: Part
    get() = levels.last().current

  /** What to say for the current part: its place, when it has one, and its words. */
  override fun speakCurrent(): String = speakEntering(current)

  override fun speakAll(): String = speech.speak(root)

  private fun speakEntering(part: Part): String {
    val words = speech.speakPart(part.node, null)
    return if (part.place.isNullOrEmpty()) words else s(R.string.math_in, part.place) + ", " + words
  }

  /**
   * Moves to the next part, leaving the parts it is in when this was their last ("out of
   * denominator"). At the last part of all, stays and says "end of math".
   */
  override fun next(): String = move(forward = true)

  override fun previous(): String = move(forward = false)

  private fun move(forward: Boolean): String {
    // How many levels to leave to find a part after this one.
    var depth = levels.size - 1
    while (depth >= 0) {
      val level = levels[depth]
      val target = level.index + if (forward) 1 else -1
      if (target in level.parts.indices) break
      depth--
    }
    if (depth < 0) {
      return s(if (forward) R.string.math_end else R.string.math_start)
    }
    val left = ArrayList<String>()
    while (levels.size - 1 > depth) {
      levels.removeAt(levels.size - 1)
      levels.last().current.place?.let { left.add(s(R.string.math_out_of, it)) }
    }
    val level = levels.last()
    level.index += if (forward) 1 else -1
    return (left + speakEntering(level.current)).joinToString(", ")
  }

  /** Moves to the first part on this level. */
  override fun first(): String {
    levels.last().index = 0
    return speakEntering(current)
  }

  /** Moves to the last part on this level. */
  override fun last(): String {
    val level = levels.last()
    level.index = level.parts.size - 1
    return speakEntering(current)
  }

  /**
   * Moves to [target], a part of the equation such as the one under a braille routing key, and
   * says it. Null when it isn't a part the explorer can move to.
   */
  fun moveTo(target: MathNode): String? {
    val path = ArrayList<Level>()
    fun search(parts: List<Part>): Boolean {
      parts.forEachIndexed { i, part ->
        val level = Level(parts, i)
        path.add(level)
        if (part.node === target) return true
        val inner = part.parts ?: partsOf(part.node)
        if (inner.isNotEmpty() && path.size < MAX_DEPTH && search(inner)) return true
        path.removeAt(path.size - 1)
      }
      return false
    }
    if (!search(levels.first().parts)) return null
    levels.clear()
    levels.addAll(path)
    return speakEntering(current)
  }

  /** Where the current part is, from the whole equation in: its place in each part around it. */
  override fun whereAmI(): String {
    val places = levels.mapNotNull { it.current.place }
    val words = speech.speakPart(current.node, null)
    return (places.reversed().map { s(R.string.math_in, it) } + words).joinToString(", ")
  }

  /** Moves into the current part, to its first part. */
  override fun zoomIn(): String {
    val parts = current.parts ?: partsOf(current.node)
    if (parts.isEmpty()) return s(R.string.math_zoomed_in)
    levels.add(Level(parts, 0))
    return speakCurrent()
  }

  /** Moves out to the part this one is in, and says it whole. */
  override fun zoomOut(): String {
    if (levels.size <= 1) return s(R.string.math_zoomed_out) + ", " + speakAll()
    levels.removeAt(levels.size - 1)
    val parent = current
    val words = speech.speakPart(parent.node, null)
    return listOfNotNull(parent.place, words).joinToString(", ")
  }

  private fun s(id: Int, vararg args: Any) = context.getString(id, *args)

  /** The parts of [node] to move between, or none for a single number, letter or symbol. */
  fun partsOf(node: MathNode): List<Part> =
    when (node) {
      is MathNode.Row ->
        node.children
          .filter { !(it is MathNode.Op && it.text in MathSymbols.INVISIBLE) }
          .map { Part(it, null) }
          .let { if (it.size == 1) partsOf(it[0].node) else it }
      is MathNode.Frac ->
        listOf(Part(node.num, s(R.string.math_numerator)), Part(node.den, s(R.string.math_denominator)))
      is MathNode.Root ->
        listOfNotNull(
          node.index?.let { Part(it, s(R.string.math_index)) },
          Part(node.radicand, s(R.string.math_radicand)),
        )
      is MathNode.Scripts -> {
        val large = (node.base as? MathNode.Op)?.text in MathSymbols.LARGE_OPERATORS
        listOfNotNull(
          Part(node.base, s(R.string.math_base)),
          node.sub?.let {
            Part(it, s(if (large) R.string.math_lower_limit_part else R.string.math_subscript))
          },
          node.sup?.let {
            Part(it, s(if (large) R.string.math_upper_limit_part else R.string.math_exponent))
          },
        )
      }
      is MathNode.UnderOver -> {
        val baseText = (node.base as? MathNode.Op)?.text ?: (node.base as? MathNode.Ident)?.text
        val large = baseText in MathSymbols.LARGE_OPERATORS
        listOfNotNull(
          Part(node.base, s(R.string.math_base)),
          node.under?.let {
            Part(it, s(if (large) R.string.math_lower_limit_part else R.string.math_below))
          },
          node.over?.let {
            Part(it, s(if (large) R.string.math_upper_limit_part else R.string.math_above))
          },
        )
      }
      is MathNode.Fenced ->
        if (node.body is MathNode.Table) partsOf(node.body)
        else node.body.items.filter { !(it is MathNode.Op && it.text in MathSymbols.INVISIBLE) }
          .map { Part(it, null) }
      is MathNode.Table ->
        node.rows.mapIndexed { r, row ->
          val spoken = MathNode.Row(
            row.flatMapIndexed { i, cell -> if (i == 0) listOf(cell) else listOf(MathNode.Op(","), cell) }
          )
          val cells = row.mapIndexed { c, cell -> Part(cell, s(R.string.math_column, c + 1)) }
          Part(spoken, s(R.string.math_row, r + 1), cells)
        }
      is MathNode.Chem -> partsOf(node.body).ifEmpty { listOf(Part(node.body, null)) }
      is MathNode.Styled -> partsOf(node.body)
      // A number or name of several characters, character by character.
      is MathNode.Num ->
        if (node.text.length > 1) node.text.map { Part(MathNode.Num(it.toString()), null) }
        else emptyList()
      is MathNode.Ident ->
        if (node.text.length > 1) node.text.map { Part(MathNode.Ident(it.toString()), null) }
        else emptyList()
      else -> emptyList()
    }
}
