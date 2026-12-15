/* Copyright 2026 SandFly contributors. Licensed under the Apache License, Version 2.0. */
package io.github.aaron_gh.sandfly.utils.math

/** Finds and reads math written in ordinary text: LaTeX, Nemeth braille or typed math. */
object MathText {
  /** Longest text searched for LaTeX; longer text is searched up to here. */
  const val MAX_SEARCH = 20_000

  /** Longest LaTeX part read in text. */
  private const val MAX_SPAN = 2_000

  /** Longest environment name, as in \begin{equation*}. */
  private const val MAX_NAME = 30

  /** A LaTeX part of a text, without its delimiters in [latex]. */
  data class Span(val start: Int, val end: Int, val latex: String)

  private val DISPLAY_ENVIRONMENTS =
    setOf("equation", "equation*", "align", "align*", "gather", "gather*", "multline",
      "multline*", "eqnarray", "eqnarray*", "displaymath", "math")

  /** Characters that only occur in math. */
  private const val MATH_CHARACTERS =
    "\u221a\u221b\u2211\u220f\u222b\u2264\u2265\u2260\u00b1\u00d7\u00f7\u221e\u2202\u2207" +
      "\u2208\u2282\u222a\u2229\u21d2\u21d4\u2248\u2261\u2200\u2203\u00b2\u00b3\u2070\u2074" +
      "\u2075\u2076\u2077\u2078\u2079\u207f\u2080\u2081\u2082\u2083\u2084\u2212"

  private val CARET = Regex("[A-Za-z0-9)\\]]\\s*\\^\\s*[-A-Za-z0-9({]")
  private val EQUATION = Regex("(^|[\\s(])[0-9]*[a-z]\\s*[-+*/]\\s*[0-9a-z(][^\\n]{0,40}?\\s=\\s")

  /** LaTeX parts of [text] in `$...$`, `$$...$$`, `\(...\)`, `\[...\]` or a display environment. */
  fun latexSpans(text: CharSequence): List<Span> {
    val length = minOf(text.length, MAX_SEARCH)
    val s = text.subSequence(0, length).toString()
    if (s.indexOf('$') < 0 && s.indexOf('\\') < 0) return emptyList()
    val spans = ArrayList<Span>()
    var i = 0
    while (i < length) {
      val c = s[i]
      val span =
        when {
          s.startsWith("$$", i) -> delimited(s, i, "$$", "$$")
          c == '$' && (i == 0 || s[i - 1] != '\\') -> inlineDollar(s, i)
          s.startsWith("\\(", i) -> delimited(s, i, "\\(", "\\)")
          s.startsWith("\\[", i) -> delimited(s, i, "\\[", "\\]")
          s.startsWith("\\begin{", i) -> environment(s, i)
          else -> null
        }
      if (span != null) {
        spans.add(span)
        i = span.end
      } else {
        i++
      }
    }
    return spans
  }

  /** Where [target] next occurs within [MAX_SPAN] of [from], or -1. */
  private fun find(s: String, target: String, from: Int): Int {
    val last = minOf(s.length - target.length, from + MAX_SPAN)
    for (i in from..last) if (s.startsWith(target, i)) return i
    return -1
  }

  private fun delimited(s: String, start: Int, open: String, close: String): Span? {
    val from = start + open.length
    val end = find(s, close, from)
    if (end < 0 || end == from) return null
    return Span(start, end + close.length, s.substring(from, end))
  }

  /** `$...$`: math when it has LaTeX in it or is a short variable or term, not prices. */
  private fun inlineDollar(s: String, start: Int): Span? {
    val from = start + 1
    if (from >= s.length || s[from].isWhitespace()) return null
    var end = from
    while (end < s.length && end - from <= MAX_SPAN) {
      val c = s[end]
      if (c == '\n') return null
      if (c == '$' && s[end - 1] != '\\') break
      end++
    }
    if (end >= s.length || s[end] != '$' || end == from) return null
    if (s[end - 1].isWhitespace()) return null
    // "$5 and $10": a digit after the closing sign is a price.
    if (end + 1 < s.length && s[end + 1].isDigit()) return null
    val content = s.substring(from, end)
    val hasLatex = content.any { it == '\\' || it == '^' || it == '_' || it == '{' }
    val shortTerm = content.length <= 4 && content.all { it.isLetterOrDigit() } &&
      content.any { it.isLetter() }
    val equation = content.contains('=') && content.any { it.isLetter() } && !content.contains("  ")
    if (!hasLatex && !shortTerm && !equation) return null
    return Span(start, end + 1, content)
  }

  private fun environment(s: String, start: Int): Span? {
    val nameEnd = find(s, "}", start)
    if (nameEnd < 0 || nameEnd - start > MAX_NAME) return null
    val name = s.substring(start + "\\begin{".length, nameEnd)
    val close = "\\end{$name}"
    val end = find(s, close, nameEnd)
    if (end < 0) return null
    val inner = if (name in DISPLAY_ENVIRONMENTS) s.substring(nameEnd + 1, end)
    else s.substring(start, end + close.length)
    return Span(start, end + close.length, inner)
  }

  /** Whether [text] has math in it to explore or to read as math. */
  fun hasMath(text: CharSequence?): Boolean {
    if (text.isNullOrEmpty()) return false
    val s = if (text.length > MAX_SEARCH) text.subSequence(0, MAX_SEARCH) else text
    if (latexSpans(s).isNotEmpty()) return true
    if (s.any { MATH_CHARACTERS.indexOf(it) >= 0 }) return true
    return CARET.containsMatchIn(s) || EQUATION.containsMatchIn(s)
  }

  /**
   * Reads math in any of the forms SandFly takes: Nemeth braille, LaTeX with or without
   * delimiters, or typed math.
   */
  fun parse(text: String): MathNode {
    val trimmed = text.trim()
    if (NemethReader.isBraille(trimmed)) return NemethReader.parse(trimmed)
    val spans = latexSpans(trimmed)
    if (spans.size == 1 && spans[0].start == 0 && spans[0].end == trimmed.length) {
      return LatexParser.parse(spans[0].latex)
    }
    if (spans.isNotEmpty()) {
      return MathNode.row(spans.map { LatexParser.parse(it.latex) })
    }
    if (isLatex(trimmed)) return LatexParser.parse(trimmed)
    return LinearMathParser.parse(trimmed)
  }

  /** Whether [text] is LaTeX without delimiters: commands, or braced scripts. */
  fun isLatex(text: String): Boolean =
    Regex("\\\\[a-zA-Z]+").containsMatchIn(text) || text.contains("^{") || text.contains("_{")

  /**
   * [text] with each LaTeX part replaced by [speak]'s words for it, or null when it has none.
   */
  fun replaceLatex(text: CharSequence, speak: (MathNode) -> String): CharSequence? {
    val spans = latexSpans(text)
    if (spans.isEmpty()) return null
    val sb = StringBuilder()
    var last = 0
    for (span in spans) {
      sb.append(text, last, span.start)
      val words = speak(LatexParser.parse(span.latex))
      if (sb.isNotEmpty() && !sb.last().isWhitespace()) sb.append(' ')
      sb.append(words)
      if (span.end < text.length && !text[span.end].isWhitespace() &&
        text[span.end].isLetterOrDigit()) {
        sb.append(' ')
      }
      last = span.end
    }
    sb.append(text, last, text.length)
    return sb
  }
}
