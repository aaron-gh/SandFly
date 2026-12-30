// Checks words with Hunspell, for tools/filter_word_list.py: reads one word per line from
// standard input and writes 1 for a word the dictionary accepts and 0 for one it doesn't, one per
// line. Built from the Hunspell sources in hunspell/src/main/cpp/hunspell, the Hunspell of the
// SandFly keyboard, so that words are checked as SandFly checks them.
//
// Usage: hunspell_check AFF DIC < words > answers

#include <iostream>
#include <string>

#include "hunspell.hxx"

int main(int argc, char** argv) {
  if (argc != 3) {
    std::cerr << "Usage: hunspell_check AFF DIC" << std::endl;
    return 2;
  }
  Hunspell hunspell(argv[1], argv[2]);
  std::ios::sync_with_stdio(false);
  std::string word;
  while (std::getline(std::cin, word)) {
    std::cout << (!word.empty() && hunspell.spell(word) ? '1' : '0') << '\n';
  }
  return 0;
}
