/*
 * Copyright (C) 2021 Google Inc.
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

import android.Manifest.permission;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import androidx.fragment.app.FragmentActivity;
import android.text.TextUtils;
import androidx.core.app.ActivityCompat;
import io.github.aaron_gh.sandfly.screenreader.R;
import io.github.aaron_gh.sandfly.utils.PackageManagerUtils;
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils;
import io.github.aaron_gh.sandfly.utils.material.A11yAlertDialogWrapper;

/** Activity for TalkBack to request the permission. */
public class PermissionRequestActivity extends FragmentActivity {

  /** Extra key of the requesting permissions. */
  public static final String PERMISSIONS = "permissions";
  /** Extra key of the permissions grant results. */
  public static final String GRANT_RESULTS = "grant_results";

  /** Action key of permission granted. */
  public static final String ACTION_DONE = "done";
  /** Action key of permission rejected. */
  public static final String ACTION_REJECTED = "rejected";

  private static final String STATE_ASKED = "asked";

  /** Whether this screen already asked, so that returning to it doesn't ask again. */
  private boolean asked;

  /** Create the activity screen to ask for the requesting permissions */
  @Override
  public void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    asked = savedInstanceState != null && savedInstanceState.getBoolean(STATE_ASKED);
  }

  @Override
  protected void onSaveInstanceState(Bundle outState) {
    super.onSaveInstanceState(outState);
    outState.putBoolean(STATE_ASKED, asked);
  }

  /** Asks for the requested permissions the first time this screen is shown. */
  @Override
  public void onResume() {
    super.onResume();

    String[] permissions = getIntent().getStringArrayExtra(PERMISSIONS);
    if (permissions == null || permissions.length == 0) {
      finish();
      return;
    }
    if (asked) {
      return;
    }
    asked = true;

    if (TextUtils.equals(permissions[0], permission.READ_PHONE_STATE)
        && permissions.length == 1
        && shouldShowRequestPermissionRationale(permission.READ_PHONE_STATE)) {
      final A11yAlertDialogWrapper alertDialog =
          A11yAlertDialogWrapper.materialDialogBuilder(this, getSupportFragmentManager())
              .setTitle(R.string.title_request_phone_permission)
              .setMessage(R.string.message_request_phone_permission)
              .setPositiveButton(
                  R.string.continue_button,
                  (dialog, buttonClicked) -> {
                    continued = true;
                    requestPermission(permission.READ_PHONE_STATE);
                  })
              .setNegativeButton(android.R.string.cancel, (dialog, buttonClicked) -> finish())
              .setOnDismissListener(
                  dialog -> {
                    // After Continue, the system dialog asks and its answer closes this screen.
                    if (!continued) {
                      // Not asked again at each start until SandFly is updated.
                      phonePermissionCancelled(this);
                      finish();
                    }
                  })
              .create();
      alertDialog.setCanceledOnTouchOutside(true);
      alertDialog.show();
    } else {
      ActivityCompat.requestPermissions(this, permissions, 1);
    }
  }

  /** Depending on the response, send a broadcast intent either accepting or rejecting */
  @Override
  public void onRequestPermissionsResult(
      int requestCode, String[] permissions, int[] grantResults) {
    super.onRequestPermissionsResult(requestCode, permissions, grantResults);
    finish();
    // Only this app receives the answer. An interrupted request answers with empty arrays.
    Intent broadcastIntent =
        new Intent(ACTION_DONE)
            .setPackage(getPackageName())
            .putExtra(PERMISSIONS, permissions)
            .putExtra(GRANT_RESULTS, grantResults);
    sendBroadcast(broadcastIntent);
  }

  /** Whether Continue was chosen in the phone access dialog. */
  private boolean continued;

  /** The version of SandFly in which the phone access dialog was cancelled. */
  private static final String PREF_PHONE_PERMISSION_CANCELLED_VERSION =
      "phone_permission_cancelled_version";

  private static void phonePermissionCancelled(Context context) {
    SharedPreferencesUtils.getSharedPreferences(context)
        .edit()
        .putLong(
            PREF_PHONE_PERMISSION_CANCELLED_VERSION, PackageManagerUtils.getVersionCode(context))
        .apply();
  }

  /** Whether the phone access dialog was cancelled in this version of SandFly. */
  public static boolean isPhonePermissionCancelled(Context context) {
    return SharedPreferencesUtils.getSharedPreferences(context)
            .getLong(PREF_PHONE_PERMISSION_CANCELLED_VERSION, -1)
        == PackageManagerUtils.getVersionCode(context);
  }

  private void requestPermission(String permission) {
    ActivityCompat.requestPermissions(this, new String[] {permission}, 1);
  }
}
