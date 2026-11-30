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
package com.google.android.accessibility.talkback.shizuku;

/** Told by the service running as the shell user each time a vibrator of the device starts or stops. */
oneway interface IVibrationWatcher {
    /**
     * [on] is whether the vibrator runs, [time] the elapsed realtime of the change, and [effect]
     * what plays, as the vibrator service describes it, or null.
     */
    void onVibration(boolean on, long time, String effect);
}
