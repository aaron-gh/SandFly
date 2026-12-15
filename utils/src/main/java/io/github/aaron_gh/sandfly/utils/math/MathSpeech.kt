/* Copyright 2026 SandFly contributors. Licensed under the Apache License, Version 2.0. */
package io.github.aaron_gh.sandfly.utils.math

import android.content.Context
import androidx.annotation.StringRes
import io.github.aaron_gh.sandfly.utils.R

/**
 * Turns a [MathNode] into words, in the style of ClearSpeak: short forms such as "x squared" and
 * "a over b" for simple parts, and "end fraction" or "end root" after long parts so that where a
 * part ends is heard.
 */
class MathSpeech(private val context: Context) {
  private fun s(@StringRes id: Int, vararg args: Any): String = context.getString(id, *args)

  fun speak(node: MathNode): String = clean(say(node))

  /** Words for [node] as a part of the equation explorer, with the name of its place. */
  fun speakPart(node: MathNode, place: String?): String {
    val words = if (node == MathNode.EMPTY) s(R.string.math_empty) else speak(node)
    return if (place.isNullOrEmpty()) words else "$place, $words"
  }

  private fun clean(text: String): String =
    text.replace(Regex("\\s+"), " ").replace(" ,", ",").trim()

  private fun say(node: MathNode): String =
    when (node) {
      is MathNode.Row -> row(node.children)
      is MathNode.Num -> node.text
      is MathNode.Ident -> ident(node.text)
      is MathNode.Op -> op(node.text)
      is MathNode.Text -> node.text
      is MathNode.Frac -> fraction(node)
      is MathNode.Root -> root(node)
      is MathNode.Scripts -> scripts(node)
      is MathNode.UnderOver -> underOver(node)
      is MathNode.Fenced -> fenced(node)
      is MathNode.Table -> table(node, R.string.math_table)
      is MathNode.Chem -> chemistry(node.body)
      is MathNode.Unit -> unit(node.symbol, plural = true)
      is MathNode.Styled ->
        s(
          when (node.style) {
            MathNode.Style.BOLD -> R.string.math_bold
            MathNode.Style.SCRIPT -> R.string.math_script
            MathNode.Style.FRAKTUR -> R.string.math_fraktur
          },
          say(node.body),
        )
    }

  private fun row(items: List<MathNode>): String {
    val parts = ArrayList<String>()
    var i = 0
    while (i < items.size) {
      val item = items[i]
      val previous = items.getOrNull(i - 1)
      val next = items.getOrNull(i + 1)
      if (isUnit(item)) {
        // Units after a number: "9.8 meters per second squared".
        var end = i + 1
        while (end < items.size && (isUnit(items[end]) ||
            items[end] is MathNode.Op && (items[end] as MathNode.Op).text in UNIT_OPERATORS &&
            end + 1 < items.size && isUnit(items[end + 1]))) {
          end++
        }
        val one = (previous as? MathNode.Num)?.text == "1"
        parts.add(units(items.subList(i, end), plural = !one))
        i = end
        continue
      }
      // A nuclide: ¹⁴₆C, "C 14, atomic number 6".
      if (item is MathNode.Scripts && item.base == MathNode.EMPTY && item.sup != null &&
        (next is MathNode.Ident || next is MathNode.Styled)) {
        val element = (next as? MathNode.Ident)?.text?.toList()?.joinToString(" ") ?: say(next!!)
        parts.add(
          if (item.sub != null) s(R.string.math_nuclide, element, say(item.sup), say(item.sub))
          else "$element ${say(item.sup)}"
        )
        i += 2
        continue
      }
      when {
        item is MathNode.Op && item.text in MathSymbols.INVISIBLE -> {}
        item.isMinus() && isUnaryPosition(previous) -> parts.add(s(R.string.math_negative))
        // u · v and u × v between vectors: dot and cross products.
        item is MathNode.Op && isVector(previous) && isVector(next) &&
          item.text in setOf("\u00b7", "\u22c5", "\u00d7") ->
          parts.add(s(if (item.text == "\u00d7") R.string.math_cross_product else R.string.math_dot_product))
        // f(x): a one-letter function applied to its argument.
        isAppliedFunction(item, next, items.getOrNull(i + 2)) -> {
          val argument = if (next is MathNode.Fenced) next else items[i + 2]
          val body = (argument as MathNode.Fenced).body
          parts.add(s(R.string.math_function_of, say(item), say(body)))
          i += if (next is MathNode.Fenced) 2 else 3
          continue
        }
        else -> parts.add(say(item))
      }
      i++
    }
    return parts.filter { it.isNotEmpty() }.joinToString(" ")
  }

