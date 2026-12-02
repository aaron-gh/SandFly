package io.github.aaron_gh.sandfly.braille.brltty.device;

import io.github.aaron_gh.sandfly.braille.brltty.DeviceInfo;

/** Interface for finding a device info by device name or vendor and product IDs. */
public interface Finder {
  DeviceInfo match(String deviceName);

  DeviceInfo matchById(int vendorId, int prodId);
}
