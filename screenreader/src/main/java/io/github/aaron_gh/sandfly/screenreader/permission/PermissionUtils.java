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

package io.github.aaron_gh.sandfly.screenreader.permission;

import static androidx.core.content.ContextCompat.RECEIVER_NOT_EXPORTED;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.text.TextUtils;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

/** Utility class for common permission operations. */
public class PermissionUtils {

  private PermissionUtils() {}

  /** Launches {@link PermissionRequestActivity} to request {@code permissions}. */
  public static void requestPermissions(Context context, String... permissions) {
    Intent intent = new Intent(context, PermissionRequestActivity.class);

    intent.putExtra(PermissionRequestActivity.PERMISSIONS, permissions);
    // Always launch Activity with new Task.
    intent.addFlags(
        Intent.FLAG_ACTIVITY_NEW_TASK
            | Intent.FLAG_INCLUDE_STOPPED_PACKAGES
            | Intent.FLAG_ACTIVITY_MULTIPLE_TASK);
    context.startActivity(intent);
  }

  /**
   * Registers {@code receiver} for the answers that {@link PermissionRequestActivity} sends. Only
   * this app sends them, so the receiver is not exported.
   */
  public static void registerResultReceiver(Context context, BroadcastReceiver receiver) {
    ContextCompat.registerReceiver(
        context,
        receiver,
        new IntentFilter(PermissionRequestActivity.ACTION_DONE),
        RECEIVER_NOT_EXPORTED);
  }

  /** Whether an answer from {@link PermissionRequestActivity} is about {@code permission}. */
  public static boolean answers(@Nullable String[] permissions, String permission) {
    if (permissions == null) {
      return false;
    }
    for (String name : permissions) {
      if (TextUtils.equals(name, permission)) {
        return true;
      }
    }
    return false;
  }

  /**
   * Whether {@code permission} was granted in an answer from {@link PermissionRequestActivity}. An
   * interrupted request answers with empty arrays, and arrays of different lengths can't be read,
   * so both count as a refusal.
   */
  public static boolean isGranted(
      @Nullable String[] permissions, @Nullable int[] grantResults, String permission) {
    if (permissions == null || grantResults == null || permissions.length != grantResults.length) {
      return false;
    }
    for (int i = 0; i < permissions.length; i++) {
      if (TextUtils.equals(permissions[i], permission)) {
        return grantResults[i] == PackageManager.PERMISSION_GRANTED;
      }
    }
    return false;
  }
}
