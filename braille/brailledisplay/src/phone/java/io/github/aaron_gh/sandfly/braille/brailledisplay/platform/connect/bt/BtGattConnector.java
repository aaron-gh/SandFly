package io.github.aaron_gh.sandfly.braille.brailledisplay.platform.connect.bt;

import android.annotation.SuppressLint;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCallback;
import android.bluetooth.BluetoothGattCharacteristic;
import android.bluetooth.BluetoothGattDescriptor;
import android.bluetooth.BluetoothGattService;
import android.bluetooth.BluetoothProfile;
import android.bluetooth.BluetoothStatusCodes;
import android.content.Context;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import io.github.aaron_gh.sandfly.braille.brailledisplay.BrailleDisplayLog;
import io.github.aaron_gh.sandfly.braille.brailledisplay.platform.connect.Connector;
import io.github.aaron_gh.sandfly.braille.brailledisplay.platform.connect.D2dConnection;
import io.github.aaron_gh.sandfly.braille.brailledisplay.platform.connect.device.ConnectableBluetoothDevice;
import io.github.aaron_gh.sandfly.braille.brailledisplay.platform.connect.device.ConnectableDevice;
import java.io.IOException;
import java.util.Arrays;
import java.util.UUID;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

/**
 * Connects to a braille display through a Bluetooth LE serial service (GATT), for displays such as
 * the Dot Pad that have neither a serial port profile nor HID. The bytes that BRLTTY sends and
 * receives pass through one write and one notify characteristic.
 */
@SuppressLint("MissingPermission")
public class BtGattConnector extends Connector {
  private static final String TAG = "BtGattConnector";

  /** Microchip transparent UART service, used by the Dot Pad. */
  static final UUID SERVICE_UUID = UUID.fromString("49535343-fe7d-4ae5-8fa9-9fafd205e455");

  static final UUID NOTIFY_UUID = UUID.fromString("49535343-1e4d-4bd9-ba61-23c647249616");
  static final UUID WRITE_UUID = UUID.fromString("49535343-8841-43f4-a8d4-ecbe34729bb3");
  private static final UUID CLIENT_CONFIG_UUID =
      UUID.fromString("00002902-0000-1000-8000-00805f9b34fb");

  private static final Pattern NAME_PATTERN = Pattern.compile("DotPad", Pattern.CASE_INSENSITIVE);
  private static final int REQUESTED_MTU = 247;
  private static final long WRITE_TIMEOUT_MS = 2000;

  private final Context context;
  private final Handler mainHandler = new Handler(Looper.getMainLooper());
  private volatile BluetoothGatt gatt;
  private GattConnection connection;
  private boolean delivered;
  private boolean failed;

  public BtGattConnector(Context context, ConnectableDevice device, Connector.Callback callback) {
    super(device, callback);
    this.context = context.getApplicationContext();
  }

  /** Whether the device is a display that connects through the Bluetooth LE serial service. */
  public static boolean isGattDisplay(ConnectableDevice device) {
    if (!(device instanceof ConnectableBluetoothDevice)) {
      return false;
    }
    String name = device.name();
    return name != null && NAME_PATTERN.matcher(name).lookingAt();
  }

  @Override
  public void connect() {
    BluetoothDevice bluetoothDevice = ((ConnectableBluetoothDevice) getDevice()).bluetoothDevice();
    BrailleDisplayLog.d(TAG, "connectGatt");
    gatt =
        bluetoothDevice.connectGatt(
            context, /* autoConnect= */ false, gattCallback, BluetoothDevice.TRANSPORT_LE);
    if (gatt == null) {
      fail(new IOException("connectGatt failed"));
    }
  }

  @Override
  public void disconnect() {
    mainHandler.removeCallbacksAndMessages(null);
    if (connection != null) {
      connection.shutdown();
      connection = null;
    }
    closeGatt();
  }

  private void closeGatt() {
    if (gatt != null) {
      gatt.disconnect();
      gatt.close();
      gatt = null;
    }
  }

  private void fail(Exception exception) {
    mainHandler.post(
        () -> {
          if (failed) {
            return;
          }
          failed = true;
          if (delivered) {
            if (connection != null) {
              connection.onFatalError(exception);
            }
          } else {
            closeGatt();
            getConnectorCallback().onConnectFailure(getDevice(), exception);
          }
        });
  }

