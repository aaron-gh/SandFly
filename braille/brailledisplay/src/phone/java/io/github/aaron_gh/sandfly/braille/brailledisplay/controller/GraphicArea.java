package io.github.aaron_gh.sandfly.braille.brailledisplay.controller;

import android.accessibilityservice.AccessibilityService;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Rect;
import android.hardware.HardwareBuffer;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.view.Display;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import io.github.aaron_gh.sandfly.braille.brailledisplay.BrailleDisplayLog;
import io.github.aaron_gh.sandfly.braille.brailledisplay.platform.DisplayerInterface;
import io.github.aaron_gh.sandfly.braille.common.BrailleUserPreferences;
import java.util.function.Supplier;

/** Fills the pin graphic area of a Dot Pad with text rows or a picture of the focused item. */
final class GraphicArea {
  private static final String TAG = "GraphicArea";
  private static final long CAPTURE_DELAY_MS = 600;
  private static final long RETRY_DELAY_MS = 1000;

  private final Context context;
  private final Supplier<AccessibilityService> service;
  private final Supplier<AccessibilityNodeInfoCompat> focus;
  private final Handler handler = new Handler(Looper.getMainLooper());
  private final Runnable capture = () -> capture(/* retry= */ true);

  @Nullable private DisplayerInterface displayer;
  @Nullable private DisplayLayout layout;
  @Nullable private byte[] lastRows;
  private int generation;

  GraphicArea(
      Context context,
      Supplier<AccessibilityService> service,
      Supplier<AccessibilityNodeInfoCompat> focus) {
    this.context = context;
    this.service = service;
    this.focus = focus;
  }

  void start(DisplayerInterface displayer, DisplayLayout layout) {
    this.displayer = displayer;
    this.layout = layout;
    lastRows = null;
  }

  void stop() {
    handler.removeCallbacksAndMessages(null);
    generation++;
    displayer = null;
    layout = null;
    lastRows = null;
  }

  private boolean showsPicture() {
    return layout != null
        && layout.hasGraphicArea()
        && BrailleUserPreferences.readGraphicArea(context)
        == BrailleUserPreferences.GraphicArea.FOCUSED_IMAGE;
  }

  /** The text rows after the braille line changed. */
  void onRows(byte[] rows) {
    lastRows = rows;
    if (displayer != null && !showsPicture()) {
      displayer.writeBrailleDots(rows);
    }
  }

  /** The content on the braille line changed, perhaps to another item. */
  void onContentChanged() {
    if (displayer != null && showsPicture()) {
      handler.removeCallbacks(capture);
      handler.postDelayed(capture, CAPTURE_DELAY_MS);
    }
  }

  /** The setting for what the area shows changed. */
  void onSettingChanged() {
    if (displayer == null) {
      return;
    }
    handler.removeCallbacks(capture);
    generation++;
    if (showsPicture()) {
      handler.post(capture);
    } else if (lastRows != null) {
      displayer.writeBrailleDots(lastRows);
    }
  }

