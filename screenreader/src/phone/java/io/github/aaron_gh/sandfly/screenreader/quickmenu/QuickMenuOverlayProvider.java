package io.github.aaron_gh.sandfly.screenreader.quickmenu;

import android.content.Context;
import io.github.aaron_gh.sandfly.screenreader.R;
import io.github.aaron_gh.sandfly.screenreader.actor.SandFlyUIActor;
import java.util.Map;

/** Provides {@link QuickMenuOverlay} for different {@link SandFlyUIActor.Type}s on Handset. */
public final class QuickMenuOverlayProvider {

  public static void provideQuickMenuOverlays(
      Context context, Map<SandFlyUIActor.Type, QuickMenuOverlay> typeToOverlay) {
    typeToOverlay.put(
        SandFlyUIActor.Type.SELECTOR_MENU_ITEM_OVERLAY_MULTI_FINGER,
        new QuickMenuOverlay(context, R.layout.quick_menu_item_overlay));
    typeToOverlay.put(
        SandFlyUIActor.Type.SELECTOR_MENU_ITEM_OVERLAY_SINGLE_FINGER,
        new QuickMenuOverlay(
            context, R.layout.quick_menu_item_overlay_without_multifinger_gesture));
    typeToOverlay.put(
        SandFlyUIActor.Type.SELECTOR_ITEM_ACTION_OVERLAY,
        new QuickMenuOverlay(context, R.layout.quick_menu_item_action_overlay));
    typeToOverlay.put(
        SandFlyUIActor.Type.GESTURE_OR_KEYBOARD_ACTION_OVERLAY,
        new QuickMenuOverlay(context, R.layout.quick_menu_item_action_overlay));
  }

  private QuickMenuOverlayProvider() {}
}
