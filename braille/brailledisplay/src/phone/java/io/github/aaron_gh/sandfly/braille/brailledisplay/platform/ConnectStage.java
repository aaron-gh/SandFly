package io.github.aaron_gh.sandfly.braille.brailledisplay.platform;

/** Defines the various stages in a connection process. */
public enum ConnectStage {
  SERIAL,
  HID,
  RFCOMM,
  BRLTTY
}
