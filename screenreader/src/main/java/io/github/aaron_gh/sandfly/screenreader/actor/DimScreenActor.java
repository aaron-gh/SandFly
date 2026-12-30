/*
 * Copyright 2015 Google Inc.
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

package io.github.aaron_gh.sandfly.screenreader.actor;

import static io.github.aaron_gh.sandfly.utils.Performance.EVENT_ID_UNTRACKED;

import android.accessibilityservice.AccessibilityService;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Insets;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.os.Build;
import android.graphics.Point;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.view.WindowManager.LayoutParams;
import android.view.WindowMetrics;
import androidx.annotation.Nullable;
import androidx.annotation.VisibleForTesting;
import androidx.core.view.WindowInsetsCompat;
import com.google.common.collect.ImmutableSet;
import io.github.aaron_gh.sandfly.screenreader.DimmingOverlayView;
import io.github.aaron_gh.sandfly.screenreader.Feedback;
import io.github.aaron_gh.sandfly.screenreader.Feedback.Part;
import io.github.aaron_gh.sandfly.screenreader.Feedback.Speech;
import io.github.aaron_gh.sandfly.screenreader.Feedback.Speech.Action;
import io.github.aaron_gh.sandfly.screenreader.Pipeline.FeedbackReturner;
import io.github.aaron_gh.sandfly.screenreader.R;
import io.github.aaron_gh.sandfly.screenreader.SandFlyService;
import io.github.aaron_gh.sandfly.screenreader.compositor.Compositor;
import io.github.aaron_gh.sandfly.screenreader.compositor.Compositor.Flavor;
import io.github.aaron_gh.sandfly.screenreader.gesture.GestureHints;
import io.github.aaron_gh.sandfly.screenreader.gesture.GestureShortcutMapping;
import io.github.aaron_gh.sandfly.screenreader.monitor.DeviceConfigurationMonitor.OnConfigurationChangedListener;
import io.github.aaron_gh.sandfly.screenreader.utils.FocusIndicatorUtils;
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils;
import io.github.aaron_gh.sandfly.utils.FeatureSupport;
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils;
import io.github.aaron_gh.sandfly.utils.monitor.ScreenMonitor;
import io.github.aaron_gh.sandfly.utils.output.FeedbackItem;
import io.github.aaron_gh.sandfly.utils.output.SpeechController;
import io.github.aaron_gh.sandfly.utils.output.SpeechController.SpeakOptions;
import io.github.aaron_gh.sandfly.utils.widget.DialogUtils;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

/** Manages UI and state related to dimming the screen */
public class DimScreenActor implements OnConfigurationChangedListener {

  ////////////////////////////////////////////////////////////////////////////////////////////////
  // Constants

  private static final float MAX_DIM_AMOUNT = 0.9f;
  private static final float DIMMED_BUTTON_BRIGHTNESS = 0.1f;

  private static final int START_DIMMING_MESSAGE = 1;
  private static final int UPDATE_TIMER_MESSAGE = 2;

  private static final int INSTRUCTION_VISIBLE_SECONDS = 180;

  ////////////////////////////////////////////////////////////////////////////////////////////////
  // Inner class for actor-state reader

  /** Read-only interface for actor-state data. */
  public class State {
    public boolean isDimmingEnabled() {
      return DimScreenActor.this.isDimmingEnabled();
    }

    public boolean isInstructionDisplayed() {
      return DimScreenActor.this.isInstructionDisplayed();
    }

    /**
     * Whether SandFly's own windows, such as its menus, are drawn transparent, as the curtain is
     * on and its instruction is no longer shown.
     */
    public boolean hidesOwnWindows() {
      return isDimmingEnabled() && !isInstructionDisplayed();
    }
  }

  public final State state = new State();

  ////////////////////////////////////////////////////////////////////////////////////////////////
  // Member data

  private final AccessibilityService service;
  private final InitSearchScreenOverlay initSearchScreenOverlay;
  private FeedbackReturner pipeline;
  private final SharedPreferences prefs;
  private final DimScreenNotifier dimScreenNotifier;
  private static final String TAG = "DimScreenActor";

  private boolean isDimmed;

