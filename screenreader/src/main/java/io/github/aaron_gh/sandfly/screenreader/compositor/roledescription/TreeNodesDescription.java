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
package io.github.aaron_gh.sandfly.screenreader.compositor.roledescription;

import static android.view.accessibility.AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED;
import static android.view.accessibility.AccessibilityNodeInfo.CollectionInfo.SELECTION_MODE_NONE;
import static androidx.core.view.ViewCompat.ACCESSIBILITY_LIVE_REGION_NONE;
import static io.github.aaron_gh.sandfly.screenreader.compositor.CompositorUtils.PRUNE_EMPTY;
import static io.github.aaron_gh.sandfly.screenreader.compositor.roledescription.RoleDescriptionExtractor.DESCRIPTION_AFTER_NAME;
import static io.github.aaron_gh.sandfly.screenreader.compositor.roledescription.RoleDescriptionExtractor.isStateBeforeName;

import android.accessibilityservice.AccessibilityService;
import android.content.Context;
import android.graphics.Rect;
import android.text.SpannableStringBuilder;
import android.text.TextUtils;
import android.util.Log;
import android.view.accessibility.AccessibilityEvent;
import androidx.annotation.Nullable;
import androidx.annotation.VisibleForTesting;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import io.github.aaron_gh.sandfly.screenreader.R;
import io.github.aaron_gh.sandfly.screenreader.compositor.AccessibilityNodeFeedbackUtils;
import io.github.aaron_gh.sandfly.screenreader.compositor.CompositorUtils;
import io.github.aaron_gh.sandfly.screenreader.compositor.GlobalVariables;
import io.github.aaron_gh.sandfly.screenreader.compositor.ItemTypes;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.SystemBarCover;
import io.github.aaron_gh.sandfly.screenreader.imagecaption.ImageContents;
import io.github.aaron_gh.sandfly.screenreader.math.MathReading;
import io.github.aaron_gh.sandfly.screenreader.scripting.Scripts;
import io.github.aaron_gh.sandfly.screenreader.web.BrowseBuffers;
import io.github.aaron_gh.sandfly.screenreader.web.BrowseRoles;
import io.github.aaron_gh.sandfly.utils.AccessibilityEventUtils;
import io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoUtils;
import io.github.aaron_gh.sandfly.utils.Role;
import io.github.aaron_gh.sandfly.utils.SpannableUtils;
import io.github.aaron_gh.sandfly.utils.StringBuilderUtils;
import io.github.aaron_gh.sandfly.utils.TelegramReplyQuote;
import io.github.aaron_gh.sandfly.utils.traversal.ReorderedChildrenIterator;
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;

/**
 * Provides tree nodes description.
 *
 * <p>Note: the tree nodes description, node tree description, would contain the description of the
 * descendant nodes of the event source node.
 *
 * <p>Note: if the source node has no content description, it should append the nodes description of
 * the child nodes.
 *
 * <p>Note: When the scroll item has content changed and the source node is accessibility live
 * region, it should append the nodes description of the child nodes.
 */
public class TreeNodesDescription {

  private static final String TAG = "TreeNodesDescription";

  private final Context context;
  private final ImageContents imageContents;
  private final GlobalVariables globalVariables;
  private final RoleDescriptionExtractor roleDescriptionExtractor;

  /** Whether links are read as part of the web element being described. */
  private boolean readWebLinks;

  /**
   * Whether children that aren't visible to the user are read, for a focused item that says nothing
   * without them; see {@link #readsHiddenChildren}.
   */
  private boolean readHiddenChildren;

  public TreeNodesDescription(
      Context context,
      ImageContents imageContents,
      GlobalVariables globalVariables,
      RoleDescriptionExtractor roleDescriptionExtractor) {
    this.context = context;
    this.imageContents = imageContents;
    this.globalVariables = globalVariables;
    this.roleDescriptionExtractor = roleDescriptionExtractor;
  }

  /**
   * Returns the aggregate node tree description text that has the node tree status and the
   * description information. By default, we iterate through the given node's children to aggregate
   * the subtree's description into one CharSequence.
   *
   * @param node the node for the description
   * @param event the event for the description
   */
  public CharSequence aggregateNodeTreeDescription(
      AccessibilityNodeInfoCompat node, AccessibilityEvent event) {
    return aggregateNodeTreeDescription(node, event, /*shouldIterateChildren*/ true);
  }

