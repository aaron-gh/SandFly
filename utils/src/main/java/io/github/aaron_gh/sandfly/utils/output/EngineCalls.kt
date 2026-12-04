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

package io.github.aaron_gh.sandfly.utils.output

import android.os.Process
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils
import java.util.concurrent.CancellationException
import java.util.concurrent.ExecutionException
import java.util.concurrent.FutureTask
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.RejectedExecutionException
import java.util.concurrent.ThreadPoolExecutor
import java.util.concurrent.TimeUnit
import java.util.concurrent.TimeoutException

/**
 * Runs the calls to one speech engine on a thread of their own, in order. A caller waits for the
 * result as if it had made the call itself, but only for a limited time, so an engine that doesn't
 * answer can't block the main thread. [onStuck] runs once for a call that has taken [stuckMs], when
 * another call is made and not answered in time.
 */
internal class EngineCalls(
  private val stuckMs: Long = STUCK_MS,
  private val onStuck: () -> Unit = {},
) {

  /** A call of the engine. [replaceable] calls are dropped when later speech or a stop replaces them. */
  private class Call<T>(
    val replaceable: Boolean,
    val onDropped: (() -> Unit)?,
    run: () -> T,
  ) : FutureTask<T>(run)

  /** The engine's thread, while it has one. */
  @Volatile private var thread: Thread? = null
  /** When the call being made started, as [System.nanoTime], or null when none is. */
  @Volatile private var runningSince: Long? = null
  /** The [runningSince] that [onStuck] ran for. */
  @Volatile private var stuckSince: Long? = null

  private val executor =
    object :
      ThreadPoolExecutor(1, 1, IDLE_S, TimeUnit.SECONDS, LinkedBlockingQueue(MAX_WAITING)) {
        override fun beforeExecute(t: Thread, r: Runnable) {
          runningSince = System.nanoTime()
        }

        override fun afterExecute(r: Runnable, t: Throwable?) {
          runningSince = null
        }
      }

  init {
    executor.allowCoreThreadTimeOut(true)
    executor.setThreadFactory { work ->
      Thread(
          {
            // As fast as the main thread, which waits for it.
            Process.setThreadPriority(Process.THREAD_PRIORITY_URGENT_DISPLAY)
            work.run()
          },
          "SpeechEngine",
        )
        .also { thread = it }
    }
  }

  /**
   * Makes a call and returns its result, or throws what it throws. After [limitMs], counted from the
   * start of the call that holds up the engine, returns [late]: [keep] calls are still made when the
   * engine answers, others aren't unless they have started.
   */
  fun <T> call(
    limitMs: Long,
    late: T,
    keep: Boolean = false,
    replaceable: Boolean = false,
    onDropped: (() -> Unit)? = null,
    run: () -> T,
  ): T {
    if (Thread.currentThread() === thread) {
      // TextToSpeech calls its own methods.
      return run()
    }
    val call = Call(replaceable, onDropped, run)
    try {
      executor.execute(call)
    } catch (e: RejectedExecutionException) {
      onDropped?.invoke()
      return late
    }
    val since = runningSince
    val wait =
      if (since == null) limitMs
      else (limitMs - TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - since)).coerceAtLeast(0)
    try {
      return call.get(wait, TimeUnit.MILLISECONDS)
    } catch (e: TimeoutException) {
      LogUtils.w(TAG, "The speech engine didn't answer in %d ms", limitMs)
      if (!keep) executor.remove(call)
      reportIfStuck()
      return late
    } catch (e: CancellationException) {
      return late
    } catch (e: ExecutionException) {
      throw e.cause ?: e
    } catch (e: InterruptedException) {
      Thread.currentThread().interrupt()
      return late
    }
  }

  private fun reportIfStuck() {
    val since = runningSince ?: return
    if (since != stuckSince && System.nanoTime() - since >= TimeUnit.MILLISECONDS.toNanos(stuckMs)) {
      stuckSince = since
      onStuck()
    }
  }

  /** Drops the [replaceable][Call.replaceable] calls that haven't started. */
  fun dropReplaced() {
    for (work in executor.queue.toTypedArray()) {
      if (work is Call<*> && work.replaceable && executor.remove(work)) {
        work.cancel(false)
        work.onDropped?.invoke()
      }
    }
  }

  /** Makes the calls still waiting, and takes no more. */
  fun shutdown() {
    executor.shutdown()
  }

  private companion object {
    const val TAG = "EngineCalls"
    /** Longer than the slowest engines take to stop or to change voice. */
    const val STUCK_MS = 10_000L
    const val IDLE_S = 30L
    /** Calls waiting for an engine that doesn't answer, at most. */
    const val MAX_WAITING = 100
  }
}
