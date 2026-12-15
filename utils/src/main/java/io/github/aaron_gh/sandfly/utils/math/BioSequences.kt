/* Copyright 2026 SandFly contributors. Licensed under the Apache License, Version 2.0. */
package io.github.aaron_gh.sandfly.utils.math

import android.content.Context
import io.github.aaron_gh.sandfly.utils.R
import java.util.Locale

/** DNA, RNA and protein sequences in text, as biology pages and apps show them. */
object BioSequences {
  enum class Kind {
    DNA,
    RNA,
    PROTEIN,
  }

  /** A sequence: its kind and its letters, without spaces or position numbers. */
  data class Sequence(val kind: Kind, val residues: String)

  /** Fewest bases for a run of letters to be a nucleic acid sequence rather than a word. */
  private const val MIN_BASES = 12

  /** Fewest residues for a run of capital letters to be a protein sequence. */
  private const val MIN_RESIDUES = 20

  /** Longest sequence read; longer ones are cut. */
  private const val MAX_LENGTH = 100_000

  private const val AMINO_ACIDS = "ACDEFGHIKLMNPQRSTVWY"

  /** Words of a sequence: letters that can be bases or amino acids, or position numbers. */
  private val WORD = Regex("[A-Za-z0-9]+")

  /** The sequences in [text]: runs of words that are all sequence letters or numbers. */
  fun find(text: CharSequence?): List<Sequence> {
    if (text.isNullOrEmpty()) return emptyList()
    val source = if (text.length > MAX_LENGTH) text.subSequence(0, MAX_LENGTH) else text
    val found = ArrayList<Sequence>()
    val run = StringBuilder()
    var lastEnd = -1
    fun close() {
      classify(run.toString())?.let { found.add(it) }
      run.setLength(0)
    }
    for (match in WORD.findAll(source)) {
      val word = match.value
      // Only spaces and line breaks join the words of a sequence; punctuation ends it.
      val joined = lastEnd >= 0 && source.subSequence(lastEnd, match.range.first).all { it.isWhitespace() }
      if (!joined) close()
      lastEnd = match.range.last + 1
      when {
        word.all(Char::isDigit) -> {}
        isSequenceWord(word) -> run.append(word)
        else -> close()
      }
    }
    close()
    return found
  }

  private fun isSequenceWord(word: String): Boolean =
    word.all { it in "ACGTUNacgtun" } || word.all { it.isUpperCase() && it in AMINO_ACIDS }

  private fun classify(letters: String): Sequence? {
    if (letters.isEmpty()) return null
    val upper = letters.uppercase(Locale.ROOT)
    val kind =
      when {
        upper.length >= MIN_BASES && upper.all { it in "ACGTN" } -> Kind.DNA
        upper.length >= MIN_BASES && upper.all { it in "ACGUN" } -> Kind.RNA
        letters.length >= MIN_RESIDUES && letters.all { it.isUpperCase() && it in AMINO_ACIDS } ->
          Kind.PROTEIN
        else -> null
      } ?: return null
    return Sequence(kind, upper)
  }

  /** The standard genetic code: each DNA codon and its amino acid, with * for stop. */
  private val CODE: Map<String, Char> =
    buildMap {
      val bases = "TCAG"
      val acids = "FFLLSSSSYY**CC*WLLLLPPPPHHQQRRRRIIIMTTTTNNKKSSRRVVVVAAAADDEEGGGG"
      var i = 0
      for (a in bases) for (b in bases) for (c in bases) put("$a$b$c", acids[i++])
    }

  /** The amino acid a codon codes for, by one-letter code, * for a stop codon, or null. */
  fun aminoAcid(codon: String): Char? = CODE[codon.uppercase(Locale.ROOT).replace('U', 'T')]

  /** Share of G and C among the bases, in percent. */
  fun gcPercent(residues: String): Int {
    if (residues.isEmpty()) return 0
    val gc = residues.count { it == 'G' || it == 'C' }
    return Math.round(gc * 100f / residues.length)
  }

  /** Names of amino acids by one-letter code. */
  internal val AMINO_ACID_NAMES =
    mapOf(
      'A' to R.string.seq_alanine,
      'R' to R.string.seq_arginine,
      'N' to R.string.seq_asparagine,
      'D' to R.string.seq_aspartic_acid,
      'C' to R.string.seq_cysteine,
      'E' to R.string.seq_glutamic_acid,
      'Q' to R.string.seq_glutamine,
      'G' to R.string.seq_glycine,
      'H' to R.string.seq_histidine,
      'I' to R.string.seq_isoleucine,
      'L' to R.string.seq_leucine,
      'K' to R.string.seq_lysine,
      'M' to R.string.seq_methionine,
      'F' to R.string.seq_phenylalanine,
      'P' to R.string.seq_proline,
      'S' to R.string.seq_serine,
      'T' to R.string.seq_threonine,
      'W' to R.string.seq_tryptophan,
      'Y' to R.string.seq_tyrosine,
      'V' to R.string.seq_valine,
      '*' to R.string.seq_stop,
    )