  /**
   * Set while the screen has been hidden for less than {@link #HIDDEN_CONFIRM_MS}. Some phones
   * turn SandFly off right after the curtain appears; still set at the next start, it turns Hide
   * screen off so that SandFly doesn't hide the screen and get turned off again at every start.
   */
  @VisibleForTesting static final String PREF_HIDDEN_UNCONFIRMED = "hide_screen_unconfirmed";

  @VisibleForTesting static final long HIDDEN_CONFIRM_MS = 10_000;

  /**
   * Phone makers whose phones turn SandFly off about 2 seconds after the curtain appears, while
   * TalkBack's curtain stays on (reports #561, #918, #962, #1144).
   */
  private static final ImmutableSet<String> TALKBACK_WINDOW_MAKERS =
      ImmutableSet.of("oneplus", "oppo", "realme");

  /**
   * On those phones the curtain uses TalkBack's window: opaque, laid out as TalkBack lays it out,
   * and one row of pixels short of the display, as an opaque window that fills the display stops
   * the windows behind it from keeping the screen on.
   */
  private static final boolean TALKBACK_WINDOW =
      usesTalkBackWindow(Build.MANUFACTURER, Build.BRAND);

  @VisibleForTesting
  static boolean usesTalkBackWindow(@Nullable String manufacturer, @Nullable String brand) {
    return isTalkBackWindowMaker(manufacturer) || isTalkBackWindowMaker(brand);
  }

  private static boolean isTalkBackWindowMaker(@Nullable String name) {
    return name != null && TALKBACK_WINDOW_MAKERS.contains(name.trim().toLowerCase(Locale.ROOT));
  }

  private final Handler confirmHandler = new Handler(Looper.getMainLooper());
  private final Runnable confirmHidden = () -> clearHiddenUnconfirmed();
  private boolean stopFeedback;
  private WindowManager windowManager;
  @Nullable private LayoutParams viewParams;
  @Nullable private DimmingOverlayView view;
  @Nullable private DimScreenDialog dimScreenDialog;
  private int currentInstructionVisibleTime;
  private boolean isInstructionDisplayed;
  private final GestureShortcutMapping gestureShortcutMapping;

  ////////////////////////////////////////////////////////////////////////////////////////////////
  // Methods

  private final Handler dimmingHandler =
      new Handler(Looper.getMainLooper()) {
        @Override
        public void handleMessage(Message message) {
          switch (message.what) {
            case START_DIMMING_MESSAGE -> {
              currentInstructionVisibleTime = INSTRUCTION_VISIBLE_SECONDS;
              isInstructionDisplayed = true;
              sendEmptyMessage(UPDATE_TIMER_MESSAGE);
            }
            case UPDATE_TIMER_MESSAGE -> {
              currentInstructionVisibleTime--;
              if (currentInstructionVisibleTime > 0) {
                updateText(currentInstructionVisibleTime);
                sendEmptyMessageDelayed(UPDATE_TIMER_MESSAGE, TimeUnit.SECONDS.toMillis(1));
              } else {
                hideInstructionAndTurnOnDimming();
              }
            }
            default -> {}
          }
        }
      };

  /**
   * Checks if dim/brighten screen is supported by the platform.
   *
   * <p>Note: This function just checks API restrictions. Availability of dim/brighten screen is
   * also dependent on the current device lock state.
   *
   * @see #isSupported(SandFlyService).
   */
  public static boolean isSupportedbyPlatform(SandFlyService service) {
    // Screen dimming is disabled on Jasper because there is no easy way to exit this mode since
    // Talkback cannot capture volume button key presses on this platform.
    @Flavor int compositorFlavor = service.getCompositorFlavor();
    return compositorFlavor != Compositor.FLAVOR_JASPER;
  }

  /**
   * Decides whether to support dim and brighten screen functionality. Dim/brighten screen support
   * depends on API level and current device lock state.
   */
  public static boolean isSupported(SandFlyService service) {
    if (!isSupportedbyPlatform(service)) {
      return false;
    }
    return !ScreenMonitor.isDeviceLocked(service);
  }

