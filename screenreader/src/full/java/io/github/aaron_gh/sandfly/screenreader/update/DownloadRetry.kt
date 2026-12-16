/*
 * Copyright 2026 Backtalk contributors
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

package io.github.aaron_gh.sandfly.screenreader.update

import java.io.File
import java.io.IOException
import java.security.MessageDigest

/** A download failure that another attempt would not fix, such as HTTP 404. */
internal class PermanentDownloadException(message: String) : IOException(message)

/** Runs the attempts of an update download. */
internal object DownloadRetry {
  /** The wait before each attempt after the first. Each attempt resumes what the last one left. */
  private val DELAYS_MS = longArrayOf(2_000L, 4_000L, 8_000L, 16_000L, 30_000L)

  /** Returns whether a later attempt can get a different answer to HTTP status [code]. */
  fun isRetryableStatus(code: Int): Boolean = code == 408 || code == 429 || code in 500..599

  /** Throws if [received] bytes are fewer or more than the [expected] size, when that is known. */
  @Throws(IOException::class)
  fun checkSize(expected: Long, received: Long) {
    if (expected > 0 && received != expected) {
      throw IOException("Downloaded $received of $expected bytes")
    }
  }

  /**
   * Throws a [PermanentDownloadException] if the SHA-256 of [file] isn't [expected], given as hex
   * digits. Does nothing when [expected] is null.
   */
  @Throws(IOException::class)
  fun checkSha256(file: File, expected: String?) {
    if (expected == null) return
    val digest = MessageDigest.getInstance("SHA-256")
    file.inputStream().use { input ->
      val buffer = ByteArray(64 * 1024)
      while (true) {
        val count = input.read(buffer)
        if (count < 0) break
        digest.update(buffer, 0, count)
      }
    }
    val actual = digest.digest().joinToString("") { "%02x".format(it) }
    if (!actual.equals(expected, ignoreCase = true)) {
      throw PermanentDownloadException("The download's SHA-256 is $actual, not $expected")
    }
  }

  /**
   * Returns the address for attempt number [attempt], counted from 0: [directUrl], then [apiUrl]
   * when there is one, then [directUrl] again.
   */
  fun urlFor(attempt: Int, directUrl: String, apiUrl: String?): String =
    if (apiUrl != null && attempt % 2 == 1) apiUrl else directUrl

  /**
   * Returns the result of [attempt], which gets the attempt number, and repeats it after an
   * [IOException] other than a [PermanentDownloadException]. Throws the exception of the last
   * attempt.
   */
  @Throws(IOException::class)
  fun <T> run(sleep: (Long) -> Unit = { Thread.sleep(it) }, attempt: (Int) -> T): T {
    var retries = 0
    while (true) {
      try {
        return attempt(retries)
      } catch (e: PermanentDownloadException) {
        throw e
      } catch (e: IOException) {
        if (retries == DELAYS_MS.size) {
          throw e
        }
        sleep(DELAYS_MS[retries++])
      }
    }
  }
}
