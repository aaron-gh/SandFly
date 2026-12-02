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

package io.github.aaron_gh.sandfly.screenreader.menurules;

import static io.github.aaron_gh.sandfly.screenreader.contextmenu.TalkbackMenuProcessor.ORDER_IMAGE_CAPTION;
import static io.github.aaron_gh.sandfly.utils.Performance.EVENT_ID_UNTRACKED;

import android.content.Context;
import android.view.Menu;
import android.view.MenuItem;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import io.github.aaron_gh.sandfly.screenreader.ActorState;
import io.github.aaron_gh.sandfly.screenreader.Feedback;
import io.github.aaron_gh.sandfly.screenreader.Pipeline;
import io.github.aaron_gh.sandfly.screenreader.R;
import io.github.aaron_gh.sandfly.screenreader.actor.ImageCaptioner;
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.AiResultOutput;
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.GeminiFunctionUtils;
import io.github.aaron_gh.sandfly.screenreader.analytics.TalkBackAnalytics;
import io.github.aaron_gh.sandfly.screenreader.contextmenu.AbstractOnContextMenuItemClickListener;
import io.github.aaron_gh.sandfly.screenreader.contextmenu.ContextMenu;
import io.github.aaron_gh.sandfly.screenreader.contextmenu.ContextMenuItem;
import io.github.aaron_gh.sandfly.screenreader.contextmenu.ContextMenuItem.DeferredType;
import io.github.aaron_gh.sandfly.utils.SettingsUtils;
import io.github.aaron_gh.sandfly.utils.monitor.ScreenMonitor;
import java.util.ArrayList;
import java.util.List;

/** Performs image captions from menu. */
public class RuleImageCaption extends NodeMenuRule {
  private final Pipeline.FeedbackReturner pipeline;
  private final ActorState actorState;
  private final TalkBackAnalytics analytics;

  public RuleImageCaption(
      Pipeline.FeedbackReturner pipeline, ActorState actorState, TalkBackAnalytics analytics) {
    super(
        R.string.pref_show_context_menu_image_caption_setting_key,
        R.bool.pref_show_context_menu_image_caption_default);
    this.pipeline = pipeline;
    this.actorState = actorState;
    this.analytics = analytics;
  }

  @Override
  public boolean accept(Context context, AccessibilityNodeInfoCompat node) {
    // Manual-caption item is shown for ALL views the device's not in locked, SUW and can run image
    // caption.
    return !ScreenMonitor.isDeviceLocked(context)
        && SettingsUtils.allowLinksOutOfSettings(context)
        && ImageCaptioner.supportsImageCaption(context);
  }

  @Override
  public List<ContextMenuItem> getMenuItemsForNode(
      Context context, AccessibilityNodeInfoCompat node, boolean includeAncestors) {
    List<ContextMenuItem> items = new ArrayList<>();

    ContextMenuItem item =
        ContextMenu.createMenuItem(
            context,
            Menu.NONE,
            R.id.image_caption_menu,
            ORDER_IMAGE_CAPTION,
            context.getString(R.string.title_image_caption));

    final ImageCaptionMenuItemOnClickListener menuItemOnClickListener =
        new ImageCaptionMenuItemOnClickListener(context, actorState, node, pipeline, analytics);
    item.setOnMenuItemClickListener(menuItemOnClickListener);

    item.setSkipRefocusEvents(true);
    item.setSkipWindowEvents(true);
    item.setDeferredType(DeferredType.WINDOWS_STABLE);
    items.add(item);

    return items;
  }

  @Override
  CharSequence getUserFriendlyMenuName(Context context) {
    return context.getString(R.string.title_image_caption);
  }

  @Override
  boolean isSubMenu() {
    return false;
  }

  private static class ImageCaptionMenuItemOnClickListener
      extends AbstractOnContextMenuItemClickListener {
    private final Context context;
    private final ActorState actorState;

    private ImageCaptionMenuItemOnClickListener(
        Context context,
        ActorState actorState,
        AccessibilityNodeInfoCompat node,
        Pipeline.FeedbackReturner pipeline,
        TalkBackAnalytics analytics) {
      super(node, pipeline, analytics);
      this.context = context;
      this.actorState = actorState;
    }

    @Override
    public boolean onMenuItemClick(MenuItem item) {
      AiResultOutput.request(/* speak= */ false);
      Feedback.Part.Builder feedback =
          GeminiFunctionUtils.getPreferredImageDescriptionFeedback(context, actorState, node);
      return feedback != null && pipeline.returnFeedback(EVENT_ID_UNTRACKED, feedback);
    }
  }
}
