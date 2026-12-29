/*
 * Copyright (C) 2023 Google Inc.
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

package io.github.aaron_gh.sandfly.braille.brltty;

import static io.github.aaron_gh.sandfly.utils.BuildVersionUtils.isRobolectric;

import android.content.Context;
import android.os.SystemClock;
import android.util.Log;
import androidx.annotation.Nullable;
import androidx.annotation.VisibleForTesting;
import androidx.core.content.ContextCompat;
import io.github.aaron_gh.sandfly.braille.translate.TableLoader;
import io.github.aaron_gh.sandfly.braille.translate.liblouis.TranslateUtils;
import io.github.aaron_gh.sandfly.utils.BuildVersionUtils;
import io.github.aaron_gh.sandfly.proguard.UsedByNative;
import com.google.common.collect.ImmutableMap;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.BiPredicate;
import java.util.function.Predicate;

/** Handles the encoding of braille display packets by delegating to BRLTTY. */
public class BrlttyEncoder implements Encoder, TableLoader {

  /** A factory for Brltty. */
  public static class BrlttyFactory implements Factory {

    @Override
    public Encoder createEncoder(Context context, Callback callback) {
      return new BrlttyEncoder(context, callback);
    }
  }

  private static final String TAG = "BrlttyEncoder";
  private static final float START_TIMEOUT_FACTOR = 2f;
  private final Callback callback;
  private final Context context;
  private final File tablesDir;
  private final ExecutorService ioExecutor;
  private volatile FileState dataFileState = FileState.FILES_NOT_EXTRACTED;
  /** Gives the display's keys their commands; null until the display starts. */
  @Nullable private volatile RawKeyTracker rawKeys;

  private BrlttyEncoder(Context context, Callback callback) {
    this.context = context;
    this.callback = callback;
    this.ioExecutor = Executors.newSingleThreadExecutor();
    // Extract tables to device storage so we can read tables before device is unlocked after
    // reboot.
    if (BuildVersionUtils.isAtLeastN()) {
      context = ContextCompat.createDeviceProtectedStorageContext(context);
    }
    tablesDir = context.getDir("keytables", Context.MODE_PRIVATE);
    tablesDirPath = tablesDir.getPath();
    ensureDataFiles();
  }

  @Override
  public Optional<BrailleDisplayProperties> start(
      String deviceName, int vendorId, int prodId, boolean useHid, String parameters) {
    if (!isExtracted()) {
      return Optional.empty();
    }
    long momentStart = SystemClock.elapsedRealtime();
    DeviceInfo deviceInfo = SupportedDevicesHelper.getDeviceInfo(deviceName, useHid);
    if (deviceInfo == null) {
      deviceInfo = SupportedDevicesHelper.getDeviceInfoById(vendorId, prodId);
    }
    boolean result = initNative(context);
    if (!result) {
      Log.d(TAG, "init result failed");
      return Optional.empty();
    }
    final String driverCode = deviceInfo.driverCode();
    boolean success = startNative(driverCode, parameters, START_TIMEOUT_FACTOR);
    long elapsed = SystemClock.elapsedRealtime() - momentStart;
    Log.d(TAG, "brltty start took " + elapsed + " ms, driver: " + driverCode);

    if (success) {
      rawKeys = new RawKeyTracker(getKeyNamesNative(), getKeyMapNative(), getTextCellsNative());
      BrailleKeyBinding[] keyBindings = getFilteredKeyMap(deviceInfo.friendlyKeyNames());
      return Optional.of(
          new BrailleDisplayProperties(
              driverCode,
              getTextCellsNative(),
              getStatusCellsNative(),
              keyBindings,
              getFriendlyKeyNames(keyBindings, deviceInfo.friendlyKeyNames()),
              getTextRowsNative(),
              getTextColumnsNative(),
              getGraphicWidthNative(),
              getGraphicHeightNative(),
              hasBrailleKeyboardNative()));
    } else {
      return Optional.empty();
    }
  }

  @Override
  public void stop() {
    rawKeys = null;
    if (!isExtracted()) {
      return;
    }
    stopNative();
  }

  @Override
  public void consumePacketFromDevice(byte[] packet) {
    if (!isExtracted()) {
      return;
    }
    try {
      addBytesFromDeviceNative(packet, packet.length);
    } catch (IOException e) {
      // Do nothing.
    }
  }

  @Override
  public void writeBrailleDots(byte[] brailleDotBytes) {
    if (!isExtracted()) {
      return;
    }
    writeWindowNative(brailleDotBytes);
  }

  @Override
  public void writeStatusDots(byte[] brailleDotBytes) {
    if (!isExtracted()) {
      return;
    }
    writeStatusNative(brailleDotBytes);
  }

  @Override
  public void writeGraphic(byte[] pins, int width, int height) {
    if (!isExtracted()) {
      return;
    }
    writeGraphicNative(pins, width, height);
  }

