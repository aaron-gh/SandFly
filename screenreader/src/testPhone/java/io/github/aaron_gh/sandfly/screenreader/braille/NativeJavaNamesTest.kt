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

package io.github.aaron_gh.sandfly.screenreader.braille

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Native code looks up Java classes and fields by name. A missing name throws NoSuchFieldError or
 * NoClassDefFoundError when the service connects, so the screen reader can't be turned on.
 */
class NativeJavaNamesTest {
  private val brlttyWrapper = "../braille/brltty/src/phone/jni/brlttywrapper"
  private val louisWrapper = "../braille/translate/src/phone/jni/liblouiswrapper"

  @Test
  fun brlttyCommandTable_namesBrailleInputEventFields() {
    val source = File("$brlttyWrapper/BrlttyWrapper.c").readText()
    val names = Regex("""\{"(CMD_[A-Z0-9_]+)",""").findAll(source).map { it.groupValues[1] }.toList()
    assertTrue("No command names found in BrlttyWrapper.c", names.size > 20)
    val event = load("io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent")
    val fields = event.fields.map { it.name }.toSet()
    assertEquals(emptyList<String>(), names.filterNot { it in fields })
  }

  @Test
  fun nativeClassNames_exist() {
    val sources =
      listOf(
          "$brlttyWrapper/BrlttyWrapper.c",
          "$brlttyWrapper/bluetooth_android.c",
          "$brlttyWrapper/hid_android.c",
          "$brlttyWrapper/usb_android.c",
          "$louisWrapper/louis_translation.cc",
        )
        .joinToString("\n") { File(it).readText() }
    val packages =
      Regex("""#define \w+_PACKAGE\s+"([\w/]+/)"""").findAll(sources).associate {
        it.value.substringAfter("#define ").substringBefore(' ') to it.groupValues[1]
      }
    val direct =
      Regex(""""(io/github/aaron_gh/sandfly/[\w/$]+)"""").findAll(sources).map { it.groupValues[1] }
    val prefixed =
      packages.flatMap { (macro, prefix) ->
        Regex("""\b$macro\s+"([\w$]+)"""").findAll(sources).map { prefix + it.groupValues[1] }.toList()
      }
    val classNames = (direct + prefixed).filterNot { it.endsWith("/") }.toSet()
    assertTrue("No class names found in native sources", classNames.size >= 4)
    val missing =
      classNames.filter {
        runCatching { load(it.replace('/', '.')) }.isFailure
      }
    assertEquals(emptyList<String>(), missing)
  }

  private fun load(name: String): Class<*> =
    Class.forName(name, /* initialize= */ false, javaClass.classLoader)
}
