/* Copyright 2026 SandFly contributors. Licensed under the Apache License, Version 2.0. */
package io.github.aaron_gh.sandfly.utils.math

import java.util.Locale

/** Units of measure and chemical formulas, read from LaTeX (siunitx, mhchem) and typed text. */
object ScienceNotation {
  /** Longest chemistry or unit text read. */
  private const val MAX_LENGTH = 1000

  /** Unit symbols, longest first where one starts another. */
  val UNIT_SYMBOLS =
    listOf(
        "m", "cm", "mm", "km", "μm", "nm", "s", "ms", "μs", "ns", "min", "h", "g",
        "kg", "mg", "μg", "N", "kN", "J", "kJ", "MJ", "W", "kW", "MW", "Pa", "kPa", "hPa",
        "Hz", "kHz", "MHz", "GHz", "V", "mV", "kV", "A", "mA", "Ω", "kΩ", "MΩ", "K",
        "°C", "°F", "mol", "mmol", "L", "mL", "eV", "keV", "MeV", "C", "T", "cd", "lb",
        "ft", "in", "mi", "kWh", "Wh", "dB", "atm", "bar", "cal", "kcal",
      )
      .sortedByDescending { it.length }

  /** siunitx unit commands and their symbols. */
  private val SIUNITX =
    mapOf(
      "meter" to "m", "metre" to "m", "second" to "s", "gram" to "g", "newton" to "N",
      "joule" to "J", "watt" to "W", "pascal" to "Pa", "hertz" to "Hz", "volt" to "V",
      "ampere" to "A", "ohm" to "Ω", "kelvin" to "K", "degreeCelsius" to "°C",
      "celsius" to "°C", "mole" to "mol", "liter" to "L", "litre" to "L",
      "electronvolt" to "eV", "coulomb" to "C", "tesla" to "T", "candela" to "cd",
      "minute" to "min", "hour" to "h", "decibel" to "dB", "atmosphere" to "atm", "bar" to "bar",
      "calorie" to "cal",
    )

  private val SI_PREFIXES =
    mapOf(
      "kilo" to "k", "centi" to "c", "milli" to "m", "micro" to "μ", "nano" to "n",
      "mega" to "M", "giga" to "G", "hecto" to "h",
    )

  /** Words for units in typed or dictated math, singular and plural. */
  val UNIT_WORDS: Map<String, String> =
    buildMap {
      fun add(symbol: String, vararg words: String) = words.forEach { put(it, symbol) }
      add("m", "meter", "meters", "metre", "metres")
      add("km", "kilometer", "kilometers", "kilometre", "kilometres")
      add("cm", "centimeter", "centimeters", "centimetre", "centimetres")
      add("mm", "millimeter", "millimeters", "millimetre", "millimetres")
      add("s", "second", "seconds")
      add("ms", "millisecond", "milliseconds")
      add("min", "minute", "minutes")
      add("h", "hour", "hours")
      add("g", "gram", "grams")
      add("kg", "kilogram", "kilograms")
      add("mg", "milligram", "milligrams")
      add("N", "newton", "newtons")
      add("J", "joule", "joules")
      add("W", "watt", "watts")
      add("Pa", "pascal", "pascals")
      add("Hz", "hertz")
      add("V", "volt", "volts")
      add("A", "ampere", "amperes", "amp", "amps")
      add("Ω", "ohm", "ohms")
      add("K", "kelvin", "kelvins")
      add("mol", "mole", "moles")
      add("L", "liter", "liters", "litre", "litres")
      add("mL", "milliliter", "milliliters", "millilitre", "millilitres")
      add("eV", "electronvolt", "electronvolts")
      add("C", "coulomb", "coulombs")
      add("T", "tesla", "teslas")
    }

  /** Whether [text] is a unit expression, such as "m/s^2" or "kg m s^{-2}". */
  fun isUnits(text: String): Boolean = parseUnits(text) != null

  /**
   * Units from siunitx (\meter\per\second\squared) or literal text (m/s^2, kg.m/s^2, m s^{-2}),
   * or null when [text] isn't all units.
   */
  fun parseUnits(text: String): MathNode? {
    val source = text.trim().take(MAX_LENGTH)
    if (source.isEmpty()) return null
    return if (source.contains('\\')) parseSiunitx(source) else parseLiteralUnits(source)
  }

