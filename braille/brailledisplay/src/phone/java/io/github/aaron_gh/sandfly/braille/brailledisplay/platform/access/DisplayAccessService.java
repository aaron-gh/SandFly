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

import android.app.Service;
import android.content.Intent;
import android.os.Binder;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import io.github.aaron_gh.sandfly.braille.IBrailleDisplayAccess;
import io.github.aaron_gh.sandfly.braille.IBrailleDisplayAccessClient;

/**
 * The service apps bind to use the braille display. Calls from an app that doesn't declare the
 * permission in {@link DisplayAccessApps#permission} are ignored; see
 * io.github.aaron_gh.sandfly.utils.ApiPermissions. See docs/braille-display-access-api.md.
 */
public final class DisplayAccessService extends Service {
  public static final String ACTION = "io.github.aaron_gh.sandfly.action.BRAILLE_DISPLAY_ACCESS";

  private final Handler main = new Handler(Looper.getMainLooper());

  private final IBrailleDisplayAccess.Stub binder =
      new IBrailleDisplayAccess.Stub() {
        @Override
        public void watch(IBrailleDisplayAccessClient client) {
          if (client == null) {
            return;
          }
          String app = callingApp();
          if (app != null) {
            main.post(() -> access().watch(client, app));
          }
        }

        @Override
        public void unwatch(IBrailleDisplayAccessClient client) {
          if (client != null) {
            main.post(() -> access().unwatch(client));
          }
        }

        @Override
        public void take(IBrailleDisplayAccessClient client) {
          if (client == null) {
            return;
          }
          String app = callingApp();
          if (app != null) {
            main.post(() -> access().take(client, app));
          }
        }

        @Override
        public void release(IBrailleDisplayAccessClient client) {
          if (client != null) {
            main.post(() -> access().release(client));
          }
        }

        @Override
        public void write(IBrailleDisplayAccessClient client, byte[] data) {
          if (client != null && data != null) {
            main.post(() -> access().write(client, data));
          }
        }
      };

  private DisplayAccess access() {
    return DisplayAccess.get(this);
  }

  /** The calling app, if it declares the permission; otherwise null. */
  private String callingApp() {
    String[] packages = getPackageManager().getPackagesForUid(Binder.getCallingUid());
    if (packages == null) {
      return null;
    }
    for (String app : packages) {
      if (DisplayAccessApps.declaresPermission(this, app)) {
        return app;
      }
    }
    return null;
  }

  @Override
  public IBinder onBind(Intent intent) {
    return binder;
  }
}
