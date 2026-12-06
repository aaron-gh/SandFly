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

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import io.github.aaron_gh.sandfly.braille.brailledisplay.BrailleDisplayLog;
import io.github.aaron_gh.sandfly.braille.brailledisplay.R;
import io.github.aaron_gh.sandfly.braille.brailledisplay.platform.external.ExternalDisplayApps;
import io.github.aaron_gh.sandfly.utils.material.MaterialComponentUtils;
import java.util.HashSet;
import java.util.Set;

/**
 * Asks the user whether an app may use the braille display. The app receives everything typed and
 * pressed on the display and shows what it likes on it, so SandFly lends it only once the user
 * allows it, after a warning that says so.
 */
public final class DisplayAccessApproval {
  private static final String TAG = "DisplayAccessApproval";
  private static final String CHANNEL = "braille_display_access";
  private static final int NOTIFICATION_ID_BASE = 0x6c00;
  // Apps already asked about since SandFly started, so that each is asked once at a time.
  private static final Set<String> asked = new HashSet<>();

  private DisplayAccessApproval() {}

  /** Asks with a notification, unless asked already, whether {@code app} may use the display. */
  static void ask(Context context, String app) {
    if (!asked.add(app)) {
      return;
    }
    if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) {
      BrailleDisplayLog.w(TAG, "can't ask about " + app + ", since SandFly can't post notifications");
      return;
    }
    CharSequence label = ExternalDisplayApps.label(context, app);
    PendingIntent open =
        PendingIntent.getActivity(
            context,
            notificationId(app),
            DisplayAccessApprovalActivity.intent(context, app),
            PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
    String title = context.getString(R.string.display_access_ask_title, label);
    NotificationManager manager = context.getSystemService(NotificationManager.class);
    if (manager != null && manager.getNotificationChannel(CHANNEL) == null) {
      manager.createNotificationChannel(
          new NotificationChannel(
              CHANNEL,
              context.getString(R.string.display_access_channel),
              NotificationManager.IMPORTANCE_DEFAULT));
    }
    NotificationCompat.Builder builder =
        new NotificationCompat.Builder(context, CHANNEL)
            .setSmallIcon(R.drawable.gs_info_vd_theme_24)
            .setWhen(0)
            .setContentTitle(title)
            .setTicker(title)
            .setContentText(context.getString(R.string.display_access_ask_text))
            .setContentIntent(open)
            .setAutoCancel(true);
    try {
      NotificationManagerCompat.from(context).notify(notificationId(app), builder.build());
    } catch (SecurityException e) {
      BrailleDisplayLog.w(TAG, "can't post a notification", e);
    }
  }

  /** Removes the question about {@code app}, once the user has answered. */
  static void answered(Context context, String app) {
    asked.remove(app);
    NotificationManagerCompat.from(context).cancel(notificationId(app));
  }

  /**
   * Shows the warning about letting {@code app} use the braille display, and runs {@code onAllow}
   * or {@code onDeny} with the answer. Leaving the warning without answering runs {@code onCancel}.
   */
  public static void confirm(
      Context activityContext, String app, Runnable onAllow, Runnable onDeny, Runnable onCancel) {
    CharSequence label = ExternalDisplayApps.label(activityContext, app);
    MaterialComponentUtils.alertDialogBuilder(activityContext)
        .setTitle(activityContext.getString(R.string.display_access_ask_title, label))
        .setMessage(activityContext.getString(R.string.display_access_warning, label))
        .setPositiveButton(R.string.display_access_allow, (dialog, which) -> onAllow.run())
        .setNegativeButton(R.string.display_access_deny, (dialog, which) -> onDeny.run())
        .setOnCancelListener(dialog -> onCancel.run())
        .show();
  }

  private static int notificationId(String app) {
    return NOTIFICATION_ID_BASE + (app.hashCode() & 0xff);
  }
}
