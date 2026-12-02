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
import android.text.format.DateUtils
import com.google.android.accessibility.talkback.R
import java.util.Locale
import org.json.JSONArray
import org.json.JSONObject

/** A directory item as its reviews show it. [owner]: the account signed in uploaded it. */
data class ReviewItem(
  val id: String,
  val kind: DirectoryKind?,
  val name: String,
  val version: String?,
  val uploader: String?,
  val rating: Double?,
  val ratings: Int,
  val owner: Boolean,
)

/** A review of a directory item, or the uploader's response to one. Times are Unix seconds. */
data class DirectoryPost(
  val id: String,
  val isReview: Boolean,
  val itemId: String,
  val reviewId: String?,
  /** 1 to 5 for a review; 0 for a response. */
  val rating: Int,
  val text: String,
  val author: String?,
  val version: String?,
  val createdAt: Long,
  val editedAt: Long?,
  val revisions: Int,
  /** Written by the account signed in. */
  val mine: Boolean,
  /** Deleted by SandFly, shown only to its author (and a response also to the item's uploader). */
  val removed: Boolean,
  val removedReason: String?,
  val response: DirectoryPost?,
)

data class ReviewPage(val item: ReviewItem, val reviews: List<DirectoryPost>, val more: Boolean, val mine: DirectoryPost?)

/** One version of a review or response. */
data class PostRevision(val rating: Int, val text: String, val version: String?, val createdAt: Long, val bySupport: Boolean)

data class ReviewDetails(
  val item: ReviewItem,
  val review: DirectoryPost,
  val revisions: List<PostRevision>,
  val responseRevisions: List<PostRevision>,
)

/** Something the account is told about: a review, a response, or SandFly's change to its own. */
data class DirectoryNotification(
  val id: Long,
  /** "new", "edited", "support_deleted", "support_restored", "support_edited" or "support_revision_deleted". */
  val event: String,
  val isReview: Boolean,
  val reviewId: String,
  val itemName: String,
  val actor: String?,
  val rating: Int,
  val text: String?,
  val reason: String?,
  val createdAt: Long,
  val read: Boolean,
)

data class NotificationPage(val notifications: List<DirectoryNotification>, val more: Boolean, val unread: Int)

/** Reading reviews from the directory's answers, and how they are shown. */
object DirectoryReviews {
  /** The longest review or response text. */
  const val MAX_TEXT = 2000

  fun item(o: JSONObject) =
    ReviewItem(
      id = o.optString("id"),
      kind = DirectoryKind.entries.firstOrNull { it.api == o.optString("kind") },
      name = o.optString("name"),
      version = o.text("version"),
      uploader = o.text("uploader"),
      rating = if (o.isNull("rating")) null else o.optDouble("rating").takeUnless { it.isNaN() },
      ratings = o.optInt("ratings"),
      owner = o.optBoolean("owner"),
    )

  fun post(o: JSONObject): DirectoryPost? =
    DirectoryPost(
      id = o.optString("id").ifEmpty { return null },
      isReview = o.optString("kind") == "review",
      itemId = o.optString("item_id"),
      reviewId = o.text("review_id"),
      rating = o.optInt("rating"),
      text = o.optString("text"),
      author = o.text("author"),
      version = o.text("version"),
      createdAt = o.optLong("created_at"),
      editedAt = if (o.isNull("edited_at")) null else o.optLong("edited_at"),
      revisions = o.optInt("revisions"),
      mine = o.optBoolean("mine"),
      removed = o.optBoolean("removed"),
      removedReason = o.text("removed_reason"),
      response = o.optJSONObject("response")?.let(::post),
    )

  fun posts(array: JSONArray?): List<DirectoryPost> =
    (0 until (array?.length() ?: 0)).mapNotNull { array?.optJSONObject(it)?.let(::post) }

  fun revisions(array: JSONArray?): List<PostRevision> =
    (0 until (array?.length() ?: 0)).mapNotNull { i ->
      array?.optJSONObject(i)?.let {
        PostRevision(it.optInt("rating"), it.optString("text"), it.text("version"), it.optLong("created_at"), it.optBoolean("by_support"))
      }
    }

