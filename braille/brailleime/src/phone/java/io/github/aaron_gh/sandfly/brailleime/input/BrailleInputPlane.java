/*
 * Copyright 2019 Google Inc.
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

package io.github.aaron_gh.sandfly.brailleime.input;

import static io.github.aaron_gh.sandfly.brailleime.input.BrailleInputPlane.TwoStepCalibrationState.NONE;
import static io.github.aaron_gh.sandfly.brailleime.input.BrailleInputPlane.TwoStepCalibrationState.STEP1;
import static io.github.aaron_gh.sandfly.brailleime.input.BrailleInputPlane.TwoStepCalibrationState.STEP2;

import android.animation.Animator;
import android.animation.AnimatorSet;
import android.animation.PropertyValuesHolder;
import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PointF;
import android.graphics.Typeface;
import android.os.Handler;
import android.os.Looper;
import android.util.Size;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.LinearInterpolator;
import androidx.annotation.ColorInt;
import androidx.annotation.Nullable;
import androidx.annotation.VisibleForTesting;
import io.github.aaron_gh.sandfly.braille.common.BrailleUserPreferences;
import io.github.aaron_gh.sandfly.braille.common.Constants.BrailleType;
import io.github.aaron_gh.sandfly.braille.interfaces.BrailleCharacter;
import io.github.aaron_gh.sandfly.brailleime.BrailleImeLog;
import io.github.aaron_gh.sandfly.brailleime.BrailleInputOptions;
import io.github.aaron_gh.sandfly.brailleime.BrailleInputOptions.SlateLayout;
import io.github.aaron_gh.sandfly.brailleime.R;
import io.github.aaron_gh.sandfly.brailleime.Utils;
import io.github.aaron_gh.sandfly.brailleime.input.MultitouchHandler.HoldRecognizer;
import io.github.aaron_gh.sandfly.brailleime.input.MultitouchHandler.MultitouchResultListener;
import com.google.common.collect.ImmutableList;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Renders visual braille dots, along with their pressed state, and processes touch input for them
 * (for use in BrailleInputView).
 *
 * <p>BrailleInputPlane holds a two-dimensional array of dot targets. Generally speaking, each
 * DotTarget serves as the centroid of polygonal region that is associated with specific dot number
 * (such as Dot 1). The union of these disjoint regions covers a rectangular region (which could be
 * the entire display, for example).
 *
 * <p>The primary methods are {@link BrailleInputPlane#onDraw}, which handles the rendering, and
 * {@link BrailleInputPlane#onTouchEvent(MotionEvent)}, which handles touch input and returns a
 * {@link BrailleInputPlaneResult} in case commission occurs.
 */
public abstract class BrailleInputPlane {
  private static final String TAG = "BrailleInputPlane";
  public static final int NUMBER_OF_COLUMNS_SCREEN_AWAY = 2;
  public static final int NUMBER_OF_ROWS_TABLETOP = 1;
  private static final int ANIMATION_DURATION_MS = 100;
  private static final int GROUP_COUNT = 2;
  private static final int CALIBRATION_MAXIMUM_FAIL_COUNT = 3;
  private static final long TRACKED_POINTS_SAVE_DELAY_MS = 2000;

  protected final Context context;
  protected boolean isTableTopMode;
  protected int orientation;

  private final Resources resources;
  private final MultitouchHandler multitouchHandler;
  private final int dotRadius;

  private final Paint dotBackgroundPaint;
  @ColorInt private final int dotBackgroundColorDefault;
  @ColorInt private final int dotBackgroundColorDefaultCalibration;
  @ColorInt private final int dotBackgroundColorPressedDefault;
  @ColorInt private final int dotBackgroundColorPressedCalibration;

  private final Paint dotNumberPaint;
  @ColorInt private final int dotNumberColorDefaultCalibration;
  @ColorInt private final int dotNumberColorDefault;
  @ColorInt private final int dotNumberColorPressedDefault;
  @ColorInt private final int dotNumberColorPressedCalibration;
  private final Paint touchCirclesPaint;
  private final int textBaseline;

  private Set<DotTarget> currentlyPressedDots;
  private List<DotTarget> oldDotTargets;
  private List<DotTarget> dotTargets;
  private Size sizeInPixels;
  private int numberOfColumnsTabletop;
  private int numberOfRowsScreenAway;
  private BrailleInputOptions options;
  private int calibrationFailCount;

  private PointF[] textPosition;
  private PointF[] dotCenterPosition;
  private TwoStepCalibrationState twoStepCalibrationState = NONE;
  // The dots placed so far while they are placed one at a time, or null.
  @Nullable private DotPlacement dotPlacement;
  private final CustomOnGestureListener customOnGestureListener;
  private final Handler trackedPointsHandler = new Handler(Looper.getMainLooper());
  private final Runnable saveTrackedPointsRunnable = this::saveTrackedPoints;
  // Dot positions moved by dot tracking and not yet saved.
  private boolean trackedPointsUnsaved;
  private final MultitouchResultListener multitouchResultListener =
      new MultitouchResultListener() {
        @Override
        public boolean detect(Optional<MultitouchResult> touchResultOptional) {
          BrailleImeLog.d(
              TAG,
              "detect: "
                  + (touchResultOptional.isPresent() ? touchResultOptional.get().type : false));
          // Update the dots state even if we received an empty result.
          currentlyPressedDots = matchTouchToTargets(multitouchHandler.getActivePoints());
          if (touchResultOptional.isPresent()) {
            return processMultitouchResult(touchResultOptional.get());
          }
          return false;
        }
      };

