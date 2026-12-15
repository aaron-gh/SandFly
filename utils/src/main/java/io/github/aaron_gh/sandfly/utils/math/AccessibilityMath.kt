/* Copyright 2026 SandFly contributors. Licensed under the Apache License, Version 2.0. */
package io.github.aaron_gh.sandfly.utils.math

import android.text.TextUtils
import android.util.LruCache
import java.text.Normalizer
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat.MathInfoCompat
import io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoUtils

/**
 * Reads math on screen into a [MathNode]: MathML that an app describes with MathInfo (Chrome and
 * WebView since 2026: on Android 17, or in the extras that newer androidx versions write below it)
 * or with Chrome's MathML roles, and LaTeX or math symbols in any item's text.
 */
object AccessibilityMath {
  /** Most nodes read for one equation; larger equations are cut. */
  private const val MAX_NODES = 600
  private const val MAX_DEPTH = 40
  private const val MAX_ANCESTORS = 30

  /** Chrome's MathML roles, before it described math with MathInfo, and their MathML tags. */
  private val CHROME_ROLE_TAGS =
    mapOf(
      "mathMLMath" to "math",
      "mathMLFraction" to "mfrac",
      "mathMLIdentifier" to "mi",
      "mathMLMultiscripts" to "mmultiscripts",
      "mathMLNoneScript" to "none",
      "mathMLNumber" to "mn",
      "mathMLOperator" to "mo",
      "mathMLOver" to "mover",
      "mathMLPrescriptDelimiter" to "mprescripts",
      "mathMLRoot" to "mroot",
      "mathMLRow" to "mrow",
      "mathMLSquareRoot" to "msqrt",
      "mathMLStringLiteral" to "ms",
      "mathMLSub" to "msub",
      "mathMLSubSup" to "msubsup",
      "mathMLSup" to "msup",
      "mathMLTable" to "mtable",
      "mathMLTableCell" to "mtd",
      "mathMLTableRow" to "mtr",
      "mathMLText" to "mtext",
      "mathMLUnder" to "munder",
      "mathMLUnderOver" to "munderover",
      // ARIA role="math": usually an image or text with a label, not MathML.
      "math" to ARIA_MATH,
    )

  private const val ARIA_MATH = "aria-math"

  private const val EXTRAS_STRUCTURED_DATA_TYPE =
    "androidx.view.accessibility.AccessibilityNodeInfoCompat.STRUCTURED_DATA_TYPE_KEY"
  private const val EXTRAS_STRUCTURED_DATA_TAG =
    "androidx.view.accessibility.AccessibilityNodeInfoCompat.STRUCTURED_DATA_TAG_KEY"
  private const val EXTRAS_TYPE_MATH = "math"

  private val cache = LruCache<Pair<AccessibilityNodeInfoCompat, String>, Optional>(16)

  private class Optional(val value: MathNode?)

  /** The MathML tag of [node], such as "mfrac", or null for a node that isn't math. */
  fun tagOf(node: AccessibilityNodeInfoCompat): String? {
    val info =
      try {
        node.structuredDataInfo
      } catch (e: RuntimeException) {
        null
      }
    (info as? MathInfoCompat)?.tag?.let {
      return it
    }
    // Below Android 17, newer androidx versions keep MathInfo in the extras, which the androidx
    // version here doesn't read.
    val extras =
      try {
        node.extras
      } catch (e: RuntimeException) {
        null
      }
    if (extras != null && extras.getString(EXTRAS_STRUCTURED_DATA_TYPE) == EXTRAS_TYPE_MATH) {
      extras.getString(EXTRAS_STRUCTURED_DATA_TAG)?.let {
        return it
      }
    }
    val role = AccessibilityNodeInfoUtils.getChromeRole(node)
    if (TextUtils.isEmpty(role)) return null
    return CHROME_ROLE_TAGS[role.toString()]
  }

  /** Whether [node] is the top of an equation. */
  fun isMathRoot(node: AccessibilityNodeInfoCompat): Boolean {
    val tag = tagOf(node)
    return tag == "math" || tag == ARIA_MATH
  }

