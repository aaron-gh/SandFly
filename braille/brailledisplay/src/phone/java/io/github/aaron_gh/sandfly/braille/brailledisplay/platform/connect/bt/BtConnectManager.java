/*
 * Copyright 2021 Google Inc.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package io.github.aaron_gh.sandfly.braille.brailledisplay.platform.connect.bt;

import static com.google.common.collect.ImmutableSet.toImmutableSet;

import android.Manifest;
import android.annotation.SuppressLint;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothManager;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.ParcelUuid;
import androidx.annotation.Nullable;
import androidx.annotation.VisibleForTesting;
import androidx.core.content.ContextCompat;
import androidx.core.os.BuildCompat;
import io.github.aaron_gh.sandfly.braille.brailledisplay.BrailleDisplayLog;
import io.github.aaron_gh.sandfly.braille.brailledisplay.FeatureFlagReader;
import io.github.aaron_gh.sandfly.braille.brailledisplay.platform.ConnectStage;
import io.github.aaron_gh.sandfly.braille.brailledisplay.platform.connect.ConnectManager;
import io.github.aaron_gh.sandfly.braille.brailledisplay.platform.connect.Connector;
import io.github.aaron_gh.sandfly.braille.brailledisplay.platform.connect.D2dConnection;
import io.github.aaron_gh.sandfly.braille.brailledisplay.platform.connect.device.ConnectableBluetoothDevice;
import io.github.aaron_gh.sandfly.braille.brailledisplay.platform.connect.device.ConnectableDevice;
import io.github.aaron_gh.sandfly.braille.brailledisplay.platform.lib.Utils;
import io.github.aaron_gh.sandfly.utils.BuildVersionUtils;
import io.github.aaron_gh.sandfly.utils.SettingsUtils;
import java.io.IOException;
import java.lang.reflect.Method;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;

/** Handles the listening of bluetooth scanning, bluetooth bonding, and bluetooth radio on/off. */
public class BtConnectManager extends ConnectManager {
  private static final String TAG = "BtConnectManager";
  // How long to keep the scanner scanning. For example, a duration of 60_000 means that after 1
  // minute, scanning should be halted, unless a new notification comes in.
  private static final long KEEP_SCANNING_DURATION_MS = 30_000;
  private static final String HID_UUID = "00001124-0000-1000-8000-00805f9b34fb";
  private static final String HID_OVER_GATT_UUID = "00001812-0000-1000-8000-00805f9b34fb";
  // Serial Port Profile, which the RFCOMM fallback connects to.
  private static final String SPP_UUID = "00001101-0000-1000-8000-00805f9b34fb";
  private final Context context;
  private final ConnectManager.Callback connectManagerCallback;
  // Some runtimes, such as emulators, do not have bluetooth; allow that btAdapter might be null.
  @Nullable private final BluetoothAdapter btAdapter;
  private final LinkedHashSet<ConnectableDevice> foundDevices = new LinkedHashSet<>();
  private final MainHandler mainHandler;
  private final BtConnectStateReceiver btBondedReceiver;
  private final BtOnOffReceiver btOnOffReceiver;
  private final BtScanReceiver btScanReceiver;
  private boolean isInitialScanCycle = true;
  private Connector btConnector;
  @Nullable private HidConnectorCallback hidConnectorCallback;
  private D2dConnection deviceConnection;
  private final AtomicReference<ConnectableDevice> bondingDevice = new AtomicReference<>();

  public BtConnectManager(Context context, ConnectManager.Callback callback) {
    Utils.assertMainThread();
    this.context = context;
    this.connectManagerCallback = callback;
    btBondedReceiver = new BtConnectStateReceiver(context, btBondedReceiverCallback);
    btOnOffReceiver = new BtOnOffReceiver(context, btOnOffReceiverCallback);
    btScanReceiver = new BtScanReceiver(context, btScanReceiverCallback);
    btAdapter =
        ((BluetoothManager) context.getSystemService(Context.BLUETOOTH_SERVICE)).getAdapter();
    mainHandler = new MainHandler();
  }

  @Override
  public ConnectType getType() {
    return ConnectType.BLUETOOTH;
  }

  /** Instructs this manager to start its behaviors, such as listening for bond events. */
  @Override
  public void onStart() {
    btScanReceiver.registerSelf();
    btOnOffReceiver.registerSelf();
    btBondedReceiver.registerSelf();
    startSearch(Reason.START_STARTED);
  }

