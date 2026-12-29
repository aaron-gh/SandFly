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

package io.github.aaron_gh.sandfly.braille.brltty;

import android.os.Parcel;
import android.os.Parcelable;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/** Properties retrieved from the remote braille display. */
public class BrailleDisplayProperties implements Parcelable {
  private final String driverCode;
  private final int numTextCells;
  private final int numStatusCells;
  private final BrailleKeyBinding[] keyBindings;
  private final Map<String, String> friendlyKeyNames;
  private final int textRows;
  private final int textColumns;
  private final int graphicWidth;
  private final int graphicHeight;
  private final boolean brailleKeyboard;

  public BrailleDisplayProperties(
      String driverCode,
      int numTextCells,
      int numStatusCells,
      BrailleKeyBinding[] keyBindings,
      Map<String, String> friendlyKeyNames) {
    this(
        driverCode,
        numTextCells,
        numStatusCells,
        keyBindings,
        friendlyKeyNames,
        /* textRows= */ 1,
        /* textColumns= */ numTextCells,
        /* graphicWidth= */ 0,
        /* graphicHeight= */ 0,
        /* brailleKeyboard= */ true);
  }

  /**
   * Properties of a display that may have several rows of text cells, and a pin graphic area where
   * the text rows are drawn.
   */
  public BrailleDisplayProperties(
      String driverCode,
      int numTextCells,
      int numStatusCells,
      BrailleKeyBinding[] keyBindings,
      Map<String, String> friendlyKeyNames,
      int textRows,
      int textColumns,
      int graphicWidth,
      int graphicHeight,
      boolean brailleKeyboard) {
    this.brailleKeyboard = brailleKeyboard;
    this.textRows = Math.max(1, textRows);
    this.textColumns = textColumns > 0 ? textColumns : numTextCells;
    this.graphicWidth = graphicWidth;
    this.graphicHeight = graphicHeight;
    this.numTextCells = numTextCells;
    this.numStatusCells = numStatusCells;
    this.keyBindings = keyBindings;
    this.friendlyKeyNames = friendlyKeyNames;
    this.driverCode = driverCode;
  }

  private BrailleDisplayProperties(Parcel in) {
    driverCode = in.readString();
    numTextCells = in.readInt();
    numStatusCells = in.readInt();
    keyBindings = in.createTypedArray(BrailleKeyBinding.CREATOR);
    int size = in.readInt();
    Map<String, String> names = new HashMap<>();
    for (int i = 0; i < size; ++i) {
      names.put(in.readString(), in.readString());
    }
    friendlyKeyNames = Collections.unmodifiableMap(names);
    textRows = in.readInt();
    textColumns = in.readInt();
    graphicWidth = in.readInt();
    graphicHeight = in.readInt();
    brailleKeyboard = in.readInt() != 0;
  }

  /**
   * Returns the number of cells on the main display intended for display of text or other content.
   */
  public int getNumTextCells() {
    return numTextCells;
  }

  /**
   * Returns the number of status cells that are separated from the main display. This value will be
   * {@code 0} for displays without any separate status cells.
   */
  public int getNumStatusCells() {
    return numStatusCells;
  }

  /** Returns the number of rows of text cells. */
  public int getTextRows() {
    return textRows;
  }

  /** Returns the number of text cells in each row. */
  public int getTextColumns() {
    return textColumns;
  }

  /** Returns the width in pins of the pin graphic area, or {@code 0} if there is none. */
  public int getGraphicWidth() {
    return graphicWidth;
  }

  /** Returns the height in pins of the pin graphic area, or {@code 0} if there is none. */
  public int getGraphicHeight() {
    return graphicHeight;
  }

  /** Returns the list of key bindings for this display. */
  /** Returns whether the display has braille keyboard keys, which run the Space chords. */
  public boolean hasBrailleKeyboard() {
    return brailleKeyboard;
  }

  public BrailleKeyBinding[] getKeyBindings() {
    return keyBindings;
  }

  /**
   * Returns an unmodifiable map mapping key names in {@link BrailleKeyBinding} objects to localized
   * user-friendly key names.
   */
  public Map<String, String> getFriendlyKeyNames() {
    return friendlyKeyNames;
  }

  /** Returns the name of the display. */
  public String getDriverCode() {
    return driverCode;
  }

  @Override
  public String toString() {
    return String.format(
        "BrailleDisplayProperties [numTextCells: %d, numStatusCells: %d, "
            + "keyBindings: %d], driverCode: %s, rows: %d, columns: %d, graphic: %dx%d",
        numTextCells,
        numStatusCells,
        keyBindings.length,
        driverCode,
        textRows,
        textColumns,
        graphicWidth,
        graphicHeight);
  }

  // For Parcelable support.

  public static final Creator<BrailleDisplayProperties> CREATOR =
      new Creator<BrailleDisplayProperties>() {
        @Override
        public BrailleDisplayProperties createFromParcel(Parcel in) {
          return new BrailleDisplayProperties(in);
        }

        @Override
        public BrailleDisplayProperties[] newArray(int size) {
          return new BrailleDisplayProperties[size];
        }
      };

  @Override
  public int describeContents() {
    return 0;
  }

  @Override
  public void writeToParcel(Parcel out, int flags) {
    out.writeString(driverCode);
    out.writeInt(numTextCells);
    out.writeInt(numStatusCells);
    out.writeTypedArray(keyBindings, flags);
    out.writeInt(friendlyKeyNames.size());
    for (Map.Entry<String, String> entry : friendlyKeyNames.entrySet()) {
      out.writeString(entry.getKey());
      out.writeString(entry.getValue());
    }
    out.writeInt(textRows);
    out.writeInt(textColumns);
    out.writeInt(graphicWidth);
    out.writeInt(graphicHeight);
    out.writeInt(brailleKeyboard ? 1 : 0);
  }
}