  /** The top of the equation [node] is in or is, or null. */
  fun mathRootOf(node: AccessibilityNodeInfoCompat): AccessibilityNodeInfoCompat? {
    var current: AccessibilityNodeInfoCompat? = node
    var steps = 0
    while (current != null && steps < MAX_ANCESTORS) {
      val tag = tagOf(current)
      if (tag == "math" || tag == ARIA_MATH) return current
      // Outside MathML there is no equation above.
      if (tag == null && steps > 0) return null
      current = current.parent
      steps++
    }
    return null
  }

  /** The equation [root] shows, or null when it has no MathML to read. */
  fun read(root: AccessibilityNodeInfoCompat): MathNode? {
    val key = root to (root.contentDescription?.toString() ?: root.text?.toString() ?: "")
    synchronized(cache) {
      cache.get(key)?.let {
        return it.value
      }
    }
    val budget = intArrayOf(MAX_NODES)
    var math: MathNode? =
      try {
        val children = children(root, budget)
        if (children.isEmpty()) null
        else MathNode.row(children.map { convert(it, 1, budget) }).groupBrackets()
      } catch (e: RuntimeException) {
        // A node from an app that went away.
        null
      }
    if (math == null || math == MathNode.EMPTY) {
      // Math with only a label, such as an image with LaTeX alt text.
      val label = root.contentDescription ?: root.text
      math = if (!label.isNullOrBlank() && tagOf(root) == ARIA_MATH && MathText.hasMath(label)) {
        MathText.parse(label.toString())
      } else {
        null
      }
    }
    synchronized(cache) { cache.put(key, Optional(math)) }
    return math
  }

  private fun children(
    node: AccessibilityNodeInfoCompat,
    budget: IntArray,
  ): List<AccessibilityNodeInfoCompat> {
    val out = ArrayList<AccessibilityNodeInfoCompat>()
    for (i in 0 until node.childCount) {
      if (budget[0] <= 0) break
      budget[0]--
      node.getChild(i)?.let { out.add(it) }
    }
    return out
  }

  private fun convert(node: AccessibilityNodeInfoCompat, depth: Int, budget: IntArray): MathNode {
    val tag = tagOf(node)
    if (depth > MAX_DEPTH || budget[0] <= 0) return textNode(text(node, budget))
    fun args(): List<MathNode> = children(node, budget).map { convert(it, depth + 1, budget) }
    fun arg(list: List<MathNode>, i: Int) = list.getOrElse(i) { MathNode.EMPTY }
    return when (tag) {
      "mi" -> MathNode.Ident(text(node, budget))
      "mn" -> MathNode.Num(text(node, budget))
      "mo" -> {
        val text = text(node, budget)
        MathNode.Op(if (text == "-") MathSymbols.MINUS else text)
      }
      "mtext", "ms" -> MathNode.Text(text(node, budget))
      "mspace", "none", "mprescripts", "mphantom" -> MathNode.EMPTY
      "mfrac" -> args().let { MathNode.Frac(arg(it, 0), arg(it, 1)) }
      "msqrt" -> MathNode.Root(MathNode.row(args()))
      "mroot" -> args().let { MathNode.Root(arg(it, 0), arg(it, 1)) }
      "msub" -> args().let { MathNode.Scripts(arg(it, 0), sub = arg(it, 1)) }
      "msup" -> args().let { MathNode.Scripts(arg(it, 0), sup = arg(it, 1)) }
      "msubsup" -> args().let { MathNode.Scripts(arg(it, 0), arg(it, 1), arg(it, 2)) }
      "munder" -> args().let { MathNode.UnderOver(arg(it, 0), under = arg(it, 1)) }
      "mover" -> args().let { MathNode.UnderOver(arg(it, 0), over = arg(it, 1)) }
      "munderover" -> args().let { MathNode.UnderOver(arg(it, 0), arg(it, 1), arg(it, 2)) }
      "mmultiscripts" ->
        args().let { list ->
          // The base and its first scripts after it; scripts before it are left out.
          val sub = list.getOrNull(1)?.takeIf { it != MathNode.EMPTY }
          val sup = list.getOrNull(2)?.takeIf { it != MathNode.EMPTY }
          if (sub == null && sup == null) arg(list, 0) else MathNode.Scripts(arg(list, 0), sub, sup)
        }
      "mtable" ->
        MathNode.Table(
          children(node, budget).map { row ->
            if (tagOf(row) == "mtr") {
              children(row, budget).map { cell -> convert(cell, depth + 2, budget) }
            } else {
              listOf(convert(row, depth + 1, budget))
            }
          }
        )
      "semantics" -> args().firstOrNull() ?: MathNode.EMPTY
      else -> {
        // mrow, mstyle and nodes without a tag, such as the text inside a token.
        val list = args()
        if (list.isNotEmpty()) MathNode.row(list) else textNode(text(node, budget))
      }
    }
  }