  /**
   * Draws {@code window}, one of SandFly's accessibility overlays, fully transparent, so that it
   * shows nothing above the curtain. Call it after the window is shown.
   *
   * <p>The window's alpha stays 1: Android treats a window with alpha 0 as not visible, so it
   * gets no input focus and no touches. Its views' alpha stays 1 too, as accessibility skips views
   * with alpha 0.
   */
  public static void hideOwnWindow(@Nullable Window window) {
    if (window == null) {
      return;
    }
    // The window's shadow is drawn outside its content's layer.
    window.setElevation(0f);
    hideOwnView(window.getDecorView());
  }

  /**
   * Draws {@code view} and everything in it through a layer whose colour filter turns every pixel
   * transparent. See {@link #hideOwnWindow}.
   */
  public static void hideOwnView(View view) {
    Paint transparent = new Paint();
    transparent.setColorFilter(new ColorMatrixColorFilter(new ColorMatrix(new float[20])));
    view.setLayerType(View.LAYER_TYPE_HARDWARE, transparent);
  }

  public static boolean isDimScreenEnabled(Context context, SharedPreferences prefs) {
    return SharedPreferencesUtils.getBooleanPref(
        prefs,
        context.getResources(),
        R.string.pref_dim_when_talkback_enabled_key,
        R.bool.pref_dim_when_talkback_enabled_default);
  }

  public DimScreenActor(
      SandFlyService service,
      InitSearchScreenOverlay initSearchScreenOverlay,
      GestureShortcutMapping gestureShortcutMapping,
      DimScreenNotifier dimScreenNotifier) {
    this.service = service;
    this.initSearchScreenOverlay = initSearchScreenOverlay;
    this.gestureShortcutMapping = gestureShortcutMapping;
    this.dimScreenNotifier = dimScreenNotifier;
    prefs = SharedPreferencesUtils.getSharedPreferences(service);
    stopFeedback = false;

    dimScreenDialog = new DimScreenDialog(service, this);
  }

  public void setPipeline(FeedbackReturner pipeline) {
    this.pipeline = pipeline;
  }

  public boolean isDimmingEnabled() {
    return isDimScreenEnabled(service, prefs);
  }

  /**
   * Whether the curtain covers the screen now. The setting can be on while it doesn't, such as
   * while SandFly is paused.
   */
  public boolean isScreenHidden() {
    return isDimmed;
  }

  /**
   * Turn on screen dimming without setting the shared preference. Used by {@link #resume()} and
   * {@link DimScreenDialog}
   */
  public void makeScreenDim() {
    makeScreenDim(SpeechController.QUEUE_MODE_INTERRUPT);
  }

  private void makeScreenDim(int queueMode) {

    initSearchScreenOverlay.initOverlay();

    if (!isDimmed) {
      isDimmed = true;
      prefs.edit().putBoolean(PREF_HIDDEN_UNCONFIRMED, true).apply();
      confirmHandler.removeCallbacks(confirmHidden);
      confirmHandler.postDelayed(confirmHidden, HIDDEN_CONFIRM_MS);
      initView();
      addExitInstructionView();
      FocusIndicatorUtils.setAccessibilityFocusAppearance(
          service,
          service
              .getResources()
              .getDimensionPixelSize(R.dimen.accessibility_focus_highlight_stroke_width),
          Color.BLACK);
      if (!getShouldShowDialogPref()) {
        hideInstructionAndTurnOnDimming();
      } else {
        startDimmingCount();
      }
      dimScreenNotifier.onScreenDim();
      announceFeedbackAndUsageHintForScreenDimmed(queueMode);
      return;
    }

    announceFeedbackAndUsageHintForScreenDimmed(queueMode);
  }

