#!/usr/bin/env python3
"""Makes a test set for the SandFly keyboard's auto-correct.

From sentences that the context model wasn't built from (a Leipzig sentence
file, a number, a tab and a sentence per line), it picks --sentences of 4 to 25
words and puts a typing mistake in about --rate of the words of 3 letters or
more: a neighbouring key on QWERTY (45%), a letter left out (20%), a letter
added, a neighbour or the same one again (15%), two letters swapped (15%) or an
apostrophe left out (5%).

Each line of the output is the sentence's words, then a tab and the words as
typed. Mistakes go only in lowercase letters. WordCorrectionEval reads it.

Usage: python3 tools/word_eval.py SENTENCES OUT [--sentences 5000] [--rate 0.15]
"""

import argparse
import random
import re
import unicodedata

WORD = re.compile(r"[^\W\d_]+(?:'[^\W\d_]+)*")
ROWS = ["qwertyuiop", "asdfghjkl", "zxcvbnm"]


def neighbours():
    position = {}
    for r, row in enumerate(ROWS):
        for c, key in enumerate(row):
            position[key] = (r, c + 0.5 * r)
    result = {}
    for key, (r, c) in position.items():
        result[key] = [
            other
            for other, (r2, c2) in position.items()
            if other != key and abs(r - r2) <= 1 and abs(c - c2) <= 1.0
        ]
    return result


NEIGHBOURS = neighbours()


def typo(word, rng):
    letters = [i for i, ch in enumerate(word) if ch in NEIGHBOURS]
    if not letters:
        return word
    kind = rng.random()
    if "'" in word and kind < 0.05:
        return word.replace("'", "", 1)
    i = rng.choice(letters)
    if kind < 0.5:
        return word[:i] + rng.choice(NEIGHBOURS[word[i]]) + word[i + 1 :]
    if kind < 0.7 and len(word) > 3:
        return word[:i] + word[i + 1 :]
    if kind < 0.85:
        added = word[i] if rng.random() < 0.5 else rng.choice(NEIGHBOURS[word[i]])
        return word[: i + 1] + added + word[i + 1 :]
    if i + 1 < len(word) and word[i + 1] != word[i]:
        return word[:i] + word[i + 1] + word[i] + word[i + 2 :]
    return word[:i] + rng.choice(NEIGHBOURS[word[i]]) + word[i + 1 :]


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("sentences")
    parser.add_argument("out")
    parser.add_argument("--sentences", dest="count", type=int, default=5000)
    parser.add_argument("--rate", type=float, default=0.15)
    parser.add_argument("--seed", type=int, default=1)
    args = parser.parse_args()
    rng = random.Random(args.seed)
    with open(args.sentences, encoding="utf-8", errors="replace") as f:
        lines = f.readlines()
    rng.shuffle(lines)
    written = 0
    with open(args.out, "w", encoding="utf-8") as out:
        for line in lines:
            text = line.split("\t", 1)[-1]
            text = unicodedata.normalize("NFC", text).replace("’", "'")
            words = WORD.findall(text)
            if not 4 <= len(words) <= 25 or not all(w.isascii() for w in words):
                continue
            typed = [
                typo(w, rng) if len(w) >= 3 and rng.random() < args.rate else w for w in words
            ]
            out.write(" ".join(words) + "\t" + " ".join(typed) + "\n")
            written += 1
            if written >= args.count:
                break


if __name__ == "__main__":
    main()