  /**
   * Returns the aggregate node tree description text that has the node tree status and the
   * description information. Callers may determine whether to recursively iterate through the given
   * node's children to aggregate the subtree's description into one CharSequence.
   *
   * <p>NOTE: callers dealing with Live Regions on Chrome should provide false for
   * shouldIterateChildren, to avoid double announcement.
   *
   * @param node the node for description
   * @param event the event for description
   * @param boolean whether we should iterate through node's children to form the description
   */
  public CharSequence aggregateNodeTreeDescription(
      AccessibilityNodeInfoCompat node, AccessibilityEvent event, boolean shouldIterateChildren) {
    if (node == null) {
      LogUtils.w(TAG, "aggregateNodeTreeDescription: node is null");
      return "";
    }
    // A move by heading says the whole heading it went to, with its links.
    CharSequence wholeHeading = BrowseBuffers.wholeHeadingOf(node);
    if (wholeHeading != null) {
      return withHeadingOf(node, wholeHeading);
    }
    // Browse mode reads the runs of text around a link with bold words in them as one item.
    CharSequence lineOfRuns = BrowseBuffers.lineOfRuns(node);
    if (lineOfRuns != null) {
      return withHeadingOf(node, lineOfRuns);
    }
    int descriptionOrder = globalVariables.getDescriptionOrder();
    CharSequence treeDescription = treeDescriptionWithLabel(node, event, shouldIterateChildren);
    if (TextUtils.isEmpty(treeDescription) && readsHiddenChildren(node, event)) {
      readHiddenChildren = true;
      try {
        treeDescription = treeDescriptionWithLabel(node, event, shouldIterateChildren);
      } finally {
        readHiddenChildren = false;
      }
    }
    CharSequence disabledState = AccessibilityNodeFeedbackUtils.getDisabledStateText(node, context);
    CharSequence readOnlyState = AccessibilityNodeFeedbackUtils.getReadOnlyStateText(node, context);
    CharSequence disabledStateOrReadOnlyState =
        !TextUtils.isEmpty(disabledState) ? disabledState : readOnlyState;
    CharSequence selectedState =
        AccessibilityNodeFeedbackUtils.getSelectedStateText(node, context, globalVariables);

    if (LogUtils.shouldLog(Log.VERBOSE)) {
      LogUtils.v(
          TAG,
          "aggregateNodeTreeDescription: %s",
          String.format(" (%s)", node.hashCode())
              + String.format(", treeDescriptionWithLabel={%s}", treeDescription)
              + String.format(", disabledStateOrReadOnlyState=%s", disabledStateOrReadOnlyState)
              + String.format(", selectedState=%s", selectedState)
              + String.format(", descriptionOrder=%s", descriptionOrder));
    }

    // Disabled and read only state announcement should always be a postfix.
    return withHeadingOf(
        node,
        isStateBeforeName(descriptionOrder)
            ? CompositorUtils.joinCharSequences(
                selectedState, treeDescription, disabledStateOrReadOnlyState)
            : CompositorUtils.joinCharSequences(
                treeDescription, selectedState, disabledStateOrReadOnlyState));
  }

  /**
   * {@code description}, the description of {@code node}, followed by the role of the heading
   * that browse mode's item {@code node} is in or holds, such as "heading 2" for a link that is a
   * heading's text, where headings are spoken.
   */
  private CharSequence withHeadingOf(AccessibilityNodeInfoCompat node, CharSequence description) {
    if (!globalVariables.getSpeakRoles() || !globalVariables.isItemTypeSpoken(ItemTypes.HEADING)) {
      return description;
    }
    AccessibilityNodeInfoCompat heading = BrowseBuffers.headingOf(node);
    if (heading == null) {
      return description;
    }
    int level = BrowseBuffers.headingLevel(heading);
    CharSequence ownRole = node.getRoleDescription();
    if (level > 0
        && ownRole != null
        && ownRole.toString().contains(Integer.toString(level))
        && !TextUtils.isEmpty(
            AccessibilityNodeFeedbackUtils.defaultRoleDescription(node, context, globalVariables))) {
      // Chromium names the heading in the role of a link that is its text, "heading 2 link", and
      // that role is said.
      return description;
    }
    CharSequence headingRole = heading.getRoleDescription();
    if (TextUtils.isEmpty(headingRole) || TextUtils.equals(headingRole, ownRole)) {
      // Chromium gives such a heading the link's role too.
      headingRole =
          level >= 1 && level <= HEADING_NAMES.length
              ? context.getString(HEADING_NAMES[level - 1])
              : context.getString(R.string.heading_template);
    }
    return CompositorUtils.joinCharSequences(description, headingRole);
  }

  /** The names of headings by level, from heading 1 to heading 6. */
  private static final int[] HEADING_NAMES = {
    R.string.display_name_heading_1,
    R.string.display_name_heading_2,
    R.string.display_name_heading_3,
    R.string.display_name_heading_4,
    R.string.display_name_heading_5,
    R.string.display_name_heading_6,
  };

