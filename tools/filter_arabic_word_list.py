#!/usr/bin/env python3
"""Filters the SandFly keyboard's Arabic word list with the Arabic Hunspell dictionary.

The list (screenreader/src/phone/assets/word_lists/ar.txt, lines of a word, a
tab and its count) comes from FrequencyWords, counts of OpenSubtitles, which
has many words misspelled the way subtitles are often typed: without hamza
(انا for أنا), with ى for final ي (فى for في), with ه for final ة (السياره),
or with hamza on a hamzat wasl (إسم for اسم). Words in the list are suggested,
and auto-correct leaves the more common ones as typed.

A word is kept when Hunspell accepts it, with its affixes. A word Hunspell
doesn't accept is left out only when another form of its letters is a word of
the list that Hunspell accepts and that the list counts at least as often:
another alef (ا أ إ آ), ى for ي or ي for ى, ة for a final ه or ه for a final ة,
or يء for a final ئ or ىء (شئ for شيء). Auto-correct then corrects it to that
word, as the keyboard tries these letters in place of each other. A word more
common than all of its right forms is mostly a name (إيما, not أيما) and kept.

Other words Hunspell doesn't know are kept, so that auto-correct doesn't change
them: names, words of spoken Arabic, borrowed words, and two words written
together (لايمكن, مازلت), which auto-correct can't split. Words in KEEP, spoken
Arabic written as it is usually typed, are always kept.

The dictionary is the one the SandFly keyboard downloads for Arabic, Ayaspell
from LibreOffice's dictionaries (ar/ar.aff and ar/ar.dic at
79195b017e6d70151337856c59e7d13d311d6630), at
https://data.sandfly.dev/dictionaries/1/ar/index.aff and index.dic, under the
GPL 2.0, LGPL 2.1 or MPL 1.1. Only whether it accepts a word is used; none of
its words are added to the list.

Words are checked with tools/hunspell_check.cpp, built here with the Hunspell
sources of the keyboard (hunspell/src/main/cpp/hunspell), which needs a C++
compiler (c++).

The list made from a list changes its SHA-256, so the Arabic context model
must be made again for it with tools/context_model.py.

Usage: python3 tools/filter_arabic_word_list.py LIST AFF DIC OUT [--removed FILE]
"""

import argparse
import itertools
import os
import subprocess
import sys
import tempfile

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
HUNSPELL = os.path.join(ROOT, "hunspell", "src", "main", "cpp", "hunspell")
SOURCES = [
    "affentry.cxx",
    "affixmgr.cxx",
    "csutil.cxx",
    "filemgr.cxx",
    "hashmgr.cxx",
    "hunspell.cxx",
    "hunspelltrace.cxx",
    "hunzip.cxx",
    "phonet.cxx",
    "replist.cxx",
    "suggestmgr.cxx",
]

# Letters written in place of each other, anywhere in a word.
FORMS = {
    "ا": "أإآ",
    "أ": "اإآ",
    "إ": "اأآ",
    "آ": "اأإ",
    "ي": "ى",
    "ى": "ي",
}

# Letters written in place of each other at the end of a word.
FINAL_FORMS = {"ه": "ة", "ة": "ه"}

# Endings written in place of يء.
HAMZA_ENDINGS = ("ئ", "ىء")

# The most forms of one word tried with letters changed in more than one place.
MAX_FORMS = 256

# Spoken Arabic as it is usually typed, kept though a more common form of it is
# a word of the dictionary: ايه (Egyptian what, not أية), باي (bye, not بأي),
# ابي (Gulf Arabic I want, not أبي).
KEEP = {"ايه", "باي", "ابي"}


def build_checker(directory):
    """Builds tools/hunspell_check.cpp into [directory] and returns its path."""
    out = os.path.join(directory, "hunspell_check")
    subprocess.run(
        ["c++", "-std=c++17", "-O2", "-w", "-DHUNSPELL_STATIC", "-I" + HUNSPELL, "-o", out,
         os.path.join(ROOT, "tools", "hunspell_check.cpp")]
        + [os.path.join(HUNSPELL, source) for source in SOURCES],
        check=True,
    )
    return out


def check(checker, aff, dic, words):
    """The words of [words] that the dictionary accepts."""
    words = sorted(set(w for w in words if w and "\n" not in w))
    result = subprocess.run(
        [checker, aff, dic],
        input="".join(w + "\n" for w in words).encode("utf-8"),
        stdout=subprocess.PIPE,
        check=True,
    )
    answers = result.stdout.decode("ascii").split("\n")
    if len(answers) < len(words):
        sys.exit("hunspell_check gave %d answers for %d words" % (len(answers), len(words)))
    return {w for w, a in zip(words, answers) if a == "1"}


def letter_forms(word):
    """The other forms of [word] with its letter forms changed."""
    choices = []
    for i, c in enumerate(word):
        alternatives = FORMS.get(c, "")
        if i == len(word) - 1:
            alternatives += FINAL_FORMS.get(c, "")
        choices.append(c + alternatives)
    forms = set()
    count = 1
    for options in choices:
        count *= len(options)
    if count <= MAX_FORMS:
        forms.update("".join(p) for p in itertools.product(*choices))
    else:
        # Too many places: one letter changed at a time.
        for i, options in enumerate(choices):
            for c in options[1:]:
                forms.add(word[:i] + c + word[i + 1:])
    for ending in HAMZA_ENDINGS:
        if word.endswith(ending):
            forms.add(word[: -len(ending)] + "يء")
    forms.discard(word)
    return forms


def main():
    parser = argparse.ArgumentParser(description=__doc__.split("\n")[0])
    parser.add_argument("list")
    parser.add_argument("aff")
    parser.add_argument("dic")
    parser.add_argument("out")
    parser.add_argument("--removed", help="write the words left out, each with its right forms, to this file")
    args = parser.parse_args()

    with open(args.list, encoding="utf-8") as f:
        lines = [line.rstrip("\n") for line in f if line.strip()]
    words = [line.split("\t")[0] for line in lines]
    counts = {}
    for word, line in zip(words, lines):
        fields = line.split("\t")
        counts.setdefault(word, int(fields[1]) if len(fields) > 1 and fields[1].isdigit() else 0)

    with tempfile.TemporaryDirectory() as directory:
        checker = build_checker(directory)
        accepted = check(checker, args.aff, args.dic, words)
        listed = set(words)
        rejected = [w for w in words if w not in accepted and w not in KEEP]
        forms = {w: letter_forms(w) for w in rejected}
        candidates = set(itertools.chain.from_iterable(forms.values()))
        accepted_forms = check(checker, args.aff, args.dic, candidates)

    removed = {}
    for w in rejected:
        right = sorted(f for f in forms[w] & accepted_forms & listed if counts[f] >= counts[w])
        if right:
            removed[w] = " ".join(right)

    with open(args.out, "w", encoding="utf-8") as f:
        for word, line in zip(words, lines):
            if word not in removed:
                f.write(line + "\n")
    if args.removed:
        with open(args.removed, "w", encoding="utf-8") as f:
            for word, line in zip(words, lines):
                if word in removed:
                    f.write("%s\t%s\n" % (line, removed[word]))

    print("Words: %d" % len(words))
    print("Accepted by Hunspell: %d" % len(set(words) & accepted))
    print("Not accepted, kept: %d" % (len(words) - len(set(words) & accepted) - len(removed)))
    print("Removed: %d" % len(removed))
    print("Kept: %d" % (len(words) - len(removed)))


if __name__ == "__main__":
    main()