  /** state of two step calibration. */
  enum TwoStepCalibrationState {
    NONE,
    STEP1, // If reverse dot, it's right 3 fingers hold; otherwise, left 3 fingers hold.
    STEP2, // If reverse dot, it's left 3 fingers hold; otherwise, right 3 fingers hold.
  }

  /** Listens custom gestures events. */
  interface CustomOnGestureListener {

    /** Signals that a gesture is detected. */
    boolean detect(Optional<BrailleInputPlaneResult> resultOptional);

    /** Signals that two step calibration failed. */
    void onTwoStepCalibrationFailed();

    /** Signals to retry the steps in two step calibration. */
    void onTwoStepCalibrationRetry(boolean isFirstStep);

    /** Whether the dots move toward where the fingers land while typing. */
    default boolean isDotTrackingEnabled() {
      return false;
    }

    /**
     * Signals, while the dots are placed one at a time, that dot {@code dot} is to be placed next:
     * after a dot was placed, or after a touch that placed none, when {@code tooCloseTo} is 0, or
     * after a place too close to dot {@code tooCloseTo}.
     */
    default void onDotToPlace(int dot, int tooCloseTo) {}

    /**
     * Signals that placing the dots one at a time ended with {@code result}: {@link
     * DotPlacement#DONE}, {@link DotPlacement#CANCELLED} or {@link DotPlacement#OUT_OF_ORDER}.
     */
    default void onDotPlacementEnded(int result) {}
  }

  /**
   * Constructs a BrailleInputPlane.
   *
   * <p>The orientation argument should be one of {@link Configuration#ORIENTATION_LANDSCAPE} or
   * {@link Configuration#ORIENTATION_PORTRAIT}, depending on the current orientation of the device.
   */
  BrailleInputPlane(
      Context context,
      Size sizeInPixels,
      HoldRecognizer holdRecognizer,
      int orientation,
      BrailleInputOptions options,
      CustomOnGestureListener customGestureDetector) {
    this.resources = context.getResources();
    this.multitouchHandler =
        new MultitouchHandler(resources, holdRecognizer, multitouchResultListener);
    multitouchHandler.setDotFinder(
        point -> {
          if (dotTargets == null) {
            return 0;
          }
          return matchTouchToTargets(List.of(point)).stream()
              .findFirst()
              .map(dotTarget -> dotTarget.dotNumber)
              .orElse(0);
        });
    this.orientation = orientation;
    this.sizeInPixels = sizeInPixels;
    this.options = options;
    this.context = context;
    this.customOnGestureListener = customGestureDetector;
    this.numberOfColumnsTabletop = options.brailleType().getDotCount();
    this.numberOfRowsScreenAway =
        options.brailleType().getDotCount() / NUMBER_OF_COLUMNS_SCREEN_AWAY;
    dotRadius = resources.getDimensionPixelSize(R.dimen.input_plane_dot_radius);
    dotNumberPaint = new Paint();
    dotNumberPaint.setTextAlign(Paint.Align.CENTER);
    dotNumberPaint.setTypeface(
        Typeface.create(context.getString(R.string.accessibility_font), Typeface.NORMAL));
    float scaleFactor =
        Utils.getResourcesFloat(resources, R.dimen.input_plane_dot_number_size_multiplier);
    dotNumberPaint.setTextSize(scaleFactor * dotRadius);
    float textStrokeWidth = resources.getDimension(R.dimen.input_plane_dot_number_stroke_width);
    dotNumberPaint.setStrokeWidth(textStrokeWidth);
    dotNumberPaint.setStyle(Paint.Style.FILL_AND_STROKE);
    textBaseline = Utils.getPaintTextBaselineInPixels(dotNumberPaint);
    dotTargets = buildDotTargets(sizeInPixels);
    currentlyPressedDots = new HashSet<>();

    dotBackgroundPaint = new Paint();
    dotBackgroundPaint.setStyle(Paint.Style.FILL_AND_STROKE);
    int background = context.getColor(R.color.input_plane_background);
    dotBackgroundColorDefault = resources.getColor(R.color.input_plane_dot_background_default);
    dotBackgroundColorPressedDefault =
        resources.getColor(R.color.input_plane_dot_background_pressed);
    dotBackgroundColorDefaultCalibration =
        Utils.averageColors(dotBackgroundColorDefault, background);
    dotBackgroundColorPressedCalibration =
        Utils.averageColors(dotBackgroundColorPressedDefault, background);

    dotNumberColorDefault = resources.getColor(R.color.input_plane_dot_number_default);
    dotNumberColorPressedDefault = resources.getColor(R.color.input_plane_dot_number_pressed);
    dotNumberColorPressedCalibration =
        Utils.averageColors(dotNumberColorPressedDefault, background);
    dotNumberColorDefaultCalibration = Utils.averageColors(dotNumberColorDefault, background);

    touchCirclesPaint = new Paint();
    touchCirclesPaint.setColor(resources.getColor(R.color.input_plane_touch_circle));
    touchCirclesPaint.setStyle(Paint.Style.STROKE);
    touchCirclesPaint.setStrokeWidth(
        resources.getDimension(R.dimen.input_plane_touch_circle_stroke_width));
  }

  /** Reads saved points from SharedPreference. */
  abstract List<PointF> readLayoutPoints(Size screenSize);

  /** Writes points to SharedPreference. */
  abstract void writeLayoutPoints(List<PointF> centerPoints, Size size);

  /** Creates default dot points. */
  abstract List<PointF> buildDotTargetCenters(Size screenSize);

  /** Sorts dot points to divide them into two groups. */
  abstract void sortDotCentersFirstTime(List<PointF> dotCenters);

  /** Sorts grouped dot points. */
  abstract void sortDotCentersByGroup(List<PointF> group, boolean isFirstGroup);

  /** Recreates swipe result to match expectation */
  abstract BrailleInputPlaneResult createSwipe(Swipe swipe);

