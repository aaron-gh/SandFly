/* Copyright 2026 SandFly contributors. Licensed under the Apache License, Version 2.0. */
package io.github.aaron_gh.sandfly.screenreader.math

import android.content.Context
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.utils.R
import io.github.aaron_gh.sandfly.utils.math.AccessibilityMath
import io.github.aaron_gh.sandfly.utils.math.BioSequences
import io.github.aaron_gh.sandfly.utils.math.MathNode
import io.github.aaron_gh.sandfly.utils.math.MathSpeech
import io.github.aaron_gh.sandfly.utils.math.MathText

/** Speech for math on screen: MathML equations, and LaTeX in any text. */
object MathReading {
  /** Whether LaTeX in text is read as math; set from the Verbosity setting. */
  @JvmStatic @Volatile var readsLatex = true

  /** Most descendants searched for an equation inside a focused item. */
  private const val MAX_SEARCH = 200

  /**
   * The words for [node] when it is the top of a MathML equation, followed by the role "math", or
   * null for any other node.
   */
  @JvmStatic
  fun describe(context: Context, node: AccessibilityNodeInfoCompat, separator: String): CharSequence? {
    if (!AccessibilityMath.isMathRoot(node)) return null
    val math = AccessibilityMath.read(node) ?: return null
    val words = MathSpeech(context).speak(math)
    if (words.isEmpty()) return null
    return words + separator + context.getString(R.string.math_role)
  }

  /** [text] with its LaTeX read as math, when that is on. */
  @JvmStatic
  fun rewriteSpeech(context: Context, text: CharSequence): CharSequence {
    if (!readsLatex || text.length < 3) return text
    return try {
      val speech = MathSpeech(context)
      MathText.replaceLatex(text) { speech.speak(it) } ?: text
    } catch (e: RuntimeException) {
      text
    }
  }

  /**
   * The math of [node] to explore: the equation it is in or holds, or the math in its text. Null
   * when it has none.
   */
  /** The first DNA, RNA or protein sequence in [node]'s text, or null. */
  @JvmStatic
  fun sequenceOf(node: AccessibilityNodeInfoCompat): BioSequences.Sequence? =
    BioSequences.find(node.text).firstOrNull() ?: BioSequences.find(node.contentDescription).firstOrNull()

  @JvmStatic
  fun mathOf(node: AccessibilityNodeInfoCompat): MathNode? {
    AccessibilityMath.mathRootOf(node)?.let { root ->
      AccessibilityMath.read(root)?.let {
        return it
      }
    }
    AccessibilityMath.readText(node.text)?.let {
      return it
    }
    AccessibilityMath.readText(node.contentDescription)?.let {
      return it
    }
    // An item that holds equations, such as a paragraph with math in it.
    return try {
      descendantMath(node)
    } catch (e: RuntimeException) {
      // An item from an app that went away.
      null
    }
  }

  private fun descendantMath(node: AccessibilityNodeInfoCompat): MathNode? {
    val roots = ArrayList<MathNode>()
    val queue = ArrayDeque<AccessibilityNodeInfoCompat>()
    queue.add(node)
    var searched = 0
    while (queue.isNotEmpty() && searched < MAX_SEARCH) {
      val current = queue.removeFirst()
      searched++
      if (current != node && AccessibilityMath.isMathRoot(current)) {
        AccessibilityMath.read(current)?.let { roots.add(it) }
        continue
      }
      if (current != node) {
        AccessibilityMath.readText(current.text)?.let {
          roots.add(it)
          continue
        }
      }
      for (i in 0 until current.childCount) current.getChild(i)?.let { queue.add(it) }
    }
    return when (roots.size) {
      0 -> null
      1 -> roots[0]
      else -> MathNode.Row(roots)
    }
  }
}
