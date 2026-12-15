/* Copyright 2026 SandFly contributors. Licensed under the Apache License, Version 2.0. */
package io.github.aaron_gh.sandfly.screenreader.math

import android.content.Context
import io.github.aaron_gh.sandfly.utils.math.BioSequences
import io.github.aaron_gh.sandfly.utils.math.LatexParser
import io.github.aaron_gh.sandfly.utils.math.LatexWriter
import io.github.aaron_gh.sandfly.utils.math.MathNode
import io.github.aaron_gh.sandfly.utils.math.MathSpeech
import io.github.aaron_gh.sandfly.utils.math.MathText
import io.github.aaron_gh.sandfly.utils.math.NemethWriter
import io.github.aaron_gh.sandfly.utils.math.UebMathWriter
import io.github.aaron_gh.sandfly.utils.math.UnicodeMathWriter
import org.json.JSONArray
import org.json.JSONObject

/** The math and science of the script API: sf.math, sf.science and item:math(). */
object MathScripting {
  /** Longest text a script call reads. */
  private const val MAX_TEXT = 20_000

  /** Most sequences or LaTeX parts listed. */
  private const val MAX_RESULTS = 100

  /** Math in every form SandFly writes: { latex, speech, nemeth, ueb, text }. */
  fun describe(context: Context, math: MathNode): JSONObject =
    JSONObject()
      .put("latex", LatexWriter.write(math))
      .put("speech", MathSpeech(context).speak(math))
      .put("nemeth", NemethWriter.write(math))
      .put("ueb", UebMathWriter.write(math))
      .put("text", UnicodeMathWriter.write(math))

  /** Math written in any form: words, symbols, LaTeX or Nemeth. */
  fun parse(context: Context, text: String): JSONObject? {
    val source = text.take(MAX_TEXT)
    if (source.isBlank()) return null
    return describe(context, MathText.parse(source))
  }

  /** The LaTeX parts of [text]: { start, stop, latex, speech }, positions from 1 as in Lua. */
  fun find(context: Context, text: String): JSONArray {
    val speech = MathSpeech(context)
    val out = JSONArray()
    for (span in MathText.latexSpans(text.take(MAX_TEXT)).take(MAX_RESULTS)) {
      out.put(
        JSONObject()
          .put("start", span.start + 1)
          .put("stop", span.end)
          .put("latex", span.latex)
          .put("speech", speech.speak(LatexParser.parse(span.latex)))
      )
    }
    return out
  }

  /** The DNA, RNA and protein sequences of [text]: { kind, residues, summary, gc }. */
  fun sequences(context: Context, text: String): JSONArray {
    val out = JSONArray()
    for (sequence in BioSequences.find(text.take(MAX_TEXT)).take(MAX_RESULTS)) {
      out.put(
        JSONObject()
          .put("kind", sequence.kind.name.lowercase())
          .put("residues", sequence.residues)
          .put("summary", BioSequences.summary(context, sequence))
          .put("gc", BioSequences.gcPercent(sequence.residues))
      )
    }
    return out
  }

  /** The protein a DNA or RNA sequence codes for, in one-letter codes, up to its first stop. */
  fun protein(text: String): String {
    val sequence = BioSequences.find(text.take(MAX_TEXT)).firstOrNull() ?: return ""
    if (sequence.kind == BioSequences.Kind.PROTEIN) return sequence.residues
    val sb = StringBuilder()
    var i = 0
    while (i + 3 <= sequence.residues.length) {
      val acid = BioSequences.aminoAcid(sequence.residues.substring(i, i + 3)) ?: break
      if (acid == '*') break
      sb.append(acid)
      i += 3
    }
    return sb.toString()
  }
}
