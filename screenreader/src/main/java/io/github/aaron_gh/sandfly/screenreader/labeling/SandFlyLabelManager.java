/*
 * Copyright (C) 2022 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package io.github.aaron_gh.sandfly.screenreader.labeling;

import android.content.Context;
import android.os.Looper;
import android.text.TextUtils;
import android.view.accessibility.AccessibilityEvent;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import io.github.aaron_gh.sandfly.utils.AccessibilityEventListener;
import io.github.aaron_gh.sandfly.utils.AccessibilityEventUtils;
import io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoUtils;
import io.github.aaron_gh.sandfly.utils.Filter;
import io.github.aaron_gh.sandfly.utils.Performance.EventId;
import io.github.aaron_gh.sandfly.utils.Role;
import io.github.aaron_gh.sandfly.utils.labeling.Label;
import io.github.aaron_gh.sandfly.utils.labeling.LabelManager;
import java.util.LinkedHashMap;
import java.util.Map;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * Abstract controller for detecting unlabeled views and managing custom labels for them.
 *
 * <p>The former requires to keep track of the most recent accessibility focus event.
 */
public abstract class SandFlyLabelManager implements LabelManager, AccessibilityEventListener {
  /** Path keys kept for the nodes asked for most recently, as {@link NodePathKey#of}. */
  private static final int PATH_KEY_CACHE_SIZE = 32;

  /** Stands for a node without a path key in {@link #pathKeys}. */
  private static final String NO_KEY = "";

  /**
   * Events after which nodes can be at other positions, so path keys are computed again: a new
   * window or screen, a scroll, which reuses views for other rows, and changes of a subtree.
   */
  private static final int POSITION_CHANGE_EVENTS =
      AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED
          | AccessibilityEvent.TYPE_WINDOWS_CHANGED
          | AccessibilityEvent.TYPE_VIEW_SCROLLED
          | AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED;

  private boolean hasFocusedEventText = false;

