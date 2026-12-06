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

package io.github.aaron_gh.sandfly.keyboardinput;

/**
 * Lets an app take keys from SandFly, while it is in front or also while it isn't. SandFly leaves
 * the keys an app takes to Android. See docs/keyboard-input-api.md.
 *
 * Every call passes client, a Binder the app keeps for as long as its process runs. SandFly drops
 * the app's request and state when that process ends. Each request replaces the previous one.
 */
oneway interface IKeyboardInput {
    /**
     * Every key except the volume keys. With background true, also while the app isn't in front.
     */
    void requestAllKeys(IBinder client, boolean background);

    /**
     * The keys with these key codes, such as KeyEvent.KEYCODE_F1. With background true, also while
     * the app isn't in front.
     */
    void requestKeys(IBinder client, in int[] keyCodes, boolean background);

    /** No keys, whatever the manifest declares, until the next request. */
    void stop(IBinder client);

    /** Drops the request, so that the manifest declaration applies again. */
    void reset(IBinder client);

    /** Sets the state that the manifest declaration's rules match. Null clears it. */
    void setState(IBinder client, String state);
}
