package io.github.aaron_gh.sandfly.screenreader;

import static android.accessibilityservice.AccessibilityService.GESTURE_DOUBLE_TAP;
import static android.accessibilityservice.AccessibilityService.GESTURE_DOUBLE_TAP_AND_HOLD;
import static android.accessibilityservice.AccessibilityService.GESTURE_SWIPE_DOWN;
import static android.accessibilityservice.AccessibilityService.GESTURE_SWIPE_DOWN_AND_LEFT;
import static android.accessibilityservice.AccessibilityService.GESTURE_SWIPE_DOWN_AND_RIGHT;
import static android.accessibilityservice.AccessibilityService.GESTURE_SWIPE_DOWN_AND_UP;
import static android.accessibilityservice.AccessibilityService.GESTURE_SWIPE_LEFT;
import static android.accessibilityservice.AccessibilityService.GESTURE_SWIPE_LEFT_AND_DOWN;
import static android.accessibilityservice.AccessibilityService.GESTURE_SWIPE_LEFT_AND_RIGHT;
import static android.accessibilityservice.AccessibilityService.GESTURE_SWIPE_LEFT_AND_UP;
import static android.accessibilityservice.AccessibilityService.GESTURE_SWIPE_RIGHT;
import static android.accessibilityservice.AccessibilityService.GESTURE_SWIPE_RIGHT_AND_DOWN;
import static android.accessibilityservice.AccessibilityService.GESTURE_SWIPE_RIGHT_AND_LEFT;
import static android.accessibilityservice.AccessibilityService.GESTURE_SWIPE_RIGHT_AND_UP;
import static android.accessibilityservice.AccessibilityService.GESTURE_SWIPE_UP;
import static android.accessibilityservice.AccessibilityService.GESTURE_SWIPE_UP_AND_DOWN;
import static android.accessibilityservice.AccessibilityService.GESTURE_SWIPE_UP_AND_LEFT;
import static android.accessibilityservice.AccessibilityService.GESTURE_SWIPE_UP_AND_RIGHT;
import static android.accessibilityservice.TouchInteractionController.STATE_CLEAR;
import static android.accessibilityservice.TouchInteractionController.STATE_DELEGATING;
import static android.accessibilityservice.TouchInteractionController.STATE_DRAGGING;
import static android.accessibilityservice.TouchInteractionController.STATE_TOUCH_EXPLORING;
import static android.accessibilityservice.TouchInteractionController.STATE_TOUCH_INTERACTING;
import static android.view.MotionEvent.ACTION_DOWN;
import static android.view.MotionEvent.ACTION_MOVE;
import static android.view.MotionEvent.ACTION_POINTER_DOWN;
import static android.view.MotionEvent.INVALID_POINTER_ID;
import static io.github.aaron_gh.sandfly.screenreader.PrimesController.TimerAction.TOUCH_EXPLORE_DELAY_100;
import static io.github.aaron_gh.sandfly.screenreader.PrimesController.TimerAction.TOUCH_EXPLORE_DELAY_150;
import static io.github.aaron_gh.sandfly.screenreader.PrimesController.TimerAction.TOUCH_EXPLORE_DELAY_200;
import static io.github.aaron_gh.sandfly.screenreader.PrimesController.TimerAction.TOUCH_EXPLORE_DELAY_250;
import static io.github.aaron_gh.sandfly.screenreader.PrimesController.TimerAction.TOUCH_EXPLORE_DELAY_TYPING_100;
import static io.github.aaron_gh.sandfly.screenreader.PrimesController.TimerAction.TOUCH_EXPLORE_DELAY_TYPING_150;
import static io.github.aaron_gh.sandfly.screenreader.PrimesController.TimerAction.TOUCH_EXPLORE_DELAY_TYPING_200;
import static io.github.aaron_gh.sandfly.screenreader.PrimesController.TimerAction.TOUCH_EXPLORE_DELAY_TYPING_250;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureAnalyticsEvent.EVENT_TAP_TO_TOUCH_EXPLORE;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_2_FINGER_ROTATE_CLOCKWISE;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_2_FINGER_ROTATE_COUNTERCLOCKWISE;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_2_FINGER_PINCH;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_2_FINGER_SCRUB;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_2_FINGER_SPREAD;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_3_FINGER_PINCH;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_3_FINGER_SPREAD;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_4_FINGER_PINCH;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_4_FINGER_SPREAD;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_EDGE_LONG_SWIPE_DOWN_FROM_TOP_LEFT;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_EDGE_LONG_SWIPE_DOWN_FROM_TOP_RIGHT;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_EDGE_LONG_SWIPE_LEFT_FROM_RIGHT_BOTTOM;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_EDGE_LONG_SWIPE_LEFT_FROM_RIGHT_TOP;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_EDGE_LONG_SWIPE_RIGHT_FROM_LEFT_BOTTOM;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_EDGE_LONG_SWIPE_RIGHT_FROM_LEFT_TOP;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_EDGE_LONG_SWIPE_UP_FROM_BOTTOM;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_EDGE_SWIPE_DOWN_FROM_TOP_LEFT;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_EDGE_SWIPE_DOWN_FROM_TOP_RIGHT;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_EDGE_SWIPE_LEFT_FROM_RIGHT_BOTTOM;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_EDGE_SWIPE_LEFT_FROM_RIGHT_TOP;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_EDGE_SWIPE_RIGHT_FROM_LEFT_BOTTOM;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_EDGE_SWIPE_RIGHT_FROM_LEFT_TOP;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_EDGE_SWIPE_UP_FROM_BOTTOM;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_EDGE_SWIPE_UP_ALONG_LEFT;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_EDGE_SWIPE_DOWN_ALONG_LEFT;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_EDGE_SWIPE_UP_ALONG_RIGHT;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_EDGE_SWIPE_DOWN_ALONG_RIGHT;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_EDGE_SWIPE_LEFT_ALONG_TOP;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_EDGE_SWIPE_RIGHT_ALONG_TOP;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_EDGE_SWIPE_LEFT_ALONG_BOTTOM;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_EDGE_SWIPE_RIGHT_ALONG_BOTTOM;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_FAKED_SPLIT_TYPING;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_FAKED_SPLIT_TYPING_AND_HOLD;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_TAP_UP_TOUCH_EXPLORE;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_TOUCH_EXPLORE;

import android.accessibilityservice.AccessibilityGestureEvent;
import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.TouchInteractionController;
import android.content.ComponentCallbacks;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.SharedPreferences.OnSharedPreferenceChangeListener;
import android.content.res.Configuration;
import android.graphics.Point;
import android.graphics.Rect;
import android.graphics.Region;
import android.os.Build;
import android.os.Handler;
import android.os.SystemClock;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.util.Log;
import android.util.SparseBooleanArray;
import android.view.Display;
import android.view.MotionEvent;
import android.view.ViewConfiguration;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.accessibility.AccessibilityWindowInfo;
import androidx.annotation.MainThread;
import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.annotation.VisibleForTesting;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import androidx.core.view.accessibility.AccessibilityWindowInfoCompat;
import io.github.aaron_gh.sandfly.screenreader.PrimesController.TimerAction;
import io.github.aaron_gh.sandfly.screenreader.clipboard.ClipboardHistoryOverlay;
import io.github.aaron_gh.sandfly.screenreader.screengrid.ScreenGrid;
import io.github.aaron_gh.sandfly.screenreader.contextmenu.ListMenuManager;
import io.github.aaron_gh.sandfly.screenreader.contextmenu.radial.RadialMenuController;
import io.github.aaron_gh.sandfly.screenreader.flags.FeatureFlagReader;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.FocusFeedbackMapper;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.FocusProcessorForTapAndTouchExploration;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.record.FocusActionInfo;
import io.github.aaron_gh.sandfly.screenreader.gesture.AndroidGestureNavigation;
import io.github.aaron_gh.sandfly.screenreader.gesture.CornerTapTracker;
import io.github.aaron_gh.sandfly.screenreader.gesture.CornerTapTracker.Corner;
import io.github.aaron_gh.sandfly.screenreader.gesture.CornerTapTracker.Kind;
import io.github.aaron_gh.sandfly.screenreader.gesture.EdgeMenus;
import io.github.aaron_gh.sandfly.screenreader.gesture.EdgeSwipeTracker;
import io.github.aaron_gh.sandfly.screenreader.gesture.EdgeSwipeTracker.Edge;
import io.github.aaron_gh.sandfly.screenreader.gesture.EdgeSwipeTracker.MenuEdge;
import io.github.aaron_gh.sandfly.screenreader.gesture.AppGestures;
import io.github.aaron_gh.sandfly.screenreader.gesture.DoubleTapAfterSwipe;
import io.github.aaron_gh.sandfly.screenreader.gesture.GboardPopupNotes;
import io.github.aaron_gh.sandfly.screenreader.gesture.GestureController;
import io.github.aaron_gh.sandfly.screenreader.gesture.NearbyItemLookup;
import io.github.aaron_gh.sandfly.screenreader.gesture.SingleTapZone;
import io.github.aaron_gh.sandfly.screenreader.web.BrowseBuffer;
import io.github.aaron_gh.sandfly.screenreader.web.BrowseBuffers;
import io.github.aaron_gh.sandfly.screenreader.gesture.SwipeReportDelay;
import io.github.aaron_gh.sandfly.screenreader.gesture.GestureLog;
import io.github.aaron_gh.sandfly.screenreader.gesture.HeldTouchExplores;
import io.github.aaron_gh.sandfly.screenreader.gesture.HoldGestureTracker;
import io.github.aaron_gh.sandfly.screenreader.gesture.GestureProfiles;
import io.github.aaron_gh.sandfly.screenreader.gesture.GestureShortcutMapping;
import io.github.aaron_gh.sandfly.screenreader.gesture.HoverlessWindows;
import io.github.aaron_gh.sandfly.screenreader.macros.PassThroughTouch;
import io.github.aaron_gh.sandfly.screenreader.gesture.KeyboardExploration;
import io.github.aaron_gh.sandfly.screenreader.gesture.KeyboardHover;
import io.github.aaron_gh.sandfly.screenreader.gesture.LateTouchTimers;
import io.github.aaron_gh.sandfly.screenreader.gesture.PinchTracker;
import io.github.aaron_gh.sandfly.screenreader.gesture.QuickTasks;
import io.github.aaron_gh.sandfly.screenreader.gesture.SwipeHoldOnLift;
import io.github.aaron_gh.sandfly.screenreader.gesture.SwipesBeforeLift;
import io.github.aaron_gh.sandfly.screenreader.gesture.SyntheticTouches;
import io.github.aaron_gh.sandfly.screenreader.gesture.TapToMoveFocus;
import io.github.aaron_gh.sandfly.screenreader.touchlock.TouchLock;
import io.github.aaron_gh.sandfly.screenreader.trainer.GestureTrainerHooks;
import io.github.aaron_gh.sandfly.screenreader.gesture.TapToTypeTracker;
import io.github.aaron_gh.sandfly.screenreader.gesture.TwoFingerRotationTracker;
import io.github.aaron_gh.sandfly.screenreader.gesture.TwoFingerScrubTracker;
import io.github.aaron_gh.sandfly.screenreader.gesture.DoubleTapAndHold;
import io.github.aaron_gh.sandfly.screenreader.gesture.FourFingerTapHalf;
import io.github.aaron_gh.sandfly.screenreader.gesture.TopAndBottomTap;
import io.github.aaron_gh.sandfly.screenreader.gesture.TwoStrokeSwipes;
import io.github.aaron_gh.sandfly.screenreader.preference.PreferencesActivityUtils;
import io.github.aaron_gh.sandfly.screenreader.report.ReportNotes;
import io.github.aaron_gh.sandfly.screenreader.sandflyai.ProHooks;
import io.github.aaron_gh.sandfly.screenreader.scripting.Scripts;
import io.github.aaron_gh.sandfly.screenreader.tutorial.TutorialHooks;
import io.github.aaron_gh.sandfly.utils.input.ScrollEventInterpreter;
import io.github.aaron_gh.sandfly.utils.AccessibilityEventUtils;
import io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoUtils;
import io.github.aaron_gh.sandfly.utils.AccessibilityServiceCompatUtils;
import io.github.aaron_gh.sandfly.utils.AccessibilityWindowInfoUtils;
import io.github.aaron_gh.sandfly.utils.FormFactorUtils;
import io.github.aaron_gh.sandfly.utils.Performance;
import io.github.aaron_gh.sandfly.utils.Performance.EventId;
import io.github.aaron_gh.sandfly.utils.Role;
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils;
import io.github.aaron_gh.sandfly.utils.gestures.GestureConfiguration;
import io.github.aaron_gh.sandfly.utils.gestures.HoldGestureIds;
import io.github.aaron_gh.sandfly.utils.gestures.GestureManifold;
import io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GestureConfigProvider;
import io.github.aaron_gh.sandfly.utils.gestures.GestureMatcher.AnalyticsEventLogger;
import io.github.aaron_gh.sandfly.utils.gestures.GestureUtils;
import io.github.aaron_gh.sandfly.utils.output.FeedbackController;
import io.github.aaron_gh.sandfly.utils.output.FeedbackItem;
import io.github.aaron_gh.sandfly.utils.output.SpeechController;
import io.github.aaron_gh.sandfly.utils.output.SpeechController.SpeakOptions;
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils;
import com.google.common.collect.EvictingQueue;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;
import java.util.Locale;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * This class receives motion events from the framework for the purposes of figuring out whether an
 * interaction is a gesture, touch exploration, or passthrough . If the gesture detector clasifies
 * an interaction as a gesture this class will relay that back to the service. If an interaction
 * qualifies as touch exploration or a passthrough this class will relay that to the framework.
 *
 * <p>All of this runs on the service's main thread: the controller calls this class there as each
 * motion event and state change comes in, and the gesture matchers and the touch exploration delay
 * count their timeouts there too. Android passes motion events to the service through its main
 * thread anyway, so another thread would not get them sooner, and a timeout counted there could run
 * out before an event that came in earlier but was still waiting for the busy main thread.
 */
