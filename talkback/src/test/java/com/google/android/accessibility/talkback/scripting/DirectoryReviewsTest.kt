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

package com.google.android.accessibility.talkback.scripting

import android.content.Context
import java.util.Locale
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class DirectoryReviewsTest {
  private val context: Context = RuntimeEnvironment.getApplication()

  @Before
  fun setUp() {
    Locale.setDefault(Locale.US)
  }

  private fun notification(id: Long, event: String, kind: String = "review", read: Boolean = false) =
    JSONObject()
      .put("id", id)
      .put("event", event)
      .put("kind", kind)
      .put("post_id", "p$id")
      .put("review_id", "r$id")
      .put("item_id", "i")
      .put("item_name", "Clock")
      .put("actor", "Alex")
      .put("rating", if (kind == "review") 4 else JSONObject.NULL)
      .put("text", "Works.")
      .put("reason", if (event.startsWith("support_")) "Personal details" else JSONObject.NULL)
      .put("created_at", 1_800_000_000L)
      .put("read", read)

  @Test
  fun reviewsAndResponsesAreRead() {
    val review =
      DirectoryReviews.post(
        JSONObject()
          .put("id", "r1")
          .put("kind", "review")
          .put("item_id", "i1")
          .put("review_id", JSONObject.NULL)
          .put("rating", 3)
          .put("text", "")
          .put("author", "Alex")
          .put("version", "1.2")
          .put("created_at", 1_800_000_000L)
          .put("edited_at", JSONObject.NULL)
          .put("revisions", 1)
          .put("mine", true)
          .put(
            "response",
            JSONObject()
              .put("id", "s1")
              .put("kind", "response")
              .put("item_id", "i1")
              .put("review_id", "r1")
              .put("text", "Thanks")
              .put("author", "Sam")
              .put("created_at", 1_800_000_100L)
              .put("edited_at", 1_800_000_200L)
              .put("revisions", 2)
              .put("mine", false)
              .put("removed", true)
              .put("removed_reason", "Rude"),
          ),
      )!!
    assertTrue(review.isReview)
    assertEquals(3, review.rating)
    assertNull(review.reviewId)
    assertNull(review.editedAt)
    assertTrue(review.mine)
    val response = review.response!!
    assertFalse(response.isReview)
    assertEquals("r1", response.reviewId)
    assertEquals(1_800_000_200L, response.editedAt)
    assertTrue(response.removed)
    assertEquals("Removed by SandFly: Rude", DirectoryReviews.removed(context, response))
    assertNull(DirectoryReviews.post(JSONObject().put("kind", "review")))
  }

  @Test
  fun ratingsAreSummed() {
    assertEquals("No reviews", DirectoryReviews.ratingSummary(context, null, 0))
    assertEquals("Rated 4.5 of 5, 12 reviews", DirectoryReviews.ratingSummary(context, 4.5, 12))
    assertEquals("Rated 5.0 of 5, 1 review", DirectoryReviews.ratingSummary(context, 5.0, 1))
    val item = DirectoryReviews.item(JSONObject().put("id", "i").put("kind", "script").put("name", "N").put("rating", JSONObject.NULL).put("ratings", 0).put("owner", true))
    assertNull(item.rating)
    assertEquals(DirectoryKind.SCRIPT, item.kind)
    assertTrue(item.owner)
  }

  @Test
  fun notificationsSayWhatHappened() {
    val list =
      DirectoryReviews.notifications(
        JSONArray()
          .put(notification(3, "new"))
          .put(notification(2, "new", kind = "response"))
          .put(notification(1, "support_deleted"))
          .put(JSONObject().put("id", 0))
      )
    assertEquals(3, list.size)
    assertEquals("New review of Clock", DirectoryReviews.notificationTitle(context, list[0]))
    assertEquals("4 stars, Alex\nWorks.", DirectoryReviews.notificationText(context, list[0]))
    assertEquals("Response to your review of Clock", DirectoryReviews.notificationTitle(context, list[1]))
    assertEquals("Alex\nWorks.", DirectoryReviews.notificationText(context, list[1]))
    assertEquals("SandFly deleted your review of Clock", DirectoryReviews.notificationTitle(context, list[2]))
    assertEquals("Reason: Personal details", DirectoryReviews.notificationText(context, list[2]))
  }

  @Test
  fun onlyUnreadNotificationsAfterTheLastArePosted() {
    val list =
      DirectoryReviews.notifications(
        JSONArray().put(notification(5, "new")).put(notification(4, "edited", read = true)).put(notification(3, "new")).put(notification(2, "new"))
      )
    assertEquals(listOf(3L, 5L), DirectoryInbox.toPost(list, after = 2).map { it.id })
  }
}
