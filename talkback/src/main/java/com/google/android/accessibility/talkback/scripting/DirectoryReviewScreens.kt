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

import android.os.Bundle
import android.text.InputType
import android.view.View
import androidx.fragment.app.Fragment
import androidx.preference.Preference
import androidx.preference.PreferenceFragmentCompat
import androidx.preference.PreferenceGroup
import com.google.android.accessibility.talkback.R
import com.google.android.accessibility.talkback.account.AccountDialogs
import com.google.android.accessibility.talkback.account.SandflyAccount
import com.google.android.accessibility.talkback.notifications.NotificationCodeFragment

/** Opens [screen] with [arguments] from a settings screen. */
fun PreferenceFragmentCompat.openScreen(screen: Class<out Fragment>, arguments: Bundle.() -> Unit) {
  onPreferenceTreeClick(
    Preference(requireContext()).apply {
      fragment = screen.name
      extras.arguments()
    }
  )
}

/** Opens the reviews of the directory item [id], named [name]. */
fun PreferenceFragmentCompat.openReviews(id: String, name: String) =
  openScreen(DirectoryReviewsFragment::class.java) {
    putString(DirectoryReviewsFragment.ARG_ITEM, id)
    putString(DirectoryReviewsFragment.ARG_NAME, name)
  }

/** What review screens share: rows that show text, and the dialogs that write and report. */
abstract class DirectoryReviewScreen(title: Int) : NotificationCodeFragment(title) {
  protected fun PreferenceGroup.info(title: CharSequence, summary: CharSequence? = null): Preference =
    action(title, summary) {}.also { it.isSelectable = false }

  /** Asks for a rating and a text, filled in from [current], and writes the review. */
  protected fun askReview(itemId: String, name: String, current: DirectoryPost?, done: () -> Unit) {
    val choices = (5 downTo 1).map { DirectoryReviews.stars(requireContext(), it) }
    val choice = DialogChoice(getString(R.string.directory_review_rating), choices, current?.let { 5 - it.rating } ?: 0)
    askText(
      title = getString(if (current == null) R.string.directory_review_write_title else R.string.directory_review_edit_title, name),
      text = current?.text.orEmpty(),
      hint = getString(R.string.directory_review_text),
      inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES,
      choice = choice,
    ) { text, _, _ ->
      if (text.length > DirectoryReviews.MAX_TEXT) return@askText getString(R.string.directory_review_error_text)
      val rating = 5 - choice.selected
      val context = requireContext().applicationContext
      AccountDialogs.background(this, { SandflyDirectory.writeReview(context, itemId, rating, text) }) { result ->
        result.exceptionOrNull()?.let { AccountDialogs.show(this, SandflyDirectory.reviewMessageOf(context, it)) }
        done()
      }
      null
    }
  }

  /** Asks for the reason, and reports the review or response [post]. */
  protected fun askReport(post: DirectoryPost) {
    val context = requireContext().applicationContext
    AccountDialogs.askText(
      this,
      getString(if (post.isReview) R.string.directory_review_report_title else R.string.directory_response_report_title, post.author.orEmpty()),
      getString(R.string.directory_report_message),
      getString(R.string.directory_report_reason),
      InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES,
      "",
      1000,
      multiLine = true,
    ) { reason ->
      if (reason.isBlank()) return@askText
      AccountDialogs.background(this, { SandflyDirectory.reportPost(post.id, reason) }) { result ->
        result.fold(
          { toast(R.string.directory_reported) },
          { AccountDialogs.show(this, SandflyDirectory.reviewMessageOf(context, it)) },
        )
      }
    }
  }

  /** Asks before deleting the account's own review or response [post]. */
  protected fun confirmDelete(post: DirectoryPost, done: () -> Unit) {
    confirm(
      getString(if (post.isReview) R.string.directory_review_delete_message else R.string.directory_response_delete_message),
      R.string.directory_delete,
    ) {
      val context = requireContext().applicationContext
      AccountDialogs.background(this, { SandflyDirectory.deletePost(context, post) }) { result ->
        result.exceptionOrNull()?.let { AccountDialogs.show(this, SandflyDirectory.reviewMessageOf(context, it)) }
        done()
      }
    }
  }
}

