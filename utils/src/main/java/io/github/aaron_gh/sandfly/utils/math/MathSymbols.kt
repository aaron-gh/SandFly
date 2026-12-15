/* Copyright 2026 SandFly contributors. Licensed under the Apache License, Version 2.0. */
package io.github.aaron_gh.sandfly.utils.math

/** Symbol tables shared by the math readers and writers. */
internal object MathSymbols {
  const val MINUS = "\u2212"
  const val FUNCTION_APPLICATION = "\u2061"
  const val INVISIBLE_TIMES = "\u2062"
  const val INVISIBLE_SEPARATOR = "\u2063"
  const val INVISIBLE_PLUS = "\u2064"
  const val PRIME = "\u2032"
  const val PARTIAL = "\u2202"

  /** Operators with no print form, which MathML puts between items. */
  val INVISIBLE = setOf(FUNCTION_APPLICATION, INVISIBLE_TIMES, INVISIBLE_SEPARATOR, INVISIBLE_PLUS)

  /** Greek letters by LaTeX command name, which is also the English letter name. */
  val GREEK =
    linkedMapOf(
      "alpha" to "\u03b1",
      "beta" to "\u03b2",
      "gamma" to "\u03b3",
      "delta" to "\u03b4",
      "epsilon" to "\u03b5",
      "varepsilon" to "\u03b5",
      "zeta" to "\u03b6",
      "eta" to "\u03b7",
      "theta" to "\u03b8",
      "vartheta" to "\u03d1",
      "iota" to "\u03b9",
      "kappa" to "\u03ba",
      "lambda" to "\u03bb",
      "mu" to "\u03bc",
      "nu" to "\u03bd",
      "xi" to "\u03be",
      "omicron" to "\u03bf",
      "pi" to "\u03c0",
      "varpi" to "\u03d6",
      "rho" to "\u03c1",
      "varrho" to "\u03f1",
      "sigma" to "\u03c3",
      "varsigma" to "\u03c2",
      "tau" to "\u03c4",
      "upsilon" to "\u03c5",
      "phi" to "\u03c6",
      "varphi" to "\u03c6",
      "chi" to "\u03c7",
      "psi" to "\u03c8",
      "omega" to "\u03c9",
      "Gamma" to "\u0393",
      "Delta" to "\u0394",
      "Theta" to "\u0398",
      "Lambda" to "\u039b",
      "Xi" to "\u039e",
      "Pi" to "\u03a0",
      "Sigma" to "\u03a3",
      "Upsilon" to "\u03a5",
      "Phi" to "\u03a6",
      "Psi" to "\u03a8",
      "Omega" to "\u03a9",
    )

  /** LaTeX command for each Greek letter, preferring the plain forms. */
  val GREEK_COMMAND: Map<String, String> =
    GREEK.entries.filter { !it.key.startsWith("var") }.associate { it.value to it.key }

  /** Lowercase Greek letters, in alphabet order. */
  const val GREEK_LOWER = "\u03b1\u03b2\u03b3\u03b4\u03b5\u03b6\u03b7\u03b8\u03b9\u03ba\u03bb\u03bc" +
    "\u03bd\u03be\u03bf\u03c0\u03c1\u03c3\u03c4\u03c5\u03c6\u03c7\u03c8\u03c9"