  /** Whether a minus sign after [previous] is a negative sign. */
  private fun isUnaryPosition(previous: MathNode?): Boolean =
    previous == null || previous is MathNode.Op && previous.text !in setOf(")", "]", "}", "!", "%")

  /** Whether [item] is a function applied to the brackets after it, as in f(x) or f'(x). */
  private fun isAppliedFunction(item: MathNode, next: MathNode?, afterNext: MathNode?): Boolean {
    val name =
      when {
        item is MathNode.Ident -> item.text
        item is MathNode.Scripts && item.sub == null && item.base is MathNode.Ident &&
          (item.sup as? MathNode.Op)?.text?.all { it.toString() == MathSymbols.PRIME } == true ->
          (item.base as MathNode.Ident).text
        else -> return false
      }
    if (next is MathNode.Op && next.text == MathSymbols.FUNCTION_APPLICATION) {
      return afterNext is MathNode.Fenced && afterNext.open == "(" && name !in MathSymbols.FUNCTIONS
    }
    return next is MathNode.Fenced && next.open == "(" && next.body !is MathNode.Table &&
      name in FUNCTION_LETTERS
  }

  private fun ident(text: String): String {
    FUNCTION_WORDS[text]?.let {
      return s(it)
    }
    LETTER_WORDS[text]?.let {
      return s(it)
    }
    if (text.length == 1) {
      val c = text[0]
      val lowerGreek = c.lowercaseChar()
      if (c.isUpperCase() && LETTER_WORDS.containsKey(lowerGreek.toString())) {
        return s(R.string.math_capital, s(LETTER_WORDS.getValue(lowerGreek.toString())))
      }
      if (c.isUpperCase()) return s(R.string.math_capital, text)
    }
    return text
  }

  private fun op(text: String): String {
    if (text in MathSymbols.INVISIBLE) return ""
    OPERATOR_WORDS[text]?.let {
      return s(it)
    }
    if (text.isNotEmpty() && text.all { it.toString() == MathSymbols.PRIME }) {
      return primeWords(text.length, "").trim()
    }
    return when (text) {
      "," -> ","
      ";" -> ";"
      else -> LETTER_WORDS[text]?.let { s(it) } ?: text
    }
  }

  private fun fraction(node: MathNode.Frac): String {
    derivative(node)?.let {
      return it
    }
    val num = node.num
    val den = node.den
    if (num.isSimple() && num !is MathNode.Op && den.isSimple() && den !is MathNode.Op) {
      return s(R.string.math_fraction_simple, say(num), say(den))
    }
    return s(R.string.math_fraction, say(num), say(den))
  }

  /**
   * d y over d x, d²y over dx², ∂f over ∂x: "the derivative of y with respect to x", "the second
   * derivative ...", "the partial derivative ...". Null for other fractions.
   */
  private fun derivative(node: MathNode.Frac): String? {
    fun dOf(item: MathNode?): Pair<String, MathNode?>? {
      val base = if (item is MathNode.Scripts) item.base else item
      val text = (base as? MathNode.Ident)?.text ?: (base as? MathNode.Op)?.text ?: return null
      if (text != "d" && text != MathSymbols.PARTIAL) return null
      return text to (item as? MathNode.Scripts)?.sup
    }
    val top = node.num.items
    val bottom = node.den.items
    val (d, order) = dOf(top.firstOrNull()) ?: return null
    if (bottom.size != 2 || dOf(bottom[0])?.first != d) return null
    val variableNode = bottom[1].let { if (order != null && it is MathNode.Scripts) it.base else it }
    val variable = say(variableNode)
    val function = MathNode.row(top.drop(1)).takeIf { top.size > 1 }?.let { say(it) }
    val partial = d == MathSymbols.PARTIAL
    val kind =
      when ((order as? MathNode.Num)?.text) {
        null, "1" -> if (partial) R.string.math_partial_derivative else R.string.math_derivative
        "2" -> if (partial) R.string.math_second_partial_derivative else R.string.math_second_derivative
        else -> return null
      }
    if (function != null) return s(kind, function, variable)
    // d/dx alone, applied to what follows it.
    if (order != null && (order as? MathNode.Num)?.text != "1") return null
    return s(if (partial) R.string.math_partial_derivative_by else R.string.math_derivative_by, variable)
  }

