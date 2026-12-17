package io.github.aaron_gh.sandfly.screenreader.actor;

import android.os.SystemClock;
import android.view.accessibility.AccessibilityNodeInfo;
import androidx.annotation.VisibleForTesting;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import io.github.aaron_gh.sandfly.screenreader.Feedback.NodeAction;
import io.github.aaron_gh.sandfly.screenreader.R;
import io.github.aaron_gh.sandfly.screenreader.compositor.ClickFeedback;
import io.github.aaron_gh.sandfly.screenreader.compositor.EarlyFocusSpeech;
import io.github.aaron_gh.sandfly.screenreader.compositor.PreparedFocusSpeech;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.TraversalTreeCache;
import io.github.aaron_gh.sandfly.screenreader.soundthemes.EventSounds;
import io.github.aaron_gh.sandfly.utils.AccessibilityNode;
import io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoUtils;
import io.github.aaron_gh.sandfly.utils.Performance;
import io.github.aaron_gh.sandfly.utils.Performance.EventId;
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils;
import org.checkerframework.checker.nullness.qual.NonNull;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.checkerframework.checker.nullness.qual.Nullable;

/** Node action performer. */
public class NodeActionPerformer {

  private static final String TAG = "NodeActionPerformer";

  private @Nullable NodeActionRecord actionRecord = null;
  private final @Nullable ClickFeedback clickFeedback;

  public NodeActionPerformer() {
    this(null);
  }

  /** {@code clickFeedback} gives the feedback for the clicks sent, or null for the app's events. */
  public NodeActionPerformer(@Nullable ClickFeedback clickFeedback) {
    this.clickFeedback = clickFeedback;
  }

  /**
   * Sends clicks on keyboard keys, one at a time and in order. A keyboard answers a click by asking
   * the text field about its text. When the field is in one of Backtalk's own windows, such as a
   * settings screen, it answers on Backtalk's main thread, so a click sent from the main thread
   * waited for the keyboard while the keyboard waited for it, until both timed out.
   */
  private static final ExecutorService keyClicks =
      Executors.newSingleThreadExecutor(
          runnable -> {
            Thread thread = new Thread(runnable, "SandFlyKeyClicks");
            thread.setDaemon(true);
            return thread;
          });

  /** Creates node-action-record. */
  public static class NodeActionRecord {
    public final int actionId;
    private final AccessibilityNode targetNode;
    // SystemClock.uptimeMillis(), used to compare with AccessibilityEvent.getEventTime().
    public final long actionTime;

    public NodeActionRecord(int actionId, @NonNull AccessibilityNode targetNode, long actionTime) {
      this.actionId = actionId;
      this.targetNode = targetNode;
      this.actionTime = actionTime;
    }

    public boolean actionedNodeMatches(AccessibilityNodeInfo node) {
      return targetNode.equalTo(node);
    }
  }

  ///////////////////////////////////////////////////////////////////////////////////////
  // Read-only interface

  /** Limited read-only interface to pull state data. */
  public class StateReader {
    public NodeActionRecord getNodeActionRecord() {
      return NodeActionPerformer.this.actionRecord;
    }
  }

  /** Read-only interface for pulling state data. */
  public final StateReader stateReader = new StateReader();

  ///////////////////////////////////////////////////////////////////////////////////////
  // Methods

  public boolean performAction(@NonNull NodeAction nodeAction, @Nullable EventId eventId) {
    LogUtils.d(TAG, "perform Action, nodeAction = %s", nodeAction);
    AccessibilityNode nodeActionTarget = nodeAction.target();
    boolean success = true;
    if (nodeActionTarget != null) {
      TraversalTreeCache.onNodeAction(nodeAction.actionId());
      PreparedFocusSpeech.onNodeAction(nodeAction.actionId());
      EarlyFocusSpeech.onNodeAction(nodeAction.actionId());
      long time = SystemClock.uptimeMillis();
      if (nodeAction.actionId() == AccessibilityNodeInfoCompat.ACTION_CLICK
          && AccessibilityNodeInfoUtils.isKeyboard(nodeActionTarget.getCompat())) {
        setNodeActionRecord(new NodeActionRecord(nodeAction.actionId(), nodeActionTarget, time));
        keyClicks.execute(
            () -> {
              if (!nodeActionTarget.performAction(
                  nodeAction.actionId(), nodeAction.args(), eventId)) {
                LogUtils.w(TAG, "The keyboard did not take the click on %s", nodeActionTarget);
              }
            });
        return true;
      }
      if (clickFeedback != null
          && nodeAction.actionId() == AccessibilityNodeInfoCompat.ACTION_CLICK) {
        success =
            clickFeedback.click(
                nodeActionTarget.getCompat(),
                eventId,
                () ->
                    nodeActionTarget.performAction(
                        nodeAction.actionId(), nodeAction.args(), eventId));
      } else {
        success = nodeActionTarget.performAction(nodeAction.actionId(), nodeAction.args(), eventId);
      }
      Performance.getInstance()
          .onAccessibilityActionPerformed(
              eventId, nodeAction.actionId(), time, success, nodeActionTarget);
      if (success) {
        setNodeActionRecord(new NodeActionRecord(nodeAction.actionId(), nodeActionTarget, time));
        playStateSound(nodeAction.actionId());
      }
    }
    return success;
  }

  /**
   * Plays the Expanded or Collapsed sound for an item that the action expanded or collapsed, such
   * as a notification with Expand in the actions menu. The app sends no click event for it, which
   * would play the sound.
   */
  @VisibleForTesting
  static void playStateSound(int actionId) {
    if (actionId == AccessibilityNodeInfoCompat.ACTION_EXPAND) {
      EventSounds.play(R.id.item_expanded);
    } else if (actionId == AccessibilityNodeInfoCompat.ACTION_COLLAPSE) {
      EventSounds.play(R.id.item_collapsed);
    }
  }

  private void setNodeActionRecord(NodeActionRecord record) {
    actionRecord = record;
  }
}