  private final BluetoothGattCallback gattCallback =
      new BluetoothGattCallback() {
        @Override
        public void onConnectionStateChange(BluetoothGatt gatt, int status, int newState) {
          BrailleDisplayLog.d(TAG, "onConnectionStateChange " + status + " " + newState);
          if (status != BluetoothGatt.GATT_SUCCESS
              || newState == BluetoothProfile.STATE_DISCONNECTED) {
            fail(new IOException("GATT disconnected: " + status));
          } else if (newState == BluetoothProfile.STATE_CONNECTED) {
            if (!gatt.requestMtu(REQUESTED_MTU) && !gatt.discoverServices()) {
              fail(new IOException("discoverServices failed"));
            }
          }
        }

        @Override
        public void onMtuChanged(BluetoothGatt gatt, int mtu, int status) {
          BrailleDisplayLog.d(TAG, "onMtuChanged " + mtu + " " + status);
          if (status == BluetoothGatt.GATT_SUCCESS) {
            payloadSize = Math.max(20, mtu - 3);
          }
          if (!gatt.discoverServices()) {
            fail(new IOException("discoverServices failed"));
          }
        }

        @Override
        public void onServicesDiscovered(BluetoothGatt gatt, int status) {
          BluetoothGattService service = gatt.getService(SERVICE_UUID);
          if (status != BluetoothGatt.GATT_SUCCESS || service == null) {
            fail(new IOException("Serial service not found"));
            return;
          }
          BluetoothGattCharacteristic notify = service.getCharacteristic(NOTIFY_UUID);
          BluetoothGattCharacteristic write = service.getCharacteristic(WRITE_UUID);
          if (notify == null || write == null) {
            fail(new IOException("Serial characteristics not found"));
            return;
          }
          writeCharacteristic = write;
          gatt.setCharacteristicNotification(notify, true);
          BluetoothGattDescriptor descriptor = notify.getDescriptor(CLIENT_CONFIG_UUID);
          if (descriptor == null) {
            deliver(gatt);
            return;
          }
          boolean started;
          if (Build.VERSION.SDK_INT >= 33) {
            started =
                gatt.writeDescriptor(descriptor, BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE)
                    == BluetoothStatusCodes.SUCCESS;
          } else {
            descriptor.setValue(BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE);
            started = gatt.writeDescriptor(descriptor);
          }
          if (!started) {
            fail(new IOException("Notifications not enabled"));
          }
        }

        @Override
        public void onDescriptorWrite(
            BluetoothGatt gatt, BluetoothGattDescriptor descriptor, int status) {
          if (status != BluetoothGatt.GATT_SUCCESS) {
            fail(new IOException("Notifications not enabled: " + status));
            return;
          }
          deliver(gatt);
        }

        @Override
        public void onCharacteristicChanged(
            BluetoothGatt gatt, BluetoothGattCharacteristic characteristic, byte[] value) {
          received(characteristic, value);
        }

        @Override
        @SuppressWarnings("deprecation")
        public void onCharacteristicChanged(
            BluetoothGatt gatt, BluetoothGattCharacteristic characteristic) {
          if (Build.VERSION.SDK_INT < 33) {
            received(characteristic, characteristic.getValue());
          }
        }

        @Override
        public void onCharacteristicWrite(
            BluetoothGatt gatt, BluetoothGattCharacteristic characteristic, int status) {
          writeDone.release();
        }
      };

  private volatile int payloadSize = 20;
  private volatile BluetoothGattCharacteristic writeCharacteristic;
  private final Semaphore writeDone = new Semaphore(0);

  private void received(BluetoothGattCharacteristic characteristic, byte[] value) {
    if (value == null || !NOTIFY_UUID.equals(characteristic.getUuid())) {
      return;
    }
    GattConnection current = connection;
    if (current != null) {
      current.onReceived(value);
    }
  }

  private void deliver(BluetoothGatt gatt) {
    mainHandler.post(
        () -> {
          if (delivered || failed || this.gatt != gatt) {
            return;
          }
          delivered = true;
          connection = new GattConnection();
          getConnectorCallback().onConnectSuccess(connection);
        });
  }

  /** Sends bytes in pieces that fit one write, waiting for each write to finish. */
  @SuppressWarnings("deprecation")
  private boolean write(byte[] packet) {
    BluetoothGatt currentGatt = gatt;
    BluetoothGattCharacteristic characteristic = writeCharacteristic;
    if (currentGatt == null || characteristic == null) {
      return false;
    }
    boolean noResponse =
        (characteristic.getProperties() & BluetoothGattCharacteristic.PROPERTY_WRITE_NO_RESPONSE)
            != 0;
    int writeType =
        noResponse
            ? BluetoothGattCharacteristic.WRITE_TYPE_NO_RESPONSE
            : BluetoothGattCharacteristic.WRITE_TYPE_DEFAULT;
    int size = payloadSize;
    for (int offset = 0; offset < packet.length; offset += size) {
      byte[] piece = Arrays.copyOfRange(packet, offset, Math.min(packet.length, offset + size));
      writeDone.drainPermits();
      boolean started;
      if (Build.VERSION.SDK_INT >= 33) {
        started =
            currentGatt.writeCharacteristic(characteristic, piece, writeType)
                == BluetoothStatusCodes.SUCCESS;
      } else {
        characteristic.setWriteType(writeType);
        characteristic.setValue(piece);
        started = currentGatt.writeCharacteristic(characteristic);
      }
      if (!started) {
        return false;
      }
      try {
        if (!writeDone.tryAcquire(WRITE_TIMEOUT_MS, TimeUnit.MILLISECONDS)) {
          return false;
        }
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
        return false;
      }
    }
    return true;
  }

  /** The open connection. */
  private class GattConnection implements D2dConnection {
    private volatile Callback callback;
    private volatile boolean shutdown;

    @Override
    public void open(Callback callback) {
      this.callback = callback;
    }

    void onReceived(byte[] bytes) {
      Callback current = callback;
      if (current != null && !shutdown) {
        current.onPacketArrived(bytes.clone());
        current.onRead();
      }
    }

    void onFatalError(Exception exception) {
      Callback current = callback;
      if (current != null && !shutdown) {
        shutdown = true;
        current.onFatalError(exception);
      }
    }

    @Override
    public void sendOutgoingPacket(byte[] packet) {
      if (shutdown) {
        return;
      }
      if (!write(packet)) {
        fail(new IOException("GATT write failed"));
      }
    }

    @Override
    public void shutdown() {
      shutdown = true;
      mainHandler.post(BtGattConnector.this::closeGatt);
    }

    @Override
    public ConnectableDevice getDevice() {
      return BtGattConnector.this.getDevice();
    }
  }
}
