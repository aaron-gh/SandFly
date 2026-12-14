/*
 * Copyright (C) 2021 Google Inc.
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

import static io.github.aaron_gh.sandfly.screenreader.Feedback.Focus.Action.MUTE_NEXT_FOCUS;
import static io.github.aaron_gh.sandfly.screenreader.PrimesController.TimerAction.IMAGE_CAPTION_ICON_LABEL_FAILED;
import static io.github.aaron_gh.sandfly.screenreader.PrimesController.TimerAction.IMAGE_CAPTION_ICON_LABEL_SUCCEED;
import static io.github.aaron_gh.sandfly.screenreader.PrimesController.TimerAction.IMAGE_CAPTION_IMAGE_DESCRIPTION_FAILED;
import static io.github.aaron_gh.sandfly.screenreader.PrimesController.TimerAction.IMAGE_CAPTION_IMAGE_DESCRIPTION_SUCCEED;
import static io.github.aaron_gh.sandfly.screenreader.PrimesController.TimerAction.IMAGE_CAPTION_IMAGE_PROCESS_BLOCK_OVERLAY;
import static io.github.aaron_gh.sandfly.screenreader.PrimesController.TimerAction.IMAGE_CAPTION_OCR_FAILED;
import static io.github.aaron_gh.sandfly.screenreader.PrimesController.TimerAction.IMAGE_CAPTION_OCR_SUCCEED;
import static io.github.aaron_gh.sandfly.screenreader.PrimesController.TimerAction.LATENCY_BETWEEN_SCREENSHOT_CAPTURE_REQUEST;
import static io.github.aaron_gh.sandfly.screenreader.actor.ImageCaptioner.CaptionNodeType.IMAGE;
import static io.github.aaron_gh.sandfly.screenreader.actor.ImageCaptioner.CaptionNodeType.NONE;
import static io.github.aaron_gh.sandfly.screenreader.actor.ImageCaptioner.CaptionNodeType.UNLABELLED_VIEW;
import static io.github.aaron_gh.sandfly.screenreader.actor.gemini.GeminiFunctionUtils.GEMINI_REPEAT_OPT_IN_CONFIRMED_COUNT;
import static io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics.GEMINI_OPT_IN_CONSENT;
import static io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics.GEMINI_OPT_IN_DISSENT;
import static io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics.GEMINI_OPT_IN_SHOW_DIALOG;
import static io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics.IMAGE_CAPTION_EVENT_CANNOT_PERFORM_WHEN_SCREEN_HIDDEN;
import static io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics.IMAGE_CAPTION_EVENT_CAPTION_REQUEST;
import static io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics.IMAGE_CAPTION_EVENT_CAPTION_REQUEST_MANUAL;
import static io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics.IMAGE_CAPTION_EVENT_ICON_DETECT_ABORT;
import static io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics.IMAGE_CAPTION_EVENT_ICON_DETECT_FAIL;
import static io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics.IMAGE_CAPTION_EVENT_ICON_DETECT_NO_RESULT;
import static io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics.IMAGE_CAPTION_EVENT_ICON_DETECT_SUCCEED;
import static io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics.IMAGE_CAPTION_EVENT_IMAGE_CAPTION_CACHE_HIT;
import static io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics.IMAGE_CAPTION_EVENT_IMAGE_DESCRIBE_ABORT;
import static io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics.IMAGE_CAPTION_EVENT_IMAGE_DESCRIBE_FAIL;
import static io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics.IMAGE_CAPTION_EVENT_IMAGE_DESCRIBE_NO_RESULT;
import static io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics.IMAGE_CAPTION_EVENT_IMAGE_DESCRIBE_SUCCEED;
import static io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics.IMAGE_CAPTION_EVENT_OCR_ABORT;
import static io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics.IMAGE_CAPTION_EVENT_OCR_PERFORM_FAIL;
import static io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics.IMAGE_CAPTION_EVENT_OCR_PERFORM_SUCCEED;
import static io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics.IMAGE_CAPTION_EVENT_OCR_PERFORM_SUCCEED_EMPTY;
import static io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics.IMAGE_CAPTION_EVENT_SCREENSHOT_FAILED;
import static io.github.aaron_gh.sandfly.screenreader.dynamicfeature.ModuleDownloadPrompter.Requester.MENU;
import static io.github.aaron_gh.sandfly.screenreader.imagecaption.ImageCaptionStorage.ENABLE_CACHE_MECHANISM;
import static io.github.aaron_gh.sandfly.screenreader.imagecaption.ImageCaptionUtils.CaptionType.ICON_LABEL;
import static io.github.aaron_gh.sandfly.screenreader.imagecaption.ImageCaptionUtils.CaptionType.IMAGE_DESCRIPTION;
import static io.github.aaron_gh.sandfly.screenreader.imagecaption.ImageCaptionUtils.CaptionType.OCR;
import static io.github.aaron_gh.sandfly.screenreader.imagecaption.ImageCaptionUtils.constructCaptionTextForAuto;
import static io.github.aaron_gh.sandfly.screenreader.imagecaption.ImageCaptionUtils.constructCaptionTextForManually;
import static io.github.aaron_gh.sandfly.screenreader.imagecaption.ImageCaptionUtils.getAutomaticImageCaptioningState;
import static io.github.aaron_gh.sandfly.screenreader.imagecaption.Request.ERROR_INSUFFICIENT_STORAGE;
import static io.github.aaron_gh.sandfly.screenreader.imagecaption.Request.ERROR_NETWORK_ERROR;
import static io.github.aaron_gh.sandfly.screenreader.imagecaption.Request.INVALID_DURATION;
import static io.github.aaron_gh.sandfly.screenreader.utils.FocusIndicatorUtils.getSandFlyFocusStrokeWidth;
import static io.github.aaron_gh.sandfly.utils.Performance.EVENT_ID_UNTRACKED;
import static io.github.aaron_gh.sandfly.utils.output.FeedbackItem.FLAG_FORCE_FEEDBACK;
import static io.github.aaron_gh.sandfly.utils.output.FeedbackItem.FLAG_NO_DEVICE_SLEEP;
import static io.github.aaron_gh.sandfly.utils.output.SpeechController.QUEUE_MODE_UNINTERRUPTIBLE_BY_NEW_SPEECH_CAN_IGNORE_INTERRUPTS;

import android.Manifest;
import android.accessibilityservice.AccessibilityService;
import android.content.Context;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.content.SharedPreferences.OnSharedPreferenceChangeListener;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Bitmap.Config;
import android.graphics.Rect;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.SystemClock;
import android.text.TextUtils;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.accessibility.AccessibilityWindowInfo;
import androidx.annotation.IntDef;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.annotation.VisibleForTesting;
import androidx.core.content.ContextCompat;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import androidx.core.view.accessibility.AccessibilityWindowInfoCompat;
import io.github.aaron_gh.sandfly.screenreader.ActorState;
import io.github.aaron_gh.sandfly.screenreader.Feedback;
import io.github.aaron_gh.sandfly.screenreader.Feedback.GeminiRequest;
import io.github.aaron_gh.sandfly.screenreader.Feedback.TriggerIntent.Action;
import io.github.aaron_gh.sandfly.screenreader.Interpretation;
import io.github.aaron_gh.sandfly.screenreader.Pipeline;
import io.github.aaron_gh.sandfly.screenreader.PrimesController;
import io.github.aaron_gh.sandfly.screenreader.PrimesController.TimerAction;
import io.github.aaron_gh.sandfly.screenreader.R;
import io.github.aaron_gh.sandfly.screenreader.UserInterface.UserInputEventListener;
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.AiAnswerLanguage;
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.AiResultOutput;
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.DataFieldUtils;
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.DescriptionKey;
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.GeminiActor.ErrorReason;
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.GeminiActor.FinishReason;
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.GeminiOptInDialog;
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.SavedDescriptions;
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.ui.AiQuestionDialog;
import io.github.aaron_gh.sandfly.screenreader.dictation.SandflyDictation;
import io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics;
import io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics.ImageCaptionLogKeys;
import io.github.aaron_gh.sandfly.screenreader.dynamicfeature.DownloaderFactory;
import io.github.aaron_gh.sandfly.screenreader.dynamicfeature.ModuleDownloadPrompter.DownloadStateListener;
import io.github.aaron_gh.sandfly.screenreader.dynamicfeature.ModuleDownloadPrompter.Requester;
import io.github.aaron_gh.sandfly.screenreader.dynamicfeature.ModuleStateManager;
import io.github.aaron_gh.sandfly.screenreader.flags.FeatureFlagReader;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.AccessibilityFocusMonitor;
import io.github.aaron_gh.sandfly.screenreader.icondetection.IconAnnotationsDetectorFactory;
import io.github.aaron_gh.sandfly.screenreader.imagecaption.CaptionRequest;
import io.github.aaron_gh.sandfly.screenreader.imagecaption.CharacterCaptionRequest;
import io.github.aaron_gh.sandfly.screenreader.imagecaption.IconDetectionRequest;
import io.github.aaron_gh.sandfly.screenreader.imagecaption.ImageCaptionConstants.AutomaticImageCaptioningState;
import io.github.aaron_gh.sandfly.screenreader.imagecaption.ImageCaptionConstants.DownloadDialogResources;
import io.github.aaron_gh.sandfly.screenreader.imagecaption.ImageCaptionConstants.DownloadStateListenerResources;
import io.github.aaron_gh.sandfly.screenreader.imagecaption.ImageCaptionConstants.FeatureSwitchDialogResources;
import io.github.aaron_gh.sandfly.screenreader.imagecaption.ImageCaptionConstants.ImageCaptionPreferenceKeys;
import io.github.aaron_gh.sandfly.screenreader.imagecaption.ImageCaptionStorage;
import io.github.aaron_gh.sandfly.screenreader.imagecaption.ImageCaptionUtils;
import io.github.aaron_gh.sandfly.screenreader.imagecaption.ImageCaptionUtils.CaptionType;
import io.github.aaron_gh.sandfly.screenreader.imagecaption.ImageDescriptionRequest;
import io.github.aaron_gh.sandfly.screenreader.imagecaption.ImageNode;
import io.github.aaron_gh.sandfly.screenreader.imagecaption.Request;
import io.github.aaron_gh.sandfly.screenreader.imagecaption.Request.ErrorCode;
import io.github.aaron_gh.sandfly.screenreader.imagecaption.RequestList;
import io.github.aaron_gh.sandfly.screenreader.imagecaption.Result;
import io.github.aaron_gh.sandfly.screenreader.imagecaption.ScreenshotCaptureRequest;
import io.github.aaron_gh.sandfly.screenreader.imagecaption.ScreenshotPreparation;
import io.github.aaron_gh.sandfly.screenreader.imagedescription.ImageDescriptionProcessor;
import io.github.aaron_gh.sandfly.screenreader.utils.SandFlyFeatureSupport;
import io.github.aaron_gh.sandfly.utils.AccessibilityNode;
import io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoUtils;
import io.github.aaron_gh.sandfly.utils.AccessibilityServiceCompatUtils;
import io.github.aaron_gh.sandfly.utils.FeatureSupport;
import io.github.aaron_gh.sandfly.utils.Performance;
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils;
import io.github.aaron_gh.sandfly.utils.StringBuilderUtils;
import io.github.aaron_gh.sandfly.utils.input.WindowEventInterpreter.EventInterpretation;
import io.github.aaron_gh.sandfly.utils.input.WindowEventInterpreter.WindowEventHandler;
import io.github.aaron_gh.sandfly.utils.output.SpeechController.SpeakOptions;
import io.github.aaron_gh.sandfly.utils.ocr.LanguageTextRecognizer;
import io.github.aaron_gh.sandfly.utils.screenunderstanding.IconAnnotationsDetector;
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils;
import com.google.auto.value.AutoValue;
import com.google.errorprone.annotations.CanIgnoreReturnValue;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import kotlin.Unit;

/** Performs image caption and manages related state. */
public class ImageCaptioner extends Handler
    implements WindowEventHandler, OnSharedPreferenceChangeListener, UserInputEventListener {

  /** These constants of Gemini feature types. */
  public static final int GEMINI_DESCRIBE_IMAGE = 0;

  public static final int GEMINI_DESCRIBE_SCREEN = 1;

  /** Defines types of Gemini features Talkback uses. */
  @IntDef({
    GEMINI_DESCRIBE_IMAGE,
    GEMINI_DESCRIBE_SCREEN,
  })
  @Retention(RetentionPolicy.SOURCE)
  public @interface GeminiFeatureType {}

  /** The type of the captioning node. */
  enum CaptionNodeType {
    /** The node doesn't need automatic image captioning. */
    NONE,
    /** The node needs automatic image captioning because it is an image. */
    IMAGE,
    /** The node needs automatic image captioning because it is unlabelled. */
    UNLABELLED_VIEW
  }

  private static final String TAG = "ImageCaptioner";
  // Only the last taking screenshot request for the focused node will be performed to ensure the
  // caption requests are able to be performed soon.
  public static final int SCREENSHOT_REQUEST_CAPACITY = 1;
  // Once the take-screenshot request is finished, a CaptionResult will be created and pending until
  // all caption requests are finished. It’s difficult to cancel the caption requests which may be
  // executing, so only take-screenshot requests are able to handle the cancellation (capacity = 1).
  public static final int CAPTION_REQUEST_CAPACITY = 10;
  // Off without an icon detector, so that Automatic icon descriptions isn't offered.
  private static boolean supportIconDetection = IconAnnotationsDetectorFactory.isAvailable();
  @VisibleForTesting static final int MSG_RESULT_TIMEOUT = 0;
  private static final long RESULT_MAX_WAITING_TIME_MS = 5000;

  // Copy from AccessibilityService.ACCESSIBILITY_TAKE_SCREENSHOT_REQUEST_INTERVAL_TIMES_MS.
  private static final Duration TAKE_SCREENSHOT_REQUEST_INTERVAL_TIMES =
      FeatureSupport.supportTakeScreenshot3fps() ? Duration.ofMillis(333) : Duration.ofSeconds(1);
  private static final ExecutorService executorService = Executors.newSingleThreadExecutor();

  /** How long the search for views that overlap the captioned node may take. */
  @VisibleForTesting static final long PREPARATION_TIME_LIMIT_MS = 500;

  /**
   * How many screenshot preparations may wait for the preparation thread. One runs at a time, so
   * more is an error.
   */
  private static final int PREPARATION_QUEUE_CAPACITY = 2;

  private final AccessibilityService service;
  private Pipeline.FeedbackReturner pipeline;
  private ActorState actorState;
  private final SharedPreferences prefs;
  private final ImageCaptionStorage imageCaptionStorage;
  private final AccessibilityFocusMonitor accessibilityFocusMonitor;
  private final SandFlyAnalytics analytics;
  private final PrimesController primesController;
  @VisibleForTesting @Nullable IconAnnotationsDetector iconAnnotationsDetector;
  private boolean iconAnnotationsDetectorStarted = false;
  // Made on first use, and closed when automatic text recognition is turned off and on shutdown.
  @Nullable private LanguageTextRecognizer textRecognizer;
  @Nullable private AccessibilityNodeInfoCompat queuedNode;
  private final CaptionResults captionResults;
  @VisibleForTesting @Nullable ImageDescriptionProcessor imageDescriptionProcessor;
  @VisibleForTesting boolean isImageDescriptionProcessorInitializing;
  @VisibleForTesting @Nullable Future<Boolean> initImageDescriptionProcessFuture;
  @VisibleForTesting @Nullable Future<Boolean> shutDownImageDescriptionProcessFuture;
  private final ModuleStateManager moduleStateManager;

  /** A handler for showing UI elements, like a dialog. */
  private final Handler mainHandler;

  /**
   * The unique ID for caption requests. The ID of different caption requests for a node are the
   * same.
   */
  private int requestId = 0;
  // The open Ask about screen or Ask about image window, so that a new one replaces it.
  private @Nullable AiQuestionDialog questionDialog;

  private final RequestList<ScreenshotCaptureRequest> screenshotRequests;

  /** Blacks out overlapping views and crops screenshots, off the main thread. */
  private Executor preparationExecutor = createPreparationExecutor();

  /** The screenshot preparation in progress, if any. */
  @Nullable private Preparation currentPreparation;

  private boolean isShutdown;
  private final RequestList<CharacterCaptionRequest> characterCaptionRequests =
      new RequestList<>(CAPTION_REQUEST_CAPACITY);
  private final RequestList<IconDetectionRequest> iconDetectionRequests =
      new RequestList<>(CAPTION_REQUEST_CAPACITY);
  private final RequestList<ImageDescriptionRequest> imageDescriptionRequests =
      new RequestList<>(CAPTION_REQUEST_CAPACITY);
  private GeminiOptInDialog geminiOptInDialog;
  private GeminiOptInDialog geminiNanoOptInDialog;
  private GeminiOptInDialog configImageDescriptionDialog;
  private GeminiOptInDialog screenOverviewOptInDialog;
  private AccessibilityNodeInfoCompat nodeToBeDetailDescribed;

  @VisibleForTesting
  ImageCaptioner(
      AccessibilityService service,
      RequestList<ScreenshotCaptureRequest> screenshotRequests,
      ImageCaptionStorage imageCaptionStorage,
      ModuleStateManager moduleStateManager,
      AccessibilityFocusMonitor accessibilityFocusMonitor,
      SandFlyAnalytics analytics,
      PrimesController primesController) {
    super(Looper.myLooper());
    this.service = service;
    prefs = SharedPreferencesUtils.getSharedPreferences(service);
    this.screenshotRequests = screenshotRequests;
    this.imageCaptionStorage = imageCaptionStorage;
    this.accessibilityFocusMonitor = accessibilityFocusMonitor;
    this.captionResults = new CaptionResults();
    this.analytics = analytics;
    this.primesController = primesController;
    this.moduleStateManager = moduleStateManager;
    mainHandler = new Handler(Looper.getMainLooper());
    initialize();
  }

  public ImageCaptioner(
      AccessibilityService service,
      ImageCaptionStorage imageCaptionStorage,
      AccessibilityFocusMonitor accessibilityFocusMonitor,
      SandFlyAnalytics analytics,
      PrimesController primesController) {
    super(Looper.myLooper());
    this.service = service;
    prefs = SharedPreferencesUtils.getSharedPreferences(service);
    screenshotRequests =
        new RequestList<>(SCREENSHOT_REQUEST_CAPACITY, TAKE_SCREENSHOT_REQUEST_INTERVAL_TIMES);
    this.imageCaptionStorage = imageCaptionStorage;
    this.accessibilityFocusMonitor = accessibilityFocusMonitor;
    this.captionResults = new CaptionResults();
    this.analytics = analytics;
    this.primesController = primesController;
    moduleStateManager =
        new ModuleStateManager(
            service,
            DownloaderFactory.create(service.getApplication()),
            DownloaderFactory.legacy(service.getApplication()));
    mainHandler = new Handler(Looper.getMainLooper());
    initialize();
  }

  /**
   * Gets called in TalkBack's {@code onUnlockedBootCompleted()} whenever the device completes the
   * unlocked boot.
   */
  public void onUnlockedBoot() {
    moduleStateManager.initialize(service);
  }

  private void initialize() {
    SharedPreferencesUtils.getSharedPreferences(service)
        .registerOnSharedPreferenceChangeListener(this);

    // Try to initialize icon detection and image description when TalkBack on.
    if (initIconDetection()) {
      // Ensures automatic icon detection feature is still enabled after updating.
      if (!prefs.contains(
              service.getString(
                  ImageCaptionPreferenceKeys.ICON_DETECTION.switchPreferenceKeys.get(0).switchKey))
          && moduleStateManager.isLibraryReady(ICON_LABEL)) {
        putBooleanPref(
            ImageCaptionPreferenceKeys.ICON_DETECTION.switchPreferenceKeys.get(0).switchKey, true);
      }
    } else {
      LogUtils.v(TAG, "Icon detection is not initialized in ImageCaptioner()");
    }
    if (!initImageDescription()) {
      LogUtils.v(TAG, "Image description is not initialized in ImageCaptioner()");
    }
    geminiOptInDialog =
        new GeminiOptInDialog(
            service,
            R.string.title_gemini_opt_in_dialog,
            false,
            R.string.dialog_message_detailed_ai_promotion,
            R.string.positive_button_gemini_opt_in_dialog,
            R.string.negative_button_gemini_opt_in_dialog) {
          @Override
          public void handleDialogClick(int buttonClicked) {
            switch (buttonClicked) {
              case DialogInterface.BUTTON_POSITIVE, DialogInterface.BUTTON_NEGATIVE -> {
                prefs
                    .edit()
                    .putBoolean(
                        context.getString(R.string.pref_detailed_image_description_key),
                        buttonClicked == DialogInterface.BUTTON_POSITIVE)
                    .apply();
                analytics.onGeminiOptInEvent(
                    buttonClicked == DialogInterface.BUTTON_POSITIVE
                        ? GEMINI_OPT_IN_CONSENT
                        : GEMINI_OPT_IN_DISSENT,
                    /* serverSide= */ true);

                int optInCount =
                    prefs.getInt(
                        context.getString(R.string.pref_gemini_repeat_opt_in_count_key), 0);
                if (optInCount < GEMINI_REPEAT_OPT_IN_CONFIRMED_COUNT) {
                  SharedPreferencesUtils.putIntPref(
                      prefs,
                      context.getResources(),
                      R.string.pref_gemini_repeat_opt_in_count_key,
                      ++optInCount);
                }
              }
              default -> {}
            }
          }

          @Override
          public void handleDialogDismiss() {
            if (nodeToBeDetailDescribed == null) {
              return;
            }
            if (SharedPreferencesUtils.getBooleanPref(
                prefs,
                context.getResources(),
                R.string.pref_detailed_image_description_key,
                R.bool.pref_detailed_image_description_default)) {
              pipeline.returnFeedback(
                  EVENT_ID_UNTRACKED,
                  Feedback.performDetailedImageCaption(nodeToBeDetailDescribed));
            }
          }
        };
    screenOverviewOptInDialog =
        new GeminiOptInDialog(
            service,
            R.string.title_gemini_screen_overview_result_dialog,
            true,
            R.string.dialog_message_screen_overview_promotion,
            R.string.positive_button_gemini_opt_in_dialog,
            -1) {
          @Override
          public void handleDialogClick(int buttonClicked) {
            switch (buttonClicked) {
              case DialogInterface.BUTTON_POSITIVE, DialogInterface.BUTTON_NEGATIVE -> {
                prefs
                    .edit()
                    .putBoolean(
                        context.getString(R.string.pref_opt_in_screen_overview_key),
                        buttonClicked == DialogInterface.BUTTON_POSITIVE)
                    .apply();
                analytics.onScreenOverviewOptInEvent(
                    buttonClicked == DialogInterface.BUTTON_POSITIVE
                        ? GEMINI_OPT_IN_CONSENT
                        : GEMINI_OPT_IN_DISSENT);
              }
              default -> {}
            }
          }

          @Override
          public void handleDialogDismiss() {
            if (nodeToBeDetailDescribed == null) {
              return;
            }
            if (SharedPreferencesUtils.getBooleanPref(
                prefs,
                context.getResources(),
                R.string.pref_opt_in_screen_overview_key,
                R.bool.pref_opt_in_screen_overview_default)) {
              pipeline.returnFeedback(
                  EVENT_ID_UNTRACKED, Feedback.performScreenOverview(nodeToBeDetailDescribed));
            }
          }
        };
    geminiNanoOptInDialog =
        new GeminiOptInDialog(
            service,
            R.string.title_on_device_gemini_opt_in_dialog,
            true,
            R.string.dialog_message_on_device_detailed_ai_promotion,
            R.string.positive_button_gemini_nano_opt_in_dialog,
            /* negativeButtonResId= */ -1) {
          @Override
          public void handleDialogClick(int buttonClicked) {
            switch (buttonClicked) {
              case DialogInterface.BUTTON_POSITIVE -> {
                prefs
                    .edit()
                    .putBoolean(
                        context.getString(R.string.pref_auto_on_devices_image_description_key),
                        true)
                    .apply();
                analytics.onGeminiOptInEvent(GEMINI_OPT_IN_CONSENT, /* serverSide= */ false);
              }
              case DialogInterface.BUTTON_NEGATIVE -> {
                prefs
                    .edit()
                    .putBoolean(
                        context.getString(R.string.pref_auto_on_devices_image_description_key),
                        false)
                    .apply();
                analytics.onGeminiOptInEvent(GEMINI_OPT_IN_DISSENT, /* serverSide= */ false);
              }
              default -> {}
            }
          }

          @Override
          public void handleDialogDismiss() {
            if (nodeToBeDetailDescribed == null) {
              return;
            }
            if (SharedPreferencesUtils.getBooleanPref(
                prefs,
                context.getResources(),
                R.string.pref_auto_on_devices_image_description_key,
                R.bool.pref_auto_on_device_image_description_default)) {
              pipeline.returnFeedback(
                  EVENT_ID_UNTRACKED,
                  Feedback.performDetailedOnDeviceImageCaption(nodeToBeDetailDescribed));
            }
          }
        };
    configImageDescriptionDialog =
        new GeminiOptInDialog(
            service,
            R.string.dialog_title_turn_on_image_description,
            false,
            -1,
            R.string.positive_button_turn_on_image_descriptions_dialog,
            R.string.delete_dialog_negative_button_text) {
          @Override
          public void handleDialogClick(int buttonClicked) {
            switch (buttonClicked) {
              case DialogInterface.BUTTON_POSITIVE ->
                  pipeline.returnFeedback(
                      EVENT_ID_UNTRACKED,
                      Feedback.triggerIntent(Action.TRIGGER_IMAGE_DESCRIPTIONS_SETTINGS));
              case DialogInterface.BUTTON_NEGATIVE -> {}
              default -> {}
            }
          }

          @Override
          public void handleDialogDismiss() {}
        };
  }

  public static boolean supportsImageCaption(Context context) {
    return FeatureSupport.canTakeScreenShotByAccessibilityService()
        && SandFlyFeatureSupport.supportDynamicFeatures();
  }

  /**
   * Checks if the node needs automatic image captioning depending on the settings in Automatic
   * Image Description Settings page.
   */
  public static boolean needAutomaticCaptioning(
      Context context, AccessibilityNodeInfoCompat node, boolean hasAiCore) {
    CaptionNodeType captionNodeType = getCaptionNodeType(context, node, /* needSizeCheck= */ false);
    if (captionNodeType == NONE) {
      // No setting captions such a node, and the size check only rules out more. This runs for
      // every focus event, so the settings are not read for it.
      return false;
    }
    SharedPreferences prefs = SharedPreferencesUtils.getSharedPreferences(context);
    return needAutomaticIconDetection(context, prefs, captionNodeType)
        || needAutomaticImageDescription(
            context, prefs, getCaptionNodeType(context, node, true), hasAiCore)
        || needAutomaticTextRecognition(context, prefs, captionNodeType);
  }

  public static boolean supportsIconDetection(Context context) {
    return FeatureSupport.canTakeScreenShotByAccessibilityService()
        && SandFlyFeatureSupport.supportDynamicFeatures()
        && ImageCaptioner.isSupportIconDetection();
  }

  public static boolean supportsImageDescription(Context context) {
    return FeatureSupport.canTakeScreenShotByAccessibilityService()
        && SandFlyFeatureSupport.supportDynamicFeatures()
        && FeatureFlagReader.enableImageDescription(context)
        && ImageDescriptionProcessor.isSupportImageDescription();
  }

  public static boolean isSupportIconDetection() {
    return supportIconDetection;
  }

  @VisibleForTesting
  public static void setSupportIconDetection(boolean supportIconDetection) {
    ImageCaptioner.supportIconDetection = supportIconDetection;
  }

  /** Checks if the library can be downloaded for onboarding and tutorial pages. */
  public boolean needDownloadDialog(CaptionType type, Requester requester) {
    return moduleStateManager.needDownloadDialog(type, requester);
  }

  /**
   * Shows a download dialog or speaks the downloading or downloaded hint for onboarding and
   * tutorial pages
   */
  public void showDownloadDialogOrAnnounceState(CaptionType type, Requester requester) {
    if (moduleStateManager.showDownloadDialog(type, requester, /* node= */ null)) {
      return;
    }
    int announcement = moduleStateManager.getStateAnnouncement(type);
    if (announcement == -1) {
      return;
    }
    returnFeedback(announcement);
  }

  /**
   * Shows the download confirmation dialog if the Talkback supports the feature and the module
   * hasn't been downloaded.
   */
  private boolean showDownloadDialog(
      CaptionType captionType, AccessibilityNodeInfoCompat node, Requester requester) {
    return moduleStateManager.showDownloadDialog(captionType, requester, node);
  }

  public boolean initIconDetection() {
    if (!moduleStateManager.isLibraryReady(ICON_LABEL)) {
      return false;
    }

    if (iconAnnotationsDetector != null) {
      // Icon detector has been initialized.
      return true;
    }

    if (!moduleStateManager.installModule(ICON_LABEL)) {
      // Icon detection module install failed.
      return false;
    }

    try {
      iconAnnotationsDetector =
          IconAnnotationsDetectorFactory.create(service.getApplicationContext());
    } catch (UnsatisfiedLinkError error) {
      LogUtils.e(TAG, error.getMessage());
      return false;
    }

    if (iconAnnotationsDetector == null) {
      return false;
    }

    imageCaptionStorage.setIconAnnotationsDetector(iconAnnotationsDetector);
    startIconDetector();
    return true;
  }

  @VisibleForTesting
  void startIconDetector() {
    if (iconAnnotationsDetector != null) {
      synchronized (this) {
        if (!iconAnnotationsDetectorStarted) {
          iconAnnotationsDetectorStarted = true;
          iconAnnotationsDetector.start();
        }
      }
    }
  }

  @VisibleForTesting
  void shutdownIconDetector() {
    removeMessages(MSG_RESULT_TIMEOUT);
    abandonCaptionResults();

    if (iconAnnotationsDetector != null) {
      synchronized (this) {
        if (iconAnnotationsDetectorStarted) {
          iconAnnotationsDetectorStarted = false;
          iconAnnotationsDetector.shutdown();
        }
      }
      iconAnnotationsDetector = null;
    }
  }

  public boolean descriptionLibraryReady() {
    return moduleStateManager.isLibraryReady(IMAGE_DESCRIPTION);
  }

  @CanIgnoreReturnValue
  public boolean initImageDescription() {
    if (!moduleStateManager.isLibraryReady(IMAGE_DESCRIPTION)) {
      return false;
    }

    if (imageDescriptionProcessor != null || isImageDescriptionProcessorInitializing) {
      // ImageDescriptionProcessor has been initialized or is initializing.
      return true;
    }

    if (!moduleStateManager.installModule(IMAGE_DESCRIPTION)) {
      // Image description module install failed.
      return false;
    }
    isImageDescriptionProcessorInitializing = true;
    initImageDescriptionProcessFuture =
        executorService.submit(
            () -> {
              LogUtils.v(TAG, "Creating ImageDescriptionProcessor...");
              if (imageDescriptionProcessor != null) {
                LogUtils.v(TAG, "ImageDescriptionProcessor created");
                isImageDescriptionProcessorInitializing = false;
                return true;
              }

              try {
                imageDescriptionProcessor = new ImageDescriptionProcessor(service, analytics);
                LogUtils.v(TAG, "ImageDescriptionProcessor initialized.");
                return true;
              } catch (UnsatisfiedLinkError error) {
                LogUtils.e(TAG, error.getMessage());
                return false;
              } finally {
                isImageDescriptionProcessorInitializing = false;
              }
            });
    return true;
  }

  private void shutdownImageDescription() {
    LogUtils.v(
        TAG,
        "shutdownImageDescription isImageDescriptionProcessorInitializing=%b",
        isImageDescriptionProcessorInitializing);
    shutDownImageDescriptionProcessFuture =
        executorService.submit(
            () -> {
              isImageDescriptionProcessorInitializing = false;
              if (imageDescriptionProcessor != null) {
                imageDescriptionProcessor.stop();
                imageDescriptionProcessor = null;
                LogUtils.v(TAG, "ImageDescriptionProcessor stopped.");
              }
              return true;
            });
  }

  public void shutdown() {
    isShutdown = true;
    // Ends all requests, so that results that come later are ignored.
    clearRequests();
    shutdownPreparationExecutor();
    dismissQuestionDialog();
    shutdownIconDetector();
    shutdownImageDescription();
    closeTextRecognizer();
    moduleStateManager.shutdown();

    SharedPreferencesUtils.getSharedPreferences(service)
        .unregisterOnSharedPreferenceChangeListener(this);
  }

  public void setPipeline(Pipeline.FeedbackReturner pipeline) {
    this.pipeline = pipeline;
    moduleStateManager.setPipeline(pipeline);
    moduleStateManager.setDownloadStateListener(
        new ManualDownloadStateListener(
            service,
            pipeline,
            analytics,
            this,
            DownloadStateListenerResources.ALL,
            ImageCaptionPreferenceKeys.ALL,
            DownloadDialogResources.ALL.moduleSizeInMb,
            ImageCaptionLogKeys.ALL) {
          @Override
          void initialize() {
            initIconDetection();
            initImageDescription();
          }
        },
        new ManualDownloadStateListener(
            service,
            pipeline,
            analytics,
            this,
            DownloadStateListenerResources.ICON_DETECTION,
            ImageCaptionPreferenceKeys.ICON_DETECTION,
            DownloadDialogResources.ICON_DETECTION.moduleSizeInMb,
            ImageCaptionLogKeys.ICON_DETECTION) {
          @Override
          void initialize() {
            initIconDetection();
          }
        },
        new ManualDownloadStateListener(
            service,
            pipeline,
            analytics,
            this,
            DownloadStateListenerResources.IMAGE_DESCRIPTION,
            ImageCaptionPreferenceKeys.IMAGE_DESCRIPTION,
            DownloadDialogResources.IMAGE_DESCRIPTION.moduleSizeInMb,
            ImageCaptionLogKeys.IMAGE_DESCRIPTION) {
          @Override
          void initialize() {
            initImageDescription();
          }
        });
  }

  public void setActorState(ActorState actorState) {
    this.actorState = actorState;
    moduleStateManager.setActorState(actorState);
  }

  @Override
  public void handle(EventInterpretation interpretation, @Nullable Performance.EventId eventId) {
    // Performs other image captions if there is a node waited for recognition.
    if (interpretation.areWindowsStable() && queuedNode != null) {
      pipeline.returnFeedback(
          EVENT_ID_UNTRACKED,
          Feedback.performImageCaptions(queuedNode, /* isUserRequested= */ true));
      queuedNode = null;
    }
  }

  @Override
  public void newItemFocused(
      AccessibilityNodeInfo nodeInfo, Interpretation.AccessibilityFocused axFocused) {
    // An automatic screenshot preparation for another node is out of date.
    if (currentPreparation != null
        && !currentPreparation.isUserRequested
        && (nodeInfo == null
            || currentPreparation.node == null
            || !nodeInfo.equals(currentPreparation.node.unwrap()))) {
      cancelPreparation();
    }
    @Nullable CaptionResult currentCaption = captionResults.getCaptionResult(requestId);
    if (currentCaption == null || currentCaption.isFinished()) {
      return;
    }
    if (!currentCaption.isUserRequest) {
      pipeline.returnFeedback(
          EVENT_ID_UNTRACKED, Feedback.geminiAction(GeminiRequest.Action.MUTE_GEMINI_SOUND));
    }
  }

  /**
   * Shows the confirmation dialog to download the icon detection and image description module, or
   * performs image captions for the given node.
   *
   * @return false, the caption request has not been performed and must wait until the icon
   *     detection module is installed or the dialog is cancelled.
   */
  public boolean confirmDownloadAndPerformCaption(AccessibilityNodeInfoCompat node) {
    if (!canTakeScreenshot()) {
      analytics.onImageCaptionEvent(IMAGE_CAPTION_EVENT_CANNOT_PERFORM_WHEN_SCREEN_HIDDEN);
      returnFeedback(R.string.image_caption_with_hide_screen);
      return true;
    }

    if (moduleStateManager.isLibraryReady(ICON_LABEL) && iconAnnotationsDetector == null) {
      initIconDetection();
    }
    boolean iconDetectionAvailable = (iconAnnotationsDetector != null);

    if (moduleStateManager.isLibraryReady(IMAGE_DESCRIPTION) && imageDescriptionProcessor == null) {
      initImageDescription();
    }
    boolean imageDescriptionAvailable =
        (imageDescriptionProcessor != null) || isImageDescriptionProcessorInitializing;

    CaptionType captionType =
        supportsImageDescription(service)
            ? ImageCaptionUtils.getPreferredModuleOnNode(service, node)
            : ICON_LABEL;
    LogUtils.v(
        TAG,
        "iconDetectionAvailable=%s, imageDescriptionAvailable=%s, captionType = %s",
        iconDetectionAvailable,
        imageDescriptionAvailable,
        captionType);

    // Shows a dialog to download icon detection module for small size images; shows a dialog to
    // download image description module for large size images. Only one dialog will be shown.
    if ((captionType == ICON_LABEL && !iconDetectionAvailable)
        || (captionType == IMAGE_DESCRIPTION && !imageDescriptionAvailable)) {
      if (showDownloadDialog(captionType, node, MENU)) {
        return false;
      }
    }

    caption(node, /* isUserRequested= */ true);
    return true;
  }

  /**
   * Shows the Gemini opt-in dialog.
   *
   * @param node The focused node which is the potential target to be detailed described.
   * @param featureType to specify which Gemini service TalkBack user's opt-in now.
   */
  public boolean geminiOptInForManualTrigger(
      AccessibilityNodeInfoCompat node, @GeminiFeatureType int featureType) {
    nodeToBeDetailDescribed = node;
    if (featureType == GEMINI_DESCRIBE_IMAGE) {
      geminiOptInDialog.showDialog();
      int optInPopCount =
          prefs.getInt(service.getString(R.string.pref_gemini_repeat_opt_in_pop_key), 0);
      SharedPreferencesUtils.putIntPref(
          prefs,
          service.getResources(),
          R.string.pref_gemini_repeat_opt_in_pop_key,
          ++optInPopCount);
      analytics.onGeminiOptInEvent(GEMINI_OPT_IN_SHOW_DIALOG, /* serverSide= */ true);
    } else {
      screenOverviewOptInDialog.showDialog();
      analytics.onScreenOverviewOptInEvent(GEMINI_OPT_IN_SHOW_DIALOG);
    }

    return true;
  }

  /**
   * Shows the Gemini On-device opt-in dialog.
   *
   * @param node The focused node which is the potential target to be detailed described.
   */
  public boolean geminiOnDeviceOptInForManualTrigger(AccessibilityNodeInfoCompat node) {
    nodeToBeDetailDescribed = node;
    geminiNanoOptInDialog.showDialog();
    analytics.onGeminiOptInEvent(GEMINI_OPT_IN_SHOW_DIALOG, /* serverSide= */ false);

    return true;
  }

  public boolean geminiConfigDetailedImageDescriptionTrigger(AccessibilityNodeInfoCompat node) {
    configImageDescriptionDialog.showDialog();

    return true;
  }

  /**
   * Creates a {@link CaptionRequest} to perform corresponding image caption or reads out the result
   * if it exists in the cache.
   */
  public boolean caption(AccessibilityNodeInfoCompat node, boolean isUserRequested) {
    @Nullable ImageNode savedResult = imageCaptionStorage.getCaptionResults(node);
    analytics.onImageCaptionEvent(IMAGE_CAPTION_EVENT_CAPTION_REQUEST);

    if (!canTakeScreenshot()) {
      analytics.onImageCaptionEvent(IMAGE_CAPTION_EVENT_CANNOT_PERFORM_WHEN_SCREEN_HIDDEN);
      if (isUserRequested) {
        returnFeedback(R.string.image_caption_with_hide_screen);
      }
      return false;
    }

    if (isUserRequested) {
      // Spoken anyway, so the next description doesn't take a spoken output meant for this one.
      AiResultOutput.request(false);
      analytics.onImageCaptionEvent(IMAGE_CAPTION_EVENT_CAPTION_REQUEST_MANUAL);
      // If the caption request is triggered by users from TalkBack menu, TalkBack always performs
      // it even if the result has existed in the cache.
    } else {
      if (savedResult != null) {
        analytics.onImageCaptionEvent(IMAGE_CAPTION_EVENT_IMAGE_CAPTION_CACHE_HIT);
        // Caption results for the focused view will be read out by node_text_or_label method of the
        // compositor.
        return true;
      }
      // Only the engines that are turned on and ready count, so that no screenshot is taken and
      // prepared for nothing.
      if (!hasAutomaticCaptionEngine(
          node,
          actorState.getGeminiState().hasAiCore(),
          /* descriptionMayBeReady= */ true,
          /* skipCachedIconLabel= */ false)) {
        LogUtils.v(TAG, "caption(): no automatic caption engine for the node.");
        return true;
      }
    }

    if (iconAnnotationsDetector != null) {
      if (!iconAnnotationsDetectorStarted) {
        startIconDetector();
      }
    }

    addScreenshotRequest(
        new ScreenshotCaptureRequest(
            service,
            node,
            this::onScreenshotCapturePending,
            this::handleScreenshotCaptureResponse,
            isUserRequested));
    return true;
  }

  /** Performs image captioning on the given {@link AccessibilityNodeInfoCompat} by Gemini. */
  public boolean captionWithGemini(AccessibilityNodeInfoCompat node) {
    if (!canTakeScreenshot()) {
      returnFeedback(R.string.image_caption_with_hide_screen);
      return false;
    }

    ScreenshotCaptureRequest screenshotCaptureRequest =
        new ScreenshotCaptureRequest(
            service,
            node,
            this::onScreenshotCapturePending,
            (request, focusedNode, screenCapture, isUserRequested, captureByWindow) -> {
              processImageCaptioningWithGemini(
                  request,
                  focusedNode,
                  screenCapture,
                  isUserRequested,
                  captureByWindow,
                  /* isToAiCore= */ false);
            },
            /* isUserRequested= */ true);
    addScreenshotRequest(screenshotCaptureRequest);
    return true;
  }

  public boolean geminiScreenOverview(AccessibilityNodeInfoCompat node) {
    if (!canTakeScreenshot()) {
      returnFeedback(R.string.image_caption_with_hide_screen);
      return false;
    }

    ScreenshotCaptureRequest screenshotCaptureRequest =
        new ScreenshotCaptureRequest(
            service,
            node,
            this::onScreenshotCapturePending,
            this::processScreenDescription,
            /* isUserRequested= */ true);
    addScreenshotRequest(screenshotCaptureRequest);
    return true;
  }

  /** Performs image captioning on the given {@link AccessibilityNodeInfoCompat} by Gemini Nano. */
  public boolean captionWithOnDeviceGemini(AccessibilityNodeInfoCompat node) {
    if (!canTakeScreenshot()) {
      returnFeedback(R.string.image_caption_with_hide_screen);
      return false;
    }

    ScreenshotCaptureRequest screenshotCaptureRequest =
        new ScreenshotCaptureRequest(
            service,
            node,
            this::onScreenshotCapturePending,
            (request, focusedNode, screenCapture, isUserRequested, captureByWindow) -> {
              processImageCaptioningWithGemini(
                  request,
                  focusedNode,
                  screenCapture,
                  isUserRequested,
                  captureByWindow,
                  /* isToAiCore= */ true);
            },
            /* isUserRequested= */ true);
    addScreenshotRequest(screenshotCaptureRequest);
    return true;
  }

  private void processImageCaptioningWithGemini(
      ScreenshotCaptureRequest request,
      AccessibilityNodeInfoCompat focusedNode,
      Bitmap screenCapture,
      boolean isUserRequested,
      boolean captureByWindow,
      boolean isToAiCore) {
    if (screenCapture == null) {
      handleScreenshotCaptureFailure(request, isUserRequested);
      return;
    }

    if (!isUserRequested
        && !hasAutomaticCaptionEngine(
            focusedNode,
            /* hasAiCore= */ true,
            /* descriptionMayBeReady= */ false,
            /* skipCachedIconLabel= */ false)) {
      LogUtils.v(TAG, "No automatic caption for the screenshot. Perform the next request.");
      recycle(screenCapture);
      screenshotRequests.performNextRequest(request);
      return;
    }

    prepareScreens(
        request,
        focusedNode,
        screenCapture,
        isUserRequested,
        captureByWindow,
        screens ->
            captionPreparedScreensWithGemini(
                request, focusedNode, screens, isUserRequested, isToAiCore));
  }

  /** Starts the caption requests, with Gemini for the image description, for prepared screens. */
  private void captionPreparedScreensWithGemini(
      ScreenshotCaptureRequest request,
      AccessibilityNodeInfoCompat focusedNode,
      ProcessedScreens screens,
      boolean isUserRequested,
      boolean isToAiCore) {
    requestId++;
    if (isUserRequested) {
      AiResultOutput.claim(requestId);
    }
    CaptionResult captionResult =
        new CaptionResult(
            request,
            AccessibilityNode.takeOwnership(focusedNode),
            isUserRequested,
            /* isImageDescriptionByGemini= */ true);
    captionResults.addResultAndCleanOldOnes(requestId, captionResult, isUserRequested);
    // For Bitmap recycle.
    captionResult.addUsedScreenshot(screens.croppedScreenCapture());
    if (!screens.croppedScreenCapture().equals(screens.blockedScreenCapture())) {
      // To avoid recycle the same image twice, check if the two images are the same objects.
      captionResult.addUsedScreenshot(screens.blockedScreenCapture());
    }

    boolean hasCaptionRequest = false;
    CaptionNodeType captionNodeType =
        getCaptionNodeType(service, focusedNode, /* needSizeCheck= */ false);
    // Text recognition
    if (isUserRequested || needAutomaticTextRecognition(service, prefs, captionNodeType)) {
      addCaptionRequest(requestId, focusedNode, screens.croppedScreenCapture(), isUserRequested);
      hasCaptionRequest = true;
    } else {
      // No need to perform text recognition.
      captionResult.setOcrText(null);
    }

    // Icon detection
    if (iconAnnotationsDetector != null
        && (isUserRequested || needAutomaticIconDetection(service, prefs, captionNodeType))) {
      addIconDetectionRequest(
          requestId, focusedNode, screens.blockedScreenCapture(), isUserRequested);
      hasCaptionRequest = true;
    } else {
      // No need to perform icon detection
      captionResult.setIconLabel(null);
    }

    // Image description with Gemini
    if (isUserRequested
        || needAutomaticImageDescription(
            service,
            prefs,
            getCaptionNodeType(service, focusedNode, /* needSizeCheck= */ true),
            /* hasAiCore= */ true)) {
      if (isToAiCore) {
        pipeline.returnFeedback(
            EVENT_ID_UNTRACKED,
            Feedback.geminiOnDeviceImageCaptioning(
                requestId, screens.croppedScreenCapture(), isUserRequested));
      } else {
        pipeline.returnFeedback(
            EVENT_ID_UNTRACKED,
            Feedback.geminiRequest(
                requestId,
                service.getResources().getString(R.string.image_caption_with_gemini_prefix),
                screens.croppedScreenCapture()));
      }
      hasCaptionRequest = true;
    } else {
      // No need to perform image description
      captionResult.setImageDescription(null);
    }

    if (hasCaptionRequest) {
      return;
    }

    // No result will finish the caption result, so it goes now.
    captionResult.recycleAndClearScreenshots();
    captionResults.removeCaptionResult(requestId);
    screenshotRequests.performNextRequest(request);
  }

  private void processScreenDescription(
      ScreenshotCaptureRequest request,
      AccessibilityNodeInfoCompat focusedNode,
      Bitmap screenCapture,
      boolean isUserRequested,
      boolean captureByWindow) {
    if (screenCapture == null) {
      handleScreenshotCaptureFailure(request, isUserRequested);
      return;
    }
    // The capture is compressed, then recycled, off the main thread, where its key is made too.
    DataFieldUtils.encodeImageInBackground(
        screenCapture,
        /* recycle= */ true,
        screenKey(focusedNode, screenCapture, captureByWindow),
        (imageBytes, key) -> {
          if (isShutdown) {
            return;
          }
          if (imageBytes == null) {
            handleScreenshotCaptureFailure(request, isUserRequested);
            return;
          }
          requestId++;
          AiResultOutput.claim(requestId);
          pipeline.returnFeedback(
              EVENT_ID_UNTRACKED,
              Feedback.geminiScreenOverview(requestId, focusedNode, imageBytes, key));
          screenshotRequests.performNextRequest(request);
        });
  }

  /**
   * Makes the key that a description of the screenshot {@code screenCapture} is saved under, or
   * null while Save descriptions is off. The status bar and the navigation bar, whose clock and
   * icons change while the screen stays the same, are left out of a screenshot of the whole screen.
   */
  private @Nullable Function<Bitmap, String> screenKey(
      @Nullable AccessibilityNodeInfoCompat node, Bitmap screenCapture, boolean captureByWindow) {
    if (!SavedDescriptions.isOn(service, prefs)) {
      return null;
    }
    int height = screenCapture.getHeight();
    int width = screenCapture.getWidth();
    int top = 0;
    int bottom = 0;
    if (!captureByWindow) {
      Rect bounds = new Rect();
      for (AccessibilityWindowInfo window :
          AccessibilityServiceCompatUtils.getSystemWindows(service)) {
        window.getBoundsInScreen(bounds);
        // A bar across the screen at its top or bottom; not the notification shade.
        if (bounds.height() >= height / 4 || bounds.width() < width / 2) {
          continue;
        }
        if (bounds.top <= 0) {
          top = Math.max(top, bounds.bottom);
        } else if (bounds.bottom >= height) {
          bottom = Math.max(bottom, height - bounds.top);
        }
      }
    }
    String details =
        AiAnswerLanguage.phrase(service, AiAnswerLanguage.Subject.SCREEN)
            + "\n"
            + (node == null ? "" : String.valueOf(node.getPackageName()));
    int skipTop = top;
    int skipBottom = bottom;
    return bitmap ->
        DescriptionKey.of(bitmap, DescriptionKey.SCREEN, details, skipTop, skipBottom);
  }

  /**
   * Takes a screenshot of the screen, or of {@code node} when {@code wholeScreen} is false, and
   * records a question about it with SandFly's dictation. The answer is spoken. While a question is
   * recorded, this stops recording instead.
   */
  public boolean askAboutScreenshot(AccessibilityNodeInfoCompat node, boolean wholeScreen) {
    if (SandflyDictation.isListening()) {
      SandflyDictation.stop();
      return true;
    }
    if (!canTakeScreenshot()) {
      returnFeedback(R.string.image_caption_with_hide_screen);
      return false;
    }

    addScreenshotRequest(
        new ScreenshotCaptureRequest(
            service,
            node,
            this::onScreenshotCapturePending,
            (request, focusedNode, screenCapture, isUserRequested, captureByWindow) ->
                processQuestionScreenshot(
                    request, focusedNode, screenCapture, captureByWindow, wholeScreen),
            /* isUserRequested= */ true));
    return true;
  }

  private void processQuestionScreenshot(
      ScreenshotCaptureRequest request,
      AccessibilityNodeInfoCompat focusedNode,
      Bitmap screenCapture,
      boolean captureByWindow,
      boolean wholeScreen) {
    if (screenCapture == null) {
      handleScreenshotCaptureFailure(request, /* isUserRequested= */ true);
      return;
    }
    if (wholeScreen) {
      // The capture is compressed, then recycled, off the main thread.
      DataFieldUtils.encodeImageInBackground(
          screenCapture,
          /* recycle= */ true,
          imageBytes -> {
            if (!isShutdown) {
              askAboutImageBytes(request, wholeScreen, imageBytes);
            }
          });
    } else {
      prepareScreens(
          request,
          focusedNode,
          screenCapture,
          /* isUserRequested= */ true,
          captureByWindow,
          screens -> {
            // A copy of the crop is compressed off the main thread, so the screens can go now.
            DataFieldUtils.encodeImageInBackground(
                screens.croppedScreenCapture(),
                /* recycle= */ false,
                imageBytes -> {
                  if (!isShutdown) {
                    askAboutImageBytes(request, wholeScreen, imageBytes);
                  }
                });
            recycle(screens);
          });
    }
  }

  private void askAboutImageBytes(
      ScreenshotCaptureRequest request, boolean wholeScreen, @Nullable byte[] imageBytes) {
    screenshotRequests.performNextRequest(request);

    if (imageBytes == null) {
      returnFeedback(R.string.gemini_screenshot_unavailable);
      return;
    }
    askByVoice(wholeScreen, imageBytes);
  }

  /**
   * Records the question with SandFly's dictation, which stops after a pause in speech, and sends it
   * with {@code imageBytes}. When recording can't start, other than for the microphone permission
   * or a dictation in progress, a text field for the question opens instead.
   */
  private void askByVoice(boolean wholeScreen, byte[] imageBytes) {
    dismissQuestionDialog();
    // The callback is called at once, with null, when recording can't start.
    boolean[] starting = {true};
    boolean started =
        SandflyDictation.listen(
            text -> {
              if (starting[0]) {
                return Unit.INSTANCE;
              }
              // Dictation says when nothing was recognized.
              String question = text == null ? "" : text.trim();
              if (!question.isEmpty()) {
                pipeline.returnFeedback(
                    EVENT_ID_UNTRACKED,
                    wholeScreen
                        ? Feedback.geminiRequestScreenQna(question, imageBytes)
                        : Feedback.geminiRequestImageQna(question, imageBytes));
              }
              return Unit.INSTANCE;
            });
    starting[0] = false;
    if (started
        || SandflyDictation.isActive()
        || ContextCompat.checkSelfPermission(service, Manifest.permission.RECORD_AUDIO)
            != PackageManager.PERMISSION_GRANTED) {
      return;
    }
    questionDialog = new AiQuestionDialog(service, pipeline, wholeScreen, imageBytes);
    questionDialog.show();
  }

  private void dismissQuestionDialog() {
    if (questionDialog != null) {
      questionDialog.dismissDialog();
      questionDialog = null;
    }
  }

  /**
   * Notifies the {@link IconAnnotationsDetector} that the whole screen content has changed if the
   * {@link IconAnnotationsDetector} is not {@code null}.
   *
   * @return {@code true} if {@link IconAnnotationsDetector} is not null
   */
  public boolean clearWholeScreenCache() {
    if (iconAnnotationsDetector == null) {
      return false;
    }

    iconAnnotationsDetector.clearWholeScreenCache();
    return true;
  }

  /**
   * Notifies the {@link IconAnnotationsDetector} that the content inside the specific {@code rect}
   * has changed if the {@link IconAnnotationsDetector} is not {@code null}.
   *
   * @return {@code true} if {@link IconAnnotationsDetector} is not null
   */
  public boolean clearPartialScreenCache(Rect rect) {
    if (iconAnnotationsDetector == null) {
      return false;
    }

    iconAnnotationsDetector.clearPartialScreenCache(rect);
    return true;
  }

  /**
   * Invalidates cached results for the content inside the {@code rect} because an icon inside a
   * view may change due to the click.
   *
   * @return {@code true} if {@link IconAnnotationsDetector} is not null
   */
  public boolean clearCacheForView(Rect rect) {
    if (iconAnnotationsDetector == null) {
      return false;
    }

    clearPartialScreenCache(rect);

    // In Talkback only the view being focused can be clicked by the user
    @Nullable
    AccessibilityNode focusedNode =
        AccessibilityNode.takeOwnership(
            accessibilityFocusMonitor.getAccessibilityFocus(/* useInputFocusIfEmpty= */ false));
    if (focusedNode == null) {
      return true;
    }
    imageCaptionStorage.invalidateCaptionForNode(focusedNode);
    return true;
  }

  private synchronized LanguageTextRecognizer textRecognizer() {
    if (textRecognizer == null) {
      textRecognizer = new LanguageTextRecognizer(service);
    }
    return textRecognizer;
  }

  private synchronized void closeTextRecognizer() {
    if (textRecognizer != null) {
      textRecognizer.close();
      textRecognizer = null;
    }
  }

  @Override
  public void onSharedPreferenceChanged(SharedPreferences sharedPreferences, String key) {
    if (service.getString(R.string.pref_auto_text_recognition_key).equals(key)
        && !SharedPreferencesUtils.getBooleanPref(
            sharedPreferences,
            service.getResources(),
            R.string.pref_auto_text_recognition_key,
            R.bool.pref_auto_text_recognition_default)) {
      // Describe image makes it again when asked.
      closeTextRecognizer();
      return;
    }

    if (service.getString(ImageCaptionPreferenceKeys.ICON_DETECTION.uninstalledKey).equals(key)
        && moduleStateManager.isLegacyUninstalled(ICON_LABEL)) {
      iconDetectionRequests.clear();
      shutdownIconDetector();
      return;
    }

    if (service.getString(ImageCaptionPreferenceKeys.IMAGE_DESCRIPTION.uninstalledKey).equals(key)
        && moduleStateManager.isLegacyUninstalled(IMAGE_DESCRIPTION)) {
      imageDescriptionRequests.clear();
      shutdownImageDescription();
      return;
    }

    if (service.getString(ImageCaptionPreferenceKeys.ALL.uninstalledKey).equals(key)
        && moduleStateManager.isCombinedUninstalled()) {
      iconDetectionRequests.clear();
      shutdownIconDetector();
      imageDescriptionRequests.clear();
      shutdownImageDescription();
    }
  }

  private boolean canTakeScreenshot() {
    return FeatureSupport.supportTakeScreenshotByWindow()
        || !actorState.getDimScreen().isDimmingEnabled();
  }

  /**
   * Prepares {@code screenCapture} for captioning {@code node} on the preparation thread: blacks
   * out the views and system windows that overlap the node, and crops the node. {@code onPrepared}
   * then gets the screens on the main thread, unless the request was cancelled, the service shut
   * down, or an automatic request is out of date. In those cases the screens are recycled and the
   * next screenshot request starts. This takes ownership of {@code screenCapture}.
   */
  private void prepareScreens(
      ScreenshotCaptureRequest request,
      @Nullable AccessibilityNodeInfoCompat node,
      Bitmap screenCapture,
      boolean isUserRequested,
      boolean captureByWindow,
      ScreensConsumer onPrepared) {
    if (isShutdown) {
      recycle(screenCapture);
      return;
    }
    // The node and window properties are read here; only the search of the node tree and the
    // bitmap work run on the preparation thread.
    Rect nodeBounds = new Rect();
    @Nullable Rect cropBounds = null;
    int offsetX = 0;
    int offsetY = 0;
    List<Rect> windowBlocks = new ArrayList<>();
    @Nullable AccessibilityNodeInfoCompat nodeCopy = null;
    if (node != null) {
      nodeCopy = AccessibilityNodeInfoCompat.obtain(node);
      node.getBoundsInScreen(nodeBounds);
      Rect imageBounds =
          captureByWindow ? getBoundsInWindow(node, screenCapture) : new Rect(nodeBounds);
      if (!imageBounds.isEmpty()) {
        // Overlapping views are found in screen coordinates; a window screenshot starts at the
        // window's origin.
        offsetX = imageBounds.left - nodeBounds.left;
        offsetY = imageBounds.top - nodeBounds.top;
      }
      int focusStrokeWidth = getSandFlyFocusStrokeWidth(prefs, service.getResources());
      cropBounds = new Rect(imageBounds);
      // The bounds are moved inward to make the focus border exclude from the cropped image.
      cropBounds.inset(focusStrokeWidth, focusStrokeWidth);
      if (!FeatureSupport.supportTakeScreenshotByWindow()) {
        for (AccessibilityWindowInfo window :
            AccessibilityServiceCompatUtils.getSystemWindows(service)) {
          if (window.isAccessibilityFocused()) {
            continue;
          }
          Rect windowBounds = new Rect();
          window.getBoundsInScreen(windowBounds);
          if (Rect.intersects(windowBounds, nodeBounds)) {
            windowBlocks.add(windowBounds);
          }
        }
      }
    }

    cancelPreparation();
    Preparation preparation =
        new Preparation(
            request,
            node,
            nodeCopy,
            screenCapture,
            isUserRequested,
            nodeBounds,
            cropBounds,
            offsetX,
            offsetY,
            windowBlocks,
            SystemClock.uptimeMillis() + PREPARATION_TIME_LIMIT_MS,
            onPrepared);
    currentPreparation = preparation;
    try {
      preparationExecutor.execute(preparation);
    } catch (RejectedExecutionException e) {
      LogUtils.e(TAG, "Screenshot preparation was rejected: %s", e);
      currentPreparation = null;
      preparation.discard();
      handleScreenshotCaptureFailure(request, isUserRequested);
    }
  }

  /** Cancels the screenshot preparation in progress, so that it stops and its result is dropped. */
  private void cancelPreparation() {
    if (currentPreparation != null) {
      currentPreparation.cancelled = true;
      currentPreparation = null;
    }
  }

  /** Cancels the automatic screenshot preparation in progress, if there is one. */
  private void cancelAutomaticPreparation() {
    if (currentPreparation != null && !currentPreparation.isUserRequested) {
      cancelPreparation();
    }
  }

  /** Adds a screenshot request; an automatic preparation in progress is then out of date. */
  private void addScreenshotRequest(ScreenshotCaptureRequest request) {
    cancelAutomaticPreparation();
    screenshotRequests.addRequest(request);
  }

  /**
   * Returns whether an automatic caption of {@code node} has an engine that is turned on, applies
   * to the node and is ready, so that a screenshot is worth taking and preparing.
   *
   * @param descriptionMayBeReady whether an image description processor that is still being created
   *     counts as ready
   * @param skipCachedIconLabel whether icon detection is not needed when the icon's label is cached
   */
  private boolean hasAutomaticCaptionEngine(
      @Nullable AccessibilityNodeInfoCompat node,
      boolean hasAiCore,
      boolean descriptionMayBeReady,
      boolean skipCachedIconLabel) {
    if (node == null) {
      return false;
    }
    CaptionNodeType captionNodeType = getCaptionNodeType(service, node, /* needSizeCheck= */ false);
    if (needAutomaticTextRecognition(service, prefs, captionNodeType)) {
      return true;
    }
    IconAnnotationsDetector detector = iconAnnotationsDetector;
    if (detector != null
        && needAutomaticIconDetection(service, prefs, captionNodeType)
        && !(skipCachedIconLabel
            && ENABLE_CACHE_MECHANISM
            && detector.getIconLabel(Locale.ENGLISH, node) != null)) {
      return true;
    }
    boolean descriptionReady =
        hasAiCore
            || imageDescriptionProcessor != null
            || (descriptionMayBeReady && isImageDescriptionProcessorInitializing);
    return descriptionReady
        && needAutomaticImageDescription(
            service,
            prefs,
            getCaptionNodeType(service, node, /* needSizeCheck= */ true),
            hasAiCore);
  }

  @VisibleForTesting
  void setPreparationExecutorForTesting(Executor executor) {
    shutdownPreparationExecutor();
    preparationExecutor = executor;
  }

  private void shutdownPreparationExecutor() {
    if (preparationExecutor instanceof ExecutorService executor) {
      // Preparations that have not started still own their screenshots.
      for (Runnable runnable : executor.shutdownNow()) {
        if (runnable instanceof Preparation preparation) {
          preparation.discard();
        }
      }
    }
  }

  private static ExecutorService createPreparationExecutor() {
    // One thread, which stops when idle. One preparation runs at a time, because a screenshot
    // request stays first in its list until its preparation ends, so the queue stays short.
    ThreadPoolExecutor executor =
        new ThreadPoolExecutor(
            /* corePoolSize= */ 1,
            /* maximumPoolSize= */ 1,
            /* keepAliveTime= */ 10,
            TimeUnit.SECONDS,
            new ArrayBlockingQueue<>(PREPARATION_QUEUE_CAPACITY),
            runnable -> {
              Thread thread = new Thread(runnable, "ScreenshotPreparation");
              thread.setDaemon(true);
              thread.setPriority(Thread.NORM_PRIORITY - 1);
              return thread;
            });
    executor.allowCoreThreadTimeOut(true);
    return executor;
  }

  private static void recycle(@Nullable Bitmap bitmap) {
    if (bitmap != null && !bitmap.isRecycled()) {
      bitmap.recycle();
    }
  }

  private static void recycle(@Nullable ProcessedScreens screens) {
    if (screens == null) {
      return;
    }
    recycle(screens.blockedScreenCapture());
    if (screens.croppedScreenCapture() != screens.blockedScreenCapture()) {
      recycle(screens.croppedScreenCapture());
    }
  }

  /** Gets the screens that a {@link Preparation} made, on the main thread. */
  private interface ScreensConsumer {
    void accept(ProcessedScreens screens);
  }

  /**
   * A screenshot that is prepared on the preparation thread. It owns the screenshot and the
   * bitmaps made from it until it hands them to its {@link ScreensConsumer}, and recycles them on
   * every other path. It ends once, on the main thread.
   */
  private final class Preparation implements Runnable {
    private final ScreenshotCaptureRequest request;
    @Nullable private final AccessibilityNodeInfoCompat node;
    // A copy of the node, read by the preparation thread only.
    @Nullable private final AccessibilityNodeInfoCompat nodeCopy;
    private final boolean isUserRequested;
    private final Rect nodeBounds;
    @Nullable private final Rect cropBounds;
    private final int offsetX;
    private final int offsetY;
    private final List<Rect> windowBlocks;
    private final long deadlineMs;
    private final ScreensConsumer onPrepared;

    /** Set on the main thread, read on the preparation thread. */
    private volatile boolean cancelled;

    // Handed from the main thread to the preparation thread and back by the executor and the
    // handler, which order the accesses.
    @Nullable private Bitmap screenshot;
    @Nullable private ProcessedScreens screens;
    private long blockDurationMs;

    private Preparation(
        ScreenshotCaptureRequest request,
        @Nullable AccessibilityNodeInfoCompat node,
        @Nullable AccessibilityNodeInfoCompat nodeCopy,
        Bitmap screenshot,
        boolean isUserRequested,
        Rect nodeBounds,
        @Nullable Rect cropBounds,
        int offsetX,
        int offsetY,
        List<Rect> windowBlocks,
        long deadlineMs,
        ScreensConsumer onPrepared) {
      this.request = request;
      this.node = node;
      this.nodeCopy = nodeCopy;
      this.screenshot = screenshot;
      this.isUserRequested = isUserRequested;
      this.nodeBounds = nodeBounds;
      this.cropBounds = cropBounds;
      this.offsetX = offsetX;
      this.offsetY = offsetY;
      this.windowBlocks = windowBlocks;
      this.deadlineMs = deadlineMs;
      this.onPrepared = onPrepared;
    }

    @Override
    public void run() {
      try {
        screens = prepare();
      } catch (IllegalArgumentException | IllegalStateException | OutOfMemoryError e) {
        LogUtils.e(TAG, "Screenshot preparation failed: %s", e);
      } finally {
        // Recycled unless prepare() passed it on.
        recycle(screenshot);
        screenshot = null;
        if (!ImageCaptioner.this.post(this::finishOnMainThread)) {
          discard();
        }
      }
    }

    private @Nullable ProcessedScreens prepare() {
      Bitmap source = screenshot;
      if (source == null || cancelled) {
        return null;
      }
      long startTime = SystemClock.uptimeMillis();
      List<Rect> blocks = new ArrayList<>();
      if (nodeCopy != null) {
        boolean complete =
            ScreenshotPreparation.findOverlapsOfNode(
                nodeCopy,
                nodeBounds,
                () -> cancelled || SystemClock.uptimeMillis() > deadlineMs,
                blocks);
        if (cancelled) {
          return null;
        }
        if (!complete) {
          LogUtils.w(
              TAG,
              "The search for overlapping views stopped at a limit, after %d views",
              blocks.size());
        }
        for (Rect block : blocks) {
          block.offset(offsetX, offsetY);
        }
      }
      blocks.addAll(windowBlocks);

      @Nullable Bitmap blocked = ScreenshotPreparation.blackOut(source, blocks);
      if (blocked == null) {
        blocked = source;
      } else {
        source.recycle();
      }
      screenshot = null;
      blockDurationMs = SystemClock.uptimeMillis() - startTime;
      try {
        if (cancelled) {
          return null;
        }
        Bitmap cropped = ScreenshotPreparation.crop(blocked, cropBounds);
        if (cropped == null) {
          return null;
        }
        ProcessedScreens result = ProcessedScreens.create(blocked, cropped);
        blocked = null;
        return result;
      } finally {
        recycle(blocked);
      }
    }

    /** Recycles what this owns, for a preparation that won't end on the main thread. */
    private void discard() {
      recycle(screenshot);
      screenshot = null;
      recycle(screens);
      screens = null;
    }

    private void finishOnMainThread() {
      if (currentPreparation == this) {
        currentPreparation = null;
      }
      @Nullable ProcessedScreens prepared = screens;
      screens = null;
      if (isShutdown) {
        recycle(prepared);
        return;
      }
      if (cancelled || (!isUserRequested && isOutOfDate())) {
        LogUtils.v(TAG, "Drop the screenshot of a node that no longer needs a caption.");
        recycle(prepared);
        screenshotRequests.performNextRequest(request);
        return;
      }
      primeLogImageCaptionEvent(IMAGE_CAPTION_IMAGE_PROCESS_BLOCK_OVERLAY, blockDurationMs);
      if (prepared == null) {
        handleScreenshotCaptureFailure(request, isUserRequested);
        return;
      }
      onPrepared.accept(prepared);
    }

    /** Returns whether a newer screenshot request waits, or the node no longer has focus. */
    private boolean isOutOfDate() {
      if (screenshotRequests.getWaitingRequestSize() > 0 || node == null) {
        return true;
      }
      @Nullable
      AccessibilityNodeInfoCompat focusedNode =
          accessibilityFocusMonitor.getAccessibilityFocus(/* useInputFocusIfEmpty= */ false);
      return !node.equals(focusedNode);
    }
  }

  @VisibleForTesting
  void handleScreenshotCaptureResponse(
      ScreenshotCaptureRequest request,
      AccessibilityNodeInfoCompat node,
      @Nullable Bitmap screenCapture,
      boolean isUserRequested,
      boolean captureByWindow) {
    if (screenCapture == null) {
      handleScreenshotCaptureFailure(request, isUserRequested);
      return;
    }

    LogUtils.v(TAG, "onScreenCaptureFinish() taking screenshot is successful.");

    // Image captioning with Gemini(auto-triggered).
    if (actorState.getGeminiState().hasAiCore()) {
      if (!isUserRequested) {
        LogUtils.v(TAG, "onScreenCaptureFinish(): auto-caption with Gemini");
        processImageCaptioningWithGemini(
            request,
            node,
            screenCapture,
            /* isUserRequested= */ false,
            captureByWindow,
            /* isToAiCore= */ true);
        return;
      } else {
        LogUtils.w(TAG, "Shouldn't trigger manual image description with AiCore here.");
      }
    }

    if (!isUserRequested
        && !hasAutomaticCaptionEngine(
            node,
            /* hasAiCore= */ false,
            /* descriptionMayBeReady= */ false,
            /* skipCachedIconLabel= */ true)) {
      LogUtils.v(TAG, "No automatic caption for the screenshot. Perform the next request.");
      recycle(screenCapture);
      screenshotRequests.performNextRequest(request);
      return;
    }

    prepareScreens(
        request,
        node,
        screenCapture,
        isUserRequested,
        captureByWindow,
        screens -> captionPreparedScreens(request, node, screens, isUserRequested));
  }

  /** Starts the caption requests for the prepared screens. */
  private void captionPreparedScreens(
      ScreenshotCaptureRequest request,
      AccessibilityNodeInfoCompat node,
      ProcessedScreens screens,
      boolean isUserRequested) {
    requestId++;

    CaptionResult captionResult =
        new CaptionResult(request, AccessibilityNode.takeOwnership(node), isUserRequested);
    captionResults.addResultAndCleanOldOnes(requestId, captionResult, isUserRequested);
    // For Bitmap recycle.
    captionResult.addUsedScreenshot(screens.blockedScreenCapture());
    if (!screens.croppedScreenCapture().equals(screens.blockedScreenCapture())) {
      captionResult.addUsedScreenshot(screens.croppedScreenCapture());
    }
    sendResultTimeoutMessage();

    CaptionNodeType captionNodeType = getCaptionNodeType(service, node, /* needSizeCheck= */ false);
    boolean hasCaptionRequest = false;
    // Icon detection.
    if (iconAnnotationsDetector == null
        || (!isUserRequested && !needAutomaticIconDetection(service, prefs, captionNodeType))) {
      // Not support icon detection or automatic icon description is disabled.
      captionResult.setIconLabel(null);
    } else {
      // If the label for the matched icon is available in English, there is no need to process
      // the screenshot to detect icons. And it is possible that the label for the matched icon is
      // available in English but not available in current speech language.
      CharSequence iconLabel =
          ENABLE_CACHE_MECHANISM
              ? iconAnnotationsDetector.getIconLabel(Locale.ENGLISH, node)
              : null;
      if (iconLabel == null) {
        addIconDetectionRequest(requestId, node, screens.blockedScreenCapture(), isUserRequested);
        hasCaptionRequest = true;
      } else {
        analytics.onImageCaptionEvent(IMAGE_CAPTION_EVENT_IMAGE_CAPTION_CACHE_HIT);
        LogUtils.v(TAG, "handleScreenshotCaptureResponse(): Icon label exists. icon=%s", iconLabel);
        captionResult.setIconLabel(Result.create(ICON_LABEL, iconLabel));
      }
    }

    // Text recognition.
    if (!isUserRequested && !needAutomaticTextRecognition(service, prefs, captionNodeType)) {
      // Automatic text recognition is disabled.
      captionResult.setOcrText(null);
    } else {
      addCaptionRequest(requestId, node, screens.croppedScreenCapture(), isUserRequested);
      hasCaptionRequest = true;
    }

    // Image description with Garcon.
    if (imageDescriptionProcessor == null) {
      // Image description isn't supported or ready.
      captionResult.setImageDescription(null);
      if (isImageDescriptionProcessorInitializing) {
        LogUtils.v(TAG, "Image description process is initializing...");
      }
    } else if (!isUserRequested
        && !needAutomaticImageDescription(
            service,
            prefs,
            getCaptionNodeType(service, node, /* needSizeCheck= */ true),
            /* hasAiCore= */ false)) {
      // Automatic image description is disabled.
      captionResult.setImageDescription(null);
    } else {
      addImageDescriptionRequest(requestId, node, screens.croppedScreenCapture(), isUserRequested);
      hasCaptionRequest = true;
    }

    if (hasCaptionRequest) {
      return;
    }

    LogUtils.v(TAG, "No caption request for the screenshot. Perform the next screenshot request.");
    // No result will finish the caption result, so it goes now, with its timeout.
    captionResult.recycleAndClearScreenshots();
    captionResults.removeCaptionResult(requestId);
    removeMessages(MSG_RESULT_TIMEOUT);
    screenshotRequests.performNextRequest(request);
  }

  private void handleScreenshotCaptureFailure(
      ScreenshotCaptureRequest request, boolean isUserRequested) {
    analytics.onImageCaptionEvent(IMAGE_CAPTION_EVENT_SCREENSHOT_FAILED);
    LogUtils.e(TAG, "onScreenCaptureFinish() taking screenshot has failed.");

    if (isUserRequested) {
      returnFeedback(R.string.gemini_screenshot_unavailable);
    }

    screenshotRequests.performNextRequest(request);
  }

  @VisibleForTesting
  void onScreenshotCapturePending(boolean scheduled, Duration intervalTime) {
    primeLogImageCaptionEvent(LATENCY_BETWEEN_SCREENSHOT_CAPTURE_REQUEST, intervalTime.toMillis());
    if (scheduled) {
      return;
    }

    // The list could not schedule the request, so it has dropped its requests.
    analytics.onImageCaptionEvent(
        SandFlyAnalytics.IMAGE_CAPTION_EVENT_SCHEDULE_SCREENSHOT_CAPTURE_FAILURE);
  }

  @VisibleForTesting
  void onCharacterCaptionFinish(
      CaptionRequest request, AccessibilityNode node, Result result, boolean isUserRequested) {
    if (request.getDurationMillis() != INVALID_DURATION) {
      primeLogImageCaptionEvent(IMAGE_CAPTION_OCR_SUCCEED, request.getDurationMillis());
    }
    analytics.onImageCaptionEvent(IMAGE_CAPTION_EVENT_OCR_PERFORM_SUCCEED);
    LogUtils.v(
        TAG,
        "onCharacterCaptionFinish() "
            + StringBuilderUtils.joinFields(
                StringBuilderUtils.optionalSubObj("result", result.text()),
                StringBuilderUtils.optionalSubObj("node", node)));
    characterCaptionRequests.performNextRequest(request);

    handleResult(request.getRequestId(), node, result, isUserRequested);
    imageCaptionStorage.updateCharacterCaptionResult(node, result);
  }

  @VisibleForTesting
  void addCaptionRequest(
      int id, AccessibilityNodeInfoCompat node, Bitmap screenCapture, boolean isUserRequested) {
    characterCaptionRequests.addRequest(
        new CharacterCaptionRequest(
            id,
            service,
            node,
            screenCapture,
            textRecognizer(),
            /* onFinishListener= */ this::onCharacterCaptionFinish,
            /* onErrorListener= */ (errorRequest, errorNode, errorCode, userRequest) -> {
              if (errorRequest.getDurationMillis() != INVALID_DURATION) {
                primeLogImageCaptionEvent(
                    IMAGE_CAPTION_OCR_FAILED, errorRequest.getDurationMillis());
              }
              analytics.onImageCaptionEvent(IMAGE_CAPTION_EVENT_OCR_PERFORM_FAIL);
              LogUtils.v(TAG, "onError(), error= %s", Request.errorName(errorCode));
              characterCaptionRequests.performNextRequest(errorRequest);
              handleResult(
                  errorRequest.getRequestId(),
                  AccessibilityNode.takeOwnership(node),
                  Result.create(OCR, /* result= */ null),
                  userRequest);
            },
            isUserRequested));
  }

  @VisibleForTesting
  void onIconDetectionFinish(
      CaptionRequest request, AccessibilityNode node, Result result, boolean isUserRequested) {
    if (request.getDurationMillis() != INVALID_DURATION) {
      primeLogImageCaptionEvent(IMAGE_CAPTION_ICON_LABEL_SUCCEED, request.getDurationMillis());
    }
    analytics.onImageCaptionEvent(IMAGE_CAPTION_EVENT_ICON_DETECT_SUCCEED);
    LogUtils.v(TAG, "onIconDetectionFinish() result=%s node=%s", result.text(), node);
    iconDetectionRequests.performNextRequest(request);

    handleResult(request.getRequestId(), node, result, isUserRequested);
    imageCaptionStorage.updateDetectedIconLabel(node, result);
  }

  @VisibleForTesting
  void addIconDetectionRequest(
      int id, AccessibilityNodeInfoCompat node, Bitmap screenCapture, boolean isUserRequested) {
    iconDetectionRequests.addRequest(
        new IconDetectionRequest(
            id,
            node,
            screenCapture,
            iconAnnotationsDetector,
            getSpeechLocale(),
            /* onFinishListener= */ this::onIconDetectionFinish,
            /* onErrorListener= */ (errorRequest, errorNode, errorCode, userRequest) -> {
              if (errorRequest.getDurationMillis() != INVALID_DURATION) {
                primeLogImageCaptionEvent(
                    IMAGE_CAPTION_ICON_LABEL_FAILED, errorRequest.getDurationMillis());
              }
              analytics.onImageCaptionEvent(IMAGE_CAPTION_EVENT_ICON_DETECT_FAIL);
              LogUtils.v(TAG, "onError(), error=%s", Request.errorName(errorCode));
              iconDetectionRequests.performNextRequest(errorRequest);
              handleResult(
                  errorRequest.getRequestId(),
                  AccessibilityNode.takeOwnership(node),
                  Result.create(ICON_LABEL, null),
                  userRequest);
            },
            isUserRequested));
  }

  private void onImageDescriptionFinish(
      CaptionRequest request, AccessibilityNode node, Result result, boolean isUserRequested) {
    if (request.getDurationMillis() != INVALID_DURATION) {
      primeLogImageCaptionEvent(
          IMAGE_CAPTION_IMAGE_DESCRIPTION_SUCCEED, request.getDurationMillis());
    }
    analytics.onImageCaptionEvent(IMAGE_CAPTION_EVENT_IMAGE_DESCRIBE_SUCCEED);
    LogUtils.v(
        TAG,
        "onImageDescriptionFinish() "
            + StringBuilderUtils.joinFields(
                StringBuilderUtils.optionalSubObj("result", result.text()),
                StringBuilderUtils.optionalSubObj("node", node)));
    imageDescriptionRequests.performNextRequest(request);

    handleResult(request.getRequestId(), node, result, isUserRequested);
    imageCaptionStorage.updateImageDescriptionResult(node, result);
  }

  @VisibleForTesting
  void addImageDescriptionRequest(
      int id, AccessibilityNodeInfoCompat node, Bitmap screenCapture, boolean isUserRequested) {
    imageDescriptionRequests.addRequest(
        new ImageDescriptionRequest(
            id,
            service,
            node,
            screenCapture,
            imageDescriptionProcessor,
            /* onFinishListener= */ this::onImageDescriptionFinish,
            /* onErrorListener= */ (errorRequest, errorNode, errorCode, userRequest) -> {
              if (errorRequest.getDurationMillis() != INVALID_DURATION) {
                primeLogImageCaptionEvent(
                    IMAGE_CAPTION_IMAGE_DESCRIPTION_FAILED, errorRequest.getDurationMillis());
              }
              analytics.onImageCaptionEvent(IMAGE_CAPTION_EVENT_IMAGE_DESCRIBE_FAIL);
              LogUtils.v(TAG, "onError(), error=%s", Request.errorName(errorCode));
              imageDescriptionRequests.performNextRequest(errorRequest);
              handleResult(
                  errorRequest.getRequestId(),
                  AccessibilityNode.takeOwnership(node),
                  Result.create(IMAGE_DESCRIPTION, null),
                  userRequest);
            },
            isUserRequested));
  }

  /** Returns why the node needs automatic image captioning. */
  private static CaptionNodeType getCaptionNodeType(
      Context context, AccessibilityNodeInfoCompat node, boolean needSizeCheck) {
    return ImageCaptionUtils.needImageCaptionForUnlabelledView(context, node)
        ? UNLABELLED_VIEW
        : FeatureFlagReader.enableAutomaticCaptioningForAllImages(context)
                && ImageCaptionUtils.needImageCaption(
                    context,
                    node,
                    /* enableAutomaticImageCaptionForAllImages= */ true,
                    needSizeCheck)
            ? IMAGE
            : NONE;
  }

  private static boolean needAutomaticIconDetection(
      Context context, SharedPreferences prefs, CaptionNodeType captionNodeType) {
    return needAutomaticImageCaptioning(
        context, prefs, FeatureSwitchDialogResources.ICON_DETECTION, captionNodeType);
  }

  private static boolean needAutomaticImageDescription(
      Context context,
      SharedPreferences prefs,
      CaptionNodeType captionNodeType,
      boolean hasAiCore) {
    return hasAiCore
        ? needAutomaticImageCaptioning(
            context,
            prefs,
            FeatureSwitchDialogResources.IMAGE_DESCRIPTION_AICORE_OPT_IN,
            captionNodeType)
        : needAutomaticImageCaptioning(
            context, prefs, FeatureSwitchDialogResources.IMAGE_DESCRIPTION, captionNodeType);
  }

  private static boolean needAutomaticTextRecognition(
      Context context, SharedPreferences prefs, CaptionNodeType captionNodeType) {
    return needAutomaticImageCaptioning(
        context, prefs, FeatureSwitchDialogResources.TEXT_RECOGNITION, captionNodeType);
  }

  private static boolean needAutomaticImageCaptioning(
      Context context,
      SharedPreferences prefs,
      FeatureSwitchDialogResources switchDialogResources,
      CaptionNodeType captionNodeType) {
    AutomaticImageCaptioningState state =
        getAutomaticImageCaptioningState(context, prefs, switchDialogResources);
    return switch (state) {
      case OFF -> false;
      case ON_ALL_IMAGES -> captionNodeType != NONE;
      case ON_UNLABELLED_ONLY -> captionNodeType == UNLABELLED_VIEW;
      default -> {
        LogUtils.e(TAG, "Invalid automatic image captioning state [%s]", state);
        yield true;
      }
    };
  }

  private void putBooleanPref(int key, boolean defaultValue) {
    SharedPreferencesUtils.putBooleanPref(prefs, service.getResources(), key, defaultValue);
  }

  @VisibleForTesting
  Locale getSpeechLocale() {
    Locale locale = actorState.getLanguageState().getCurrentLanguage();
    return (locale == null) ? Locale.getDefault() : locale;
  }

  @VisibleForTesting
  void clearRequests() {
    removeMessages(MSG_RESULT_TIMEOUT);
    cancelPreparation();
    screenshotRequests.clear();
    characterCaptionRequests.clear();
    iconDetectionRequests.clear();
    imageDescriptionRequests.clear();
    abandonCaptionResults();
  }

  /**
   * Drops the caption results that wait for more results, and ends their screenshot requests, so
   * that the next screenshot request is performed.
   */
  private void abandonCaptionResults() {
    for (CaptionResult captionResult : captionResults.removeAll()) {
      captionResult.recycleAndClearScreenshots();
      screenshotRequests.performNextRequest(captionResult.screenshotRequest);
    }
  }

  @VisibleForTesting
  int getWaitingCharacterCaptionRequestSize() {
    return characterCaptionRequests.getWaitingRequestSize();
  }

  @VisibleForTesting
  int getWaitingIconDetectionRequestSize() {
    return iconDetectionRequests.getWaitingRequestSize();
  }

  @VisibleForTesting
  int getWaitingImageDescriptionRequestSize() {
    return imageDescriptionRequests.getWaitingRequestSize();
  }

  @VisibleForTesting
  int getWaitingScreenshotRequestSize() {
    return screenshotRequests.getWaitingRequestSize();
  }

  @VisibleForTesting
  void handleResult(int id, AccessibilityNode node, Result result, boolean isUserRequested) {
    @Nullable
    AccessibilityNode focusedNode =
        AccessibilityNode.takeOwnership(
            accessibilityFocusMonitor.getAccessibilityFocus(/* useInputFocusIfEmpty= */ false));

    @Nullable CaptionResult captionResult = captionResults.getCaptionResult(id);
    boolean sameNodeWithCurrentFocus = node != null && node.equals(focusedNode);
    boolean needFeedbackToUser =
        isUserRequested
            || (sameNodeWithCurrentFocus && screenshotRequests.getWaitingRequestSize() < 1);

    if (captionResult == null) {
      if (needFeedbackToUser) {
        // There is no generate runnable for the request, so announcing the result directly.
        switch (result.type()) {
          case OCR ->
              returnCaptionResult(
                  id,
                  result,
                  /* iconLabelResult= */ null,
                  /* imageDescriptionResult= */ null,
                  isUserRequested,
                  /* isImageDescriptionByGemini= */ false,
                  /* isGeminiFinishedWithError= */ false,
                  /* isNetworkError= */ false);
          case ICON_LABEL ->
              returnCaptionResult(
                  id,
                  /* ocrTextResult= */ null,
                  result,
                  /* imageDescriptionResult= */ null,
                  isUserRequested,
                  /* isImageDescriptionByGemini= */ false,
                  /* isGeminiFinishedWithError= */ false,
                  /* isNetworkError= */ false);
          case IMAGE_DESCRIPTION ->
              returnCaptionResult(
                  id,
                  /* ocrTextResult= */ null,
                  /* iconLabelResult= */ null,
                  result,
                  isUserRequested,
                  /* isImageDescriptionByGemini= */ false,
                  /* isGeminiFinishedWithError= */ false,
                  /* isNetworkError= */ false);
          default -> {}
        }
      }
      // Its screenshot request ended when its caption result was dropped. The first screenshot
      // request is another one, so it stays.
    } else {
      switch (result.type()) {
        case OCR -> {
          captionResult.setOcrText(result);
          if (!needFeedbackToUser) {
            analytics.onImageCaptionEvent(IMAGE_CAPTION_EVENT_OCR_ABORT);
          }
        }
        case ICON_LABEL -> {
          captionResult.setIconLabel(result);
          if (!needFeedbackToUser && iconAnnotationsDetector != null) {
            analytics.onImageCaptionEvent(IMAGE_CAPTION_EVENT_ICON_DETECT_ABORT);
          }
        }
        case IMAGE_DESCRIPTION -> {
          captionResult.setImageDescription(result);
          if (!needFeedbackToUser
              && imageDescriptionProcessor != null
              && !captionResult.isImageDescriptionByGemini) {
            analytics.onImageCaptionEvent(IMAGE_CAPTION_EVENT_IMAGE_DESCRIBE_ABORT);
          }
        }
        default -> {}
      }
      if (captionResult.isFinished()) {
        if (needFeedbackToUser) {
          returnCaptionResult(id, captionResult);
        }
        captionResult.recycleAndClearScreenshots();
        captionResults.removeCaptionResult(id);
        removeMessages(MSG_RESULT_TIMEOUT);
        screenshotRequests.performNextRequest(captionResult.screenshotRequest);
      }
    }

    if (captionResults.isEmpty()) {
      removeMessages(MSG_RESULT_TIMEOUT);
    }

    if (captionResult == null) {
      LogUtils.v(TAG, "captionRequest is null");
    } else {
      LogUtils.v(
          TAG,
          "captionRequest finish=%b isUserRequested=%b, focused=%b",
          captionResult.isFinished(),
          isUserRequested,
          sameNodeWithCurrentFocus);
    }
  }

  /** Handles the image caption result from Gemini. */
  public boolean handleResultFromGemini(
      int requestId,
      String text,
      boolean isSuccess,
      @Nullable FinishReason finishReason,
      @Nullable ErrorReason errorReason,
      boolean manualTrigger) {
    LogUtils.d(
        TAG,
        "handleResultFromGemini, id = %d, isSuccess= %s, manualTrigger= %s",
        requestId,
        isSuccess,
        manualTrigger);
    if (Objects.equals(errorReason, ErrorReason.JOB_CANCELLED)) {
      endCancelledGeminiCaption(requestId);
      return true;
    }
    @Nullable CaptionResult captionResult = captionResults.getCaptionResult(requestId);
    AccessibilityNode targetNode = null;

    if (captionResult != null) {
      targetNode = captionResult.node;
      captionResult.isGeminiFinishedWithError = !isSuccess;

      if (Objects.equals(errorReason, ErrorReason.NETWORK_ERROR)) {
        captionResult.isNetworkError = true;
      }
    }

    if (manualTrigger) {
      handleResult(
          requestId,
          targetNode,
          Result.create(IMAGE_DESCRIPTION, text),
          /* isUserRequested= */ true);
      return true;
    } else {
      // For auto-trigger, no need to announce the error message expect the ERROR_BLOCKED case.
      if (isSuccess || Objects.equals(finishReason, FinishReason.ERROR_BLOCKED)) {
        handleResult(
            requestId,
            targetNode,
            Result.create(IMAGE_DESCRIPTION, text),
            /* isUserRequested= */ false);
        return true;
      }
    }

    // Set the result text to empty to ignore the unused message. It's for recycling the images in
    // #handleResult.
    handleResult(requestId, targetNode, Result.create(IMAGE_DESCRIPTION, ""), manualTrigger);
    return true;
  }

  /**
   * Drops the caption result of request {@code requestId}, whose Gemini request was cancelled,
   * without a word, and performs the next screenshot request.
   */
  private void endCancelledGeminiCaption(int requestId) {
    AiResultOutput.takeSpoken(requestId);
    AiResultOutput.deliver(requestId, null);
    @Nullable CaptionResult captionResult = captionResults.getCaptionResult(requestId);
    if (captionResult == null) {
      return;
    }
    captionResult.recycleAndClearScreenshots();
    captionResults.removeCaptionResult(requestId);
    if (captionResults.isEmpty()) {
      removeMessages(MSG_RESULT_TIMEOUT);
    }
    screenshotRequests.performNextRequest(captionResult.screenshotRequest);
  }

  private void returnCaptionResult(int requestId, CaptionResult captionResult) {
    returnCaptionResult(
        requestId,
        captionResult.ocrTextResult,
        captionResult.iconLabelResult,
        captionResult.imageDescriptionResult,
        captionResult.isUserRequest,
        captionResult.isImageDescriptionByGemini,
        captionResult.isGeminiFinishedWithError,
        captionResult.isNetworkError);
  }

  private void returnCaptionResult(
      int requestId,
      @Nullable Result ocrTextResult,
      @Nullable Result iconLabelResult,
      @Nullable Result imageDescriptionResult,
      boolean isUserRequested,
      boolean isImageDescriptionByGemini,
      boolean isGeminiFinishedWithError,
      boolean isNetworkError) {
    if (Result.isEmpty(iconLabelResult)) {
      if (iconAnnotationsDetector != null) {
        analytics.onImageCaptionEvent(IMAGE_CAPTION_EVENT_ICON_DETECT_NO_RESULT);
      }
    }
    if (Result.isEmpty(ocrTextResult)) {
      analytics.onImageCaptionEvent(IMAGE_CAPTION_EVENT_OCR_PERFORM_SUCCEED_EMPTY);
    }
    if (Result.isEmpty(imageDescriptionResult)) {
      if (imageDescriptionProcessor != null && !isImageDescriptionByGemini) {
        analytics.onImageCaptionEvent(IMAGE_CAPTION_EVENT_IMAGE_DESCRIBE_NO_RESULT);
      }
    }

    if (isUserRequested && isImageDescriptionByGemini) {
      if (isGeminiFinishedWithError) {
        LogUtils.d(TAG, "Detailed image description finished with an error.");
        CharSequence fallbackResult = ""; // Fallback result from icon label and ocr text.
        if (!Result.isEmpty(iconLabelResult)) {
          fallbackResult =
              TextUtils.concat(
                  fallbackResult,
                  service.getString(
                      R.string.detailed_image_description_icon_result, iconLabelResult.text()));
        }

        if (!Result.isEmpty(ocrTextResult)) {
          fallbackResult =
              TextUtils.concat(
                  fallbackResult,
                  service.getString(
                      R.string.detailed_image_description_ocr_result, ocrTextResult.text()));
        }

        if (TextUtils.isEmpty(fallbackResult)) {
          // Fallback result is empty, so only announce the Gemini error result.
          returnFeedback(imageDescriptionResult.text());
        } else {
          // Gemini error with a fallback result.
          @Nullable CharSequence reason =
              Result.isEmpty(imageDescriptionResult) ? null : imageDescriptionResult.text();
          if (isNetworkError) {
            returnFeedback(
                service.getString(
                    R.string.detailed_image_description_fallback_result_network_error,
                    fallbackResult));
          } else if (!TextUtils.isEmpty(reason)
              && !TextUtils.equals(reason, service.getString(R.string.gemini_error_message))) {
            // Say why, such as a rejected key or a busy server.
            returnFeedback(
                service.getString(
                    R.string.detailed_image_description_fallback_result_with_reason,
                    fallbackResult,
                    reason));
          } else {
            returnFeedback(
                service.getString(
                    R.string.detailed_image_description_fallback_result, fallbackResult));
          }
        }
      } else {
        LogUtils.d(TAG, "Request success, show the result dialog.");
        pipeline.returnFeedback(
            EVENT_ID_UNTRACKED,
            Feedback.displayImageCaptionResultDialog(
                requestId,
                imageDescriptionResult,
                iconLabelResult,
                ocrTextResult,
                /* isScreenDescription= */ false));
      }

      return;
    }

    // Customize the feedback if the only available result is the error message from Gemini.
    if (isGeminiFinishedWithError
        && !Result.isEmpty(imageDescriptionResult)
        && Result.isEmpty(iconLabelResult)
        && Result.isEmpty(ocrTextResult)) {
      returnFeedback(imageDescriptionResult.text());
      return;
    }

    String result =
        isUserRequested
            ? constructCaptionTextForManually(
                service, imageDescriptionResult, iconLabelResult, ocrTextResult)
            : constructCaptionTextForAuto(
                service, imageDescriptionResult, iconLabelResult, ocrTextResult);
    returnFeedback(result);
  }

  private void returnFeedback(@StringRes int text) {
    returnFeedback(service.getString(text));
  }

  /**
   * Reads out the feedback of image captioning even during playback, phone calls, speech
   * recognition, and microphone recording.
   */
  private void returnFeedback(CharSequence text) {
    pipeline.returnFeedback(
        EVENT_ID_UNTRACKED,
        Feedback.speech(
            text, SpeakOptions.create().setFlags(FLAG_FORCE_FEEDBACK | FLAG_NO_DEVICE_SLEEP)));
  }

  /** Sends a message to handle results timeout. */
  private void sendResultTimeoutMessage() {
    removeMessages(MSG_RESULT_TIMEOUT);

    Message message = new Message();
    message.what = MSG_RESULT_TIMEOUT;
    message.arg1 = requestId;

    sendMessageDelayed(message, RESULT_MAX_WAITING_TIME_MS);
  }

  @Override
  public void handleMessage(@NonNull Message msg) {
    super.handleMessage(msg);
    if (msg.what == MSG_RESULT_TIMEOUT) {
      // Obtains the caption result by requestId.
      @Nullable CaptionResult captionResult = captionResults.getCaptionResult(msg.arg1);
      if (captionResult != null) {
        @Nullable
        AccessibilityNode focusedNode =
            AccessibilityNode.takeOwnership(
                accessibilityFocusMonitor.getAccessibilityFocus(/* useInputFocusIfEmpty= */ false));
        if (captionResult.node.equals(focusedNode)) {
          returnCaptionResult(msg.arg1, captionResult);
        }
      }
      LogUtils.w(TAG, "Caption request is timeout.");
      // Ends the caption requests, so that their results are ignored when they come. The screenshot
      // requests that wait stay, such as one the user has just made.
      characterCaptionRequests.clear();
      iconDetectionRequests.clear();
      imageDescriptionRequests.clear();
      abandonCaptionResults();
    }
  }

  private void primeLogImageCaptionEvent(TimerAction timerAction, long duration) {
    if (duration > 0) {
      primesController.recordDuration(timerAction, duration);
    }
  }

  /**
   * Gets the node bounds in window coordinates.
   *
   * <p>{@link AccessibilityNodeInfoCompat#getBoundsInWindow} sometimes returns the Rect(0, 0 - 0,
   * 0) that causes an incorrect crop area. As a workaround, we calculate the node's bound by
   * offsetting it with window's bound.
   */
  private static Rect getBoundsInWindow(AccessibilityNodeInfoCompat node, Bitmap image) {
    Rect nodeBoundsInWindow = new Rect();
    node.getBoundsInWindow(nodeBoundsInWindow);
    if (nodeBoundsInWindow.left != 0
        || nodeBoundsInWindow.top != 0
        || nodeBoundsInWindow.right != 0
        || nodeBoundsInWindow.bottom != 0) {
      return nodeBoundsInWindow;
    }

    AccessibilityWindowInfoCompat window = node.getWindow();
    Rect nodeBounds = new Rect();
    if (window == null) {
      // Fallback to using platform API.
      node.getBoundsInWindow(nodeBounds);
      return nodeBounds;
    }
    Rect winBounds = new Rect();
    window.getBoundsInScreen(winBounds);
    node.getBoundsInScreen(nodeBounds);
    if (winBounds.height() < image.getHeight() || winBounds.width() < image.getWidth()) {
      LogUtils.w(TAG, "The screenshot region does not match the window bound.");
      return nodeBounds;
    }

    return new Rect(
        nodeBounds.left - winBounds.left,
        nodeBounds.top - winBounds.top,
        nodeBounds.right - winBounds.left,
        nodeBounds.bottom - winBounds.top);
  }

  /** Stores the processed screens. */
  @AutoValue
  abstract static class ProcessedScreens {
    abstract Bitmap blockedScreenCapture();

    abstract Bitmap croppedScreenCapture();

    private static ProcessedScreens create(
        Bitmap blockedScreenCapture, Bitmap croppedScreenCapture) {
      return new AutoValue_ImageCaptioner_ProcessedScreens(
          blockedScreenCapture, croppedScreenCapture);
    }
  }

  /** Stores all caption results to announce them together. */
  private static class CaptionResult {
    /** The request that took the screenshot. It stays first in its list until this is finished. */
    private final ScreenshotCaptureRequest screenshotRequest;

    private final AccessibilityNode node;
    private final boolean isUserRequest;
    private boolean isOcrFinished;
    @Nullable private Result ocrTextResult;
    private boolean isIconDetectionFinished;
    @Nullable private Result iconLabelResult;
    private boolean isImageDescriptionFinished;
    @Nullable private Result imageDescriptionResult;
    private final List<Bitmap> screenshots = new ArrayList<>();
    private boolean isImageDescriptionByGemini;
    private boolean isGeminiFinishedWithError;
    private boolean isNetworkError;

    private CaptionResult(
        ScreenshotCaptureRequest screenshotRequest, AccessibilityNode node, boolean isUserRequest) {
      this(screenshotRequest, node, isUserRequest, /* isImageDescriptionByGemini= */ false);
    }

    private CaptionResult(
        ScreenshotCaptureRequest screenshotRequest,
        AccessibilityNode node,
        boolean isUserRequest,
        boolean isImageDescriptionByGemini) {
      this.screenshotRequest = screenshotRequest;
      this.node = node;
      this.isUserRequest = isUserRequest;
      this.isImageDescriptionByGemini = isImageDescriptionByGemini;
    }

    /**
     * The screenshot uses to caption will be recycled in {@link #recycleAndClearScreenshots()} when
     * the request is finished.
     */
    public void addUsedScreenshot(Bitmap screenshot) {
      screenshots.add(screenshot);
    }

    public void recycleAndClearScreenshots() {
      LogUtils.d(TAG, "Recycle screenshots ");
      screenshots.forEach(
          screenshot -> {
            if (!screenshot.isRecycled()) {
              screenshot.recycle();
            }
          });
      screenshots.clear();
    }

    private void setOcrText(Result ocrTextResult) {
      isOcrFinished = true;
      this.ocrTextResult = ocrTextResult;
    }

    private void setIconLabel(Result iconLabelResult) {
      isIconDetectionFinished = true;
      this.iconLabelResult = iconLabelResult;
    }

    private void setImageDescription(Result imageDescriptionResult) {
      isImageDescriptionFinished = true;
      this.imageDescriptionResult = imageDescriptionResult;
    }

    private boolean isFinished() {
      return isOcrFinished && isIconDetectionFinished && isImageDescriptionFinished;
    }
  }

  /**
   * A {@link DownloadStateListener} to handle the state of the download which is triggered by
   * Talkback menu.
   */
  @VisibleForTesting
  abstract static class ManualDownloadStateListener implements DownloadStateListener {

    private final Context context;
    private final SharedPreferences prefs;
    private final Pipeline.FeedbackReturner pipeline;
    private final SandFlyAnalytics analytics;
    private final ImageCaptioner imageCapitoner;
    private final DownloadStateListenerResources listenerResources;
    private final ImageCaptionPreferenceKeys preferenceKeys;
    private final int moduleSizeInMb;
    private final ImageCaptionLogKeys logKeys;

    @VisibleForTesting
    ManualDownloadStateListener(
        Context context,
        Pipeline.FeedbackReturner pipeline,
        SandFlyAnalytics analytics,
        ImageCaptioner imageCaptioner,
        DownloadStateListenerResources listenerResources,
        ImageCaptionPreferenceKeys preferenceKeys,
        int moduleSizeInMb,
        ImageCaptionLogKeys logKeys) {
      this.context = context;
      prefs = SharedPreferencesUtils.getSharedPreferences(context);
      this.pipeline = pipeline;
      this.analytics = analytics;
      this.imageCapitoner = imageCaptioner;
      this.listenerResources = listenerResources;
      this.preferenceKeys = preferenceKeys;
      this.moduleSizeInMb = moduleSizeInMb;
      this.logKeys = logKeys;
    }

    /** Initialize the module after the module has been downloaded. */
    abstract void initialize();

    @Override
    public void onInstalled() {
      analytics.onImageCaptionEvent(logKeys.installSuccess);
      returnFeedbackUninterruptible(listenerResources.downloadSuccessfulHint);
      initialize();
    }

    @Override
    public void onFailed(@ErrorCode int errorCode) {
      analytics.onImageCaptionEvent(logKeys.installFail);
      switch (errorCode) {
        case ERROR_NETWORK_ERROR ->
            returnFeedbackUninterruptible(R.string.download_network_error_hint);
        case ERROR_INSUFFICIENT_STORAGE ->
            returnFeedbackUninterruptible(
                context.getString(R.string.download_storage_error_hint, moduleSizeInMb));
        default -> returnFeedbackUninterruptible(listenerResources.downloadFailedHint);
      }
    }

    @Override
    public void onAccepted() {
      analytics.onImageCaptionEvent(logKeys.installRequest);
      SharedPreferencesUtils.putBooleanPref(
          prefs, context.getResources(), preferenceKeys.uninstalledKey, false);

      // Clears the node which is waiting for recognition because it's unnecessary to
      // perform other captions if the user accepts the download.
      returnFeedbackUninterruptible(listenerResources.downloadingHint);
    }

    @Override
    public void onRejected() {
      analytics.onImageCaptionEvent(logKeys.installDeny);
      // Records how many times the button is tapped because the dialog shouldn't be shown
      // if the download is rejected more than three times.
      String dialogShownTimesKey = context.getString(preferenceKeys.downloadShownTimesKey);
      int dialogShownTimes = prefs.getInt(dialogShownTimesKey, /* defValue= */ 0);
      prefs.edit().putInt(dialogShownTimesKey, ++dialogShownTimes).apply();

      returnFeedback(R.string.confirm_download_negative_button_hint);
    }

    @Override
    public void onDialogDismissed(@Nullable AccessibilityNodeInfoCompat queuedNode) {
      pipeline.returnFeedback(EVENT_ID_UNTRACKED, Feedback.focus(MUTE_NEXT_FOCUS));
      // Image captioning for the node will be executed when windows are stable.
      imageCapitoner.queuedNode = queuedNode;
    }

    private void returnFeedbackUninterruptible(@StringRes int text) {
      returnFeedbackUninterruptible(context.getString(text));
    }

    private void returnFeedbackUninterruptible(CharSequence text) {
      returnFeedback(text, /* isUninterruptible= */ true);
    }

    private void returnFeedback(@StringRes int text) {
      returnFeedback(context.getString(text), /* isUninterruptible= */ false);
    }

    private void returnFeedback(CharSequence text, boolean isUninterruptible) {
      if (isUninterruptible) {
        pipeline.returnFeedback(
            EVENT_ID_UNTRACKED,
            Feedback.speech(
                text,
                SpeakOptions.create()
                    .setQueueMode(QUEUE_MODE_UNINTERRUPTIBLE_BY_NEW_SPEECH_CAN_IGNORE_INTERRUPTS)
                    .setFlags(FLAG_FORCE_FEEDBACK | FLAG_NO_DEVICE_SLEEP)));
      } else {
        pipeline.returnFeedback(
            EVENT_ID_UNTRACKED,
            Feedback.speech(
                text, SpeakOptions.create().setFlags(FLAG_FORCE_FEEDBACK | FLAG_NO_DEVICE_SLEEP)));
      }
    }
  }

  /**
   * It holds the bitmap of the node and Describe-image results from different resource which
   * include image description, icon detection and OCR. The request is indexed with a requestId. To
   * avoid the heap overflow of bitmaps, the pending caption results has the upper bound of
   * MAX_WAITING_REQUESTS for auto & manual requests, respectively.
   */
  private static class CaptionResults {
    private static final int MAX_WAITING_REQUESTS = 3;
    private final Map<Integer, CaptionResult> captionResults;

    public CaptionResults() {
      captionResults = new HashMap<>();
    }

    /** Removes all caption results and returns them. */
    public List<CaptionResult> removeAll() {
      List<CaptionResult> results = new ArrayList<>(captionResults.values());
      captionResults.clear();
      return results;
    }

    @Nullable
    public CaptionResult getCaptionResult(int requestId) {
      return captionResults.get(requestId);
    }

    public void removeCaptionResult(int requestId) {
      captionResults.remove(requestId);
    }

    public boolean isEmpty() {
      return captionResults.isEmpty();
    }

    public void addResultAndCleanOldOnes(
        int requestId, CaptionResult captionResult, boolean isUserRequest) {
      // To avoid the bitmaps unexpectedly accumulated, we set the maximum value of waiting requests
      // and clean up all requests older than that.

      for (Iterator<Entry<Integer, CaptionResult>> it = captionResults.entrySet().iterator();
          it.hasNext(); ) {
        Map.Entry<Integer, CaptionResult> entry = it.next();
        if ((requestId - entry.getKey()) > MAX_WAITING_REQUESTS) {
          CaptionResult result = entry.getValue();
          if (isUserRequest || !result.isUserRequest) {
            entry.getValue().recycleAndClearScreenshots();
            it.remove();
          }
        }
      }
      captionResults.put(requestId, captionResult);
    }
  }
}
