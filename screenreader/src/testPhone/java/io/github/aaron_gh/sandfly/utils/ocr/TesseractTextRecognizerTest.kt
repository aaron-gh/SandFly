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

package io.github.aaron_gh.sandfly.utils.ocr

import android.content.ComponentName
import android.content.Context
import android.content.ServiceConnection
import android.graphics.Bitmap
import android.os.Handler
import android.os.Looper
import android.os.Message
import android.os.Messenger
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import io.github.aaron_gh.sandfly.utils.mlkit.MlKitHelper
import io.github.aaron_gh.sandfly.utils.mlkit.MlKitHelperService
import io.github.aaron_gh.sandfly.utils.mlkit.MlKitProtocol
import io.github.aaron_gh.sandfly.utils.mlkit.MlKitProtocolTest
import io.github.aaron_gh.sandfly.utils.ocr.LanguageTextRecognizer.Script
import com.google.mlkit.common.MlKitException
import java.util.Locale
import java.util.concurrent.Executor
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/** Text recognition with Tesseract, which phone builds have, for Cyrillic, Arabic and others. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class TesseractTextRecognizerTest {
  private val context: Context = RuntimeEnvironment.getApplication()
  private val main = Looper.getMainLooper()
  private val name = ComponentName(context, MlKitHelperService::class.java)

  private val requests = mutableListOf<Message>()
  /** Answers each request; by default with some text. */
  private var answer: (Message) -> Message = { textReply() }

  private val service =
    Messenger(
      Handler(main) { request ->
        val copy = Message.obtain(request)
        requests += copy
        val reply = answer(copy)
        reply.arg1 = copy.arg1
        copy.replyTo.send(reply)
        true
      }
    )

  private val connector =
    object : MlKitHelper.Connector {
      override fun bind(connection: ServiceConnection, executor: Executor): Boolean {
        executor.execute { connection.onServiceConnected(name, service.binder) }
        return true
      }

      override fun unbind(connection: ServiceConnection) {}
    }

  private val helper = MlKitHelper(context, main, connector)
  private val installed = mutableSetOf<String>()
  private val missing = mutableListOf<Locale>()
  /** The languages in Voices by language and of the enabled keyboards. */
  private var other = listOf<Locale>()
  /** The recognizer fixed in Text recognition script, or null for Automatic. */
  private var fixed: Script? = null

  private fun recognizer(vararg tags: String) =
    LanguageTextRecognizer(
      context,
      { tags.map(Locale::forLanguageTag) },
      { 0L },
      helper,
      { it in installed },
      { other },
      { fixed },
    )

  private fun textReply(): Message =
    Message.obtain(null, MlKitProtocol.MSG_RESULT).apply {
      data.putByteArray(MlKitProtocol.KEY_TEXT_DATA, MlKitProtocol.encodeText(MlKitProtocolTest.sample()))
    }

  private fun bitmap() = Bitmap.createBitmap(4, 4, Bitmap.Config.ARGB_8888)

  private fun idle() = shadowOf(main).idle()

  private fun asked() =
    requests.map {
      Triple(
        it.what,
        it.data.getString(MlKitProtocol.KEY_SCRIPT),
        it.data.getString(MlKitProtocol.KEY_TESSERACT_MODELS),
      )
    }

  @After
  fun tearDown() {
    LanguageTextRecognizer.setMissingModelListener(null)
    SharedPreferencesUtils.getSharedPreferences(context).edit().clear().commit()
  }

  @Test
  fun downloadedModel_readsCyrillicWithTesseractAndLatinLetters() {
    installed += setOf("rus", "eng")
    val recognizer = recognizer("ru-RU")

    val task = recognizer.process(bitmap(), 0)
    idle()

    assertEquals(Script.TESSERACT, recognizer.script())
    assertEquals(listOf(Triple(MlKitProtocol.MSG_RECOGNIZE_TEXT, "TESSERACT", "rus+eng")), asked())
    assertEquals(2, task.result.textBlocks.size)
  }

  @Test
  fun downloadedModel_readsArabicWithTesseractAndLatinLetters() {
    installed += setOf("ara", "eng")
    val recognizer = recognizer("ar-EG")

    recognizer.process(bitmap(), 0)
    idle()

    assertEquals(Script.TESSERACT, recognizer.script())
    assertEquals(listOf(Triple(MlKitProtocol.MSG_RECOGNIZE_TEXT, "TESSERACT", "ara+eng")), asked())
  }

  @Test
  fun firstTesseractLanguageInUseChoosesTheModel() {
    installed += setOf("heb", "ara")
    val recognizer = recognizer("en-US", "he-IL", "ar-EG")

    recognizer.process(bitmap(), 0)
    idle()

    assertEquals("heb", asked().single().third)
  }

  @Test
  fun firstCyrillicLanguageInUseChoosesTheModel() {
    installed += setOf("ukr", "rus")
    val recognizer = recognizer("en-US", "uk-UA", "ru-RU")

    recognizer.process(bitmap(), 0)
    idle()

    assertEquals("ukr", asked().single().third)
  }

  @Test
  fun missingModel_readsLatinAndIsReportedOnce() {
    LanguageTextRecognizer.setMissingModelListener { missing += it }
    val recognizer = recognizer("bg-BG")

    val first = recognizer.process(bitmap(), 0)
    recognizer.process(bitmap(), 0)
    idle()

    assertEquals(Script.LATIN, recognizer.script())
    assertEquals(
      listOf(
        Triple(MlKitProtocol.MSG_RECOGNIZE_TEXT, "LATIN", null),
        Triple(MlKitProtocol.MSG_RECOGNIZE_TEXT, "LATIN", null),
      ),
      asked(),
    )
    assertEquals(listOf(Locale.forLanguageTag("bg-BG")), missing)
    assertTrue(first.isSuccessful)
  }

  @Test
  fun missingArabicModel_readsLatinAndIsReported() {
    LanguageTextRecognizer.setMissingModelListener { missing += it }
    val recognizer = recognizer("en-US", "ar-SA")

    recognizer.process(bitmap(), 0)
    idle()

    assertEquals(listOf(Triple(MlKitProtocol.MSG_RECOGNIZE_TEXT, "LATIN", null)), asked())
    assertEquals(listOf(Locale.forLanguageTag("ar-SA")), missing)
  }

  @Test
  fun tesseractUnavailable_readsLatinWithoutAskingGooglePlayServices() {
    installed += "srp"
    answer = { request ->
      if (request.data.getString(MlKitProtocol.KEY_SCRIPT) == "TESSERACT") {
        Message.obtain(null, MlKitProtocol.MSG_ERROR).apply {
          arg2 = MlKitException.UNAVAILABLE
          data.putString(MlKitProtocol.KEY_ERROR, "Not loaded")
        }
      } else {
        textReply()
      }
    }
    val recognizer = recognizer("sr-RS")

    val task = recognizer.process(bitmap(), 0)
    idle()

    assertEquals(
      listOf(
        Triple(MlKitProtocol.MSG_RECOGNIZE_TEXT, "TESSERACT", "srp"),
        Triple(MlKitProtocol.MSG_RECOGNIZE_TEXT, "LATIN", null),
      ),
      asked(),
    )
    assertTrue(task.isSuccessful)
    assertEquals(Script.LATIN, recognizer.script())
  }

  @Test
  fun keyboardLanguageInDevanagari_readsWithTheDevanagariRecognizer() {
    other = listOf(Locale.forLanguageTag("ne-NP"))
    val recognizer = recognizer("en-GB")

    recognizer.process(bitmap(), 0)
    idle()

    assertEquals(Script.DEVANAGARI, recognizer.script())
    assertEquals(listOf(Triple(MlKitProtocol.MSG_RECOGNIZE_TEXT, "DEVANAGARI", null)), asked())
  }

  @Test
  fun otherLanguagesDoNotReplaceTheSpeechOrSystemLanguageScript() {
    installed += setOf("rus", "eng")
    other = listOf(Locale.forLanguageTag("hi-IN"))
    val recognizer = recognizer("ru-RU")

    recognizer.process(bitmap(), 0)
    idle()

    assertEquals(Script.TESSERACT, recognizer.script())
  }

  @Test
  fun otherLanguagesWithATesseractModel_keepLatinWithoutAMissingModelReport() {
    LanguageTextRecognizer.setMissingModelListener { missing += it }
    installed += setOf("ukr", "eng")
    other = listOf(Locale.forLanguageTag("uk-UA"), Locale.forLanguageTag("fr-FR"))
    val recognizer = recognizer("en-US")

    recognizer.process(bitmap(), 0)
    idle()

    assertEquals(listOf(Triple(MlKitProtocol.MSG_RECOGNIZE_TEXT, "LATIN", null)), asked())
    assertTrue(missing.isEmpty())
  }

  @Test
  fun fixedScript_replacesTheScriptOfTheLanguages() {
    fixed = Script.DEVANAGARI
    other = listOf(Locale.forLanguageTag("ja-JP"))
    val recognizer = recognizer("en-GB", "ko-KR")

    recognizer.process(bitmap(), 0)
    idle()

    assertEquals(listOf(Triple(MlKitProtocol.MSG_RECOGNIZE_TEXT, "DEVANAGARI", null)), asked())
  }

  @Test
  fun fixedLatin_replacesALanguageWrittenInDevanagari() {
    fixed = Script.LATIN
    val recognizer = recognizer("hi-IN")

    assertEquals(Script.LATIN, recognizer.script())
  }

  @Test
  fun fixedScript_keepsTesseractForALanguageWithADownloadedModel() {
    installed += setOf("rus", "eng")
    fixed = Script.DEVANAGARI
    val recognizer = recognizer("ru-RU")

    recognizer.process(bitmap(), 0)
    idle()

    assertEquals(listOf(Triple(MlKitProtocol.MSG_RECOGNIZE_TEXT, "TESSERACT", "rus+eng")), asked())
  }

  @Test
  fun fixedScript_readsWhileTheModelIsMissingAndTheModelIsReported() {
    LanguageTextRecognizer.setMissingModelListener { missing += it }
    fixed = Script.DEVANAGARI
    val recognizer = recognizer("bg-BG")

    recognizer.process(bitmap(), 0)
    idle()

    assertEquals(listOf(Triple(MlKitProtocol.MSG_RECOGNIZE_TEXT, "DEVANAGARI", null)), asked())
    assertEquals(listOf(Locale.forLanguageTag("bg-BG")), missing)
  }

  @Test
  fun fixedScript_readsWhenTesseractIsUnavailable() {
    installed += "srp"
    fixed = Script.KOREAN
    answer = { request ->
      if (request.data.getString(MlKitProtocol.KEY_SCRIPT) == "TESSERACT") {
        Message.obtain(null, MlKitProtocol.MSG_ERROR).apply {
          arg2 = MlKitException.UNAVAILABLE
          data.putString(MlKitProtocol.KEY_ERROR, "Not loaded")
        }
      } else {
        textReply()
      }
    }
    val recognizer = recognizer("sr-RS")

    val task = recognizer.process(bitmap(), 0)
    idle()

    assertEquals(
      listOf(
        Triple(MlKitProtocol.MSG_RECOGNIZE_TEXT, "TESSERACT", "srp"),
        Triple(MlKitProtocol.MSG_RECOGNIZE_TEXT, "KOREAN", null),
      ),
      asked(),
    )
    assertTrue(task.isSuccessful)
    assertEquals(Script.KOREAN, recognizer.script())
  }

  @Test
  fun setting_choosesTheFixedScript() {
    val prefs = SharedPreferencesUtils.getSharedPreferences(context)
    prefs.edit().putString(LanguageTextRecognizer.PREF_SCRIPT, "devanagari").commit()
    assertEquals(Script.DEVANAGARI, LanguageTextRecognizer.fixedScriptOf(context))
    prefs.edit().putString(LanguageTextRecognizer.PREF_SCRIPT, "automatic").commit()
    assertEquals(null, LanguageTextRecognizer.fixedScriptOf(context))
    prefs.edit().remove(LanguageTextRecognizer.PREF_SCRIPT).commit()
    assertEquals(null, LanguageTextRecognizer.fixedScriptOf(context))
  }

  @Test
  fun everySettingValueButAutomaticFixesARecognizer() {
    val values = context.resources.getStringArray(R.array.pref_text_recognition_script_values)
    assertEquals("automatic", values.first())
    for (value in values.drop(1)) {
      assertTrue(value, LanguageTextRecognizer.fixedScript(value) != null)
    }
  }
}
