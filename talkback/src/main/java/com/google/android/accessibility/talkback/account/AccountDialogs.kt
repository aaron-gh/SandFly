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

package com.google.android.accessibility.talkback.account

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.text.InputFilter
import android.text.InputType
import android.view.View
import android.view.WindowManager
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.google.android.accessibility.talkback.R
import com.google.android.accessibility.utils.widget.KeyboardSafeEditText
import java.util.concurrent.Executors

/**
 * Signing in to a SandFly account, and the account's row on the screens that use it: the SandFly
 * directory and Settings sync.
 */
object AccountDialogs {
  private val executor = Executors.newSingleThreadExecutor()
  private val main by lazy { Handler(Looper.getMainLooper()) }

  /** The summary of the account's row: its name and address, or that none is signed in. */
  @JvmStatic
  fun summary(context: Context): String =
    SandflyAccount.get(context)?.let { context.getString(R.string.account_signed_in_as, it.name, it.email) }
      ?: context.getString(R.string.account_not_signed_in)

  /**
   * What the account's row does: signs in, or offers to change the name or sign out. Calls
   * [changed] after any change.
   */
  @JvmStatic
  fun manage(fragment: Fragment, changed: () -> Unit) {
    val context = fragment.requireContext()
    val account = SandflyAccount.get(context)
    if (account == null) {
      signIn(fragment, changed)
      return
    }
    val choices = arrayOf(context.getString(R.string.account_name), context.getString(R.string.account_sign_out))
    AlertDialog.Builder(context)
      .setTitle(context.getString(R.string.account_signed_in_as, account.name, account.email))
      .setItems(choices) { _, which ->
        val app = context.applicationContext
        if (which == 0) {
          askName(fragment, account.name) { name ->
            background(fragment, { SandflyAccount.rename(app, name) }) { result ->
              result.exceptionOrNull()?.let { show(fragment, messageOf(context, it)) }
              changed()
            }
          }
        } else {
          background(fragment, { SandflyAccount.signOut(app) }) { changed() }
        }
      }
      .setNegativeButton(android.R.string.cancel, null)
      .show()
  }

  /** Runs [then] once an account is signed in, signing in first if needed. */
  @JvmStatic
  fun withAccount(fragment: Fragment, then: () -> Unit) {
    if (SandflyAccount.get(fragment.requireContext()) != null) then() else signIn(fragment, then)
  }

  /** Asks for an email address, sends it a code, and signs in with the code. */
  @JvmStatic
  fun signIn(fragment: Fragment, then: () -> Unit) {
    val context = fragment.requireContext()
    askText(
      fragment,
      context.getString(R.string.account_sign_in),
      context.getString(R.string.account_sign_in_message),
      context.getString(R.string.account_email),
      InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS,
      "",
      254,
    ) { email ->
      if (email.isBlank()) return@askText
      background(fragment, { SandflyAccount.startSignIn(email) }) { result ->
        result.fold({ askCode(fragment, email, then) }, { show(fragment, messageOf(context, it)) })
      }
    }
  }

  private fun askCode(fragment: Fragment, email: String, then: () -> Unit) {
    val context = fragment.requireContext()
    askText(
      fragment,
      context.getString(R.string.account_sign_in),
      context.getString(R.string.account_code_message, email),
      context.getString(R.string.account_code),
      InputType.TYPE_CLASS_NUMBER,
      "",
      6,
    ) { code ->
      if (code.isNotBlank()) verify(fragment, email, code, null, then)
    }
  }

  private fun verify(fragment: Fragment, email: String, code: String, name: String?, then: () -> Unit) {
    val context = fragment.requireContext().applicationContext
    background(fragment, { SandflyAccount.signIn(context, email, code, name) }) { result ->
      result.fold(
        { then() },
        { error ->
          // A new account: the name to show on its uploads.
          if (error is AccountException && error.code == "name") {
            askName(fragment, null) { verify(fragment, email, code, it, then) }
          } else {
            show(fragment, messageOf(context, error))
          }
        },
      )
    }
  }

  /** Asks for the name shown on uploads. */
  @JvmStatic
  fun askName(fragment: Fragment, current: String?, onName: (String) -> Unit) {
    val context = fragment.requireContext()
    askText(
      fragment,
      context.getString(R.string.account_name),
      context.getString(R.string.account_name_message),
      context.getString(R.string.account_name),
      InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_WORDS,
      current.orEmpty(),
      40,
    ) { name ->
      if (name.isNotBlank()) onName(name)
    }
  }

  /** What a failed account request means. Other errors give their message. */
  @JvmStatic
  fun messageOf(context: Context, error: Throwable): String {
    if (error !is AccountException) {
      return context.getString(R.string.account_failed, error.message ?: error.javaClass.simpleName)
    }
    return when (error.code) {
      "rate" -> context.getString(R.string.account_error_rate)
      "email" -> context.getString(R.string.account_error_email)
      "code" -> context.getString(R.string.account_error_code)
      "name" -> context.getString(R.string.account_error_name)
      "unavailable" -> context.getString(R.string.account_error_unavailable)
      "token" -> context.getString(R.string.account_error_token)
      "account_banned" -> context.getString(R.string.account_error_banned)
      else -> context.getString(R.string.account_failed, "HTTP ${error.status} ${error.code}")
    }
  }

  /** Runs [work] off the main thread, then [done] on it while [fragment] is shown. */
  fun <T> background(fragment: Fragment, work: () -> T, done: (Result<T>) -> Unit) {
    executor.execute {
      val result = runCatching(work)
      main.post { if (fragment.isAdded) done(result) }
    }
  }

  fun show(fragment: Fragment, message: CharSequence) {
    if (!fragment.isAdded) return
    AlertDialog.Builder(fragment.requireContext())
      .setMessage(message)
      .setPositiveButton(android.R.string.ok, null)
      .show()
  }

  /** A dialog with one text field, labelled [label], below [message]. */
  fun askText(
    fragment: Fragment,
    title: CharSequence,
    message: CharSequence?,
    label: CharSequence,
    inputType: Int,
    initial: String,
    maxLength: Int,
    multiLine: Boolean = false,
    onOk: (String) -> Unit,
  ) {
    if (!fragment.isAdded) return
    val context = fragment.requireContext()
    val padding = (24 * context.resources.displayMetrics.density).toInt()
    val field: EditText =
      KeyboardSafeEditText(context).apply {
        id = View.generateViewId()
        this.inputType = inputType or if (multiLine) InputType.TYPE_TEXT_FLAG_MULTI_LINE else 0
        isSingleLine = !multiLine
        filters = arrayOf(InputFilter.LengthFilter(maxLength))
        setText(initial)
      }
    val layout =
      LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(padding, 0, padding, 0)
        addView(TextView(context).apply { text = label; labelFor = field.id })
        addView(field)
      }
    val dialog =
      AlertDialog.Builder(context)
        .setTitle(title)
        .apply { message?.let { setMessage(it) } }
        .setView(layout)
        .setPositiveButton(android.R.string.ok) { _, _ -> onOk(field.text.toString().trim()) }
        .setNegativeButton(android.R.string.cancel, null)
        .show()
    dialog.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE)
    field.requestFocus()
  }
}
