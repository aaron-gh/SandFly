/*
 * Copyright (C) 2025 Google Inc.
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
package io.github.aaron_gh.sandfly.screenreader.compositor;

import android.content.Context;
import io.github.aaron_gh.sandfly.screenreader.flags.FeatureFlagReader;
import io.github.aaron_gh.sandfly.utils.FormFactorUtils;

/** Configurations for Compositor. */
public class CompositorConfigs {
  /** Whether should use early announce approach for lift-to-type. */
  public static boolean shouldEarlyAnnounceForLiftToType(Context context) {
    return !FormFactorUtils.isAndroidTv()
        && !FormFactorUtils.isAndroidWear()
        && FeatureFlagReader.enableEarlyAnnounceForLiftToType(context);
  }

  private CompositorConfigs() {}
}