  /** LaTeX symbol commands and the characters they stand for. */
  val COMMAND_SYMBOLS =
    mapOf(
      "cdot" to "\u00b7",
      "times" to "\u00d7",
      "div" to "\u00f7",
      "pm" to "\u00b1",
      "mp" to "\u2213",
      "le" to "\u2264",
      "leq" to "\u2264",
      "leqslant" to "\u2264",
      "ge" to "\u2265",
      "geq" to "\u2265",
      "geqslant" to "\u2265",
      "ne" to "\u2260",
      "neq" to "\u2260",
      "lt" to "<",
      "gt" to ">",
      "approx" to "\u2248",
      "equiv" to "\u2261",
      "sim" to "\u223c",
      "simeq" to "\u2243",
      "cong" to "\u2245",
      "propto" to "\u221d",
      "ll" to "\u226a",
      "gg" to "\u226b",
      "infty" to "\u221e",
      "partial" to "\u2202",
      "nabla" to "\u2207",
      "in" to "\u2208",
      "notin" to "\u2209",
      "ni" to "\u220b",
      "subset" to "\u2282",
      "subseteq" to "\u2286",
      "supset" to "\u2283",
      "supseteq" to "\u2287",
      "cup" to "\u222a",
      "cap" to "\u2229",
      "setminus" to "\u2216",
      "emptyset" to "\u2205",
      "varnothing" to "\u2205",
      "forall" to "\u2200",
      "exists" to "\u2203",
      "nexists" to "\u2204",
      "neg" to "\u00ac",
      "lnot" to "\u00ac",
      "land" to "\u2227",
      "wedge" to "\u2227",
      "lor" to "\u2228",
      "vee" to "\u2228",
      "to" to "\u2192",
      "rightarrow" to "\u2192",
      "longrightarrow" to "\u2192",
      "leftarrow" to "\u2190",
      "gets" to "\u2190",
      "leftrightarrow" to "\u2194",
      "Rightarrow" to "\u21d2",
      "implies" to "\u21d2",
      "Longrightarrow" to "\u21d2",
      "Leftarrow" to "\u21d0",
      "Leftrightarrow" to "\u21d4",
      "iff" to "\u21d4",
      "mapsto" to "\u21a6",
      "uparrow" to "\u2191",
      "downarrow" to "\u2193",
      "ldots" to "\u2026",
      "dots" to "\u2026",
      "dotsc" to "\u2026",
      "dotsb" to "\u22ef",
      "cdots" to "\u22ef",
      "vdots" to "\u22ee",
      "ddots" to "\u22f1",
      "prime" to PRIME,
      "circ" to "\u2218",
      "degree" to "\u00b0",
      "angle" to "\u2220",
      "measuredangle" to "\u2221",
      "perp" to "\u22a5",
      "parallel" to "\u2225",
      "triangle" to "\u25b3",
      "langle" to "\u27e8",
      "rangle" to "\u27e9",
      "lfloor" to "\u230a",
      "rfloor" to "\u230b",
      "lceil" to "\u2308",
      "rceil" to "\u2309",
      "lvert" to "|",
      "rvert" to "|",
      "vert" to "|",
      "mid" to "\u2223",
      "lVert" to "\u2016",
      "rVert" to "\u2016",
      "Vert" to "\u2016",
      "ell" to "\u2113",
      "hbar" to "\u210f",
      "aleph" to "\u2135",
      "Re" to "\u211c",
      "Im" to "\u2111",
      "therefore" to "\u2234",
      "because" to "\u2235",
      "colon" to ":",
      "ast" to "\u2217",
      "star" to "\u22c6",
      "bullet" to "\u2219",
      "oplus" to "\u2295",
      "ominus" to "\u2296",
      "otimes" to "\u2297",
      "odot" to "\u2299",
      "sum" to "\u2211",
      "prod" to "\u220f",
      "coprod" to "\u2210",
      "int" to "\u222b",
      "iint" to "\u222c",
      "iiint" to "\u222d",
      "oint" to "\u222e",
      "bigcup" to "\u22c3",
      "bigcap" to "\u22c2",
      "bigoplus" to "\u2a01",
      "bigotimes" to "\u2a02",
      "square" to "\u25a1",
      "checkmark" to "\u2713",
      "dagger" to "\u2020",
      "top" to "\u22a4",
      "bot" to "\u22a5",
      "vdash" to "\u22a2",
      "models" to "\u22a8",
      "lbrace" to "{",
      "rbrace" to "}",
      "lbrack" to "[",
      "rbrack" to "]",
    )

  /** LaTeX command for each symbol character. */
  val SYMBOL_COMMAND: Map<String, String> =
    buildMap {
      for ((command, symbol) in COMMAND_SYMBOLS.entries.reversed()) put(symbol, command)
      // Preferred spellings where several commands give one symbol.
      put("\u2264", "le")
      put("\u2265", "ge")
      put("\u2260", "ne")
      put("\u2192", "to")
      put("\u21d2", "Rightarrow")
      put("\u21d4", "Leftrightarrow")
      put("\u2026", "ldots")
      put("\u00ac", "neg")
      put("\u2227", "land")
      put("\u2228", "lor")
      put("\u2205", "emptyset")
      put("\u22a5", "perp")
      put("\u2190", "leftarrow")
      // Written as themselves.
      remove("|")
      remove("<")
      remove(">")
      remove(":")
      remove("{")
      remove("}")
      remove("[")
      remove("]")
    }

  /** Large operators, which take limits below and above or as scripts. */
  val LARGE_OPERATORS =
    setOf(
      "\u2211",
      "\u220f",
      "\u2210",
      "\u222b",
      "\u222c",
      "\u222d",
      "\u222e",
      "\u22c3",
      "\u22c2",
      "\u2a01",
      "\u2a02",
    )

  /** Integral signs, whose limits are spoken as "from ... to". */
  val INTEGRALS = setOf("\u222b", "\u222c", "\u222d", "\u222e")

  /** Function names written upright, with a LaTeX command each. */
  val FUNCTIONS =
    setOf(
      "sin",
      "cos",
      "tan",
      "cot",
      "sec",
      "csc",
      "arcsin",
      "arccos",
      "arctan",
      "sinh",
      "cosh",
      "tanh",
      "coth",
      "log",
      "ln",
      "lg",
      "exp",
      "lim",
      "liminf",
      "limsup",
      "max",
      "min",
      "sup",
      "inf",
      "det",
      "dim",
      "ker",
      "deg",
      "gcd",
      "arg",
      "Pr",
      "hom",
    )

  /** Functions whose limits go below them, like large operators. */
  val LIMIT_FUNCTIONS = setOf("lim", "liminf", "limsup", "max", "min", "sup", "inf", "det", "gcd", "Pr")