  /**
   * Returns the node tree description appended label information if it has the label information.
   */
  private CharSequence treeDescriptionWithLabel(
      AccessibilityNodeInfoCompat node, AccessibilityEvent event, boolean shouldIterateChildren) {
    boolean shouldAppendChildNode = shouldAppendChildNode(context, event, shouldIterateChildren);
    CharSequence appendedTreeDescription =
        getAppendedTreeDescription(node, event, shouldIterateChildren, shouldAppendChildNode);
    CharSequence labelDescription =
        AccessibilityNodeFeedbackUtils.getDescriptionFromLabelNode(
            node, context, imageContents, globalVariables);

    if (LogUtils.shouldLog(Log.VERBOSE)) {
      LogUtils.v(
          TAG,
          "  treeDescriptionWithLabel: %s",
          new StringBuilder()
              .append(String.format(", appendedTreeDescription={%s}", appendedTreeDescription))
              .append(String.format(", labelDescription=%s", labelDescription))
              .append(String.format(", shouldAppendChildNode=%s", shouldAppendChildNode))
              .toString());
    }

    return TextUtils.isEmpty(labelDescription)
        ? appendedTreeDescription
        : context.getString(
            R.string.template_labeled_item, appendedTreeDescription, labelDescription);
  }

  /**
   * Returns {@code true} if it should append the child node tree description by the event. Live
   * region changes coming from Chrome set shouldIterateChildren=false when calculating a node's
   * description. This avoids reading the entire subtree when receiving a change to just one node in
   * a live region. However, for live region changes coming from native Android applications, we
   * need to preserve this behavior for now. Therefore, shouldIterateChildren=true and
   * shouldAppendChildNode should return true.
   *
   * <p>Additionally, shouldIterateChildren cannot be overridden by any other tree properties, while
   * shouldAppendChildNode can be overridden by the node being unfocusable, which will cause it to
   * be added to the description regardless.
   */
  private static boolean shouldAppendChildNode(
      Context context, AccessibilityEvent event, boolean shouldIterateChildren) {
    if (!shouldIterateChildren
        || event == null
        || event.getEventType() != TYPE_WINDOW_CONTENT_CHANGED) {
      return false;
    }
    AccessibilityNodeInfoCompat srcNode = AccessibilityEventUtils.sourceCompat(event);
    return (srcNode != null) && (srcNode.getLiveRegion() != ACCESSIBILITY_LIVE_REGION_NONE);
  }

  /**
   * Returns the appended tree description text that contains nodes description and status.
   *
   * <p>Note: the text is composed of tree nodes, tree status description in description order and
   * appends some accessibility information, error text, hint and tooltip.
   */
  private CharSequence getAppendedTreeDescription(
      AccessibilityNodeInfoCompat node,
      AccessibilityEvent event,
      boolean shouldIterateChildren,
      boolean shouldAppendChildNode) {
    int descriptionOrder = globalVariables.getDescriptionOrder();
    CharSequence treeDescription =
        isStateBeforeName(descriptionOrder)
            ? CompositorUtils.conditionalPrepend(
                nodeStatusDescription(node),
                treeNodesDescription(node, event, shouldIterateChildren, shouldAppendChildNode),
                CompositorUtils.getSeparator())
            : CompositorUtils.conditionalAppend(
                treeNodesDescription(node, event, shouldIterateChildren, shouldAppendChildNode),
                nodeStatusDescription(node),
                CompositorUtils.getSeparator());

    CharSequence accessibilityNodeError =
        AccessibilityNodeFeedbackUtils.getAccessibilityNodeErrorText(node, context);
    CharSequence accessibilityNodeHint = AccessibilityNodeFeedbackUtils.getHintDescription(node);
    CharSequence tooltip =
        AccessibilityNodeFeedbackUtils.getUniqueTooltipText(node, context, globalVariables);

    if (LogUtils.shouldLog(Log.VERBOSE)) {
      LogUtils.v(
          TAG,
          StringBuilderUtils.joinFields(
              String.format("    getAppendedTreeDescription: (%s)  ", node.hashCode()),
              StringBuilderUtils.optionalText("accessibilityNodeError", accessibilityNodeError),
              String.format(", treeDescription={%s} ,", treeDescription),
              StringBuilderUtils.optionalText("accessibilityNodeHint", accessibilityNodeHint),
              StringBuilderUtils.optionalText("tooltip", tooltip)));
    }

    if (!node.isEditable() && isWebElement(node)) {
      // A web element's hint is its title, such as "Go to alice's profile" on a link named "alice":
      // its name comes first.
      return CompositorUtils.joinCharSequences(
          accessibilityNodeError, treeDescription, accessibilityNodeHint, tooltip);
    }
    return CompositorUtils.joinCharSequences(
        accessibilityNodeError, accessibilityNodeHint, treeDescription, tooltip);
  }