  private void initView() {
    if (viewParams == null || view == null) {
      windowManager = (WindowManager) service.getSystemService(Context.WINDOW_SERVICE);

      viewParams = new LayoutParams();
      viewParams.type = DialogUtils.getDialogType();
      viewParams.flags |= LayoutParams.FLAG_NOT_FOCUSABLE;
      viewParams.flags |= LayoutParams.FLAG_NOT_TOUCHABLE;
      viewParams.flags |= LayoutParams.FLAG_FULLSCREEN;
      viewParams.flags |= LayoutParams.FLAG_LAYOUT_NO_LIMITS;
      if (!TALKBACK_WINDOW) {
        viewParams.flags |= LayoutParams.FLAG_LAYOUT_IN_SCREEN;
        // Without a gravity the curtain is centred in a frame that leaves out the navigation bar,
        // so half the bar's height stayed uncovered at the bottom.
        viewParams.gravity = Gravity.TOP | Gravity.START;
        viewParams.x = 0;
        viewParams.y = 0;
        // Cover the camera cutout too, so the status bar doesn't show beside it.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
          // Lay out over the status and navigation bars.
          viewParams.setFitInsetsTypes(0);
          viewParams.setFitInsetsSides(0);
          viewParams.layoutInDisplayCutoutMode =
              LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS;
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
          viewParams.layoutInDisplayCutoutMode =
              LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
        }
      }
      viewParams.flags &= ~LayoutParams.FLAG_TURN_SCREEN_ON;
      viewParams.flags &= ~LayoutParams.FLAG_KEEP_SCREEN_ON;
      // Not OPAQUE: the window manager ignores FLAG_KEEP_SCREEN_ON on windows behind an opaque
      // window that fills the display, so a video under the curtain would no longer keep the screen
      // on. A translucent window is never counted as filling it. The view still draws black.
      viewParams.format = TALKBACK_WINDOW ? PixelFormat.OPAQUE : PixelFormat.TRANSLUCENT;

      view = new DimmingOverlayView(service);
      view.setTimerLimit(INSTRUCTION_VISIBLE_SECONDS);
    }

    view.setInstruction(exitInstruction());

