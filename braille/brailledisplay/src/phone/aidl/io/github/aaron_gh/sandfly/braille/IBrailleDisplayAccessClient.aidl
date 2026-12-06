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

/** An app's side of IBrailleDisplayAccess. See docs/braille-display-access-api.md. */
oneway interface IBrailleDisplayAccessClient {
    /**
     * A display is connected, or it changed.
     *
     * @param bus "bluetooth" or "usb"
     * @param hid whether SandFly reaches it through HID
     * @param driver the code of the BRLTTY braille driver SandFly uses for it, such as "ht"
     * @param name the display's name
     * @param address the Bluetooth address, or null over USB
     * @param vendorId the USB vendor ID, or 0
     * @param productId the USB product ID, or 0
     */
    void onDisplay(
        String bus, boolean hid, String driver, String name, String address, int vendorId,
        int productId);

    /** No display is connected. */
    void onNoDisplay();

    /**
     * The app has the display, and SandFly's BRLTTY is stopped.
     *
     * @param usbDevice over USB without HID, an open usbfs file descriptor for the device, which the
     *     app closes when it no longer has the display; otherwise null
     * @param hidDescriptor over HID, the display's report descriptor; otherwise null
     */
    void onTaken(in ParcelFileDescriptor usbDevice, in byte[] hidDescriptor);

    /**
     * SandFly has the display again: the app released it, the display disconnected, another app
     * took it, the device locked, or the user stopped allowing the app.
     */
    void onReleased();

    /**
     * Data from the display while the app has it: bytes over a Bluetooth serial connection, or one
     * input report over HID.
     */
    void onData(in byte[] data);
}
