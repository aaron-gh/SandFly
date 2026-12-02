package io.github.aaron_gh.sandfly.screenreader.quickmenu

import android.content.Context
import android.view.ViewGroup
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalAccessibilityManager
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.wear.compose.material3.AppScaffold
import androidx.wear.compose.material3.ConfirmationDialogContent
import androidx.wear.compose.material3.ConfirmationDialogDefaults
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.confirmationDialogCurvedText
import io.github.aaron_gh.sandfly.material.theme.AccessibilitySuiteTheme
import io.github.aaron_gh.sandfly.screenreader.Feedback.SandFlyUI
import io.github.aaron_gh.sandfly.screenreader.R
import kotlinx.coroutines.delay

/**
 * An non-focusable Wear-specific overlay window to show what quick menu item or action is changed.
 * The focus shouldn't be changed while the overlay is showing or hiding.
 */
class WearComposeQuickMenuOverlay(context: Context) :
  QuickMenuOverlay(context, R.layout.quick_menu_item_action_overlay) {

  private var supportedCase: Boolean = false
  private var isVisible = false

  override fun setUI(sandFlyUI: SandFlyUI?) {
    supportedCase = sandFlyUI != null && sandFlyUI.item() in supportedSandFlyUiItem
    super.setUI(sandFlyUI)
  }

  override fun show(showIcon: Boolean) {
    val sandFlyUI = this.sandFlyUi
    if (supportedCase && sandFlyUI != null) {
      val composeContentView =
        ComposeView(context).apply {
          setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
          setContent {
            AccessibilitySuiteTheme {
              AppScaffold(timeText = {}) {
                ScreenScaffold {
                  A11yVolumeConfirmationDialog(visible = isVisible, sandFlyUI = sandFlyUI) {
                    hide()
                  }
                }
              }
            }
          }
        }
      rootView.removeAllViews()
      rootView.addView(
        composeContentView,
        ViewGroup.LayoutParams(
          ViewGroup.LayoutParams.MATCH_PARENT,
          ViewGroup.LayoutParams.MATCH_PARENT,
        ),
      )
      // We directly call SimpleOverlay#show.
      super.show()
      isVisible = true
    } else {
      super.show(showIcon)
    }
  }

  override fun hide() {
    isVisible = false
    if (supportedCase) {
      rootView.removeAllViews()
    }
    super.hide()
  }

  companion object {
    val supportedSandFlyUiItem =
      setOf(
        SandFlyUI.Item.ITEM_ACCESSIBILITY_VOLUME_DECREASE,
        SandFlyUI.Item.ITEM_ACCESSIBILITY_VOLUME_INCREASE,
        SandFlyUI.Item.ITEM_ACCESSIBILITY_VOLUME_MAXIMUM,
        SandFlyUI.Item.ITEM_ACCESSIBILITY_VOLUME_MINIMUM,
      )
  }
}

@Composable
fun A11yVolumeConfirmationDialog(
  visible: Boolean,
  sandFlyUI: SandFlyUI,
  onDismissListener: () -> Unit,
) {

  val iconResId = sandFlyUI.toIcon()
  val curvedTextResId = sandFlyUI.toCurvedText()
  val curvedText = stringResource(curvedTextResId)
  val curvedTextStyle = ConfirmationDialogDefaults.curvedTextStyle
  val currentOnDismissListener by rememberUpdatedState(onDismissListener)

  val a11yDurationMillis =
    LocalAccessibilityManager.current?.calculateRecommendedTimeoutMillis(
      originalTimeoutMillis = ConfirmationDialogDefaults.DurationMillis,
      containsIcons = true,
      containsText = true,
      containsControls = false,
    ) ?: ConfirmationDialogDefaults.DurationMillis
  LaunchedEffect(visible, sandFlyUI) {
    if (visible) {
      delay(a11yDurationMillis)
      currentOnDismissListener()
    }
  }

  ConfirmationDialogContent(
    curvedText = { confirmationDialogCurvedText(curvedText, curvedTextStyle) },
    colors = ConfirmationDialogDefaults.colors(),
  ) {
    Icon(
      painter = painterResource(iconResId),
      contentDescription = null,
      modifier = Modifier.size(ConfirmationDialogDefaults.IconSize),
    )
  }
}

private fun SandFlyUI.toIcon(): Int {
  return when (item()) {
    SandFlyUI.Item.ITEM_ACCESSIBILITY_VOLUME_DECREASE -> {
      R.drawable.volume_down_24px
    }
    SandFlyUI.Item.ITEM_ACCESSIBILITY_VOLUME_INCREASE -> {
      R.drawable.volume_up_24px
    }
    SandFlyUI.Item.ITEM_ACCESSIBILITY_VOLUME_MAXIMUM -> {
      R.drawable.volume_up_24px
    }
    SandFlyUI.Item.ITEM_ACCESSIBILITY_VOLUME_MINIMUM -> {
      R.drawable.volume_mute_24px
    }
    else -> {
      0
    }
  }
}

private fun SandFlyUI.toCurvedText(): Int {
  return when (item()) {
    SandFlyUI.Item.ITEM_ACCESSIBILITY_VOLUME_DECREASE -> {
      R.string.template_volume_change_volume_down_curved_text
    }
    SandFlyUI.Item.ITEM_ACCESSIBILITY_VOLUME_INCREASE -> {
      R.string.template_volume_change_volume_up_curved_text
    }
    SandFlyUI.Item.ITEM_ACCESSIBILITY_VOLUME_MAXIMUM -> {
      R.string.template_volume_change_maximum
    }
    SandFlyUI.Item.ITEM_ACCESSIBILITY_VOLUME_MINIMUM -> {
      R.string.template_volume_change_minimum
    }
    else -> {
      0
    }
  }
}