  /**
   * Returns the node status description text.
   *
   * <p>Note: the status description provides collapsed/expanded, and checked/unchecked state of the
   * node.
   */
  private CharSequence nodeStatusDescription(AccessibilityNodeInfoCompat node) {
    CharSequence collapsedOrExpandedState =
        AccessibilityNodeFeedbackUtils.getCollapsedOrExpandedStateText(node, context);
    boolean stateDescriptionIsEmpty =
        TextUtils.isEmpty(
            AccessibilityNodeFeedbackUtils.getNodeStateDescription(node, context, globalVariables));
    int role = Role.getRole(node);
    boolean srcIsCheckable = node.isCheckable();
    boolean srcIsChecked = node.isChecked();
    int collectionSelectionMode = globalVariables.getCollectionSelectionMode();

    if (LogUtils.shouldLog(Log.VERBOSE)) {
      LogUtils.v(
          TAG,
          "      nodeStatusDescription: %s",
          new StringBuilder()
              .append(String.format("role=%s", Role.roleToString(role)))
              .append(String.format(", collapsedOrExpandedState=%s", collapsedOrExpandedState))
              .append(String.format(", stateDescriptionIsEmpty=%s", stateDescriptionIsEmpty))
              .append(String.format(", srcIsCheckable=%b", srcIsCheckable))
              .append(String.format(", srcIsChecked=%b", srcIsChecked))
              .append(String.format(", collectionSelectionMode=%d", collectionSelectionMode))
              .toString());
    }

    // Appends checked state for checkable view if it is in collection selection or checked.
    // If the node has set stateDescription, node checked state description in tree nodes
    // description text will be redundant for switch and toggle button to be always announced in
    // tree nodes description text.
    if ((stateDescriptionIsEmpty || node.isFieldRequired())
        && srcIsCheckable
        && (collectionSelectionMode != SELECTION_MODE_NONE || srcIsChecked)) {
      CharSequence checkedState = AccessibilityNodeFeedbackUtils.getCheckedStateText(node, context);
      return CompositorUtils.joinCharSequences(collapsedOrExpandedState, checkedState);
    }
    return collapsedOrExpandedState;
  }

