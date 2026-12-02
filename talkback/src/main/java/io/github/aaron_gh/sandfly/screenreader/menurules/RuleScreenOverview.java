/*
 * Copyright (C) 2024 Google Inc.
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

import static io.github.aaron_gh.sandfly.screenreader.contextmenu.TalkbackMenuProcessor.ORDER_SUMMARIZE_VIEW;
import static io.github.aaron_gh.sandfly.utils.Performance.EVENT_ID_UNTRACKED;

import android.content.Context;
import android.view.Menu;
import android.view.MenuItem;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import io.github.aaron_gh.sandfly.screenreader.Feedback;
import io.github.aaron_gh.sandfly.screenreader.Pipeline;
import io.github.aaron_gh.sandfly.screenreader.R;
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.GeminiConfiguration;
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.AiResultOutput;
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.GeminiFunctionUtils;
import io.github.aaron_gh.sandfly.screenreader.analytics.TalkBackAnalytics;
import io.github.aaron_gh.sandfly.screenreader.contextmenu.AbstractOnContextMenuItemClickListener;
import io.github.aaron_gh.sandfly.screenreader.contextmenu.ContextMenu;
import io.github.aaron_gh.sandfly.screenreader.contextmenu.ContextMenuItem;
import io.github.aaron_gh.sandfly.screenreader.contextmenu.ContextMenuItem.DeferredType;
import io.github.aaron_gh.sandfly.utils.FeatureSupport;
import io.github.aaron_gh.sandfly.utils.SettingsUtils;
import io.github.aaron_gh.sandfly.utils.monitor.ScreenMonitor;
import java.util.ArrayList;
import java.util.List;

/** Performs screen overview from menu. */
public class RuleScreenOverview extends NodeMenuRule {

  private final Pipeline.FeedbackReturner pipeline;
  private final TalkBackAnalytics analytics;

  public RuleScreenOverview(Pipeline.FeedbackReturner pipeline, TalkBackAnalytics analytics) {
    super(
        R.string.pref_show_context_menu_summarize_view_setting_key,
        R.bool.pref_show_context_menu_summarize_view_default);
    this.pipeline = pipeline;
    this.analytics = analytics;
  }

  @Override
  public boolean accept(Context context, AccessibilityNodeInfoCompat node) {
    return !ScreenMonitor.isDeviceLocked(context)
        && SettingsUtils.allowLinksOutOfSettings(context)
        && FeatureSupport.canTakeScreenShotByAccessibilityService()
        && GeminiConfiguration.screenOverviewEnabled(context);
  }

  @Override
  public List<ContextMenuItem> getMenuItemsForNode(
      Context context, AccessibilityNodeInfoCompat node, boolean includeAncestors) {

    List<ContextMenuItem> items = new ArrayList<>();

    final ScreenOverviewMenuItemOnClickListener menuItemOnClickListener =
        new ScreenOverviewMenuItemOnClickListener(context, node, pipeline, analytics);

    ContextMenuItem item =
        ContextMenu.createMenuItem(
            context,
            Menu.NONE,
            R.id.summarize_view_menu,
            ORDER_SUMMARIZE_VIEW,
            context.getString(R.string.title_summarize_view));
    item.setOnMenuItemClickListener(menuItemOnClickListener);
    item.setSkipRefocusEvents(true);
    item.setSkipWindowEvents(true);
    item.setDeferredType(DeferredType.WINDOWS_STABLE);
    items.add(item);

    return items;
  }

  @Override
  CharSequence getUserFriendlyMenuName(Context context) {
    return context.getString(R.string.title_summarize_view);
  }

  @Override
  boolean isSubMenu() {
    return false;
  }

  private static class ScreenOverviewMenuItemOnClickListener
      extends AbstractOnContextMenuItemClickListener {

    private final Context context;

    public ScreenOverviewMenuItemOnClickListener(
        Context context,
        AccessibilityNodeInfoCompat node,
        Pipeline.FeedbackReturner pipeline,
        TalkBackAnalytics analytics) {
      super(node, pipeline, analytics);
      this.context = context;
    }

    @Override
    public boolean onMenuItemClick(MenuItem item) {
      AiResultOutput.request(/* speak= */ false);
      Feedback.Part.Builder feedback =
          GeminiFunctionUtils.getPreferredScreenOverviewFeedback(context, node);
      return feedback != null && pipeline.returnFeedback(EVENT_ID_UNTRACKED, feedback);
    }
  }
}