/**
 * The reviews of a directory item, newest first, with the account's own review, or a row to write
 * one. Choosing a review opens it with its response and revisions.
 */
class DirectoryReviewsFragment : DirectoryReviewScreen(R.string.directory_reviews) {
  private val itemId: String by lazy { arguments?.getString(ARG_ITEM).orEmpty() }
  private var item: ReviewItem? = null
  private var reviews: List<DirectoryPost>? = null
  private var mine: DirectoryPost? = null
  private var more = false
  private var loading = false
  private var error: String? = null
  /** Counts loads, so that a page for an earlier load is dropped. */
  private var generation = 0

  override fun getTitle(): CharSequence =
    arguments?.getString(ARG_NAME)?.let { getString(R.string.directory_reviews_of, it) } ?: getText(R.string.directory_reviews)

  override fun onResume() {
    super.onResume()
    // Also on return from a review, which may have changed.
    if (!loading) load(reset = true)
  }

  override fun build(screen: PreferenceGroup) {
    val context = requireContext()
    val item = item
    val shown = reviews.orEmpty()
    if (item != null) screen.info(DirectoryReviews.ratingSummary(context, item.rating, item.ratings))
    when {
      error != null && reviews == null -> {
        screen.info(error.orEmpty())
        screen.action(getString(R.string.script_source_retry)) { load(reset = true) }
      }
      reviews == null -> screen.info(getString(R.string.script_source_loading))
    }
    if (item != null) {
      val own = mine
      when {
        own != null -> {
          val lines = mutableListOf(DirectoryReviews.reviewTitle(context, own))
          if (own.removed) lines += DirectoryReviews.removed(context, own)
          own.text.ifEmpty { null }?.let { lines += it }
          screen.action(getString(R.string.directory_review_yours), lines.joinToString("\n")) { openReview(own.id) }
        }
        !item.owner ->
          screen.action(getString(R.string.directory_review_write)) {
            // Signed in, the list shows the account's own review, if it has one, to edit.
            if (SandflyAccount.get(context) == null) AccountDialogs.signIn(this) { load(reset = true) }
            else askReview(item.id, item.name, null) { load(reset = true) }
          }
      }
    }
    shown.filterNot { it.id == mine?.id }.forEach { review -> screen.action(DirectoryReviews.reviewTitle(context, review), summaryOf(review)) { openReview(review.id) } }
    if (more) {
      screen.action(getString(if (loading) R.string.script_source_loading else R.string.directory_more)) {
        if (!loading) load(reset = false)
      }
    }
  }

  private fun summaryOf(review: DirectoryPost): String {
    val context = requireContext()
    val lines = mutableListOf(DirectoryReviews.written(context, review))
    review.text.ifEmpty { null }?.let { lines += it }
    review.response?.let { response ->
      lines += getString(R.string.directory_response_from, response.author.orEmpty(), response.text)
    }
    return lines.joinToString("\n")
  }

  private fun openReview(id: String) =
    openScreen(DirectoryReviewFragment::class.java) { putString(DirectoryReviewFragment.ARG_REVIEW, id) }

  private fun load(reset: Boolean) {
    val load = if (reset) ++generation else generation
    val offset = if (reset) 0 else reviews?.size ?: 0
    loading = true
    if (reset) error = null
    rebuild()
    val context = requireContext().applicationContext
    AccountDialogs.background(this, { SandflyDirectory.reviews(context, itemId, offset) }) { result ->
      if (load != generation) return@background
      loading = false
      result.fold(
        { page ->
          item = page.item
          reviews = if (reset) page.reviews else reviews.orEmpty() + page.reviews
          more = page.more
          mine = page.mine
        },
        {
          val message = SandflyDirectory.reviewMessageOf(context, it)
          if (reviews == null) error = message else AccountDialogs.show(this, message)
        },
      )
      rebuild()
    }
  }

  companion object {
    const val ARG_ITEM = "item"
    const val ARG_NAME = "name"
  }
}

/**
 * A review with the uploader's response and the revisions of both. Its author edits or deletes it,
 * the item's uploader responds, and others report it.
 */