  /**
   * Returns the tree nodes description text.
   *
   * <p>Note: this function will recursively iterate through the node's subtree if the source node
   * has no content description and shouldIterateChildren is true.
   *
   * <p>Note: this function appends a child node's tree description if the node role is a top-level
   * scroll item, such as {@link Role.ROLE_LIST}, {@link Role.ROLE_GRID} and {@link
   * Role.ROLE_PAGER}, and shouldAppendChildNode is true. This typically narrowly scoped to live
   * region changes not coming from Chrome.
   */
  private CharSequence treeNodesDescription(
      AccessibilityNodeInfoCompat node,
      AccessibilityEvent event,
      boolean shouldIterateChildren,
      boolean shouldAppendChildNode) {
    List<AccessibilityNodeInfoCompat> groupItems = Scripts.groupItems(node);
    if (groupItems != null) {
      return groupDescription(node, event, groupItems);
    }
    // A MathML equation is read as math, not as the text of its parts.
    CharSequence math = MathReading.describe(context, node, CompositorUtils.getSeparator());
    if (math != null) {
      return math;
    }
    int role = Role.getRole(node);
    // The texts in joinList of children that are text or mark text within a line, such as bold.
    Set<CharSequence> textLevel = Collections.newSetFromMap(new IdentityHashMap<>());
    List<CharSequence> joinList = new ArrayList<>();
    // Join the role description text.
    joinList.add(roleDescriptionExtractor.nodeRoleDescriptionText(node, event));
    // A Telegram message reads the message it replies to at its end.
    TelegramReplyQuote.Quote quote = TelegramReplyQuote.quoteOf(node);
    if (quote != null) {
      joinList.set(
          0,
          TelegramReplyQuote.withQuote(
              joinList.get(0),
              quote,
              context.getString(R.string.telegram_replying_to),
              CompositorUtils.getSeparator()));
    }

    boolean isContentDescriptionEmpty =
        TextUtils.isEmpty(
            AccessibilityNodeFeedbackUtils.getNodeContentDescription(
                node, context, globalVariables));
    // A supplemental description describes the node's contents, so they aren't read again. So
    // does the text Chrome gives a web element named by its page, such as an X post named with
    // aria-labelledby, and a custom label, which replaces the text of the node and its contents.
    boolean isDescriptionEmpty =
        isContentDescriptionEmpty
            && TextUtils.isEmpty(AccessibilityNodeFeedbackUtils.getSupplementalDescription(node))
            && TextUtils.isEmpty(
                AccessibilityNodeFeedbackUtils.getReplacingLabelText(node, imageContents))
            && (TextUtils.isEmpty(AccessibilityNodeInfoUtils.getChromeRole(node))
                || TextUtils.isEmpty(node.getText()));
    // Samsung labels the notification card with its title but leaves the message in a child.
    // Read the body before the time; general child aggregation would repeat title/time.
    if (!isContentDescriptionEmpty) {
      List<CharSequence> notificationDescription =
          SamsungNotificationDescription.describeCard(
              node, joinList.get(0), shouldIterateChildren, context, globalVariables);
      if (notificationDescription != null) {
        joinList.clear();
        joinList.addAll(notificationDescription);
      }
    }
    // Built only for the verbose log: the formatting is a large part of describing a node.
    @Nullable
    StringBuilder logString = LogUtils.shouldLog(Log.VERBOSE) ? new StringBuilder() : null;
    if (logString != null) {
      logString
        .append(String.format(" (%s)", node.hashCode()))
        .append(String.format(", role=%s", Role.roleToString(role)))
        .append(String.format(", isContentDescriptionEmpty=%b", isContentDescriptionEmpty))
        .append(String.format(", shouldAppendChildNode=%b", shouldAppendChildNode));
    }

    // A control with no text of its own, such as the checkbox in a settings row, takes its name
    // from the rest of the row. It's left out of the list here, and its type and state are put
    // around the row's text in the description order below.
    AccessibilityNodeInfoCompat namelessControl = null;
    // A landmark of a web page is described by its type and name, as in TalkBack. Its contents are
    // read by moving through them, unless it is a live region that changed.
    if (shouldIterateChildren
        && role != Role.ROLE_WEB_VIEW
        && (shouldAppendChildNode || !AccessibilityNodeInfoUtils.isWebLandmark(node))
        && (role == Role.ROLE_GRID
            || role == Role.ROLE_LIST
            || role == Role.ROLE_PAGER
            || isDescriptionEmpty)) {
      // A web element that the page moves input focus to, such as a post that a site's keyboard
      // shortcut moves to, is read with the names of the links in it, such as its author's.
      boolean outerReadWebLinks = readWebLinks;
      readWebLinks = readWebLinks || isFocusableWebContainer(node);
      try {
        // Append the node description if needed. It recurse on all visible & un-focusable children,
        // ascending.
        ReorderedChildrenIterator childIterator =
            ReorderedChildrenIterator.createAscendingIterator(node);
        if (!childIterator.hasNext()) {
          if (logString != null) {
            logString.append(", hasNoNextChildNode");
          }
        }
        while (childIterator.hasNext()) {
          AccessibilityNodeInfoCompat childNode = childIterator.next();
          if (childNode == null) {
            if (logString != null) {
              logString.append(
                  String.format("error: sourceNode (%s) has a null child.", node.hashCode()));
            }
          } else if (BrowseRoles.isPartOfParentText(node, childNode)) {
            if (logString != null) {
              logString.append(
                  String.format("\n        childNode:(%s), in parent text", childNode.hashCode()));
            }
          } else {
            boolean isVisible =
                AccessibilityNodeInfoUtils.isVisible(childNode)
                    || readHiddenChildren
                    || (globalVariables.isDescribingSwipeTarget() && isOffScreen(childNode))
                    || isCoveredBySystemBar(node, childNode);
            // A hidden control, such as the dismiss button of a collapsed Samsung notification
            // (report #1182), is a focus stop of its own, not text of the item.
            if (readHiddenChildren
                && !AccessibilityNodeInfoUtils.isVisible(childNode)
                && isControl(childNode)) {
              if (logString != null) {
                logString.append(
                    String.format("\n        childNode:(%s), hiddenControl", childNode.hashCode()));
              }
              continue;
            }
            boolean isAccessibilityFocusable =
                AccessibilityNodeInfoUtils.isAccessibilityFocusable(childNode);
            if (logString != null) {
              logString
                .append(String.format("\n        childNode:(%s)", childNode.hashCode()))
                .append(String.format(", isVisible=%b", isVisible))
                .append(
                    globalVariables.isDescribingSwipeTarget()
                        ? String.format(", bounds=%s", boundsOf(childNode))
                        : "")
                .append(String.format(", isAccessibilityFocusable=%b", isAccessibilityFocusable));
            }

            if (isVisible
                && isAccessibilityFocusable
                && !shouldAppendChildNode
                && readWebLinks
                && AccessibilityNodeInfoUtils.isChromeRoleLink(childNode)) {
              CharSequence linkName =
                  AccessibilityNodeFeedbackUtils.getNodeTextOrLabelDescription(
                      childNode, context, imageContents, globalVariables);
              if (logString != null) {
                logString.append(String.format("\n        > appendLinkName= {%s}", linkName));
              }
              joinList.add(linkName);
              continue;
            }
            if (isVisible && (!isAccessibilityFocusable || shouldAppendChildNode)) {
              if (namelessControl == null
                  && isContentDescriptionEmpty
                  && role != Role.ROLE_GRID
                  && role != Role.ROLE_LIST
                  && role != Role.ROLE_PAGER
                  && isNamelessControl(childNode, event)) {
                namelessControl = childNode;
                continue;
              }
              // White space between the elements of a web page would be read as "Space".
              if (isWhiteSpaceText(childNode)
                  && (readWebLinks
                      || !TextUtils.isEmpty(AccessibilityNodeInfoUtils.getChromeRole(node))
                      || !TextUtils.isEmpty(AccessibilityNodeInfoUtils.getChromeRole(childNode)))) {
                continue;
              }
              // Join the tree description of child node. Text and the elements that mark text
              // within a line of a web element, such as bold or a subscript, are words of the line,
              // read without the role or capital letter marks Gecko's elements get.
              boolean textLevelWebChild =
                  isWebElement(node) && BrowseRoles.isTextLevel(childNode);
              CharSequence webText = textLevelWebChild ? webTextOf(childNode, 0) : null;
              CharSequence description =
                  webText != null
                      ? webText
                      : getAppendedTreeDescription(
                          childNode, event, shouldIterateChildren, shouldAppendChildNode);
              if (logString != null) {
                logString.append(
                    String.format("\n        > appendChildNodeDescription= {%s}", description));
              }
              if (BrowseRoles.isTextLevel(childNode)) {
                textLevel.add(description);
              }
              joinList.add(description);
            }
          }
        }
      } finally {
        readWebLinks = outerReadWebLinks;
      }
    }

    if (logString != null) {
      LogUtils.v(TAG, "      treeNodesDescription:  %s", logString);
    }

    // A node with no name of its own, such as a button whose label is a child view, is named by its
    // children, so their text takes the name's place in the description order. Otherwise the type
    // would always come first.
    if (joinList.size() > 1
        && namelessControl == null
        && role != Role.ROLE_GRID
        && role != Role.ROLE_LIST
        && role != Role.ROLE_PAGER
        && isNamedByChildren(node)) {
      RoleDescription roleDescription = roleDescriptionExtractor.getRoleDescription(node);
      boolean web = isWebElement(node);
      CharSequence[] nameAndDescription =
          web
              // The texts of a web element are its name, read as one line.
              ? new CharSequence[] {
                joinWebTexts(joinList.subList(1, joinList.size()), textLevel), ""
              }
              : nameAndDescription(joinList.subList(1, joinList.size()), canSplitName(node));
      return RoleDescriptionExtractor.joinInOrder(
          globalVariables.getDescriptionOrder(),
          globalVariables.getDescriptionPosition(),
          nameAndDescription[0],
          nameAndDescription[1],
          roleDescription.nodeRole(node, context, globalVariables),
          roleDescription.nodeState(event, node, context, globalVariables));
    }

    if (namelessControl == null) {
      if (isWebElement(node)) {
        return joinWebTexts(joinList, textLevel);
      }
      return CompositorUtils.joinCharSequences(
          joinList, CompositorUtils.getSeparator(), PRUNE_EMPTY);
    }
    // The first text is the row's own description, empty unless it has text of its own.
    CharSequence[] nameAndDescription =
        nameAndDescription(joinList, TextUtils.isEmpty(joinList.get(0)) && canSplitName(node));
    return describeWithNamelessControl(
        nameAndDescription[0], nameAndDescription[1], namelessControl, event);
  }