  /** Recreates dot hold and swipe result to match expectation */
  abstract BrailleInputPlaneResult createDotHoldAndSwipe(
      Swipe swipe, BrailleCharacter heldBrailleCharacter);

  abstract int getRotateDegree();

  abstract PointF getCaptionCenterPoint(Size screenSize);

  abstract int[] getInputViewCaptionTranslate(Size screenSize);

  abstract Size getInputViewCaptionScreenSize(Size screenSize);

  public void setTableTopMode(boolean isTableTopMode) {
    saveTrackedPoints();
    cancelPlacedDotPlacement();
    this.isTableTopMode = isTableTopMode;
    calibrationFailCount = 0;
    refresh();
    // We allow user to change orientation in first step of two-step calibration because it takes
    // some time for user to change to the hold position or put it on the table after selects
    // calibration in the context menu,
    if (twoStepCalibrationState == STEP2) {
      // Cancel calibration.
      twoStepCalibrationState = NONE;
      calibrationFailCount = 0;
      customOnGestureListener.onTwoStepCalibrationFailed();
    }
  }

  public void setOptions(BrailleInputOptions options) {
    saveTrackedPoints();
    cancelDotPlacement();
    this.options = options;
    refresh();
  }

  /** Whether keyboard is in the process of two step calibration. */
  public boolean inTwoStepCalibration() {
    return twoStepCalibrationState != NONE;
  }

  public List<DotTarget> getDotTargets() {
    return Collections.unmodifiableList(ImmutableList.copyOf(dotTargets));
  }

  private void refresh() {
    this.numberOfColumnsTabletop = options.brailleType().getDotCount();
    this.numberOfRowsScreenAway =
        options.brailleType().getDotCount() / NUMBER_OF_COLUMNS_SCREEN_AWAY;
    dotTargets = buildDotTargets(sizeInPixels);
  }

  private List<DotTarget> buildCalibratedDotTargets(Collection<PointF> points) {
    List<DotTarget> dotTargets = new ArrayList<>();
    List<PointF> pointList = new ArrayList<>(points);
    sortDotCenters(pointList);
    int[] dotNumber = getDotNumberOrder();
    for (int i = 0; i < pointList.size(); i++) {
      dotTargets.add(new DotTarget(dotNumber[i], pointList.get(i).x, pointList.get(i).y));
    }
    return dotTargets;
  }

  /**
   * Whether the dots are in two upright columns, as with a slate and stylus: a fixed layout on the
   * screen as displayed, without calibration, dot tracking or turning to face the user.
   */
  boolean isSlate() {
    return options.slateLayout() != SlateLayout.NONE && !options.tutorialMode();
  }

  /**
   * The dots of a slate layout: two columns down the screen, dots 1 2 3 (and 7) in one and 4 5 6
   * (and 8) in the other, from top to bottom. With {@link SlateLayout#SLATE}, 4 5 6 are on the
   * left, as a slate and stylus writes; with {@link SlateLayout#REVERSE}, 1 2 3 are.
   */
  @VisibleForTesting
  List<DotTarget> buildSlateDotTargets(Size screenSize) {
    int dotCount = options.brailleType().getDotCount();
    int rowCount = dotCount / NUMBER_OF_COLUMNS_SCREEN_AWAY;
    int width = screenSize.getWidth();
    int height = screenSize.getHeight();
    int dotDiameter = 2 * dotRadius;
    float rowSpacer = ((float) height - rowCount * dotDiameter) / (rowCount + 1);
    float columnSpacer = ((float) width - NUMBER_OF_COLUMNS_SCREEN_AWAY * dotDiameter) / 3;
    float leftX = columnSpacer + dotRadius;
    float rightX = width - columnSpacer - dotRadius;
    int[][] columns =
        DotNumberOrder.slateColumns(dotCount, options.slateLayout() == SlateLayout.REVERSE);
    int[] left = columns[0];
    int[] right = columns[1];
    List<DotTarget> dotTargets = new ArrayList<>();
    for (int row = 0; row < rowCount; row++) {
      float centerY = rowSpacer + dotRadius + row * (dotDiameter + rowSpacer);
      dotTargets.add(new DotTarget(left[row], leftX, centerY));
      dotTargets.add(new DotTarget(right[row], rightX, centerY));
    }
    // Sorted by dot number, as the other layouts are.
    dotTargets.sort((a, b) -> Integer.compare(a.dotNumber, b.dotNumber));
    return dotTargets;
  }

  /** A swipe on a slate layout, which faces the user as the screen is displayed. */
  BrailleInputPlaneResult createSlateSwipe(Swipe swipe) {
    return BrailleInputPlaneResult.createSwipe(new Swipe(swipe));
  }

  /** A dot hold and swipe on a slate layout. */
  BrailleInputPlaneResult createSlateDotHoldAndSwipe(
      Swipe swipe, BrailleCharacter heldBrailleCharacter) {
    return BrailleInputPlaneResult.createDotHoldAndDotSwipe(new Swipe(swipe), heldBrailleCharacter);
  }

  @VisibleForTesting
  List<DotTarget> buildDotTargets(Size screenSize) {
    if (isSlate()) {
      List<DotTarget> slateTargets = buildSlateDotTargets(screenSize);
      updateDotPosition(slateTargets);
      return slateTargets;
    }
    List<PointF> dotCenters = new ArrayList<>();
    if (!options.tutorialMode()) {
      dotCenters = readLayoutPoints(screenSize);
    }
    if (dotCenters.isEmpty()) {
      dotCenters = buildDotTargetCenters(screenSize);
    }
    sortDotCenters(dotCenters);

    // Now we create the DotTarget.
    List<DotTarget> dotTargets = new ArrayList<>();
    int[] dotNumber = getDotNumberOrder();
    for (int i = 0; i < dotCenters.size(); i++) {
      PointF center = dotCenters.get(i);
      dotTargets.add(new DotTarget(dotNumber[i], center.x, center.y));
    }
    updateDotPosition(dotTargets);
    return dotTargets;
  }

