#!/usr/bin/env python3
"""Writes en-GB-g2-back-words.cti, back-translation rules for the words of the
English word list that UK English grade 2 braille (en_GB.tbl) otherwise
back-translates wrongly.

en-GB-g2.ctb back-translates its short forms, such as ab (about) and fr
(friend), only as whole words, so that the same letters in other words stay
letters. This file adds the words that contain a short form, such as frs
(friends) and qkly (quickly), and the words that the table's rules don't read
back, such as x's (it's), each with its braille from the table. When words have
the same braille, only the most frequent one is added.

Needs the liblouis Python module. Run from the repository root after changing
the table or the word list: python3 tools/en_gb_back_words.py
"""

import os
import re

TABLES = "braille/translate/src/phone/tables"
WORDS = "screenreader/src/phone/assets/word_lists/en_gb.txt"
OUT = os.path.join(TABLES, "en-GB-g2-back-words.cti")
HEADER = """\
# SandFly: back-translation of the words that en-GB-g2.ctb otherwise
# back-translates wrongly. Written by tools/en_gb_back_words.py; do not edit.
"""
WORD = re.compile(r"[a-z]+(?:'[a-z]+)?")


def main():
    # The table includes this file, so it is emptied before the table is compiled.
    with open(OUT, "w", encoding="utf-8") as f:
        f.write(HEADER)
    os.environ["LOUIS_TABLEPATH"] = os.path.abspath(TABLES)
    import louis

    table = ["en_GB.tbl"]
    words = []
    seen = set()
    with open(WORDS, encoding="utf-8") as f:
        for line in f:
            word = line.split("\t", 1)[0].strip()
            if WORD.fullmatch(word) and word not in seen:
                seen.add(word)
                words.append(word)

    # The word list is in order of frequency, so the first word with given braille is kept.
    rules = []
    taken = set()
    for word in words:
        dots = louis.translateString(table, word, mode=louis.dotsIO)
        if dots in taken:
            continue
        taken.add(dots)
        back = louis.backTranslateString(table, dots, mode=louis.dotsIO)
        if back.lower() != word:
            rules.append("nofor word %s %s\n" % (word, cells(dots)))

    with open(OUT, "w", encoding="utf-8") as f:
        f.write(HEADER)
        f.writelines(sorted(rules))
    print("%d words" % len(rules))


def cells(dots):
    """Dot numbers, such as 124-1235-234, of liblouis dotsIO output."""
    return "-".join(
        "".join(str(d + 1) for d in range(8) if (ord(c) - 0x8000) >> d & 1) for c in dots
    )


if __name__ == "__main__":
    main()
