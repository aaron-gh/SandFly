/*
 * Copyright 2026 SandFly contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not
 * use this file except in compliance with the License. You may obtain a copy of
 * the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS, WITHOUT
 * WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the
 * License for the specific language governing permissions and limitations under
 * the License.
 */

package io.github.aaron_gh.sandfly.screenreader.dictation

import io.github.aaron_gh.sandfly.screenreader.translation.TranslationLanguages
import java.util.Locale

/**
 * The languages of Dictation languages, by the codes of [TranslationLanguages], and how they are
 * sent to the AI services of dictation.
 */
object DictationLanguages {
  /**
   * The codes that Gemini 3.5 Transcribe takes as language hints, the default first. Its Chinese is
   * Simplified only, so Chinese (Traditional) isn't here.
   */
  private val RAMBLER_CODES: Map<String, List<String>> =
    """
    af-ZA am-ET ar-EG hy-AM as-IN az-AZ be-BY bn-BD,bn-IN bs-BA bg-BG my-MM ca-ES ceb km-KH hr-HR
    cs-CZ da-DK nl-NL en-US,en-GB,en-IN et-EE fa-IR fil-PH fi-FI fr-FR gl-ES ka-GE de-DE el-GR gu-IN
    ha-NG he-IL hi-IN hu-HU is-IS id-ID it-IT ja-JP jv-ID kn-IN kk-KZ ko-KR ky-KG lv-LV ln-CD lt-LT
    mk-MK ms-MY ml-IN mt-MT mr-IN mn-MN ne-NP or-IN pl-PL pt-BR,pt-PT pa-Guru-IN ro-RO ru-RU sr-RS
    sd-Arab-IN sk-SK sl-SI es-419,es-ES,es-US sw-KE sv-SE tg-TJ te-IN th-TH tr-TR uk-UA uz-UZ vi-VN
    """
      .trim()
      .split(Regex("\\s+"))
      .map { it.split(',') }
      .associateBy { it.first().substringBefore('-') } +
      mapOf(
        "no" to listOf("nb-NO"),
        "yue" to listOf("yue-Hant-HK"),
        TranslationLanguages.CHINESE_SIMPLIFIED to listOf("cmn-Hans-CN"),
      )

  /**
   * The languages to choose from: those of translation, without those only Yandex Translate
   * translates, and Cantonese.
   */
  private val ALL: List<String> =
    TranslationLanguages.ALL.filter { it !in TranslationLanguages.YANDEX_ONLY } + "yue"

  /** The languages to choose from, by name in the device's language. */
  fun sorted(languages: Collection<String> = ALL): List<String> {
    val locale = Locale.getDefault()
    return languages.sortedBy { TranslationLanguages.name(it, locale).lowercase(locale) }
  }

  /** [codes] as stored, without any that aren't in the list. */
  fun known(codes: Set<String>): Set<String> = codes.filterTo(mutableSetOf()) { it in ALL }

  /**
   * The language hints for Gemini 3.5 Transcribe: a code for each of [languages], for the region of
   * one of the phone's languages, [phone], where there is a choice. Empty, so that the language is
   * detected, when one of them isn't supported: hints for the others would turn its speech into
   * theirs.
   */
  fun ramblerHints(languages: Set<String>, phone: List<Locale>): List<String> {
    val regions = phone.map { it.country }
    return languages.sorted().map { language ->
      val codes = RAMBLER_CODES[language] ?: return emptyList()
      codes.firstOrNull { it.substringAfterLast('-') in regions } ?: codes.first()
    }
  }

  /** Whether [languages], codes as stored, include [locale]'s language. */
  fun includes(languages: Set<String>, locale: Locale): Boolean =
    (TranslationLanguages.normalize(locale.toLanguageTag()) ?: locale.language) in languages

  /**
   * The languages, as tags of the downloaded language packs [installed], that Google's on-device
   * recognizer may switch among while it recognizes [primary]: [primary]'s first, then one for each
   * of [languages], in the region of [primary] or of one of the phone's languages, [phone], where
   * there is a choice. Empty, so that it doesn't switch, when [primary] has no language pack or
   * none of the other [languages] has one.
   */
  fun googleSwitchLanguages(
    languages: Set<String>,
    installed: List<String>,
    primary: Locale,
    phone: List<Locale>,
  ): List<String> {
    if (languages.isEmpty()) return emptyList()
    val regions = (listOf(primary.country) + phone.map { it.country }).filter { it.isNotEmpty() }
    val tagFor = { code: String ->
      val packs = installed.filter { TranslationLanguages.normalize(it) == code }
      regions.firstNotNullOfOrNull { region ->
        packs.firstOrNull { Locale.forLanguageTag(it).country == region }
      } ?: packs.firstOrNull()
    }
    val primaryCode = TranslationLanguages.normalize(primary.toLanguageTag()) ?: return emptyList()
    val primaryTag = tagFor(primaryCode) ?: return emptyList()
    val tags =
      (listOf(primaryTag) + languages.sorted().filter { it != primaryCode }.mapNotNull(tagFor))
        .distinct()
    return if (tags.size > 1) tags else emptyList()
  }

  /** What the prompt of AI correction says about [languages], or empty for none. */
  fun correctionNote(languages: Set<String>): String {
    if (languages.isEmpty()) return ""
    val names = languages.map { TranslationLanguages.name(it, Locale.ENGLISH) }.sorted()
    return "The speaker's languages: ${names.joinToString(", ")}. Write each language in its own " +
      "script, not transliterated into another."
  }
}
