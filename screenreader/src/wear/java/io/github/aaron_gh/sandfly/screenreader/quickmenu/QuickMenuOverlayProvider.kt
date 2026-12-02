package io.github.aaron_gh.sandfly.screenreader.quickmenu

import android.content.Context
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.actor.SandFlyUIActor
import io.github.aaron_gh.sandfly.screenreader.flags.Flags

object QuickMenuOverlayProvider {
  @JvmStatic
  fun provideQuickMenuOverlays(
    context: Context,
    typeToOverlay: MutableMap<SandFlyUIActor.Type, QuickMenuOverlay>,
  ) {
    typeToOverlay.apply {
      this[SandFlyUIActor.Type.SELECTOR_MENU_ITEM_OVERLAY_MULTI_FINGER] =
        QuickMenuOverlay(context, R.layout.quick_menu_item_overlay)
      this[SandFlyUIActor.Type.SELECTOR_MENU_ITEM_OVERLAY_SINGLE_FINGER] =
        QuickMenuOverlay(context, R.layout.quick_menu_item_overlay_without_multifinger_gesture)

      if (Flags.ENABLE_COMPOSE_CONFIRMATION_DIALOG) {
        this[SandFlyUIActor.Type.SELECTOR_ITEM_ACTION_OVERLAY] =
          WearComposeQuickMenuOverlay(context)
        this[SandFlyUIActor.Type.GESTURE_OR_KEYBOARD_ACTION_OVERLAY] =
          WearComposeQuickMenuOverlay(context)
      } else {
        this[SandFlyUIActor.Type.SELECTOR_ITEM_ACTION_OVERLAY] =
          QuickMenuOverlay(context, R.layout.quick_menu_item_action_overlay)
        this[SandFlyUIActor.Type.GESTURE_OR_KEYBOARD_ACTION_OVERLAY] =
          QuickMenuOverlay(context, R.layout.quick_menu_item_action_overlay)
      }
    }
  }
}