  private fun root(node: MathNode.Root): String {
    val simple = node.radicand.isSimple()
    val radicand = say(node.radicand)
    val index = node.index
    return when {
      index == null ->
        s(if (simple) R.string.math_square_root_simple else R.string.math_square_root, radicand)
      index is MathNode.Num && index.text == "2" ->
        s(if (simple) R.string.math_square_root_simple else R.string.math_square_root, radicand)
      index is MathNode.Num && index.text == "3" ->
        s(if (simple) R.string.math_cube_root_simple else R.string.math_cube_root, radicand)
      else -> s(R.string.math_root, say(index), radicand)
    }
  }

  private fun scripts(node: MathNode.Scripts): String {
    val baseText = textOf(node.base)
    if (baseText in MathSymbols.LARGE_OPERATORS) {
      return limits(say(node.base), node.sub, node.sup)
    }
    if (baseText in MathSymbols.LIMIT_FUNCTIONS && node.sub != null && node.sup == null) {
      return limitAs(node.base, node.sub)
    }
    var text = say(node.base)
    if (node.base == MathNode.EMPTY) text = ""
    node.sub?.let { sub ->
      text = s(if (sub.isSimple()) R.string.math_sub else R.string.math_sub_end, text, say(sub))
    }
    node.sup?.let { sup -> text = power(text, sup) }
    return text
  }

  private fun power(base: String, sup: MathNode): String {
    if (sup is MathNode.Op && sup.text.isNotEmpty() &&
      sup.text.all { it.toString() == MathSymbols.PRIME }) {
      return primeWords(sup.text.length, base)
    }
    if (sup is MathNode.Op && sup.text == "\u00b0") return "$base ${s(R.string.math_degrees)}"
    if (sup is MathNode.Num && sup.text == "2") return s(R.string.math_squared, base)
    if (sup is MathNode.Num && sup.text == "3") return s(R.string.math_cubed, base)
    // Primes followed by an exponent: f prime squared.
    val items = sup.items
    val first = items.firstOrNull()
    if (items.size > 1 && first is MathNode.Op && first.text.all { it.toString() == MathSymbols.PRIME }) {
      return power(primeWords(first.text.length, base), MathNode.row(items.drop(1)))
    }
    return s(if (sup.isSimple()) R.string.math_power else R.string.math_power_end, base, say(sup))
  }

  private fun primeWords(count: Int, base: String): String =
    when (count) {
      1 -> s(R.string.math_prime, base)
      2 -> s(R.string.math_double_prime, base)
      3 -> s(R.string.math_triple_prime, base)
      else -> List(count) { s(R.string.math_prime, "") }.joinToString(" ", prefix = "$base ")
    }

  private fun limits(operator: String, lower: MathNode?, upper: MathNode?): String =
    when {
      lower != null && upper != null -> s(R.string.math_from_to, operator, say(lower), say(upper))
      lower != null -> s(R.string.math_lower_limit, operator, say(lower))
      upper != null -> s(R.string.math_upper_limit, operator, say(upper))
      else -> operator
    }

  /** lim under x → 0: "limit as x approaches 0". */
  private fun limitAs(function: MathNode, under: MathNode): String {
    val words =
      under.items.joinToString(" ") {
        if (it is MathNode.Op && it.text == "\u2192") s(R.string.math_approaches) else say(it)
      }
    return s(R.string.math_limit_as, say(function), words)
  }

