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
package io.github.aaron_gh.sandfly.braille;

import io.github.aaron_gh.sandfly.braille.IBrailleDisplayAccessClient;

/**
 * Lends the braille display SandFly is connected to to another app, which drives it with a BRLTTY
 * of its own. SandFly stops its own BRLTTY and passes the display's raw input and output, so the
 * app gets the display's own keys. See docs/braille-display-access-api.md.
 *
 * The client identifies the app's connection. SandFly drops it, and takes the display back, when
 * the app's process ends.
 */
oneway interface IBrailleDisplayAccess {
    /** Reports the connected display to client now and whenever it changes. */
    void watch(IBrailleDisplayAccessClient client);

    /** Stops reporting to client, and gives the display back if client has it. */
    void unwatch(IBrailleDisplayAccessClient client);

    /** Asks for the display, now or once one is connected, until release or unwatch. */
    void take(IBrailleDisplayAccessClient client);

    /** Gives the display back to SandFly. */
    void release(IBrailleDisplayAccessClient client);

    /**
     * Sends data to the display while client has it: bytes over a Bluetooth serial connection, or
     * one output report over HID as Linux hidraw writes it: the report ID first, or 0 for a
     * display without report IDs. Ignored over
     * USB, where the app uses the file descriptor from onTaken.
     */
    void write(IBrailleDisplayAccessClient client, in byte[] data);
}