class DirectoryReviewFragment : DirectoryReviewScreen(R.string.directory_review) {
  private val id: String by lazy { arguments?.getString(ARG_REVIEW).orEmpty() }
  private var details: ReviewDetails? = null
  private var error: String? = null
  private var loading = false

  override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
    super.onViewCreated(view, savedInstanceState)
    if (details == null && !loading) load()
  }

  override fun build(screen: PreferenceGroup) {
    val context = requireContext()
    val details = details
    if (details == null) {
      if (error != null) {
        screen.info(error.orEmpty())
        screen.action(getString(R.string.script_source_retry)) { load() }
      } else {
        screen.info(getString(R.string.script_source_loading))
      }
      return
    }
    val item = details.item
    val review = details.review
    screen.info(getString(R.string.directory_review_of, item.name), DirectoryReviews.ratingSummary(context, item.rating, item.ratings))
    val lines = mutableListOf(DirectoryReviews.written(context, review))
    if (review.removed) lines += DirectoryReviews.removed(context, review)
    review.text.ifEmpty { null }?.let { lines += it }
    screen.action(DirectoryReviews.reviewTitle(context, review), lines.joinToString("\n")) { chooseForReview(details) }
    val response = review.response
    if (response != null) {
      val category = screen.category(R.string.directory_response)
      val responseLines = mutableListOf(DirectoryReviews.written(context, response))
      if (response.removed) responseLines += DirectoryReviews.removed(context, response)
      responseLines += response.text
      category.action(getString(R.string.directory_response_by, response.author.orEmpty()), responseLines.joinToString("\n")) {
        chooseForResponse(details, response)
      }
    } else if (item.owner && !review.removed) {
      screen.action(getString(R.string.directory_respond)) { askResponse(details, null) }
    }
    if (details.revisions.size > 1) {
      val category = screen.category(R.string.directory_review_revisions)
      details.revisions.forEach { category.info(revisionTitle(it, rated = true), it.text.ifEmpty { null }) }
    }
    if (details.responseRevisions.size > 1) {
      val category = screen.category(R.string.directory_response_revisions)
      details.responseRevisions.forEach { category.info(revisionTitle(it, rated = false), it.text) }
    }
  }

  private fun revisionTitle(revision: PostRevision, rated: Boolean): String {
    val context = requireContext()
    val parts = mutableListOf(DirectoryReviews.date(context, revision.createdAt))
    if (rated && revision.rating > 0) parts += DirectoryReviews.stars(context, revision.rating)
    revision.version?.let { parts += getString(R.string.directory_version, it) }
    if (revision.bySupport) parts += getString(R.string.directory_review_edited_by_sandfly)
    return parts.joinToString(", ")
  }

  private fun chooseForReview(details: ReviewDetails) {
    val review = details.review
    val actions = mutableListOf<Pair<CharSequence, () -> Unit>>()
    if (review.mine) {
      if (!review.removed) {
        actions += getString(R.string.directory_review_edit) to { askReview(details.item.id, details.item.name, review) { load() } }
      }
      actions += getString(R.string.directory_review_delete) to { confirmDelete(review) { close() } }
    } else {
      if (details.item.owner && review.response == null) actions += getString(R.string.directory_respond) to { askResponse(details, null) }
      actions += getString(R.string.directory_report) to { askReport(review) }
    }
    choose(DirectoryReviews.reviewTitle(requireContext(), review), actions.map { it.first }) { actions[it].second() }
  }

  private fun chooseForResponse(details: ReviewDetails, response: DirectoryPost) {
    val actions = mutableListOf<Pair<CharSequence, () -> Unit>>()
    if (response.mine) {
      if (!response.removed) actions += getString(R.string.directory_response_edit) to { askResponse(details, response) }
      actions += getString(R.string.directory_response_delete) to { confirmDelete(response) { load() } }
    } else {
      actions += getString(R.string.directory_report) to { askReport(response) }
    }
    choose(getString(R.string.directory_response_by, response.author.orEmpty()), actions.map { it.first }) { actions[it].second() }
  }

  private fun askResponse(details: ReviewDetails, current: DirectoryPost?) {
    askText(
      title = getString(R.string.directory_response_title, details.review.author.orEmpty()),
      text = current?.text.orEmpty(),
      inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES,
    ) { text, _, _ ->
      if (text.isEmpty()) return@askText null
      if (text.length > DirectoryReviews.MAX_TEXT) return@askText getString(R.string.directory_review_error_text)
      val context = requireContext().applicationContext
      AccountDialogs.background(this, { SandflyDirectory.writeResponse(context, details.review.id, text) }) { result ->
        result.exceptionOrNull()?.let { AccountDialogs.show(this, SandflyDirectory.reviewMessageOf(context, it)) }
        load()
      }
      null
    }
  }

  /** After the account deleted its review: back to the list, or the screen closes. */
  private fun close() {
    if (!isAdded) return
    if (!parentFragmentManager.popBackStackImmediate()) activity?.finish()
  }

  private fun load() {
    loading = true
    val context = requireContext().applicationContext
    AccountDialogs.background(this, { SandflyDirectory.review(context, id) }) { result ->
      loading = false
      result.fold(
        {
          details = it
          error = null
        },
        { error = SandflyDirectory.reviewMessageOf(context, it) },
      )
      rebuild()
    }
  }

  companion object {
    /** The review, or a response to it. */
    const val ARG_REVIEW = "review"
  }
}

