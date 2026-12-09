/*
 * Copyright 2026 Backtalk contributors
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

package io.github.aaron_gh.sandfly.screenreader.scripting

import android.accessibilityservice.AccessibilityService
import android.content.Context
import io.github.aaron_gh.sandfly.screenreader.Pipeline
import org.json.JSONObject

object ScriptHostFactory {
  @JvmStatic
  @Suppress("UNUSED_PARAMETER")
  fun create(
    service: AccessibilityService,
    feedback: Pipeline.FeedbackReturner,
    resume: Runnable,
    services: ScriptServices,
  ): ScriptHost? = null

  @JvmStatic
  @Suppress("UNUSED_PARAMETER")
  fun commands(context: Context, all: Boolean): List<ScriptCommandEntry> = emptyList()

  @JvmStatic
  @Suppress("UNUSED_PARAMETER")
  fun readingControls(context: Context): List<Pair<String, String>> = emptyList()

  @JvmStatic
  @Suppress("UNUSED_PARAMETER")
  fun scriptFiles(context: Context): Map<String, Map<String, ByteArray>> = emptyMap()

  @JvmStatic
  @Suppress("UNUSED_PARAMETER")
  fun isScript(id: String, files: Map<String, ByteArray>): Boolean = false

  @JvmStatic
  @Suppress("UNUSED_PARAMETER")
  fun restoreScripts(context: Context, scripts: Map<String, Map<String, ByteArray>>) {}

  @JvmStatic @Suppress("UNUSED_PARAMETER") fun reloadScripts(context: Context) {}

  @JvmStatic
  @Suppress("UNUSED_PARAMETER")
  fun syncValues(context: Context): Map<String, JSONObject> = emptyMap()

  @JvmStatic
  @Suppress("UNUSED_PARAMETER")
  fun applySync(context: Context, changes: Map<String, JSONObject?>) {}
}