  private void updateDotPosition(List<DotTarget> dotTargets) {
    dotCenterPosition = new PointF[options.brailleType().getDotCount()];
    textPosition = new PointF[options.brailleType().getDotCount()];
    for (int i = 0; i < options.brailleType().getDotCount(); i++) {
      dotCenterPosition[i] = new PointF(dotTargets.get(i).center.x, dotTargets.get(i).center.y);
      textPosition[i] =
          new PointF(dotTargets.get(i).center.x, dotTargets.get(i).center.y + textBaseline);
    }
  }

  private int[] getDotNumberOrder() {
    return DotNumberOrder.order(
        options.brailleType().getDotCount(),
        isTableTopMode,
        options.reverseDots(),
        options.flipDotsVertically());
  }

  @VisibleForTesting
  void sortDotCenters(List<PointF> dotCenters) {
    // Sort first time to decide rough position.
    sortDotCentersFirstTime(dotCenters);
    // Sort second time to deal with same vertical/horizontal position dots.
    List<PointF> copy = new ArrayList<>(dotCenters);
    dotCenters.clear();
    for (int i = 0; i < GROUP_COUNT; i++) {
      List<PointF> group =
          new ArrayList<>(
              copy.subList(
                  i * options.brailleType().getDotCount() / GROUP_COUNT,
                  options.brailleType().getDotCount() / GROUP_COUNT * (i + 1)));
      sortDotCentersByGroup(group, i == 0);
      dotCenters.addAll(group);
    }
  }

  List<PointF> buildDotTargetCentersLandscape(Size screenSize) {
    List<PointF> dotCenters = new ArrayList<>();
    int width = screenSize.getWidth();
    int height = screenSize.getHeight();
    int dotDiameter = 2 * dotRadius;
    int columnCount = isTableTopMode ? numberOfColumnsTabletop : NUMBER_OF_COLUMNS_SCREEN_AWAY;
    int rowCount = isTableTopMode ? NUMBER_OF_ROWS_TABLETOP : numberOfRowsScreenAway;

    // Variables rS and cS are rowSpacer and columnSpacer, respectively.
    float rS = ((float) height - rowCount * dotDiameter) / (rowCount + 1);
    float cS = ((float) width - columnCount * dotDiameter) / (columnCount + 1);

    // Build the center point of each dot as if we are in landscape mode.
    for (int column = 0; column < columnCount; column++) {
      float centerX = width - (cS + dotRadius + column * (dotDiameter + cS));
      for (int row = 0; row < rowCount; row++) {
        float centerY = rS + dotRadius + row * (dotDiameter + rS);
        dotCenters.add(new PointF(centerX, centerY));
      }
    }
    return dotCenters;
  }

  /**
   * Sets orientation of BrailleInputPlane
   *
   * @param orientation the orientation of the view
   * @param screenSize used as the height and width of the canvas
   */
  public void setOrientation(int orientation, Size screenSize) {
    saveTrackedPoints();
    cancelPlacedDotPlacement();
    this.orientation = orientation;
    this.sizeInPixels = screenSize;
    dotTargets = buildDotTargets(screenSize);
  }

  /** See {@link MultitouchHandler#setOverlappingChords(boolean)}. */
  void setOverlappingChords(boolean overlappingChords) {
    multitouchHandler.setOverlappingChords(overlappingChords);
  }

  /** Set the accumulation mode. See {@link MultitouchHandler#setAccumulationMode(boolean)}. */
  void setAccumulationMode(boolean accumulationMode) {
    multitouchHandler.setAccumulationMode(accumulationMode);
  }

  /** Get the accumulation mode. See {@link MultitouchHandler#isAccumulationMode()}. */
  boolean isAccumulationMode() {
    return multitouchHandler.isAccumulationMode();
  }