  private fun underOver(node: MathNode.UnderOver): String {
    val baseText = textOf(node.base)
    if (baseText in MathSymbols.LARGE_OPERATORS) return limits(say(node.base), node.under, node.over)
    if (baseText in MathSymbols.LIMIT_FUNCTIONS && node.under != null && node.over == null) {
      return limitAs(node.base, node.under)
    }
    val base = say(node.base)
    val over = (node.over as? MathNode.Op)?.text?.let { MathSymbols.accent(it) }
    val under = (node.under as? MathNode.Op)?.text?.let { MathSymbols.accent(it) }
    var text = base
    if (node.under != null) {
      text =
        if (under == MathSymbols.UNDERLINE || under == MathSymbols.BAR) {
          s(R.string.math_underlined, text)
        } else {
          s(R.string.math_with_below, text, say(node.under))
        }
    }
    if (node.over != null) {
      text =
        when (over) {
          MathSymbols.BAR -> s(R.string.math_bar, text)
          MathSymbols.HAT -> s(R.string.math_hat, text)
          MathSymbols.VECTOR -> s(R.string.math_vector, text)
          MathSymbols.DOT -> s(R.string.math_dot_accent, text)
          MathSymbols.DOUBLE_DOT -> s(R.string.math_double_dot_accent, text)
          MathSymbols.TILDE -> s(R.string.math_tilde, text)
          else -> s(R.string.math_with_above, text, say(node.over))
        }
    }
    return text
  }

  private fun fenced(node: MathNode.Fenced): String {
    val body = node.body
    if (body is MathNode.Table) {
      return when {
        node.open == "|" -> table(body, R.string.math_determinant)
        node.open == "{" && node.close.isEmpty() -> cases(body)
        else -> table(body, R.string.math_matrix)
      }
    }
    val inner = say(body)
    val simple = body.isSimple()
    // Dirac notation: ⟨a|, |b⟩ and ⟨a|b⟩.
    if (node.open == "\u27e8" && node.close == "|") return s(R.string.math_bra, inner)
    if (node.open == "|" && node.close == "\u27e9") return s(R.string.math_ket, inner)
    val braket = body.items
    if (node.open == "\u27e8" && node.close == "\u27e9" && braket.size == 3 &&
      (braket[1] as? MathNode.Op)?.text == "|") {
      return s(R.string.math_braket, say(braket[0]), say(braket[2]))
    }
    return when (node.open) {
      "|" ->
        if (isVector(body)) s(R.string.math_magnitude, inner)
        else s(if (simple) R.string.math_absolute_value_simple else R.string.math_absolute_value, inner)
      "\u2016" -> s(R.string.math_norm, inner)
      "\u230a" -> s(R.string.math_floor, inner)
      "\u2308" -> s(R.string.math_ceiling, inner)
      else -> listOf(op(node.open), inner, op(node.close)).filter { it.isNotEmpty() }.joinToString(" ")
    }
  }

  /**
   * A matrix as MathCAT reads it: small matrices of simple entries row by row, others with the
   * column of each entry; one-column and one-row matrices by their entries.
   */
  private fun table(table: MathNode.Table, @StringRes kind: Int): String {
    val rows = table.rows.size
    val columns = table.rows.maxOfOrNull { it.size } ?: 0
    val simple = table.rows.all { row -> row.all { it.isSimple() } }
    val parts = ArrayList<String>()
    fun entry(cell: MathNode) = if (cell == MathNode.EMPTY) s(R.string.math_empty) else say(cell)
    when {
      columns == 1 && rows > 1 && kind == R.string.math_matrix -> {
        parts.add(s(R.string.math_column_matrix, rows, columns))
        table.rows.forEachIndexed { r, row ->
          if (!(simple && rows <= 3)) parts.add(s(R.string.math_row, r + 1))
          parts.add(row.firstOrNull()?.let { entry(it) } ?: s(R.string.math_empty))
        }
      }
      rows == 1 && columns > 1 && kind == R.string.math_matrix -> {
        parts.add(s(R.string.math_row_matrix, rows, columns))
        val row = table.rows[0]
        parts.add(
          if (simple && columns <= 3) row.joinToString(", ") { entry(it) }
          else row.mapIndexed { c, cell -> s(R.string.math_column, c + 1) + "; " + entry(cell) }
            .joinToString(", ")
        )
      }
      else -> {
        parts.add(s(kind, rows, columns))
        val small = simple && rows <= 3 && columns <= 3
        table.rows.forEachIndexed { r, row ->
          parts.add(s(R.string.math_row, r + 1))
          parts.add(
            if (small) row.joinToString(", ") { entry(it) }
            else row.mapIndexed { c, cell -> s(R.string.math_column, c + 1) + "; " + entry(cell) }
              .joinToString(", ")
          )
        }
      }
    }
    return parts.joinToString("; ")
  }

