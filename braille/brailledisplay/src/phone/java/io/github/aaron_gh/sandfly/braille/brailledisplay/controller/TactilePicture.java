package io.github.aaron_gh.sandfly.braille.brailledisplay.controller;

/**
 * Turns a greyscale picture into raised pins. The pixels on the less common side of an automatic
 * light/dark threshold are the picture; when they still cover much of the area, only their outline
 * is raised.
 */
public final class TactilePicture {
  /** Above this share of raised pins, only outlines are raised. */
  static final double OUTLINE_SHARE = 0.35;

  private TactilePicture() {}

  /**
   * Returns one byte per pin, 1 for raised, row by row.
   *
   * @param luminance values 0 to 255, row by row, {@code width * height} of them
   */
  public static byte[] toPins(int[] luminance, int width, int height) {
    byte[] pins = new byte[width * height];
    if (luminance.length < width * height || width <= 0 || height <= 0) {
      return pins;
    }
    int threshold = otsuThreshold(luminance, width * height);
    int dark = 0;
    for (int i = 0; i < width * height; i++) {
      if (luminance[i] <= threshold) {
        dark++;
      }
    }
    if (dark == 0 || dark == width * height) {
      return pins;
    }
    boolean raiseDark = dark <= width * height - dark;
    boolean[] foreground = new boolean[width * height];
    int raised = 0;
    for (int i = 0; i < width * height; i++) {
      foreground[i] = (luminance[i] <= threshold) == raiseDark;
      if (foreground[i]) {
        raised++;
      }
    }
    boolean outline = raised > OUTLINE_SHARE * width * height;
    for (int y = 0; y < height; y++) {
      for (int x = 0; x < width; x++) {
        int i = y * width + x;
        if (!foreground[i]) {
          continue;
        }
        if (!outline || isEdge(foreground, width, height, x, y)) {
          pins[i] = 1;
        }
      }
    }
    return pins;
  }

  private static boolean isEdge(boolean[] foreground, int width, int height, int x, int y) {
    return !isForeground(foreground, width, height, x - 1, y)
        || !isForeground(foreground, width, height, x + 1, y)
        || !isForeground(foreground, width, height, x, y - 1)
        || !isForeground(foreground, width, height, x, y + 1);
  }

  private static boolean isForeground(boolean[] foreground, int width, int height, int x, int y) {
    if (x < 0 || y < 0 || x >= width || y >= height) {
      return false;
    }
    return foreground[y * width + x];
  }

  /** The threshold that best separates light from dark pixels (Otsu's method). */
  static int otsuThreshold(int[] luminance, int count) {
    int[] histogram = new int[256];
    long sum = 0;
    for (int i = 0; i < count; i++) {
      int value = Math.max(0, Math.min(255, luminance[i]));
      histogram[value]++;
      sum += value;
    }
    long sumBelow = 0;
    int weightBelow = 0;
    double best = -1;
    int threshold = 127;
    for (int t = 0; t < 256; t++) {
      weightBelow += histogram[t];
      if (weightBelow == 0) {
        continue;
      }
      int weightAbove = count - weightBelow;
      if (weightAbove == 0) {
        break;
      }
      sumBelow += (long) t * histogram[t];
      double meanBelow = (double) sumBelow / weightBelow;
      double meanAbove = (double) (sum - sumBelow) / weightAbove;
      double between = (double) weightBelow * weightAbove * (meanBelow - meanAbove) * (meanBelow - meanAbove);
      if (between > best) {
        best = between;
        threshold = t;
      }
    }
    return threshold;
  }
}