  /**
   * The text of {@code node}, a web element that marks text within a line such as bold, and of
   * the text inside it; null where something in it isn't text, such as an image, or is too deep.
   */
  private static @Nullable CharSequence webTextOf(AccessibilityNodeInfoCompat node, int depth) {
    int count = node.getChildCount();
    if (count == 0) {
      CharSequence text = node.getText();
      return TextUtils.isEmpty(text) ? null : text;
    }
    if (depth >= MAX_WEB_TEXT_DEPTH || count > MAX_WEB_TEXT_CHILDREN) {
      return null;
    }
    SpannableStringBuilder text = new SpannableStringBuilder();
    for (int i = 0; i < count; i++) {
      AccessibilityNodeInfoCompat child = node.getChild(i);
      if (child == null || !BrowseRoles.isTextLevel(child)) {
        return null;
      }
      CharSequence childText = webTextOf(child, depth + 1);
      if (childText == null) {
        return null;
      }
      text.append(childText);
    }
    return text;
  }

  /** How deep the text inside an element such as bold is read. */
  private static final int MAX_WEB_TEXT_DEPTH = 3;

  /** Most children an element such as bold has to be read as text. */
  private static final int MAX_WEB_TEXT_CHILDREN = 20;

  /** Whether {@code node} is an element of a web page, in Chromium or in Gecko, as in Firefox. */
  private static boolean isWebElement(AccessibilityNodeInfoCompat node) {
    return !TextUtils.isEmpty(AccessibilityNodeInfoUtils.getChromeRole(node))
        || BrowseRoles.isGecko(node);
  }

  /**
   * Joins {@code texts}, the descriptions of a web element and its children, as the words of one
   * line where they are, such as the words around bold text: two texts that already have the space
   * between them, whose second starts with closing punctuation, or that are both in {@code
   * textLevel}, the texts of text and of elements such as bold or a subscript, are joined without
   * the separator.
   */
  @VisibleForTesting
  static CharSequence joinWebTexts(List<CharSequence> texts, Set<CharSequence> textLevel) {
    String separator = CompositorUtils.getSeparator();
    SpannableStringBuilder builder = new SpannableStringBuilder();
    @Nullable CharSequence previous = null;
    for (CharSequence text : texts) {
      if (TextUtils.isEmpty(text)) {
        continue;
      }
      if (builder.length() > 0) {
        char last = builder.charAt(builder.length() - 1);
        char first = text.charAt(0);
        boolean sameLine =
            Character.isWhitespace(last)
                || Character.isWhitespace(first)
                || CLOSING_PUNCTUATION.indexOf(first) >= 0
                || (textLevel.contains(previous) && textLevel.contains(text));
        if (!sameLine && separator != null) {
          // A separator of its own span, as CompositorUtils.joinCharSequences adds it.
          builder.append(SpannableUtils.wrapWithIdentifierSpan(separator));
        }
      }
      builder.append(text);
      previous = text;
    }
    return builder;
  }

