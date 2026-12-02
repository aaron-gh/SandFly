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

package com.google.android.accessibility.talkback.scripting

import android.content.Context
import android.util.Base64
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ScriptSyncTest {
  private val context: Context = RuntimeEnvironment.getApplication()
  private val store = ScriptStore.get(context)

  private fun source(id: String, version: String = "1.0"): String =
    """
    local manifest = {
      id = '$id',
      name = 'Sync test',
      version = '$version',
      author = 'Me',
      minApiVersion = 1,
      testedApiVersion = 1,
      permissions = { 'speech' },
      settings = { { key = 'sayApp', type = 'switch', title = 'Say app', default = true } },
    }
    sf.log('one')
    """
      .trimIndent()

  private fun install(id: String, version: String = "1.0") =
    store.install(ScriptPackage.read(source(id, version).encodeToByteArray()), emptySet())

  private fun file(bytes: ByteArray) =
    JSONObject().put("type", "file").put("value", Base64.encodeToString(bytes, Base64.NO_WRAP))

  /** The changes from the values of this phone now to [target]. */
  private fun changes(target: Map<String, JSONObject>): Map<String, JSONObject?> {
    val local = store.syncValues()
    return (local.keys + target.keys)
      .filter { local[it]?.toString() != target[it]?.toString() }
      .associateWith { target[it] }
  }

  @Test
  fun aScriptWhoseCodeIsTakenIsListedWithItsSettings() {
    val id = "sync-new-${System.nanoTime()}"
    install(id)
    store.setSetting(id, "sayApp", "false")
    val target = store.syncValues()
    store.remove(id)
    assertNull(store.find(id))

    store.applySync(changes(target))

    assertNotNull(store.find(id))
    assertEquals("false", store.settingJson(store.find(id)!!, "sayApp"))
    store.remove(id)
  }

  @Test
  fun aNewScriptWithoutUsableCodeIsNotListed() {
    val id = "sync-bad-${System.nanoTime()}"
    install(id)
    store.setSetting(id, "sayApp", "false")
    val target = store.syncValues().toMutableMap()
    target["code/$id/${ScriptPackage.MAIN}"] = file("not a script".encodeToByteArray())
    store.remove(id)

    store.applySync(changes(target))

    assertNull(store.find(id))
    assertNull(store.readFile(id, ScriptPackage.MAIN))
    assertFalse(store.syncValues().keys.any { it.contains(id) })
  }

  @Test
  fun anInstalledScriptWhoseNewCodeIsRefusedStaysAsItWas() {
    val id = "sync-kept-${System.nanoTime()}"
    install(id, version = "2.0")
    val target = store.syncValues().toMutableMap()
    target["code/$id/${ScriptPackage.MAIN}"] = file(source("another-id").encodeToByteArray())
    store.remove(id)
    install(id)

    store.applySync(changes(target))

    val script = store.find(id)
    assertNotNull(script)
    assertEquals("1.0", script!!.manifest.version)
    val main = store.readFile(id, ScriptPackage.MAIN)!!.decodeToString()
    assertTrue(main.contains("version = '1.0'"))
    store.remove(id)
  }
}
