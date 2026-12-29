/*
 * Copyright (C) 2024 The Android Open Source Project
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
package io.github.aaron_gh.sandfly.braille.brailledisplay.platform.connect.usb;

import static android.os.Build.VERSION_CODES.VANILLA_ICE_CREAM;

import android.accessibilityservice.BrailleDisplayController;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import androidx.annotation.RequiresApi;
import io.github.aaron_gh.sandfly.braille.brailledisplay.BrailleDisplayLog;
import io.github.aaron_gh.sandfly.braille.brailledisplay.platform.connect.Connector;
import io.github.aaron_gh.sandfly.braille.brailledisplay.platform.connect.device.ConnectableDevice;
import io.github.aaron_gh.sandfly.braille.brailledisplay.platform.connect.device.ConnectableUsbDevice;
import io.github.aaron_gh.sandfly.braille.brailledisplay.platform.connect.hid.HidConnector;

/** Sets up a usb connection using Hid protocol. */
@RequiresApi(api = VANILLA_ICE_CREAM)
public class UsbHidConnector extends HidConnector {
  private static final String TAG = "UsbHidConnector";
  /** How long after Android refuses the device to try once more. */
  private static final long RETRY_DELAY_MS = 1000;

  private final Handler handler = new Handler(Looper.getMainLooper());
  private boolean retried;

  public UsbHidConnector(
      Context context,
      ConnectableDevice device,
      Connector.Callback callback,
      BrailleDisplayController controller) {
    super(context, device, callback, controller);
  }

  @Override
  public void connect() {
    if (!isAvailable()) {
      BrailleDisplayLog.w(TAG, "Braille HID is not supported.");
      return;
    }
    if (getBrailleDisplayController().isConnected()) {
      BrailleDisplayLog.w(TAG, "BrailleDisplayController already connected");
      return;
    }
    try {
      getBrailleDisplayController()
          .connect(
              ((ConnectableUsbDevice) getDevice()).usbDevice(),
              new BrailleDisplayCallback(
                  getBrailleDisplayController(), getConnectorCallback(), getDevice()));
    } catch (SecurityException e) {
      // Just after the user allows the device, Android can still refuse it for a moment.
      if (!retried) {
        retried = true;
        BrailleDisplayLog.w(TAG, "BrailleDisplayController refused the device; retrying", e);
        handler.postDelayed(this::connect, RETRY_DELAY_MS);
        return;
      }
      BrailleDisplayLog.w(TAG, "BrailleDisplayController refused the device", e);
      getConnectorCallback().onConnectFailure(getDevice(), e);
    } catch (IllegalArgumentException | IllegalStateException e) {
      // Android refuses the device, such as one that isn't a braille display.
      BrailleDisplayLog.w(TAG, "BrailleDisplayController refused the device", e);
      getConnectorCallback().onConnectFailure(getDevice(), e);
    }
  }

  @Override
  public void disconnect() {
    handler.removeCallbacksAndMessages(null);
    if (!isAvailable()) {
      BrailleDisplayLog.w(TAG, "Braille HID is not supported.");
      return;
    }
    getBrailleDisplayController().disconnect();
  }
}