  /** The path keys of nodes, used and changed on the main thread only. */
  private final Map<AccessibilityNodeInfoCompat, String> pathKeys =
      new LinkedHashMap<AccessibilityNodeInfoCompat, String>(
          PATH_KEY_CACHE_SIZE, 0.75f, /* accessOrder= */ true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<AccessibilityNodeInfoCompat, String> eldest) {
          return size() > PATH_KEY_CACHE_SIZE;
        }
      };

  @Override
  public int getEventTypes() {
    return AccessibilityEvent.TYPE_VIEW_ACCESSIBILITY_FOCUSED | POSITION_CHANGE_EVENTS;
  }

  @Override
  public void onAccessibilityEvent(AccessibilityEvent event, EventId eventId) {
    if (event.getEventType() == AccessibilityEvent.TYPE_VIEW_ACCESSIBILITY_FOCUSED) {
      hasFocusedEventText =
          !TextUtils.isEmpty(AccessibilityEventUtils.getEventTextOrDescription(event));
      return;
    }
    if (pathKeys.isEmpty()) {
      return;
    }
    if (event.getEventType() == AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED) {
      int types = event.getContentChangeTypes();
      // Changes of text, descriptions and states leave nodes where they are.
      if (types != AccessibilityEvent.CONTENT_CHANGE_TYPE_UNDEFINED
          && (types & AccessibilityEvent.CONTENT_CHANGE_TYPE_SUBTREE) == 0) {
        return;
      }
    }
    pathKeys.clear();
  }

  /**
   * Returns the custom label of {@code node}: by its view ID, or for a node without one, by its
   * path key ({@link NodePathKey}). The path is computed only for apps with labels kept by path,
   * and kept until nodes may have moved.
   */
  @Override
  public @Nullable Label getLabelForNode(@Nullable AccessibilityNodeInfoCompat node) {
    if (node == null) {
      return null;
    }
    @Nullable String resourceName = node.getViewIdResourceName();
    if (resourceName != null) {
      return getLabelForViewIdFromCache(resourceName);
    }
    @Nullable CharSequence packageName = node.getPackageName();
    if (packageName == null || !hasPathLabels(packageName.toString())) {
      return null;
    }
    @Nullable String key = pathKeyOf(node);
    return key == null
        ? null
        : getLabelForViewIdFromCache(NodePathKey.resourceName(packageName, key));
  }

  /** Returns the path key of {@code node}, from the cache when it was computed before. */
  protected @Nullable String pathKeyOf(AccessibilityNodeInfoCompat node) {
    if (Looper.myLooper() != Looper.getMainLooper()) {
      return null;
    }
    @Nullable String cached = pathKeys.get(node);
    if (cached != null) {
      return cached.isEmpty() ? null : cached;
    }
    @Nullable String key = NodePathKey.of(node);
    pathKeys.put(node, key == null ? NO_KEY : key);
    return key;
  }

  /** Whether labels kept by path ({@link NodePathKey}) exist for {@code packageName}. */
  protected boolean hasPathLabels(String packageName) {
    return false;
  }

  /**
   * Returns the resource name under which a label for {@code node} is kept: its view ID, or for a
   * node without one, the package and path key ({@link NodePathKey}). Null when neither is known.
   */
  public static @Nullable String labelResourceName(@Nullable AccessibilityNodeInfoCompat node) {
    if (node == null) {
      return null;
    }
    @Nullable String resourceName = node.getViewIdResourceName();
    if (resourceName != null) {
      return resourceName;
    }
    @Nullable CharSequence packageName = node.getPackageName();
    if (packageName == null) {
      return null;
    }
    @Nullable String key = NodePathKey.of(node);
    return key == null ? null : NodePathKey.resourceName(packageName, key);
  }

  /**
   * Returns whether the given node is missing a label.
   *
   * <p>To be called from the read-only state reader interface.
   */
  protected boolean needsLabel(@Nullable AccessibilityNodeInfoCompat node) {
    if (node == null) {
      return false;
    }

    // Spoken words can come from accessibility event text or content description, like the focus is
    // on ViewGroup that includes several non-focusable views.
    if (hasFocusedEventText
        && (Role.getRole(node) == Role.ROLE_VIEW_GROUP
            || Role.getRole(node) == Role.ROLE_SCROLL_VIEW
            || Role.getRole(node) == Role.ROLE_HORIZONTAL_SCROLL_VIEW)) {
      return false;
    }

    // REFERTO. ImageView without content description, which isn't focusable and in a
    // actionable ViewGroup, can't be labelled because it is not in the accessibility node tree but
    // in the hierarchy viewer. The actionable ViewGroup should be labelled.
    return node.isEnabled()
        && (AccessibilityNodeInfoUtils.isClickable(node)
            || AccessibilityNodeInfoUtils.isLongClickable(node)
            || (AccessibilityNodeInfoUtils.isFocusable(node) && canAddLabelByViewId(node)))
        && (node.getChildCount() == 0
            || AccessibilityNodeInfoUtils.isClickableWithOnlyDecorativeChild(node)
            || AccessibilityNodeInfoUtils.isUnlabeledButtonInsideItem(node))
        && TextUtils.isEmpty(AccessibilityNodeInfoUtils.getNodeText(node));
  }

  /**
   * Returns whether a custom label can replace the text and description of the given node, as its
   * resource ID, by which labels are kept, names only it: it isn't an edit field, whose text is what
   * is typed; its resource ID isn't one of Android's, which every app uses; it isn't an item of a
   * list or grid, or in one, whose items share resource IDs; and no other item in its window has its
   * resource ID. Other nodes use a custom label only when they have no text.
   *
   * <p>Asks the app for the items with the resource ID, so check for a label first.
   */
  public static boolean canReplaceText(@Nullable AccessibilityNodeInfoCompat node) {
    if (node == null || node.isEditable()) {
      return false;
    }
    @Nullable String resourceName = node.getViewIdResourceName();
    if (resourceName == null || resourceName.startsWith("android:")) {
      return false;
    }
    if (node.getCollectionItemInfo() != null
        || AccessibilityNodeInfoUtils.hasMatchingAncestor(node, IN_COLLECTION_ITEM)) {
      return false;
    }
    @Nullable AccessibilityNodeInfoCompat root = AccessibilityNodeInfoUtils.getRoot(node);
    if (root == null) {
      return false;
    }
    try {
      return root.findAccessibilityNodeInfosByViewId(resourceName).size() <= 1;
    } catch (IllegalStateException e) {
      // A node that didn't come from an app can't be asked.
      return false;
    }
  }

  private static final Filter<AccessibilityNodeInfoCompat> IN_COLLECTION_ITEM =
      Filter.node(node -> node.getCollectionItemInfo() != null);

  /** Returns the custom label of the node if it replaces its text, as {@link #canReplaceText}. */
  public static @Nullable String getReplacingLabel(
      AccessibilityNodeInfoCompat node, @Nullable LabelManager labelManager) {
    if (labelManager == null || node.isEditable()) {
      return null;
    }
    @Nullable Label label = labelManager.getLabelForViewIdFromCache(node.getViewIdResourceName());
    return label == null || TextUtils.isEmpty(label.getText()) || !canReplaceText(node)
        ? null
        : label.getText();
  }

  /**
   * Gets the text of a <code>node</code>: its custom label if it replaces the text ({@link
   * #canReplaceText}), then the content description (if available) or the text, then its custom
   * label.
   *
   * @param node The node.
   * @param labelManager The label manager.
   * @return The node text.
   */
  public static @Nullable CharSequence getNodeText(
      AccessibilityNodeInfoCompat node, SandFlyLabelManager labelManager) {
    @Nullable Label label =
        (labelManager != null && labelManager.isInitialized())
            ? labelManager.getLabelForNode(node)
            : null;
    if (label != null
        && !TextUtils.isEmpty(label.getText())
        && canReplaceText(node)) {
      return label.getText();
    }
    CharSequence text = AccessibilityNodeInfoUtils.getNodeText(node);
    if (!TextUtils.isEmpty(text)) {
      return text;
    }
    return label == null ? null : label.getText();
  }

  /** Whether this manager is properly initialized and ready to store and retrieve labels. */
  public boolean isInitialized() {
    // When this non-static method is called, this object is already initialized by default.
    return true;
  }

  /** Gets called in TalkBack's {@code onResumeInfrastracture()}. */
  public void onResume(Context context) {
    // Do nothing by default.
  }

  /** Gets called in TalkBack's {@code suspendInfrastructure()}. */
  public void onSuspend(Context context) {
    // Do nothing by default.
  }

  /** Gets called in TalkBack's {@code onUnlockedBootCompleted()}. */
  public void onUnlockedBoot() {
    // Do nothing by default.
  }

  /** Shuts down this manager and releases resources. */
  public void shutdown() {
    // do nothing by default
  }

  /** Tries to overwrite the label for a node and returns whether it was successful. */
  public abstract boolean setLabel(
      @Nullable AccessibilityNodeInfoCompat node, @Nullable String userLabel);

  /** Fetches labels from database and calls the given {@code callback} when done. */
  public abstract void getLabelsFromDatabase(LabelsFetchRequest.OnLabelsFetchedListener callback);

  @Override
  public abstract @Nullable Label getLabelForViewIdFromCache(String resourceName);

  /** Returns whether the manager can store a label for the given node. */
  public abstract boolean canAddLabel(@Nullable AccessibilityNodeInfoCompat node);

  /**
   * Returns whether the manager can store a label for the node by its view ID. Focusable items
   * that aren't controls need a label only then.
   */
  protected boolean canAddLabelByViewId(@Nullable AccessibilityNodeInfoCompat node) {
    return canAddLabel(node);
  }
}