  /** What a sequence is: kind, length, codons and GC content. */
  fun summary(context: Context, sequence: Sequence): String {
    val res = context.resources
    val n = sequence.residues.length
    return when (sequence.kind) {
      Kind.PROTEIN ->
        listOf(context.getString(R.string.seq_protein), res.getQuantityString(R.plurals.seq_residues, n, n))
      Kind.DNA, Kind.RNA ->
        listOf(
          context.getString(if (sequence.kind == Kind.DNA) R.string.seq_dna else R.string.seq_rna),
          res.getQuantityString(R.plurals.seq_bases, n, n),
          res.getQuantityString(R.plurals.seq_codons, n / 3, n / 3),
          context.getString(R.string.seq_gc, gcPercent(sequence.residues)),
        )
    }.joinToString(", ")
  }
}

/**
 * Moves through a sequence: codon by codon for DNA and RNA, residue by residue for a protein;
 * swipe down moves into a codon base by base, and swipe up back out.
 */
class SequenceNavigator(private val context: Context, val sequence: BioSequences.Sequence) :
  PartExplorer {
  private val residues = sequence.residues
  private val nucleic = sequence.kind != BioSequences.Kind.PROTEIN

  /** Codon or residue number, from 0. */
  private var group = 0

  /** Base within the codon, or -1 when moving by codon. */
  private var base = -1

  private val groups: Int
    get() = if (nucleic) (residues.length + 2) / 3 else residues.length

  private fun s(id: Int, vararg args: Any) = context.getString(id, *args)

  override fun speakCurrent(): String =
    if (base >= 0) {
      val index = group * 3 + base
      s(R.string.seq_base, index + 1, residues[index].toString())
    } else if (nucleic) {
      val codon = residues.substring(group * 3, minOf(residues.length, group * 3 + 3))
      val acid = if (codon.length == 3) BioSequences.aminoAcid(codon) else null
      val name = acid?.let { BioSequences.AMINO_ACID_NAMES[it] }?.let { s(it) }
      listOfNotNull(s(R.string.seq_codon, group + 1), codon.toList().joinToString(" "), name)
        .joinToString(", ")
    } else {
      val letter = residues[group]
      val name = BioSequences.AMINO_ACID_NAMES[letter]?.let { s(it) }
      listOfNotNull(s(R.string.seq_residue, group + 1), letter.toString(), name).joinToString(", ")
    }

  override fun speakAll(): String = BioSequences.summary(context, sequence)

  override fun next(): String {
    if (base >= 0) {
      val last = minOf(2, residues.length - group * 3 - 1)
      if (base < last) {
        base++
        return speakCurrent()
      }
      return s(R.string.seq_end_of_codon)
    }
    if (group + 1 >= groups) return s(R.string.seq_end)
    group++
    return speakCurrent()
  }

  override fun previous(): String {
    if (base >= 0) {
      if (base > 0) {
        base--
        return speakCurrent()
      }
      return s(R.string.seq_start_of_codon)
    }
    if (group == 0) return s(R.string.seq_start)
    group--
    return speakCurrent()
  }

  override fun first(): String {
    if (base >= 0) base = 0 else group = 0
    return speakCurrent()
  }

  override fun last(): String {
    if (base >= 0) base = minOf(2, residues.length - group * 3 - 1) else group = groups - 1
    return speakCurrent()
  }

  override fun zoomIn(): String {
    if (!nucleic || base >= 0) return s(R.string.math_zoomed_in)
    base = 0
    return speakCurrent()
  }

  override fun zoomOut(): String {
    if (base < 0) return s(R.string.math_zoomed_out) + ", " + speakAll()
    base = -1
    return speakCurrent()
  }
}

/** An explorer of parts that swipes move between: an equation or a sequence. */
interface PartExplorer {
  fun speakCurrent(): String

  fun speakAll(): String

  fun next(): String

  fun previous(): String

  fun zoomIn(): String

  fun zoomOut(): String

  /** The words for the current part, for a braille display, without sounds. */
  fun currentText(): String = speakCurrent()

  /** Home and End: the first or last part on this level. */
  fun first(): String = speakCurrent()

  fun last(): String = speakCurrent()

  /** Where the current part is. */
  fun whereAmI(): String = speakCurrent()

  /** Double tap: reads the whole by default. */
  fun activate(): String = speakAll()

  /** Ends the explorer: stops what it plays. */
  fun stop() {}
}
