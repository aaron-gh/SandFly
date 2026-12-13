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

package io.github.aaron_gh.sandfly.brailleime.keyboardview;

import android.content.Context;
import android.graphics.PixelFormat;
import android.os.Build;
import android.os.Build.VERSION_CODES;
import android.util.Size;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.view.WindowManager.LayoutParams;
import android.widget.FrameLayout;
import java.util.HashSet;
import java.util.Set;
import io.github.aaron_gh.sandfly.braille.common.lib.ScreenOnOffReceiver;
import io.github.aaron_gh.sandfly.brailleime.BrailleImeLog;
import io.github.aaron_gh.sandfly.brailleime.CloseSystemDialogReceiver;
import io.github.aaron_gh.sandfly.brailleime.Utils;
import io.github.aaron_gh.sandfly.brailleime.input.BrailleInputView;
import io.github.aaron_gh.sandfly.brailleime.tutorial.TutorialView.TutorialCallback;
import io.github.aaron_gh.sandfly.brailleime.tutorial.TutorialView.TutorialState.State;

/**
 * A sub-class of {@link KeyboardView} which uses an Accessibility Overlay for taking touch input.
 */
public class AccessibilityOverlayKeyboardView extends KeyboardView {
  private static final String TAG = "AccessibilityOverlayKeyboardView";

  /** The keyboard whose window is on screen, for {@link #setTouchesPassThrough}. */
  private static AccessibilityOverlayKeyboardView shownKeyboard;

  /** Who lets touches through the keyboard now. Touches pass while any of them does. */
  private static final Set<Object> touchPassers = new HashSet<>();

  /**
   * Lets touches through the braille keyboard to the window under it while [passer] asks, or stops
   * that. A script's tap then reaches a button under the keyboard, such as the Wispr Flow bubble,
   * without typing a dot. Each passer only ends its own request. Called on the main thread.
   */
  public static void setTouchesPassThrough(Object passer, boolean passThrough) {
    boolean before = touchesPassThrough();
    if (passThrough) {
      touchPassers.add(passer);
    } else {
      touchPassers.remove(passer);
    }
    if (touchesPassThrough() != before && shownKeyboard != null) {
      shownKeyboard.updateViewContainerInternal();
    }
  }

  /** Takes touches again for everyone, as when SandFly stops. Called on the main thread. */
  public static void stopAllTouchesPassingThrough() {
    if (touchPassers.isEmpty()) {
      return;
    }
    touchPassers.clear();
    if (shownKeyboard != null) {
      shownKeyboard.updateViewContainerInternal();
    }
  }

  /** Whether touches pass through the braille keyboard now. Called on the main thread. */
  public static boolean touchesPassThrough() {
    return !touchPassers.isEmpty();
  }
  protected static final float SCREEN_HIDE_ALPHA = 0.001f;
  protected static final float SCREEN_SHOW_ALPHA = 1;
  private final ScreenOnOffReceiver screenOnOffReceiver;
  private final CloseSystemDialogReceiver closeSystemDialogReceiver;

  public AccessibilityOverlayKeyboardView(
      Context context, KeyboardViewCallback keyboardViewCallback) {
    super(context, keyboardViewCallback);
    screenOnOffReceiver =
        new ScreenOnOffReceiver(
            context,
            new ScreenOnOffReceiver.Callback() {
              @Override
              public void onScreenOn() {
                BrailleImeLog.d(TAG, "onScreenOn");
              }

              @Override
              public void onScreenOff() {
                BrailleImeLog.d(TAG, "onScreenOff");
                tearDown();
              }
            });
    closeSystemDialogReceiver =
        new CloseSystemDialogReceiver(
            context,
            () -> {
              BrailleImeLog.d(TAG, "onSystemDialogClosed");
              boolean shown = isViewContainerCreated();
              tearDown();
              if (shown) {
                keyboardViewCallback.onViewClearedForSystem();
              }
            });
  }

  @Override
  public void createAndAddInputView(
      BrailleInputView.Callback inputPlaneCallback, boolean tableTopMode) {
    super.createAndAddInputView(inputPlaneCallback, tableTopMode);
    registerListener();
  }

  @Override
  public void createAndAddTutorialView(State tutorialState, TutorialCallback tutorialCallback) {
    super.createAndAddTutorialView(tutorialState, tutorialCallback);
    registerListener();
  }