  /**
   * The text of a token, from the node or the text nodes inside it. Chrome writes MathML letters
   * as mathematical italic characters, such as 𝑥, which are read as the plain letters.
   */
  private fun text(node: AccessibilityNodeInfoCompat, budget: IntArray): String =
    plainLetters(rawText(node, budget))

  private fun plainLetters(text: String): String =
    if (text.any { Character.isSurrogate(it) }) Normalizer.normalize(text, Normalizer.Form.NFKC) else text

  private fun rawText(node: AccessibilityNodeInfoCompat, budget: IntArray): String {
    val own = node.text ?: node.contentDescription
    if (!own.isNullOrEmpty()) return own.toString().trim()
    val sb = StringBuilder()
    for (child in children(node, budget)) sb.append(rawText(child, budget))
    return sb.toString()
  }

  /** Text without a tag, as a number, a name or an operator. */
  private fun textNode(text: String): MathNode =
    when {
      text.isEmpty() -> MathNode.EMPTY
      text.all { it.isDigit() || it == '.' || it == ',' } -> MathNode.Num(text)
      text.all { it.isLetter() } -> MathNode.Ident(text)
      else -> MathNode.Op(text)
    }

  /**
   * The math in [node]'s text, for the equation explorer: each LaTeX part, or the parts of the text
   * with math symbols, as items of one row. Null when the text has no math.
   */
  fun readText(text: CharSequence?): MathNode? {
    if (text.isNullOrBlank() || !MathText.hasMath(text)) return null
    val spans = MathText.latexSpans(text)
    if (spans.isNotEmpty()) {
      val parts = spans.map { LatexParser.parse(it.latex) }
      return if (parts.size == 1) parts[0] else MathNode.Row(parts)
    }
    val segments = mathSegments(text.toString())
    if (segments.isEmpty()) return null
    val parts = segments.map { MathText.parse(it) }
    return if (parts.size == 1) parts[0] else MathNode.Row(parts)
  }

  /** Clauses of [text] with math in them, without the words before and after the math. */
  internal fun mathSegments(text: String): List<String> =
    text
      .split(Regex("(?<=[.!?;])\\s+|\\n+|,\\s+(?=[A-Za-z]{2,}\\s)"))
      .filter { MathText.hasMath(it) }
      .map { trimWords(it) }
      .filter { it.isNotBlank() }

  /** Removes leading and trailing words of two or more letters that aren't math words. */
  private fun trimWords(segment: String): String {
    val words = segment.trim().trimEnd('.', '?', '!', ';', ':').split(Regex("\\s+")).toMutableList()
    fun isProse(word: String) =
      word.length >= 2 && word.all { it.isLetter() } && word.lowercase() !in KEEP_WORDS
    fun isLetter(word: String) = word.length == 1 && word[0].isLetter()
    while (true) {
      when {
        words.isNotEmpty() && isProse(words.first()) -> words.removeAt(0)
        // "x is ...": a letter followed by words.
        words.size > 1 && isLetter(words[0]) && isProse(words[1]) -> words.removeAt(0)
        else -> break
      }
    }
    while (true) {
      when {
        words.isNotEmpty() && isProse(words.last()) -> words.removeAt(words.size - 1)
        // "... for x": words followed by a letter.
        words.size > 1 && isLetter(words.last()) && isProse(words[words.size - 2]) ->
          words.removeAt(words.size - 1)
        else -> break
      }
    }
    return words.joinToString(" ")
  }

  /** Words that belong to the math around them. */
  private val KEEP_WORDS =
    MathSymbols.FUNCTIONS + MathSymbols.GREEK.keys + setOf("pi", "sqrt", "mod", "dx", "dy", "dt")
}