  private fun parseSiunitx(text: String): MathNode? {
    val items = ArrayList<MathNode>()
    var prefix = ""
    var per = false
    for (match in Regex("\\\\([a-zA-Z]+)(\\{[^}]*\\})?|([^\\\\\\s]+)").findAll(text)) {
      val command = match.groupValues[1]
      when {
        command.isEmpty() -> {
          val literal = parseLiteralUnits(match.value) ?: return null
          items.addAll(literal.items)
        }
        command in SI_PREFIXES -> prefix = SI_PREFIXES.getValue(command)
        command == "per" -> per = true
        command == "squared" || command == "cubed" || command == "tothe" -> {
          val power =
            when (command) {
              "squared" -> "2"
              "cubed" -> "3"
              else -> match.groupValues[2].trim('{', '}')
            }
          val last = items.removeLastOrNull() ?: return null
          items.add(MathNode.Scripts(last, sup = MathNode.Num(power)))
        }
        command in SIUNITX -> {
          if (per) {
            items.add(MathNode.Op("/"))
            per = false
          } else if (items.isNotEmpty()) {
            items.add(MathNode.Op("·"))
          }
          items.add(MathNode.Unit(prefix + SIUNITX.getValue(command)))
          prefix = ""
        }
        else -> return null
      }
    }
    return if (items.isEmpty()) null else MathNode.row(items)
  }

  private fun parseLiteralUnits(text: String): MathNode? {
    val items = ArrayList<MathNode>()
    var i = 0
    while (i < text.length) {
      val c = text[i]
      when {
        c.isWhitespace() || c == '~' -> {
          i++
          if (items.lastOrNull() is MathNode.Unit || items.lastOrNull() is MathNode.Scripts) {
            if (i < text.length && text[i] != '/' && text[i] != '^') items.add(MathNode.Op("·"))
          }
        }
        c == '/' -> {
          if (items.lastOrNull() is MathNode.Op) items.removeAt(items.size - 1)
          items.add(MathNode.Op("/"))
          i++
        }
        c == '.' || c == '*' || c == '·' || c == '⋅' -> {
          items.add(MathNode.Op("·"))
          i++
        }
        c == '^' || c in MathSymbols.SUPERSCRIPTS -> {
          var j = i
          val power = StringBuilder()
          if (c == '^') {
            j++
            val braced = j < text.length && text[j] == '{'
            if (braced) j++
            while (j < text.length && (text[j].isDigit() || text[j] == '-' || text[j] == '−')) {
              power.append(text[j++])
            }
            if (braced && j < text.length && text[j] == '}') j++
          } else {
            while (j < text.length && text[j] in MathSymbols.SUPERSCRIPTS) {
              power.append(MathSymbols.SUPERSCRIPTS.getValue(text[j++]))
            }
          }
          val last = items.removeLastOrNull() ?: return null
          if (power.isEmpty()) return null
          val exponent = power.toString().replace('−', '-')
          items.add(
            MathNode.Scripts(
              last,
              sup =
                if (exponent.startsWith("-")) {
                  MathNode.row(listOf(MathNode.Op(MathSymbols.MINUS), MathNode.Num(exponent.drop(1))))
                } else {
                  MathNode.Num(exponent)
                },
            )
          )
          i = j
        }
        else -> {
          val symbol = UNIT_SYMBOLS.firstOrNull { text.startsWith(it, i) && !followedByLetter(text, i + it.length) }
            ?: return null
          if (items.lastOrNull() is MathNode.Unit || items.lastOrNull() is MathNode.Scripts) {
            items.add(MathNode.Op("·"))
          }
          items.add(MathNode.Unit(symbol))
          i += symbol.length
        }
      }
    }
    while (items.lastOrNull() is MathNode.Op) items.removeAt(items.size - 1)
    return if (items.isEmpty()) null else MathNode.row(items)
  }

  private fun followedByLetter(text: String, i: Int) = i < text.length && text[i].isLetter()