  @Override
  protected View createImeInputViewInternal() {
    if (imeInputView == null) {
      // The keyboard is drawn in the accessibility overlay. This empty view only gives the IME window
      // the height of a usual keyboard, so that apps that look at the keyboard's window, such as
      // Wispr Flow showing its dictation bubble, know a keyboard is open. It must be non-zero for
      // the framework to include the inputView in the info sent to TalkBack.
      if (Build.VERSION.SDK_INT == Build.VERSION_CODES.P) {
        View fullScreenView = new UsualKeyboardHeightView(context);
        LayoutParams layoutParams =
            new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
        fullScreenView.setLayoutParams(layoutParams);
        imeInputView = fullScreenView;
      } else {
        imeInputView = new UsualKeyboardHeightFrame(context);
      }
    }
    return imeInputView;
  }

  /**
   * A third of the screen's current height, measured again after a turn of the phone or an
   * unfolded Fold, as the input view is kept while the keyboard is used.
   */
  private static int usualKeyboardHeight(View view) {
    return view.getResources().getDisplayMetrics().heightPixels / 3;
  }

  private static class UsualKeyboardHeightView extends View {
    UsualKeyboardHeightView(Context context) {
      super(context);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
      super.onMeasure(widthMeasureSpec, heightMeasureSpec);
      setMeasuredDimension(getMeasuredWidth(), usualKeyboardHeight(this));
    }
  }

  private static class UsualKeyboardHeightFrame extends FrameLayout {
    UsualKeyboardHeightFrame(Context context) {
      super(context);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
      super.onMeasure(widthMeasureSpec, heightMeasureSpec);
      setMeasuredDimension(getMeasuredWidth(), usualKeyboardHeight(this));
    }
  }

  @Override
  protected ViewContainer createViewContainerInternal() {
    if (viewContainer == null) {
      viewContainer = new ViewContainer(context);
    }
    if (keyboardViewCallback.isHideScreenMode()) {
      viewContainer.setAlpha(SCREEN_HIDE_ALPHA);
    }

    windowManager.addView(viewContainer, getWindowsLayoutParams());
    shownKeyboard = this;
    return viewContainer;
  }

  @Override
  protected void updateViewContainerInternal() {
    windowManager.updateViewLayout(viewContainer, getWindowsLayoutParams());
  }

  @Override
  protected Size getScreenSize() {
    return Utils.getDisplaySizeInPixels(context);
  }

  @Override
  protected void tearDownInternal() {
    if (shownKeyboard == this) {
      shownKeyboard = null;
    }
    if (windowManager != null) {
      windowManager.removeViewImmediate(viewContainer);
    }
  }

  @Override
  public void setKeyboardViewTransparent(boolean isTransparent) {
    if (viewContainer != null) {
      float alpha = isTransparent ? SCREEN_HIDE_ALPHA : SCREEN_SHOW_ALPHA;
      viewContainer.setAlpha(alpha);
    }
  }

  private void registerListener() {
    screenOnOffReceiver.registerSelf();
    closeSystemDialogReceiver.registerSelf();
  }

  @Override
  public void tearDown() {
    super.tearDown();
    screenOnOffReceiver.unregisterSelf();
    closeSystemDialogReceiver.unregisterSelf();
  }

  private WindowManager.LayoutParams getWindowsLayoutParams() {
    WindowManager.LayoutParams params = new WindowManager.LayoutParams();
    params.format = PixelFormat.TRANSLUCENT;
    params.flags |= WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE;
    params.flags |= WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN;
    params.flags |= WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS;
    // A workaround for b/258382964, which only occurs in T.
    if (Build.VERSION.SDK_INT == VERSION_CODES.TIRAMISU) {
      params.flags |= WindowManager.LayoutParams.FLAG_SPLIT_TOUCH;
    }
    if (touchesPassThrough()) {
      params.flags |= WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;
    }
    params.type = WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY;
    params.gravity = Gravity.TOP;
    params.gravity |= Utils.isNavigationBarLeftLocated(context) ? Gravity.RIGHT : Gravity.LEFT;
    final Size size = Utils.getDisplaySizeInPixels(context);
    params.height = size.getHeight();
    params.width = size.getWidth();

    return params;
  }
}
