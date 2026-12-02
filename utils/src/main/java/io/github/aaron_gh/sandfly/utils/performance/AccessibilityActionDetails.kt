package io.github.aaron_gh.sandfly.utils.performance

import io.github.aaron_gh.sandfly.utils.Role.ROLE_NONE
import io.github.aaron_gh.sandfly.utils.Role.RoleName

/**
 * Stores information about the performed action, data when performing
 * [AccessibilityAction][android.view.accessibility.AccessibilityNodeInfo.AccessibilityAction]
 * including execution time, action ID, timestamp and the result.
 */
data class AccessibilityActionDetails(
  val actionId: Int,
  // The time it takes to perform the action in million seconds.
  val processingTime: Long,
  // The time when the action is finished in milliseconds.
  val finishedUpTime: Long,
  val success: Boolean,
  val nodeIsTextEntryKey: Boolean,
  val nodeIsInImeWindow: Boolean,
  val nodeHashCode: Int,
  @RoleName val role: Int = ROLE_NONE,
)
