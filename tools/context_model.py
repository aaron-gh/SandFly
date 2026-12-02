#!/usr/bin/env python3
"""Builds a context model for the SandFly keyboard's auto-correct and word suggestions.

A context model gives the probability of a word after the word before it (a
bigram model with backoff to single words). Its words are those of a keyboard
word list (screenreader/src/phone/assets/word_lists/<language>.txt), by line
number, so that SandFly finds them in the list it has read; the file holds the
list's SHA-256 to make sure they match.

The counts come from sentence files of the Leipzig Corpora Collection
(https://wortschatz.uni-leipzig.de, CC BY 4.0): lines of a number, a tab and a
sentence. Pairs seen fewer than --min-count times, or whose probability is
within --min-gain of the backoff, are left out.

File format, little-endian:
  int32 magic 0x4D434653 ("SFCM"), int32 version 1
  int32 V, the number of lines of the word list; id V stands for the start of
        a sentence
  int32 N, the number of pairs
  32 bytes: SHA-256 of the word list file
  V bytes: q of each word's own probability
  (V + 2) int32: the first pair of each previous word 0..V, and N at the end
  N * 3 bytes: the next word of each pair, sorted within its previous word
  N bytes: q of the next word's probability after the previous word
where q = round(-log10(p) * 16), 0 to 255.

Usage: python3 tools/context_model.py LIST OUT SENTENCES... [--min-count 2]
"""

import argparse
import array
import collections
import hashlib
import math
import re
import struct
import sys
import unicodedata

MAGIC = 0x4D434653
VERSION = 1
SCALE = 16
BACKOFF = 0.4

WORD = re.compile(r"[^\W\d_]+(?:'[^\W\d_]+)*")
SENTENCE_END = re.compile(r"[.!?]+")


def quantize(p):
    return max(0, min(255, round(-math.log10(p) * SCALE)))


def read_list(path):
    """The word list's ids: lowercase word to line number, first line kept."""
    ids = {}
    with open(path, encoding="utf-8") as f:
        lines = f.read().split("\n")
    if lines and lines[-1] == "":
        lines.pop()
    for i, line in enumerate(lines):
        word = line.split("\t", 1)[0].strip().lower()
        if word and word not in ids:
            ids[word] = i
    return ids, len(lines)


def tokens(sentence):
    text = unicodedata.normalize("NFC", sentence).replace("’", "'").lower()
    return WORD.findall(text)


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("list")
    parser.add_argument("out")
    parser.add_argument("sentences", nargs="+")
    parser.add_argument("--min-count", type=int, default=2)
    parser.add_argument("--min-gain", type=float, default=0.05)
    args = parser.parse_args()

    ids, v = read_list(args.list)
    start = v
    unigrams = collections.Counter()
    pairs = collections.Counter()
    sentences = 0
    for path in args.sentences:
        with open(path, encoding="utf-8", errors="replace") as f:
            for line in f:
                tab = line.find("\t")
                text = line[tab + 1 :] if tab >= 0 else line
                sentences += 1
                previous = start
                for token in tokens(text):
                    word = ids.get(token)
                    if word is None:
                        # An unknown word breaks the context.
                        previous = None
                        continue
                    unigrams[word] += 1
                    if previous is not None:
                        pairs[previous * (v + 1) + word] += 1
                    previous = word
                if sentences % 500000 == 0:
                    print(f"{sentences} sentences, {len(pairs)} pairs", file=sys.stderr)

    total = sum(unigrams.values())
    # Words never seen get half a count.
    unigram_p = [(unigrams.get(i, 0.5)) / total for i in range(v)]
    previous_totals = collections.Counter()
    for key, count in pairs.items():
        previous_totals[key // (v + 1)] += count

    kept = []
    for key, count in pairs.items():
        if count < args.min_count:
            continue
        previous, word = divmod(key, v + 1)
        p = count / previous_totals[previous]
        if math.log10(p / (BACKOFF * unigram_p[word])) < args.min_gain:
            continue
        kept.append((previous, word, quantize(p)))
    kept.sort()

    offsets = array.array("i", [0] * (v + 2))
    for previous, _, _ in kept:
        offsets[previous + 1] += 1
    for i in range(1, v + 2):
        offsets[i] += offsets[i - 1]

    with open(args.list, "rb") as f:
        digest = hashlib.sha256(f.read()).digest()
    with open(args.out, "wb") as out:
        out.write(struct.pack("<iiii", MAGIC, VERSION, v, len(kept)))
        out.write(digest)
        out.write(bytes(quantize(p) for p in unigram_p))
        out.write(struct.pack(f"<{v + 2}i", *offsets))
        nexts = bytearray(len(kept) * 3)
        for i, (_, word, _) in enumerate(kept):
            nexts[i * 3 : i * 3 + 3] = word.to_bytes(3, "little")
        out.write(nexts)
        out.write(bytes(q for _, _, q in kept))
    print(
        f"{sentences} sentences, {total} words, {len(pairs)} pairs, {len(kept)} kept",
        file=sys.stderr,
    )


if __name__ == "__main__":
    main()
