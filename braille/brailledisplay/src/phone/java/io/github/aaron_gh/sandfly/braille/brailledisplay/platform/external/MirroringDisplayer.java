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
package io.github.aaron_gh.sandfly.braille.brailledisplay.platform.external;

import io.github.aaron_gh.sandfly.braille.brailledisplay.platform.DisplayerInterface;
import io.github.aaron_gh.sandfly.braille.brltty.BrailleDisplayProperties;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * The display in use, with displays from other apps that show the same cells. Each mirror shows as
 * many of the cells as it has. The display in use gives the number of cells, the status cells and
 * the graphic area.
 */
final class MirroringDisplayer implements DisplayerInterface {
  private final DisplayerInterface primary;
  private final Set<DisplayerInterface> mirrors = new LinkedHashSet<>();
  private byte[] lastCells = new byte[0];

  MirroringDisplayer(DisplayerInterface primary) {
    this.primary = primary;
  }

  /** Shows the cells on {@code mirror} too, from now on, starting with the cells shown now. */
  void addMirror(DisplayerInterface mirror) {
    if (mirrors.add(mirror) && lastCells.length > 0) {
      mirror.writeBrailleDots(fit(lastCells, mirror));
    }
  }

  void removeMirror(DisplayerInterface mirror) {
    mirrors.remove(mirror);
  }

  boolean hasMirror(DisplayerInterface mirror) {
    return mirrors.contains(mirror);
  }

  @Override
  public BrailleDisplayProperties getDeviceProperties() {
    return primary.getDeviceProperties();
  }

  @Override
  public boolean isDisplayReady() {
    return primary.isDisplayReady();
  }

  @Override
  public void writeBrailleDots(byte[] brailleDotBytes) {
    lastCells = brailleDotBytes.clone();
    primary.writeBrailleDots(brailleDotBytes);
    for (DisplayerInterface mirror : mirrors) {
      mirror.writeBrailleDots(fit(brailleDotBytes, mirror));
    }
  }

  @Override
  public void writeStatusDots(byte[] brailleDotBytes) {
    primary.writeStatusDots(brailleDotBytes);
  }

  @Override
  public void writeGraphic(byte[] pins, int width, int height) {
    primary.writeGraphic(pins, width, height);
  }

  /** The cells cut or filled with blank cells to the number of cells of {@code mirror}. */
  static byte[] fit(byte[] cells, DisplayerInterface mirror) {
    return Arrays.copyOf(cells, mirror.getDeviceProperties().getNumTextCells());
  }
}
