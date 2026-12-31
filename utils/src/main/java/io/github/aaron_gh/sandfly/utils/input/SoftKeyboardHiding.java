/*
 * Copyright 2026 SandFly contributors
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

package io.github.aaron_gh.sandfly.utils.input;

import android.accessibilityservice.AccessibilityService;
import android.util.Log;
import java.util.HashSet;
import java.util.Set;

/**
 * Keeps on-screen keyboards hidden while any part of the screen reader asks for it, such as a
 * connected braille display or braille typed on the screen, and shows them again when none does.
 */
public final class SoftKeyboardHiding {
  private static final String TAG = "SoftKeyboardHiding";
  private static final Set<String> reasons = new HashSet<>();

  private SoftKeyboardHiding() {}

  /** Asks for the keyboards to be hidden for {@code reason}, or stops asking. */
  public static synchronized void set(AccessibilityService service, String reason, boolean hidden) {
    boolean before = !reasons.isEmpty();
    if (hidden) {
      reasons.add(reason);
    } else {
      reasons.remove(reason);
    }
    boolean after = !reasons.isEmpty();
    if (before == after) {
      return;
    }
    try {
      service
          .getSoftKeyboardController()
          .setShowMode(
              after ? AccessibilityService.SHOW_MODE_HIDDEN : AccessibilityService.SHOW_MODE_AUTO);
    } catch (RuntimeException e) {
      Log.w(TAG, "Cannot change the on-screen keyboard show mode: " + e);
    }
  }

  /** Forgets every reason, as the service stops. */
  public static synchronized void clear() {
    reasons.clear();
  }
}
