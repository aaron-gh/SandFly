/*
 * Copyright (C) 2020 Google Inc.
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

package io.github.aaron_gh.sandfly.screenreader.quickmenu;

import android.content.Context;
import android.graphics.PixelFormat;
import android.os.Handler;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup.LayoutParams;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityManager;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import io.github.aaron_gh.sandfly.screenreader.Feedback.SandFlyUI;
import io.github.aaron_gh.sandfly.screenreader.R;
import io.github.aaron_gh.sandfly.utils.FeatureSupport;
import io.github.aaron_gh.sandfly.utils.widget.SimpleOverlay;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.Set;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * An non-focusable overlay window to show what quick menu item or action is changed. The focus
 * shouldn't be changed while the overlay is showing or hiding.
 */
public class QuickMenuOverlay extends SimpleOverlay {

  // The same timeout as Snackbar by default (SnackbarManager.LONG_DURATION_MS).
  private static final int SHOWING_TIME_MS = 2750;

  // The overlays on screen, which screenshots leave out. Main thread only.
  private static final Set<QuickMenuOverlay> shown = new LinkedHashSet<>();
  private final Context context;
  private final Handler handler = new Handler();
  private final LinearLayout overlay;
  private TextView settingText;
  private ImageView leftIcon;
  private ImageView rightIcon;
  private final Runnable hideOverlay = this::hide;
  protected @Nullable SandFlyUI sandFlyUi;
  private boolean supported = true;

  public QuickMenuOverlay(Context context, int layoutResId) {
    super(context);
    this.context = context;

    LayoutInflater layoutInflater =
        (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
    overlay = (LinearLayout) layoutInflater.inflate(layoutResId, null);
    initializeOverlay();
  }

  public void show(boolean showIcon) {
    SandFlyUI sandFlyUi = this.sandFlyUi;
    if (!supported || sandFlyUi == null || TextUtils.isEmpty(sandFlyUi.message())) {
      return;
    }

    setContentView(overlay);
    settingText.setText(sandFlyUi.message());
    if (showIcon) {
      leftIcon.setVisibility(View.VISIBLE);
      rightIcon.setVisibility(View.VISIBLE);
    } else {
      leftIcon.setVisibility(View.GONE);
      rightIcon.setVisibility(View.GONE);
    }

    if (isShowing()) {
      // Updates the view if the overlay is showing to avoid adding the view to WindowManager again.
      updateViewLayout();
    } else {
      super.show();
    }

    handler.removeCallbacks(hideOverlay);

    // Users can choose their preferred timeout in accessibility settings on Android Q and above
    // devices.
    int timeout = SHOWING_TIME_MS;
    if (FeatureSupport.supportRecommendedTimeout()) {
      @Nullable
      AccessibilityManager accessibilityManager =
          (AccessibilityManager) context.getSystemService(Context.ACCESSIBILITY_SERVICE);
      if (accessibilityManager != null) {
        timeout =
            accessibilityManager.getRecommendedTimeoutMillis(
                SHOWING_TIME_MS, AccessibilityManager.FLAG_CONTENT_TEXT);
      }
    }
    handler.postDelayed(hideOverlay, timeout);
  }

  @Override
  public void hide() {
    handler.removeCallbacks(hideOverlay);
    super.hide();
  }

  public boolean isShowing() {
    return isVisible();
  }

  @Override
  protected void onShow() {
    shown.add(this);
  }

  @Override
  protected void onHide() {
    shown.remove(this);
  }

  /**
   * Hides the overlays that are on screen, so that a screenshot of the display, such as one taken
   * for a description right after a reading control is changed, doesn't show them. Returns whether
   * one was hidden; the screen then needs a moment to be drawn without it. Main thread only.
   */
  public static boolean hideAllForScreenshot() {
    if (shown.isEmpty()) {
      return false;
    }
    for (QuickMenuOverlay overlay : new ArrayList<>(shown)) {
      overlay.hide();
    }
    return true;
  }

  public void setUI(SandFlyUI sandFlyUI) {
    this.sandFlyUi = sandFlyUI;
  }

  /**
   * Supports this overlay or not. If {@code supported} is false, to hide this overlay while it's
   * showing.
   */
  public void setSupported(boolean supported) {
    if (!supported) {
      hide();
    }
    this.supported = supported;
  }

  private void initializeOverlay() {
    WindowManager.LayoutParams parameters = new WindowManager.LayoutParams();
    parameters.type = WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY;
    parameters.flags =
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
            | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;
    parameters.format = PixelFormat.TRANSLUCENT;
    parameters.width = LayoutParams.MATCH_PARENT;
    parameters.height = LayoutParams.WRAP_CONTENT;
    parameters.gravity = Gravity.CENTER;
    setParams(parameters);

    settingText = overlay.findViewById(R.id.quick_menu_text);
    leftIcon = overlay.findViewById(R.id.quick_menu_left_icon);
    rightIcon = overlay.findViewById(R.id.quick_menu_right_icon);
  }
}
