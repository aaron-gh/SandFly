/*
 * Copyright (C) 2025 Google Inc.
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
package io.github.aaron_gh.sandfly.screenreader.monitor;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import androidx.annotation.VisibleForTesting;
import io.github.aaron_gh.sandfly.screenreader.R;
import io.github.aaron_gh.sandfly.screenreader.SandFlyService;
import io.github.aaron_gh.sandfly.utils.ProximitySensor;
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils;
import java.util.function.BooleanSupplier;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * Watches the proximity sensor, and silences speech when it's triggered. The sensor runs only while
 * SandFly speaks and for {@link #STOP_DELAY_MS} after, not whenever the screen is on: on phones
 * whose proximity sensor works through the touch screen, such as Samsung's Ear Hover sensor, it
 * runs the touch screen in proximity mode while it is on. Called on the main thread.
 */
public class ProximitySensorMonitor {

  /** How long the sensor stays on after speech ends, for speech that follows at once. */
  @VisibleForTesting static final long STOP_DELAY_MS = 3000;

  /** Proximity sensor for implementing "shut up" functionality. */
  private @Nullable ProximitySensor proximitySensor;

  private final Context context;
  private final BooleanSupplier instanceActive;
  private final SharedPreferences prefs;
  private final Handler handler = new Handler(Looper.getMainLooper());

  /** Whether to use the proximity sensor to silence speech. */
  private boolean silenceOnProximity;

  /** Whether SandFly speaks, from the start of speech until it completes or pauses. */
  private boolean speaking;

  private final ProximitySensor.ProximityChangeListener proximityChangeListener;
  private final Runnable stopAfterSpeech = this::update;

  public ProximitySensorMonitor(
      SandFlyService service, ProximitySensor.ProximityChangeListener proximityChangeListener) {
    this(service, service::isInstanceActive, proximityChangeListener);
  }

  @VisibleForTesting
  ProximitySensorMonitor(
      Context context,
      BooleanSupplier instanceActive,
      ProximitySensor.ProximityChangeListener proximityChangeListener) {
    this.context = context;
    this.instanceActive = instanceActive;
    prefs = SharedPreferencesUtils.getSharedPreferences(context);
    this.proximityChangeListener = proximityChangeListener;
  }

  public void shutdown() {
    speaking = false;
    handler.removeCallbacks(stopAfterSpeech);
    stopSensor();
  }

  /** Starts the sensor, as speech starts. */
  public void onSpeechStarting() {
    speaking = true;
    handler.removeCallbacks(stopAfterSpeech);
    update();
  }

  /** Stops the sensor after {@link #STOP_DELAY_MS}, unless speech starts again first. */
  public void onSpeechEnded() {
    speaking = false;
    handler.removeCallbacks(stopAfterSpeech);
    handler.postDelayed(stopAfterSpeech, STOP_DELAY_MS);
  }

  /**
   * Sets whether or not the proximity sensor should be used to silence speech.
   *
   * <p>This should be called when the user changes the state of the "silence on proximity"
   * preference.
   */
  public void setSilenceOnProximity(boolean silenceOnProximity) {
    this.silenceOnProximity = silenceOnProximity;
    update();
  }

  public void reloadSilenceOnProximity() {
    final boolean silenceOnProximity =
        SharedPreferencesUtils.getBooleanPref(
            prefs,
            context.getResources(),
            R.string.pref_proximity_key,
            R.bool.pref_proximity_default);
    setSilenceOnProximity(silenceOnProximity);
  }

  private void update() {
    if (!silenceOnProximity || !speaking || !instanceActive.getAsBoolean()) {
      stopSensor();
      return;
    }
    if (proximitySensor == null) {
      proximitySensor = new ProximitySensor(context);
      proximitySensor.setProximityChangeListener(proximityChangeListener);
    }
    proximitySensor.start();
  }

  private void stopSensor() {
    if (proximitySensor != null) {
      proximitySensor.stop();
      proximitySensor = null;
    }
  }
}
