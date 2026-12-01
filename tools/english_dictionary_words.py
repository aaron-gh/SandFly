#!/usr/bin/env python3
"""Marks the dictionary words of the English keyboard word lists.

The English lists (talkback/src/phone/assets/word_lists/en_us.txt, en_gb.txt)
are word counts of web pages, which include common misspellings such as
recieve, ranked above real words such as gestures. Auto-correct can't tell
them apart by count, so this marks each word that SCOWL (Spell Checker
Oriented Word Lists, Kevin Atkinson, http://wordlist.aspell.net) has, up to
size 70, with a third column "d". Auto-correct leaves marked words as typed.

It also adds the SCOWL words in lowercase that the list lacks and that are
forms of a listed word: the list word, or the list word without a final e or
y, plus at most three letters, such as swipes, swiped and swiping for swipe. Added words have the third column "a",
a count of a twentieth of that list word's, below the list's lowest, and
come after the list words.

Running it again replaces the marks and the added words.

Usage: python3 tools/english_dictionary_words.py [--cache DIR]
"""

import argparse
import glob
import os
import tarfile
import urllib.request

HERE = os.path.dirname(os.path.abspath(__file__))
LISTS = os.path.join(HERE, "..", "talkback", "src", "phone", "assets", "word_lists")
SCOWL_VERSION = "2020.12.07"
SCOWL_URL = (
    "https://downloads.sourceforge.net/project/wordlist/SCOWL/"
    f"{SCOWL_VERSION}/scowl-{SCOWL_VERSION}.tar.gz"
)
MAX_SIZE = 70
MAX_ADDED_LETTERS = 3

# List file: SCOWL spellings.
SPELLINGS = {
    "en_us.txt": ["english", "american", "american_variant_1"],
    "en_gb.txt": [
        "english",
        "british",
        "british_variant_1",
        "british_z",
        "british_z_variant_1",
    ],
}


def scowl_dir(cache):
    root = os.path.join(cache, f"scowl-{SCOWL_VERSION}")
    if not os.path.isdir(root):
        os.makedirs(cache, exist_ok=True)
        archive = os.path.join(cache, f"scowl-{SCOWL_VERSION}.tar.gz")
        if not os.path.exists(archive):
            print("downloading", SCOWL_URL)
            urllib.request.urlretrieve(SCOWL_URL, archive)
        with tarfile.open(archive) as tar:
            tar.extractall(cache, filter="data")
    return os.path.join(root, "final")


def scowl_words(final, spellings):
    words = set()
    for path in glob.glob(os.path.join(final, "*")):
        name, size = os.path.basename(path).rsplit(".", 1)
        spelling, _ = name.split("-", 1)
        if spelling not in spellings or int(size) > MAX_SIZE:
            continue
        with open(path, encoding="latin-1") as f:
            for line in f:
                word = line.strip()
                if word:
                    words.add(word)
    return words


def is_word(word):
    return word[0].isalpha() and all(c.isalpha() or c == "'" for c in word)


def mark(path, dictionary):
    lower_dictionary = {w.lower() for w in dictionary}
    rows = []
    with open(path, encoding="utf-8") as f:
        for line in f:
            parts = line.rstrip("\n").split("\t")
            if len(parts) < 2 or (len(parts) > 2 and "a" in parts[2]):
                continue
            rows.append((parts[0], int(parts[1])))
    listed = {w.lower(): c for w, c in rows}
    lowest = min(listed.values())

    added = {}
    for word in dictionary:
        if word != word.lower() or word in listed or not is_word(word):
            continue
        for end in range(len(word) - 1, max(len(word) - MAX_ADDED_LETTERS, 2) - 1, -1):
            # swipe-s, swip(e)-ing, happ(y)-ily
            bases = [listed.get(word[:end] + e) for e in ("", "e", "y")]
            base = max((b for b in bases if b is not None), default=None)
            if base is not None:
                added[word] = max(1, min(lowest - 1, base // 20))
                break

    marked = 0
    with open(path, "w", encoding="utf-8") as f:
        for word, count in rows:
            if word.lower() in lower_dictionary:
                f.write(f"{word}\t{count}\td\n")
                marked += 1
            else:
                f.write(f"{word}\t{count}\n")
        for word, count in sorted(added.items(), key=lambda e: (-e[1], e[0])):
            f.write(f"{word}\t{count}\ta\n")
    print(f"{os.path.basename(path)}: {marked} of {len(rows)} marked, {len(added)} added")


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--cache", default=os.path.join(HERE, ".cache"))
    args = parser.parse_args()
    final = scowl_dir(args.cache)
    for name, spellings in SPELLINGS.items():
        mark(os.path.join(LISTS, name), scowl_words(final, spellings))


if __name__ == "__main__":
    main()
