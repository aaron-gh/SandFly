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

import android.app.KeyguardManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.SharedPreferences.OnSharedPreferenceChangeListener;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbDeviceConnection;
import android.hardware.usb.UsbManager;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.ParcelFileDescriptor;
import android.os.RemoteException;
import androidx.core.content.ContextCompat;
import io.github.aaron_gh.sandfly.braille.IBrailleDisplayAccessClient;
import io.github.aaron_gh.sandfly.braille.brailledisplay.BrailleDisplayLog;
import io.github.aaron_gh.sandfly.braille.brailledisplay.platform.external.ExternalDisplayApps;
import java.util.LinkedHashMap;
import java.util.Map;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * Lends the connected braille display to another app, which drives it with a BRLTTY of its own,
 * such as the Linux system of LinDeck. While an app has the display, SandFly's BRLTTY is stopped and
 * the display's raw input and output go to and from the app, so the app gets the display's own keys.
 * See docs/braille-display-access-api.md.
 *
 * <p>Main thread, except {@link #isLent} and {@link #onData}, which the display's input threads
 * call.
 */
public final class DisplayAccess {
  private static final String TAG = "DisplayAccess";
  private static final long RETURN_TIMEOUT_MS = 2000;

  /** What SandFly's braille display manager does for this class. */
  public interface Host {
    /** Stops SandFly's BRLTTY and keeps the connection; then calls {@link #onBrlttyStopped}. */
    void stopBrltty();

    /** Starts SandFly's BRLTTY again on the connection. */
    void startBrltty();

    /** Sends data to the display: bytes over Bluetooth serial, or an output report over HID. */
    void send(byte[] data);
  }

  /** The connected display. */
  public static final class Display {
    final String bus;
    final boolean hid;
    final String driver;
    final String name;
    final @Nullable String address;
    final int vendorId;
    final int productId;
    final @Nullable UsbDevice usbDevice;
    final byte @Nullable [] hidDescriptor;

    public Display(
        String bus,
        boolean hid,
        String driver,
        String name,
        @Nullable String address,
        int vendorId,
        int productId,
        @Nullable UsbDevice usbDevice,
        byte @Nullable [] hidDescriptor) {
      this.bus = bus;
      this.hid = hid;
      this.driver = driver == null ? "" : driver;
      this.name = name == null ? "" : name;
      this.address = address;
      this.vendorId = vendorId;
      this.productId = productId;
      this.usbDevice = usbDevice;
      this.hidDescriptor = hidDescriptor;
    }
  }

  private static @Nullable DisplayAccess instance;

  private final Context context;
  private final Handler main = new Handler(Looper.getMainLooper());
  private final SharedPreferences approvals;
  private final Map<IBinder, Client> clients = new LinkedHashMap<>();
  private @Nullable Host host;
  private @Nullable Display display;
  private boolean brlttyRunning;
  // Waiting for SandFly's BRLTTY to stop before the display goes to this client.
  private @Nullable Client handingTo;
  private volatile @Nullable Client lentTo;
  // Over USB, the app that had the display closes the device before SandFly's BRLTTY opens it
  // again: SandFly waits for its release, or for RETURN_TIMEOUT_MS.
  private @Nullable Client returning;
  private final Runnable returnTimeout =
      () -> {
        returning = null;
        update();
      };
  private long requestCount;
  private boolean receiversRegistered;

  private final BroadcastReceiver screenChanged =
      new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
          update();
        }
      };

  private final OnSharedPreferenceChangeListener approvalsChanged = (prefs, key) -> update();

  private DisplayAccess(Context context) {
    this.context = context.getApplicationContext();
    this.approvals = DisplayAccessApps.prefs(this.context);
  }

  public static synchronized DisplayAccess get(Context context) {
    if (instance == null) {
      instance = new DisplayAccess(context);
    }
    return instance;
  }

  /** The instance, if one has been made; for code without a context. */
  public static synchronized @Nullable DisplayAccess peek() {
    return instance;
  }

  /** The braille display manager is running, or with null, stopped. */
  public void setHost(@Nullable Host host) {
    this.host = host;
    if (host != null && !receiversRegistered) {
      IntentFilter filter = new IntentFilter(Intent.ACTION_SCREEN_OFF);
      filter.addAction(Intent.ACTION_SCREEN_ON);
      filter.addAction(Intent.ACTION_USER_PRESENT);
      ContextCompat.registerReceiver(
          context, screenChanged, filter, ContextCompat.RECEIVER_NOT_EXPORTED);
      approvals.registerOnSharedPreferenceChangeListener(approvalsChanged);
      receiversRegistered = true;
    } else if (host == null && receiversRegistered) {
      context.unregisterReceiver(screenChanged);
      approvals.unregisterOnSharedPreferenceChangeListener(approvalsChanged);
      receiversRegistered = false;
    }
    if (host == null) {
      onDisconnected();
    }
  }

  /** Whether an app has the display, so that its input goes to {@link #onData}. Any thread. */
  public boolean isLent() {
    return lentTo != null;
  }

  /** SandFly's BRLTTY started on a display. */
  public void onBrlttyStarted(Display display) {
    this.display = display;
    brlttyRunning = true;
    for (Client client : clients.values()) {
      client.reportDisplay(display);
    }
    update();
  }

  /** SandFly's BRLTTY stopped, whether this class stopped it or not. */
  public void onBrlttyStopped() {
    brlttyRunning = false;
    Client to = handingTo;
    handingTo = null;
    if (to != null && to == choose()) {
      lend(to);
    } else {
      update();
    }
  }

  /** The display disconnected. */
  public void onDisconnected() {
    handingTo = null;
    endReturn();
    Client lent = lentTo;
    lentTo = null;
    if (lent != null) {
      lent.released();
    }
    brlttyRunning = false;
    if (display != null) {
      display = null;
      for (Client client : clients.values()) {
        client.reportNoDisplay();
      }
    }
  }

  /** Data from the display while an app has it. Any thread. */
  public void onData(byte[] data) {
    Client lent = lentTo;
    if (lent == null) {
      return;
    }
    try {
      lent.callback.onData(data);
    } catch (RemoteException e) {
      BrailleDisplayLog.w(TAG, "couldn't pass data to " + lent.app, e);
    }
  }

  // Calls from DisplayAccessService, on the main thread.

  void watch(IBrailleDisplayAccessClient callback, String app) {
    Client client = client(callback, app);
    if (client != null && display != null) {
      client.reportDisplay(display);
    } else if (client != null) {
      client.reportNoDisplay();
    }
  }

  void unwatch(IBrailleDisplayAccessClient callback) {
    Client client = clients.remove(callback.asBinder());
    if (client != null) {
      client.unlink();
      update();
    }
  }

  void take(IBrailleDisplayAccessClient callback, String app) {
    Client client = client(callback, app);
    if (client == null) {
      return;
    }
    client.wants = true;
    client.requested = ++requestCount;
    if (DisplayAccessApps.state(context, approvals, app) == ExternalDisplayApps.State.UNKNOWN) {
      DisplayAccessApproval.ask(context, app);
    }
    update();
  }

  void release(IBrailleDisplayAccessClient callback) {
    Client client = clients.get(callback.asBinder());
    if (client == null) {
      return;
    }
    client.wants = false;
    if (client == returning) {
      endReturn();
    }
    update();
  }

  private void endReturn() {
    returning = null;
    main.removeCallbacks(returnTimeout);
  }

  void write(IBrailleDisplayAccessClient callback, byte[] data) {
    Client lent = lentTo;
    if (lent != null && lent.callback.asBinder() == callback.asBinder() && host != null) {
      host.send(data);
    }
  }

  private @Nullable Client client(IBrailleDisplayAccessClient callback, String app) {
    IBinder binder = callback.asBinder();
    Client client = clients.get(binder);
    if (client == null) {
      client = new Client(callback, app);
      try {
        binder.linkToDeath(client, 0);
      } catch (RemoteException e) {
        // The app's process already ended.
        return null;
      }
      clients.put(binder, client);
    }
    return client;
  }

  /** The client that is to have the display: the last allowed one that asked, or none. */
  private @Nullable Client choose() {
    if (host == null || display == null || isLocked()) {
      return null;
    }
    Client chosen = null;
    for (Client client : clients.values()) {
      if (client.wants
          && DisplayAccessApps.isAllowed(context, approvals, client.app)
          && (chosen == null || client.requested > chosen.requested)) {
        chosen = client;
      }
    }
    return chosen;
  }

  private boolean isLocked() {
    KeyguardManager keyguard = context.getSystemService(KeyguardManager.class);
    return keyguard != null && keyguard.isKeyguardLocked();
  }

  private void update() {
    Client chosen = choose();
    Client lent = lentTo;
    if (chosen == lent && handingTo == null) {
      return;
    }
    if (lent != null && chosen != lent) {
      lentTo = null;
      lent.released();
      Display current = display;
      if (current != null
          && !current.hid
          && current.usbDevice != null
          && clients.containsValue(lent)) {
        returning = lent;
        main.postDelayed(returnTimeout, RETURN_TIMEOUT_MS);
      }
    }
    if (returning != null) {
      // Nothing opens the device until the app has closed it.
      return;
    }
    if (chosen == null) {
      handingTo = null;
      if (!brlttyRunning && host != null && display != null) {
        BrailleDisplayLog.d(TAG, "display back to SandFly");
        host.startBrltty();
      }
      return;
    }
    if (chosen == lentTo) {
      return;
    }
    if (brlttyRunning) {
      if (handingTo == null && host != null) {
        BrailleDisplayLog.d(TAG, "stopping BRLTTY for " + chosen.app);
        host.stopBrltty();
      }
      handingTo = chosen;
    } else if (handingTo == null) {
      lend(chosen);
    }
  }

  private void lend(Client client) {
    Display current = display;
    if (current == null) {
      return;
    }
    ParcelFileDescriptor usb = null;
    if (!current.hid && current.usbDevice != null) {
      usb = openUsb(current.usbDevice);
      if (usb == null) {
        // Without the device, the app can't use the display: SandFly keeps it until the app asks
        // again.
        client.wants = false;
        client.released();
        if (host != null) {
          host.startBrltty();
        }
        return;
      }
    }
    lentTo = client;
    BrailleDisplayLog.d(TAG, "display to " + client.app);
    try {
      client.callback.onTaken(usb, current.hid ? current.hidDescriptor : null);
    } catch (RemoteException e) {
      BrailleDisplayLog.w(TAG, "couldn't give the display to " + client.app, e);
    } finally {
      if (usb != null) {
        try {
          usb.close();
        } catch (java.io.IOException e) {
          // The copy sent to the app stays open.
        }
      }
    }
  }

  /** An open usbfs file descriptor for the device, or null if it can't be opened. */
  private @Nullable ParcelFileDescriptor openUsb(UsbDevice device) {
    UsbManager usb = context.getSystemService(UsbManager.class);
    if (usb == null) {
      return null;
    }
    UsbDeviceConnection connection;
    try {
      connection = usb.openDevice(device);
    } catch (RuntimeException e) {
      BrailleDisplayLog.w(TAG, "couldn't open " + device.getDeviceName(), e);
      return null;
    }
    if (connection == null) {
      return null;
    }
    try {
      // A copy of the descriptor stays open when the connection closes.
      return ParcelFileDescriptor.fromFd(connection.getFileDescriptor());
    } catch (java.io.IOException e) {
      BrailleDisplayLog.w(TAG, "couldn't copy the USB file descriptor", e);
      return null;
    } finally {
      connection.close();
    }
  }

  /** One app's connection. */
  private final class Client implements IBinder.DeathRecipient {
    final IBrailleDisplayAccessClient callback;
    final String app;
    boolean wants;
    long requested;

    Client(IBrailleDisplayAccessClient callback, String app) {
      this.callback = callback;
      this.app = app;
    }

    void reportDisplay(Display display) {
      try {
        callback.onDisplay(
            display.bus,
            display.hid,
            display.driver,
            display.name,
            display.address,
            display.vendorId,
            display.productId);
      } catch (RemoteException e) {
        BrailleDisplayLog.w(TAG, "couldn't report the display to " + app, e);
      }
    }

    void reportNoDisplay() {
      try {
        callback.onNoDisplay();
      } catch (RemoteException e) {
        BrailleDisplayLog.w(TAG, "couldn't report the display to " + app, e);
      }
    }

    void released() {
      try {
        callback.onReleased();
      } catch (RemoteException e) {
        BrailleDisplayLog.w(TAG, "couldn't tell " + app + " the display is back", e);
      }
    }

    void unlink() {
      callback.asBinder().unlinkToDeath(this, 0);
      if (returning == this) {
        endReturn();
      }
      if (lentTo == this) {
        lentTo = null;
      }
      if (handingTo == this) {
        handingTo = null;
      }
    }

    @Override
    public void binderDied() {
      main.post(
          () -> {
            if (clients.remove(callback.asBinder()) != null) {
              unlink();
              update();
            }
          });
    }
  }
}