  /** Characters that end a word, such as the full stop after bold text. */
  private static final String CLOSING_PUNCTUATION = ".,;:!?)]}\u2019\u201d\u2026";

  /**
   * Returns whether the texts of the children of {@code node} can be split into its name and
   * description. The texts of a web element can be parts of one sentence, such as the text around
   * a link.
   */
  private boolean canSplitName(AccessibilityNodeInfoCompat node) {
    return globalVariables.getDescriptionPosition() != DESCRIPTION_AFTER_NAME
        && TextUtils.isEmpty(AccessibilityNodeInfoUtils.getChromeRole(node));
  }

  /**
   * Returns the name and description of an item named by {@code texts}, the descriptions of its
   * children in order: the first text that isn't empty is its name, such as the title of a settings
   * row, and the texts after it are its description, such as the summary of the row. Unless {@code
   * split}, all the texts are its name and the description is empty.
   */
  static CharSequence[] nameAndDescription(List<CharSequence> texts, boolean split) {
    if (split) {
      for (int i = 0; i < texts.size(); i++) {
        if (!TextUtils.isEmpty(texts.get(i))) {
          return new CharSequence[] {
            texts.get(i),
            CompositorUtils.joinCharSequences(
                texts.subList(i + 1, texts.size()), CompositorUtils.getSeparator(), PRUNE_EMPTY)
          };
        }
      }
    }
    return new CharSequence[] {
      CompositorUtils.joinCharSequences(texts, CompositorUtils.getSeparator(), PRUNE_EMPTY), ""
    };
  }

  /**
   * Whether {@code node} is a web element with no role of its own, such as a post, that the page
   * can move input focus to, so that the links in it are part of what it says.
   */
  static boolean isFocusableWebContainer(AccessibilityNodeInfoCompat node) {
    int role = Role.getRole(node);
    return node.isFocusable()
        && !TextUtils.isEmpty(AccessibilityNodeInfoUtils.getChromeRole(node))
        && !AccessibilityNodeInfoUtils.isChromeRoleLink(node)
        && (role == Role.ROLE_NONE || role == Role.ROLE_VIEW_GROUP);
  }

  /** Whether {@code node} is only white space, with no children or description. */
  static boolean isWhiteSpaceText(AccessibilityNodeInfoCompat node) {
    CharSequence text = node.getText();
    return node.getChildCount() == 0
        && !TextUtils.isEmpty(text)
        && TextUtils.getTrimmedLength(text) == 0
        && TextUtils.isEmpty(node.getContentDescription());
  }

  /** Whether {@code node} has no name, or "Unlabelled" description, of its own. */
  private boolean isNamedByChildren(AccessibilityNodeInfoCompat node) {
    RoleDescription roleDescription = roleDescriptionExtractor.getRoleDescription(node);
    return !roleDescription.shouldIgnoreDescription(node)
        && TextUtils.isEmpty(roleDescription.nodeName(node, context, globalVariables))
        && TextUtils.isEmpty(
            AccessibilityNodeFeedbackUtils.getUnlabelledNodeDescription(
                Role.getRole(node), node, context, imageContents, globalVariables));
  }

  /**
   * Returns whether {@code node} is a checkbox, switch, or radio button with no text, hint, or error
   * of its own, so that it only adds its type and state to the description of its parent.
   */
  private boolean isNamelessControl(AccessibilityNodeInfoCompat node, AccessibilityEvent event) {
    int role = Role.getRole(node);
    if (role != Role.ROLE_CHECK_BOX
        && role != Role.ROLE_SWITCH
        && role != Role.ROLE_TOGGLE_BUTTON
        && role != Role.ROLE_RADIO_BUTTON) {
      return false;
    }
    RoleDescription roleDescription = roleDescriptionExtractor.getRoleDescription(node);
    return node.getChildCount() == 0
        && TextUtils.isEmpty(
            AccessibilityNodeFeedbackUtils.getUnlabelledNodeDescription(
                role, node, context, imageContents, globalVariables))
        && TextUtils.isEmpty(roleDescription.nodeName(node, context, globalVariables))
        && TextUtils.isEmpty(AccessibilityNodeFeedbackUtils.getHintDescription(node))
        && TextUtils.isEmpty(
            AccessibilityNodeFeedbackUtils.getAccessibilityNodeErrorText(node, context))
        && !TextUtils.isEmpty(roleDescription.nodeRole(node, context, globalVariables));
  }

