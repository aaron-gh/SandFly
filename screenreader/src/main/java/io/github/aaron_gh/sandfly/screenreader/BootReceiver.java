/*
 * Copyright (C) 2015 The Android Open Source Project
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

package io.github.aaron_gh.sandfly.screenreader;

import static io.github.aaron_gh.sandfly.utils.Performance.EVENT_ID_UNTRACKED;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import androidx.annotation.Nullable;
import io.github.aaron_gh.sandfly.utils.Performance.EventId;

public class BootReceiver extends BroadcastReceiver {

  @Override
  public void onReceive(Context context, Intent intent) {
    SandFlyService service = SandFlyService.getInstance();
    if (service == null) {
      return;
    }

    @Nullable String action = intent.getAction();
    if (action == null) {
      return;
    }

    EventId eventId = EVENT_ID_UNTRACKED; // Not a user-initiated event.

    // We need to ensure that onLockedBootCompleted() and onUnlockedBootCompleted() are called
    // *in that order* to properly set up TalkBack.
    switch (action) {
      case Intent.ACTION_LOCKED_BOOT_COMPLETED ->
          // Only N+ devices will get this intent (even if they don't have FBE enabled).
          service.onLockedBootCompleted(eventId);
      case Intent.ACTION_BOOT_COMPLETED -> service.onUnlockedBootCompleted();
      case Intent.ACTION_SHUTDOWN -> service.onShutDown();
      default -> {}
    }
  }

  public static IntentFilter getFilter() {
    final IntentFilter intentFilter = new IntentFilter();
    intentFilter.addAction(Intent.ACTION_LOCKED_BOOT_COMPLETED);
    intentFilter.addAction(Intent.ACTION_BOOT_COMPLETED);
    intentFilter.addAction(Intent.ACTION_SHUTDOWN);
    intentFilter.addCategory(Intent.CATEGORY_DEFAULT);
    return intentFilter;
  }
}
