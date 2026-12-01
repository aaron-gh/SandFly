/*
 * Copyright 2026 SandFly contributors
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

package com.google.android.accessibility.talkback.compositor.roledescription;

import static com.google.android.accessibility.talkback.compositor.roledescription.RoleDescriptionExtractor.DESCRIPTION_AFTER_NAME;
import static com.google.android.accessibility.talkback.compositor.roledescription.RoleDescriptionExtractor.DESCRIPTION_AFTER_ROLE;
import static com.google.android.accessibility.talkback.compositor.roledescription.RoleDescriptionExtractor.DESCRIPTION_AFTER_STATE;
import static com.google.android.accessibility.talkback.compositor.roledescription.RoleDescriptionExtractor.DESCRIPTION_FIRST;
import static com.google.android.accessibility.talkback.compositor.roledescription.RoleDescriptionExtractor.DESC_ORDER_NAME_ROLE_STATE_POSITION;
import static com.google.android.accessibility.talkback.compositor.roledescription.RoleDescriptionExtractor.DESC_ORDER_NAME_STATE_ROLE_POSITION;
import static com.google.android.accessibility.talkback.compositor.roledescription.RoleDescriptionExtractor.DESC_ORDER_ROLE_NAME_STATE_POSITION;
import static com.google.android.accessibility.talkback.compositor.roledescription.RoleDescriptionExtractor.DESC_ORDER_ROLE_STATE_NAME_POSITION;
import static com.google.android.accessibility.talkback.compositor.roledescription.RoleDescriptionExtractor.DESC_ORDER_STATE_NAME_ROLE_POSITION;
import static com.google.android.accessibility.talkback.compositor.roledescription.RoleDescriptionExtractor.DESC_ORDER_STATE_ROLE_NAME_POSITION;

import androidx.annotation.Nullable;
import com.google.android.accessibility.talkback.compositor.roledescription.RoleDescriptionExtractor.DescriptionOrder;
import com.google.android.accessibility.talkback.compositor.roledescription.RoleDescriptionExtractor.DescriptionPosition;
import com.google.common.collect.ImmutableSet;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;

/**
 * The stored value of Order of item details, such as {@code
 * pref_node_desc_order_value_name_state_description_role_pos}: the details of an item in the order
 * they are spoken. A value without the description, as stored before it could be moved, has it
 * right after the name.
 */
public final class ItemDetailsOrder {
  public static final String NAME = "name";
  public static final String ROLE = "role";
  public static final String STATE = "state";
  public static final String DESCRIPTION = "description";

  private static final String PREFIX = "pref_node_desc_order_value_";
  private static final String SUFFIX = "_pos";
  private static final ImmutableSet<String> ALL = ImmutableSet.of(NAME, ROLE, STATE, DESCRIPTION);

  private ItemDetailsOrder() {}

  /**
   * Returns the details in {@code value}, with the description after the name if {@code value}
   * leaves it out, or null if {@code value} isn't an order of the details.
   */
  public static @Nullable List<String> details(@Nullable String value) {
    if (value == null
        || !value.startsWith(PREFIX)
        || !value.endsWith(SUFFIX)
        || value.length() <= PREFIX.length() + SUFFIX.length()) {
      return null;
    }
    List<String> details =
        new ArrayList<>(
            Arrays.asList(
                value.substring(PREFIX.length(), value.length() - SUFFIX.length()).split("_")));
    if (!details.contains(DESCRIPTION)) {
      details.add(details.indexOf(NAME) + 1, DESCRIPTION);
    }
    return isOrder(details) ? details : null;
  }

  /**
   * Returns the stored value for {@code details}. With the description right after the name, the
   * value leaves it out, as before it could be moved, so that the value stays one of the orders of
   * older versions and the watch setting.
   */
  public static String value(List<String> details) {
    List<String> stored = new ArrayList<>(details);
    int description = stored.indexOf(DESCRIPTION);
    if (description > 0 && NAME.equals(stored.get(description - 1))) {
      stored.remove(description);
    }
    return PREFIX + String.join("_", stored) + SUFFIX;
  }

  /** Returns the order of the name, role and state in {@code details}. */
  @DescriptionOrder
  public static int descriptionOrder(List<String> details) {
    List<String> order = new ArrayList<>(details);
    order.remove(DESCRIPTION);
    return switch (String.join("_", order)) {
      case "role_name_state" -> DESC_ORDER_ROLE_NAME_STATE_POSITION;
      case "name_role_state" -> DESC_ORDER_NAME_ROLE_STATE_POSITION;
      case "name_state_role" -> DESC_ORDER_NAME_STATE_ROLE_POSITION;
      case "role_state_name" -> DESC_ORDER_ROLE_STATE_NAME_POSITION;
      case "state_role_name" -> DESC_ORDER_STATE_ROLE_NAME_POSITION;
      default -> DESC_ORDER_STATE_NAME_ROLE_POSITION;
    };
  }

  /** Returns where the description is in {@code details}. */
  @DescriptionPosition
  public static int descriptionPosition(List<String> details) {
    int index = details.indexOf(DESCRIPTION);
    if (index < 0) {
      return DESCRIPTION_AFTER_NAME;
    }
    if (index == 0) {
      return DESCRIPTION_FIRST;
    }
    return switch (details.get(index - 1)) {
      case ROLE -> DESCRIPTION_AFTER_ROLE;
      case STATE -> DESCRIPTION_AFTER_STATE;
      default -> DESCRIPTION_AFTER_NAME;
    };
  }

  private static boolean isOrder(List<String> details) {
    return details.size() == ALL.size() && new HashSet<>(details).equals(ALL);
  }
}