  /**
   * Puts the type and state of {@code control}, a {@link #isNamelessControl nameless control},
   * around {@code name} and {@code description}, the rest of its parent's description, in the
   * description order.
   */
  private CharSequence describeWithNamelessControl(
      CharSequence name,
      CharSequence description,
      AccessibilityNodeInfoCompat control,
      AccessibilityEvent event) {
    RoleDescription roleDescription = roleDescriptionExtractor.getRoleDescription(control);
    CharSequence role = roleDescription.nodeRole(control, context, globalVariables);
    CharSequence state =
        CompositorUtils.joinCharSequences(
            roleDescription.nodeState(event, control, context, globalVariables),
            nodeStatusDescription(control));
    return RoleDescriptionExtractor.joinInOrder(
        globalVariables.getDescriptionOrder(),
        globalVariables.getDescriptionPosition(),
        name,
        description,
        role,
        state);
  }

  /**
   * Whether {@code node} is off screen only because of where it is. Its bounds on screen are clamped
   * to each parent's, so when it is wholly past the edge of a list they come out inside out, with
   * the top below the bottom or the left right of the right. A node that is on screen but hidden,
   * even one shrunk to nothing, keeps bounds that are the right way round.
   */
  /**
   * Returns whether {@code child}, inside {@code parent}'s bounds, is under a system bar such as
   * the navigation bar, which Android reports as not visible though the app shows it.
   */
  private boolean isCoveredBySystemBar(
      AccessibilityNodeInfoCompat parent, AccessibilityNodeInfoCompat child) {
    if (!(context instanceof AccessibilityService)) {
      return false;
    }
    Rect parentBounds = boundsOf(parent);
    Rect childBounds = boundsOf(child);
    if (childBounds.isEmpty() || !parentBounds.contains(childBounds)) {
      return false;
    }
    return SystemBarCover.isCovered(
        child, parentBounds, SystemBarCover.systemBarBounds((AccessibilityService) context));
  }

  /**
   * Whether {@code node}, which says nothing from its children that are visible, is described again
   * with the ones that aren't: a focused item on screen whose text is all in children the app
   * reports as not visible, such as an app row at the bottom edge of the Google Play Store's
   * Updates list (report #1156). A swipe asks the app to scroll such an item into view before
   * focusing it, but an app can leave it where it is, and touch scrolls nothing. Lists, grids and
   * pagers are left out: their hidden children are other items or pages.
   */
  @VisibleForTesting
  static boolean readsHiddenChildren(
      AccessibilityNodeInfoCompat node, @Nullable AccessibilityEvent event) {
    if (event == null
        || event.getEventType() != AccessibilityEvent.TYPE_VIEW_ACCESSIBILITY_FOCUSED
        || !node.isVisibleToUser()) {
      return false;
    }
    int role = Role.getRole(node);
    return role != Role.ROLE_LIST && role != Role.ROLE_GRID && role != Role.ROLE_PAGER;
  }

  /**
   * Whether {@code node} is a control that takes focus of its own once it is on screen, or a
   * button. Hidden ones are left out of the hidden text of an item ({@link #readsHiddenChildren}).
   */
  @VisibleForTesting
  static boolean isControl(AccessibilityNodeInfoCompat node) {
    int role = Role.getRole(node);
    return role == Role.ROLE_BUTTON
        || role == Role.ROLE_IMAGE_BUTTON
        || AccessibilityNodeInfoUtils.takesFocusWhenVisible(node);
  }

  private static boolean isOffScreen(AccessibilityNodeInfoCompat node) {
    Rect bounds = boundsOf(node);
    return bounds.top > bounds.bottom || bounds.left > bounds.right;
  }

  private static Rect boundsOf(AccessibilityNodeInfoCompat node) {
    Rect bounds = new Rect();
    node.getBoundsInScreen(bounds);
    return bounds;
  }

  private CharSequence groupDescription(
      AccessibilityNodeInfoCompat node,
      AccessibilityEvent event,
      List<AccessibilityNodeInfoCompat> items) {
    List<CharSequence> joinList = new ArrayList<>();
    // An item with its own description or text is read by it, as it would be without the group;
    // the texts of the items in it would repeat it.
    boolean named =
        !TextUtils.isEmpty(node.getContentDescription()) || !TextUtils.isEmpty(node.getText());
    for (AccessibilityNodeInfoCompat item : items) {
      if (!named) {
        joinList.add(
            AccessibilityNodeFeedbackUtils.getNodeTextDescription(item, context, globalVariables));
      }
      joinList.add(
          AccessibilityNodeFeedbackUtils.getNodeStateDescription(item, context, globalVariables));
      joinList.add(nodeStatusDescription(item));
    }
    joinList.add(roleDescriptionExtractor.nodeRoleDescriptionText(node, event));
    return CompositorUtils.joinCharSequences(joinList, CompositorUtils.getSeparator(), PRUNE_EMPTY);
  }
}