  @Override
  public int readCommand() {
    if (!isExtracted()) {
      return -1;
    }
    RawKeyTracker tracker = rawKeys;
    while (true) {
      long now = SystemClock.uptimeMillis();
      if (tracker != null) {
        tracker.checkLongPress(now);
        int result = tracker.poll();
        if (result >= 0) {
          long delay = tracker.hasResults() ? 1 : tracker.longPressDelay(now);
          if (delay >= 0) {
            // More results, or held keys that repeat.
            callback.readAfterDelay((int) Math.max(1, delay));
          }
          return result;
        }
      }
      int command = readCommandNative();
      if (command < 0) {
        long delay = tracker == null ? -1 : tracker.longPressDelay(now);
        if (delay >= 0) {
          callback.readAfterDelay((int) Math.max(1, delay));
        }
        return -1;
      }
      int code = command & 0xFFFF;
      if (code != BrailleInputEvent.CMD_RAW_KEY_PRESS
          && code != BrailleInputEvent.CMD_RAW_KEY_RELEASE) {
        return command;
      }
      if (tracker != null) {
        int value = command >>> 16;
        boolean press = code == BrailleInputEvent.CMD_RAW_KEY_PRESS;
        if (Log.isLoggable(TAG, Log.VERBOSE)) {
          Log.v(TAG, (press ? "press " : "release ") + value + " " + tracker.nameOf(value));
        }
        tracker.onKey(value, press, now);
      }
    }
  }

  @Override
  public Predicate<String> getDeviceNameFilter() {
    return deviceName ->
        SupportedDevicesHelper.getDeviceInfo(deviceName, /* useHid= */ false) != null;
  }

  @Override
  public BiPredicate<Integer, Integer> getDeviceVendorProdIdFilter() {
    return (deviceVendorId, deviceProdId) ->
        SupportedDevicesHelper.getDeviceInfoById(deviceVendorId, deviceProdId) != null;
  }

  @Override
  public void ensureDataFiles() {
    if (dataFileState != FileState.FILES_NOT_EXTRACTED) {
      return;
    }
    // TODO: When the zip file is larger than a few kilobytes, detect if
    // the data was already extracted and don't do this every time the
    // service starts.
    if (isRobolectric()) {
      extractFiles();
    } else {
      ioExecutor.execute(this::extractFiles);
    }
  }

  @Override
  public boolean isExtracted() {
    return dataFileState == FileState.FILES_EXTRACTED;
  }

  private void extractFiles() {
    boolean loaded =
        TranslateUtils.extractTables(context.getResources(), R.raw.keytables, tablesDir);
    if (loaded) {
      dataFileState = FileState.FILES_EXTRACTED;
    } else {
      dataFileState = FileState.FILES_ERROR;
    }
  }

  private BrailleKeyBinding[] getFilteredKeyMap(ImmutableMap<String, Integer> friendlyKeyNames) {
    BrailleKeyBinding[] fullKeyMap = getKeyMapNative();
    List<BrailleKeyBinding> arrayList = new ArrayList<>();
    for (BrailleKeyBinding binding : fullKeyMap) {
      if (hasAllFriendlyKeyNames(binding, friendlyKeyNames)) {
        arrayList.add(binding);
      }
    }
    return arrayList.toArray(new BrailleKeyBinding[0]);
  }

  private boolean hasAllFriendlyKeyNames(
      BrailleKeyBinding binding, ImmutableMap<String, Integer> friendlyKeyNames) {
    for (String key : binding.getKeyNames()) {
      if (!friendlyKeyNames.containsKey(key)) {
        return false;
      }
    }
    return true;
  }

  private Map<String, String> getFriendlyKeyNames(
      BrailleKeyBinding[] bindings, ImmutableMap<String, Integer> friendlyKeyNames) {
    Map<String, String> result = new HashMap<>();
    for (BrailleKeyBinding binding : bindings) {
      for (String key : binding.getKeyNames()) {
        Integer resId = friendlyKeyNames.get(key);
        if (resId != null) {
          result.put(key, context.getString(resId));
        } else {
          result.put(key, key);
        }
      }
    }
    return result;
  }

  /** This field is accessed by native BrlttyWrapper. */
  @UsedByNative("BrlttyWrapper.c")
  private final String tablesDirPath;

  /** This method is invoked by native BrlttyWrapper. */
  @UsedByNative("BrlttyWrapper.c")
  private boolean sendBytesToDevice(byte[] command) {
    callback.sendPacketToDevice(command);
    return true;
  }

  /** This method is invoked by native BrlttyWrapper. */
  @UsedByNative("BrlttyWrapper.c")
  @VisibleForTesting
  public void readDelayed(long delayMillis) {
    callback.readAfterDelay((int) delayMillis);
  }

  // Native methods

  private native boolean initNative(Context context);

  private native boolean startNative(String driverCode, String brailleDevice, float timeoutFactor);

  private native void stopNative();

  private native boolean writeWindowNative(byte[] pattern);

  private native int readCommandNative();

  private native void addBytesFromDeviceNative(byte[] bytes, int size) throws IOException;

  private native List<BluetoothDeviceEntry> getBluetoothDriverTableNative();

  private native List<UsbDeviceEntry> getUsbDriverTableNative();

  private native BrailleKeyBinding[] getKeyMapNative();

  private native int getTextCellsNative();

  private native int getStatusCellsNative();

  private native int getTextRowsNative();

  private native boolean hasBrailleKeyboardNative();

  private native String[] getKeyNamesNative();

  private native int getTextColumnsNative();

  private native int getGraphicWidthNative();

  private native int getGraphicHeightNative();

  private native boolean writeStatusNative(byte[] pattern);

  private native boolean writeGraphicNative(byte[] pins, int width, int height);

  private static native void classInitNative();

  static {
    if (!isRobolectric()) {
      System.loadLibrary("brlttywrap");
      classInitNative();
    }
  }
}