@RequiresApi(Build.VERSION_CODES.TIRAMISU)
public class TouchInteractionMonitor
    implements TouchInteractionController.Callback,
        GestureManifold.Listener,
        ComponentCallbacks,
        UserInterface.UserInputEventListener {
  /** How far, in pixels, a finger exploring Gboard moves before the node under it is found again. */
  private static final int KEYBOARD_EXPLORE_STEP_PX = 6;
  // How often the characters of Gboard's popup are fetched while it has none, since they can come
  // after the event of the popup opening.
  private static final int MAX_GBOARD_POPUP_FETCHES = 5;

  private static final String LOG_TAG = "TouchInteractionMonitor";
  private static final String DEBUG_GESTURE_TAG = "SandFlyGesture";

  /** Touches in a row that end in touch exploration before the touch explorer is set up again. */
  @VisibleForTesting static final int ENDS_WITHOUT_CLEAR_TO_RESET = 2;
  private static final float MAX_DRAGGING_ANGLE_COS = 0.525321989f; // cos(pi/4)
  // The height of the top and bottom edges for  edge-swipes.
  // For now this is only used to allow three-finger edge-swipes from the bottom.
  private static final float EDGE_SWIPE_HEIGHT_CM = 0.25f;
  // How close to an edge a one-finger edge gesture must start, about the height of the gesture
  // navigation bar, until the Edge width setting is read.
  private static final float EDGE_GESTURE_ZONE_CM = 0.5f;
  // How far the held finger of a hold gesture moves after a gesture before touch exploration moves
  // the focus again.
  private static final float HOLD_RESUME_EXPLORE_CM = 1.0f;
  // How close to an edge of the screen a finger lifts for lifting it, such as by sliding it off the
  // screen, to activate nothing with Lift to activate or lift to type.
  private static final float LIFT_CANCEL_ZONE_CM = 0.15f;
  // The length of each stroke of a two-finger scrub.
  private static final float SCRUB_STROKE_CM = 1f;
  // How far the fingers of a pinch or spread move toward or away from their middle, on average.
  private static final float PINCH_CHANGE_CM = 0.5f;

  // Queue size to hold the most recent change requests of controller state.
  private static final int MAX_CHANGE_REQUEST_SIZE = 5;

  /** Whether a touch is passed to the app, such as the hold of a double-tap and hold. */
  private static volatile boolean touchPassedToApp;

  /**
   * Whether a touch that SandFly handles itself, exploring or recognizing a gesture, is in progress,
   * and the {@link SystemClock#uptimeMillis} time at which it started.
   */
  private static volatile boolean ownTouchInProgress;

  private static volatile long ownTouchStartUptimeMs;

  /** Time after a swipe's start limit for its last motion event to arrive. */
  private static final int SWIPE_START_MARGIN_MS = 10;

  private static final ImmutableSet<Integer> TOUCH_EXPLORE_GATE =
      ImmutableSet.of(
          GESTURE_DOUBLE_TAP,
          GESTURE_DOUBLE_TAP_AND_HOLD,
          GESTURE_SWIPE_RIGHT,
          GESTURE_SWIPE_LEFT,
          GESTURE_SWIPE_UP,
          GESTURE_SWIPE_DOWN,
          GESTURE_SWIPE_LEFT_AND_RIGHT,
          GESTURE_SWIPE_LEFT_AND_UP,
          GESTURE_SWIPE_LEFT_AND_DOWN,
          GESTURE_SWIPE_RIGHT_AND_UP,
          GESTURE_SWIPE_RIGHT_AND_DOWN,
          GESTURE_SWIPE_RIGHT_AND_LEFT,
          GESTURE_SWIPE_DOWN_AND_UP,
          GESTURE_SWIPE_DOWN_AND_LEFT,
          GESTURE_SWIPE_DOWN_AND_RIGHT,
          GESTURE_SWIPE_UP_AND_DOWN,
          GESTURE_SWIPE_UP_AND_LEFT,
          GESTURE_SWIPE_UP_AND_RIGHT);

  // Whether a one-finger swipe runs before the finger lifts when no back-and-forth or angle gesture
  // that starts in its direction has an action, as with Recognize swipes before lifting.
  private final boolean swipesBeforeLiftSupported = SwipesBeforeLift.isSupported();

  private boolean stateInActive = true;
  private int state;
  private int previousState;
  private final TouchInteractionController controller;
  private Context context;
  private final Display display;
  private final ReceivedPointerTracker receivedPointerTracker;
  private int draggingPointerId = INVALID_POINTER_ID;
  private final SandFlyService service;
  private final Handler mainHandler;
  // A one-finger swipe waiting for the second swipe of a two-stroke swipe.
  private final TwoStrokeSwipes twoStrokeSwipes;
  private final GestureManifold gestureDetector;
  private boolean gestureStarted = false;
  // Whether a gesture other than a two-finger swipe started. A two-finger swipe starts as soon as
  // one finger moves, which must not stop a rotation, which starts later.
  private boolean nonSwipeGestureStarted = false;
  private boolean oneFingerSwipeStarted = false;
  private boolean oneFingerSwipeInterrupted = false;

  // Whether each gesture runs a command, as gesture matching found during the current interaction,
  // and the app whose gestures applied then. Cleared as each interaction starts.
  private final SparseBooleanArray assignedThisInteraction = new SparseBooleanArray();
  // Whether each swipe and hold looked up in this interaction runs after the finger lifts.
  private final SparseBooleanArray holdOnLiftThisInteraction = new SparseBooleanArray();
  private @Nullable String gestureAppThisInteraction;
  // Whether a gesture was performed while fingers were still down, such as a double tap and hold,
  // so that the rest of the touch follows the circle menu instead of being a gesture. The offset
  // keeps the followed point from jumping when one of the fingers lifts.
  private boolean followingHeldTouch = false;
  // Whether moving the rest of the touch followed by followingHeldTouch starts touch exploration;
  // see HeldTouchExplores.
  private boolean heldTouchExplores = true;
  private float heldTouchOffsetX;
  private float heldTouchOffsetY;

  // Whether a finger is on the screen, from the raw touch, for any thread. Unlike the touch
  // interaction, it ends as soon as the last finger lifts, not after gesture detection gives up.
  private static volatile boolean fingerDown = false;

  /** Returns whether a finger is on the screen, as far as gesture detection has seen. */
  public static boolean isFingerDown() {
    return fingerDown;
  }
  // A gesture was dispatched before the controller cleared the interaction. The rest of that
  // gesture's events cancel the gesture matchers, so a new first finger down in the same
  // interaction must clear them again.
  private boolean clearGestureDetectorOnNextDown = false;
  // Recognizes two fingers turning around each other. A recognized rotation owns the whole touch.
  private final TwoFingerRotationTracker rotationTracker;
  // Recognizes one finger sliding in from the top or bottom edge. A recognized slide owns the
  // whole touch.
  private final EdgeSwipeTracker edgeSwipeTracker;
  // Whether slides along the left, right, top and bottom edges scroll the app.
  private boolean leftEdgeScrolls;
  private boolean rightEdgeScrolls;
  private boolean topEdgeScrolls;
  private boolean bottomEdgeScrolls;
  // The menus of the edges, none for an edge that is no menu, and those the current touch landed on.
  private final EnumMap<MenuEdge, EdgeMenus.Menu> edgeMenus = new EnumMap<>(MenuEdge.class);
  private final EnumMap<MenuEdge, EdgeMenus.Menu> touchEdgeMenus = new EnumMap<>(MenuEdge.class);
  // The submenus opened from the edge menus, shown in place of the edges' own menus.
  private final EdgeMenus.OpenSubmenus openEdgeSubmenus = new EdgeMenus.OpenSubmenus();
  // Whether the current touch has not ended an edge menu slide. A touch that ends without one closes
  // the open submenus.
  private boolean touchWithoutEdgeMenu;
  private final float pixelsPerCm;
  // Why the current two-finger touch last waited before going to the app, for the gesture log.
  @Nullable private String twoFingerWait;
  // The screen size when the current touch started, for the edge gestures.
  private final Point screenSize = new Point();
  // Where the first four fingers of the latest touch that reached gesture detection went down, kept
  // after they lift, for Double-tap with 2 fingers, top and bottom, and the four-finger taps on half
  // of the screen.
  private final float[] latestTouchDownX = new float[4];
  private final float[] latestTouchDownY = new float[4];
  private int latestTouchFingers;
  // Whether touch exploration was requested while an edge swipe could still start, and waits for
  // the edge swipe to be rejected.
  private boolean touchExplorationHeldForEdgeSwipe;
  // Ends the wait for an edge swipe when the finger stops moving.
  private final Runnable edgeSwipeStallCheck = this::checkEdgeSwipeStall;
  // Puts the timers of a touch that Android passed on late after the rest of its events.
  private final LateTouchTimers lateTouchTimers = new LateTouchTimers();
  // Taps in the corners of the screen, when a corner gesture has an action.
  private final CornerTapTracker cornerTapTracker;
  // One finger held while other fingers tap or swipe.
  private final HoldGestureTracker holdGestureTracker;
  private final Runnable holdTapTimeout = this::onHoldTapTimeout;
  // Watches have their own edge swipes, so SandFly's edge and corner gestures are off there.
  private final boolean isWatch = FormFactorUtils.isAndroidWear();
  // Whether Use Android navigation gestures is on, which turns edge and corner gestures off.
  private boolean androidGestureNavigationSwitchedOn;
  // The system tap timeout, the default corner tap time limit.
  private final long systemTapTimeoutMs;
  private final Runnable cornerTapTimeout = this::onCornerTapTimeout;
  // Set once corner taps hand their touch back, so that the rest of the interaction's taps are
  // ordinary ones.
  private boolean cornerTapsDeclined;
  // While corner taps report what events of the past made of them, such as when the events they
  // kept go through the other gestures: a gesture then doesn't follow the finger now down.
  private boolean replayingCornerTaps;
  // Counts the edge gesture stages reached, so that a command name looked up for one stage isn't
  // spoken once the finger has moved on or lifted.
  private int edgeSpeechStage;
  // Looks up the command names that edge gestures speak, away from the touch. Its thread ends when
  // idle.
  private final ExecutorService edgeSpeechExecutor =
      new ThreadPoolExecutor(0, 1, 10, TimeUnit.SECONDS, new LinkedBlockingQueue<>());
  // Recognizes the two-finger scrub. A recognized scrub owns the rest of the touch.
  private final TwoFingerScrubTracker scrubTracker;
  // Recognizes pinches and spreads with two to four fingers. A recognized one owns the rest of the
  // touch.
  private final PinchTracker pinchTracker;
  private final TapToTypeTracker tapToTypeTracker;
  // Recognizes a quick one-finger tap anywhere, which Tap to activate may activate at once.
  private final TapToTypeTracker tapToActivateTracker;
  // Whether double tap and double tap and hold will be dispatched to the service or handled in
  // the framework.
  private boolean serviceHandlesDoubleTap = false;
  // The acceptable distance the pointer can move and still count as a tap.
  private final int passthroughTotalSlop;
  // The calculated edge height for the top and bottom edges.
  private final float edgeSwipeHeightPixels;
  // The time we take to determine what the user is doing.
  // We reduce it by 50 ms in order that touch exploration start doesn't arrive in the framework
  // after the finger has been lifted.
  // This happens because of the time overhead of IPCs.
  private final int determineUserIntentTimeout = GestureConfiguration.DOUBLE_TAP_TIMEOUT_MS;
  /**
   * How long after touch down a one-finger swipe can start: the swipe matchers' start limit with the
   * default gesture start time.
   */
  private final int swipeStartWindowMs;
  private int typingFocusUserIntentTimeout;
  private int touchFocusUserIntentTimeout;

  private final RequestTouchExplorationDelayed requestTouchExplorationDelayed;
  // Touches since the last clear state that ended in touch exploration, as when Android's touch
  // explorer keeps fingers that have lifted.
  private int endsWithoutClear = 0;
  // Whether a finger went down, as Android reported to SandFly, since touch interacting began.
  private boolean fingerDownWhileInteracting = false;
  // Whether two-finger swipes go to the app, as Handle two-finger swipes in SandFly sets them.
  private boolean twoFingerPassthroughSetting = false;
  // A list of motion events that should be queued until a pending transition has taken place.
  private final Queue<MotionEvent> queuedMotionEvents = new LinkedList<>();
  // Whether this monitor is waiting for a state transition.
  // Motion events will be queued and sent to listeners after the transition has taken place.
  private boolean stateChangeRequested = false;
  // Whether this touch asked Android for the long press of double-tap and hold, and Android may
  // still leave the delegation it started for it.
  private boolean longPressDelegated = false;

  /** Gestures > Double-tap and hold is Assigned command rather than Long press and drag. */
  private volatile boolean doubleTapAndHoldRunsCommand = false;
  // Tracks Android's interaction, which can contain more than one physical touch.
  private boolean receivedDownInInteraction;
  private boolean continuedTouchWithoutMove;
  // A continued touch may already have read the item, or have tried and found none.
  private enum StationaryTouch {
    NONE,
    READ,
    MISSED
  }

  private StationaryTouch stationaryTouch = StationaryTouch.NONE;
  // This is used to monitor whether all 1-finger gesture detectors have failed(cancelled).
  // If the condition met, we can request touch control for touch explore state transition.
  // Before it happens, if
  // 1. 2 or more fingers were detected.
  // 2. Any (1-finger) gesture's detected.
  // 3. Has done requestTouchExploration.
  // Then the monitor is off.
  private boolean keepMonitorTouchExplore = true;
  // To record any 1-finger gestures are still trying to match.
  private final Set<Integer> touchExploreGate = new HashSet<>(32);
  // To enable the MotionEvent log, issue the following command.
  // adb shell setprop log.tag.MotionEventLog VERBOSE
  // and re-enable TalkBack
  private final boolean logMotionEvent;
  // In general, the 1st MotionEvent#ACTION_DOWN after entering STATE_TOUCH_INTERACTING is the
  // firstDownTime.
  private boolean waitFirstMotionEvent;
  private EventId eventId;
  private final int displayId;
  private final PrimesController primesController;
  private final Queue<CallerInfo> callerInfos;
  private int latestDensityDpi;
  private final AnalyticsEventLogger logger;
  private boolean isLiftToType;
  // Whether the touch went down on the keyboard with the Tap to type typing method, which types
  // without focusing keys, so the typing focus delay applies whatever has focus.
  private boolean downOnKeyboard;
  // Whether this touch went down on the keyboard with the typing method without gestures on the
  // keyboard: touch exploration starts as the finger goes down, and only split taps are gestures.
  private boolean keyboardTouchWithoutGestures;
  // The root of Gboard's window, if the touch went down on Gboard with a typing method other than
  // Double-tap to type, so it is kept from touch exploration and explored here; see
  // KeyboardExploration. It is fetched once for the touch, since fetching it waits for Gboard.
  private @Nullable AccessibilityNodeInfoCompat gboardRoot;
  // Whether this touch is being explored here instead of by touch exploration.
  private boolean exploringKeyboard;

  // Whether this touch explores a window with a web page itself, from its motion events, instead
  // of by touch exploration's hover events: the page's buffer, the window and its root, and what
  // the finger touched last, if anything yet, with its bounds off the page.
  private boolean exploringWeb;
  private @Nullable BrowseBuffer webBuffer;
  private int webWindowId = -1;
  private @Nullable AccessibilityNodeInfoCompat webWindowRoot;
  private boolean webTouchedYet;
  private @Nullable AccessibilityNodeInfoCompat lastWebNode;
  private final Rect lastWebNodeBounds = new Rect();
  // Whether a second finger typed the explored key during this touch on the keyboard.
  private boolean splitTappedKeyboard;
  // The popup that Gboard opened during this touch, such as its popup of alternative characters.
  private @Nullable AccessibilityNodeInfoCompat gboardPopup;
  // The characters of gboardPopup, fetched once, since fetching them waits for Gboard.
  private List<AccessibilityNodeInfoCompat> gboardPopupKeys = ImmutableList.of();
  private int gboardPopupFetches;
  private float lastFingerX;
  private float lastFingerY;
  // Where the latest touch is or ended, for a circle menu that its gesture opens: the middle of its
  // fingers, the last time it had as many fingers down as it had at most.
  private float gestureTouchX = Float.NaN;
  private float gestureTouchY = Float.NaN;
  private int gestureTouchFingers;
  // Whether the finger was last within LIFT_CANCEL_ZONE_CM of an edge of the screen.
  private boolean fingerAtScreenEdge;
  private float lastExploredX;
  private float lastExploredY;
  // When the finger of the touch went down, for the Debug log of keys explored on Gboard.
  private long touchDownTimeMs;
  // The windows of the display, from top to bottom, for touches, and when they were read; see
  // windows().
  private @Nullable List<AccessibilityWindowInfo> windows;
  private long windowsReadTimeMs;
  // An input method window whose touches Android's touch exploration explores, so that its root
  // isn't fetched on each finger down, or NO_WINDOW_ID.
  private int imeWindowExploredByAndroid = NO_WINDOW_ID;
  // When the last finger of the touch lifted, from its event, in SystemClock.uptimeMillis() time.
  private long liftTimeMs;
  // Whether touch exploration was requested after the last finger lifted, and Android has not
  // changed the touch state since.
  private boolean liftedExplorationRequested;

  // Single-tap to activate: whether it is on, how far around the focused item a tap counts, and
  // whether a tap counts only within the time between taps after the touch before it.
  private boolean singleTapActivation;
  private float singleTapDistancePx;
  private boolean singleTapWithinTapTime;

  // With Single-tap to activate, whether taps wait for a double tap after a swipe or a command.
  private final DoubleTapAfterSwipe doubleTapAfterSwipe = new DoubleTapAfterSwipe();

  // Where the focused item is on the screen, or null if not known, as after a scroll.
  @Nullable private Rect focusedBounds;

  // The focused item, to tell it from another item under a touch near it.
  @Nullable private AccessibilityNodeInfoCompat focusedNode;

  private final NearbyItemLookup nearbyItemLookup = new NearbyItemLookup();

  // What the focused item said when the user focused it, to tell when the app has put another item
  // in its place; null to take what it says at the next touch, as after a single tap ran the
  // command, which can change it.
  @Nullable private List<Object> focusedFingerprint;

  // When the last touch interaction ended, in SystemClock.uptimeMillis() time.
  private long lastInteractionEndTime = Long.MIN_VALUE / 2;

  // Whether this touch went down where lifting it as a tap runs the double-tap command.
  private boolean singleTapCandidate;

  // Whether this touch went down in the single-tap zone of the focused item where the lookup found
  // another item, so that it is explored rather than taken as a tap on the focused item.
  private boolean touchOnOtherItem;

  // Counts focus events of items other than the focused one, to tell whether touch exploration of a
  // touch moved the focus.
  private int focusChanges;

  // The last touch on another item that touch exploration explored: when it went down, when its
  // exploration started, in SystemClock.uptimeMillis() time, and the focus changes up to then. If
  // the focus didn't move after, touch exploration there kept the focused item, and the item the
  // lookup found is not one that touch exploration focuses.
  private long otherItemTouchDownTime = Long.MIN_VALUE / 2;
  private long otherItemTouchExploredAt = Long.MIN_VALUE / 2;
  private int otherItemTouchFocusChanges;

  // With Tap to move focus on: whether this touch may still lift as a tap that moves focus, and
  // whether it lifted as one, which then moves focus where it would be explored.
  private boolean tapMoveCandidate;
  private boolean tapMoveLifted;

  // When a single tap last ran the double-tap command, in SystemClock.uptimeMillis() time. A tap
  // within the time between taps after it is the second tap of a habitual double tap, and does
  // nothing, so that the command doesn't run twice.
  private long lastSingleTapTime = Long.MIN_VALUE / 2;

  // Whether the double tap being completed is a single tap's, which goes through even though
  // Single-tap to activate drops double taps.
  private boolean completingSingleTap;

  // Runs the double-tap-and-hold command for a finger held still in the single-tap zone for
  // Android's long-press time.
  private final Runnable singleTapHold = this::onSingleTapHold;

  // With a Focus delay of 0.1 seconds or longer, a tap in the single-tap zone waits the time between
  // one-finger taps for a second tap: whether one is waiting, and what runs the double-tap command
  // when none comes.
  private boolean singleTapWaiting;
  private final Runnable singleTapWaitEnd = this::onSingleTapWaitEnd;

  // Whether this touch went down while a tap in the single-tap zone waited, so that it can make a
  // double tap, a double tap and hold or more taps with it.
  private boolean touchAfterWaitingSingleTap;

  // Where the first finger of this touch went down.
  private float touchDownX;
  private float touchDownY;

  private final float tapSlopPx;
  private final float doubleTapSlopPx;
  private @Nullable AccessibilityNodeInfoCompat lastExploredNode;
  // The bounds of lastExploredNode, within which the finger moves without lookups, if it has no
  // children and the keyboard hasn't changed since it was found.
  private final Rect lastExploredBounds = new Rect();
  private boolean skipLookupsInLastExploredBounds;
  private final SharedPreferences sharedPreferences;
  // Whether the touch in progress is one SandFly sent, which goes to the app as it is.
  private boolean passingSyntheticTouch;
  // Whether the touch in progress went down while touch was locked, and so does nothing.
  private boolean ignoringLockedTouch;
  @VisibleForTesting final TouchExplorationModeFailureReporter touchExplorationModeFailureReporter;
  private final boolean typingFocusTimeout;
  private final boolean touchFocusTimeout;
  private int typingMethod;
  TouchInteractionIdlePerformer idlePerformer;
  // To keep the TouchExplore state change request;
  // 1. Whether a change request is pending: waitToChange
  // 2. The requested state is either on or off: queuedState
  boolean queuedState;
  boolean waitToChange;

  /**
   * Interface for {@link TouchInteractionMonitor} to notify a listener when the {@link
   * TouchInteractionController} is idle, allowing for state changes that should only occur at that
   * time.
   */
  public interface TouchInteractionIdlePerformer {
    /**
     * Enables or disables touch exploration.
     *
     * <p>This method is called when the {@link TouchInteractionController} is in the {@link
     * TouchInteractionController#STATE_CLEAR} state.
     *
     * @param state {@code true} to enable touch exploration, {@code false} to disable.
     */
    void provisionTouchExploreFeature(boolean state);
  }

  @Override
  public void onConfigurationChanged(@NonNull Configuration newConfig) {
    if (newConfig.densityDpi != latestDensityDpi) {
      // The display context should be recreated after display density changed. While the original
      // component callback is registered by the old context, it's more safer to register the
      // component callback by the new display context.
      context.unregisterComponentCallbacks(this);
      context = service.createDisplayContext(display);
      context.registerComponentCallbacks(this);
      latestDensityDpi = newConfig.densityDpi;
      gestureDetector.onConfigurationChanged(context);
    }
    // The names of the edge menus' commands may be in another language now.
    readEdgeMenus(sharedPreferences);
  }

  @Override
  public void onLowMemory() {}

  public void onHoverEntered() {
    touchExplorationModeFailureReporter.onHoverEntered();
  }

  @Override
  public void newItemFocused(
      AccessibilityNodeInfo nodeInfo, Interpretation.AccessibilityFocused axFocused) {
    noteFocusForSingleTap(nodeInfo, axFocused);
    // Browse mode goes on from the item focused now, on the page or off it.
    @Nullable AccessibilityNodeInfoCompat focusedNow =
        nodeInfo == null ? null : AccessibilityNodeInfoCompat.wrap(nodeInfo);
    if (focusedNow == null) {
      // The page removed the focused node before its focus event came: the event doesn't say
      // where focus is, so browse mode keeps its place.
      LogUtils.d(LOG_TAG, "Focus event without its node, browse mode stays");
    } else if (focusedNow.equals(BrowseBuffers.getFocusedItem())) {
      // The focus event of browse mode's own item keeps its place, also when the page has drawn the
      // item again since, so that its node is on no page any more.
      BrowseBuffers.isLateFocusEvent(focusedNow);
    } else if (!BrowseBuffers.isWeb(focusedNow)) {
      BrowseBuffers.noteFocused(null);
    } else if (BrowseBuffers.isLateFocusEvent(focusedNow)) {
      // The event of a move before the last one, which the page reported late.
      LogUtils.d(LOG_TAG, "Late focus event, browse mode stays: %s", focusedNow);
    } else if (!BrowseBuffers.isPageItselfOverItem(focusedNow)) {
      // The page itself takes focus when an item on it is clicked, such as a paragraph: browse
      // mode goes on from that item.
      BrowseBuffers.noteFocused(focusedNow);
    }
    FocusActionInfo info = axFocused == null ? null : axFocused.focusActionInfo();
    doubleTapAfterSwipe.onFocused(
        info == null ? FocusActionInfo.UNKNOWN : info.sourceAction,
        nodeInfo,
        SystemClock.uptimeMillis());
    if (nodeInfo == null || !FeatureFlagReader.typingFocusTimeout(context)) {
      setSupportLiftToType(/* isLiftToType= */ false);
      return;
    }
    setSupportLiftToType(supportsLiftToType(AccessibilityNodeInfoCompat.wrap(nodeInfo)));
  }

  private boolean supportsLiftToType(AccessibilityNodeInfoCompat accessibilityNodeInfoCompat) {
    if (!AccessibilityWindowInfoUtils.isImeWindow(
        AccessibilityNodeInfoUtils.getWindow(accessibilityNodeInfoCompat))) {
      return false;
    }

    return FocusProcessorForTapAndTouchExploration.liftsToType(
        typingMethod, accessibilityNodeInfoCompat);
  }
  private static class CallerInfo {
    final int state;
    final String caller;
    final long thread;

    CallerInfo(int state, String caller, long thread) {
      this.state = state;
      this.caller = caller;
      this.thread = thread;
    }

    @Override
    public String toString() {
      return "state:" + state + ", caller:" + caller + ", thread:" + thread;
    }
  }

  public TouchInteractionMonitor(
      Display display,
      SharedPreferences prefs,
      TouchInteractionController controller,
      SandFlyService service,
      PrimesController primesController,
      TouchExplorationModeFailureReporter touchExplorationModeFailureReporter,
      TouchInteractionIdlePerformer idlePerformer,
      AnalyticsEventLogger logger) {
    context = service.createDisplayContext(display);
    latestDensityDpi = context.getResources().getConfiguration().densityDpi;
    this.display = display;
    context.registerComponentCallbacks(this);
    this.controller = controller;
    receivedPointerTracker = new ReceivedPointerTracker();
    this.service = service;
    this.primesController = primesController;
    this.idlePerformer = idlePerformer;
    this.logger = logger;
    displayId = context.getDisplay().getDisplayId();
    mainHandler = new Handler(context.getMainLooper());
    twoStrokeSwipes =
        new TwoStrokeSwipes(mainHandler, this::isGestureAssignedForMatching, this::postGesture);
    this.touchExplorationModeFailureReporter = touchExplorationModeFailureReporter;
    gestureDetector =
        new GestureManifold(
            context,
            this,
            new GestureConfigProvider() {
              @Override
              public float getDoubleTapSlopMultiplier() {
                return FeatureFlagReader.gestureDoubleTapSlopMultiplier(service);
              }

              @Override
              public boolean getSpeedUpTouchExploreState() {
                return FeatureFlagReader.speedUpTouchExploreState(service);
              }

              @Override
              public boolean invalidSwipeGestureEarlyDetection() {
                return FeatureFlagReader.invalidSwipeGestureEarlyDetection(service);
              }

              @Override
              public boolean useMultipleGestureSet() {
                return FeatureFlagReader.useMultipleGestureSet(service);
              }

              @Override
              public boolean enableSplitTapAndHold() {
                return FeatureFlagReader.enableSplitTapAndHold(service);
              }

              @Override
              public boolean isGestureAssigned(int gestureId) {
                return isGestureAssignedForMatching(gestureId);
              }

              @Override
              public boolean swipeHoldRunsOnLift(int holdGestureId) {
                return isSwipeHoldOnLift(holdGestureId);
              }

              @Override
              public boolean holdsSwipeUntilLift() {
                return edgeSwipeTracker.isPossible();
              }

              @Override
              public boolean swipesBeforeLiftWhenNothingFollows() {
                // Practice gestures says the back-and-forth or angle gesture performed.
                return swipesBeforeLiftSupported
                    && !GestureController.trainingTakesTwoDirectionSwipes()
                    && !GestureTrainerHooks.isWaitingForAttempts();
              }

              @Override
              public boolean tapsRunWhenNothingFollows() {
                // Practice gestures and the tutorial's practice lesson say every gesture
                // performed, assigned or not.
                return !GestureController.trainingTakesGestures()
                    && !TutorialHooks.takesAllGestures()
                    && !GestureTrainerHooks.isWaitingForAttempts();
              }
            },
            logger,
            displayId,
            ImmutableList.copyOf(
                context.getResources().getStringArray(R.array.service_detected_gesture_list)));
    int touchSlop =
        ViewConfiguration.get(context).getScaledTouchSlop()
            * context.getResources().getInteger(R.integer.config_slop_default_multiplier);
    tapSlopPx = touchSlop;
    doubleTapSlopPx =
        ViewConfiguration.get(context).getScaledDoubleTapSlop()
            * FeatureFlagReader.gestureDoubleTapSlopMultiplier(service);
    int passthroughSlopMultiplier =
        context.getResources().getInteger(R.integer.config_passthrough_slop_multiplier);
    passthroughTotalSlop = passthroughSlopMultiplier * touchSlop;
    rotationTracker =
        new TwoFingerRotationTracker(passthroughTotalSlop, touchSlop, this::onRotationStep);
    DisplayMetrics displayMetrics = context.getResources().getDisplayMetrics();
    pixelsPerCm = displayMetrics.ydpi / GestureUtils.CM_PER_INCH;
    edgeSwipeTracker =
        new EdgeSwipeTracker(
            pixelsPerCm * EDGE_GESTURE_ZONE_CM,
            new float[2],
            touchSlop,
            this::edgeStages,
            this::edgeScrolls,
            edgeSwipeListener,
            this::edgeMenuItemCount,
            this::edgeMenuSlidesIn,
            this::edgeMenuTopHalfItems);
    systemTapTimeoutMs =
        ViewConfiguration.getTapTimeout()
            + context
                .getResources()
                .getInteger(
                    io.github.aaron_gh.sandfly.utils.R.integer.config_tap_timeout_delta);
    cornerTapTracker =
        new CornerTapTracker(
            pixelsPerCm * EDGE_GESTURE_ZONE_CM,
            ViewConfiguration.get(context).getScaledTouchSlop(),
            ViewConfiguration.get(context).getScaledDoubleTapSlop()
                * FeatureFlagReader.gestureDoubleTapSlopMultiplier(service),
            systemTapTimeoutMs,
            () -> (long) GestureConfiguration.getTapHoldTimeMs(),
            () -> (long) GestureConfiguration.getMultiTapTimeoutMs(),
            this::isCornerGestureAssigned);
    holdGestureTracker =
        new HoldGestureTracker(
            touchSlop,
            pixelsPerCm * HoldGestureTracker.SWIPE_MIN_CM,
            pixelsPerCm * HOLD_RESUME_EXPLORE_CM,
            this::maxTapMs,
            () -> (long) GestureConfiguration.getMultiFingerTapTimeoutMs(),
            this::isGestureAssignedForMatching,
            new HoldGestureTracker.Listener() {
              @Override
              public void onGesture(int gestureId) {
                onHoldGesture(gestureId);
              }

              @Override
              public void onSplitTap() {
                onHoldSplitTap();
              }

              @Override
              public void onFocusHeld(boolean held) {
                service.setHoldGestureFocus(held);
              }
            });
    readEdgeClickDistances(prefs);
    readCornerSettings(prefs);
    readSingleTapSettings(prefs);
    readEdgeScrolls(prefs);
    readEdgeMenus(prefs);
    androidGestureNavigationSwitchedOn =
        AndroidGestureNavigation.isSupported() && AndroidGestureNavigation.isSwitchedOn(context);
    // While SandFly takes two-finger swipes, up and down strokes have no other use, so a scrub may
    // go any way. Otherwise they scroll the app.
    scrubTracker =
        new TwoFingerScrubTracker(
            pixelsPerCm * SCRUB_STROKE_CM,
            () -> !gestureDetector.isTwoFingerPassthroughEnabled(),
            this::onScrub);
    pinchTracker =
        new PinchTracker(pixelsPerCm * PINCH_CHANGE_CM, this::isPinchCountInUse, this::onPinch);
    tapToTypeTracker = new TapToTypeTracker(touchSlop);
    tapToActivateTracker = new TapToTypeTracker(touchSlop);
    sharedPreferences = prefs;
    typingFocusTimeout = FeatureFlagReader.typingFocusTimeout(service);
    touchFocusTimeout = FeatureFlagReader.touchFocusTimeout(service);

    typingFocusUserIntentTimeout =
        SharedPreferencesUtils.getIntFromStringPref(
                prefs,
                context.getResources(),
                R.string.pref_typing_focus_time_out_key,
                R.string.pref_touch_explore_time_out_default)
            - 50;
    LogUtils.v(LOG_TAG, "IME Touch explore time out value:%d", typingFocusUserIntentTimeout);
    touchFocusUserIntentTimeout =
        appliedTouchFocusDelay(
            SharedPreferencesUtils.getIntFromStringPref(
                prefs,
                context.getResources(),
                R.string.pref_touch_focus_time_out_key,
                R.string.pref_touch_focus_time_out_default));

    LogUtils.v(LOG_TAG, "Non IME Touch focus time out value:%d", touchFocusUserIntentTimeout);
    updateMultiTapTimeout(prefs);
    doubleTapAndHoldRunsCommand = DoubleTapAndHold.runsCommand(prefs, context.getResources());
    requestTouchExplorationDelayed = new RequestTouchExplorationDelayed(determineUserIntentTimeout);
    swipeStartWindowMs =
        (int)
                (context
                        .getResources()
                        .getInteger(
                            io.github.aaron_gh.sandfly.utils.R.integer
                                .config_max_time_to_start_swipe_ms_per_cm)
                    * context
                        .getResources()
                        .getFloat(
                            io.github.aaron_gh.sandfly.utils.R.dimen
                                .config_gesture_confirm_distance_cm))
            + SWIPE_START_MARGIN_MS;
    DisplayMetrics metrics = context.getResources().getDisplayMetrics();
    edgeSwipeHeightPixels = metrics.ydpi / GestureUtils.CM_PER_INCH * EDGE_SWIPE_HEIGHT_CM;

    LogUtils.v(LOG_TAG, "Touch Slop: %s", touchSlop);
    previousState = STATE_CLEAR;
    logMotionEvent = Log.isLoggable("MotionEventLog", Log.VERBOSE);
    if (logMotionEvent) {
      LogUtils.v(LOG_TAG, "MotionEventLog is VERBOSE");
      gestureDetector.enableLogMotionEvent();
    }
    if (typingFocusTimeout || touchFocusTimeout) {
      prefs.registerOnSharedPreferenceChangeListener(sharedPreferenceChangeListener);
    }
    callerInfos = EvictingQueue.create(MAX_CHANGE_REQUEST_SIZE);
    typingMethod =
        SharedPreferencesUtils.getIntFromStringPref(
            prefs,
            context.getResources(),
            R.string.pref_typing_confirmation_key,
            R.string.pref_typing_confirmation_default);
    clear();
  }

  /**
   * When requesting to change the Touch Explore feature flag, we must coordinate with the state of
   * TouchInteractionController.
   *
   * @param enabled the requested state of Touch Explore status.
   */
  public void requestA11yTouchExploreState(boolean enabled) {
    // After the last finger lifts, Android keeps the interaction open for about 300 ms in case
    // another tap follows. Waiting for it to end left touch exploration on over the braille
    // keyboard that a double tap had just opened, so its first touches were gestures.
    if (enabled || state == STATE_CLEAR || (state == STATE_TOUCH_INTERACTING && !fingerDown)) {
      waitToChange = false;
      idlePerformer.provisionTouchExploreFeature(enabled);
    } else {
      waitToChange = true;
      queuedState = enabled;
    }
  }

  public void stop() {
    stateInActive = false;
    twoStrokeSwipes.cancel();
    HoverlessWindows.clearStart();
    // Nothing that is waiting runs a gesture or speaks after the service stops.
    clearCornerTaps();
    holdGestureTracker.clear();
    mainHandler.removeCallbacks(holdTapTimeout);
    mainHandler.removeCallbacks(edgeSwipeStallCheck);
    cancelSingleTapWait();
    edgeSpeechStage++;
    context.unregisterComponentCallbacks(this);
    if (typingFocusTimeout || touchFocusTimeout) {
      sharedPreferences.unregisterOnSharedPreferenceChangeListener(sharedPreferenceChangeListener);
    }
  }

  private void updateMultiTapTimeout(SharedPreferences prefs) {
    GestureConfiguration.setMultiTapTimeoutMs(
        SharedPreferencesUtils.getIntFromStringPref(
            prefs,
            context.getResources(),
            R.string.pref_multi_tap_timeout_key,
            R.string.pref_multi_tap_timeout_default));
    GestureConfiguration.setSwipeHoldTimeMs(
        SharedPreferencesUtils.getIntFromStringPref(
            prefs,
            context.getResources(),
            R.string.pref_swipe_hold_time_key,
            R.string.pref_swipe_hold_time_default));
    GestureConfiguration.setTapHoldTimeMs(
        SharedPreferencesUtils.getIntFromStringPref(
            prefs,
            context.getResources(),
            R.string.pref_tap_hold_time_key,
            R.string.pref_tap_hold_time_default));
    GestureConfiguration.setOneFingerTapTimeMs(
        SharedPreferencesUtils.getIntFromStringPref(
            prefs,
            context.getResources(),
            R.string.pref_one_finger_tap_time_key,
            R.string.pref_one_finger_tap_time_default));
    GestureConfiguration.setSwipeStartTimeMs(
        SharedPreferencesUtils.getIntFromStringPref(
            prefs,
            context.getResources(),
            R.string.pref_swipe_start_time_key,
            R.string.pref_swipe_start_time_default));
    GestureConfiguration.setSwipesBeforeLift(SwipesBeforeLift.isOn(context));
    twoStrokeSwipes.setTimeMs(
        SharedPreferencesUtils.getIntFromStringPref(
            prefs,
            context.getResources(),
            R.string.pref_two_stroke_swipe_time_key,
            R.string.pref_two_stroke_swipe_time_default));
  }

  /** Reads how far edge gestures slide in to their first click, and on to their second. */
  private void readEdgeClickDistances(SharedPreferences prefs) {
    int first =
        SharedPreferencesUtils.getIntFromStringPref(
            prefs,
            context.getResources(),
            R.string.pref_edge_first_click_mm_key,
            R.string.pref_edge_first_click_mm_default);
    int second =
        SharedPreferencesUtils.getIntFromStringPref(
            prefs,
            context.getResources(),
            R.string.pref_edge_second_click_mm_key,
            R.string.pref_edge_second_click_mm_default);
    edgeSwipeTracker.setStageDistances(
        pixelsPerCm * Math.max(first, 1) / 10f, pixelsPerCm * Math.max(second, 1) / 10f);
    int zone =
        SharedPreferencesUtils.getIntFromStringPref(
            prefs,
            context.getResources(),
            R.string.pref_edge_zone_mm_key,
            R.string.pref_edge_zone_mm_default);
    zone = Math.max(zone, 1);
    edgeSwipeTracker.setEdgeZone(
        pixelsPerCm * zone / 10f,
        pixelsPerCm * Math.max(zone, EdgeSwipeTracker.MIN_FOLLOWING_ZONE_MM) / 10f);
    holdGestureTracker.setEdgeZonePx(
        pixelsPerCm * Math.max(zone, EdgeSwipeTracker.MIN_FOLLOWING_ZONE_MM) / 10f);
  }

  /**
   * Reads the corner size and tap time limit; 0 is the edge width, at least {@link
   * EdgeSwipeTracker#MIN_FOLLOWING_ZONE_MM}, and the system tap timeout.
   */
  private void readCornerSettings(SharedPreferences prefs) {
    int size =
        SharedPreferencesUtils.getIntFromStringPref(
            prefs,
            context.getResources(),
            R.string.pref_corner_size_mm_key,
            R.string.pref_corner_size_mm_default);
    if (size <= 0) {
      size =
          SharedPreferencesUtils.getIntFromStringPref(
              prefs,
              context.getResources(),
              R.string.pref_edge_zone_mm_key,
              R.string.pref_edge_zone_mm_default);
      size = Math.max(size, EdgeSwipeTracker.MIN_FOLLOWING_ZONE_MM);
    }
    cornerTapTracker.setCornerSize(pixelsPerCm * Math.max(size, 1) / 10f);
    holdGestureTracker.setCornerSizePx(pixelsPerCm * Math.max(size, 1) / 10f);
    int tapTime =
        SharedPreferencesUtils.getIntFromStringPref(
            prefs,
            context.getResources(),
            R.string.pref_corner_tap_time_ms_key,
            R.string.pref_corner_tap_time_ms_default);
    cornerTapTracker.setTapTimeout(tapTime > 0 ? tapTime : systemTapTimeoutMs);
  }

  /** Reads which edges scroll the app when a finger slides along them. */
  private void readEdgeScrolls(SharedPreferences prefs) {
    leftEdgeScrolls = readEdgeScroll(prefs, R.string.pref_edge_scroll_left_key);
    rightEdgeScrolls = readEdgeScroll(prefs, R.string.pref_edge_scroll_right_key);
    topEdgeScrolls = readEdgeScroll(prefs, R.string.pref_edge_scroll_top_key);
    bottomEdgeScrolls = readEdgeScroll(prefs, R.string.pref_edge_scroll_bottom_key);
  }

  private boolean readEdgeScroll(SharedPreferences prefs, int keyId) {
    return SharedPreferencesUtils.getBooleanPref(
        prefs, context.getResources(), keyId, R.bool.pref_edge_scroll_default);
  }

  private boolean isEdgeScrollKey(String key) {
    return context.getString(R.string.pref_edge_scroll_left_key).equals(key)
        || context.getString(R.string.pref_edge_scroll_right_key).equals(key)
        || context.getString(R.string.pref_edge_scroll_top_key).equals(key)
        || context.getString(R.string.pref_edge_scroll_bottom_key).equals(key);
  }

  /** Reads the menus along the left and right edges, and closes the submenus opened from them. */
  private void readEdgeMenus(SharedPreferences prefs) {
    String unassigned = context.getString(R.string.shortcut_value_unassigned);
    for (MenuEdge edge : MenuEdge.values()) {
      edgeMenus.put(edge, EdgeMenus.read(prefs, edge, unassigned));
    }
    openEdgeSubmenus.clear();
  }

  /** Closes the open edge submenus when the touch that just ended was no edge menu slide. */
  private void closeEdgeSubmenusAfterOtherTouch() {
    if (touchWithoutEdgeMenu && !openEdgeSubmenus.isEmpty()) {
      if (GestureLog.getEnabled()) {
        Log.d(DEBUG_GESTURE_TAG, "Edge submenus closed by another touch");
      }
      openEdgeSubmenus.clear();
    }
    touchWithoutEdgeMenu = false;
  }

  /** Returns the own menu of {@code edge}, without submenus opened on it. */
  private EdgeMenus.Menu ownEdgeMenu(MenuEdge edge) {
    EdgeMenus.Menu menu = edgeMenus.get(edge);
    return menu != null ? menu : EdgeMenus.Menu.NONE;
  }

  /** Returns the menu of {@code edge} that the current touch goes through. */
  private EdgeMenus.Menu touchEdgeMenu(MenuEdge edge) {
    EdgeMenus.Menu menu = touchEdgeMenus.get(edge);
    return menu != null ? menu : EdgeMenus.Menu.NONE;
  }

  /**
   * Returns how many items the menu of {@code edge} has for the touch that just landed there: none
   * when it lands on the keyboard, so that typing on the keys at the edge works as usual.
   */
  private int edgeMenuItemCount(MenuEdge edge) {
    EdgeMenus.Menu menu = openEdgeSubmenus.menu(edge, ownEdgeMenu(edge));
    if (menu.getSize() == 0) {
      List<String> practiceItems = GestureTrainerHooks.practiceMenuItems(edge);
      if (practiceItems != null) {
        menu = EdgeMenus.Menu.sample(practiceItems);
      }
    }
    if (edgeGesturesOff() || menu.getSize() == 0) {
      touchEdgeMenus.remove(edge);
      return 0;
    }
    if (isOnKeyboard(lastFingerX, lastFingerY)) {
      touchEdgeMenus.remove(edge);
      noteEdgeMenu(edge, "not used, the touch is on the keyboard's window");
      return 0;
    }
    noteEdgeMenu(edge, "touched");
    touchEdgeMenus.put(edge, menu);
    return menu.getSize();
  }

  /** Notes what a touch did with an edge menu for problem reports, after the touch is handled. */
  private void noteEdgeMenu(MenuEdge edge, String what) {
    mainHandler.post(() -> ReportNotes.edgeMenu.add("Edge menu " + edge.name() + ": " + what));
  }

  /**
   * Returns whether the menu that {@link #edgeMenuItemCount} has just given for the touch goes in
   * from the edge instead of along it. The trainer's sample menu goes along it.
   */
  private boolean edgeMenuSlidesIn(MenuEdge edge) {
    return touchEdgeMenu(edge).getHorizontal();
  }

  /**
   * Returns how many items of the menu that {@link #edgeMenuItemCount} has just given for the touch
   * are in the edge's top half, or {@link EdgeSwipeTracker#NOT_SPLIT}. A submenu opened on the edge
   * takes the whole edge.
   */
  private int edgeMenuTopHalfItems(MenuEdge edge) {
    return touchEdgeMenu(edge).getTopHalfItems();
  }

  /**
   * Returns whether edge and corner gestures are off: on a watch, and while the gesture navigation
   * areas pass through to Android.
   */
  private boolean edgeGesturesOff() {
    return isWatch || androidGestureNavigationSwitchedOn;
  }

  /** Returns whether a slide along an edge, such as {@code ALONG_LEFT_UP}, scrolls the app. */
  private boolean edgeScrolls(Edge slide) {
    if (edgeGesturesOff()) {
      return false;
    }
    return switch (slide) {
      case ALONG_LEFT_UP, ALONG_LEFT_DOWN -> leftEdgeScrolls;
      case ALONG_RIGHT_UP, ALONG_RIGHT_DOWN -> rightEdgeScrolls;
      case ALONG_TOP_LEFT, ALONG_TOP_RIGHT -> topEdgeScrolls;
      case ALONG_BOTTOM_LEFT, ALONG_BOTTOM_RIGHT -> bottomEdgeScrolls;
      default -> false;
    };
  }

  private final OnSharedPreferenceChangeListener sharedPreferenceChangeListener =
      (prefs, key) -> {
        if (context.getString(R.string.pref_edge_first_click_mm_key).equals(key)
            || context.getString(R.string.pref_edge_second_click_mm_key).equals(key)
            || context.getString(R.string.pref_edge_zone_mm_key).equals(key)) {
          readEdgeClickDistances(prefs);
          readCornerSettings(prefs);
        } else if (context.getString(R.string.pref_corner_size_mm_key).equals(key)
            || context.getString(R.string.pref_corner_tap_time_ms_key).equals(key)) {
          readCornerSettings(prefs);
        } else if (context.getString(R.string.pref_single_tap_key).equals(key)
            || context.getString(R.string.pref_single_tap_distance_key).equals(key)
            || context.getString(R.string.pref_single_tap_within_tap_time_key).equals(key)
            || context.getString(R.string.pref_double_tap_after_swipe_key).equals(key)
            || context.getString(R.string.pref_double_tap_after_swipe_time_key).equals(key)) {
          readSingleTapSettings(prefs);
        } else if (isEdgeScrollKey(key)) {
          readEdgeScrolls(prefs);
        } else if (EdgeMenus.isKey(key)) {
          readEdgeMenus(prefs);
        } else if (context.getString(R.string.pref_android_gesture_navigation_key).equals(key)) {
          androidGestureNavigationSwitchedOn =
              AndroidGestureNavigation.isSupported()
                  && AndroidGestureNavigation.isSwitchedOn(context);
        } else if (context.getString(R.string.pref_typing_focus_time_out_key).equals(key)) {
          typingFocusUserIntentTimeout =
              SharedPreferencesUtils.getIntFromStringPref(
                      prefs,
                      context.getResources(),
                      R.string.pref_typing_focus_time_out_key,
                      R.string.pref_touch_explore_time_out_default)
                  - 50;
        } else if (context.getString(R.string.pref_touch_focus_time_out_key).equals(key)) {
          touchFocusUserIntentTimeout =
              appliedTouchFocusDelay(
                  SharedPreferencesUtils.getIntFromStringPref(
                      prefs,
                      context.getResources(),
                      R.string.pref_touch_focus_time_out_key,
                      R.string.pref_touch_focus_time_out_default));
        } else if (context.getString(R.string.pref_multi_tap_timeout_key).equals(key)
            || context.getString(R.string.pref_swipe_hold_time_key).equals(key)
            || context.getString(R.string.pref_tap_hold_time_key).equals(key)
            || context.getString(R.string.pref_one_finger_tap_time_key).equals(key)
            || context.getString(R.string.pref_swipe_start_time_key).equals(key)
            || context.getString(R.string.pref_swipes_before_lift_key).equals(key)
            || context.getString(R.string.pref_two_stroke_swipe_time_key).equals(key)
            || GestureProfiles.ACTIVE_KEY.equals(key)
            || GestureProfiles.KEY.equals(key)) {
          updateMultiTapTimeout(prefs);
        } else if (context.getString(R.string.pref_double_tap_and_hold_key).equals(key)) {
          doubleTapAndHoldRunsCommand = DoubleTapAndHold.runsCommand(prefs, context.getResources());
        } else if (context.getString(R.string.pref_typing_confirmation_key).equals(key)) {
          typingMethod =
              SharedPreferencesUtils.getIntFromStringPref(
                  prefs,
                  context.getResources(),
                  R.string.pref_typing_confirmation_key,
                  R.string.pref_typing_confirmation_default);
        }
      };

  @MainThread
  @SuppressWarnings("Override")
  /**
   * Called when Android starts a touch interaction on this display, at {@code eventTimeMs} in
   * {@link SystemClock#uptimeMillis()} time, before it passes on the touch's first event.
   */
  public void onTouchInteractionStart(long eventTimeMs) {
    lateTouchTimers.onTouchInteractionStart(eventTimeMs);
  }

  @Override
  public void onMotionEvent(MotionEvent event) {
    int action = event == null ? -1 : event.getActionMasked();
    if (event != null) {
      long heldMs = lateTouchTimers.onMotionEvent(event.getEventTime());
      if (action == ACTION_DOWN && lateTouchTimers.getLate() && GestureLog.getEnabled()) {
        Log.d(
            DEBUG_GESTURE_TAG,
            "Touch passed on late: interaction started " + heldMs + " ms after the down");
      }
    }
    if (action == ACTION_DOWN || action == ACTION_POINTER_DOWN) {
      fingerDownWhileInteracting = true;
    }
    trackGestureTouch(event);
    if (action == ACTION_DOWN) {
      applyTwoFingerPassthrough();
      twoStrokeSwipes.onTouchDown();
      // A touch whose end was not seen counts as ended without an edge menu.
      closeEdgeSubmenusAfterOtherTouch();
      touchWithoutEdgeMenu = true;
    } else if (action == ACTION_POINTER_DOWN) {
      // A gesture with more fingers is no second swipe.
      twoStrokeSwipes.flush();
    }
    handleMotionEvent(event);
    if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
      twoStrokeSwipes.onTouchUp();
      closeEdgeSubmenusAfterOtherTouch();
    }
  }

  private void handleMotionEvent(MotionEvent event) {
    if (event != null) {
      int action = event.getActionMasked();
      if (event.getPointerCount() > 1) {
        ScrollEventInterpreter.clearNavigationAt(event.getEventTime());
      }
      if (action == ACTION_DOWN) {
        fingerDown = true;
      } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
        fingerDown = false;
        liftTimeMs = event.getEventTime();
      }
    }
    if (event != null) {
      if (logMotionEvent) {
        LogUtils.v(LOG_TAG, "Received motion event : %s", event.toString());
      }
    } else {
      LogUtils.e(LOG_TAG, "Event is null.");
      return;
    }
    if (event.getActionMasked() == ACTION_DOWN) {
      noteTouchAfterWaitingSingleTap();
      touchDownTimeMs = event.getDownTime();
      touchDownX = event.getX(0);
      touchDownY = event.getY(0);
      firstMoveMs = -1;
      touchOnOtherItem = false;
    } else if (event.getActionMasked() == ACTION_MOVE
        && firstMoveMs < 0
        && (event.getX(0) != touchDownX || event.getY(0) != touchDownY)) {
      firstMoveMs = event.getEventTime() - event.getDownTime();
    }
    if (event.getActionMasked() == ACTION_DOWN || event.getActionMasked() == ACTION_MOVE) {
      lastFingerX = event.getX(0);
      lastFingerY = event.getY(0);
    }
    if (event.getActionMasked() == ACTION_DOWN && SyntheticTouches.takeIfExpected()) {
      // SandFly's own touch, such as the swipe of pull to refresh: the app gets it as it is.
      passingSyntheticTouch = true;
      requestDelegating("syntheticTouch");
      return;
    }
    if (passingSyntheticTouch) {
      return;
    }
    // While touch is locked, a touch does nothing and nothing reaches the app. A gesture SandFly
    // sends itself, such as a script's, is expected and handed on above.
    if (event.getActionMasked() == ACTION_DOWN) {
      ignoringLockedTouch = false;
      if (TouchLock.isLocked()) {
        ignoringLockedTouch = true;
        TouchLock.onLockedTouch();
      }
    }
    if (ignoringLockedTouch) {
      int action = event.getActionMasked();
      if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
        ignoringLockedTouch = false;
      }
      return;
    }
    // After the touch lock: a locked touch is no try of the gesture trainer either.
    GestureTrainerHooks.onTouch(event);
    runDueCornerTapTimeout(event);
    trackFingerAtScreenEdge(event);
    if (exploringKeyboard) {
      exploreKeyboard(event);
      return;
    }
    if (exploringWeb) {
      exploreWeb(event);
      return;
    }
    if (followingHeldTouch) {
      followHeldTouch(event);
      return;
    }
    if (event.getActionMasked() == ACTION_POINTER_DOWN) {
      keepMonitorTouchExplore = false;
    }
    if (stateChangeRequested) {
      queuedMotionEvents.add(event);
      return;
    }
    if (holdGestureTracker.isActive()) {
      followHoldGestures(event);
      return;
    }
    if (event.getActionMasked() == ACTION_POINTER_DOWN && mayStartHoldGestures(event)) {
      startHoldGestures(event);
      return;
    }
    receivedPointerTracker.onMotionEvent(event);
    int action = event.getActionMasked();
    if (action == ACTION_MOVE && continuedTouchWithoutMove) {
      continuedTouchWithoutMove = false;
      if (stationaryTouch != StationaryTouch.NONE && event.getPointerCount() == 1) {
        stationaryTouch = StationaryTouch.NONE;
        requestTouchExploration("firstMoveOfContinuedTouch");
        return;
      }
    } else if (action == MotionEvent.ACTION_UP && stationaryTouch == StationaryTouch.MISSED) {
      // The finger never moved. Keep the native fallback, without turning a hold into a tap.
      stationaryTouch = StationaryTouch.NONE;
      continuedTouchWithoutMove = false;
      requestAndroidTouchExploration("liftOfContinuedTouch", /* tap= */ false);
      return;
    } else if (action == ACTION_POINTER_DOWN) {
      continuedTouchWithoutMove = false;
      stationaryTouch = StationaryTouch.NONE;
      if (event.getPointerCount() == 2 && oneFingerSwipeStarted && !nonSwipeGestureStarted) {
        // The swipe matchers cancel on a second finger. Let the two-finger movement be classified.
        oneFingerSwipeInterrupted = true;
        gestureStarted = false;
      }
    } else if (action == MotionEvent.ACTION_CANCEL && continuedTouchWithoutMove) {
      continuedTouchWithoutMove = false;
      stationaryTouch = StationaryTouch.NONE;
      keepMonitorTouchExplore = false;
      requestTouchExplorationDelayed.cancel();
    }
    if (action == ACTION_DOWN) {
      continuedTouchWithoutMove = state == STATE_TOUCH_INTERACTING && receivedDownInInteraction;
      if (state == STATE_TOUCH_INTERACTING) {
        receivedDownInInteraction = true;
      }
      stationaryTouch = StationaryTouch.NONE;
      if (oneFingerSwipeInterrupted && !nonSwipeGestureStarted) {
        // Android can group separate touches. Only the interrupted swipe belongs to the old touch.
        gestureDetector.clearOneFingerSwipes();
        gestureStarted = false;
      }
      oneFingerSwipeStarted = false;
      oneFingerSwipeInterrupted = false;
      boolean withoutGestures =
          typingMethod == FocusProcessorForTapAndTouchExploration.KEYBOARD_WITHOUT_GESTURES;
      boolean onKeyboard = false;
      if (typingMethod == FocusProcessorForTapAndTouchExploration.TAP_TO_TYPE || withoutGestures) {
        onKeyboard = isOnKeyboard(event.getX(), event.getY());
      }
      downOnKeyboard =
          typingMethod == FocusProcessorForTapAndTouchExploration.TAP_TO_TYPE && onKeyboard;
      keyboardTouchWithoutGestures =
          withoutGestures && onKeyboard && state == STATE_TOUCH_INTERACTING;
      long rootStartMs = SystemClock.uptimeMillis();
      gboardRoot =
          typingMethod != FocusProcessorForTapAndTouchExploration.DOUBLE_TAP
              ? gboardRootAt(event.getX(), event.getY())
              : null;
      if (gboardRoot != null) {
        LogUtils.d(
            LOG_TAG,
            "Gboard's window fetched in %d ms, %d ms after the finger went down",
            SystemClock.uptimeMillis() - rootStartMs,
            rootStartMs - touchDownTimeMs);
      }
      HoverlessWindows.clearStart();
    }
    if (keyboardTouchWithoutGestures) {
      handleKeyboardTouchWithoutGestures(event);
      return;
    }
    if (handleEdgeSwipe(event)) {
      return;
    }
    if (handleCornerTap(event)) {
      return;
    }
    handleAfterCornerTaps(event);
  }

  /** Handles an event that neither an edge swipe nor corner taps keep. */
  private void handleAfterCornerTaps(MotionEvent event) {
    trackTapToMove(event);
    if (handleScrub(event)) {
      return;
    }
    if (handlePinch(event)) {
      return;
    }
    if (handleRotation(event)) {
      return;
    }
    if (handleTapToType(event)) {
      return;
    }
    if (handleTapToActivate(event)) {
      return;
    }
    if (handleSingleTap(event)) {
      return;
    }
    if (shouldPerformGestureDetection()) {
      if (waitFirstMotionEvent && event.getActionMasked() == ACTION_POINTER_DOWN) {
        // The split-typing gesture expect no action-down when re-entering the touch exploration
        // state. This must be placed before the dispatching the event to gesture detectors.
        eventId = Performance.getInstance().onGestureEventReceived(displayId, event);
        waitFirstMotionEvent = false;
      }
      if (clearGestureDetectorOnNextDown && event.getActionMasked() == ACTION_DOWN) {
        if (GestureLog.getEnabled()) {
          Log.d(DEBUG_GESTURE_TAG, "New touch after a dispatched gesture, clearing matchers");
        }
        clearGestureDetectorOnNextDown = false;
        gestureDetector.clear();
        eventId = Performance.getInstance().onGestureEventReceived(displayId, event);
      }
      trackLatestTouchDown(event);
      gestureDetector.onMotionEvent(eventId, event);
    }
    if (!gestureStarted) {
      switch (state) {
        case STATE_TOUCH_INTERACTING -> handleMotionEventStateTouchInteracting(event);
        case STATE_DRAGGING -> handleMotionEventStateDragging(event);
        default -> {}
      }
    }
  }

  public void handleMotionEventStateTouchInteracting(MotionEvent event) {
    switch (event.getActionMasked()) {
      case ACTION_DOWN -> {
        if (waitFirstMotionEvent) {
          eventId = Performance.getInstance().onGestureEventReceived(displayId, event);
          waitFirstMotionEvent = false;
        }
        if (requestTouchExplorationDelayed.isPending()) {
          // The touch explore delay timer should be restart each time received Action-down event.
          // For multi-tap gestures, system will detect the ACTION_DOWN events multiple times. If
          // their is already a pending runnable and starting a new one, the older one will be
          // executed earlier than we expected.
          requestTouchExplorationDelayed.cancel();
        }
        requestTouchExplorationDelayed.post(event.getEventTime());
        // A touch after a tap that waits for a second tap goes to the gesture matchers with it.
        boolean inSingleTapZone =
            !touchAfterWaitingSingleTap
                && isInSingleTapZone(event.getEventTime(), event.getX(0), event.getY(0));
        singleTapCandidate = inSingleTapZone && !isOtherItemAt(event.getX(0), event.getY(0));
        touchOnOtherItem = inSingleTapZone && !singleTapCandidate;
        tapMoveCandidate = !singleTapCandidate && isTapMoveCandidate(event);
        if (singleTapCandidate) {
          // A tap here runs the double-tap command, and a finger held still the double-tap-and-hold
          // command: it is explored only once it moves or lifts as neither.
          int longPressMs = ViewConfiguration.getLongPressTimeout();
          requestTouchExplorationDelayed.extendTo(longPressMs + LONG_TAP_EXPLORE_MARGIN_MS);
          mainHandler.removeCallbacks(singleTapHold);
          mainHandler.postAtTime(
              singleTapHold, lateTouchTimers.runTime(event.getDownTime() + longPressMs));
        } else if (tapMoveCandidate) {
          // A tap moves focus instead of being explored: a finger held still is explored only once
          // it can no longer lift as a tap.
          requestTouchExplorationDelayed.extendTo((int) maxTapMs() + LONG_TAP_EXPLORE_MARGIN_MS);
        } else if (doubleTapAfterSwipe.waits(event.getEventTime())
            && !isLiftToType
            && !downOnKeyboard) {
          // The first tap of a double tap, if it lifts as one, must not be explored before.
          requestTouchExplorationDelayed.extendTo((int) maxTapMs() + LONG_TAP_EXPLORE_MARGIN_MS);
        }
        twoFingerWait = null;
      }
      case ACTION_MOVE -> {
        switch (event.getPointerCount()) {
          case 1:
            // Touch exploration fires on a delay. A delay shorter than the touch slop takes to
            // cross can end before a swipe has moved that far, so any movement past a fraction of
            // it waits for a swipe as the slop does.
            if (requestTouchExplorationDelayed.isPending()
                && touchFocusUserIntentTimeout <= SHORTEST_SLOP_SAFE_FOCUS_DELAY_MS
                && !isLiftToType
                && !downOnKeyboard
                && !singleTapCandidate
                && !tapMoveCandidate) {
              if (Math.hypot(event.getX(0) - touchDownX, event.getY(0) - touchDownY)
                  >= pixelsPerCm * EARLY_SWIPE_MOVE_CM) {
                requestTouchExplorationDelayed.extendTo(
                    GestureConfiguration.scaleSwipeStartThresholdMs(
                            swipeStartWindowMs - SWIPE_START_MARGIN_MS)
                        + SWIPE_START_MARGIN_MS);
              } else if (event.getEventTime() - event.getDownTime()
                      >= Math.max(touchFocusUserIntentTimeout, swipeReportDelay.floorMs())
                  && !doubleTapAfterSwipe.waits(event.getDownTime())) {
                // The delay has passed by this event, which shows the finger still: explored now,
                // rather than by a timer that can run before this event is handled.
                requestTouchExplorationDelayed.cancel();
                requestTouchExploration("shortFocusDelayStill");
              }
            }
            break;
          case 2:
            if (!gestureDetector.isTwoFingerPassthroughEnabled()) {
              // SandFly handles two-finger swipes, so a two-finger touch never goes to the app.
              logTwoFingerWait("two-finger swipes handled");
              return;
            }
            if (gestureDetector.isTwoFingerPassthroughEnabled()) {
              // Each finger must move passthroughTotalSlop (3x touchSlop) before the touch goes
              // to the app. MultiFingerSwipe lets the first fingers of a 3-finger swipe move up to
              // fingerCount x touchSlop (the same touchSlop) before the last finger lands, and
              // only cancels itself once a finger moves that far with too few fingers down; a
              // 3-finger tap (MultiFingerMultiTap) likewise allows 3x touchSlop. Dragging stops
              // gesture detection, so passing the touch on any sooner would turn those gestures
              // into scrolls.
              // A scroll's slower finger can lag well behind, though. So once both fingers have
              // moved the same way (rotationTracker.isScroll()) and the faster one has moved
              // passthroughTotalSlop, by which point the 3-finger swipe has already cancelled
              // itself (the gesture detector saw this event first), the touch is a scroll: pass
              // it on without waiting for the slower finger.
              double maxMoveDelta = 0;
              double minMoveDelta = Double.MAX_VALUE;
              for (int index = 0; index < event.getPointerCount(); ++index) {
                int id = event.getPointerId(index);
                if (!receivedPointerTracker.isReceivedPointerDown(id)) {
                  // Something is wrong with the event stream.
                  LogUtils.e(LOG_TAG, "Invalid pointer id: %d", id);
                  return;
                }
                final float deltaX =
                    receivedPointerTracker.getReceivedPointerDownX(id) - event.getX(index);
                final float deltaY =
                    receivedPointerTracker.getReceivedPointerDownY(id) - event.getY(index);
                final double moveDelta = Math.hypot(deltaX, deltaY);
                maxMoveDelta = Math.max(maxMoveDelta, moveDelta);
                minMoveDelta = Math.min(minMoveDelta, moveDelta);
              }
              boolean scrollPastSwipeSlop =
                  rotationTracker.isScroll() && maxMoveDelta >= passthroughTotalSlop;
              if (minMoveDelta < passthroughTotalSlop && !scrollPastSwipeSlop) {
                logTwoFingerWait(
                    String.format(
                        Locale.ROOT,
                        "slop %d, fingers moved %.0f and %.0f",
                        passthroughTotalSlop,
                        minMoveDelta,
                        maxMoveDelta));
                return;
              }
            }
            if (rotationTracker.isPossibleRotation()) {
              // The fingers are turning around each other. Wait until it is clear whether this is
              // a rotation before scrolling or passing the touch to the app.
              logTwoFingerWait("possible rotation");
              return;
            }
            if (pinchTracker.isPossiblePinch()) {
              // The fingers are moving toward or away from each other. Wait until it is clear
              // whether this is a pinch or spread.
              logTwoFingerWait("possible pinch");
              return;
            }
            if (isDraggingGesture(event)) {
              computeDraggingPointerIdIfNeeded(event);
              if (GestureLog.getEnabled()) {
                Log.d(DEBUG_GESTURE_TAG, "Two fingers: dragging pointer " + draggingPointerId);
              }
              requestDragging(draggingPointerId, "handleMotionEventStateTouchInteracting");
            } else if (scrubTracker.isTracking()) {
              // The fingers of a scrub don't always move the same way, especially where they turn
              // back. Delegating would stop the events that complete it.
              logTwoFingerWait("possible scrub");
              return;
            } else {
              if (GestureLog.getEnabled()) {
                Log.d(DEBUG_GESTURE_TAG, "Two fingers: delegating, not a drag");
              }
              requestDelegating("handleMotionEventStateTouchInteracting-2-points");
            }
            break;
          case 3:
            if (allPointersDownOnBottomEdge(event)) {
              requestDelegating("handleMotionEventStateTouchInteracting-3-points");
            }
            break;
          default:
            break;
        }
      }
      case ACTION_POINTER_DOWN -> requestTouchExplorationDelayed.cancel();
      default -> {}
    }
  }

  /** Logs why a two-finger touch waits before it goes to the app, once for each reason. */
  private void logTwoFingerWait(String reason) {
    if (!GestureLog.getEnabled()) {
      return;
    }
    String kind = reason.startsWith("slop") ? "slop" : reason;
    if (kind.equals(twoFingerWait)) {
      return;
    }
    twoFingerWait = kind;
    Log.d(DEBUG_GESTURE_TAG, "Two fingers wait: " + reason);
  }

  public void handleMotionEventStateDragging(MotionEvent event) {
    switch (event.getActionMasked()) {
      case ACTION_MOVE -> {
        if (draggingPointerId == INVALID_POINTER_ID) {
          break;
        }
        switch (event.getPointerCount()) {
          case 1:
            // do nothing
            break;
          case 2:
            if (isDraggingGesture(event)) {
              // Do nothing. The system will continue the drag on its own.
            } else if (scrubTracker.isTracking()) {
              // A scrub turns back near where the fingers landed, where their movements are too
              // small to look like a drag. Delegating would stop the events that complete it.
            } else {
              // The two pointers are moving either in different directions or
              // no close enough => delegate the gesture to the view hierarchy.
              requestDelegating("handleMotionEventStateDragging-2-points");
            }
            break;
          default:
            if (!gestureDetector.isMultiFingerGesturesEnabled()) {
              requestDelegating("handleMotionEventStateDragging-3-points");
            }
        }
      }
      default -> {}
    }
  }

  /** Returns whether a touch is passed to the app now, such as the hold of a double-tap and hold. */
  public static boolean isTouchPassedToApp() {
    return touchPassedToApp;
  }

  /**
   * Returns whether a touch that SandFly handles itself, not passed to the app, started at or after
   * {@code uptimeMs} and is still in progress.
   */
  public static boolean isOwnTouchSince(long uptimeMs) {
    return ownTouchInProgress && ownTouchStartUptimeMs >= uptimeMs;
  }

  @VisibleForTesting
  public static void setOwnTouchForTesting(boolean inProgress, long startUptimeMs) {
    ownTouchInProgress = inProgress;
    ownTouchStartUptimeMs = startUptimeMs;
  }

  /**
   * Presses down the item with accessibility focus and passes the rest of the touch to the app, as
   * the hold of a double tap and hold does, if a finger is exploring by touch now. A touch on Gboard
   * is explored here without touch exploration and is left as it is. Returns whether the item is
   * held down.
   */
  @MainThread
  public boolean holdFocusedItemDown() {
    if (!fingerDown || state != STATE_TOUCH_EXPLORING || gboardRoot != null || exploringKeyboard) {
      return false;
    }
    LogUtils.d(LOG_TAG, "holdFocusedItemDown");
    ReportNotes.activation.add("Hold keys: Android's long press and drag at the focus");
    // Android can leave this delegation as it does a double tap and hold's.
    longPressDelegated = true;
    controller.performLongClickAndStartDrag();
    return true;
  }

  @MainThread
  @SuppressWarnings("Override")
  @Override
  public void onStateChanged(int state) {
    if (GestureLog.getEnabled()) {
      Log.d(
          DEBUG_GESTURE_TAG,
          TouchInteractionController.stateToString(this.state)
              + " -> "
              + TouchInteractionController.stateToString(state));
    }
    LogUtils.v(
        LOG_TAG,
        "%s -> %s",
        TouchInteractionController.stateToString(this.state),
        TouchInteractionController.stateToString(state));
    touchExplorationModeFailureReporter.onTouchStateChanged(state);
    if (state == STATE_TOUCH_EXPLORING && touchOnOtherItem) {
      touchOnOtherItem = false;
      otherItemTouchDownTime = touchDownTimeMs;
      otherItemTouchExploredAt = SystemClock.uptimeMillis();
      otherItemTouchFocusChanges = focusChanges;
    }
    // Android drops a request for touch exploration that reaches it after it ended the touch
    // interaction, as when a busy main thread delayed the request of a tap. The tap's item is then
    // found here.
    boolean liftedExplorationDropped =
        liftedExplorationRequested
            && state == STATE_CLEAR
            && this.state == STATE_TOUCH_INTERACTING;
    liftedExplorationRequested = false;
    checkTouchExplorerKeepsFingers(state);
    if (state == STATE_CLEAR && this.state != STATE_CLEAR) {
      lastInteractionEndTime = SystemClock.uptimeMillis();
      // The interaction has ended, so taps in a corner waiting for the next tap end now, in the
      // state they were made in, rather than at their timeout in CLEAR.
      onCornerTapResult(cornerTapTracker.resolveNow());
      GestureTrainerHooks.onTouchInteractionEnded(
          SystemClock.uptimeMillis(),
          // Touch exploration ends through TOUCH_INTERACTING.
          this.state == STATE_TOUCH_EXPLORING || previousState == STATE_TOUCH_EXPLORING);
    }
    if (state == STATE_DRAGGING || state == STATE_DELEGATING || state == STATE_TOUCH_EXPLORING) {
      ScrollEventInterpreter.clearNavigation();
    }
    touchPassedToApp = state == STATE_DELEGATING;
    if (state == STATE_TOUCH_INTERACTING && this.state == STATE_CLEAR) {
      ownTouchStartUptimeMs = SystemClock.uptimeMillis();
    }
    ownTouchInProgress = state == STATE_TOUCH_INTERACTING || state == STATE_TOUCH_EXPLORING;
    if (this.state == STATE_CLEAR) {
      // Clear on transition to a new interaction. Android ends an interaction the system double-tap
      // timeout after the finger lifts, so with a longer time between one-finger taps the next tap
      // of a double tap can start a new one: the taps waiting for it stay.
      clear(/* keepWaitingTaps= */ state == STATE_TOUCH_INTERACTING);
    }
    if (state == STATE_CLEAR
        && (this.state == STATE_DELEGATING || this.state == STATE_DRAGGING)) {
      // A touch handed to the app ends with its lift sent to the app alone.
      fingerDown = false;
    }
    if (state == STATE_TOUCH_INTERACTING) {
      waitFirstMotionEvent = true;
    } else if (state == STATE_DRAGGING) {
      service.onDragStarted();
    } else if (state == STATE_TOUCH_EXPLORING) {
      // Log isDefaultDisplay/gestureId/onGestureDetectedTime. The targetGestureTimeout is the
      // current time minus lastMotionEventTransmissionLatency
      Performance.getInstance().onGestureRecognized(eventId, GESTURE_TOUCH_EXPLORE);
      waitFirstMotionEvent = true;
    } else if (state == STATE_CLEAR) {
      if (waitToChange) {
        // If there's a pending Touch Explore feature change request, this is the right time to do.
        idlePerformer.provisionTouchExploreFeature(queuedState);
        waitToChange = false;
      }
    }

    if (state != STATE_TOUCH_INTERACTING) {
      continuedTouchWithoutMove = false;
      stationaryTouch = StationaryTouch.NONE;
    }
    if (state == STATE_CLEAR) {
      receivedDownInInteraction = false;
    }
    previousState = this.state;
    this.state = state;
    requestTouchExplorationDelayed.cancel();
    stateChangeRequested = false;
    if (longPressDelegated && state != STATE_DELEGATING) {
      longPressDelegated = false;
      if (state == STATE_TOUCH_INTERACTING && previousState == STATE_DELEGATING) {
        delegateLongPressAgain();
      }
    }
    if (shouldReceiveQueuedMotionEvents()) {
      while (!stateChangeRequested && !queuedMotionEvents.isEmpty()) {
        // When the onMotionEvent involve the request of gesture controller's state change, we stop
        // popping the event from the queue. Otherwise, it may cause infinite loop of onMotionEvent
        // callback.
        onMotionEvent(queuedMotionEvents.poll());
      }
    } else {
      queuedMotionEvents.clear();
    }
    if (liftedExplorationDropped) {
      LogUtils.d(LOG_TAG, "Touch exploration of the lifted touch came after the interaction ended");
      touchExplorationModeFailureReporter.clear();
      service.onTapExplorationDropped(displayId, lastFingerX, lastFingerY);
    }
  }

  /**
   * Hands the rest of a double-tap-and-hold touch, or of a key held down with Hold keys, back to the
   * app after Android left the delegation it started for the long press.
   *
   * <p>When the long press starts from touch exploration, Android sends the end of touch
   * exploration after it has started delegating, and that end moves its touch state to touch
   * interacting while the finger still holds the long press. The finger's moves and lift then reach
   * SandFly instead of the app, the long press's injected pointer stays down, and Android's input
   * dispatcher drops the hover events of touch exploration until another injected touch replaces
   * it. Delegating again sends the rest of the touch, with the lift, to the app. The pointer is
   * already down there, so Android doesn't send it down again.
   */
  private void delegateLongPressAgain() {
    if (!fingerDown) {
      ReportNotes.activation.add("Long press: Android left the delegation after the lift");
      return;
    }
    ReportNotes.activation.add(
        "Long press: Android left the delegation during the hold, delegating again");
    requestDelegating("longPressDelegationLeft");
  }

  /**
   * Notices when Android's touch explorer keeps fingers that have lifted, which it does after a
   * touch cancelled without its knowledge, and has it set up again.
   *
   * <p>Such a touch explorer ends each touch by going from touch exploration to touch interacting
   * and back to touch exploration, never to the clear state, without SandFly asking for touch
   * exploration. Android ends a touch only once its last finger lifts, so a finger is down at that
   * moment only if the next touch began before the end of the last one, as in fast typing. Android
   * then reports that touch's finger down to SandFly, while a stuck touch explorer reports none, as
   * it takes the finger straight into touch exploration. It happening without a finger down for
   * {@link #ENDS_WITHOUT_CLEAR_TO_RESET} touches in a row means the touch explorer is stuck.
   */
  private void checkTouchExplorerKeepsFingers(int newState) {
    if (newState == STATE_CLEAR) {
      endsWithoutClear = 0;
      return;
    }
    if (newState == STATE_TOUCH_INTERACTING) {
      fingerDownWhileInteracting = false;
      return;
    }
    if (newState != STATE_TOUCH_EXPLORING
        || this.state != STATE_TOUCH_INTERACTING
        || previousState != STATE_TOUCH_EXPLORING
        || stateChangeRequested) {
      return;
    }
    if (fingerDownWhileInteracting) {
      // The next touch began before this one ended: the touch explorer reported its finger.
      endsWithoutClear = 0;
      return;
    }
    endsWithoutClear++;
    if (endsWithoutClear >= ENDS_WITHOUT_CLEAR_TO_RESET) {
      endsWithoutClear = 0;
      service.resetTouchExplorer("touches end in touch exploration");
    }
  }

  private void setSupportLiftToType(boolean isLiftToType) {
    LogUtils.d(LOG_TAG, "setSupportLiftToType/focused on Lift-to-type node:%B", isLiftToType);
    this.isLiftToType = isLiftToType;
  }

  private void clear() {
    clear(/* keepWaitingTaps= */ false);
  }

  /**
   * Clears the state of the touch. With {@code keepWaitingTaps}, one-finger tap gestures waiting
   * for a further tap stay.
   */
  private void clear(boolean keepWaitingTaps) {
    assignedThisInteraction.clear();
    holdOnLiftThisInteraction.clear();
    gestureAppThisInteraction = null;
    passingSyntheticTouch = false;
    gestureStarted = false;
    nonSwipeGestureStarted = false;
    oneFingerSwipeStarted = false;
    oneFingerSwipeInterrupted = false;
    clearGestureDetectorOnNextDown = false;
    rotationTracker.clear();
    edgeSwipeTracker.clear();
    stopHoldingTouchExplorationForEdgeSwipe();
    clearCornerTaps();
    cornerTapsDeclined = false;
    holdGestureTracker.clear();
    mainHandler.removeCallbacks(holdTapTimeout);
    scrubTracker.clear();
    pinchTracker.clear();
    tapToTypeTracker.clear();
    tapToActivateTracker.clear();
    downOnKeyboard = false;
    gboardRoot = null;
    if (exploringKeyboard) {
      KeyboardHover.exit();
    }
    exploringKeyboard = false;
    endWebExploration();
    gboardPopup = null;
    gboardPopupKeys = ImmutableList.of();
    gboardPopupFetches = 0;
    lastExploredNode = null;
    skipLookupsInLastExploredBounds = false;
    stateChangeRequested = false;
    liftedExplorationRequested = false;
    longPressDelegated = false;
    continuedTouchWithoutMove = false;
    stationaryTouch = StationaryTouch.NONE;
    if (keepWaitingTaps) {
      gestureDetector.clearExceptWaitingTaps();
    } else {
      gestureDetector.clear();
    }
    receivedPointerTracker.clear();
    requestTouchExplorationDelayed.cancel();
    queuedMotionEvents.clear();
    touchExploreGate.addAll(TOUCH_EXPLORE_GATE);
    keepMonitorTouchExplore = true;
    waitFirstMotionEvent = false;
    if (eventId != null) {
      Performance.getInstance().onGestureDetectionStopped(eventId);
      eventId = null;
    }
  }

  private boolean allPointersDownOnBottomEdge(MotionEvent event) {
    final long screenHeight = context.getResources().getDisplayMetrics().heightPixels;
    for (int i = 0; i < event.getPointerCount(); ++i) {
      final int pointerId = event.getPointerId(i);
      final float pointerDownY = receivedPointerTracker.getReceivedPointerDownY(pointerId);
      if (pointerDownY < (screenHeight - edgeSwipeHeightPixels)) {
        return false;
      }
    }
    return true;
  }

  /**
   * Computes {@link #draggingPointerId} if it is invalid. The pointer will be the finger closet to
   * an edge of the screen.
   */
  private void computeDraggingPointerIdIfNeeded(MotionEvent event) {
    if (draggingPointerId != INVALID_POINTER_ID) {
      // If we have a valid pointer ID, we should be good
      final int pointerIndex = event.findPointerIndex(draggingPointerId);
      if (event.findPointerIndex(pointerIndex) >= 0) {
        return;
      }
    }
    LogUtils.v(LOG_TAG, "computeDraggingPointerIdIfNeeded/MotionEvent:%s", event);
    // Use the pointer that is closest to its closest edge.
    final float firstPtrX = event.getX(0);
    final float firstPtrY = event.getY(0);
    final int firstPtrId = event.getPointerId(0);
    final float secondPtrX = event.getX(1);
    final float secondPtrY = event.getY(1);
    final int secondPtrId = event.getPointerId(1);
    draggingPointerId =
        (getDistanceToClosestEdge(firstPtrX, firstPtrY)
                < getDistanceToClosestEdge(secondPtrX, secondPtrY))
            ? firstPtrId
            : secondPtrId;
    if (draggingPointerId < 0) {
      LogUtils.e(
          LOG_TAG,
          "computeDraggingPointerIdIfNeeded: incorrect dragging pointer of event:%s",
          event);
    }
  }

  private float getDistanceToClosestEdge(float x, float y) {
    final long width = this.context.getResources().getDisplayMetrics().widthPixels;
    final long height = this.context.getResources().getDisplayMetrics().heightPixels;
    float distance = Float.MAX_VALUE;
    if (x < (width - x)) {
      distance = x;
    } else {
      distance = width - x;
    }
    if (distance > y) {
      distance = y;
    }
    if (distance > (height - y)) {
      distance = (height - y);
    }
    return distance;
  }
  /**
   * Determines whether a two pointer gesture is a dragging one.
   *
   * @param event The event with the pointer data.
   * @return True if the gesture is a dragging one.
   */
  private boolean isDraggingGesture(MotionEvent event) {

    final float firstPtrX = event.getX(0);
    final float firstPtrY = event.getY(0);
    final float secondPtrX = event.getX(1);
    final float secondPtrY = event.getY(1);

    final float firstPtrDownX = receivedPointerTracker.getReceivedPointerDownX(0);
    final float firstPtrDownY = receivedPointerTracker.getReceivedPointerDownY(0);
    final float secondPtrDownX = receivedPointerTracker.getReceivedPointerDownX(1);
    final float secondPtrDownY = receivedPointerTracker.getReceivedPointerDownY(1);

    return GestureUtils.isDraggingGesture(
        firstPtrDownX,
        firstPtrDownY,
        secondPtrDownX,
        secondPtrDownY,
        firstPtrX,
        firstPtrY,
        secondPtrX,
        secondPtrY,
        MAX_DRAGGING_ANGLE_COS);
  }
  /** This class tracks where and when a pointer went down. It does not track its movement. */
  class ReceivedPointerTracker {

    private final PointerDownInfo[] mReceivedPointers;

    // Which pointers are down.
    private int mReceivedPointersDown;

    ReceivedPointerTracker() {
      mReceivedPointers = new PointerDownInfo[controller.getMaxPointerCount()];
      clear();
    }

    /** Clears the internals state. */
    public void clear() {
      mReceivedPointersDown = 0;
      for (int i = 0; i < controller.getMaxPointerCount(); ++i) {
        mReceivedPointers[i] = new PointerDownInfo();
      }
    }

    /**
     * Processes a received {@link MotionEvent} event.
     *
     * @param event The event to process.
     */
    public void onMotionEvent(MotionEvent event) {
      final int action = event.getActionMasked();
      switch (action) {
        case MotionEvent.ACTION_DOWN -> handleReceivedPointerDown(event.getActionIndex(), event);
        case MotionEvent.ACTION_POINTER_DOWN ->
            handleReceivedPointerDown(event.getActionIndex(), event);
        case MotionEvent.ACTION_UP -> handleReceivedPointerUp(event.getActionIndex(), event);
        case MotionEvent.ACTION_POINTER_UP ->
            handleReceivedPointerUp(event.getActionIndex(), event);
        default -> {}
      }
    }

    /**
     * @return The number of received pointers that are down.
     */
    public int getReceivedPointerDownCount() {
      return Integer.bitCount(mReceivedPointersDown);
    }

    /**
     * Whether an received pointer is down.
     *
     * @param pointerId The unique pointer id.
     * @return True if the pointer is down.
     */
    public boolean isReceivedPointerDown(int pointerId) {
      final int pointerFlag = (1 << pointerId);
      return (mReceivedPointersDown & pointerFlag) != 0;
    }

    /**
     * @param pointerId The unique pointer id.
     * @return The X coordinate where the pointer went down.
     */
    public float getReceivedPointerDownX(int pointerId) {
      return mReceivedPointers[pointerId].mX;
    }

    /**
     * @param pointerId The unique pointer id.
     * @return The Y coordinate where the pointer went down.
     */
    public float getReceivedPointerDownY(int pointerId) {
      return mReceivedPointers[pointerId].mY;
    }

    /**
     * @param pointerId The unique pointer id.
     * @return The time when the pointer went down.
     */
    public long getReceivedPointerDownTime(int pointerId) {
      return mReceivedPointers[pointerId].mTime;
    }

    /**
     * Handles a received pointer down event.
     *
     * @param pointerIndex The index of the pointer that has changed.
     * @param event The event to be handled.
     */
    private void handleReceivedPointerDown(int pointerIndex, MotionEvent event) {
      final int pointerId = event.getPointerId(pointerIndex);
      final int pointerFlag = (1 << pointerId);
      mReceivedPointersDown |= pointerFlag;
      mReceivedPointers[pointerId].set(
          event.getX(pointerIndex), event.getY(pointerIndex), event.getEventTime());
    }

    /**
     * Handles a received pointer up event.
     *
     * @param pointerIndex The index of the pointer that has changed.
     * @param event The event to be handled.
     */
    private void handleReceivedPointerUp(int pointerIndex, MotionEvent event) {
      final int pointerId = event.getPointerId(pointerIndex);
      final int pointerFlag = (1 << pointerId);
      mReceivedPointersDown &= ~pointerFlag;
      mReceivedPointers[pointerId].clear();
    }

    @Override
    public String toString() {
      StringBuilder builder = new StringBuilder();
      builder.append("=========================");
      builder.append("\nDown pointers #");
      builder.append(getReceivedPointerDownCount());
      builder.append(" [ ");
      for (int i = 0; i < controller.getMaxPointerCount(); i++) {
        if (isReceivedPointerDown(i)) {
          builder.append(i);
          builder.append(" ");
        }
      }
      builder.append("]");
      builder.append(" ]");
      builder.append("\n=========================");
      return builder.toString();
    }
  }

  /**
   * This class tracks where and when an individual pointer went down. Note that it does not track
   * when it went up.
   */
  static class PointerDownInfo {
    private float mX;
    private float mY;
    private long mTime;

    public void set(float x, float y, long time) {
      mX = x;
      mY = y;
      mTime = time;
    }

    public void clear() {
      mX = 0;
      mY = 0;
      mTime = 0;
    }
  }

  @Override
  public void onGestureCompleted(AccessibilityGestureEvent gestureEvent) {
    if (GestureLog.getEnabled()) {
      Log.d(
          DEBUG_GESTURE_TAG,
          "Gesture "
              + AccessibilityServiceCompatUtils.gestureIdToString(gestureEvent.getGestureId())
              + " in state "
              + TouchInteractionController.stateToString(state)
              + ", previous "
              + TouchInteractionController.stateToString(previousState));
    }
    LogUtils.v(
        LOG_TAG,
        "TalkBack gesture id:%s detected",
        AccessibilityServiceCompatUtils.gestureIdToString(gestureEvent.getGestureId()));
    keepMonitorTouchExplore = false;
    // A gesture, such as a double tap, ends the tap that would move focus.
    tapMoveLifted = false;
    // A waiting tap in the single-tap zone was part of this gesture, or this is its single tap.
    cancelSingleTapWait();
    if (dropsGestures()) {
      // Gestures are expected when controller's state is either interacting or touch exploring.
      LogUtils.w(
          LOG_TAG,
          "Gesture %s dropped in state %s , previous state %s",
          gestureEvent,
          TouchInteractionController.stateToString(state),
          TouchInteractionController.stateToString(previousState));
      return;
    }
    int gestureId = gestureEvent.getGestureId();
    if (gestureId >= GESTURE_SWIPE_UP
        && gestureId <= GESTURE_SWIPE_DOWN_AND_RIGHT
        && firstMoveMs >= 0) {
      swipeReportDelay.record(firstMoveMs);
    }
    if (keyboardTouchWithoutGestures
        && gestureId != GESTURE_FAKED_SPLIT_TYPING
        && gestureId != GESTURE_FAKED_SPLIT_TYPING_AND_HOLD) {
      LogUtils.v(LOG_TAG, "Gesture dropped: no gestures on the keyboard with this typing method");
      return;
    }
    if (gestureId == GESTURE_TOUCH_EXPLORE || gestureId == GESTURE_TAP_UP_TOUCH_EXPLORE) {
      requestTouchExplorationDelayed.cancel();
      requestTouchExploration("onGestureCompleted");
      int savedTimeMs = requestTouchExplorationDelayed.remainingTime();
      if (savedTimeMs > 0) {
        logger.logAnalyticsEvent(
            new GestureManifold.TapToTouchExploreAnalyticsEvent(
                EVENT_TAP_TO_TOUCH_EXPLORE, GESTURE_TOUCH_EXPLORE, savedTimeMs));
      }
      return;
    }
    // Log isDefaultDisplay/gestureId/onGestureDetectedTime. The targetGestureTimeout is the current
    // time minus lastMotionEventTransmissionLatency
    Performance.getInstance().onGestureRecognized(eventId, gestureId);
    if (GestureTrainerHooks.isWaitingForAttempts()
        && (gestureId == AccessibilityService.GESTURE_DOUBLE_TAP
            || gestureId == AccessibilityService.GESTURE_DOUBLE_TAP_AND_HOLD)) {
      // The gesture trainer takes them, instead of a click or a long click on the focus.
      dispatchGestureToMainThreadAndClear(gestureEvent);
    } else if (gestureId == AccessibilityService.GESTURE_DOUBLE_TAP_AND_HOLD
        && DoubleTapAndHold.runsCommand(
            doubleTapAndHoldRunsCommand, ProHooks.doGesturesActElsewhere())) {
      // Gestures > Double-tap and hold is Assigned command, or remote control, where the command
      // runs on the other phone or on the mirrored screen's node, which a long press on this
      // screen would reach neither.
      ReportNotes.activation.add("Double-tap and hold: the gesture's command");
      dispatchGestureToMainThreadAndClear(gestureEvent);
    } else if (gestureId == AccessibilityService.GESTURE_DOUBLE_TAP
        && singleTapActivation()
        && !completingSingleTap
        && !isDoubleTapOnWaitingSingleTap()
        && !isDoubleTapAfterSwipe()
        && !isSecondTapOnFocusedItem()) {
      // With Single-tap to activate, a tap on the focused item runs the double-tap command, and
      // two taps elsewhere are two taps.
      exploreSecondTap();
    } else if (gestureId == AccessibilityService.GESTURE_DOUBLE_TAP
        && touchFocusUserIntentTimeout < SINGLE_TAP_FOCUS_DELAY_MS
        && !singleTapActivation
        && !TapToMoveFocus.isOn()
        && service.shouldUseSandFlyGestureDetection()
        && !isOnKeyboard(touchDownX, touchDownY)
        && !isDoubleTapAfterSwipe()) {
      // With a Focus delay under 0.1 seconds and Single-tap to activate off, taps only focus, so
      // two quick taps are two taps rather than the double-tap command. The keyboard has its own
      // Typing focus delay and typing method.
      exploreSecondTap();
    } else if (gestureId == AccessibilityService.GESTURE_DOUBLE_TAP) {
      if (serviceHandlesDoubleTap) {
        dispatchGestureToMainThreadAndClear(gestureEvent);
      } else {
        controller.performClick();
      }
    } else if (gestureId == AccessibilityService.GESTURE_DOUBLE_TAP_AND_HOLD) {
      // Double-tap and Double-tap-and-hold are in pair which can be (configurable) handled by
      // framework or by service. The Double-tap-and-hold gesture may involve not only the long
      // click but also the dragging gesture.
      // TalkBack cannot handle it till now and pass back to controller for the gesture integrity.
      ReportNotes.activation.add("Double-tap and hold: Android's long press and drag at the focus");
      longPressDelegated = true;
      controller.performLongClickAndStartDrag();
    } else if (gestureId == GESTURE_FAKED_SPLIT_TYPING) {
      dispatchGestureToMainThread(
          new AccessibilityGestureEvent(
              GESTURE_FAKED_SPLIT_TYPING, displayId, new ArrayList<MotionEvent>()));
      // log firstDownTime with display id
      eventId = Performance.getInstance().onGestureEventReceived(displayId, null);
    } else if (gestureId == GESTURE_FAKED_SPLIT_TYPING_AND_HOLD) {
      dispatchGestureToMainThread(
          new AccessibilityGestureEvent(
              GESTURE_FAKED_SPLIT_TYPING_AND_HOLD, displayId, new ArrayList<MotionEvent>()));
      // log firstDownTime with display id
      eventId = Performance.getInstance().onGestureEventReceived(displayId, null);
    } else if (gestureId == AccessibilityService.GESTURE_4_FINGER_SINGLE_TAP) {
      dispatchGestureToMainThreadAndClear(fourFingerTapByHalf(gestureEvent));
    } else if (gestureId == AccessibilityService.GESTURE_2_FINGER_DOUBLE_TAP) {
      dispatchGestureToMainThreadAndClear(twoFingerDoubleTapTopAndBottom(gestureEvent));
    } else {
      dispatchGestureToMainThreadAndClear(gestureEvent);
    }
  }

  /**
   * Whether a gesture completed now is dropped. As the state is controlled in controller, it could
   * be switched to CLEAR by its internal handling. We have to honor the gesture detection in CLEAR
   * state unless the previous state is dragging or delegating.
   *
   * <p>After delegating, gestures are dropped in any state, not only in CLEAR: Android can leave
   * the delegation of a double-tap-and-hold long press for touch interacting while the finger still
   * holds it (see {@link #delegateLongPressAgain}). A new touch starts from CLEAR, which ends this.
   */
  private boolean dropsGestures() {
    return state == STATE_DRAGGING
        || state == STATE_DELEGATING
        || previousState == STATE_DELEGATING
        || (state == STATE_CLEAR && previousState == STATE_DRAGGING);
  }

  /**
   * Whether the double tap whose second finger has just gone down runs the double-tap command as
   * it ends, rather than being taken as two taps, as {@link #onGestureCompleted} decides then. With
   * Single-tap to activate, only a double tap after a swipe is known to run it at this point.
   */
  private boolean doubleTapRunsCommand() {
    if (dropsGestures() || GestureTrainerHooks.isWaitingForAttempts()) {
      return false;
    }
    if (TapToMoveFocus.isOn()) {
      // Taps move focus, and a double tap always runs the double-tap command.
      return true;
    }
    boolean afterSwipe = doubleTapAfterSwipe.firstTapWaits();
    if (singleTapActivation) {
      return afterSwipe || touchAfterWaitingSingleTap;
    }
    return touchFocusUserIntentTimeout >= SINGLE_TAP_FOCUS_DELAY_MS
        || !service.shouldUseSandFlyGestureDetection()
        || isOnKeyboard(touchDownX, touchDownY)
        || afterSwipe;
  }

  /**
   * Stops speech as the second finger of a double tap goes down, with Stop speech when touching
   * the screen off, rather than when the double tap ends. The touch may still go on as a double tap
   * and hold, Android's long press, or a triple tap.
   */
  private void stopSpeechForDoubleTap() {
    if (FocusFeedbackMapper.touchStopsSpeech() || !doubleTapRunsCommand()) {
      return;
    }
    if (gestureAppThisInteraction == null) {
      gestureAppThisInteraction = AppGestures.appForGestures();
    }
    boolean unused =
        AppGestures.withApp(
            gestureAppThisInteraction,
            () -> {
              service.onDoubleTapStarted();
              return true;
            });
  }

  /**
   * Returns a four-finger tap on the top or bottom half of the screen in place of {@code tap} when
   * all four fingers went down in that half and that gesture runs a command, otherwise {@code tap}.
   * In diagnosis mode it stays {@code tap}, which prints the node tree.
   */
  private AccessibilityGestureEvent fourFingerTapByHalf(AccessibilityGestureEvent tap) {
    // The event of the tap is the last finger lifting, which holds only that finger: the places
    // where the four fingers went down decide.
    if (latestTouchFingers != 4
        || PreferencesActivityUtils.isDiagnosisModeOn(sharedPreferences, context.getResources())) {
      return tap;
    }
    int half =
        FourFingerTapHalf.of(
            latestTouchDownY, context.getResources().getDisplayMetrics().heightPixels);
    if (half == AccessibilityService.GESTURE_4_FINGER_SINGLE_TAP) {
      return tap;
    }
    // The gesture trainer practising the four-finger tap takes it wherever it lands.
    if (!isGestureAssigned(half)
        || GestureTrainerHooks.isPractised(AccessibilityService.GESTURE_4_FINGER_SINGLE_TAP)) {
      return tap;
    }
    return new AccessibilityGestureEvent(half, tap.getDisplayId(), tap.getMotionEvents());
  }

  /** Records where the fingers of the touch went down, from its first finger on. */
  private void trackLatestTouchDown(MotionEvent event) {
    int action = event.getActionMasked();
    if (action == ACTION_DOWN) {
      latestTouchFingers = 0;
    }
    if (action == ACTION_DOWN || action == ACTION_POINTER_DOWN) {
      // A fifth finger makes no four-finger tap.
      if (latestTouchFingers < latestTouchDownY.length) {
        latestTouchDownX[latestTouchFingers] = event.getX(event.getActionIndex());
        latestTouchDownY[latestTouchFingers] = event.getY(event.getActionIndex());
      }
      latestTouchFingers++;
    }
  }

  /**
   * Returns a two-finger double tap with one finger in the top third of the screen and the other in
   * the bottom third in place of {@code tap} when that gesture runs a command, otherwise {@code
   * tap}. The fingers of the last tap decide. Top and bottom are those of the device held in its
   * natural orientation: on a phone, the earpiece end and the charging port end, also in landscape.
   */
  private AccessibilityGestureEvent twoFingerDoubleTapTopAndBottom(AccessibilityGestureEvent tap) {
    int gestureId = GestureManifold.GESTURE_2_FINGER_DOUBLE_TAP_TOP_AND_BOTTOM;
    // The gesture trainer practising the two-finger double tap takes it wherever the fingers land.
    if (latestTouchFingers != 2
        || !isGestureAssigned(gestureId)
        || GestureTrainerHooks.isPractised(AccessibilityService.GESTURE_2_FINGER_DOUBLE_TAP)) {
      return tap;
    }
    Point size = new Point();
    display.getRealSize(size);
    int rotation = display.getRotation();
    if (!TopAndBottomTap.isTopAndBottom(
        TopAndBottomTap.alongDevice(latestTouchDownX[0], latestTouchDownY[0], rotation),
        TopAndBottomTap.alongDevice(latestTouchDownX[1], latestTouchDownY[1], rotation),
        TopAndBottomTap.deviceLength(size.x, size.y, rotation))) {
      return tap;
    }
    return new AccessibilityGestureEvent(gestureId, tap.getDisplayId(), tap.getMotionEvents());
  }

  /** Dispatch a gesture event to the main thread of the service. */
  private void dispatchGestureToMainThreadAndClear(AccessibilityGestureEvent gestureEvent) {
    // A gesture recognized from events that corner taps hand back ended in the past, with the
    // finger as those events left it.
    boolean followHeld = fingerDown && !replayingCornerTaps;
    // Before the command runs and clear() forgets the app of this interaction. A swipe that ran
    // before lifting never explores: the finger is still moving from the swipe, and exploring would
    // take focus from where the swipe's command put it.
    boolean explores =
        followHeld
            && !isOneFingerSwipeOfAnyLength(gestureEvent.getGestureId())
            && isHeldTouchExplores(gestureEvent.getGestureId());
    // A one-finger swipe may wait for the second swipe of a two-stroke swipe, which this may be.
    if (!twoStrokeSwipes.offer(gestureEvent)) {
      postGesture(gestureEvent);
    }
    clear();
    clearGestureDetectorOnNextDown = true;
    if (followHeld) {
      followingHeldTouch = true;
      heldTouchExplores = explores;
      heldTouchOffsetX = 0;
      heldTouchOffsetY = 0;
    }
  }

  /**
   * Passes the rest of a touch that performed a gesture before lifting to the circle menu, which
   * the gesture may have opened, so that the user can slide straight to an item. The menu follows
   * the middle of the fingers that are down. Without a circle menu, the touch explores on its first
   * move when {@link HeldTouchExplores} is on and the gesture wasn't a swipe, and otherwise does
   * nothing.
   */
  private void followHeldTouch(MotionEvent event) {
    int action = event.getActionMasked();
    if (action == MotionEvent.ACTION_CANCEL) {
      followingHeldTouch = false;
      return;
    }
    boolean lifted = action == MotionEvent.ACTION_UP;
    if (lifted) {
      followingHeldTouch = false;
    }
    if (action == MotionEvent.ACTION_POINTER_UP) {
      // Carry on from where the middle was, rather than jumping to the fingers still down.
      int liftingIndex = event.getActionIndex();
      heldTouchOffsetX += middle(event, -1, true) - middle(event, liftingIndex, true);
      heldTouchOffsetY += middle(event, -1, false) - middle(event, liftingIndex, false);
    }
    int skipIndex = action == MotionEvent.ACTION_POINTER_UP ? event.getActionIndex() : -1;
    float x = middle(event, skipIndex, true) + heldTouchOffsetX;
    float y = middle(event, skipIndex, false) + heldTouchOffsetY;
    mainHandler.post(
        () -> {
          ListMenuManager menuManager = service.getMenuManager();
          if (menuManager != null && menuManager.isCircleMenuShowing()) {
            menuManager.followHeldTouch(x, y, lifted);
          } else if (!lifted && heldTouchExplores) {
            exploreHeldTouch();
          }
        });
  }

  /**
   * Explores the screen with the rest of a touch that performed a gesture before lifting, when the
   * gesture opened no circle menu, so that the finger can find an item on the screen the gesture
   * opened and, with Lift to activate, lift to activate it. Not while one of SandFly's own touches
   * is passed to the app, which a touch exploration would take.
   */
  private void exploreHeldTouch() {
    if (!followingHeldTouch || !fingerDown || PassThroughTouch.isRunning()) {
      return;
    }
    followingHeldTouch = false;
    LogUtils.v(LOG_TAG, "Exploring with the rest of a touch that performed a gesture");
    requestTouchExploration("heldTouchAfterGesture");
  }

  /** Returns the middle of the pointers of {@code event} on one axis, without {@code skipIndex}. */
  private static float middle(MotionEvent event, int skipIndex, boolean alongX) {
    float sum = 0;
    int count = 0;
    for (int index = 0; index < event.getPointerCount(); index++) {
      if (index != skipIndex) {
        sum += alongX ? event.getX(index) : event.getY(index);
        count++;
      }
    }
    return count == 0 ? 0 : sum / count;
  }

  /**
   * Handles a touch that went down on the keyboard with the typing method without gestures on the
   * keyboard. Touch exploration starts at once, without waiting to tell a gesture from exploring.
   * The gesture matchers still see the touch, for split taps; {@link #onGestureCompleted} drops
   * every other gesture.
   */
  private void handleKeyboardTouchWithoutGestures(MotionEvent event) {
    if (event.getActionMasked() == ACTION_DOWN) {
      keepMonitorTouchExplore = false;
      requestTouchExplorationDelayed.cancel();
      gestureDetector.clear();
      // A tap here and a tap after it elsewhere make no double tap.
      clearGestureDetectorOnNextDown = true;
      eventId = Performance.getInstance().onGestureEventReceived(displayId, event);
      waitFirstMotionEvent = false;
    }
    if (shouldPerformGestureDetection()) {
      trackLatestTouchDown(event);
      gestureDetector.onMotionEvent(eventId, event);
    }
    if (event.getActionMasked() == ACTION_DOWN) {
      requestTouchExploration("keyboardWithoutGestures");
    }
  }

  /**
   * Types the key under a one-finger tap on the keyboard with the Tap to type typing method. Returns
   * true for the event that lifts the finger, which no gesture matcher may see, so that a tap right
   * after it types another key instead of making a double-tap.
   */
  private boolean handleTapToType(MotionEvent event) {
    if (typingMethod != FocusProcessorForTapAndTouchExploration.TAP_TO_TYPE) {
      tapToTypeTracker.clear();
      return false;
    }
    if (!tapToTypeTracker.onMotionEvent(event, (x, y) -> downOnKeyboard)
        || state != STATE_TOUCH_INTERACTING
        || gestureStarted) {
      return false;
    }
    if (GestureLog.getEnabled()) {
      Log.d(DEBUG_GESTURE_TAG, "Tap to type");
    }
    keepMonitorTouchExplore = false;
    requestTouchExplorationDelayed.cancel();
    gestureDetector.clear();
    // Touch exploration of where the finger lifted finds the key.
    service.onTapToType();
    requestTouchExploration("handleTapToType");
    return true;
  }

  /**
   * Runs the double-tap command on the lift of a tap in the Single-tap to activate zone of the
   * focused item. Returns whether it did.
   */
  private boolean handleSingleTap(MotionEvent event) {
    int action = event.getActionMasked();
    if (!singleTapCandidate) {
      return false;
    }
    if (action == ACTION_POINTER_DOWN) {
      endSingleTapCandidate();
      return false;
    }
    if (action == ACTION_MOVE) {
      if (Math.hypot(event.getX(0) - touchDownX, event.getY(0) - touchDownY) > tapSlopPx) {
        // Neither a tap nor a hold: explored, or a swipe, as a touch elsewhere would be.
        endSingleTapCandidate();
        requestTouchExplorationDelayed.postAt(
            event.getDownTime(),
            Math.max(
                touchFocusUserIntentTimeout,
                GestureConfiguration.scaleSwipeStartThresholdMs(
                        swipeStartWindowMs - SWIPE_START_MARGIN_MS)
                    + SWIPE_START_MARGIN_MS));
      }
      return false;
    }
    if (action != MotionEvent.ACTION_UP) {
      return false;
    }
    endSingleTapCandidate();
    if (state != STATE_TOUCH_INTERACTING || gestureStarted) {
      return false;
    }
    if (event.getEventTime() - event.getDownTime() > maxTapMs()) {
      // Held longer than a tap, shorter than a long press: the touch is explored now it lifts.
      keepMonitorTouchExplore = false;
      requestTouchExplorationDelayed.cancel();
      gestureDetector.clear();
      requestTouchExploration("singleTapHeld");
      return true;
    }
    keepMonitorTouchExplore = false;
    requestTouchExplorationDelayed.cancel();
    if (singleTapWaitsForSecondTap()) {
      // The gesture matchers take the lift, as a possible first tap of a double tap; the double-tap
      // command runs as no second tap comes.
      if (GestureLog.getEnabled()) {
        Log.d(DEBUG_GESTURE_TAG, "Single tap on the focused item: waiting for a second tap");
      }
      singleTapWaiting = true;
      mainHandler.removeCallbacks(singleTapWaitEnd);
      mainHandler.postAtTime(
          singleTapWaitEnd,
          lateTouchTimers.runTime(
              event.getEventTime()
                  + GestureConfiguration.getMultiTapCompletionTimeoutMs()
                  + SINGLE_TAP_WAIT_MARGIN_MS));
      return false;
    }
    gestureDetector.clear();
    if (event.getDownTime() - lastSingleTapTime <= GestureConfiguration.getMultiTapTimeoutMs()) {
      if (GestureLog.getEnabled()) {
        Log.d(DEBUG_GESTURE_TAG, "Second tap of a double tap on the focused item: nothing");
      }
      clearGestureDetectorOnNextDown = true;
      return true;
    }
    if (GestureLog.getEnabled()) {
      Log.d(DEBUG_GESTURE_TAG, "Single tap on the focused item");
    }
    lastSingleTapTime = event.getEventTime();
    // The command can change what the item says, as a Play button that becomes Pause.
    focusedFingerprint = null;
    service.onGestureDetectionStarted();
    completingSingleTap = true;
    try {
      onGestureCompleted(
          new AccessibilityGestureEvent(
              AccessibilityService.GESTURE_DOUBLE_TAP, displayId, new ArrayList<MotionEvent>()));
    } finally {
      completingSingleTap = false;
    }
    return true;
  }

  private void endSingleTapCandidate() {
    singleTapCandidate = false;
    mainHandler.removeCallbacks(singleTapHold);
  }

  /**
   * Whether a tap in the single-tap zone waits the time between one-finger taps for a second tap
   * before it runs the double-tap command, so that double taps, double taps and hold and more taps
   * still work: with a Focus delay of 0.1 seconds or longer.
   */
  private boolean singleTapWaitsForSecondTap() {
    return touchFocusUserIntentTimeout >= SINGLE_TAP_FOCUS_DELAY_MS;
  }

  /**
   * At the first finger of a touch, notes whether a tap in the single-tap zone is waiting for it,
   * and stops that tap from running the double-tap command by itself: the gesture matchers decide
   * what the two make. A touch that is no tap drops the waiting tap.
   */
  private void noteTouchAfterWaitingSingleTap() {
    touchAfterWaitingSingleTap = singleTapWaiting;
    cancelSingleTapWait();
  }

  private void cancelSingleTapWait() {
    singleTapWaiting = false;
    mainHandler.removeCallbacks(singleTapWaitEnd);
  }

  /** Runs the double-tap command for a tap in the single-tap zone that no second tap followed. */
  private void onSingleTapWaitEnd() {
    if (!singleTapWaiting) {
      return;
    }
    singleTapWaiting = false;
    if (fingerDown || dropsGestures()) {
      return;
    }
    if (GestureLog.getEnabled()) {
      Log.d(DEBUG_GESTURE_TAG, "Single tap on the focused item: no second tap");
    }
    // The command can change what the item says, as a Play button that becomes Pause.
    focusedFingerprint = null;
    gestureDetector.clear();
    service.onGestureDetectionStarted();
    completingSingleTap = true;
    try {
      onGestureCompleted(
          new AccessibilityGestureEvent(
              AccessibilityService.GESTURE_DOUBLE_TAP, displayId, new ArrayList<MotionEvent>()));
    } finally {
      completingSingleTap = false;
    }
  }

  /**
   * Whether a double tap runs the double-tap command with Single-tap to activate, as its first tap
   * was in the single-tap zone and waited for it.
   */
  private boolean isDoubleTapOnWaitingSingleTap() {
    if (!touchAfterWaitingSingleTap) {
      return false;
    }
    if (GestureLog.getEnabled()) {
      Log.d(DEBUG_GESTURE_TAG, "Double tap on the focused item");
    }
    focusedFingerprint = null;
    return true;
  }

  /** Whether Single-tap to activate applies: it is on, and Tap to move focus is off. */
  private boolean singleTapActivation() {
    return singleTapActivation && !TapToMoveFocus.isOn();
  }

  /**
   * Whether the finger down of {@code event} may be a tap that moves focus, with Tap to move focus
   * on: a one-finger touch outside the keyboard.
   */
  private boolean isTapMoveCandidate(MotionEvent event) {
    return TapToMoveFocus.isOn()
        && event.getPointerCount() == 1
        && !isLiftToType
        && !downOnKeyboard
        && gboardRoot == null
        && !isOnKeyboard(event.getX(0), event.getY(0));
  }

  /**
   * Follows a touch that may lift as a tap that moves focus: a second finger or a move past the tap
   * slop makes it a gesture or touch exploration as usual, and a lift within the time of a tap
   * makes it a tap, which moves focus where it would be explored unless a second tap follows.
   */
  private void trackTapToMove(MotionEvent event) {
    int action = event.getActionMasked();
    if (action == ACTION_DOWN) {
      // Set again for this touch as it goes down in touch interaction.
      tapMoveCandidate = false;
      tapMoveLifted = false;
      return;
    }
    if (!tapMoveCandidate) {
      return;
    }
    if (action == ACTION_POINTER_DOWN || action == MotionEvent.ACTION_CANCEL) {
      tapMoveCandidate = false;
    } else if (action == ACTION_MOVE) {
      if (Math.hypot(event.getX(0) - touchDownX, event.getY(0) - touchDownY) > tapSlopPx) {
        tapMoveCandidate = false;
      }
    } else if (action == MotionEvent.ACTION_UP) {
      tapMoveCandidate = false;
      tapMoveLifted =
          state == STATE_TOUCH_INTERACTING
              && !gestureStarted
              && event.getEventTime() - event.getDownTime() <= maxTapMs();
    }
  }

  /**
   * Runs the command of the swipe that sets the direction of Tap to move focus, instead of the
   * touch exploration that {@code caller} requests, for a tap that lifted and had no second tap.
   * Returns whether it did.
   */
  private boolean moveFocusForTap(String caller) {
    if (!tapMoveLifted) {
      return false;
    }
    tapMoveLifted = false;
    // Android may have ended the interaction before a busy main thread got here.
    if (fingerDown
        || (state != STATE_TOUCH_INTERACTING && state != STATE_CLEAR)
        || !TapToMoveFocus.isOn()) {
      return false;
    }
    if (GestureLog.getEnabled()) {
      Log.d(DEBUG_GESTURE_TAG, "Tap to move focus, instead of " + caller);
    }
    keepMonitorTouchExplore = false;
    requestTouchExplorationDelayed.cancel();
    gestureDetector.clear();
    service.onGestureDetectionStarted();
    dispatchGestureToMainThread(
        new AccessibilityGestureEvent(
            TapToMoveFocus.tapGesture(), displayId, new ArrayList<MotionEvent>()));
    clearGestureDetectorOnNextDown = true;
    return true;
  }

  /**
   * Runs the double-tap-and-hold command for a finger held still in the single-tap zone for
   * Android's long-press time: a long click of the focused item that can go on as a drag.
   */
  private void onSingleTapHold() {
    if (!singleTapCandidate
        || !fingerDown
        || state != STATE_TOUCH_INTERACTING
        || gestureStarted
        || Math.hypot(lastFingerX - touchDownX, lastFingerY - touchDownY) > tapSlopPx) {
      return;
    }
    singleTapCandidate = false;
    if (GestureLog.getEnabled()) {
      Log.d(DEBUG_GESTURE_TAG, "Hold on the focused item");
    }
    keepMonitorTouchExplore = false;
    requestTouchExplorationDelayed.cancel();
    gestureDetector.clear();
    service.onGestureDetectionStarted();
    completingSingleTap = true;
    try {
      onGestureCompleted(
          new AccessibilityGestureEvent(
              AccessibilityService.GESTURE_DOUBLE_TAP_AND_HOLD,
              displayId,
              new ArrayList<MotionEvent>()));
    } finally {
      completingSingleTap = false;
    }
  }

  /**
   * Whether a finger down at {@code x}, {@code y} is in the single-tap zone of the focused item with
   * Single-tap to activate: on or near the focused item, which is still the same, outside the
   * keyboard, and, if so set, within the time between taps after the touch before. A tap there runs
   * the double-tap command unless another item is at the touch ({@link #isOtherItemAt}).
   */
  private boolean isInSingleTapZone(long downTime, float x, float y) {
    takeWebFocusForSingleTap();
    Rect focused = focusedBounds;
    if (!singleTapActivation() || focused == null || isLiftToType || downOnKeyboard) {
      return false;
    }
    if (singleTapWithinTapTime
        && downTime - lastInteractionEndTime > GestureConfiguration.getMultiTapTimeoutMs()) {
      return false;
    }
    DisplayMetrics metrics = context.getResources().getDisplayMetrics();
    return SingleTapZone.contains(
            focused,
            x,
            y,
            singleTapDistancePx,
            metrics.widthPixels,
            metrics.heightPixels)
        && isFocusedItemUnchanged();
  }

  /**
   * Whether the second of two quick taps runs the double-tap command after all, with Single-tap to
   * activate: the first was explored as it lifted, and the focus event of its item came only after
   * the second went down, so that tap wasn't taken for one on the focused item; or the lookup found
   * another item at the taps, but touch exploration of the first tap kept the focused item.
   */
  private boolean isSecondTapOnFocusedItem() {
    if (!isInSingleTapZone(touchDownTimeMs, touchDownX, touchDownY)) {
      return false;
    }
    if (!isOtherItemAt(touchDownX, touchDownY)) {
      if (GestureLog.getEnabled()) {
        Log.d(DEBUG_GESTURE_TAG, "Single tap on the item the tap before focused");
      }
    } else if (firstTapKeptFocus(touchDownTimeMs, SystemClock.uptimeMillis())) {
      if (GestureLog.getEnabled()) {
        Log.d(DEBUG_GESTURE_TAG, "Double tap where touch exploration kept the focused item");
      }
    } else {
      return false;
    }
    lastSingleTapTime = liftTimeMs;
    focusedFingerprint = null;
    return true;
  }

  /**
   * Whether the first tap of the double tap whose second tap went down at {@code secondDownTime}
   * went down where the lookup found another item than the focused one, and touch exploration of
   * it, which started at least {@link #FOCUS_EVENT_WAIT_MS} before {@code now}, didn't move the
   * focus: touch exploration there keeps the focused item, so the double tap is on it.
   */
  private boolean firstTapKeptFocus(long secondDownTime, long now) {
    return otherItemTouchFocusChanges == focusChanges
        && secondDownTime > otherItemTouchDownTime
        && secondDownTime - otherItemTouchDownTime
            <= maxTapMs() + GestureConfiguration.getMultiTapTimeoutMs()
        && now - otherItemTouchExploredAt >= FOCUS_EVENT_WAIT_MS;
  }

  /**
   * Whether a double tap runs the double-tap command with Single-tap to activate, as its first tap
   * waited for it with Double-tap after a swipe.
   */
  private boolean isDoubleTapAfterSwipe() {
    if (!doubleTapAfterSwipe.onDoubleTap()) {
      return false;
    }
    if (GestureLog.getEnabled()) {
      Log.d(DEBUG_GESTURE_TAG, "Double tap after a swipe or a command");
    }
    lastSingleTapTime = liftTimeMs;
    focusedFingerprint = null;
    return true;
  }

  /** Explores the second of two quick taps that don't run the double-tap command, as it lifts. */
  private void exploreSecondTap() {
    if (fingerDown || state != STATE_TOUCH_INTERACTING) {
      LogUtils.v(LOG_TAG, "Double tap dropped: taps don't run the double-tap command");
      return;
    }
    keepMonitorTouchExplore = false;
    requestTouchExplorationDelayed.cancel();
    requestTouchExploration("secondTapWithSingleTap");
  }

  /**
   * Whether touch exploration at {@code x}, {@code y} would focus an item other than the focused
   * one, such as a small item next to it or a control inside it, which a tap there then explores.
   * An item that holds the focused one doesn't count, nor does a place where the lookup finds
   * nothing.
   */
  private boolean isOtherItemAt(float x, float y) {
    AccessibilityNodeInfoCompat focused = focusedNode;
    if (focused == null) {
      return false;
    }
    // On a web page, the browse buffer tells the items apart, as touch exploration there goes by it.
    @Nullable BrowseBuffer buffer =
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.R ? BrowseBuffers.bufferFor(focused) : null;
    if (buffer != null && buffer.getSize() > 0) {
      int under = buffer.itemAt(x, y, /* distancePx= */ 0f, 0, 0);
      boolean other = under >= 0 && under != buffer.indexOf(focused);
      if (other && GestureLog.getEnabled()) {
        Log.d(DEBUG_GESTURE_TAG, "Other web item at the touch, no single tap: " + under);
      }
      return other;
    }
    try {
      AccessibilityNodeInfoCompat other = nearbyItemLookup.otherItemAt(focused, (int) x, (int) y);
      if (other != null && GestureLog.getEnabled()) {
        Log.d(
            DEBUG_GESTURE_TAG,
            "Other item at the touch, no single tap: "
                + other.getClassName()
                + ", drawing order "
                + other.getDrawingOrder());
      }
      return other != null;
    } catch (RuntimeException e) {
      LogUtils.w(LOG_TAG, "Could not read the item under a single tap: %s", e);
      return false;
    }
  }

  private void readSingleTapSettings(SharedPreferences prefs) {
    singleTapActivation =
        service.shouldUseSandFlyGestureDetection()
            && SharedPreferencesUtils.getBooleanPref(
                prefs,
                context.getResources(),
                R.string.pref_single_tap_key,
                R.bool.pref_single_tap_default);
    singleTapDistancePx =
        pixelsPerCm
            * SharedPreferencesUtils.getIntFromStringPref(
                prefs,
                context.getResources(),
                R.string.pref_single_tap_distance_key,
                R.string.pref_single_tap_distance_default)
            / 10f;
    singleTapWithinTapTime =
        SharedPreferencesUtils.getBooleanPref(
            prefs,
            context.getResources(),
            R.string.pref_single_tap_within_tap_time_key,
            R.bool.pref_single_tap_within_tap_time_default);
    doubleTapAfterSwipe.configure(
        singleTapActivation
            && SharedPreferencesUtils.getBooleanPref(
                prefs,
                context.getResources(),
                R.string.pref_double_tap_after_swipe_key,
                R.bool.pref_double_tap_after_swipe_default),
        SharedPreferencesUtils.getIntFromStringPref(
            prefs,
            context.getResources(),
            R.string.pref_double_tap_after_swipe_time_key,
            R.string.pref_double_tap_after_swipe_time_default));
  }

  /**
   * Keeps the item that single taps act on: one that the user focused, by touch, by moving to it or
   * by a command. Focus that SandFly or the app moved by itself, such as to the first item of a new
   * screen or back to the item left when returning to a list, is no such item until the user
   * focuses it, unless it is the item already kept.
   */
  private void noteFocusForSingleTap(
      @Nullable AccessibilityNodeInfo nodeInfo, Interpretation.AccessibilityFocused axFocused) {
    if (nodeInfo == null || !AccessibilityNodeInfoCompat.wrap(nodeInfo).equals(focusedNode)) {
      focusChanges++;
    }
    if (nodeInfo == null) {
      forgetFocusForSingleTap();
      return;
    }
    AccessibilityNodeInfoCompat node = AccessibilityNodeInfoCompat.wrap(nodeInfo);
    FocusActionInfo info = axFocused == null ? null : axFocused.focusActionInfo();
    boolean byUser =
        info != null
            && (info.sourceAction == FocusActionInfo.TOUCH_EXPLORATION
                || info.sourceAction == FocusActionInfo.LOGICAL_NAVIGATION
                || info.sourceAction == FocusActionInfo.COMMAND);
    boolean sameItem = node.equals(focusedNode);
    if (!byUser && !sameItem) {
      forgetFocusForSingleTap();
      return;
    }
    Rect bounds = new Rect();
    node.getBoundsInScreen(bounds);
    focusedBounds = bounds;
    focusedNode = node;
    if (!sameItem) {
      focusedFingerprint = fingerprintOf(node);
    }
  }

  private void forgetFocusForSingleTap() {
    focusedBounds = null;
    focusedNode = null;
    focusedFingerprint = null;
  }

  /** What an item says, which changes when the app shows another item in its place. */
  private static List<Object> fingerprintOf(AccessibilityNodeInfoCompat node) {
    return Arrays.asList(
        node.getClassName() == null ? null : node.getClassName().toString(),
        node.getText() == null ? null : node.getText().toString(),
        node.getContentDescription() == null ? null : node.getContentDescription().toString(),
        node.getViewIdResourceName());
  }

  /**
   * Reads the focused item again for a touch in its single-tap zone. Returns false, and forgets it,
   * if it is gone or the app has put another item in its place since the user focused it.
   */
  private boolean isFocusedItemUnchanged() {
    AccessibilityNodeInfoCompat focused = focusedNode;
    if (focused == null) {
      return false;
    }
    @SuppressWarnings("deprecation") // obtain(): copy, so that the kept node is left as it was.
    AccessibilityNodeInfoCompat fresh = AccessibilityNodeInfoCompat.obtain(focused);
    try {
      if (!fresh.refresh() || !fresh.isVisibleToUser()) {
        forgetFocusForSingleTap();
        return false;
      }
    } catch (RuntimeException e) {
      LogUtils.w(LOG_TAG, "Could not read the focused item for a single tap: %s", e);
      return false;
    }
    List<Object> now = fingerprintOf(fresh);
    if (focusedFingerprint != null && !focusedFingerprint.equals(now)) {
      if (GestureLog.getEnabled()) {
        Log.d(DEBUG_GESTURE_TAG, "Another item in place of the focused one: no single tap");
      }
      forgetFocusForSingleTap();
      return false;
    }
    focusedFingerprint = now;
    Rect bounds = new Rect();
    fresh.getBoundsInScreen(bounds);
    focusedBounds = bounds;
    return true;
  }

  /**
   * Takes the page item that browse mode focused as the item single taps act on, when it isn't
   * already: browse mode moves and touches don't wait for the page's focus events.
   */
  private void takeWebFocusForSingleTap() {
    @Nullable AccessibilityNodeInfoCompat item = BrowseBuffers.getFocusedItem();
    if (item == null || item.equals(focusedNode)) {
      return;
    }
    Rect bounds = new Rect();
    item.getBoundsInScreen(bounds);
    focusedNode = item;
    focusedBounds = bounds;
    focusedFingerprint = null;
  }

  /** Forgets where the focused item is, when content moved, as in a scroll. */
  public void onContentMoved() {
    forgetFocusForSingleTap();
  }

  /** The longest a one-finger tap may stay down. */
  private long maxTapMs() {
    return Math.max(systemTapTimeoutMs, GestureConfiguration.getLongOneFingerTapTimeMs());
  }

  /**
   * The Focus delay that applies for the stored setting {@code stored}: up to 0.3 seconds, 50 ms
   * less, as TalkBack stores it; from 0.5 seconds, as stored.
   */
  @VisibleForTesting
  static int appliedTouchFocusDelay(int stored) {
    return stored <= 300 ? stored - 50 : stored;
  }

  private boolean handleTapToActivate(MotionEvent event) {
    if (!tapToActivateTracker.onMotionEvent(event, (x, y) -> true)
        || state != STATE_TOUCH_INTERACTING
        || gestureStarted
        || !service.quickTapActivatesAtOnce()
        || TapToMoveFocus.isOn()) {
      return false;
    }
    if (GestureLog.getEnabled()) {
      Log.d(DEBUG_GESTURE_TAG, "Tap to activate");
    }
    keepMonitorTouchExplore = false;
    requestTouchExplorationDelayed.cancel();
    gestureDetector.clear();
    // The finger is up, so touch exploration of where it lifted is reported as a tap.
    requestTouchExploration("handleTapToActivate");
    return true;
  }

  /** Returns whether the keyboard is the topmost window at this point of the display. */
  private boolean isOnKeyboard(float x, float y) {
    Region region = new Region();
    for (AccessibilityWindowInfo window : windows()) {
      // The clipboard history and the screen grid cover the keyboard.
      if (window.getType() == AccessibilityWindowInfo.TYPE_ACCESSIBILITY_OVERLAY
          && !ClipboardHistoryOverlay.isOwnWindow(service, window)
          && !ScreenGrid.isOwnWindow(service, window)) {
        continue;
      }
      window.getRegionInScreen(region);
      if (region.contains((int) x, (int) y)) {
        return window.getType() == AccessibilityWindowInfo.TYPE_INPUT_METHOD;
      }
    }
    return false;
  }

  /**
   * Returns the windows of the display, from top to bottom. They are read from Android once, and
   * again only after they change (see {@link #onWindowsChanged}) or {@link
   * #WINDOWS_CACHE_MAX_AGE_MS} later, so that a finger down doesn't wait for a read.
   */
  private List<AccessibilityWindowInfo> windows() {
    long now = SystemClock.uptimeMillis();
    if (windows == null || now - windowsReadTimeMs > WINDOWS_CACHE_MAX_AGE_MS) {
      windows = service.getWindowsOnDisplay(displayId);
      windowsReadTimeMs = now;
    }
    return windows;
  }

  /** Forgets the windows read for touches, when Android reports that windows changed. */
  public void onWindowsChanged() {
    windows = null;
    imeWindowExploredByAndroid = NO_WINDOW_ID;
  }

  /**
   * Returns the root of Gboard's window if it is the topmost window at {@code x}, {@code y} and
   * SandFly explores it itself, or null. Fetching the root waits for the keyboard's app, so an
   * input method window found to be explored by Android's touch exploration, as Gboard 18.8 and
   * later and other keyboards are, isn't fetched again until the windows change. A root the
   * keyboard didn't send in time is fetched again on the next touch, since a busy Gboard before
   * 18.8 would otherwise lose SandFly's exploration of its popup until the windows change.
   */
  private @Nullable AccessibilityNodeInfoCompat gboardRootAt(float x, float y) {
    @Nullable AccessibilityWindowInfo window =
        KeyboardExploration.topmostWindowAt(service, windows(), x, y);
    if (window == null
        || window.getType() != AccessibilityWindowInfo.TYPE_INPUT_METHOD
        || window.getId() == imeWindowExploredByAndroid) {
      return null;
    }
    @Nullable AccessibilityNodeInfo windowRoot = window.getRoot();
    if (windowRoot == null) {
      return null;
    }
    @Nullable AccessibilityNodeInfoCompat root =
        KeyboardExploration.isGboardPackage(windowRoot.getPackageName())
            ? AccessibilityNodeInfoCompat.wrap(windowRoot)
            : null;
    if (root != null && KeyboardExploration.usesTouchExploration(service, root.getPackageName())) {
      // Gboard 18.8 and later get Android's touch exploration, as other keyboards do: their hover
      // events select the characters of the popup, report them, and play the keyboard's own key
      // feedback.
      root = null;
    }
    if (root == null) {
      imeWindowExploredByAndroid = window.getId();
    }
    return root;
  }

  /**
   * Passes the event to the two-finger rotation tracker. Returns true if the event belongs to a
   * rotation, so nothing else may handle it.
   */
  private boolean handleRotation(MotionEvent event) {
    boolean wasRotating = rotationTracker.isRotating();
    // Like scrubbing and pinching, only when a rotation does something: otherwise two fingers
    // that turn a little would stop passing through, such as on a map. A rotation needs two
    // fingers, so one-finger events skip the command lookup, which reads the window list when apps
    // have gestures of their own; the lookup is kept for the rest of the touch.
    if (!wasRotating
        && (event.getPointerCount() < 2
            || state != STATE_TOUCH_INTERACTING
            || nonSwipeGestureStarted
            || !gestureDetector.isMultiFingerGesturesEnabled()
            || !(isGestureAssignedForMatching(GESTURE_2_FINGER_ROTATE_CLOCKWISE)
                || isGestureAssignedForMatching(GESTURE_2_FINGER_ROTATE_COUNTERCLOCKWISE)))) {
      if (GestureLog.getEnabled() && event.getActionMasked() == ACTION_POINTER_DOWN) {
        Log.d(
            DEBUG_GESTURE_TAG,
            "Rotation not possible: state="
                + TouchInteractionController.stateToString(state)
                + " gestureStarted="
                + nonSwipeGestureStarted);
      }
      rotationTracker.clear();
      return false;
    }
    if (!rotationTracker.onMotionEvent(event)) {
      return false;
    }
    if (!wasRotating) {
      // The rotation starts. No other gesture, touch exploration or passthrough for this touch.
      if (GestureLog.getEnabled()) {
        Log.d(DEBUG_GESTURE_TAG, "Two-finger rotation started");
      }
      keepMonitorTouchExplore = false;
      requestTouchExplorationDelayed.cancel();
      gestureDetector.clear();
      // The matchers miss the rest of this touch, so a new touch in this interaction starts them
      // over.
      clearGestureDetectorOnNextDown = true;
      service.onGestureDetectionStarted();
    }
    return true;
  }

  /**
   * Passes the event to the edge swipe tracker. Returns true if the event belongs to an edge
   * swipe, so nothing else may handle it.
   */
  private boolean handleEdgeSwipe(MotionEvent event) {
    if (!edgeSwipeTracker.isActive() && state != STATE_TOUCH_INTERACTING) {
      edgeSwipeTracker.clear();
      stopHoldingTouchExplorationForEdgeSwipe();
      return false;
    }
    if (event.getActionMasked() == ACTION_DOWN) {
      display.getRealSize(screenSize);
    }
    boolean owned = edgeSwipeTracker.onMotionEvent(event, screenSize.x, screenSize.y);
    int action = event.getActionMasked();
    if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
      stopHoldingTouchExplorationForEdgeSwipe();
    } else {
      releaseTouchExplorationIfEdgeSwipeRejected(event);
    }
    return owned;
  }

  /**
   * Returns whether touch exploration must wait because the touch may still become an edge swipe.
   * Touch exploration starts once the edge swipe is rejected.
   */
  private boolean holdTouchExplorationForEdgeSwipe() {
    if (!edgeSwipeTracker.isPossible()) {
      return false;
    }
    touchExplorationHeldForEdgeSwipe = true;
    scheduleEdgeSwipeStallCheck();
    return true;
  }

  private void scheduleEdgeSwipeStallCheck() {
    mainHandler.removeCallbacks(edgeSwipeStallCheck);
    mainHandler.postAtTime(
        edgeSwipeStallCheck, lateTouchTimers.runTime(edgeSwipeTracker.stallTime() + 1));
  }

  private void checkEdgeSwipeStall() {
    edgeSwipeTracker.rejectIfStalled(SystemClock.uptimeMillis());
    if (edgeSwipeTracker.isPossible()) {
      scheduleEdgeSwipeStallCheck();
    } else {
      releaseTouchExplorationIfEdgeSwipeRejected(/* event= */ null);
    }
  }

  /**
   * Requests the touch exploration held for an edge swipe once the edge swipe is rejected, unless
   * {@code event}, the one that rejected it, has more than one finger: a second finger makes the
   * touch a multi-finger gesture, not touch exploration.
   */
  private void releaseTouchExplorationIfEdgeSwipeRejected(@Nullable MotionEvent event) {
    if (!touchExplorationHeldForEdgeSwipe || edgeSwipeTracker.isPossible()) {
      return;
    }
    stopHoldingTouchExplorationForEdgeSwipe();
    if (event != null && event.getPointerCount() > 1) {
      return;
    }
    if (!edgeSwipeTracker.isActive() && state == STATE_TOUCH_INTERACTING && !gestureStarted) {
      requestTouchExploration("edgeSwipeRejected");
    }
  }

  private void stopHoldingTouchExplorationForEdgeSwipe() {
    touchExplorationHeldForEdgeSwipe = false;
    mainHandler.removeCallbacks(edgeSwipeStallCheck);
  }

  /**
   * Returns the stages a slide from {@code edge} has: 1 if its swipe has an action, and 2 if its
   * long swipe has one. A slide along an edge has no long swipe.
   */
  private List<Integer> edgeStages(Edge edge) {
    List<Integer> stages = new ArrayList<>(2);
    if (edgeGesturesOff()) {
      return stages;
    }
    int lastStage = edge.getAlong() ? 1 : 2;
    for (int stage = 1; stage <= lastStage; stage++) {
      if (isGestureAssigned(edgeGestureId(edge, stage))) {
        stages.add(stage);
      }
    }
    return stages;
  }

  /**
   * Returns the gesture of a slide from {@code edge} that ends at {@code stage}, 1 or 2. A slide
   * along an edge has stage 1 only.
   */
  private static int edgeGestureId(Edge edge, int stage) {
    boolean first = stage == 1;
    return switch (edge) {
      case BOTTOM ->
          first ? GESTURE_EDGE_SWIPE_UP_FROM_BOTTOM : GESTURE_EDGE_LONG_SWIPE_UP_FROM_BOTTOM;
      case TOP_LEFT ->
          first ? GESTURE_EDGE_SWIPE_DOWN_FROM_TOP_LEFT : GESTURE_EDGE_LONG_SWIPE_DOWN_FROM_TOP_LEFT;
      case TOP_RIGHT ->
          first
              ? GESTURE_EDGE_SWIPE_DOWN_FROM_TOP_RIGHT
              : GESTURE_EDGE_LONG_SWIPE_DOWN_FROM_TOP_RIGHT;
      case LEFT_TOP ->
          first
              ? GESTURE_EDGE_SWIPE_RIGHT_FROM_LEFT_TOP
              : GESTURE_EDGE_LONG_SWIPE_RIGHT_FROM_LEFT_TOP;
      case LEFT_BOTTOM ->
          first
              ? GESTURE_EDGE_SWIPE_RIGHT_FROM_LEFT_BOTTOM
              : GESTURE_EDGE_LONG_SWIPE_RIGHT_FROM_LEFT_BOTTOM;
      case RIGHT_TOP ->
          first
              ? GESTURE_EDGE_SWIPE_LEFT_FROM_RIGHT_TOP
              : GESTURE_EDGE_LONG_SWIPE_LEFT_FROM_RIGHT_TOP;
      case RIGHT_BOTTOM ->
          first
              ? GESTURE_EDGE_SWIPE_LEFT_FROM_RIGHT_BOTTOM
              : GESTURE_EDGE_LONG_SWIPE_LEFT_FROM_RIGHT_BOTTOM;
      case ALONG_LEFT_UP -> GESTURE_EDGE_SWIPE_UP_ALONG_LEFT;
      case ALONG_LEFT_DOWN -> GESTURE_EDGE_SWIPE_DOWN_ALONG_LEFT;
      case ALONG_RIGHT_UP -> GESTURE_EDGE_SWIPE_UP_ALONG_RIGHT;
      case ALONG_RIGHT_DOWN -> GESTURE_EDGE_SWIPE_DOWN_ALONG_RIGHT;
      case ALONG_TOP_LEFT -> GESTURE_EDGE_SWIPE_LEFT_ALONG_TOP;
      case ALONG_TOP_RIGHT -> GESTURE_EDGE_SWIPE_RIGHT_ALONG_TOP;
      case ALONG_BOTTOM_LEFT -> GESTURE_EDGE_SWIPE_LEFT_ALONG_BOTTOM;
      case ALONG_BOTTOM_RIGHT -> GESTURE_EDGE_SWIPE_RIGHT_ALONG_BOTTOM;
    };
  }

  /**
   * Passes the event to the corner tap tracker. Returns true if the event belongs to taps in a
   * corner, so nothing else may handle it.
   */
  private boolean handleCornerTap(MotionEvent event) {
    if (!cornerTapTracker.isActive()) {
      if (event.getActionMasked() == MotionEvent.ACTION_UP) {
        // The next tap, even in a corner, may be the second of a double tap.
        cornerTapTracker.onLift(event);
      }
      if (event.getActionMasked() != ACTION_DOWN
          || state != STATE_TOUCH_INTERACTING
          || cornerTapsDeclined) {
        return false;
      }
      display.getRealSize(screenSize);
    }
    boolean wasActive = cornerTapTracker.isActive();
    boolean kept =
        onCornerTapResult(
            cornerTapTracker.onMotionEvent(
                event, screenSize.x, screenSize.y, this::mayStartCornerTaps));
    if (!wasActive && cornerTapTracker.isActive()) {
      // As a new touch does, the taps cancel the touch exploration and gestures a previous tap was
      // waiting for.
      requestTouchExplorationDelayed.cancel();
      gestureDetector.clear();
    }
    return kept;
  }

  /**
   * Corner taps don't start on the keyboard, so that typing on the keys in the corners works as
   * usual.
   */
  private boolean mayStartCornerTaps(float x, float y) {
    return gboardRoot == null && !isOnKeyboard(x, y);
  }

  /** Ends the corner taps' wait that was due by the time of {@code event}, before the event. */
  private void runDueCornerTapTimeout(MotionEvent event) {
    long timeMs = event.getEventTime();
    if (!cornerTapTracker.isActive() || timeMs < cornerTapTracker.getDeadline()) {
      return;
    }
    // Before a finger landing, the finger was up.
    replayingCornerTaps = event.getActionMasked() == ACTION_DOWN;
    try {
      onCornerTapResult(cornerTapTracker.onTimeout(timeMs));
    } finally {
      replayingCornerTaps = false;
    }
  }

  private void onCornerTapTimeout() {
    onCornerTapResult(cornerTapTracker.onTimeout(SystemClock.uptimeMillis()));
  }

  /**
   * Acts on what the corner tap tracker made of an event or a timeout. Returns false when the event
   * is no part of corner taps.
   */
  private boolean onCornerTapResult(CornerTapTracker.Result result) {
    mainHandler.removeCallbacks(cornerTapTimeout);
    if (cornerTapTracker.isActive()) {
      mainHandler.postAtTime(cornerTapTimeout, cornerTapTracker.getDeadline());
    }
    if (result == CornerTapTracker.Result.Ignored.INSTANCE) {
      return false;
    }
    if (result instanceof CornerTapTracker.Result.Gesture gesture) {
      int gestureId = cornerGestureId(gesture.getCorner(), gesture.getKind());
      if (GestureLog.getEnabled()) {
        Log.d(
            DEBUG_GESTURE_TAG,
            "Gesture " + AccessibilityServiceCompatUtils.gestureIdToString(gestureId));
      }
      keepMonitorTouchExplore = false;
      requestTouchExplorationDelayed.cancel();
      service.onGestureDetectionStarted();
      dispatchGestureToMainThreadAndClear(
          new AccessibilityGestureEvent(gestureId, displayId, new ArrayList<MotionEvent>()));
    } else if (result instanceof CornerTapTracker.Result.Taps taps) {
      if (GestureLog.getEnabled()) {
        Log.d(DEBUG_GESTURE_TAG, "Corner taps without a gesture: " + taps.getTaps());
      }
      if (taps.getTaps() == 1) {
        // The finger is up, so touch exploration of where it lifted is reported as a tap. A touch
        // that has just landed drops the tap instead, as it cancels the wait for exploring a tap.
        if (!replayingCornerTaps) {
          requestTouchExploration("cornerTap");
        }
      } else {
        // Two taps, or three without a triple tap gesture, are a double tap, as elsewhere.
        onGestureCompleted(
            new AccessibilityGestureEvent(
                AccessibilityService.GESTURE_DOUBLE_TAP, displayId, new ArrayList<MotionEvent>()));
      }
    } else if (result instanceof CornerTapTracker.Result.Released released) {
      if (GestureLog.getEnabled()) {
        Log.d(
            DEBUG_GESTURE_TAG,
            "Corner taps released: " + released.getEvents().size() + " events");
      }
      cornerTapsDeclined = true;
      List<MotionEvent> events = released.getEvents();
      // The gesture matchers may keep the events, so they aren't recycled.
      replayingCornerTaps = true;
      try {
        for (int i = 0; i < events.size(); i++) {
          if (stateChangeRequested) {
            // Like events that arrive while a state change is pending, the rest are not needed.
            break;
          }
          // The last event is the one that just came, with the finger where it is now.
          replayingCornerTaps = i < events.size() - 1;
          handleAfterCornerTaps(events.get(i));
        }
      } finally {
        replayingCornerTaps = false;
      }
    }
    return true;
  }

  private void clearCornerTaps() {
    cornerTapTracker.clear();
    mainHandler.removeCallbacks(cornerTapTimeout);
  }

  /**
   * Returns whether the second finger of {@code event} starts hold gestures: the first finger has
   * been held without a swipe, away from the keyboard, and a hold gesture runs a command.
   */
  private boolean mayStartHoldGestures(MotionEvent event) {
    if (event.getPointerCount() != 2
        || !(state == STATE_TOUCH_EXPLORING
            || (state == STATE_TOUCH_INTERACTING && !oneFingerSwipeStarted))
        || event.getEventTime() - touchDownTimeMs
            < GestureConfiguration.getMultiTapCompletionTimeoutMs()
        || keyboardTouchWithoutGestures
        || gboardRoot != null
        || downOnKeyboard
        || isLiftToType
        || edgeSwipeTracker.isActive()
        || cornerTapTracker.isActive()
        || rotationTracker.isRotating()
        || isOnKeyboard(touchDownX, touchDownY)) {
      return false;
    }
    for (int gestureId : HoldGestureIds.all()) {
      if (isGestureAssignedForMatching(gestureId)) {
        return true;
      }
    }
    return false;
  }

  /** Takes the rest of the touch for hold gestures, from the landing of the second finger. */
  private void startHoldGestures(MotionEvent event) {
    if (GestureLog.getEnabled()) {
      Log.d(DEBUG_GESTURE_TAG, "Hold gestures: second finger on a held finger");
    }
    requestTouchExplorationDelayed.cancel();
    keepMonitorTouchExplore = false;
    if (singleTapCandidate) {
      endSingleTapCandidate();
    }
    gestureDetector.clear();
    clearGestureDetectorOnNextDown = true;
    rotationTracker.clear();
    pinchTracker.clear();
    scrubTracker.clear();
    display.getRealSize(screenSize);
    holdGestureTracker.start(event, screenSize.x, screenSize.y);
    scheduleHoldTapTimeout();
  }

  private void followHoldGestures(MotionEvent event) {
    holdGestureTracker.onMotionEvent(event);
    scheduleHoldTapTimeout();
  }

  private void scheduleHoldTapTimeout() {
    mainHandler.removeCallbacks(holdTapTimeout);
    long deadline = holdGestureTracker.getDeadline();
    if (holdGestureTracker.isActive() && deadline != HoldGestureTracker.NO_DEADLINE) {
      mainHandler.postAtTime(holdTapTimeout, deadline);
    }
  }

  private void onHoldTapTimeout() {
    holdGestureTracker.onTimeout(SystemClock.uptimeMillis());
    scheduleHoldTapTimeout();
  }

  /** Runs the hold gesture {@code gestureId}. Lifting the held finger then activates nothing. */
  private void onHoldGesture(int gestureId) {
    if (GestureLog.getEnabled()) {
      Log.d(DEBUG_GESTURE_TAG, "Hold gesture " + gestureId);
    }
    service.onGestureDetectionStarted();
    service.dropLiftActivation();
    dispatchGestureToMainThread(
        new AccessibilityGestureEvent(gestureId, displayId, new ArrayList<MotionEvent>()));
  }

  /** Runs a one-finger tap on a held finger without a hold gesture of its own as a split tap. */
  private void onHoldSplitTap() {
    if (GestureLog.getEnabled()) {
      Log.d(DEBUG_GESTURE_TAG, "Hold gestures: split tap");
    }
    dispatchGestureToMainThread(
        new AccessibilityGestureEvent(
            GESTURE_FAKED_SPLIT_TYPING, displayId, new ArrayList<MotionEvent>()));
  }

  /** Returns whether the corner gesture runs a command, or a running script binds it. */
  private boolean isCornerGestureAssigned(Corner corner, Kind kind) {
    return !edgeGesturesOff() && isGestureAssigned(cornerGestureId(corner, kind));
  }

  /** Returns the gesture of the taps {@code kind} in {@code corner}. */
  private static int cornerGestureId(Corner corner, Kind kind) {
    return switch (corner) {
      case TOP_LEFT ->
          switch (kind) {
            case TAP -> GestureManifold.GESTURE_CORNER_TOP_LEFT_TAP;
            case DOUBLE_TAP -> GestureManifold.GESTURE_CORNER_TOP_LEFT_DOUBLE_TAP;
            case TRIPLE_TAP -> GestureManifold.GESTURE_CORNER_TOP_LEFT_TRIPLE_TAP;
            case DOUBLE_TAP_AND_HOLD -> GestureManifold.GESTURE_CORNER_TOP_LEFT_DOUBLE_TAP_AND_HOLD;
            case TRIPLE_TAP_AND_HOLD -> GestureManifold.GESTURE_CORNER_TOP_LEFT_TRIPLE_TAP_AND_HOLD;
          };
      case TOP_RIGHT ->
          switch (kind) {
            case TAP -> GestureManifold.GESTURE_CORNER_TOP_RIGHT_TAP;
            case DOUBLE_TAP -> GestureManifold.GESTURE_CORNER_TOP_RIGHT_DOUBLE_TAP;
            case TRIPLE_TAP -> GestureManifold.GESTURE_CORNER_TOP_RIGHT_TRIPLE_TAP;
            case DOUBLE_TAP_AND_HOLD ->
                GestureManifold.GESTURE_CORNER_TOP_RIGHT_DOUBLE_TAP_AND_HOLD;
            case TRIPLE_TAP_AND_HOLD ->
                GestureManifold.GESTURE_CORNER_TOP_RIGHT_TRIPLE_TAP_AND_HOLD;
          };
      case BOTTOM_LEFT ->
          switch (kind) {
            case TAP -> GestureManifold.GESTURE_CORNER_BOTTOM_LEFT_TAP;
            case DOUBLE_TAP -> GestureManifold.GESTURE_CORNER_BOTTOM_LEFT_DOUBLE_TAP;
            case TRIPLE_TAP -> GestureManifold.GESTURE_CORNER_BOTTOM_LEFT_TRIPLE_TAP;
            case DOUBLE_TAP_AND_HOLD ->
                GestureManifold.GESTURE_CORNER_BOTTOM_LEFT_DOUBLE_TAP_AND_HOLD;
            case TRIPLE_TAP_AND_HOLD ->
                GestureManifold.GESTURE_CORNER_BOTTOM_LEFT_TRIPLE_TAP_AND_HOLD;
          };
      case BOTTOM_RIGHT ->
          switch (kind) {
            case TAP -> GestureManifold.GESTURE_CORNER_BOTTOM_RIGHT_TAP;
            case DOUBLE_TAP -> GestureManifold.GESTURE_CORNER_BOTTOM_RIGHT_DOUBLE_TAP;
            case TRIPLE_TAP -> GestureManifold.GESTURE_CORNER_BOTTOM_RIGHT_TRIPLE_TAP;
            case DOUBLE_TAP_AND_HOLD ->
                GestureManifold.GESTURE_CORNER_BOTTOM_RIGHT_DOUBLE_TAP_AND_HOLD;
            case TRIPLE_TAP_AND_HOLD ->
                GestureManifold.GESTURE_CORNER_BOTTOM_RIGHT_TRIPLE_TAP_AND_HOLD;
          };
    };
  }

  /**
   * Returns whether the gesture runs a command, for gesture matching. Each gesture is looked up
   * once in an interaction, and the app whose gestures apply is taken from the window list once,
   * as the taps of multi-finger gestures ask for many gestures at each lift.
   */
  private boolean isGestureAssignedForMatching(int gestureId) {
    int index = assignedThisInteraction.indexOfKey(gestureId);
    if (index >= 0) {
      return assignedThisInteraction.valueAt(index);
    }
    if (gestureAppThisInteraction == null) {
      gestureAppThisInteraction = AppGestures.appForGestures();
    }
    boolean assigned =
        AppGestures.withApp(gestureAppThisInteraction, () -> isGestureAssigned(gestureId))
            // A back-and-forth or angle swipe that makes a two-stroke swipe with a command is
            // matched, and the swipe it starts with waits for the lift, with or without a command
            // of its own.
            || twoStrokeSwipes.makesAssignedTwoStrokeSwipe(gestureId);
    assignedThisInteraction.put(gestureId, assigned);
    return assigned;
  }

  /**
   * Returns whether the swipe and hold {@code gestureId} runs after the finger lifts in the app of
   * this interaction, as the source of its command has it; see {@link SwipeHoldOnLift}.
   */
  private boolean isSwipeHoldOnLift(int gestureId) {
    int index = holdOnLiftThisInteraction.indexOfKey(gestureId);
    if (index >= 0) {
      return holdOnLiftThisInteraction.valueAt(index);
    }
    if (gestureAppThisInteraction == null) {
      gestureAppThisInteraction = AppGestures.appForGestures();
    }
    boolean onLift =
        AppGestures.withApp(
            gestureAppThisInteraction,
            () -> {
              GestureShortcutMapping mapping = service.getGestureShortcutMapping();
              return mapping != null
                  && SwipeHoldOnLift.isOn(
                      context, mapping.getActionSource(gestureId), mapping.getGestureKey(gestureId));
            });
    holdOnLiftThisInteraction.put(gestureId, onLift);
    return onLift;
  }

  /**
   * Returns whether moving the finger after the gesture {@code gestureId} ran before lifting
   * explores, in the app of this interaction, as the source of its command has it; see {@link
   * HeldTouchExplores}.
   */
  private boolean isHeldTouchExplores(int gestureId) {
    if (gestureAppThisInteraction == null) {
      gestureAppThisInteraction = AppGestures.appForGestures();
    }
    return AppGestures.withApp(
        gestureAppThisInteraction,
        () -> {
          GestureShortcutMapping mapping = service.getGestureShortcutMapping();
          return mapping == null
              ? HeldTouchExplores.isOn(context, null, null)
              : HeldTouchExplores.isOn(
                  context, mapping.getActionSource(gestureId), mapping.getGestureKey(gestureId));
        });
  }

  /**
   * Returns whether the gesture runs a command, is a gesture of Quick Tasks while they are on, a
   * running script binds it, or the gesture trainer or Perform gesture takes it.
   */
  private boolean isGestureAssigned(int gestureId) {
    GestureShortcutMapping mapping = service.getGestureShortcutMapping();
    return (mapping != null
            && (mapping.isAssigned(gestureId)
                || QuickTasks.takesGesture(mapping.getGestureKey(gestureId))))
        || Scripts.bindsGesture(gestureId)
        || GestureTrainerHooks.recognizes(gestureId);
  }

  private final EdgeSwipeTracker.Listener edgeSwipeListener =
      new EdgeSwipeTracker.Listener() {
        @Override
        public void onEdgeTouched(Edge edge) {
          @Nullable FeedbackController feedbackController = feedbackController();
          if (feedbackController != null) {
            feedbackController.playAuditory(R.raw.edge_gesture_bottom, /* eventId= */ null);
          }
        }

        @Override
        public void onEdgeSwipeStarted(Edge edge) {
          // No other gesture, touch exploration or passthrough for this touch.
          takeOverTouch();
        }

        @Override
        public void onEdgeSwipeStage(Edge edge, int stage, int previousStage) {
          // A slide along an edge has one stage and plays no edge sounds or vibrations.
          if (edge.getAlong()) {
            return;
          }
          speakEdgeCommand(edge, stage);
          @Nullable FeedbackController feedbackController = feedbackController();
          if (feedbackController == null) {
            return;
          }
          // Sliding back plays the sound of the place it is back at, with the slide back's
          // vibration.
          if (stage == 0) {
            feedbackController.playAuditoryWithoutHaptic(
                R.raw.edge_gesture_bottom, /* eventId= */ null);
            feedbackController.playHaptic(R.array.edge_swipe_cancel_pattern, /* eventId= */ null);
          } else if (stage < previousStage) {
            feedbackController.playAuditoryWithoutHaptic(
                R.raw.edge_gesture_middle, /* eventId= */ null);
            feedbackController.playHaptic(R.array.edge_swipe_back_pattern, /* eventId= */ null);
          } else if (stage == 1) {
            feedbackController.playAuditory(R.raw.edge_gesture_middle, /* eventId= */ null);
          } else {
            feedbackController.playAuditory(R.raw.edge_gesture_top, /* eventId= */ null);
          }
        }

        @Override
        public void onEdgeScroll(Edge edge) {
          if (GestureLog.getEnabled()) {
            Log.d(DEBUG_GESTURE_TAG, "Edge scroll " + edge.name() + ": passing the touch to the app");
          }
          stopHoldingTouchExplorationForEdgeSwipe();
          keepMonitorTouchExplore = false;
          requestTouchExplorationDelayed.cancel();
          requestDelegating("edgeScroll");
        }

        @Override
        public void onEdgeSwipeEnded(Edge edge, int stage) {
          // A command name still being looked up is not spoken.
          edgeSpeechStage++;
          if (stage == 0) {
            // Slid back to the edge, or a second finger landed: no gesture.
            return;
          }
          int gestureId = edgeGestureId(edge, stage);
          if (GestureLog.getEnabled()) {
            Log.d(
                DEBUG_GESTURE_TAG,
                "Gesture " + AccessibilityServiceCompatUtils.gestureIdToString(gestureId));
          }
          dispatchGestureToMainThread(
              new AccessibilityGestureEvent(gestureId, displayId, new ArrayList<MotionEvent>()));
        }

        @Override
        public void onEdgeMenuItem(MenuEdge edge, int item, int previousItem) {
          Pipeline.@Nullable FeedbackReturner feedback = service.getFeedbackReturner();
          if (feedback == null) {
            return;
          }
          boolean onItem = item != EdgeSwipeTracker.NO_ITEM;
          CharSequence text =
              onItem
                  ? touchEdgeMenu(edge).name(context, item)
                  : context.getString(R.string.radial_menu_cancel);
          feedback.returnFeedback(
              Performance.EVENT_ID_UNTRACKED,
              Feedback.speech(
                      text,
                      SpeakOptions.create()
                          .setQueueMode(SpeechController.QUEUE_MODE_INTERRUPT)
                          .setFlags(
                              FeedbackItem.FLAG_NO_HISTORY | FeedbackItem.FLAG_FORCE_FEEDBACK_ALL))
                  .sound(R.raw.tick)
                  .vibration(
                      onItem ? R.array.view_actionable_pattern : R.array.edge_swipe_cancel_pattern));
        }

        @Override
        public void onEdgeMenuEnded(MenuEdge edge, int item) {
          touchWithoutEdgeMenu = false;
          noteEdgeMenu(
              edge, item == EdgeSwipeTracker.NO_ITEM ? "ended away from its items" : "item chosen");
          EdgeMenus.Menu menu = touchEdgeMenu(edge);
          @Nullable String command = menu.command(item);
          EdgeMenus.@Nullable Submenu submenu = menu.submenu(item);
          touchEdgeMenus.clear();
          if (GestureTrainerHooks.isWaitingForAttempts()) {
            mainHandler.post(() -> GestureTrainerHooks.onEdgeMenuChoice(edge, item));
            return;
          }
          if (submenu != null) {
            MenuEdge shownOn = openEdgeSubmenus.open(edge, submenu);
            if (GestureLog.getEnabled()) {
              Log.d(
                  DEBUG_GESTURE_TAG,
                  "Edge menu " + edge.name() + ": submenu opened on " + shownOn.name());
            }
            speakEdgeMenuOn(shownOn, submenu);
            return;
          }
          if (command == null) {
            // Lifted away from the menu: back to the menu before.
            if (openEdgeSubmenus.back(edge)) {
              speakEdgeMenuOn(edge, openEdgeSubmenus.submenuOn(edge));
            }
            return;
          }
          openEdgeSubmenus.clear();
          if (GestureLog.getEnabled()) {
            Log.d(DEBUG_GESTURE_TAG, "Edge menu " + edge.name() + ": " + command);
          }
          mainHandler.post(
              () -> {
                // As for gestures: an open circle menu closes and the tutorial may take the
                // command, without running it.
                ListMenuManager menuManager = service.getMenuManager();
                if (menuManager != null && menuManager.consumeGestureForRadialMenu()) {
                  return;
                }
                if (TutorialHooks.onKeys(/* keys= */ null, command)) {
                  return;
                }
                service.performCommand(command);
              });
        }
      };

  /**
   * Says which menu {@code edge} now shows: {@code submenu}, or the edge's own menu for null, which
   * is said only while the edge is a menu.
   */
  private void speakEdgeMenuOn(MenuEdge edge, EdgeMenus.@Nullable Submenu submenu) {
    Pipeline.@Nullable FeedbackReturner feedback = service.getFeedbackReturner();
    if (feedback == null) {
      return;
    }
    CharSequence text;
    if (submenu != null) {
      text =
          context.getString(
              EdgeMenus.submenuOnEdgeText(edge),
              context.getString(R.string.template_radial_menu_submenu, submenu.getName()));
    } else if (ownEdgeMenu(edge).getSize() > 0) {
      text = context.getString(EdgeMenus.title(edge));
    } else {
      return;
    }
    feedback.returnFeedback(
        Performance.EVENT_ID_UNTRACKED,
        Feedback.speech(
                text,
                SpeakOptions.create()
                    .setQueueMode(SpeechController.QUEUE_MODE_INTERRUPT)
                    .setFlags(FeedbackItem.FLAG_NO_HISTORY | FeedbackItem.FLAG_FORCE_FEEDBACK_ALL))
            .vibration(R.array.view_actionable_pattern));
  }

  /**
   * With Speak command at each click on, speaks the name of the command that lifting at {@code
   * stage} of a slide from {@code edge} runs, interrupting the name of the stage before. Says
   * nothing at a stage without a command. The name is looked up away from the touch, and dropped
   * once the finger has reached another stage or lifted.
   */
  private void speakEdgeCommand(Edge edge, int stage) {
    int reached = ++edgeSpeechStage;
    if (stage == 0
        || !SharedPreferencesUtils.getBooleanPref(
            sharedPreferences,
            context.getResources(),
            R.string.pref_edge_speak_commands_key,
            R.bool.pref_edge_speak_commands_default)) {
      return;
    }
    @Nullable GestureShortcutMapping mapping = service.getGestureShortcutMapping();
    if (mapping == null) {
      return;
    }
    String action = mapping.getActionKeyFromGestureId(edgeGestureId(edge, stage));
    if (TextUtils.isEmpty(action)
        || TextUtils.equals(action, context.getString(R.string.shortcut_value_unassigned))) {
      return;
    }
    edgeSpeechExecutor.execute(
        () -> {
          String name = GestureShortcutMapping.getActionString(context, action);
          mainHandler.post(
              () -> {
                Pipeline.@Nullable FeedbackReturner feedback = service.getFeedbackReturner();
                if (reached != edgeSpeechStage || feedback == null || TextUtils.isEmpty(name)) {
                  return;
                }
                feedback.returnFeedback(
                    Performance.EVENT_ID_UNTRACKED,
                    Feedback.speech(
                        name,
                        SpeakOptions.create()
                            .setQueueMode(SpeechController.QUEUE_MODE_INTERRUPT)
                            .setFlags(
                                FeedbackItem.FLAG_NO_HISTORY
                                    | FeedbackItem.FLAG_FORCE_FEEDBACK_ALL)));
              });
        });
  }

  /** The service's feedback controller, or null before it is set up. */
  private @Nullable FeedbackController feedbackController() {
    try {
      return service.getFeedbackController();
    } catch (IllegalStateException e) {
      return null;
    }
  }

  /**
   * Passes the event to the two-finger scrub tracker. Returns true if the event belongs to a scrub,
   * so nothing else may handle it.
   *
   * <p>A scrub starts as a sideways two-finger movement, which is also how a horizontal scroll
   * starts, and the two can't be told apart until the fingers turn back. So the movement goes to the
   * app as a scroll as usual, and the scrub is still followed while the app scrolls. A scrub that
   * completes then performs its action, and the app keeps the rest of the drag.
   */
  private boolean handleScrub(MotionEvent event) {
    if (!scrubTracker.isScrubbed()
        && ((state != STATE_TOUCH_INTERACTING && state != STATE_DRAGGING)
            || !gestureDetector.isMultiFingerGesturesEnabled()
            || (event.getActionMasked() == ACTION_POINTER_DOWN
                && !isGestureAssigned(GESTURE_2_FINGER_SCRUB)))) {
      scrubTracker.clear();
      return false;
    }
    boolean scrubbed = scrubTracker.onMotionEvent(event);
    return scrubbed && state != STATE_DRAGGING;
  }

  private void onScrub() {
    takeOverTouch();
    rotationTracker.clear();
    if (GestureLog.getEnabled()) {
      Log.d(
          DEBUG_GESTURE_TAG,
          "Gesture " + AccessibilityServiceCompatUtils.gestureIdToString(GESTURE_2_FINGER_SCRUB));
    }
    dispatchGestureToMainThread(
        new AccessibilityGestureEvent(
            GESTURE_2_FINGER_SCRUB, displayId, new ArrayList<MotionEvent>()));
  }

  /**
   * Passes the event to the pinch tracker. Returns true if the event belongs to a pinch or spread,
   * so nothing else may handle it.
   */
  private boolean handlePinch(MotionEvent event) {
    if (!pinchTracker.isRecognized()
        && (state != STATE_TOUCH_INTERACTING || !gestureDetector.isMultiFingerGesturesEnabled())) {
      pinchTracker.clear();
      return false;
    }
    return pinchTracker.onMotionEvent(event);
  }

  /** Returns whether a pinch or spread with {@code fingerCount} fingers has an action. */
  private boolean isPinchCountInUse(int fingerCount) {
    return isGestureAssigned(pinchGestureId(fingerCount, /* spread= */ false))
        || isGestureAssigned(pinchGestureId(fingerCount, /* spread= */ true));
  }

  private static int pinchGestureId(int fingerCount, boolean spread) {
    return switch (fingerCount) {
      case 2 -> spread ? GESTURE_2_FINGER_SPREAD : GESTURE_2_FINGER_PINCH;
      case 3 -> spread ? GESTURE_3_FINGER_SPREAD : GESTURE_3_FINGER_PINCH;
      default -> spread ? GESTURE_4_FINGER_SPREAD : GESTURE_4_FINGER_PINCH;
    };
  }

  private void onPinch(int fingerCount, boolean spread) {
    takeOverTouch();
    rotationTracker.clear();
    scrubTracker.clear();
    int gestureId = pinchGestureId(fingerCount, spread);
    if (GestureLog.getEnabled()) {
      Log.d(
          DEBUG_GESTURE_TAG,
          "Gesture " + AccessibilityServiceCompatUtils.gestureIdToString(gestureId));
    }
    dispatchGestureToMainThread(
        new AccessibilityGestureEvent(gestureId, displayId, new ArrayList<MotionEvent>()));
  }

  /**
   * Makes the rest of the touch belong to a gesture that Backtalk recognizes while the fingers are
   * down, so that no gesture matcher, touch exploration or passthrough uses it.
   */
  private void takeOverTouch() {
    stopHoldingTouchExplorationForEdgeSwipe();
    clearCornerTaps();
    keepMonitorTouchExplore = false;
    requestTouchExplorationDelayed.cancel();
    gestureDetector.clear();
    // The matchers miss the rest of this touch, so a new touch in this interaction starts them
    // over.
    clearGestureDetectorOnNextDown = true;
    service.onGestureDetectionStarted();
  }

  private void onRotationStep(boolean clockwise) {
    int gestureId =
        clockwise ? GESTURE_2_FINGER_ROTATE_CLOCKWISE : GESTURE_2_FINGER_ROTATE_COUNTERCLOCKWISE;
    if (GestureLog.getEnabled()) {
      Log.d(
          DEBUG_GESTURE_TAG,
          "Gesture " + AccessibilityServiceCompatUtils.gestureIdToString(gestureId));
    }
    dispatchGestureToMainThread(
        new AccessibilityGestureEvent(gestureId, displayId, new ArrayList<MotionEvent>()));
  }

  /** Dispatch a gesture event to the main thread of the service, but do not clear state. */
  private void dispatchGestureToMainThread(AccessibilityGestureEvent gestureEvent) {
    twoStrokeSwipes.flush();
    postGesture(gestureEvent);
  }

  /** Whether [gestureId] is a one-finger swipe, straight or in two directions. */
  @VisibleForTesting
  static boolean isOneFingerSwipe(int gestureId) {
    return gestureId >= AccessibilityService.GESTURE_SWIPE_UP
        && gestureId <= AccessibilityService.GESTURE_SWIPE_DOWN_AND_RIGHT;
  }

  /**
   * Whether [gestureId] is a one-finger swipe in one, two or three directions, which a swipe and
   * hold isn't.
   */
  @VisibleForTesting
  static boolean isOneFingerSwipeOfAnyLength(int gestureId) {
    return isOneFingerSwipe(gestureId)
        || (gestureId <= GestureManifold.GESTURE_SWIPE_UP_AND_DOWN_AND_UP
            && gestureId >= GestureManifold.GESTURE_SWIPE_RIGHT_AND_LEFT_AND_RIGHT);
  }

  /** Runs a gesture on the main thread of the service. */
  private void postGesture(AccessibilityGestureEvent gestureEvent) {
    // The app whose gestures applied when the gesture was matched, read from the window list once
    // for the touch, so that running the gesture doesn't read it again.
    @Nullable String gestureApp = gestureAppThisInteraction;
    // A circle menu that the gesture opens opens where the gesture ended.
    float touchX = gestureTouchX;
    float touchY = gestureTouchY;
    mainHandler.post(
        () -> {
          Runnable run =
              () -> {
                TapToMoveFocus.onGesture(gestureEvent.getGestureId());
                if (isOneFingerSwipe(gestureEvent.getGestureId())) {
                  doubleTapAfterSwipe.onSwipe(
                      focusedNode == null ? null : focusedNode.unwrap(),
                      SystemClock.uptimeMillis());
                }
                if (gestureApp != null) {
                  boolean unused =
                      AppGestures.withApp(gestureApp, () -> service.onGesture(gestureEvent));
                } else {
                  boolean unused = service.onGesture(gestureEvent);
                }
              };
          if (Float.isNaN(touchX) || Float.isNaN(touchY)) {
            run.run();
          } else {
            RadialMenuController.runOpeningAt(touchX, touchY, run);
          }
        });
  }

  /**
   * Keeps where the touch of {@code event} is for {@link #postGesture}: the middle of its fingers
   * while as many are down as the touch has had at most, so that fingers lifting one at a time at
   * the end of a multi-finger gesture leave it in the middle of them.
   */
  private void trackGestureTouch(@Nullable MotionEvent event) {
    if (event == null) {
      return;
    }
    int action = event.getActionMasked();
    if (action == ACTION_DOWN) {
      gestureTouchFingers = 0;
    } else if (action == MotionEvent.ACTION_CANCEL) {
      return;
    }
    int fingers = event.getPointerCount();
    if (fingers < gestureTouchFingers) {
      return;
    }
    gestureTouchFingers = fingers;
    gestureTouchX = middle(event, -1, true);
    gestureTouchY = middle(event, -1, false);
  }

  @Override
  public void onGestureCancelled(int gestureId) {
    // A three-part swipe is matched after the one- and two-part swipes, which all fail at its lift:
    // touch exploration waits until it ends too, or it explores where the finger lifted.
    if (touchExploreGate.remove(gestureId)
        || GestureConfiguration.isThreeDirectionSwipe(gestureId)) {
      if (keepMonitorTouchExplore
          && touchExploreGate.isEmpty()
          && state == STATE_TOUCH_INTERACTING
          && !gestureDetector.isThreeDirectionSwipeStarted()) {
        keepMonitorTouchExplore = false;
        requestTouchExplorationDelayed.cancel();
        requestTouchExploration("onGestureCancelled");
      }
    }
  }

  @Override
  public void onGestureProcessing(int gestureId) {
    if (gestureId >= GESTURE_SWIPE_UP && gestureId <= GESTURE_SWIPE_DOWN_AND_RIGHT) {
      // A one-finger swipe moving its way: touch exploration waits until the swipe either starts
      // or runs out of time to, so that a swipe that starts slowly isn't explored.
      if (requestTouchExplorationDelayed.isPending() && !isLiftToType && !downOnKeyboard) {
        requestTouchExplorationDelayed.extendTo(
            GestureConfiguration.scaleSwipeStartThresholdMs(
                    swipeStartWindowMs - SWIPE_START_MARGIN_MS)
                + SWIPE_START_MARGIN_MS);
      }
      return;
    }
    if (gestureId != GESTURE_DOUBLE_TAP) {
      return;
    }
    if (singleTapWaiting) {
      // A tap in the single-tap zone runs the double-tap command if no second tap follows: it isn't
      // explored.
      requestTouchExplorationDelayed.cancel();
      return;
    }
    if (singleTapActivation()
        && !doubleTapAfterSwipe.onFirstTap(touchDownTimeMs)
        && !isLiftToType
        && !downOnKeyboard) {
      // No double tap waits for a second tap: the tap is explored as it lifts.
      requestTouchExplorationDelayed.cancel();
      requestTouchExploration("singleTapActivation");
      return;
    }
    // When the touch exploration timer is pending, it waits for a second tap; excluding the keyboard
    // keys with lift-to-type.
    if (requestTouchExplorationDelayed.isPending() && !isLiftToType && !downOnKeyboard) {
      requestTouchExplorationDelayed.postAt(liftTimeMs, tapExplorationDelayMs());
    }
  }

  /**
   * How long after a tap lifts it is explored. A second tap may come as late as the time between
   * taps after the first ends, as the tap matchers count it from the lift, so touch exploration
   * waits until then. Android ends the touch interaction the system double-tap timeout after the
   * lift, and drops a request for touch exploration that reaches it later, so the tap is explored
   * {@link #TAP_EXPLORE_END_MARGIN_MS} before then at the latest; with a longer time between taps,
   * a second tap within it still makes a double tap.
   */
  private static int tapExplorationDelayMs() {
    return Math.min(
        GestureConfiguration.getMultiTapCompletionTimeoutMs(),
        ViewConfiguration.getDoubleTapTimeout() - TAP_EXPLORE_END_MARGIN_MS);
  }

  @Override
  public void onGestureStarted(int gestureId) {
    gestureStarted = true;
    if ((gestureId >= GESTURE_SWIPE_UP && gestureId <= GESTURE_SWIPE_DOWN_AND_RIGHT)
        || GestureConfiguration.isThreeDirectionSwipe(gestureId)) {
      oneFingerSwipeStarted = true;
    } else if (gestureId != AccessibilityService.GESTURE_2_FINGER_SWIPE_UP
        && gestureId != AccessibilityService.GESTURE_2_FINGER_SWIPE_DOWN
        && gestureId != AccessibilityService.GESTURE_2_FINGER_SWIPE_LEFT
        && gestureId != AccessibilityService.GESTURE_2_FINGER_SWIPE_RIGHT
        && !GestureConfiguration.isTwoFingerAngle(gestureId)) {
      nonSwipeGestureStarted = true;
    }
    requestTouchExplorationDelayed.cancel();
    // The system will NOT send AccessibilityEvent TYPE_GESTURE_DETECTION_START and
    // TYPE_GESTURE_DETECTION_END when using TalkBack gesture detection. So the module has to
    // manually notify the service that gesture detection has been started.
    service.onGestureDetectionStarted();
    if (gestureId == GESTURE_DOUBLE_TAP) {
      stopSpeechForDoubleTap();
    }
  }

  public void setMultiFingerGesturesEnabled(boolean mode) {
    gestureDetector.setMultiFingerGesturesEnabled(mode);
  }

  public void setTwoFingerPassthroughEnabled(boolean mode) {
    twoFingerPassthroughSetting = mode;
    gestureDetector.setTwoFingerPassthroughEnabled(mode);
  }

  /**
   * At the first finger of a touch, gives two-finger swipes to SandFly while Quick Tasks with a
   * two-finger swipe are on, and back to the app otherwise, where Handle two-finger swipes in
   * SandFly is off.
   */
  private void applyTwoFingerPassthrough() {
    if (twoFingerPassthroughSetting) {
      gestureDetector.setTwoFingerPassthroughEnabled(!QuickTasks.takesTwoFingerSwipes());
    }
  }

  public void setServiceHandlesDoubleTap(boolean mode) {
    serviceHandlesDoubleTap = mode;
  }

  private void trackStateChangeRequest(int state, String caller) {
    CallerInfo newComer = new CallerInfo(state, caller, Thread.currentThread().getId());
    synchronized (callerInfos) {
      callerInfos.add(newComer);
    }
  }

  private IllegalStateException packExceptionWithCallerInfo(Exception e) {
    StringBuilder stringBuilder =
        new StringBuilder(
            String.format(
                "\nController's expected state: %s, , actual state: %s\n",
                TouchInteractionController.stateToString(state),
                TouchInteractionController.stateToString(controller.getState())));
    List<CallerInfo> callerList = new ArrayList<>(callerInfos);
    for (CallerInfo info : callerList) {
      stringBuilder.append(info).append("\n");
    }
    stringBuilder.append("\n");

    return new IllegalStateException(stringBuilder.toString(), e);
  }

  void requestTouchExploration(String caller) {
    if (moveFocusForTap(caller)) {
      return;
    }
    // Touch exploration is no second swipe.
    twoStrokeSwipes.flush();
    if (cornerTapTracker.isActive()) {
      // Corner taps keep the touch until they end.
      return;
    }
    if (holdTouchExplorationForEdgeSwipe()) {
      return;
    }
    if (gboardRoot != null && fingerDown && state == STATE_TOUCH_INTERACTING) {
      startExploringKeyboard(caller);
      return;
    }
    if (state == STATE_TOUCH_INTERACTING && startExploringWeb(caller)) {
      return;
    }
    if (stationaryTouch != StationaryTouch.NONE) {
      return;
    }
    // A second down in the same interaction clears Android's hover buffer. Until the finger
    // moves, a native request can leave the controller waiting for a state change.
    if (state == STATE_TOUCH_INTERACTING
        && continuedTouchWithoutMove
        && receivedPointerTracker.getReceivedPointerDownCount() <= 1
        && !isOnKeyboard(lastFingerX, lastFingerY)) {
      if (service.onStationaryContinuedTouch(displayId, lastFingerX, lastFingerY, !fingerDown)) {
        stationaryTouch = StationaryTouch.READ;
      } else if (fingerDown
          && KeyboardExploration.isOnAppWindow(service, windows(), lastFingerX, lastFingerY)) {
        // A miss does not put an event in Android's buffer. Requesting now can queue every
        // move until the interaction ends. The first move gives Android an event to explore.
        stationaryTouch = StationaryTouch.MISSED;
      }
      if (stationaryTouch != StationaryTouch.NONE) {
        clearGestureDetectorOnNextDown = true;
        return;
      }
    }
    requestAndroidTouchExploration(caller, /* tap= */ !fingerDown);
  }

  private void requestAndroidTouchExploration(String caller, boolean tap) {
    try {
      if (isStateTransitionAllowed()) {
        if (tap && state == STATE_TOUCH_INTERACTING) {
          // The finger lifted before touch exploration: the touch is a tap.
          service.onTapExploration();
          liftedExplorationRequested = true;
        }
        trackStateChangeRequest(STATE_TOUCH_EXPLORING, caller);
        // Motion events stop once touch exploration starts: where the finger is now finds the item
        // under it if the app's hover events find nothing.
        HoverlessWindows.onTouchExplorationRequested(lastFingerX, lastFingerY);
        touchExplorationModeFailureReporter.onRequestTouchExploration();
        controller.requestTouchExploration();
      }
    } catch (IllegalStateException e) {
      throw packExceptionWithCallerInfo(e);
    }
    stateChangeRequested = true;
  }

  /**
   * Explores a touch in a window with a web page here, from the touch's motion events, instead of
   * requesting touch exploration, whose hover events the page reports late, for another node, or
   * not at all: on the page by its browse buffer, and elsewhere in the window, such as on a
   * browser's toolbar, by the window's nodes. A tap whose finger already lifted touches what is
   * where it lifted. Returns false, leaving the touch to touch exploration, outside such windows.
   */
  private boolean startExploringWeb(String caller) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R
        || isOnKeyboard(lastFingerX, lastFingerY)
        || receivedPointerTracker.getReceivedPointerDownCount() > 1) {
      return false;
    }
    @Nullable AccessibilityWindowInfo window =
        KeyboardExploration.appWindowAt(service, windows(), lastFingerX, lastFingerY);
    if (window == null) {
      return false;
    }
    @Nullable BrowseBuffer buffer = BrowseBuffers.bufferIn(window);
    if (buffer == null || buffer.getSize() == 0) {
      return false;
    }
    @Nullable AccessibilityNodeInfo root = window.getRoot();
    twoStrokeSwipes.flush();
    keepMonitorTouchExplore = false;
    requestTouchExplorationDelayed.cancel();
    gestureDetector.clear();
    webBuffer = buffer;
    webWindowId = window.getId();
    webWindowRoot = root == null ? null : AccessibilityNodeInfoCompat.wrap(root);
    webTouchedYet = false;
    lastWebNode = null;
    lastWebNodeBounds.setEmpty();
    @Nullable AccessibilityNodeInfoCompat target = webTargetAt(lastFingerX, lastFingerY);
    if (!fingerDown) {
      LogUtils.v(LOG_TAG, "Web page window tapped, instead of %s: %s", caller, target);
      noteWebFocus(target);
      service.onWebItemTapped(target);
      clearGestureDetectorOnNextDown = true;
      endWebExploration();
      return true;
    }
    LogUtils.v(LOG_TAG, "Exploring the web page's window, instead of %s", caller);
    exploringWeb = true;
    touchWebTarget(target);
    return true;
  }

  private void exploreWeb(MotionEvent event) {
    switch (event.getActionMasked()) {
      case ACTION_MOVE -> {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
          return;
        }
        @Nullable AccessibilityWindowInfo window =
            KeyboardExploration.appWindowAt(service, windows(), lastFingerX, lastFingerY);
        if (window == null || window.getId() != webWindowId) {
          // Out of the window, such as onto the navigation bar: touch exploration finds what is
          // there.
          LogUtils.v(LOG_TAG, "The finger left the web page's window: touch exploration");
          endWebExploration();
          service.onKeyboardTouchLeft();
          requestTouchExploration("leftWebPageWindow");
          return;
        }
        touchWebTarget(webTargetAt(lastFingerX, lastFingerY));
      }
      // A second finger activates what the finger explores: split tap.
      case MotionEvent.ACTION_POINTER_DOWN -> {
        if (event.getPointerCount() == 2 && lastWebNode != null) {
          service.onKeyboardSplitTap();
        }
      }
      case MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
        if (event.getActionMasked() == MotionEvent.ACTION_UP) {
          service.onKeyboardTouchEnded();
        }
        endWebExploration();
      }
      default -> {}
    }
  }

  private void endWebExploration() {
    exploringWeb = false;
    webBuffer = null;
    webWindowRoot = null;
    lastWebNode = null;
  }

  /**
   * What the finger at {@code x}, {@code y} touches in the web page's window: the browse buffer's
   * item on the page, or the window's node elsewhere. Null for nothing.
   */
  private @Nullable AccessibilityNodeInfoCompat webTargetAt(float x, float y) {
    @Nullable BrowseBuffer buffer = webBuffer;
    if (buffer != null && buffer.contains(x, y)) {
      display.getRealSize(screenSize);
      int index = buffer.itemAt(x, y, singleTapDistancePx, screenSize.x, screenSize.y);
      return index < 0 ? null : buffer.getItems().get(index).getNode();
    }
    if (lastWebNode != null && lastWebNodeBounds.contains((int) x, (int) y)) {
      // Still on the node looked up last: no lookup, which reads the window's nodes.
      return lastWebNode;
    }
    @Nullable AccessibilityNodeInfoCompat root = webWindowRoot;
    return root == null ? null : KeyboardExploration.nodeUnder(root, x, y);
  }

  private void touchWebTarget(@Nullable AccessibilityNodeInfoCompat target) {
    if (webTouchedYet && Objects.equals(target, lastWebNode)) {
      return;
    }
    webTouchedYet = true;
    lastWebNode = target;
    lastWebNodeBounds.setEmpty();
    if (target == null) {
      // Empty space between the page's items.
      service.onWebNothingTouched();
      return;
    }
    @Nullable BrowseBuffer buffer = webBuffer;
    if (buffer == null || !buffer.contains(lastFingerX, lastFingerY)) {
      target.getBoundsInScreen(lastWebNodeBounds);
    }
    noteWebFocus(target);
    service.onKeyboardNodeTouched(target);
  }

  /** Notes {@code target} as browse mode's focused item if it is on the page. */
  private void noteWebFocus(@Nullable AccessibilityNodeInfoCompat target) {
    @Nullable BrowseBuffer buffer = webBuffer;
    BrowseBuffers.noteFocused(
        target != null && buffer != null && buffer.indexOf(target) >= 0 ? target : null);
  }

  /**
   * Explores a touch on Gboard here, from its motion events, instead of requesting touch
   * exploration, whose hover events don't find the characters of Gboard's popup on some phones.
   */
  private void startExploringKeyboard(String caller) {
    twoStrokeSwipes.flush();
    LogUtils.v(LOG_TAG, "Exploring the keyboard, instead of %s", caller);
    exploringKeyboard = true;
    keepMonitorTouchExplore = false;
    requestTouchExplorationDelayed.cancel();
    gestureDetector.clear();
    lastExploredNode = null;
    skipLookupsInLastExploredBounds = false;
    splitTappedKeyboard = false;
    // Gboard plays its own feedback for keys, such as its vibration, for touch exploration's hover.
    KeyboardHover.enter(lastFingerX, lastFingerY);
    exploreKeyboardAt(lastFingerX, lastFingerY);
  }

  private void exploreKeyboard(MotionEvent event) {
    switch (event.getActionMasked()) {
      case ACTION_MOVE -> {
        KeyboardHover.move(lastFingerX, lastFingerY);
        if (Math.hypot(lastFingerX - lastExploredX, lastFingerY - lastExploredY)
                >= KEYBOARD_EXPLORE_STEP_PX
            && !isOnLastExploredNode(lastFingerX, lastFingerY)) {
          exploreKeyboardAt(lastFingerX, lastFingerY);
        }
      }
      // A second finger types the explored key as it touches the screen: split tap.
      case MotionEvent.ACTION_POINTER_DOWN -> {
        if (event.getPointerCount() == 2 && lastExploredNode != null) {
          splitTappedKeyboard = true;
          // Typing the key can change the keyboard's layout under the finger, as ?123 does.
          skipLookupsInLastExploredBounds = false;
          service.onKeyboardSplitTap();
        }
      }
      case MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
        if (event.getActionMasked() == MotionEvent.ACTION_UP) {
          if (!splitTappedKeyboard && !enterSelectedPopupIcon()) {
            clickPopupKeyOnLift();
          }
          // The key is typed now: Android's touch-end event, which types it otherwise, comes later.
          LogUtils.d(
              LOG_TAG,
              "Gboard touch lifted at %d ms",
              SystemClock.uptimeMillis() - touchDownTimeMs);
          service.onKeyboardTouchEnded();
        }
        KeyboardHover.exit();
        exploringKeyboard = false;
        lastExploredNode = null;
        skipLookupsInLastExploredBounds = false;
      }
      default -> {}
    }
  }

  /**
   * Notes whether one finger is at the edge of the screen, where lifting it activates nothing. The
   * lift's own position counts, but the last move's is used if Android ends the touch before the
   * lift arrives. Motion events come only until touch exploration starts, and while Gboard is
   * explored without it; after that, the strip at the bottom of the screen reports the finger.
   */
  private void trackFingerAtScreenEdge(MotionEvent event) {
    int action = event.getActionMasked();
    if (action == ACTION_DOWN) {
      display.getRealSize(screenSize);
      setFingerAtScreenEdge(false);
    }
    if ((action != ACTION_DOWN && action != ACTION_MOVE && action != MotionEvent.ACTION_UP)
        || event.getPointerCount() != 1) {
      return;
    }
    float zone = pixelsPerCm * LIFT_CANCEL_ZONE_CM;
    float x = event.getX();
    float y = event.getY();
    boolean atEdge =
        screenSize.x > 0
            && screenSize.y > 0
            && (x < zone || y < zone || x > screenSize.x - zone || y > screenSize.y - zone);
    if (atEdge == fingerAtScreenEdge) {
      return;
    }
    setFingerAtScreenEdge(atEdge);
  }

  private void setFingerAtScreenEdge(boolean atEdge) {
    fingerAtScreenEdge = atEdge;
    service.setFingerAtScreenEdge(atEdge);
  }

  private void exploreKeyboardAt(float x, float y) {
    lastExploredX = x;
    lastExploredY = y;
    long lookupStartMs = SystemClock.uptimeMillis();
    // While Gboard's popup is open, a finger anywhere selects one of its characters.
    @Nullable AccessibilityNodeInfoCompat root = gboardRoot;
    @Nullable AccessibilityNodeInfoCompat node;
    if (gboardPopup != null) {
      node = KeyboardExploration.popupKeyAt(gboardPopupKeys(gboardPopup), x, y);
    } else if (root != null) {
      if (!KeyboardExploration.isOnWindow(service, displayId, root, x, y)) {
        stopExploringKeyboard();
        return;
      }
      node = KeyboardExploration.nodeUnder(root, x, y);
    } else {
      node = null;
    }
    if (node == null || node.equals(lastExploredNode)) {
      return;
    }
    if (lastExploredNode == null && node.isAccessibilityFocused()) {
      // Touching the key that has focus again, such as the key just typed, focuses it again, with
      // the sound of focusing it; touch exploration plays that sound for the app's hover event.
      node.performAction(AccessibilityNodeInfoCompat.ACTION_CLEAR_ACCESSIBILITY_FOCUS);
      node.refresh();
    }
    lastExploredNode = node;
    LogUtils.d(
        LOG_TAG,
        "Gboard key %s at %d ms of the touch, found in %d ms",
        node.getContentDescription(),
        lookupStartMs - touchDownTimeMs,
        SystemClock.uptimeMillis() - lookupStartMs);
    // A node with children, such as a row found in a gap between its keys, can have a key under
    // the finger as it moves.
    skipLookupsInLastExploredBounds = node.getChildCount() == 0;
    node.getBoundsInScreen(lastExploredBounds);
    // A split tap typed the key explored before; this one is typed on lift.
    splitTappedKeyboard = false;
    service.onKeyboardNodeTouched(node);
  }

  /**
   * Hands a touch explored on Gboard to touch exploration once the finger leaves the keyboard, with
   * no popup open, so that it explores the app and the rest of the screen. The key touched last is
   * forgotten, so lifting the finger off the keyboard types nothing.
   */
  private void stopExploringKeyboard() {
    LogUtils.v(LOG_TAG, "The finger left the keyboard: touch exploration");
    KeyboardHover.exit();
    exploringKeyboard = false;
    gboardRoot = null;
    lastExploredNode = null;
    skipLookupsInLastExploredBounds = false;
    service.onKeyboardTouchLeft();
    requestTouchExploration("stopExploringKeyboard");
  }

  /**
   * Returns whether {@code x}, {@code y} is on the node explored last, which the same lookup would
   * find again. A finger moving within a key is not looked up again, since each lookup copies the
   * nodes on the way to the key.
   */
  private boolean isOnLastExploredNode(float x, float y) {
    return skipLookupsInLastExploredBounds
        && lastExploredNode != null
        && lastExploredBounds.contains((int) x, (int) y);
  }

  /**
   * Returns the characters of {@code popup}, fetched on the first lookup after it opened, and again
   * on later lookups while it has none, up to {@link #MAX_GBOARD_POPUP_FETCHES} times.
   */
  private List<AccessibilityNodeInfoCompat> gboardPopupKeys(AccessibilityNodeInfoCompat popup) {
    if (gboardPopupKeys.isEmpty() && gboardPopupFetches < MAX_GBOARD_POPUP_FETCHES) {
      gboardPopupFetches++;
      gboardPopupKeys = KeyboardExploration.popupKeys(popup);
    }
    return gboardPopupKeys;
  }

  /**
   * Notes that Gboard opened {@code pane}. A pane narrower than Gboard's window, such as the popup
   * of alternative characters, is a popup; the keyboard's own layouts are panes too, as wide as the
   * window.
   */
  public void onGboardPaneOpened(AccessibilityNodeInfoCompat pane) {
    if (!exploringKeyboard) {
      return;
    }
    // A pane over the keyboard, or a new layout, can be under the finger now.
    skipLookupsInLastExploredBounds = false;
    int windowWidth = gboardWindowWidth(pane);
    if (windowWidth < 0) {
      return;
    }
    Rect paneBounds = new Rect();
    pane.getBoundsInScreen(paneBounds);
    if (paneBounds.width() < windowWidth) {
      GboardPopupNotes.onPopupFound("pane event");
      openGboardPopup(pane);
      // The character the finger selects is said at once, before the finger moves.
      exploreKeyboardAt(lastFingerX, lastFingerY);
    }
  }

  /**
   * Notes Gboard's own hover enter {@code event}, not one for the hover SandFly sends it. Gboard
   * sends one for the character it selects when its popup of alternative characters opens, and
   * some versions, such as Gboard beta, send no pane event for the popup: a hover on a key away
   * from the finger, in a container narrower than Gboard's window, opens the popup here. Gboard's
   * hover focuses the character it selected, which stays selected until the finger moves.
   */
  public void onGboardHoverEntered(AccessibilityEvent event) {
    if (!exploringKeyboard
        || gboardPopup != null
        || event.getEventTime() < touchDownTimeMs
        || !KeyboardExploration.isGboardPackage(event.getPackageName())) {
      return;
    }
    @Nullable AccessibilityNodeInfoCompat key = AccessibilityEventUtils.sourceCompat(event);
    if (key == null) {
      return;
    }
    int windowWidth = gboardWindowWidth(key);
    if (windowWidth < 0) {
      return;
    }
    @Nullable AccessibilityNodeInfoCompat popup =
        KeyboardExploration.popupOfKey(
            key, lastExploredNode, windowWidth, lastFingerX, lastFingerY);
    if (popup == null) {
      String ancestors = KeyboardExploration.describeAncestors(key);
      LogUtils.d(
          LOG_TAG,
          "No popup found from Gboard's hover on %s: %s",
          key.getContentDescription(),
          ancestors);
      GboardPopupNotes.onNoPopupFound(ancestors);
      return;
    }
    GboardPopupNotes.onPopupFound("hover");
    LogUtils.d(LOG_TAG, "Gboard's popup found from its hover on %s", key.getContentDescription());
    openGboardPopup(popup);
    lastExploredNode = key;
    lastExploredX = lastFingerX;
    lastExploredY = lastFingerY;
    key.getBoundsInScreen(lastExploredBounds);
    skipLookupsInLastExploredBounds = false;
    splitTappedKeyboard = false;
  }

  /**
   * Notes Gboard's announcement {@code event} made during a touch, such as when its popup of
   * alternative characters opens, for problem reports.
   */
  public void onGboardAnnouncement(AccessibilityEvent event) {
    if (!KeyboardExploration.isGboardPackage(event.getPackageName())) {
      return;
    }
    GboardPopupNotes.onAnnouncementDuringTouch(
        KeyboardExploration.versionName(service, event.getPackageName().toString()),
        typingMethod,
        exploringKeyboard,
        gboardPopup != null);
  }

  /** Returns the width of the window {@code node} is in, or -1 if it has none. */
  private static int gboardWindowWidth(AccessibilityNodeInfoCompat node) {
    @Nullable AccessibilityWindowInfoCompat window = AccessibilityNodeInfoUtils.getWindow(node);
    if (window == null) {
      return -1;
    }
    Rect windowBounds = new Rect();
    window.getBoundsInScreen(windowBounds);
    return windowBounds.width();
  }

  /** Selects characters among those of {@code popup} for the rest of the touch. */
  private void openGboardPopup(AccessibilityNodeInfoCompat popup) {
    gboardPopup = popup;
    gboardPopupKeys = ImmutableList.of();
    gboardPopupFetches = 0;
  }

  /** Returns whether {@code node} is in the popup Gboard opened during this touch. */
  private boolean isInGboardPopup(AccessibilityNodeInfoCompat node) {
    @Nullable AccessibilityNodeInfoCompat popup = gboardPopup;
    if (popup == null) {
      return false;
    }
    @Nullable AccessibilityNodeInfoCompat ancestor = node;
    for (int level = 0; ancestor != null && level < 6; level++) {
      if (ancestor.equals(popup)) {
        return true;
      }
      ancestor = ancestor.getParent();
    }
    return false;
  }

  /**
   * Enters the icon of Gboard's popup that the finger lifts with, such as the Emoji button in the
   * popup of Enter, when Gboard has selected it. Gboard makes the icon it selects not clickable, and
   * a click of the key that was long-pressed enters the selected icon. Returns false for anything
   * else, which is typed by a click of its own.
   */
  private boolean enterSelectedPopupIcon() {
    @Nullable AccessibilityNodeInfoCompat node = lastExploredNode;
    if (node == null || fingerAtScreenEdge || !isInGboardPopup(node)) {
      return false;
    }
    node.refresh();
    return !AccessibilityNodeInfoUtils.isClickable(node) && service.clickLongPressedKey();
  }

  /**
   * Types the character of Gboard's popup that the finger lifts with, as Gboard does, which closes
   * the popup. The Lift to type typing method types only text entry keys, which the popup's
   * characters aren't; the other methods type them on lift themselves.
   */
  private void clickPopupKeyOnLift() {
    @Nullable AccessibilityNodeInfoCompat node = lastExploredNode;
    if (node == null
        || fingerAtScreenEdge
        || !isInGboardPopup(node)
        || typingMethod != FocusProcessorForTapAndTouchExploration.LIFT_TO_TYPE
        || Role.getRole(node) == Role.ROLE_TEXT_ENTRY_KEY
        || !AccessibilityNodeInfoUtils.isClickable(node)) {
      return;
    }
    LogUtils.v(LOG_TAG, "Typing the popup character %s", node.getContentDescription());
    node.performAction(AccessibilityNodeInfoCompat.ACTION_CLICK);
  }

  protected void requestDragging(int pointerId, String caller) {
    LogUtils.v(LOG_TAG, "requestDragging");
    try {
      if (isStateTransitionAllowed()) {
        trackStateChangeRequest(STATE_DRAGGING, caller);
        controller.requestDragging(pointerId);
      }
      gestureDetector.clear();

    } catch (IllegalStateException e) {
      throw packExceptionWithCallerInfo(e);
    }
    stateChangeRequested = true;
  }

  protected void requestDelegating(String caller) {
    LogUtils.v(LOG_TAG, "requestDelegating");
    try {
      if (isStateTransitionAllowed()) {
        trackStateChangeRequest(STATE_DELEGATING, caller);
        controller.requestDelegating();
      }
      gestureDetector.clear();
    } catch (IllegalStateException e) {
      throw packExceptionWithCallerInfo(e);
    }
    stateChangeRequested = true;
  }

  private boolean shouldPerformGestureDetection() {
    if (this.state == STATE_TOUCH_INTERACTING || this.state == STATE_TOUCH_EXPLORING) {
      return true;
    }
    return false;
  }

  private boolean shouldReceiveQueuedMotionEvents() {
    if (this.state == STATE_TOUCH_INTERACTING || this.state == STATE_DRAGGING) {
      return true;
    } else {
      return false;
    }
  }

  /** As the controller does not allow to change state in some situations, check it in advance. */
  private boolean isStateTransitionAllowed() {
    if (!stateInActive) {
      LogUtils.w(LOG_TAG, "isStateTransitionAllowed-state is inactive.");
      return false;
    }
    int controllerState = controller.getState();
    return controllerState != STATE_DELEGATING && controllerState != STATE_TOUCH_EXPLORING;
  }

  /**
   * How long the windows read for touches are used at most, in case Android doesn't report a
   * change.
   */
  private static final long WINDOWS_CACHE_MAX_AGE_MS = 5_000;

  /** No window: window IDs are not negative. */
  private static final int NO_WINDOW_ID = -1;

  /** How long after the Longest one-finger tap time touch exploration of a held finger starts. */
  private static final int LONG_TAP_EXPLORE_MARGIN_MS = 20;

  // Below this Focus delay, a swipe may not reach the touch slop before touch exploration starts,
  // so a movement of EARLY_SWIPE_MOVE_CM already waits for the swipe.
  private static final int SHORTEST_SLOP_SAFE_FOCUS_DELAY_MS = 50;
  // Focus delays below this, in applied milliseconds, turn on Single-tap to activate when chosen.
  // From this delay on, a tap in the single-tap zone waits for a second tap.
  private static final int SINGLE_TAP_FOCUS_DELAY_MS = 100;
  // How long after the gesture matchers stop waiting for another tap a tap in the single-tap zone
  // runs the double-tap command, so that a double tap they complete then comes first.
  private static final int SINGLE_TAP_WAIT_MARGIN_MS = 30;
  // How long after touch exploration of a tap starts the focus event of an item it finds is
  // expected to have come.
  private static final int FOCUS_EVENT_WAIT_MS = 150;
  private static final float EARLY_SWIPE_MOVE_CM = 0.04f;

  private final SwipeReportDelay swipeReportDelay = new SwipeReportDelay();

  // When this touch's finger was first reported away from where it went down, in ms after the
  // down, or -1 before that.
  private long firstMoveMs = -1;

  /**
   * How long before Android ends the touch interaction of a tap its touch exploration is requested
   * at the latest, so that the request reaches Android before then.
   */
  private static final int TAP_EXPLORE_END_MARGIN_MS = 50;

  private class RequestTouchExplorationDelayed implements Runnable {
    private final int mDelay;
    // When the timer counts from, and when it runs out, in SystemClock.uptimeMillis() time.
    private long baseTime;
    private long deadline;
    private long startTime;
    @Nullable private TimerAction timerAction;

    enum PostTimerClass {
      LEGACY,
      IME,
      NON_IME
    }

    PostTimerClass postTimerClass;

    public RequestTouchExplorationDelayed(int delay) {
      mDelay = delay;
    }

    public void cancel() {
      mainHandler.removeCallbacks(this);
    }

    /**
     * Starts the touch exploration delay of a touch whose finger went down at {@code downTime}, in
     * {@link SystemClock#uptimeMillis()} time. It counts from then, rather than from when the main
     * thread handled the finger down, so that time spent waiting for the main thread is not added to
     * the delay.
     */
    public void post(long downTime) {
      startTime = downTime;
      if (typingFocusTimeout || touchFocusTimeout) {
        if (isLiftToType || downOnKeyboard) {
          postTimerClass = typingFocusTimeout ? PostTimerClass.IME : PostTimerClass.LEGACY;
        } else {
          postTimerClass = touchFocusTimeout ? PostTimerClass.NON_IME : PostTimerClass.LEGACY;
        }
      } else {
        postTimerClass = PostTimerClass.LEGACY;
      }
      int actualDelay =
          switch (postTimerClass) {
            case LEGACY -> mDelay;
            case IME -> typingFocusUserIntentTimeout;
            case NON_IME -> touchFocusUserIntentTimeout;
          };
      int longTapMs = GestureConfiguration.getLongOneFingerTapTimeMs();
      if (longTapMs > 0 && postTimerClass != PostTimerClass.IME) {
        // With Longest one-finger tap set, a tap that long is still a tap of a double tap: touch
        // exploration, which stops the gesture matchers, waits until it can no longer be one.
        actualDelay = Math.max(actualDelay, longTapMs + LONG_TAP_EXPLORE_MARGIN_MS);
      }
      if (postTimerClass == PostTimerClass.IME) {
        timerAction =
            switch (typingFocusUserIntentTimeout) {
              case 100 -> TOUCH_EXPLORE_DELAY_TYPING_100;
              case 150 -> TOUCH_EXPLORE_DELAY_TYPING_150;
              case 200 -> TOUCH_EXPLORE_DELAY_TYPING_200;
              case 250 -> TOUCH_EXPLORE_DELAY_TYPING_250;
              default -> TOUCH_EXPLORE_DELAY_TYPING_250;
            };
      } else if (postTimerClass == PostTimerClass.NON_IME) {
        timerAction =
            switch (touchFocusUserIntentTimeout) {
              case 10, 25, 50, 100 -> TOUCH_EXPLORE_DELAY_100;
              case 150 -> TOUCH_EXPLORE_DELAY_150;
              case 200 -> TOUCH_EXPLORE_DELAY_200;
              case 250 -> TOUCH_EXPLORE_DELAY_250;
              default -> TOUCH_EXPLORE_DELAY_250;
            };
      } else {
        timerAction = TOUCH_EXPLORE_DELAY_250;
      }
      if (postTimerClass == PostTimerClass.NON_IME
          && actualDelay <= SHORTEST_SLOP_SAFE_FOCUS_DELAY_MS) {
        // A delay shorter than this touch screen takes to report a swipe's first movement would
        // explore swipes: it waits that long, which the swipes recognized show.
        actualDelay = Math.max(actualDelay, swipeReportDelay.floorMs());
      }
      postAt(startTime, actualDelay);
    }

    /**
     * Runs the timer {@code delayMs} after {@code baseTime}, in {@link SystemClock#uptimeMillis()}
     * time, or at once if that has passed, unless the touch was passed on late: see {@link
     * LateTouchTimers}.
     */
    public void postAt(long baseTime, int delayMs) {
      mainHandler.removeCallbacks(this);
      this.baseTime = baseTime;
      deadline = baseTime + delayMs;
      mainHandler.postAtTime(this, lateTouchTimers.runTime(deadline));
    }

    /** Fires no sooner than [totalMs] after the time it counts from. */
    public void extendTo(int totalMs) {
      long extended = baseTime + totalMs;
      if (extended <= deadline) {
        return;
      }
      mainHandler.removeCallbacks(this);
      deadline = extended;
      mainHandler.postAtTime(this, lateTouchTimers.runTime(deadline));
    }

    public int remainingTime() {
      return (int) (deadline - SystemClock.uptimeMillis());
    }

    public boolean isPending() {
      return mainHandler.hasCallbacks(this);
    }

    @Override
    public void run() {
      if (timerAction != null) {
        primesController.recordDuration(timerAction, startTime, SystemClock.uptimeMillis());
      }
      requestTouchExploration("RequestTouchExplorationDelayed");
      int savedTimeMs = (int) (SystemClock.uptimeMillis() - baseTime);
      if (savedTimeMs > 0) {
        logger.logAnalyticsEvent(
            new GestureManifold.TapToTouchExploreAnalyticsEvent(
                EVENT_TAP_TO_TOUCH_EXPLORE, GESTURE_TOUCH_EXPLORE, savedTimeMs));
      }
    }
  }
}