  /** Instructs this manager to stop its behaviors. */
  @Override
  public void onStop() {
    btScanReceiver.unregisterSelf();
    btOnOffReceiver.unregisterSelf();
    btBondedReceiver.unregisterSelf();
    stopSearch(Reason.STOP_STOPPED);
    disconnect();
  }

  @Override
  public void startSearch(Reason reason) {
    startScanPossibly(reason);
  }

  /**
   * Establishes a connection to the specified device.
   *
   * <p>If the connector is currently connected/connecting to another device, this method will first
   * disconnect it before establishing a new connection to the provided device.
   *
   * @param device The device to connect to.
   */
  @Override
  public void connect(ConnectableDevice device) {
    BrailleDisplayLog.d(TAG, "connect: " + device);
    if (isConnectingOrConnected(device.address())) {
      return;
    }
    // Disconnect the device that is not currently connected or connecting.
    disconnect();
    // Cancel discovery because it otherwise slows down the connection.
    BluetoothAdapter.getDefaultAdapter().cancelDiscovery();
    BluetoothDevice bluetoothDevice = ((ConnectableBluetoothDevice) device).bluetoothDevice();
    if (BtGattConnector.isGattDisplay(device)) {
      // Bluetooth LE serial displays such as the Dot Pad connect without pairing.
      internalConnect(device);
      return;
    }
    boolean result = bluetoothDevice.createBond();
    BrailleDisplayLog.d(TAG, "createBond: " + result);
    if (result) {
      // We have a bond state listener that monitors for the result.
      BrailleDisplayLog.d(TAG, "Wait for bonding result.");
      bondingDevice.set(device);
    } else {
      internalConnect(device);
    }
  }

  @Override
  public void disconnect() {
    BrailleDisplayLog.d(TAG, "disconnect");
    if (hidConnectorCallback != null) {
      hidConnectorCallback.cancelRetries();
      hidConnectorCallback = null;
    }
    if (btConnector != null) {
      btConnector.disconnect();
      btConnector = null;
    }
    if (deviceConnection != null) {
      deviceConnection.shutdown();
      deviceConnection = null;
      connectManagerCallback.onDisconnected();
    }
    bondingDevice.set(null);
  }

  @Override
  public void forget(ConnectableDevice device) {
    BluetoothDevice bluetoothDevice = ((ConnectableBluetoothDevice) device).bluetoothDevice();
    removeBond(bluetoothDevice);
  }

  @Override
  public boolean isConnecting() {
    return bondingDevice.get() != null || (btConnector != null && deviceConnection == null);
  }

  @Override
  public boolean isConnected() {
    return deviceConnection != null;
  }

  /** Gets the set of currently bonded devices. It's empty when bluetooth is off. */
  @Override
  public Set<ConnectableDevice> getBondedDevices() {
    Set<BluetoothDevice> bondedDevices = new HashSet<>();
    if (btAdapter != null && mayConnect()) {
      // According to the javadoc for {@link BluetoothAdapter#getBondedDevices}, that method can
      // return null; and we have a ticket of this happening in the field.
      bondedDevices = btAdapter.getBondedDevices();
      if (bondedDevices == null) {
        return new HashSet<>();
      }
    }
    return bondedDevices.stream()
        .map(
            bluetoothDevice ->
                ConnectableBluetoothDevice.builder().setBluetoothDevice(bluetoothDevice).build())
        .collect(toImmutableSet());
  }

  @Override
  public Optional<ConnectableDevice> getConnectingOrConnectedDevice() {
    return bondingDevice.get() != null
        ? Optional.of(bondingDevice.get())
        : Optional.ofNullable(btConnector).map(Connector::getDevice);
  }

