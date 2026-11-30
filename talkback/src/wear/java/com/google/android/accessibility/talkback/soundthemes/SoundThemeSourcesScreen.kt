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

package com.google.android.accessibility.talkback.soundthemes

import android.content.Context
import androidx.fragment.app.Fragment

/**
 * Watches have no script sources, so no sound theme sources, SandFly directory or theme updates
 * either.
 */
object SoundThemeSourcesScreen {
  @JvmField val screen: Class<out Fragment>? = null

  @JvmField val directory: Class<out Fragment>? = null

  const val UPDATES = false

  fun upload(fragment: Fragment, id: String) {}

  fun available(context: Context): List<SoundThemeOrigins.Available> = emptyList()

  fun check(context: Context, done: (String) -> Unit): Boolean = false
}
