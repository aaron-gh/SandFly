/*
 * Copyright (C) 2023 Google Inc.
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

package io.github.aaron_gh.sandfly.screenreader.logging;

import static android.view.accessibility.AccessibilityEvent.TYPE_VIEW_ACCESSIBILITY_FOCUSED;
import static android.view.accessibility.AccessibilityEvent.TYPE_VIEW_TEXT_CHANGED;
import static android.view.accessibility.AccessibilityEvent.TYPE_VIEW_TEXT_SELECTION_CHANGED;
import static android.view.accessibility.AccessibilityEvent.TYPE_VIEW_TEXT_TRAVERSED_AT_MOVEMENT_GRANULARITY;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import io.github.aaron_gh.sandfly.screenreader.PrimesController;
import io.github.aaron_gh.sandfly.utils.LatencyTracker;
import io.github.aaron_gh.sandfly.utils.Performance.EventData;
import io.github.aaron_gh.sandfly.utils.output.FailoverTextToSpeech.FailoverTtsListener;
import io.github.aaron_gh.sandfly.utils.output.FailoverTextToSpeech.UtteranceInfoCombo;
import io.github.aaron_gh.sandfly.libraries.utils.concurrent.HandlerExecutor;
import java.util.concurrent.Executor;

/** Logs the event-based latency via {@link PrimesController}. */
public class EventLatencyLogger implements LatencyTracker, FailoverTtsListener {

  static final boolean LATENCY_DEBUG = true;

  /**
   * Bitmask representing the set of view events for which we want to log additional
   * accessibility-related information.
   */
  public static final int EVENTS_TO_LOG_ATTRIBUTES =
      TYPE_VIEW_ACCESSIBILITY_FOCUSED
          | TYPE_VIEW_TEXT_TRAVERSED_AT_MOVEMENT_GRANULARITY
          | TYPE_VIEW_TEXT_SELECTION_CHANGED
          | TYPE_VIEW_TEXT_CHANGED;

  private final Executor executor;

  public EventLatencyLogger(
      PrimesController primesController, Context context, SharedPreferences prefs) {
    executor = new HandlerExecutor(new Handler(context.getMainLooper()));
  }

  public void destroy() {}

  @Override
  public void onFeedbackOutput(EventData eventData) {}

  @Override
  public Executor getExecutor() {
    return executor;
  }

  @Override
  public void onTtsInitialized(boolean wasSwitchingEngines, String enginePackageName) {}

  @Override
  public void onBeforeUtteranceRequested(
      String utteranceId, UtteranceInfoCombo utteranceInfoCombo) {}

  @Override
  public void onUtteranceStarted(String utteranceId) {}

  @Override
  public void onUtteranceRangeStarted(String utteranceId, int start, int end) {}

  @Override
  public void onUtteranceCompleted(String utteranceId, boolean success) {}
}
