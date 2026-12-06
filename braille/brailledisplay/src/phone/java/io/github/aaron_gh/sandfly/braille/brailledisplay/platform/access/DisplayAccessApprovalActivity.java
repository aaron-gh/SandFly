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

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import io.github.aaron_gh.sandfly.braille.brailledisplay.platform.external.ExternalDisplayApps;

/**
 * Asks the user, with a warning, whether an app may use the braille display. SandFly's
 * notification opens this, and an app can open it too, with {@link #ACTION_ASK} and its package
 * name in {@link #EXTRA_PACKAGE}.
 */
public final class DisplayAccessApprovalActivity extends Activity {
  public static final String ACTION_ASK =
      "io.github.aaron_gh.sandfly.action.ASK_BRAILLE_DISPLAY_ACCESS";
  public static final String EXTRA_PACKAGE = "io.github.aaron_gh.sandfly.extra.PACKAGE";

  static Intent intent(Context context, String app) {
    return new Intent(ACTION_ASK)
        .setClass(context, DisplayAccessApprovalActivity.class)
        .putExtra(EXTRA_PACKAGE, app)
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
  }

  @Override
  protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    String app = getIntent().getStringExtra(EXTRA_PACKAGE);
    if (app == null) {
      app = getCallingPackage();
    }
    if (app == null
        || !DisplayAccessApps.declaresPermission(this, app)
        || DisplayAccessApps.state(this, app) == ExternalDisplayApps.State.ALLOWED) {
      finish();
      return;
    }
    String asked = app;
    DisplayAccessApproval.confirm(
        this,
        asked,
        () -> {
          DisplayAccessApps.setAllowed(this, asked, true);
          finish();
        },
        () -> {
          DisplayAccessApps.setAllowed(this, asked, false);
          finish();
        },
        this::finish);
  }
}