  private void capture(boolean retry) {
    DisplayerInterface target = displayer;
    DisplayLayout currentLayout = layout;
    if (target == null || currentLayout == null || !showsPicture()) {
      return;
    }
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
      writeBlank(target, currentLayout);
      return;
    }
    AccessibilityService accessibilityService = service.get();
    AccessibilityNodeInfoCompat node = focus.get();
    if (accessibilityService == null || node == null) {
      writeBlank(target, currentLayout);
      return;
    }
    Rect bounds = new Rect();
    node.getBoundsInScreen(bounds);
    if (bounds.isEmpty()) {
      writeBlank(target, currentLayout);
      return;
    }
    takeScreenshot(accessibilityService, bounds, ++generation, retry);
  }

  @RequiresApi(Build.VERSION_CODES.R)
  private void takeScreenshot(
      AccessibilityService accessibilityService, Rect bounds, int request, boolean retry) {
    try {
      accessibilityService.takeScreenshot(
          Display.DEFAULT_DISPLAY,
          accessibilityService.getMainExecutor(),
          new AccessibilityService.TakeScreenshotCallback() {
            @Override
            public void onSuccess(AccessibilityService.ScreenshotResult result) {
              HardwareBuffer buffer = result.getHardwareBuffer();
              try {
                if (request != generation) {
                  return;
                }
                Bitmap hardware = Bitmap.wrapHardwareBuffer(buffer, result.getColorSpace());
                if (hardware == null) {
                  return;
                }
                Bitmap copy;
                try {
                  copy = hardware.copy(Bitmap.Config.ARGB_8888, /* isMutable= */ false);
                } finally {
                  hardware.recycle();
                }
                if (copy != null) {
                  try {
                    showPicture(copy, bounds);
                  } finally {
                    copy.recycle();
                  }
                }
              } catch (RuntimeException | OutOfMemoryError e) {
                BrailleDisplayLog.w(TAG, "Could not use the screenshot: " + e);
              } finally {
                buffer.close();
              }
            }

            @Override
            public void onFailure(int errorCode) {
              BrailleDisplayLog.w(TAG, "Screenshot failed: " + errorCode);
              if (retry && request == generation) {
                handler.postDelayed(() -> capture(/* retry= */ false), RETRY_DELAY_MS);
              }
            }
          });
    } catch (RuntimeException e) {
      BrailleDisplayLog.w(TAG, "Screenshot not taken: " + e);
    }
  }

  private void showPicture(Bitmap screen, Rect bounds) {
    DisplayerInterface target = displayer;
    DisplayLayout currentLayout = layout;
    if (target == null || currentLayout == null) {
      return;
    }
    Rect crop = new Rect(bounds);
    if (!crop.intersect(0, 0, screen.getWidth(), screen.getHeight())) {
      writeBlank(target, currentLayout);
      return;
    }
    int width = currentLayout.graphicWidth;
    int height = currentLayout.graphicHeight;
    double scale = Math.min((double) width / crop.width(), (double) height / crop.height());
    int scaledWidth = Math.max(1, Math.min(width, (int) Math.round(crop.width() * scale)));
    int scaledHeight = Math.max(1, Math.min(height, (int) Math.round(crop.height() * scale)));
    Bitmap cropped =
        Bitmap.createBitmap(screen, crop.left, crop.top, crop.width(), crop.height());
    Bitmap scaled = Bitmap.createScaledBitmap(cropped, scaledWidth, scaledHeight, true);
    int[] pixels = new int[scaledWidth * scaledHeight];
    scaled.getPixels(pixels, 0, scaledWidth, 0, 0, scaledWidth, scaledHeight);
    if (scaled != cropped) {
      scaled.recycle();
    }
    if (cropped != screen) {
      cropped.recycle();
    }
    int[] luminance = new int[scaledWidth * scaledHeight];
    for (int i = 0; i < pixels.length; i++) {
      int color = pixels[i];
      int r = (color >> 16) & 0xff;
      int g = (color >> 8) & 0xff;
      int b = color & 0xff;
      luminance[i] = (r * 299 + g * 587 + b * 114) / 1000;
    }
    byte[] picture = TactilePicture.toPins(luminance, scaledWidth, scaledHeight);
    byte[] pins = new byte[width * height];
    int left = (width - scaledWidth) / 2;
    int top = (height - scaledHeight) / 2;
    for (int y = 0; y < scaledHeight; y++) {
      System.arraycopy(picture, y * scaledWidth, pins, (top + y) * width + left, scaledWidth);
    }
    target.writeGraphic(pins, width, height);
  }

  private static void writeBlank(DisplayerInterface target, DisplayLayout layout) {
    target.writeGraphic(
        new byte[layout.graphicWidth * layout.graphicHeight],
        layout.graphicWidth,
        layout.graphicHeight);
  }
}
