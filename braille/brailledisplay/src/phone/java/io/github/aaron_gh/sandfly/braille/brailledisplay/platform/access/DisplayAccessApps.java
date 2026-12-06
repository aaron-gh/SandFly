/*
 * Copyright 2026 SandFly contributors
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

package io.github.aaron_gh.sandfly.braille.brailledisplay.platform.access;

import android.content.Context;
import android.content.SharedPreferences;
import io.github.aaron_gh.sandfly.braille.brailledisplay.platform.external.ExternalDisplayApps;
import io.github.aaron_gh.sandfly.utils.ApiPermissions;
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils;
import java.util.ArrayList;
import java.util.List;

/**
 * The apps that can use the braille display through {@link DisplayAccess}, and the user's answer
 * about each. An app can use it only once the user allows it, after a warning.
 */
public final class DisplayAccessApps {
  private static final String FILENAME = "braille_display_access";

  private DisplayAccessApps() {}

  /** The permission an app declares to use {@link DisplayAccessService}; see {@link ApiPermissions}. */
  public static String permission(Context context) {
    return context.getPackageName() + ".permission.BRAILLE_DISPLAY_ACCESS";
  }

  static SharedPreferences prefs(Context context) {
    return SharedPreferencesUtils.getSharedPreferences(context, FILENAME);
  }

  /** The user's answer about {@code app}, kept as for apps that provide displays. */
  public static ExternalDisplayApps.State state(Context context, String app) {
    return state(context, prefs(context), app);
  }

  static ExternalDisplayApps.State state(Context context, SharedPreferences prefs, String app) {
    return ExternalDisplayApps.state(context, prefs, app);
  }

  static boolean isAllowed(Context context, SharedPreferences prefs, String app) {
    return declaresPermission(context, app)
        && state(context, prefs, app) == ExternalDisplayApps.State.ALLOWED;
  }

  public static void setAllowed(Context context, String app, boolean allowed) {
    ExternalDisplayApps.setAllowed(context, prefs(context), app, allowed);
    DisplayAccessApproval.answered(context, app);
  }

  static boolean declaresPermission(Context context, String app) {
    return ApiPermissions.declares(context.getPackageManager(), app, permission(context));
  }

  /** The installed apps that declare the permission. */
  public static List<String> packages(Context context) {
    return new ArrayList<>(
        ApiPermissions.packagesDeclaring(context.getPackageManager(), permission(context)));
  }
}
