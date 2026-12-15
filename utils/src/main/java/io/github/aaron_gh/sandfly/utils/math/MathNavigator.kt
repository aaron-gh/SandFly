/* Copyright 2026 SandFly contributors. Licensed under the Apache License, Version 2.0. */
package io.github.aaron_gh.sandfly.utils.math

import android.content.Context
import io.github.aaron_gh.sandfly.utils.R

/**
 * Moves through the parts of an equation: next and previous move between the items on one level,
 * such as the terms of a sum; down moves into an item, such as from a fraction to its numerator,
 * and up moves back out.
 */
class MathNavigator(private val context: Context, val root: MathNode) {
  private val speech = MathSpeech(context)

  /**
   * A part to move to, the name of its place in its parent, and its own parts when they are not
   * those of [node], as for a table row.
   */
  data class Part(val node: MathNode, val place: String?, val parts: List<Part>? = null)

  private class Level(val parts: List<Part>, var index: Int)

  private val levels = ArrayList<Level>()

  init {
    levels.add(Level(partsOf(root).ifEmpty { listOf(Part(root, null)) }, 0))
  }

  val current: Part
    get() = levels.last().let { it.parts[it.index] }

  fun speakCurrent(): String = speech.speakPart(current.node, current.place)

  fun speakAll(): String = speech.speak(root)

  /** Moves to the next part on this level; false at the last. */
  fun next(): Boolean {
    val level = levels.last()
    if (level.index + 1 >= level.parts.size) return false
    level.index++
    return true
  }

  fun previous(): Boolean {
    val level = levels.last()
    if (level.index == 0) return false
    level.index--
    return true
  }

  /** Moves into the current part; false when it has no parts. */
  fun down(): Boolean {
    val parts = current.parts ?: partsOf(current.node)
    if (parts.isEmpty()) return false
    levels.add(Level(parts, 0))
    return true
  }

  fun up(): Boolean {
    if (levels.size <= 1) return false
    levels.removeAt(levels.size - 1)
    return true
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
      else -> emptyList()
    }
}