  /** Cases: "2 cases; case 1; x if x is at least 0; case 2; negative x if x is less than 0". */
  private fun cases(table: MathNode.Table): String {
    val parts = ArrayList<String>()
    parts.add(context.resources.getQuantityString(R.plurals.math_cases, table.rows.size, table.rows.size))
    table.rows.forEachIndexed { r, row ->
      parts.add(s(R.string.math_case, r + 1))
      val value = row.firstOrNull()?.let { say(it) }.orEmpty()
      val condition = row.drop(1).joinToString(" ") { say(it) }.trim()
      val ifWord = s(R.string.math_if)
      // A condition already written with "if", or "otherwise", takes no other.
      val needsIf = condition.isNotEmpty() && !condition.startsWith("$ifWord ") &&
        (row.getOrNull(1) as? MathNode.Text)?.text?.startsWith("otherwise") != true
      parts.add(if (needsIf) "$value $ifWord $condition" else "$value $condition".trim())
    }
    return parts.joinToString("; ")
  }

  private fun isUnit(node: MathNode?): Boolean =
    node is MathNode.Unit || node is MathNode.Scripts && node.base is MathNode.Unit

  /** A vector: bold, or with an arrow over it. */
  private fun isVector(node: MathNode?): Boolean =
    node is MathNode.Styled && node.style == MathNode.Style.BOLD ||
      node is MathNode.UnderOver && node.over is MathNode.Op &&
      MathSymbols.accent((node.over as MathNode.Op).text) == MathSymbols.VECTOR ||
      node is MathNode.UnderOver && isVector(node.base)

  /** A unit by its name, or its symbol when SandFly has no name for it. */
  private fun unit(symbol: String, plural: Boolean): String {
    val names = UNIT_NAMES[symbol] ?: return symbol
    return context.resources.getQuantityString(names, if (plural) 2 else 1)
  }

  /**
   * Units in words: the last unit before "per" in the plural after a number other than 1, units
   * after "per" in the singular, and powers as "squared" and "cubed": "kilogram meters per second
   * squared".
   */
  private fun units(run: List<MathNode>, plural: Boolean): String {
    // Where "per" starts: a slash, or a unit with a negative power, as in N m^-1.
    val per =
      run.indexOfFirst {
          it is MathNode.Op && it.text == "/" ||
            it is MathNode.Scripts && it.sup?.items?.firstOrNull()?.isMinus() == true
        }
        .let { if (it < 0) run.size else it }
    val lastBeforePer = (0 until per).lastOrNull { isUnit(run[it]) } ?: -1
    val words = ArrayList<String>()
    run.forEachIndexed { k, part ->
      val pluralHere = plural && k == lastBeforePer
      when {
        part is MathNode.Op && part.text == "/" -> words.add(s(R.string.math_per))
        part is MathNode.Op -> {}
        part is MathNode.Unit -> words.add(unit(part.symbol, pluralHere))
        part is MathNode.Scripts -> {
          val symbol = (part.base as MathNode.Unit).symbol
          val sup = part.sup
          val negative = sup?.items?.firstOrNull()?.isMinus() == true
          val power = if (negative) MathNode.row(sup!!.items.drop(1)) else sup
          if (negative) words.add(s(R.string.math_per))
          val name = unit(symbol, pluralHere && !negative)
          words.add(if (power == null || power == MathNode.Num("1")) name else power(name, power))
        }
      }
    }
    return words.joinToString(" ")
  }

  /** A chemical formula or equation: "2 H 2 plus O 2 yields 2 H 2 O". */
  private fun chemistry(node: MathNode): String =
    when (node) {
      is MathNode.Row ->
        if (node.children.any { it is MathNode.Scripts && it.base == MathNode.EMPTY }) row(node.children)
        else node.children.joinToString(" ") { chemistry(it) }
      // An element's letters one by one, as in "N a".
      is MathNode.Ident -> node.text.toList().joinToString(" ")
      is MathNode.Num -> node.text
      is MathNode.Text -> STATE_WORDS[node.text]?.let { s(it) } ?: node.text
      is MathNode.Op ->
        when (node.text) {
          "\u2192" -> s(R.string.math_yields)
          "\u21cc" -> s(R.string.math_equilibrium)
          "\u00b7" -> s(R.string.math_dot_product)
          else -> op(node.text)
        }
      is MathNode.Scripts ->
        listOfNotNull(
            chemistry(node.base),
            node.sub?.let { chemistry(it) },
            node.sup?.let { chemistry(it) },
          )
          .joinToString(" ")
      // A state, as in (aq), is said alone; a group in its brackets.
      is MathNode.Fenced ->
        if (node.body is MathNode.Text && (node.body as MathNode.Text).text in STATE_WORDS) {
          chemistry(node.body)
        } else {
          listOf(op(node.open), chemistry(node.body), op(node.close)).joinToString(" ")
        }
      else -> say(node)
    }

