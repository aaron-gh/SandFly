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

package io.github.aaron_gh.sandfly.screenreader.actor

import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.SandFlyService
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** The mark that turns Hide screen off after the phone turned SandFly off right after hiding it. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class HiddenScreenTurnOffTest {
  private val service = Robolectric.buildService(SandFlyService::class.java).create().get()
  private val prefs = SharedPreferencesUtils.getSharedPreferences(service)
  private val dimKey = service.getString(R.string.pref_dim_when_talkback_enabled_key)

  private fun actor() =
    DimScreenActor(
      service,
      {},
      null,
      object : DimScreenActor.DimScreenNotifier {
        override fun onScreenDim() {}

        override fun onScreenBright() {}
      },
    )

  private fun hiddenJustNow() {
    prefs.edit().putBoolean(dimKey, true).putBoolean(DimScreenActor.PREF_HIDDEN_UNCONFIRMED, true).commit()
  }

  @Test
  fun turningOffKeepsTheMark() {
    hiddenJustNow()

    actor().suspendForTurnOff()

    assertTrue(prefs.getBoolean(DimScreenActor.PREF_HIDDEN_UNCONFIRMED, false))
  }

  @Test
  fun theNextStartTurnsHideScreenOff() {
    hiddenJustNow()
    actor().suspendForTurnOff()

    actor().resume()

    assertFalse(prefs.getBoolean(dimKey, true))
    assertFalse(prefs.contains(DimScreenActor.PREF_HIDDEN_UNCONFIRMED))
  }

  @Test
  fun shutdownAfterTheTurnOffSuspendKeepsTheMark() {
    hiddenJustNow()
    val actor = actor()

    actor.suspendForTurnOff()
    actor.shutdown()

    assertTrue(prefs.getBoolean(DimScreenActor.PREF_HIDDEN_UNCONFIRMED, false))
  }
}