  /** The chemistry of mhchem's \ce{...}, such as `2H2 + O2 -> 2H2O` or `SO4^{2-}`. */
  fun parseChemistry(text: String): MathNode {
    val source = text.take(MAX_LENGTH)
    val items = ArrayList<MathNode>()
    var i = 0
    // Whether the next number is a coefficient, at the start of a species.
    var speciesStart = true
    while (i < source.length) {
      val c = source[i]
      when {
        c.isWhitespace() -> {
          i++
          speciesStart = true
        }
        source.startsWith("<=>", i) || source.startsWith("<=>>", i) -> {
          items.add(MathNode.Op("⇌"))
          i += 3
          speciesStart = true
        }
        source.startsWith("<->", i) -> {
          items.add(MathNode.Op("↔"))
          i += 3
          speciesStart = true
        }
        source.startsWith("->", i) -> {
          items.add(MathNode.Op("→"))
          i += 2
          speciesStart = true
        }
        source.startsWith("<-", i) -> {
          items.add(MathNode.Op("←"))
          i += 2
          speciesStart = true
        }
        // A state: (aq), (s), (l), (g).
        STATES.keys.any { source.startsWith(it, i) } -> {
          val state = STATES.keys.first { source.startsWith(it, i) }
          items.add(MathNode.Fenced("(", ")", MathNode.Text(STATES.getValue(state))))
          i += state.length
        }
        c.isDigit() && speciesStart -> {
          var j = i
          while (j < source.length && (source[j].isDigit() || source[j] == '/')) j++
          items.add(MathNode.Num(source.substring(i, j)))
          i = j
          speciesStart = false
        }
        c.isDigit() -> {
          var j = i
          while (j < source.length && source[j].isDigit()) j++
          attach(items, sub = MathNode.Num(source.substring(i, j)))
          i = j
        }
        c == '_' -> {
          val (arg, end) = argument(source, i + 1)
          attach(items, sub = MathNode.Num(arg))
          i = end
        }
        c == '^' -> {
          val (arg, end) = argument(source, i + 1)
          attach(items, sup = charge(arg))
          i = end
        }
        // Na+ and Cl-: a charge straight after the formula.
        (c == '+' || c == '-') && !speciesStart && (i + 1 >= source.length || source[i + 1].isWhitespace()) -> {
          attach(items, sup = charge(c.toString()))
          i++
        }
        c == '+' -> {
          items.add(MathNode.Op("+"))
          i++
          speciesStart = true
        }
        c == '*' || c == '.' || c == '·' -> {
          items.add(MathNode.Op("·"))
          i++
          speciesStart = true
        }
        c == '(' || c == '[' -> {
          items.add(MathNode.Op(c.toString()))
          i++
          speciesStart = false
        }
        c == ')' || c == ']' -> {
          // Close the group, so that a count after it, as in Ca(OH)2, is the group's.
          val open = if (c == ')') "(" else "["
          val start = items.indexOfLast { it is MathNode.Op && it.text == open }
          if (start >= 0) {
            val body = MathNode.row(items.subList(start + 1, items.size).toList())
            while (items.size > start) items.removeAt(items.size - 1)
            items.add(MathNode.Fenced(open, c.toString(), body))
          } else {
            items.add(MathNode.Op(c.toString()))
          }
          i++
        }
        c.isUpperCase() -> {
          var j = i + 1
          while (j < source.length && source[j].isLowerCase()) j++
          items.add(MathNode.Ident(source.substring(i, j)))
          i = j
          speciesStart = false
        }
        else -> {
          items.add(MathNode.Ident(c.toString()))
          i++
          speciesStart = false
        }
      }
    }
    return MathNode.Chem(MathNode.row(items))
  }

  private val STATES = mapOf("(aq)" to "aq", "(s)" to "s", "(l)" to "l", "(g)" to "g")

  /** Text of a script after _ or ^: braced, or the characters up to a space. */
  private fun argument(text: String, start: Int): Pair<String, Int> {
    if (start < text.length && text[start] == '{') {
      val end = text.indexOf('}', start)
      if (end > start) return text.substring(start + 1, end) to end + 1
    }
    var j = start
    while (j < text.length && !text[j].isWhitespace() && text[j] != '^' && text[j] != '_') j++
    return text.substring(start, j) to j
  }

  /** A charge such as "2-": its number, then a sign. */
  private fun charge(text: String): MathNode {
    val sign = text.lastOrNull()?.takeIf { it == '+' || it == '-' }
    val digits = text.dropLastWhile { it == '+' || it == '-' }
    val signNode = sign?.let { MathNode.Op(if (it == '-') MathSymbols.MINUS else "+") }
    return MathNode.row(listOfNotNull(digits.takeIf { it.isNotEmpty() }?.let { MathNode.Num(it) }, signNode))
  }

  private fun attach(items: ArrayList<MathNode>, sub: MathNode? = null, sup: MathNode? = null) {
    val last = items.removeLastOrNull() ?: MathNode.EMPTY
    items.add(
      if (last is MathNode.Scripts && (sub == null || last.sub == null) && (sup == null || last.sup == null)) {
        MathNode.Scripts(last.base, sub ?: last.sub, sup ?: last.sup)
      } else {
        MathNode.Scripts(last, sub, sup)
      }
    )
  }

  /** The unit symbol a typed word names, such as "meters", or null. */
  fun unitForWord(word: String): String? = UNIT_WORDS[word.lowercase(Locale.ROOT)]
}