/**
 * The account's notifications about reviews: reviews of its uploads, responses to its reviews, and
 * SandFly's changes to what it wrote. Opening the screen marks them read.
 */
class DirectoryNotificationsFragment : DirectoryReviewScreen(R.string.directory_notifications) {
  private var notifications: List<DirectoryNotification>? = null
  private var more = false
  private var loading = false
  private var error: String? = null

  override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
    super.onViewCreated(view, savedInstanceState)
    if (notifications == null && !loading) load(reset = true)
  }

  override fun build(screen: PreferenceGroup) {
    val context = requireContext()
    if (SandflyAccount.get(context) == null) {
      screen.action(getString(R.string.account_title), AccountDialogs.summary(context)) {
        AccountDialogs.manage(this) { load(reset = true) }
      }
      return
    }
    val shown = notifications.orEmpty()
    when {
      error != null && notifications == null -> {
        screen.info(error.orEmpty())
        screen.action(getString(R.string.script_source_retry)) { load(reset = true) }
      }
      notifications == null -> screen.info(getString(R.string.script_source_loading))
      shown.isEmpty() -> screen.info(getString(R.string.directory_no_notifications))
    }
    shown.forEach { n ->
      val lines = mutableListOf<String>()
      if (!n.read) lines += getString(R.string.directory_notification_unread)
      lines += DirectoryReviews.date(context, n.createdAt)
      DirectoryReviews.notificationText(context, n)?.let { lines += it }
      screen.action(DirectoryReviews.notificationTitle(context, n), lines.joinToString("\n")) {
        openScreen(DirectoryReviewFragment::class.java) { putString(DirectoryReviewFragment.ARG_REVIEW, n.reviewId) }
      }
    }
    if (more) {
      screen.action(getString(if (loading) R.string.script_source_loading else R.string.directory_more)) {
        if (!loading) load(reset = false)
      }
    }
  }

  private fun load(reset: Boolean) {
    val context = requireContext().applicationContext
    if (SandflyAccount.get(context) == null) {
      rebuild()
      return
    }
    loading = true
    if (reset) {
      notifications = null
      error = null
    }
    rebuild()
    val offset = notifications?.size ?: 0
    AccountDialogs.background(
      this,
      {
        val page = SandflyDirectory.notifications(context, offset)
        // Read once shown; the rows still say which were unread.
        page.notifications.maxOfOrNull { it.id }?.let { newest ->
          if (page.notifications.any { !it.read }) SandflyDirectory.markNotificationsRead(context, newest)
          DirectoryInbox.seen(context, newest)
        }
        page
      },
    ) { result ->
      loading = false
      result.fold(
        { page ->
          notifications = notifications.orEmpty() + page.notifications
          more = page.more
        },
        {
          val message = SandflyDirectory.reviewMessageOf(context, it)
          if (notifications == null) error = message else AccountDialogs.show(this, message)
        },
      )
      rebuild()
    }
  }
}