  /**
   * Process touch input and return a {@link BrailleInputPlaneResult} if commission occurred.
   *
   * @param event the MotionEvent as received by the owning View's onTouchEvent() method.
   */
  boolean onTouchEvent(MotionEvent event) {
    if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
      // Once per gesture, after the view has decided which way the layout faces.
      updateIgnoredEdges();
      multitouchHandler.setHoldDelayMillis(BrailleUserPreferences.readDotHoldDelayMs(context));
      multitouchHandler.setSwipeThresholds(
          BrailleUserPreferences.readSwipeMinDistanceMm(context),
          BrailleUserPreferences.readSwipeSensitivity(context));
    }
    boolean result = multitouchHandler.onTouchEvent(event);
    currentlyPressedDots = matchTouchToTargets(multitouchHandler.getActivePoints());
    return result;
  }

  /**
   * Reads the ignored edges and sets the margins where fingers are ignored, turned from the edges
   * as the user holds the device to the edges of the layout. See {@link EdgeMargins}.
   */
  private void updateIgnoredEdges() {
    int[] userMm = BrailleUserPreferences.readIgnoredEdgesMm(context);
    float[] userMargins = new float[userMm.length];
    boolean any = false;
    for (int i = 0; i < userMm.length; i++) {
      if (userMm[i] > 0) {
        userMargins[i] = Utils.mmToPixels(resources, userMm[i]);
        any = true;
      }
    }
    if (!any) {
      multitouchHandler.setIgnoredArea(null);
      return;
    }
    int[] userEdgeOfLayoutEdge = new int[EdgeMargins.TOWARD_LAYOUT_EDGE.length];
    for (int i = 0; i < userEdgeOfLayoutEdge.length; i++) {
      // The swipe as the keyboard reports it names the edge as the user holds the device.
      Swipe toward = createSwipe(new Swipe(EdgeMargins.TOWARD_LAYOUT_EDGE[i], 1)).swipe;
      userEdgeOfLayoutEdge[i] = EdgeMargins.userEdge(toward.getDirection());
    }
    float[] margins = EdgeMargins.layoutMargins(userMargins, userEdgeOfLayoutEdge);
    float width = sizeInPixels.getWidth();
    float height = sizeInPixels.getHeight();
    multitouchHandler.setIgnoredArea((x, y) -> EdgeMargins.contains(x, y, width, height, margins));
  }

  private boolean processMultitouchResult(MultitouchResult touchResult) {
    if (dotPlacement != null) {
      onDotPlacementTouch(dotPlacement, touchResult);
      // Nothing is typed or run while the dots are placed.
      return true;
    }
    if (twoStepCalibrationState != NONE) {
      if (touchResult.type != MultitouchResult.TYPE_CALIBRATION_HOLD
          || touchResult.heldPoints.size() != options.brailleType().getDotCount() / 2) {
        if (calibrationFailCount < CALIBRATION_MAXIMUM_FAIL_COUNT) {
          calibrationFailCount++;
          customOnGestureListener.onTwoStepCalibrationRetry(twoStepCalibrationState == STEP1);
        } else {
          dotTargets = buildDotTargets(sizeInPixels);
          calibrationFailCount = 0;
          twoStepCalibrationState = NONE;
          customOnGestureListener.onTwoStepCalibrationFailed();
        }
        // Return true otherwise unexpected dots will be produced after fingers are released.
        return true;
      }
    }
    if (isSlate() && touchResult.type == MultitouchResult.TYPE_CALIBRATION_HOLD) {
      // The slate layout has fixed dots.
      return true;
    }
    switch (touchResult.type) {
      case MultitouchResult.TYPE_TAP -> {
        followFingers(touchResult.releasedPoints);
        return customOnGestureListener.detect(
            Optional.of(
                BrailleInputPlaneResult.createTapAndRelease(
                    new BrailleCharacter(matchTouchToTargetNumbers(touchResult.releasedPoints)))));
      }
      case MultitouchResult.TYPE_SWIPE -> {
        BrailleInputPlaneResult result = createSwipe(touchResult.swipe);
        result.swipeStartDot = swipeStartDot(touchResult);
        return customOnGestureListener.detect(Optional.of(result));
      }
      case MultitouchResult.TYPE_HOLD -> {
        return customOnGestureListener.detect(
            Optional.of(BrailleInputPlaneResult.createHold(touchResult.heldPoints.size())));
      }
      case MultitouchResult.TYPE_CALIBRATION_HOLD -> {
        if (twoStepCalibrationState != NONE) {
          Optional<BrailleInputPlaneResult> result =
              Optional.of(
                  BrailleInputPlaneResult.createCalibration(
                      twoStepCalibrationState == STEP1, touchResult.heldPoints.size()));
          doTwoStepCalibration(touchResult.heldPoints);
          calibrationFailCount = 0;
          return customOnGestureListener.detect(result);
        } else if (touchResult.firstHandPoints != null
            && !isFirstHandOnOneSide(touchResult.heldPoints, touchResult.firstHandPoints)) {
          // The fingers weren't put down one hand and then the other, so this is typing.
          return false;
        } else if (5 <= touchResult.heldPoints.size() && touchResult.heldPoints.size() <= 8) {
          Optional<BrailleInputPlaneResult> result =
              Optional.of(
                  BrailleInputPlaneResult.createCalibration(
                      /* isLeft= */ false, touchResult.heldPoints.size()));
          doCalibration(touchResult.heldPoints);
          calibrationFailCount = 0;
          return customOnGestureListener.detect(result);
        }
      }
      case MultitouchResult.TYPE_HOLD_AND_SWIPE -> {
        return customOnGestureListener.detect(
            Optional.of(
                createDotHoldAndSwipe(
                    touchResult.swipe,
                    new BrailleCharacter(matchTouchToTargetNumbers(touchResult.heldPoints)))));
      }
      case MultitouchResult.TYPE_INVALID -> {
        return customOnGestureListener.detect(
            Optional.of(BrailleInputPlaneResult.createInvalidGesture()));
      }
      default -> {}
    }
    return false;
  }

  /**
   * Draw on to the given {@link Canvas}
   *
   * @param canvas the Canvas as received by the owning View.
   */
  void onDraw(Canvas canvas) {
    drawDots(canvas);
    drawTouchCircles(canvas, multitouchHandler.getActivePoints());
  }

  /**
   * Whether the fingers of the hand put down first, among {@code points}, are the fingers on one
   * side of the others, as the dots of one hand are.
   */
  private boolean isFirstHandOnOneSide(List<PointF> points, List<PointF> firstHandPoints) {
    List<PointF> sorted = new ArrayList<>(points);
    sortDotCentersFirstTime(sorted);
    List<Integer> sideOrder = new ArrayList<>();
    for (PointF point : sorted) {
      sideOrder.add(indexOfSame(points, point));
    }
    Set<Integer> firstHand = new HashSet<>();
    for (PointF point : firstHandPoints) {
      firstHand.add(indexOfSame(points, point));
    }
    return QuickCalibration.isOneSide(sideOrder, firstHand);
  }

  private static int indexOfSame(List<PointF> points, PointF point) {
    for (int i = 0; i < points.size(); i++) {
      if (points.get(i) == point) {
        return i;
      }
    }
    return -1;
  }

  /** Whether the dots are being placed one at a time. */
  boolean inDotPlacement() {
    return dotPlacement != null;
  }

  /**
   * Starts placing the dots one at a time: each dot, from dot 1, goes where one finger is held, for
   * the dot hold delay. A swipe cancels. The positions are used and saved, as calibration saves
   * them, only once every dot is placed, in an order that the layout keeps. Returns false, without
   * starting, on the slate layout, which has fixed dots, and in the tutorial.
   */
  boolean startDotPlacement() {
    if (isSlate() || options.tutorialMode()) {
      return false;
    }
    discardTrackedPoints();
    twoStepCalibrationState = NONE;
    calibrationFailCount = 0;
    dotPlacement = new DotPlacement(options.brailleType().getDotCount(), 2 * dotRadius);
    return true;
  }

  /** Stops placing the dots one at a time, if they are, and keeps the positions as they were. */
  void cancelDotPlacement() {
    if (dotPlacement != null) {
      endDotPlacement(DotPlacement.CANCELLED);
    }
  }

  /**
   * Cancels placing the dots one at a time once a dot has been placed for the layout in use. Before
   * that, the user may still be turning the device to the layout to place the dots in.
   */
  private void cancelPlacedDotPlacement() {
    if (dotPlacement != null && dotPlacement.getPlacedCount() > 0) {
      cancelDotPlacement();
    }
  }

  private void endDotPlacement(int result) {
    dotPlacement = null;
    customOnGestureListener.onDotPlacementEnded(result);
  }

  /** Places the next dot where one finger is held, cancels on a swipe, or asks again. */
  private void onDotPlacementTouch(DotPlacement placement, MultitouchResult touchResult) {
    if (touchResult.type == MultitouchResult.TYPE_SWIPE) {
      endDotPlacement(DotPlacement.CANCELLED);
      return;
    }
    if (touchResult.type != MultitouchResult.TYPE_HOLD || touchResult.heldPoints.size() != 1) {
      customOnGestureListener.onDotToPlace(placement.getNextDot(), 0);
      return;
    }
    PointF point = touchResult.heldPoints.get(0);
    int tooCloseTo = placement.place(point.x, point.y);
    if (tooCloseTo != 0 || !placement.isDone()) {
      customOnGestureListener.onDotToPlace(placement.getNextDot(), tooCloseTo);
      return;
    }
    List<DotTarget> placed = placedDotTargets(placement.points());
    if (placed == null) {
      endDotPlacement(DotPlacement.OUT_OF_ORDER);
      return;
    }
    oldDotTargets = new ArrayList<>(dotTargets);
    dotTargets = placed;
    updateDotPosition(dotTargets);
    endDotPlacement(DotPlacement.DONE);
  }

  /**
   * The dots at {@code byDot}, the places of dots 1 to the last, as they load once saved, or null
   * when saving would give a place another dot's number.
   */
  @Nullable
  private List<DotTarget> placedDotTargets(List<PointF> byDot) {
    List<PointF> sorted = new ArrayList<>(byDot);
    sortDotCenters(sorted);
    int[] dotNumber = getDotNumberOrder();
    if (!DotPlacement.matchesOrder(byDot, sorted, dotNumber)) {
      return null;
    }
    List<DotTarget> targets = new ArrayList<>();
    for (int i = 0; i < sorted.size(); i++) {
      targets.add(new DotTarget(dotNumber[i], sorted.get(i).x, sorted.get(i).y));
    }
    return targets;
  }

  /** Calibrates dots positions by two steps. */
  void calibrateByTwoSteps() {
    if (isSlate()) {
      return;
    }
    dotPlacement = null;
    discardTrackedPoints();
    twoStepCalibrationState = STEP1;
    calibrationFailCount = 0;
  }

  /**
   * Figure which dots are pressed by the given points.
   *
   * <p>We iterate through the touch points and at each iteration identify, and remove the point
   * after saving an association link between that point at the dot closest to it.
   */
  private Set<DotTarget> matchTouchToTargets(Collection<PointF> points) {
    Set<DotTarget> result = new HashSet<>();
    Set<PointF> pointsYetToBeProcessed = new HashSet<>(points);
    Set<DotTarget> dotsYetToBeProcessed = new HashSet<>(dotTargets);
    while (!pointsYetToBeProcessed.isEmpty() && !dotsYetToBeProcessed.isEmpty()) {
      double bestDistance = Double.MAX_VALUE;
      DotTarget bestDot = null;
      PointF bestPoint = null;
      for (DotTarget dot : dotsYetToBeProcessed) {
        for (PointF point : pointsYetToBeProcessed) {
          double thisDistance = Utils.distance(dot.center, point);
          if (thisDistance < bestDistance) {
            bestDistance = thisDistance;
            bestDot = dot;
            bestPoint = point;
          }
        }
      }
      result.add(new DotTarget(bestDot.dotNumber, bestPoint.x, bestPoint.y));
      pointsYetToBeProcessed.remove(bestPoint);
      dotsYetToBeProcessed.remove(bestDot);
    }
    return result;
  }

  /**
   * The dot that a tap where the one-finger swipe of {@code touchResult} started types, or 0 for a
   * swipe of more fingers.
   */
  private int swipeStartDot(MultitouchResult touchResult) {
    if (touchResult.swipe == null
        || touchResult.swipe.getTouchCount() != 1
        || touchResult.releasedPoints == null
        || touchResult.releasedPoints.size() != 1) {
      return 0;
    }
    return matchTouchToTargets(touchResult.releasedPoints).stream()
        .findFirst()
        .map(dotTarget -> dotTarget.dotNumber)
        .orElse(0);
  }

  /** Figure which dot numbers are pressed by the given points. */
  private Set<Integer> matchTouchToTargetNumbers(Collection<PointF> points) {
    return matchTouchToTargets(points).stream()
        .map(dotTarget -> dotTarget.dotNumber)
        .collect(Collectors.toSet());
  }

  private void drawDots(Canvas canvas) {
    for (int i = 0; i < dotTargets.size(); i++) {
      boolean pressed = false;
      for (DotTarget dotTarget : currentlyPressedDots) {
        pressed = dotTarget.dotNumber == dotTargets.get(i).dotNumber;
        if (pressed) {
          break;
        }
      }
      boolean useDefaultColor =
          twoStepCalibrationState == NONE
              || (twoStepCalibrationState == STEP2
                  && (options.reverseDots()
                      == (i >= options.brailleType().getDotCount() / GROUP_COUNT)));
      // Draw dot background.
      int dotBackgroundColor =
          useDefaultColor ? dotBackgroundColorDefault : dotBackgroundColorDefaultCalibration;
      int dotBackgroundColorPressed =
          useDefaultColor ? dotBackgroundColorPressedDefault : dotBackgroundColorPressedCalibration;
      dotBackgroundPaint.setColor(pressed ? dotBackgroundColorPressed : dotBackgroundColor);
      canvas.drawCircle(
          dotCenterPosition[i].x, dotCenterPosition[i].y, dotRadius, dotBackgroundPaint);
      int dotNumberColor =
          useDefaultColor ? dotNumberColorDefault : dotNumberColorDefaultCalibration;
      int dotNumberColorPressed =
          useDefaultColor ? dotNumberColorPressedDefault : dotNumberColorPressedCalibration;
      // Draw dot number (text).
      dotNumberPaint.setColor(pressed ? dotNumberColorPressed : dotNumberColor);
      String text = Integer.toString(dotTargets.get(i).dotNumber);
      canvas.save();
      canvas.rotate(getRotateDegree(), dotCenterPosition[i].x, dotCenterPosition[i].y);
      canvas.drawText(text, textPosition[i].x, textPosition[i].y, dotNumberPaint);
      canvas.restore();
    }
  }

  public void createAnimator(View view) {
    if (options.tutorialMode()) {
      return;
    }
    dotCenterPosition = new PointF[options.brailleType().getDotCount()];
    textPosition = new PointF[options.brailleType().getDotCount()];
    for (int i = 0; i < options.brailleType().getDotCount(); i++) {
      dotCenterPosition[i] = new PointF();
      textPosition[i] = new PointF();
    }
    AnimatorSet animatorSet = new AnimatorSet();
    List<Animator> animatorList = new ArrayList<>();
    for (int i = 0; i < dotTargets.size(); i++) {
      PropertyValuesHolder propertyX =
          PropertyValuesHolder.ofFloat(
              "ScaleX", oldDotTargets.get(i).center.x, dotTargets.get(i).center.x);
      PropertyValuesHolder propertyY =
          PropertyValuesHolder.ofFloat(
              "ScaleY", oldDotTargets.get(i).center.y, dotTargets.get(i).center.y);
      PropertyValuesHolder propertyAlpha = PropertyValuesHolder.ofInt("alpha", 0, 255);
      ValueAnimator animator = new ValueAnimator();
      animator.setValues(propertyX, propertyY, propertyAlpha);
      animator.setDuration(ANIMATION_DURATION_MS);
      animator.setInterpolator(new LinearInterpolator());
      int finalI = i;
      animator.addUpdateListener(
          valueAnimator -> {
            float xPosition = (Float) valueAnimator.getAnimatedValue("ScaleX");
            float yPosition = (Float) valueAnimator.getAnimatedValue("ScaleY");
            textPosition[finalI].x = xPosition;
            textPosition[finalI].y = yPosition + textBaseline;
            dotCenterPosition[finalI].x = xPosition;
            dotCenterPosition[finalI].y = yPosition;
            view.invalidate();
          });
      animatorList.add(animator);
    }
    animatorSet.playTogether(animatorList);
    animatorSet.start();
  }

  private void drawTouchCircles(Canvas canvas, Collection<PointF> points) {
    float scaleFactor =
        Utils.getResourcesFloat(resources, R.dimen.input_plane_touch_circle_size_multiplier);
    int touchCircleRadius = (int) (scaleFactor * dotRadius);
    for (PointF point : points) {
      canvas.drawCircle(point.x, point.y, touchCircleRadius, touchCirclesPaint);
    }
  }

  /**
   * Moves the dots toward the fingers of a typed cell when dot tracking is on. Keeps the dots in
   * place when the move would change which dot number a position loads as.
   */
  private void followFingers(Collection<PointF> points) {
    if (points == null
        || options.tutorialMode()
        || isSlate()
        || twoStepCalibrationState != NONE
        || dotPlacement != null
        || !customOnGestureListener.isDotTrackingEnabled()) {
      return;
    }
    int dotCount = dotTargets.size();
    float[] xs = new float[dotCount];
    float[] ys = new float[dotCount];
    int[] hands = new int[dotCount];
    for (int i = 0; i < dotCount; i++) {
      DotTarget dot = dotTargets.get(i);
      xs[i] = dot.center.x;
      ys[i] = dot.center.y;
      hands[i] = DotTracking.handOf(dot.dotNumber);
    }
    List<DotTarget> touches = new ArrayList<>(matchTouchToTargets(points));
    int[] touchedDots = new int[touches.size()];
    float[] touchXs = new float[touches.size()];
    float[] touchYs = new float[touches.size()];
    for (int t = 0; t < touches.size(); t++) {
      DotTarget touch = touches.get(t);
      touchedDots[t] = indexOfDotNumber(touch.dotNumber);
      touchXs[t] = touch.center.x;
      touchYs[t] = touch.center.y;
    }
    float[][] moved =
        DotTracking.follow(
            xs,
            ys,
            hands,
            touchedDots,
            touchXs,
            touchYs,
            /* minSpacing= */ 2 * dotRadius,
            sizeInPixels.getWidth(),
            sizeInPixels.getHeight());
    if (moved == null) {
      return;
    }
    List<PointF> oldCenters = new ArrayList<>();
    List<PointF> newCenters = new ArrayList<>();
    for (int i = 0; i < dotCount; i++) {
      oldCenters.add(dotTargets.get(i).center);
      newCenters.add(new PointF(moved[0][i], moved[1][i]));
    }
    if (!Arrays.equals(sortedOrder(oldCenters), sortedOrder(newCenters))) {
      return;
    }
    List<DotTarget> movedTargets = new ArrayList<>();
    for (int i = 0; i < dotCount; i++) {
      movedTargets.add(
          new DotTarget(dotTargets.get(i).dotNumber, newCenters.get(i).x, newCenters.get(i).y));
    }
    dotTargets = movedTargets;
    updateDotPosition(dotTargets);
    trackedPointsUnsaved = true;
    trackedPointsHandler.removeCallbacks(saveTrackedPointsRunnable);
    trackedPointsHandler.postDelayed(saveTrackedPointsRunnable, TRACKED_POINTS_SAVE_DELAY_MS);
  }

  private int indexOfDotNumber(int dotNumber) {
    for (int i = 0; i < dotTargets.size(); i++) {
      if (dotTargets.get(i).dotNumber == dotNumber) {
        return i;
      }
    }
    return -1;
  }

  /** Where each of {@code centers} lands when the saved layout is sorted into dot order. */
  private int[] sortedOrder(List<PointF> centers) {
    List<PointF> sorted = new ArrayList<>(centers);
    sortDotCenters(sorted);
    int[] order = new int[sorted.size()];
    for (int i = 0; i < sorted.size(); i++) {
      order[i] = indexOfSame(centers, sorted.get(i));
    }
    return order;
  }

  /** Saves dot positions moved by dot tracking, if any. */
  void saveTrackedPoints() {
    trackedPointsHandler.removeCallbacks(saveTrackedPointsRunnable);
    if (!trackedPointsUnsaved) {
      return;
    }
    trackedPointsUnsaved = false;
    // The saved points are keyed by the current typing language's dot count.
    if (options.tutorialMode()
        || twoStepCalibrationState != NONE
        || BrailleUserPreferences.getCurrentTypingLanguageType(context).getDotCount()
            != dotTargets.size()) {
      return;
    }
    storeLayoutPoints();
  }

  private void discardTrackedPoints() {
    trackedPointsHandler.removeCallbacks(saveTrackedPointsRunnable);
    trackedPointsUnsaved = false;
  }

  /** Stores points positions in the SharedPreference. */
  void storeLayoutPoints() {
    if (isSlate()) {
      // The fixed slate dots aren't saved over those of screen-away mode.
      return;
    }
    List<PointF> centerPoints = new ArrayList<>();
    for (DotTarget dotTarget : dotTargets) {
      centerPoints.add(dotTarget.center);
    }
    writeLayoutPoints(centerPoints, sizeInPixels);
  }

  private void doTwoStepCalibration(List<PointF> pointList) {
    if (!options.tutorialMode()) {
      sortDotCentersByGroup(pointList, twoStepCalibrationState == STEP1);
      oldDotTargets = new ArrayList<>(dotTargets);
      int[] dotNumber = getDotNumberOrder();
      for (int i = 0; i < pointList.size(); i++) {
        int index =
            options.reverseDots()
                ? (twoStepCalibrationState == STEP1
                    ? options.brailleType().getDotCount() / GROUP_COUNT + i
                    : i)
                : (twoStepCalibrationState == STEP1
                    ? i
                    : options.brailleType().getDotCount() / GROUP_COUNT + i);
        dotTargets.set(
            index, new DotTarget(dotNumber[index], pointList.get(i).x, pointList.get(i).y));
      }
    }
    if (twoStepCalibrationState == STEP1) {
      twoStepCalibrationState = STEP2;
    } else if (twoStepCalibrationState == STEP2) {
      twoStepCalibrationState = NONE;
    }
  }

  private void doCalibration(List<PointF> holdPoints) {
    // Calibration replaces the tracked positions, and the keyboard saves them when it succeeds.
    discardTrackedPoints();
    // Do 2-step calibration for 5/6/7 dots.
    if (holdPoints.size() == 5
        || ((holdPoints.size() == BrailleType.SIX_DOT.getDotCount()
                && options.brailleType() == BrailleType.EIGHT_DOT)
            || (holdPoints.size() == 7 && options.brailleType() == BrailleType.EIGHT_DOT))) {
      twoStepCalibrationState = STEP1;
    } else if (!options.tutorialMode()
        && (holdPoints.size() == BrailleType.SIX_DOT.getDotCount()
            || holdPoints.size() == BrailleType.EIGHT_DOT.getDotCount())) {
      oldDotTargets = new ArrayList<>(dotTargets);
      dotTargets = buildCalibratedDotTargets(holdPoints);
    }
  }

  /** Contains dot coordinate and its dot number. */
  public static class DotTarget {
    private final PointF center;
    private final int dotNumber;

    private DotTarget(int dotNumber, float centerX, float centerY) {
      this.dotNumber = dotNumber;
      this.center = new PointF(centerX, centerY);
    }

    public PointF getCenter() {
      return new PointF(center.x, center.y);
    }

    public int getDotNumber() {
      return dotNumber;
    }
  }
}
