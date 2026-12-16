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

package io.github.aaron_gh.sandfly.screenreader.nvdaremote

import android.content.DialogInterface
import android.view.LayoutInflater
import android.view.View
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.SandFlyService
import io.github.aaron_gh.sandfly.screenreader.dialog.BaseDialog

/**
 * Shows the fingerprint of a relay server certificate that Android doesn't trust. Trust and
 * connect keeps the fingerprint for that server and port, and runs [onTrusted].
 */
internal class CertificateDialog(
  service: SandFlyService,
  private val host: String,
  private val port: Int,
  private val fingerprint: String,
  private val onTrusted: () -> Unit,
) : BaseDialog(service, R.string.nvda_remote_untrusted_title, null) {
  init {
    setPositiveButtonStringRes(R.string.nvda_remote_trust)
  }

  override fun getMessageString(): String =
    context.getString(
      R.string.nvda_remote_untrusted_message,
      "$host:$port",
      TlsRelayTransport.formatFingerprint(fingerprint),
    )

  override fun getCustomizedView(inflater: LayoutInflater): View? = null

  override fun handleDialogClick(buttonClicked: Int) {
    if (buttonClicked == DialogInterface.BUTTON_POSITIVE) {
      NvdaRemotePrefs(context).trust(host, port, fingerprint)
      onTrusted()
    }
  }

  override fun handleDialogDismiss() {}
}