  private fun textOf(node: MathNode): String? =
    when (node) {
      is MathNode.Op -> node.text
      is MathNode.Ident -> node.text
      else -> null
    }

  companion object {
    /** Operators between units: per, and the dot of a product. */
    private val UNIT_OPERATORS = setOf("/", "\u00b7", "\u22c5")

    private val STATE_WORDS =
      mapOf(
        "aq" to R.string.math_state_aq,
        "s" to R.string.math_state_s,
        "l" to R.string.math_state_l,
        "g" to R.string.math_state_g,
      )

    private val UNIT_NAMES: Map<String, Int> =
      mapOf(
        "m" to R.plurals.math_unit_m,
        "cm" to R.plurals.math_unit_cm,
        "mm" to R.plurals.math_unit_mm,
        "km" to R.plurals.math_unit_km,
        "\u03bcm" to R.plurals.math_unit_um,
        "nm" to R.plurals.math_unit_nm,
        "s" to R.plurals.math_unit_s,
        "ms" to R.plurals.math_unit_ms,
        "\u03bcs" to R.plurals.math_unit_us,
        "ns" to R.plurals.math_unit_ns,
        "min" to R.plurals.math_unit_min,
        "h" to R.plurals.math_unit_h,
        "g" to R.plurals.math_unit_g,
        "kg" to R.plurals.math_unit_kg,
        "mg" to R.plurals.math_unit_mg,
        "\u03bcg" to R.plurals.math_unit_ug,
        "N" to R.plurals.math_unit__n,
        "kN" to R.plurals.math_unit_k_n,
        "J" to R.plurals.math_unit__j,
        "kJ" to R.plurals.math_unit_k_j,
        "MJ" to R.plurals.math_unit__m_j,
        "W" to R.plurals.math_unit__w,
        "kW" to R.plurals.math_unit_k_w,
        "MW" to R.plurals.math_unit__m_w,
        "Pa" to R.plurals.math_unit__pa,
        "kPa" to R.plurals.math_unit_k_pa,
        "hPa" to R.plurals.math_unit_h_pa,
        "Hz" to R.plurals.math_unit__hz,
        "kHz" to R.plurals.math_unit_k_hz,
        "MHz" to R.plurals.math_unit__m_hz,
        "GHz" to R.plurals.math_unit__g_hz,
        "V" to R.plurals.math_unit__v,
        "mV" to R.plurals.math_unit_m_v,
        "kV" to R.plurals.math_unit_k_v,
        "A" to R.plurals.math_unit__a,
        "mA" to R.plurals.math_unit_m_a,
        "\u03a9" to R.plurals.math_unit_ohm,
        "k\u03a9" to R.plurals.math_unit_kohm,
        "M\u03a9" to R.plurals.math_unit_megohm,
        "K" to R.plurals.math_unit__k,
        "\u00b0C" to R.plurals.math_unit_degc,
        "\u00b0F" to R.plurals.math_unit_degf,
        "mol" to R.plurals.math_unit_mol,
        "mmol" to R.plurals.math_unit_mmol,
        "L" to R.plurals.math_unit__l,
        "mL" to R.plurals.math_unit_m_l,
        "eV" to R.plurals.math_unit_e_v,
        "keV" to R.plurals.math_unit_ke_v,
        "MeV" to R.plurals.math_unit__me_v,
        "C" to R.plurals.math_unit__c,
        "T" to R.plurals.math_unit__t,
        "cd" to R.plurals.math_unit_cd,
        "lb" to R.plurals.math_unit_lb,
        "ft" to R.plurals.math_unit_ft,
        "in" to R.plurals.math_unit_in,
        "mi" to R.plurals.math_unit_mi,
        "kWh" to R.plurals.math_unit_k_wh,
        "Wh" to R.plurals.math_unit__wh,
        "dB" to R.plurals.math_unit_d_b,
        "atm" to R.plurals.math_unit_atm,
        "bar" to R.plurals.math_unit_bar,
        "cal" to R.plurals.math_unit_cal,
        "kcal" to R.plurals.math_unit_kcal,
      )

    /** Letters read as functions before brackets: f of x. */
    private val FUNCTION_LETTERS = setOf("f", "g", "h", "F", "G", "H", "\u03c6", "\u03c8")

    private val OPERATOR_WORDS: Map<String, Int> =
      mapOf(
        "+" to R.string.math_plus,
        "-" to R.string.math_minus,
        MathSymbols.MINUS to R.string.math_minus,
        "\u00d7" to R.string.math_times,
        "\u00b7" to R.string.math_times,
        "\u22c5" to R.string.math_times,
        "*" to R.string.math_times,
        "\u2217" to R.string.math_times,
        "\u00f7" to R.string.math_divided_by,
        "/" to R.string.math_slash,
        "\u2215" to R.string.math_slash,
        "\u00b1" to R.string.math_plus_or_minus,
        "\u2213" to R.string.math_minus_or_plus,
        "=" to R.string.math_equals,
        "\u2260" to R.string.math_not_equal,
        "<" to R.string.math_less_than,
        ">" to R.string.math_greater_than,
        "\u2264" to R.string.math_less_or_equal,
        "\u2265" to R.string.math_greater_or_equal,
        "\u2248" to R.string.math_approximately,
        "\u2261" to R.string.math_identical,
        "\u223c" to R.string.math_similar,
        "\u2243" to R.string.math_similar,
        "\u2245" to R.string.math_congruent,
        "\u221d" to R.string.math_proportional,
        "\u226a" to R.string.math_much_less,
        "\u226b" to R.string.math_much_greater,
        ":=" to R.string.math_defined_as,
        "\u2254" to R.string.math_defined_as,
        "\u221e" to R.string.math_infinity,
        "\u2202" to R.string.math_partial,
        "\u2207" to R.string.math_del,
        "\u2208" to R.string.math_element_of,
        "\u2209" to R.string.math_not_element_of,
        "\u220b" to R.string.math_contains,
        "\u2282" to R.string.math_subset,
        "\u2286" to R.string.math_subset_or_equal,
        "\u2283" to R.string.math_superset,
        "\u2287" to R.string.math_superset_or_equal,
        "\u222a" to R.string.math_union,
        "\u2229" to R.string.math_intersection,
        "\u2216" to R.string.math_set_minus,
        "\u2205" to R.string.math_empty_set,
        "\u2200" to R.string.math_for_all,
        "\u2203" to R.string.math_there_exists,
        "\u2204" to R.string.math_there_does_not_exist,
        "\u00ac" to R.string.math_not,
        "\u2227" to R.string.math_and,
        "\u2228" to R.string.math_or,
        "\u2192" to R.string.math_right_arrow,
        "\u2190" to R.string.math_left_arrow,
        "\u2194" to R.string.math_left_right_arrow,
        "\u21d2" to R.string.math_implies,
        "\u21d0" to R.string.math_implied_by,
        "\u21d4" to R.string.math_if_and_only_if,
        "\u21a6" to R.string.math_maps_to,
        "\u2191" to R.string.math_up_arrow,
        "\u2193" to R.string.math_down_arrow,
        "\u2026" to R.string.math_ellipsis,
        "\u22ef" to R.string.math_ellipsis,
        "\u22ee" to R.string.math_vertical_ellipsis,
        "\u22f1" to R.string.math_diagonal_ellipsis,
        "\u2218" to R.string.math_composed_with,
        "\u00b0" to R.string.math_degrees,
        "\u2220" to R.string.math_angle,
        "\u2221" to R.string.math_measured_angle,
        "\u22a5" to R.string.math_perpendicular,
        "\u2225" to R.string.math_parallel,
        "\u25b3" to R.string.math_triangle,
        "\u2223" to R.string.math_divides,
        "\u2234" to R.string.math_therefore,
        "\u2235" to R.string.math_because,
        "!" to R.string.math_factorial,
        "%" to R.string.math_percent,
        "\u2295" to R.string.math_direct_sum,
        "\u2297" to R.string.math_tensor_product,
        "\u2211" to R.string.math_sum,
        "\u220f" to R.string.math_product,
        "\u2210" to R.string.math_coproduct,
        "\u222b" to R.string.math_integral,
        "\u222c" to R.string.math_double_integral,
        "\u222d" to R.string.math_triple_integral,
        "\u222e" to R.string.math_contour_integral,
        "\u22c3" to R.string.math_big_union,
        "\u22c2" to R.string.math_big_intersection,
        "\u2a01" to R.string.math_direct_sum,
        "\u2a02" to R.string.math_tensor_product,
        "(" to R.string.math_open_paren,
        ")" to R.string.math_close_paren,
        "[" to R.string.math_open_bracket,
        "]" to R.string.math_close_bracket,
        "{" to R.string.math_open_brace,
        "}" to R.string.math_close_brace,
        "\u27e8" to R.string.math_open_angle,
        "\u27e9" to R.string.math_close_angle,
      )

    private val FUNCTION_WORDS: Map<String, Int> =
      mapOf(
        "sin" to R.string.math_sine,
        "cos" to R.string.math_cosine,
        "tan" to R.string.math_tangent,
        "cot" to R.string.math_cotangent,
        "sec" to R.string.math_secant,
        "csc" to R.string.math_cosecant,
        "arcsin" to R.string.math_arcsine,
        "arccos" to R.string.math_arccosine,
        "arctan" to R.string.math_arctangent,
        "sinh" to R.string.math_hyperbolic_sine,
        "cosh" to R.string.math_hyperbolic_cosine,
        "tanh" to R.string.math_hyperbolic_tangent,
        "coth" to R.string.math_hyperbolic_cotangent,
        "log" to R.string.math_log,
        "lg" to R.string.math_log,
        "ln" to R.string.math_natural_log,
        "exp" to R.string.math_exponential,
        "lim" to R.string.math_limit,
        "liminf" to R.string.math_limit_inferior,
        "limsup" to R.string.math_limit_superior,
        "max" to R.string.math_maximum,
        "min" to R.string.math_minimum,
        "sup" to R.string.math_supremum,
        "inf" to R.string.math_infimum,
        "det" to R.string.math_determinant_function,
        "dim" to R.string.math_dimension,
        "ker" to R.string.math_kernel,
        "deg" to R.string.math_degree_function,
        "gcd" to R.string.math_gcd,
        "arg" to R.string.math_argument,
        "Pr" to R.string.math_probability,
        "mod" to R.string.math_modulo,
      )

    private val LETTER_WORDS: Map<String, Int> =
      mapOf(
        "\u03b1" to R.string.math_alpha,
        "\u03b2" to R.string.math_beta,
        "\u03b3" to R.string.math_gamma,
        "\u03b4" to R.string.math_delta,
        "\u03b5" to R.string.math_epsilon,
        "\u03f5" to R.string.math_epsilon,
        "\u03b6" to R.string.math_zeta,
        "\u03b7" to R.string.math_eta,
        "\u03b8" to R.string.math_theta,
        "\u03d1" to R.string.math_theta,
        "\u03b9" to R.string.math_iota,
        "\u03ba" to R.string.math_kappa,
        "\u03bb" to R.string.math_lambda,
        "\u03bc" to R.string.math_mu,
        "\u03bd" to R.string.math_nu,
        "\u03be" to R.string.math_xi,
        "\u03bf" to R.string.math_omicron,
        "\u03c0" to R.string.math_pi,
        "\u03d6" to R.string.math_pi,
        "\u03c1" to R.string.math_rho,
        "\u03f1" to R.string.math_rho,
        "\u03c3" to R.string.math_sigma,
        "\u03c2" to R.string.math_sigma,
        "\u03c4" to R.string.math_tau,
        "\u03c5" to R.string.math_upsilon,
        "\u03c6" to R.string.math_phi,
        "\u03d5" to R.string.math_phi,
        "\u03c7" to R.string.math_chi,
        "\u03c8" to R.string.math_psi,
        "\u03c9" to R.string.math_omega,
        "\u211d" to R.string.math_real_numbers,
        "\u2115" to R.string.math_natural_numbers,
        "\u2124" to R.string.math_integers,
        "\u211a" to R.string.math_rational_numbers,
        "\u2102" to R.string.math_complex_numbers,
        "\u2113" to R.string.math_script_l,
        "\u210f" to R.string.math_h_bar,
        "\u2135" to R.string.math_aleph,
      )
  }
}