  /** Relations: Nemeth braille and the reading of `=` put spaces around these. */
  val RELATIONS =
    setOf(
      "=",
      "\u2260",
      "<",
      ">",
      "\u2264",
      "\u2265",
      "\u2248",
      "\u2261",
      "\u223c",
      "\u2243",
      "\u2245",
      "\u221d",
      "\u226a",
      "\u226b",
      "\u2208",
      "\u2209",
      "\u2282",
      "\u2286",
      "\u2283",
      "\u2287",
      "\u2192",
      "\u2190",
      "\u2194",
      "\u21cc",
      "\u21d2",
      "\u21d0",
      "\u21d4",
      "\u21a6",
      "\u2223",
      "\u22a5",
      "\u2225",
      ":=",
    )

  /** Binary operators that typed math and LaTeX put spaces around. */
  val SPACED_OPERATORS =
    setOf("+", "-", MINUS, "\u00b1", "\u2213", "\u00d7", "\u00f7", "\u00b7", "\u222a", "\u2229")

  /** Unicode superscript characters and the characters they raise. */
  val SUPERSCRIPTS =
    mapOf(
      '\u2070' to '0',
      '\u00b9' to '1',
      '\u00b2' to '2',
      '\u00b3' to '3',
      '\u2074' to '4',
      '\u2075' to '5',
      '\u2076' to '6',
      '\u2077' to '7',
      '\u2078' to '8',
      '\u2079' to '9',
      '\u207a' to '+',
      '\u207b' to '-',
      '\u207c' to '=',
      '\u207d' to '(',
      '\u207e' to ')',
      '\u207f' to 'n',
      '\u2071' to 'i',
      '\u02e3' to 'x',
      '\u02b8' to 'y',
    )

  /** Unicode subscript characters and the characters they lower. */
  val SUBSCRIPTS =
    mapOf(
      '\u2080' to '0',
      '\u2081' to '1',
      '\u2082' to '2',
      '\u2083' to '3',
      '\u2084' to '4',
      '\u2085' to '5',
      '\u2086' to '6',
      '\u2087' to '7',
      '\u2088' to '8',
      '\u2089' to '9',
      '\u208a' to '+',
      '\u208b' to '-',
      '\u208c' to '=',
      '\u208d' to '(',
      '\u208e' to ')',
      '\u2090' to 'a',
      '\u2091' to 'e',
      '\u2093' to 'x',
      '\u1d62' to 'i',
      '\u2c7c' to 'j',
      '\u2099' to 'n',
      '\u2096' to 'k',
      '\u2098' to 'm',
      '\u209c' to 't',
    )

  val TO_SUPERSCRIPT: Map<Char, Char> = SUPERSCRIPTS.entries.associate { it.value to it.key }
  val TO_SUBSCRIPT: Map<Char, Char> = SUBSCRIPTS.entries.associate { it.value to it.key }

  /** Fraction characters and their numerator and denominator. */
  val VULGAR_FRACTIONS =
    mapOf(
      '\u00bd' to ("1" to "2"),
      '\u2153' to ("1" to "3"),
      '\u2154' to ("2" to "3"),
      '\u00bc' to ("1" to "4"),
      '\u00be' to ("3" to "4"),
      '\u2155' to ("1" to "5"),
      '\u2156' to ("2" to "5"),
      '\u2157' to ("3" to "5"),
      '\u2158' to ("4" to "5"),
      '\u2159' to ("1" to "6"),
      '\u215a' to ("5" to "6"),
      '\u215b' to ("1" to "8"),
      '\u215c' to ("3" to "8"),
      '\u215d' to ("5" to "8"),
      '\u215e' to ("7" to "8"),
    )

  /** Letters of double-struck sets, by Latin letter. */
  val DOUBLE_STRUCK =
    mapOf(
      'R' to "\u211d",
      'N' to "\u2115",
      'Z' to "\u2124",
      'Q' to "\u211a",
      'C' to "\u2102",
      'P' to "\u2119",
      'H' to "\u210d",
    )

  /** Accents over a base, by the character MathML and LaTeX writers use. */
  const val BAR = "\u00af"
  const val HAT = "^"
  const val VECTOR = "\u2192"
  const val DOT = "\u02d9"
  const val DOUBLE_DOT = "\u00a8"
  const val TILDE = "~"
  const val UNDERLINE = "_"

  /** Accent characters with other spellings, mapped to the ones above. */
  val ACCENT_ALIASES =
    mapOf(
      "\u203e" to BAR,
      "\u0304" to BAR,
      "\u0305" to BAR,
      "\u2015" to BAR,
      "\u2014" to BAR,
      "-" to BAR,
      MINUS to BAR,
      "\u02c6" to HAT,
      "\u0302" to HAT,
      "\u20d7" to VECTOR,
      "\u27f6" to VECTOR,
      "\u0307" to DOT,
      "." to DOT,
      "\u0308" to DOUBLE_DOT,
      "\u02dc" to TILDE,
      "\u0303" to TILDE,
      "\u223c" to TILDE,
      "\u0332" to UNDERLINE,
    )

  fun accent(text: String): String = ACCENT_ALIASES[text] ?: text
}
