package io.github.aaron_gh.sandfly.braille.brailledisplay.controller;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class TactilePictureTest {

  private static int[] picture(int width, int height, int left, int top, int size, int shade) {
    int[] luminance = new int[width * height];
    java.util.Arrays.fill(luminance, 255 - shade);
    for (int y = top; y < top + size; y++) {
      for (int x = left; x < left + size; x++) {
        luminance[y * width + x] = shade;
      }
    }
    return luminance;
  }

  private static int raised(byte[] pins) {
    int count = 0;
    for (byte pin : pins) {
      count += pin;
    }
    return count;
  }

  @Test
  public void raisesASmallDarkShape() {
    byte[] pins = TactilePicture.toPins(picture(10, 10, 2, 2, 3, 0), 10, 10);
    assertEquals(9, raised(pins));
    assertEquals(1, pins[2 * 10 + 2]);
    assertEquals(0, pins[0]);
  }

  @Test
  public void raisesALightShapeOnADarkBackground() {
    byte[] pins = TactilePicture.toPins(picture(10, 10, 2, 2, 3, 255), 10, 10);
    assertEquals(9, raised(pins));
    assertEquals(1, pins[3 * 10 + 3]);
  }

  @Test
  public void raisesOnlyTheOutlineOfALargeShape() {
    byte[] pins = TactilePicture.toPins(picture(10, 10, 1, 1, 7, 0), 10, 10);
    // A 7 by 7 square covers 49% of the area: its 24 edge pins are raised, not the 25 inside.
    assertEquals(24, raised(pins));
    assertEquals(0, pins[4 * 10 + 4]);
  }

  @Test
  public void raisesNothingOnAPlainPicture() {
    int[] luminance = new int[100];
    java.util.Arrays.fill(luminance, 128);
    assertEquals(0, raised(TactilePicture.toPins(luminance, 10, 10)));
  }
}