  @Override
  public boolean isHidDevice(ConnectableDevice device) {
    if (BtGattConnector.isGattDisplay(device)) {
      return false;
    }
    BluetoothDevice bluetoothDevice = ((ConnectableBluetoothDevice) device).bluetoothDevice();
    // A Bluetooth Low Energy display has no RFCOMM, so HID is the only way to connect.
    if (bluetoothDevice.getType() == BluetoothDevice.DEVICE_TYPE_LE) {
      return true;
    }
    if (bluetoothDevice.fetchUuidsWithSdp()) {
      ParcelUuid[] uu = bluetoothDevice.getUuids();
      if (uu != null) {
        for (ParcelUuid u : uu) {
          String uuid = u.getUuid().toString();
          if (uuid.equals(HID_UUID) || uuid.equals(HID_OVER_GATT_UUID)) {
            return true;
          }
        }
      }
    }
    BrailleDisplayLog.w(TAG, "HID UUID not found.");
    return false;
  }

  /**
   * A device that offers HID, where Android can connect braille displays through HID. Any braille
   * display that follows the HID braille standard works this way, so it doesn't need a name that
   * Backtalk knows. Only the services that Bluetooth already knows about are checked, so this
   * doesn't query each device, and connecting confirms that it's a braille display.
   */
  @Override
  public boolean mayBeHidBrailleDisplay(ConnectableDevice device) {
    if (!BuildVersionUtils.isAtLeastV()
        || !FeatureFlagReader.isBdHidSupported(context)
        || !(device instanceof ConnectableBluetoothDevice)
        || ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_CONNECT)
            != PackageManager.PERMISSION_GRANTED) {
      return false;
    }
    ParcelUuid[] uuids = ((ConnectableBluetoothDevice) device).bluetoothDevice().getUuids();
    if (uuids == null) {
      return false;
    }
    for (ParcelUuid uuid : uuids) {
      String value = uuid.getUuid().toString();
      if (value.equals(HID_UUID) || value.equals(HID_OVER_GATT_UUID)) {
        return true;
      }
    }
    return false;
  }

  @Override
  public void sendOutgoingPacket(byte[] packet) {
    BrailleDisplayLog.d(TAG, "sendOutgoingPacket");
    if (deviceConnection != null) {
      deviceConnection.sendOutgoingPacket(packet);
    }
  }

  /** Returns whether or not this manager is actively scanning. */
  @Override
  public boolean isScanning() {
    // return btAdapter.isDiscovering();
    return isScanningOngoing();
  }

  /** Gets a copy of the list of devices found since scanning began. */
  @Override
  public Collection<ConnectableDevice> getConnectableDevices() {
    // Return a copy, otherwise clients can modify our data model.
    return new ArrayList<>(foundDevices);
  }

  @Override
  public void stopSearch(Reason reason) {
    BrailleDisplayLog.d(TAG, "stopScan " + reason);
    mainHandler.cancelStopCheck();
    if (btAdapter != null && mayScan()) {
      btAdapter.cancelDiscovery();
    }
  }

  private boolean isScanningOngoing() {
    return mainHandler.isOngoing();
  }

  private void startScanPossibly(Reason reason) {
    BrailleDisplayLog.d(TAG, "startScanPossibly reason: " + reason);
    if (!SettingsUtils.allowLinksOutOfSettings(context)) {
      BrailleDisplayLog.d(TAG, "Disable bluetooth scanning in setup wizard");
      return;
    }
    if (reason == Reason.START_USER_SELECTED_RESCAN && isScanning()) {
      stopSearch(Reason.START_USER_SELECTED_RESCAN);
    }
    boolean shouldStartScan =
        reason == Reason.START_USER_SELECTED_RESCAN
            || (!isConnectingOrConnected() && !isScanning());
    if (shouldStartScan && btAdapter != null && mayScan()) {
      isInitialScanCycle = true;
      mainHandler.scheduleStopChecks();
      if (!btAdapter.startDiscovery()) {
        BrailleDisplayLog.e(TAG, "startScanPossibly failed to start discovery");
        stopSearch(Reason.STOP_DISCOVERY_FAILED);
        connectManagerCallback.onSearchFailure();
      }
    }
  }

  // Invoking BluetoothAdapter getBondedDevices method S+ throws SecurityException if permission
  // absent.
  private boolean mayConnect() {
    return !BuildCompat.isAtLeastS()
        || ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_CONNECT)
            == PackageManager.PERMISSION_GRANTED;
  }

  // Invoking BluetoothAdapter discovery methods S+ throws SecurityException if permission absent.
  private boolean mayScan() {
    return !BuildCompat.isAtLeastS()
        || (ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_SCAN)
            == PackageManager.PERMISSION_GRANTED);
  }

  private void removeBond(BluetoothDevice device) {
    try {
      Method method = device.getClass().getMethod("removeBond");
      if (method != null) {
        boolean result = (boolean) method.invoke(device);
        BrailleDisplayLog.i(TAG, "removeBond: " + result);
      }
    } catch (ReflectiveOperationException e) {
      BrailleDisplayLog.w(TAG, "Unable to call removeBond. ", e);
    }
  }

  private void internalConnect(ConnectableDevice device) {
    if (BtGattConnector.isGattDisplay(device)) {
      connectManagerCallback.onConnectStarted(/* initial= */ true, ConnectStage.RFCOMM);
      btConnector = new BtGattConnector(context, device, new BtRfCommConnectorCallback());
    } else if (BuildVersionUtils.isAtLeastV() && useHid(context, device)) {
      BrailleDisplayLog.i(TAG, "Braille HID is supported.");
      connectManagerCallback.onConnectStarted(/* initial= */ true, ConnectStage.HID);
      // Try HID protocol first, if it fails, fallback to RFCOMM.
      hidConnectorCallback = new HidConnectorCallback();
      btConnector =
          new BtHidConnector(context, device, hidConnectorCallback, getBrailleDisplayController());
    } else {
      connectManagerCallback.onConnectStarted(/* initial= */ true, ConnectStage.RFCOMM);
      btConnector = new BtRfCommConnector(device, new BtRfCommConnectorCallback());
    }
    btConnector.connect();
  }

  /**
   * Whether the RFCOMM fallback could reach a serial port on this device: it lists the Serial Port
   * Profile, or its services aren't known.
   */
  private static boolean mayOfferSerialPort(BluetoothDevice bluetoothDevice) {
    ParcelUuid[] uuids;
    try {
      uuids = bluetoothDevice.getUuids();
    } catch (SecurityException e) {
      // Without BLUETOOTH_CONNECT the services can't be read, so keep the old fallback.
      return true;
    }
    if (uuids == null || uuids.length == 0) {
      return true;
    }
    for (ParcelUuid uuid : uuids) {
      if (uuid.getUuid().toString().equals(SPP_UUID)) {
        return true;
      }
    }
    return false;
  }

  @VisibleForTesting
  public Connector testing_getConnector() {
    return btConnector;
  }

  @VisibleForTesting
  public void testing_setConnector(Connector connector) {
    this.btConnector = connector;
  }

  @SuppressLint("HandlerLeak")
  private class MainHandler extends Handler {

    private static final int MSG_STOP = 0;

    private void scheduleStopChecks() {
      removeMessages(MSG_STOP);
      sendEmptyMessageDelayed(MSG_STOP, KEEP_SCANNING_DURATION_MS);
    }

    @Override
    public void handleMessage(Message msg) {
      if (msg.what == MSG_STOP) {
        BrailleDisplayLog.v(TAG, "invoke stopDiscovery from handler");
        if (btAdapter != null && mayScan()) {
          btAdapter.cancelDiscovery();
        }
      }
    }

    private void cancelStopCheck() {
      removeMessages(MSG_STOP);
    }

    private boolean isOngoing() {
      return hasMessages(MSG_STOP);
    }
  }

  private class BtRfCommConnectorCallback implements Connector.Callback {

    @Override
    public void onConnectSuccess(D2dConnection connection) {
      BrailleDisplayLog.d(TAG, "RFCOMM onConnectSuccess");
      deviceConnection = connection;
      connectManagerCallback.onConnectStarted(/* initial= */ false, ConnectStage.BRLTTY);
      connectManagerCallback.onConnected(ConnectStage.RFCOMM, deviceConnection);
    }

    @Override
    public void onDisconnected() {
      BrailleDisplayLog.d(TAG, "RFCOMM onDisconnected");
      disconnect();
    }

    @Override
    public void onConnectFailure(ConnectableDevice device, Exception exception) {
      BrailleDisplayLog.d(TAG, "RFCOMM onConnectFailure: " + exception.getMessage());
      disconnect();
      connectManagerCallback.onConnectFailure(device, ConnectStage.RFCOMM, exception);
    }
  }

  private class HidConnectorCallback implements Connector.Callback {
    private static final Duration BRAILLE_DISPLAY_CONTROLLER_DELAY = Duration.ofMillis(500);
    private static final int MAXIMUM_RETRY_TIMES = 5;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private int attemptedConnect = 0;
    // Whether a connection attempt waits for its answer. The first starts with this callback.
    private boolean attemptInFlight = true;

    @Override
    public void onConnectSuccess(D2dConnection connection) {
      BrailleDisplayLog.d(TAG, "HID onConnectSuccess");
      attemptInFlight = false;
      deviceConnection = connection;
      attemptedConnect = 0;
      // BRLTTY connection will start after HID connected.
      connectManagerCallback.onConnectStarted(/* initial= */ false, ConnectStage.BRLTTY);
      connectManagerCallback.onConnected(ConnectStage.HID, connection);
    }

    @Override
    public void onDisconnected() {
      BrailleDisplayLog.d(TAG, "HID onDisconnected");
      attemptedConnect = 0;
      disconnect();
    }

    /** Stops any retry that is waiting to run. */
    private void cancelRetries() {
      handler.removeCallbacksAndMessages(null);
    }

    /**
     * Retries straight away with a fresh set of retries. Android only lets the display be opened
     * once its HID host has connected, which can come seconds after the bond, so the retries that
     * ran before then don't count.
     */
    private void retryNow() {
      cancelRetries();
      attemptedConnect = 0;
      // An attempt still waiting may be the one that succeeds; if it fails, the retries start
      // afresh. Opening the display twice would replace this callback.
      if (!attemptInFlight) {
        connect();
      }
    }

    private void connect() {
      if (btConnector != null) {
        attemptInFlight = true;
        btConnector.connect();
      }
    }

    @Override
    public void onConnectFailure(ConnectableDevice device, Exception exception) {
      BrailleDisplayLog.d(TAG, "HID onConnectFailure: " + exception.getMessage());
      attemptInFlight = false;
      if (this != hidConnectorCallback) {
        // A failure from a connection attempt that was since disconnected.
        return;
      }
      if (attemptedConnect < MAXIMUM_RETRY_TIMES) {
        attemptedConnect++;
        handler.postDelayed(
            this::connect, attemptedConnect * BRAILLE_DISPLAY_CONTROLLER_DELAY.toMillis());
      } else {
        disconnect();
        if (!mayOfferSerialPort(((ConnectableBluetoothDevice) device).bluetoothDevice())) {
          // Displays such as the NLS eReader offer only HID over Bluetooth. An RFCOMM attempt on
          // them waits most of a minute for a serial port that isn't there, then fails anyway.
          BrailleDisplayLog.e(TAG, "HID failed and the display has no serial port to fall back to");
          connectManagerCallback.onConnectFailure(
              device, ConnectStage.HID, new IOException("HID connection failed"));
          return;
        }
        // Fallback to old method.
        connectManagerCallback.onConnectStarted(/* initial= */ false, ConnectStage.RFCOMM);
        btConnector = new BtRfCommConnector(device, new BtRfCommConnectorCallback());
        btConnector.connect();
      }
    }
  }

  private final BtScanReceiver.Callback btScanReceiverCallback =
      new BtScanReceiver.Callback() {
        @Override
        public void onDiscoveryStarted() {
          BrailleDisplayLog.d(TAG, "onDiscoveryStarted");
          if (isInitialScanCycle) {
            BrailleDisplayLog.d(TAG, "Initial scan cycle detected. Clearing old device list.");
            foundDevices.clear();
            connectManagerCallback.onDeviceListCleared();
            // Turn the flag off so subsequent restarts within this 30-second session do not
            // clear the list.
            isInitialScanCycle = false;
          }
          connectManagerCallback.onSearchStatusChanged();
        }

        @Override
        public void onDiscoveryFinished() {
          BrailleDisplayLog.d(TAG, "onDiscoveryFinished");
          connectManagerCallback.onSearchStatusChanged();
          if (btAdapter != null && isScanningOngoing() && mayScan()) {
            BrailleDisplayLog.d(TAG, "onDiscoveryFinished restart discovery");
            btAdapter.startDiscovery();
          } else {
            BrailleDisplayLog.d(TAG, "onDiscoveryFinished do not restart discovery");
          }
        }

        @Override
        public void onDeviceSeen(BluetoothDevice device) {
          BrailleDisplayLog.d(TAG, "onDeviceSeen");
          ConnectableBluetoothDevice connectedDevice =
              ConnectableBluetoothDevice.builder().setBluetoothDevice(device).build();
          foundDevices.add(connectedDevice);
          connectManagerCallback.onDeviceSeenOrUpdated(connectedDevice);
        }
      };

  private final BtOnOffReceiver.Callback btOnOffReceiverCallback =
      new BtOnOffReceiver.Callback() {
        @Override
        public void onBluetoothTurningOn() {
          BrailleDisplayLog.d(TAG, "onBluetoothTurningOn");
        }

        @Override
        public void onBluetoothTurningOff() {
          BrailleDisplayLog.d(TAG, "onBluetoothTurningOff");
        }

        @Override
        public void onBluetoothTurnedOn() {
          BrailleDisplayLog.d(TAG, "onBluetoothTurnedOn");
          connectManagerCallback.onConnectivityEnabled(/* enabled= */ true);
        }

        @Override
        public void onBluetoothTurnedOff() {
          BrailleDisplayLog.d(TAG, "onBluetoothTurnedOff");
          connectManagerCallback.onConnectivityEnabled(/* enabled= */ false);
        }
      };

  private final BtConnectStateReceiver.Callback btBondedReceiverCallback =
      new BtConnectStateReceiver.Callback() {
        @Override
        public void onBonded(BluetoothDevice bluetoothDevice) {
          BrailleDisplayLog.d(TAG, "onBonded");
          ConnectableDevice device =
              ConnectableBluetoothDevice.builder().setBluetoothDevice(bluetoothDevice).build();
          if (isConnecting(device.address())) {
            BrailleDisplayLog.d(TAG, "It's waiting for result!");
            bondingDevice.set(null);
            internalConnect(device);
          }
          connectManagerCallback.onDeviceSeenOrUpdated(device);
        }

        @Override
        public void onUnBonded(BluetoothDevice device) {
          BrailleDisplayLog.d(TAG, "onUnBonded");
          // Pairing failed or was rejected. Without this, the display stayed "connecting" and
          // choosing it again did nothing.
          ConnectableDevice bonding = bondingDevice.get();
          if (bonding != null && bonding.address().equals(device.getAddress())) {
            BrailleDisplayLog.e(TAG, "Pairing with the braille display failed");
            bondingDevice.set(null);
            connectManagerCallback.onConnectFailure(
                bonding, ConnectStage.RFCOMM, new IOException("Pairing failed"));
          }
          connectManagerCallback.onDeviceDeleted(
              ConnectableBluetoothDevice.builder().setBluetoothDevice(device).build());
        }

        @Override
        public void onConnected(BluetoothDevice device) {
          BrailleDisplayLog.d(TAG, "onConnected");
          if (device.getBondState() != BluetoothDevice.BOND_BONDED) {
            BrailleDisplayLog.d(TAG, "device is not paired yet.");
            return;
          }
          // After initiating the Bluetooth pairing process with the createBond() function,
          // onConnected will come before prompting the user to confirm the pairing. Once the user
          // confirms, onBonded callback will signify successful pairing.
          if (!isConnectingOrConnected()) {
            connectManagerCallback.onDeviceSeenOrUpdated(
                ConnectableBluetoothDevice.builder().setBluetoothDevice(device).build());
          }
        }

        @Override
        public void onDisconnected(BluetoothDevice device) {
          BrailleDisplayLog.d(TAG, "onDisconnected");
          // The disconnected device might not be the current connected device.
          if (isConnectingOrConnected(device.getAddress())) {
            disconnect();
          }
        }

        @Override
        public void onHidHostConnected(BluetoothDevice device) {
          BrailleDisplayLog.d(TAG, "onHidHostConnected");
          // A display that was already paired is opened at once, often before its HID host has
          // connected, so every attempt fails. Retry now that it has.
          if (hidConnectorCallback != null
              && deviceConnection == null
              && isConnecting(device.getAddress())) {
            hidConnectorCallback.retryNow();
          }
        }

        @Override
        public void onUpdated(BluetoothDevice device) {
          BrailleDisplayLog.d(TAG, "onUpdated");
          connectManagerCallback.onDeviceSeenOrUpdated(
              ConnectableBluetoothDevice.builder().setBluetoothDevice(device).build());
        }
      };
}
