/*
 * Copyright (C) 2022 The Android Open Source Project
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

package io.github.aaron_gh.sandfly.screenreader.menurules;

import android.content.Context;
import androidx.annotation.IdRes;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import io.github.aaron_gh.sandfly.screenreader.ActorState;
import io.github.aaron_gh.sandfly.screenreader.Pipeline;
import io.github.aaron_gh.sandfly.screenreader.R;
import io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics;
import io.github.aaron_gh.sandfly.screenreader.contextmenu.ContextMenuItem;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.AccessibilityFocusMonitor;
import java.util.Arrays;
import java.util.List;
import java.util.function.Predicate;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

/** A creator responsible for collecting {@link NodeMenuRule} and creating the menu for a node. */
public class NodeMenuRuleCreator {
  /** Enum for all supported {@link NodeMenuRule}s. */
  public enum MenuRules {
    // Rules are matched in the order they are added, but any rule that
    // accepts will be able to modify the menu.
    RULE_UNLABELLED(R.id.labeling_breakout_add_label),
    RULE_CUSTOM_ACTION(R.id.custom_action_menu),
    RULE_TEXT_ENTITIES(R.id.text_entities_menu),
    RULE_VIEWPAGER(R.id.viewpager_menu),
    RULE_LIST_READING(R.id.list_reading_menu),
    RULE_SCREEN_GRID_POINT(R.id.screen_grid_name_point_menu),
    RULE_MATH(R.id.math_menu),
    RULE_GRANULARITY(R.id.granularity_menu),
    RULE_IMAGE_CAPTION(R.id.image_caption_menu),
    RULE_TEXT_FORMATTING(R.id.text_formatting),
    RULE_SUMMARIZE_VIEW(R.id.summarize_view_menu);

    @IdRes final int ruleId;

    MenuRules(@IdRes int ruleId) {
      this.ruleId = ruleId;
    }

    private static @Nullable MenuRules getRuleById(@IdRes int ruleId) {
      return Arrays.stream(MenuRules.values())
          .filter(rule -> ruleId == rule.ruleId)
          .findFirst()
          .orElse(null);
    }
  }

  private final NodeMenuRule ruleUnlabeledNode;
  private final RuleAction ruleAction;
  private final NodeMenuRule ruleTextEntities;
  private final NodeMenuRule ruleViewPager;
  private final NodeMenuRule ruleListReading;
  private final NodeMenuRule ruleScreenGridPoint;
  private final NodeMenuRule ruleMath;
  private final NodeMenuRule ruleGranularity;
  private final NodeMenuRule ruleImageCaption;
  private final NodeMenuRule ruleTextFormatting;
  private final NodeMenuRule ruleScreenOverview;

  public NodeMenuRuleCreator(
      Pipeline.FeedbackReturner pipeline,
      ActorState actorState,
      AccessibilityFocusMonitor accessibilityFocusMonitor,
      SandFlyAnalytics analytics) {
    ruleUnlabeledNode = new RuleUnlabeledNode(pipeline, actorState, analytics);
    ruleAction = new RuleAction(pipeline, actorState, accessibilityFocusMonitor, analytics);
    ruleTextEntities = new RuleTextEntities(pipeline);
    ruleViewPager = new RuleViewPager(pipeline, analytics);
    ruleListReading = new RuleListReading(pipeline);
    ruleScreenGridPoint = new RuleScreenGridPoint();
    ruleMath = new RuleMath();
    ruleGranularity = new RuleGranularity(pipeline, actorState, analytics);
    ruleImageCaption = new RuleImageCaption(pipeline, actorState, analytics);
    ruleTextFormatting = new RuleTextFormatting(pipeline, analytics);
    ruleScreenOverview = new RuleScreenOverview(pipeline, analytics);
  }

  /**
   * Provides a {@link List} of relevant {@link ContextMenuItem} on target node with given {@link
   * MenuRules}.
   *
   * @param rule the rule for creating menu
   * @param context the parent context
   * @param node the node to process
   * @param includeAncestors sets to {@code true} to find menu items from its ancestors
   */
  public List<ContextMenuItem> getNodeMenuByRule(
      @NonNull MenuRules rule,
      Context context,
      AccessibilityNodeInfoCompat node,
      boolean includeAncestors) {
    return getMenuRule(rule).getMenuItemsForNode(context, node, includeAncestors);
  }

  /**
   * Returns whether the Actions menu of {@code node}, as {@link #getNodeMenuByRule} lists it for
   * {@link MenuRules#RULE_CUSTOM_ACTION}, has an item matching {@code wanted}, without listing the
   * whole menu.
   */
  public boolean hasActionMenuItem(
      Context context,
      AccessibilityNodeInfoCompat node,
      boolean includeAncestors,
      Predicate<ContextMenuItem> wanted) {
    return ruleAction.hasMenuItem(context, node, includeAncestors, wanted);
  }

  @Nullable NodeMenuRule getMenuRuleById(int ruleId) {
    return getMenuRule(MenuRules.getRuleById(ruleId));
  }

  @Nullable NodeMenuRule getMenuRule(@Nullable MenuRules rule) {
    if (rule == null) {
      return null;
    }

    return switch (rule) {
      case RULE_UNLABELLED -> ruleUnlabeledNode;
      case RULE_CUSTOM_ACTION -> ruleAction;
      case RULE_TEXT_ENTITIES -> ruleTextEntities;
      case RULE_VIEWPAGER -> ruleViewPager;
      case RULE_LIST_READING -> ruleListReading;
      case RULE_SCREEN_GRID_POINT -> ruleScreenGridPoint;
      case RULE_MATH -> ruleMath;
      case RULE_GRANULARITY -> ruleGranularity;
      case RULE_IMAGE_CAPTION -> ruleImageCaption;
      case RULE_TEXT_FORMATTING -> ruleTextFormatting;
      case RULE_SUMMARIZE_VIEW -> ruleScreenOverview;
      default -> throw new AssertionError("Unsupported Menu Rule.");
    };
  }
}