    initCurtainSize();
  }

  private void initCurtainSize() {
    if (viewParams == null) {
      return;
    }

    int width;
    int height;

    if (FeatureSupport.supportWindowMetrics()) {
      WindowMetrics windowMetrics = windowManager.getCurrentWindowMetrics();

      // The curtain lays out into the camera cutout, so it starts at the top of the display, and the
      // bounds already include the cutout. Adding its height as well covered the pixel left below.
      width = windowMetrics.getBounds().width();
      height = windowMetrics.getBounds().height();
      if (TALKBACK_WINDOW) {
        Insets cutoutInsets =
            windowMetrics.getWindowInsets().getInsets(WindowInsetsCompat.Type.displayCutout());
        height += cutoutInsets.top + cutoutInsets.bottom;
      }
    } else {
      Point point = new Point();
      windowManager.getDefaultDisplay().getRealSize(point);

      width = point.x;
      height = point.y;
    }

    // b/404312072: an opaque window that fills the display stops windows behind it from keeping
    // the screen on. TalkBack left the bottom row of pixels uncovered for this, which showed as a
    // lit line at the bottom of the hidden screen. The curtain is translucent, so the window
    // manager never counts it as covering the display, and it fills the whole display.
    if (TALKBACK_WINDOW) {
      height -= 1;
    }

    viewParams.width = width;
    viewParams.height = height;
  }

  private void addExitInstructionView() {
    viewParams.dimAmount = MAX_DIM_AMOUNT;
    viewParams.screenBrightness = LayoutParams.BRIGHTNESS_OVERRIDE_NONE;
    viewParams.buttonBrightness = DIMMED_BUTTON_BRIGHTNESS;
    windowManager.addView(view, viewParams);
    view.showText();
  }

  private void startDimmingCount() {
    dimmingHandler.sendEmptyMessage(START_DIMMING_MESSAGE);
  }

  private void updateText(int secondsLeft) {
    view.updateSecondsText(secondsLeft);
  }

  private void hideInstructionAndTurnOnDimming() {
    viewParams.dimAmount = MAX_DIM_AMOUNT;
    // BRIGHTNESS_OVERRIDE_OFF requests minimum brightness for the active display.
    viewParams.screenBrightness = LayoutParams.BRIGHTNESS_OVERRIDE_OFF;
    viewParams.buttonBrightness = DIMMED_BUTTON_BRIGHTNESS;
    isInstructionDisplayed = false;
    view.hideText();
    updateView();
  }

  public boolean isInstructionDisplayed() {
    return isInstructionDisplayed;
  }

  private void updateView() {
    if (isDimmed) {
      windowManager.removeViewImmediate(view);
      windowManager.addView(view, viewParams);
    }
  }

  public void resume() {
    BrightnessWhileOff.restore(service);
    if (prefs.getBoolean(PREF_HIDDEN_UNCONFIRMED, false)) {
      clearHiddenUnconfirmed();
      if (isDimmingEnabled()) {
        LogUtils.w(TAG, "Hide screen turned off: SandFly stopped right after hiding the screen");
        SharedPreferencesUtils.putBooleanPref(
            prefs, service.getResources(), R.string.pref_dim_when_talkback_enabled_key, false);
        HiddenScreenBrightness.restore(service);
        if (pipeline != null) {
          pipeline.returnFeedback(
              EVENT_ID_UNTRACKED,
              Feedback.speech(
                  service.getString(R.string.hide_screen_turned_off_after_stop),
                  announcementOptions(SpeechController.QUEUE_MODE_QUEUE)));
        }
        return;
      }
    }
    if (isDimmingEnabled()) {
      makeScreenDim();
    }
    // Restore settings saved by earlier versions, including when the curtain is still enabled.
    HiddenScreenBrightness.restore(service);
  }

  /**
   * Hides the screen again after a pause if the setting is on. "Screen hidden" is queued after
   * "resumed".
   */
  public void resumeAfterPause() {
    BrightnessWhileOff.restore(service);
    if (isDimmingEnabled()) {
      makeScreenDim(SpeechController.QUEUE_MODE_QUEUE);
    }
  }

  /**
   * Shows the screen while SandFly is being turned off. Unlike {@link #suspend()}, this keeps
   * {@link #PREF_HIDDEN_UNCONFIRMED}, so that the next start finds a turn-off that came right after
   * the screen was hidden, and says nothing.
   */
  public void suspendForTurnOff() {
    stopFeedback = true;
    suspend();
  }

  /** Shows the screen as SandFly pauses or turns off, and raises a brightness too low to see. */
  public void suspend() {
    makeScreenBright();
    if (dimScreenDialog != null) {
      dimScreenDialog.cancelDialog();
    }
    BrightnessWhileOff.raise(service);
  }

  public void shutdown() {
    stopFeedback = true;
    suspend();
    viewParams = null;
    view = null;
  }

  private void clearHiddenUnconfirmed() {
    confirmHandler.removeCallbacks(confirmHidden);
    prefs.edit().remove(PREF_HIDDEN_UNCONFIRMED).apply();
  }

  /** Turns off screen dimming without setting the shared preference. */
  private void makeScreenBright() {
    boolean wasDimmed = isDimmed;
    // Shown again while SandFly runs: not a turn-off. When SandFly is shutting down, the mark stays
    // for the next start to find.
    if (!stopFeedback) {
      clearHiddenUnconfirmed();
    } else {
      confirmHandler.removeCallbacks(confirmHidden);
    }
    if (isDimmed) {
      isDimmed = false;
      isInstructionDisplayed = false;

      windowManager.removeViewImmediate(view);
      dimmingHandler.removeMessages(START_DIMMING_MESSAGE);
      dimmingHandler.removeMessages(UPDATE_TIMER_MESSAGE);

      dimScreenNotifier.onScreenBright();
    }
    HiddenScreenBrightness.restore(service);
    // Not to feedback since this actor is shut down.
    if (!stopFeedback) {
      Part.Builder feedback =
          Feedback.speech(
              service.getString(R.string.screen_brightness_restored),
              announcementOptions(SpeechController.QUEUE_MODE_INTERRUPT));
      // The sound plays only when the curtain was up, as the screen is then shown again.
      if (wasDimmed) {
        feedback.setSound(Feedback.Sound.create(R.raw.screen_shown));
      }
      pipeline.returnFeedback(EVENT_ID_UNTRACKED, feedback);
    }
  }

  public void disableDimming() {
    makeScreenBright();
    SharedPreferencesUtils.putBooleanPref(
        prefs, service.getResources(), R.string.pref_dim_when_talkback_enabled_key, false);
    FocusIndicatorUtils.applyFocusAppearancePreference(service, prefs, service.getResources());
  }

  public boolean getShouldShowDialogPref() {
    return (dimScreenDialog == null) || dimScreenDialog.getShouldShowDialogPref();
  }

  public boolean enableDimmingAndShowConfirmDialog() {
    if (isDimmingEnabled()) {
      announceFeedbackAndUsageHintForScreenDimmed();
      return false;
    }

    return (dimScreenDialog == null) ? false : dimScreenDialog.showDialogThenDimScreen();
  }

  @Override
  public void onConfigurationChanged(Configuration newConfig) {
    if (isDimmed) {
      windowManager.removeViewImmediate(view);
    }
    view = null;
    initView();
    if (isDimmed) {
      if (isInstructionDisplayed) {
        view.showText();
      } else {
        view.hideText();
      }
      windowManager.addView(view, viewParams);
    }
  }

  private void announceFeedbackAndUsageHintForScreenDimmed() {
    announceFeedbackAndUsageHintForScreenDimmed(SpeechController.QUEUE_MODE_INTERRUPT);
  }

  private void announceFeedbackAndUsageHintForScreenDimmed(int queueMode) {
    pipeline.returnFeedback(
        EVENT_ID_UNTRACKED,
        Part.builder()
            .setSpeech(
                Speech.builder()
                    .setAction(Action.SPEAK)
                    .setText(service.getString(R.string.screen_dimmed))
                    .setOptions(announcementOptions(queueMode))
                    .build())
            .setSound(Feedback.Sound.create(R.raw.screen_hidden)));
    // Users who turned off the confirmation dialog already know how to show the screen again.
    if (!getShouldShowDialogPref()) {
      return;
    }
    // The prompt for exiting Hide Screen mode. Need to separate it as a single Speech, instead of a
    // hint, because it will always be interrupted by window changed event if Hide Screen is
    // triggered from TalkBack menu or the confirm dialog.
    pipeline.returnFeedback(
        EVENT_ID_UNTRACKED,
        Part.builder()
            .setSpeech(
                Speech.builder()
                    .setAction(Action.SPEAK)
                    .setText(exitInstruction())
                    .setOptions(announcementOptions(SpeechController.QUEUE_MODE_QUEUE))
                    .build()));
  }

  /**
   * How to show the screen again, with the user's gestures: from the Backtalk menu if a gesture
   * opens it, or else with the gesture for hiding and showing the screen, or else where gestures
   * are assigned.
   */
  private String exitInstruction() {
    String menuGesture =
        GestureHints.gestureInSentence(
            service,
            gestureShortcutMapping,
            service.getString(R.string.shortcut_value_sandfly_breakout));
    if (menuGesture != null) {
      return service.getString(
          R.string.screen_dimming_exit_instruction_line2,
          menuGesture,
          service.getString(R.string.shortcut_disable_dimming));
    }
    return GestureHints.actionLine(
        service, gestureShortcutMapping, R.string.shortcut_value_show_hide_screen);
  }

  /**
   * Options for saying that the screen was hidden or shown. The user asked for it, so it is said
   * even over other audio, or Backtalk's own speech, which would otherwise silence it. Without
   * that, hiding or showing the screen while something played went unannounced.
   */
  private static SpeakOptions announcementOptions(int queueMode) {
    return SpeakOptions.create()
        .setQueueMode(queueMode)
        .setFlags(
            FeedbackItem.FLAG_FORCE_FEEDBACK_ALL);
  }

  @VisibleForTesting
  @Nullable
  CharSequence getInstruction() {
    return view == null ? null : view.getInstruction();
  }

  /** Notifies the listener for the status changed of screen. */
  public interface DimScreenNotifier {
    /** Notifies if the screen is hiding. */
    void onScreenDim();

    /** Notifies if the screen is showing. */
    void onScreenBright();
  }

  /**
   * Init search-screen overlay early before dimming overlay to make search-screen overlay window
   * order beneath dimming overlay.
   */
  public interface InitSearchScreenOverlay {
    void initOverlay();
  }
}
