/* Copyright 2026 SandFly contributors. Licensed under the Apache License, Version 2.0. */
package io.github.aaron_gh.sandfly.utils.math

import kotlin.math.E
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.sqrt

/**
 * Works out the number that a [MathNode] stands for, as a calculator does: numbers, + − × ÷ and
 * their other signs, fractions, powers, roots, brackets, absolute values, π, e, % and !, and the
 * functions sqrt, ln and log. Returns null for anything else, such as a variable or an equation.
 */
object MathEvaluator {
  /** Deepest nesting worked out. */
  private const val MAX_DEPTH = 64

  /** Largest number whose factorial is worked out. */
  private const val MAX_FACTORIAL = 170

  private val PLUS = setOf("+")
  private val MINUS = setOf("-", MathSymbols.MINUS)
  private val TIMES = setOf("×", "*", "·", "⋅", "∙")
  private val DIVIDE = setOf("÷", "/", "∕")
  private val FUNCTIONS = setOf("sqrt", "ln", "log")

  /** The value of [node], or null if it isn't a calculation or has no finite value. */
  @JvmStatic
  fun evaluate(node: MathNode): Double? =
    try {
      Evaluation().value(node, 0)?.takeIf { it.isFinite() }
    } catch (e: ArithmeticException) {
      null
    }

  private class Evaluation {
    fun value(node: MathNode, depth: Int): Double? {
      if (depth > MAX_DEPTH) return null
      return when (node) {
        is MathNode.Row -> row(node.children, depth + 1)
        is MathNode.Num -> number(node.text)
        is MathNode.Ident -> constant(node.text)
        is MathNode.Frac -> {
          val num = value(node.num, depth + 1) ?: return null
          val den = value(node.den, depth + 1) ?: return null
          if (den == 0.0) null else num / den
        }
        is MathNode.Root -> {
          val radicand = value(node.radicand, depth + 1) ?: return null
          val index = node.index?.let { value(it, depth + 1) ?: return null } ?: 2.0
          root(radicand, index)
        }
        is MathNode.Scripts -> {
          if (node.sub != null || node.sup == null) return null
          val base = value(node.base, depth + 1) ?: return null
          val exponent = value(node.sup, depth + 1) ?: return null
          base.pow(exponent)
        }
        is MathNode.Fenced ->
          when (node.open) {
            "(", "[", "{" -> value(node.body, depth + 1)
            "|" -> value(node.body, depth + 1)?.let { abs(it) }
            else -> null
          }
        else -> null
      }
    }

    private fun number(text: String): Double? {
      val plain = text.replace(" ", "").replace(" ", "")
      val decimal = if (plain.contains('.')) plain.replace(",", "") else plain.replace(',', '.')
      return decimal.toDoubleOrNull()
    }

    private fun constant(text: String): Double? =
      when (text) {
        "π", "pi" -> PI
        "e" -> E
        else -> null
      }

    private fun root(radicand: Double, index: Double): Double? {
      if (index == 2.0) return if (radicand < 0) null else sqrt(radicand)
      if (index == 0.0) return null
      // An odd root of a negative number is negative.
      if (radicand < 0) {
        return if (index == floor(index) && index.toLong() % 2 == 1L) -(-radicand).pow(1 / index)
        else null
      }
      return radicand.pow(1 / index)
    }

    // A row: terms and operators, by precedence.

    private lateinit var items: List<MathNode>
    private var position = 0
    private var rowDepth = 0

    private fun row(children: List<MathNode>, depth: Int): Double? {
      val saved = Triple(if (this::items.isInitialized) items else emptyList(), position, rowDepth)
      items = children
      position = 0
      rowDepth = depth
      val result = sum()
      val complete = position == items.size
      items = saved.first
      position = saved.second
      rowDepth = saved.third
      return if (complete) result else null
    }

    private fun peekOp(): String? = (items.getOrNull(position) as? MathNode.Op)?.text

    private fun sum(): Double? {
      var total = product() ?: return null
      while (true) {
        val op = peekOp()
        if (op in PLUS || op in MINUS) {
          position++
          val next = product() ?: return null
          total = if (op in PLUS) total + next else total - next
        } else {
          return total
        }
      }
    }

    private fun product(): Double? {
      var total = signed() ?: return null
      while (position < items.size) {
        val op = peekOp()
        when {
          op in TIMES -> {
            position++
            total *= signed() ?: return null
          }
          op in DIVIDE -> {
            position++
            val next = signed() ?: return null
            if (next == 0.0) return null
            total /= next
          }
          // Side by side, as in 2π or 3(4 + 1), is a product.
          op == null || op == "(" -> total *= power() ?: return null
          else -> return total
        }
      }
      return total
    }

    private fun signed(): Double? {
      val op = peekOp()
      if (op in MINUS) {
        position++
        return signed()?.let { -it }
      }
      if (op in PLUS) {
        position++
        return signed()
      }
      return power()
    }

    private fun power(): Double? {
      val base = postfix() ?: return null
      if (peekOp() == "^") {
        position++
        val exponent = signed() ?: return null
        return base.pow(exponent)
      }
      return base
    }

    /** An item, with % or ! after it. */
    private fun postfix(): Double? {
      var result = atom() ?: return null
      while (true) {
        when (peekOp()) {
          "%" -> {
            position++
            result /= 100
          }
          "!" -> {
            position++
            result = factorial(result) ?: return null
          }
          else -> return result
        }
      }
    }

    private fun atom(): Double? {
      val item = items.getOrNull(position) ?: return null
      if (item is MathNode.Op && item.text == "(") {
        // Brackets that weren't grouped into a Fenced node.
        val close = matchingClose(position) ?: return null
        val inside = items.subList(position + 1, close)
        position = close + 1
        return row(inside, rowDepth + 1)
      }
      if (item is MathNode.Ident && item.text in FUNCTIONS) {
        position++
        val argument = postfix() ?: return null
        return when (item.text) {
          "sqrt" -> if (argument < 0) null else sqrt(argument)
          "ln" -> if (argument <= 0) null else ln(argument)
          else -> if (argument <= 0) null else log10(argument)
        }
      }
      if (item is MathNode.Op) return null
      position++
      return value(item, rowDepth + 1)
    }

    private fun matchingClose(open: Int): Int? {
      var level = 0
      for (i in open until items.size) {
        when ((items[i] as? MathNode.Op)?.text) {
          "(" -> level++
          ")" -> if (--level == 0) return i
        }
      }
      return null
    }

    private fun factorial(value: Double): Double? {
      if (value < 0 || value != floor(value) || value > MAX_FACTORIAL) return null
      var result = 1.0
      for (i in 2..value.toInt()) result *= i
      return result
    }
  }
}
