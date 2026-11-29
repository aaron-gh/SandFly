/*
 * Copyright (C) 2020 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.google.android.accessibility.utils.gestures;

import android.content.Context;
import android.os.Build;
import android.view.MotionEvent;
import androidx.annotation.RequiresApi;
import com.google.android.accessibility.utils.Performance.EventId;

/**
 * This class matches gestures of the form multi-finger multi-tap and hold. The number of fingers
 * and taps for each instance is specified in the constructor.
 */
@RequiresApi(Build.VERSION_CODES.TIRAMISU)
class MultiFingerMultiTapAndHold extends MultiFingerMultiTap {

  MultiFingerMultiTapAndHold(
      Context context,
      int fingers,
      int taps,
      int gestureId,
      GestureMatcher.StateChangeListener listener,
      GestureMatcher.AnalyticsEventLogger logger) {
    super(context, fingers, taps, gestureId, listener, logger);
  }

  @Override
  protected void onPointerDown(EventId eventId, MotionEvent event) {
    super.onPointerDown(eventId, event);
    if (isTargetFingerCountReached && completedTapCount + 1 == mTargetTapCount) {
      // Not before a tap that MultiFingerMultiTap accepts could still lift, whatever the Tap and
      // hold time.
      completeAfter(
          GestureConfiguration.multiFingerTapHoldTimeMs(targetFingerCount), eventId, event);
    }
  }

  @Override
  protected void onPointerUp(EventId eventId, MotionEvent event) {
    if (isTargetFingerCountReached && completedTapCount + 1 == mTargetTapCount) {
      // A finger lifted from the last tap before the hold completed: this is no hold, and the
      // other fingers may still lift as a tap that MultiFingerMultiTap accepts.
      cancelGesture(event);
    } else {
      super.onPointerUp(eventId, event);
    }
  }

  @Override
  protected void onUp(EventId eventId, MotionEvent event) {
    if (completedTapCount + 1 == mTargetTapCount) {
      // Calling super.onUp  would complete the multi-tap version of this.
      cancelGesture(event);
    } else {
      super.onUp(eventId, event);
      cancelAfterDoubleTapTimeout(event);
    }
  }

  @Override
  public String getGestureName() {
    final StringBuilder builder = new StringBuilder();
    builder.append(targetFingerCount).append("-Finger ");
    if (mTargetTapCount == 1) {
      builder.append("Single");
    } else if (mTargetTapCount == 2) {
      builder.append("Double");
    } else if (mTargetTapCount == 3) {
      builder.append("Triple");
    } else if (mTargetTapCount > 3) {
      builder.append(mTargetTapCount);
    }
    return builder.append(" Tap and hold").toString();
  }
}
