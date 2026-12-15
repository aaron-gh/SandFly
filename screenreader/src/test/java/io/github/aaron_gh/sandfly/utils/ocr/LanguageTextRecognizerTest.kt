package io.github.aaron_gh.sandfly.utils.ocr

import io.github.aaron_gh.sandfly.utils.ocr.LanguageTextRecognizer.Script
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LanguageTextRecognizerTest {

  private fun scriptFor(vararg tags: String): Script =
    LanguageTextRecognizer.scriptFor(tags.map(Locale::forLanguageTag))

  @Test
  fun chineseLanguagesUseTheChineseRecognizer() {
    assertEquals(Script.CHINESE, scriptFor("zh-CN"))
    assertEquals(Script.CHINESE, scriptFor("zh-Hant-TW"))
    assertEquals(Script.CHINESE, scriptFor("yue-HK"))
  }

  @Test
  fun otherScriptsUseTheirRecognizers() {
    assertEquals(Script.JAPANESE, scriptFor("ja-JP"))
    assertEquals(Script.KOREAN, scriptFor("ko-KR"))
    assertEquals(Script.DEVANAGARI, scriptFor("hi-IN"))
    assertEquals(Script.DEVANAGARI, scriptFor("mr-IN"))
    assertEquals(Script.DEVANAGARI, scriptFor("ne-NP"))
  }

  @Test
  fun otherLanguagesChooseOnlyAnMlKitRecognizer() {
    fun mlKitScriptFor(vararg tags: String) =
      LanguageTextRecognizer.mlKitScriptFor(tags.map(Locale::forLanguageTag))
    assertEquals(Script.DEVANAGARI, mlKitScriptFor("en-US", "ne-NP"))
    assertEquals(Script.DEVANAGARI, mlKitScriptFor("ru-RU", "hi"))
    assertEquals(Script.JAPANESE, mlKitScriptFor("ja-JP", "hi-IN"))
    assertEquals(null, mlKitScriptFor("en-US", "uk-UA", "ar"))
    assertEquals(null, mlKitScriptFor())
  }

  @Test
  fun latinLettersAndScriptsWithoutARecognizerUseLatin() {
    assertEquals(Script.LATIN, scriptFor("en-US"))
    assertEquals(Script.LATIN, scriptFor("de-DE", "fr-FR"))
    // Central Kurdish and Kashmiri have no Tesseract model.
    assertEquals(Script.LATIN, scriptFor("ckb-IQ"))
    assertEquals(Script.LATIN, scriptFor("ks"))
    assertEquals(Script.LATIN, scriptFor())
  }

  @Test
  fun languagesWithATesseractModelUseTesseract() {
    for (tag in
      listOf(
        "ru-RU", "uk-UA", "sr-RS", "uz-Cyrl-UZ", "ar-EG", "fa-IR", "ur-PK", "he-IL", "iw", "yi",
        "th-TH", "el-GR", "ka-GE", "hy-AM", "bn-BD", "ta-IN", "te", "am-ET", "my", "km",
      )) {
      assertEquals(tag, Script.TESSERACT, scriptFor(tag))
    }
    assertEquals(Script.TESSERACT, scriptFor("en-US", "bg-BG"))
    assertEquals(Script.TESSERACT, scriptFor("en-US", "ar-SA"))
  }

  @Test
  fun languagesInLatinLettersUseLatin() {
    assertEquals(Script.LATIN, scriptFor("sr-Latn-RS"))
    assertEquals(Script.LATIN, scriptFor("uz-UZ"))
    assertEquals(Script.LATIN, scriptFor("az-AZ"))
    assertEquals(Script.LATIN, scriptFor("mn-Mong-CN"))
    assertEquals(Script.LATIN, scriptFor("ar-Latn"))
  }

  @Test
  fun eachLanguageHasItsTesseractModel() {
    fun model(tag: String) = TesseractOcr.modelFor(Locale.forLanguageTag(tag))
    assertEquals("rus", model("ru-RU"))
    assertEquals("ukr", model("uk"))
    assertEquals("srp", model("sr-Cyrl-RS"))
    assertEquals("uzb_cyrl", model("uz-Cyrl"))
    // Other languages in Cyrillic have the Russian one.
    assertEquals(TesseractOcr.CYRILLIC_MODEL, model("ba-RU"))
    assertEquals(TesseractOcr.CYRILLIC_MODEL, model("kv-Cyrl"))
    assertEquals("ara", model("ar"))
    assertEquals("ara", model("ar-EG"))
    assertEquals("ara", model("ar-Arab-SA"))
    assertEquals("fas", model("fa-IR"))
    assertEquals("urd", model("ur"))
    assertEquals("heb", model("he-IL"))
    assertEquals("heb", model("iw-IL"))
    assertEquals("yid", model("yi"))
    assertEquals("tha", model("th-TH"))
    assertEquals("ell", model("el-GR"))
    assertEquals("kat", model("ka"))
    assertEquals("hye", model("hy"))
    assertEquals("ben", model("bn-IN"))
    assertEquals("pan", model("pa-Guru-IN"))
    assertEquals(null, model("sr-Latn"))
    assertEquals(null, model("uz"))
    assertEquals(null, model("pa-Arab"))
    assertEquals(null, model("sd-Deva"))
    assertEquals(null, model("en-US"))
    assertEquals(null, model("hi-IN"))
    assertEquals(null, model("zh-CN"))
  }

  @Test
  fun latinLettersAreReadWithTheModelWhenDownloaded() {
    assertEquals("rus+eng", TesseractOcr.languages("rus", latinInstalled = true))
    assertEquals("ara+eng", TesseractOcr.languages("ara", latinInstalled = true))
    assertEquals("rus", TesseractOcr.languages("rus", latinInstalled = false))
    assertEquals("ru", TesseractOcr.languageOf("rus"))
    assertEquals("ar", TesseractOcr.languageOf("ara"))
    assertEquals("he", TesseractOcr.languageOf("heb"))
    assertEquals("und", TesseractOcr.languageOf("xyz"))
  }

  @Test
  fun onlyDownloadedModelsAreLoaded() {
    assertTrue(TesseractOcr.isValidLanguages("rus+eng"))
    assertTrue(TesseractOcr.isValidLanguages("ukr"))
    assertTrue(TesseractOcr.isValidLanguages("ara+eng"))
    assertTrue(TesseractOcr.isValidLanguages("tha"))
    assertFalse(TesseractOcr.isValidLanguages("rus+ukr+eng"))
    assertFalse(TesseractOcr.isValidLanguages("hin+eng"))
    assertFalse(TesseractOcr.isValidLanguages("../../files/x"))
    assertFalse(TesseractOcr.isValidLanguages(""))
  }

  @Test
  fun aScriptSubtagWinsOverTheLanguage() {
    assertEquals(Script.LATIN, scriptFor("zh-Latn"))
    assertEquals(Script.DEVANAGARI, scriptFor("sd-Deva-IN"))
  }

  @Test
  fun theFirstLanguageInAnotherScriptIsUsed() {
    // The speech language is English and the phone's languages are English, then Chinese.
    assertEquals(Script.CHINESE, scriptFor("en-US", "en-US", "zh-CN"))
    assertEquals(Script.JAPANESE, scriptFor("ja-JP", "zh-CN"))
    assertEquals(Script.KOREAN, scriptFor("fr-FR", "ko-KR", "hi-IN"))
    assertEquals(Script.DEVANAGARI, scriptFor("hi-IN", "ar-EG"))
  }

  @Test
  fun wordsOfChineseAndJapaneseAreJoinedWithoutSpaces() {
    assertEquals("你好世界", OcrController.removeSpacesBetweenIdeographs("你好 世界"))
    assertEquals("你好，世界。", OcrController.removeSpacesBetweenIdeographs("你好 ， 世界 。"))
    assertEquals("ひらがなとカタカナ", OcrController.removeSpacesBetweenIdeographs("ひらがな と カタカナ"))
  }

  @Test
  fun spacesNextToOtherLettersStay() {
    assertEquals("Hello world", OcrController.removeSpacesBetweenIdeographs("Hello world"))
    assertEquals("你好 Android 世界", OcrController.removeSpacesBetweenIdeographs("你好 Android 世界"))
    assertEquals("안녕 하세요", OcrController.removeSpacesBetweenIdeographs("안녕 하세요"))
    assertEquals("12 34", OcrController.removeSpacesBetweenIdeographs("12 34"))
  }

  @Test
  fun settingValuesChooseTheirRecognizers() {
    assertEquals(Script.LATIN, LanguageTextRecognizer.fixedScript("latin"))
    assertEquals(Script.DEVANAGARI, LanguageTextRecognizer.fixedScript("devanagari"))
    assertEquals(Script.CHINESE, LanguageTextRecognizer.fixedScript("chinese"))
    assertEquals(Script.JAPANESE, LanguageTextRecognizer.fixedScript("japanese"))
    assertEquals(Script.KOREAN, LanguageTextRecognizer.fixedScript("korean"))
    assertEquals(null, LanguageTextRecognizer.fixedScript("automatic"))
    assertEquals(null, LanguageTextRecognizer.fixedScript(null))
    assertEquals(null, LanguageTextRecognizer.fixedScript("tesseract"))
  }
}