  fun notifications(array: JSONArray?): List<DirectoryNotification> =
    (0 until (array?.length() ?: 0)).mapNotNull { i ->
      val o = array?.optJSONObject(i) ?: return@mapNotNull null
      DirectoryNotification(
        id = o.optLong("id").takeIf { it > 0 } ?: return@mapNotNull null,
        event = o.optString("event"),
        isReview = o.optString("kind") == "review",
        reviewId = o.optString("review_id").ifEmpty { return@mapNotNull null },
        itemName = o.optString("item_name"),
        actor = o.text("actor"),
        rating = o.optInt("rating"),
        text = o.text("text"),
        reason = o.text("reason"),
        createdAt = o.optLong("created_at"),
        read = o.optBoolean("read"),
      )
    }

  /** "4 stars". */
  fun stars(context: Context, rating: Int): String =
    context.resources.getQuantityString(R.plurals.directory_stars, rating, rating)

  /** The average rating and number of reviews, or that there are none. */
  fun ratingSummary(context: Context, rating: Double?, ratings: Int): String =
    if (rating == null || ratings == 0) context.getString(R.string.directory_no_reviews)
    else
      context.resources.getQuantityString(
        R.plurals.directory_rating,
        ratings,
        String.format(Locale.getDefault(), "%.1f", rating),
        ratings,
      )

  /** A time in Unix seconds as a date and time. */
  fun date(context: Context, seconds: Long): String =
    DateUtils.formatDateTime(
      context,
      seconds * 1000,
      DateUtils.FORMAT_SHOW_DATE or DateUtils.FORMAT_SHOW_YEAR or DateUtils.FORMAT_SHOW_TIME or DateUtils.FORMAT_ABBREV_MONTH,
    )

  /** The title of a review row: its rating and author. */
  fun reviewTitle(context: Context, review: DirectoryPost): String =
    context.getString(R.string.directory_review_title, stars(context, review.rating), review.author.orEmpty())

  /** When a review or response was written and edited, and for which version. */
  fun written(context: Context, post: DirectoryPost): String {
    val parts = mutableListOf(date(context, post.createdAt))
    post.editedAt?.let { parts += context.getString(R.string.directory_review_edited, date(context, it)) }
    post.version?.let { parts += context.getString(R.string.directory_version, it) }
    return parts.joinToString(", ")
  }

  /** That SandFly deleted a review or response, with the reason given. */
  fun removed(context: Context, post: DirectoryPost): String =
    post.removedReason?.let { context.getString(R.string.directory_review_removed_reason, it) }
      ?: context.getString(R.string.directory_removed_by_sandfly)

  /** What a notification says, as its title. */
  fun notificationTitle(context: Context, n: DirectoryNotification): String {
    val id =
      if (n.isReview)
        when (n.event) {
          "new" -> R.string.directory_notification_review_new
          "edited" -> R.string.directory_notification_review_edited
          "support_deleted" -> R.string.directory_notification_review_deleted
          "support_restored" -> R.string.directory_notification_review_restored
          "support_edited" -> R.string.directory_notification_review_support_edited
          else -> R.string.directory_notification_review_revision_deleted
        }
      else
        when (n.event) {
          "new" -> R.string.directory_notification_response_new
          "edited" -> R.string.directory_notification_response_edited
          "support_deleted" -> R.string.directory_notification_response_deleted
          "support_restored" -> R.string.directory_notification_response_restored
          "support_edited" -> R.string.directory_notification_response_support_edited
          else -> R.string.directory_notification_response_revision_deleted
        }
    return context.getString(id, n.itemName)
  }

  /** What a notification shows below its title: who wrote what, or SandFly's reason. */
  fun notificationText(context: Context, n: DirectoryNotification): String? {
    if (n.event.startsWith("support_")) {
      return n.reason?.let { context.getString(R.string.directory_review_reason, it) }
    }
    val who =
      if (n.isReview && n.rating > 0) context.getString(R.string.directory_review_title, stars(context, n.rating), n.actor.orEmpty())
      else n.actor.orEmpty()
    return listOfNotNull(who.ifEmpty { null }, n.text).joinToString("\n").ifEmpty { null }
  }

  private fun JSONObject.text(key: String): String? = if (isNull(key)) null else optString(key).ifEmpty { null }
}
