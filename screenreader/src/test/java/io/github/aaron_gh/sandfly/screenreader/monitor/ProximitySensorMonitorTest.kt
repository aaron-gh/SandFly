/*
 * Copyright (C) 2026 SandFly contributors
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

package io.github.aaron_gh.sandfly.screenreader.monitor

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorManager
import android.os.Looper
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import java.util.concurrent.TimeUnit
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowSensor

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ProximitySensorMonitorTest {
  private lateinit var context: Context
  private lateinit var sensors: SensorManager
  private var active = true
  private lateinit var monitor: ProximitySensorMonitor

  @Before
  fun setUp() {
    context = RuntimeEnvironment.getApplication()
    sensors = context.getSystemService(SensorManager::class.java)
    shadowOf(sensors).addSensor(ShadowSensor.newInstance(Sensor.TYPE_PROXIMITY))
    setPref(true)
    monitor = ProximitySensorMonitor(context, { active }) {}
    monitor.reloadSilenceOnProximity()
  }

  private fun setPref(on: Boolean) {
    SharedPreferencesUtils.getSharedPreferences(context)
      .edit()
      .putBoolean(context.getString(R.string.pref_proximity_key), on)
      .commit()
  }

  private fun listeners() = shadowOf(sensors).listeners.size

  private fun advance(ms: Long) {
    shadowOf(Looper.getMainLooper()).idleFor(ms, TimeUnit.MILLISECONDS)
  }

  @Test
  fun offWithoutSpeech() {
    assertEquals(0, listeners())
  }

  @Test
  fun onWhileSpeaking_offAfterDelay() {
    monitor.onSpeechStarting()
    assertEquals(1, listeners())
    monitor.onSpeechEnded()
    advance(ProximitySensorMonitor.STOP_DELAY_MS - 100)
    assertEquals(1, listeners())
    advance(200)
    assertEquals(0, listeners())
  }

  @Test
  fun speechAgainWithinDelay_keepsSensor() {
    monitor.onSpeechStarting()
    monitor.onSpeechEnded()
    advance(1000)
    monitor.onSpeechStarting()
    advance(ProximitySensorMonitor.STOP_DELAY_MS * 2)
    assertEquals(1, listeners())
  }

  @Test
  fun settingOff_stopsSensor() {
    monitor.onSpeechStarting()
    setPref(false)
    monitor.reloadSilenceOnProximity()
    assertEquals(0, listeners())
  }

  @Test
  fun inactiveInstance_noSensor() {
    active = false
    monitor.onSpeechStarting()
    assertEquals(0, listeners())
  }

  @Test
  fun shutdown_stopsSensor() {
    monitor.onSpeechStarting()
    monitor.shutdown()
    assertEquals(0, listeners())
  }
}
