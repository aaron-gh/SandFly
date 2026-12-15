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

package io.github.aaron_gh.sandfly.braille.translate.liblouis

import android.app.ActivityManager
import android.app.Service
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.Bundle
import android.os.Handler
import android.os.HandlerThread
import android.os.IBinder
import android.os.Message
import android.os.Messenger
import android.os.Process
import android.os.RemoteException
import android.util.Log
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/**
 * Compiles imported liblouis tables in their own process, `:louis`, before they are used, so that
 * a table that crashes liblouis's compiler stops only this process and not the screen reader.
 *
 * SandFly asks through [TableCheck].
 */
class TableCheckService : Service() {
  private lateinit var thread: HandlerThread
  private lateinit var messenger: Messenger

  override fun onCreate() {
    super.onCreate()
    thread = HandlerThread("louis-check").apply { start() }
    messenger =
      Messenger(
        Handler(thread.looper) {
          handle(it)
          true
        }
      )
  }

  override fun onBind(intent: Intent): IBinder = messenger.binder

  override fun onDestroy() {
    thread.quitSafely()
    super.onDestroy()
  }

  private fun handle(message: Message) {
    if (message.what != TableCheck.MSG_CHECK) return
    val replyTo = message.replyTo ?: return
    val data = Bundle(message.data)
    val dataPath = data.getString(TableCheck.KEY_DATA_PATH) ?: return
    val tables = data.getStringArrayList(TableCheck.KEY_TABLES) ?: return
    try {
      LouisTranslation.setTablesDir(dataPath)
      // Tables of an earlier check may have the same paths.
      LouisTranslation.freeTables()
      for ((index, table) in tables.withIndex()) {
        val ok =
          try {
            LouisTranslation.checkTable(table)
          } catch (e: Throwable) {
            Log.w(TAG, "Check failed: $table", e)
            false
          }
        replyTo.send(Message.obtain(null, TableCheck.MSG_RESULT, index, if (ok) 1 else 0))
        if (!ok) break
      }
      LouisTranslation.freeTables()
    } catch (e: RemoteException) {
      // SandFly stopped waiting.
    } catch (e: Throwable) {
      Log.w(TAG, "Check failed", e)
    }
  }

  private companion object {
    const val TAG = "TableCheckService"
  }
}

/** Asks [TableCheckService] whether imported tables compile. */
internal object TableCheck {
  const val MSG_CHECK = 1
  const val MSG_RESULT = 2
  const val KEY_DATA_PATH = "data_path"
  const val KEY_TABLES = "tables"

  private const val TAG = "TableCheck"
  private const val PROCESS_SUFFIX = ":louis"

  /** How long the check of all tables can take; longer is taken as a table that doesn't compile. */
  private const val TIMEOUT_MS = 30_000L

  /**
   * The index of the first of [tables], paths of table files, that doesn't compile with the bundled
   * tables in [dataPath], or -1 when all of them compile. A table that stops the check, by crashing
   * liblouis or taking too long, doesn't compile. Not on the main thread, which the connection
   * answers on.
   */
  fun firstFailing(context: Context, dataPath: String, tables: List<String>): Int {
    if (tables.isEmpty()) return -1
    val done = CountDownLatch(1)
    // Changed on the reply thread and the main thread, read after [done].
    val lock = Any()
    var checked = 0
    var failed = -1
    fun finish(index: Int) {
      synchronized(lock) {
        if (done.count == 0L) return
        failed = index
        done.countDown()
      }
    }
    val thread = HandlerThread("louis-check-reply").apply { start() }
    val replies =
      Messenger(
        Handler(thread.looper) { message ->
          if (message.what == MSG_RESULT) {
            synchronized(lock) { checked = message.arg1 + 1 }
            when {
              message.arg2 == 0 -> finish(message.arg1)
              message.arg1 == tables.size - 1 -> finish(-1)
            }
          }
          true
        }
      )
    var sent = false
    val connection =
      object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder) {
          // After a crash, the service is connected again; the check isn't sent twice.
          if (sent) return
          sent = true
          val message = Message.obtain(null, MSG_CHECK)
          message.data =
            Bundle().apply {
              putString(KEY_DATA_PATH, dataPath)
              putStringArrayList(KEY_TABLES, ArrayList(tables))
            }
          message.replyTo = replies
          try {
            Messenger(service).send(message)
          } catch (e: RemoteException) {
            finish(synchronized(lock) { checked })
          }
        }

        override fun onServiceDisconnected(name: ComponentName?) {
          // The process stopped while it compiled the next table.
          Log.w(TAG, "Check process stopped")
          finish(synchronized(lock) { checked })
        }

        override fun onBindingDied(name: ComponentName?) = onServiceDisconnected(name)

        override fun onNullBinding(name: ComponentName?) = onServiceDisconnected(name)
      }
    val intent = Intent(context, TableCheckService::class.java)
    val bound =
      try {
        context.bindService(intent, connection, Context.BIND_AUTO_CREATE)
      } catch (e: SecurityException) {
        false
      }
    try {
      if (!bound) {
        Log.w(TAG, "Check service not bound")
        return 0
      }
      if (!done.await(TIMEOUT_MS, TimeUnit.MILLISECONDS)) {
        Log.w(TAG, "Check timed out")
        finish(synchronized(lock) { checked })
        stopProcess(context)
      }
      return synchronized(lock) { failed }
    } catch (e: InterruptedException) {
      Thread.currentThread().interrupt()
      return 0
    } finally {
      if (bound) {
        try {
          context.unbindService(connection)
        } catch (e: IllegalArgumentException) {
          // Already unbound.
        }
      }
      thread.quitSafely()
    }
  }

  /** Stops the check process, which is still compiling a table. */
  private fun stopProcess(context: Context) {
    val manager = context.getSystemService(ActivityManager::class.java) ?: return
    for (process in manager.runningAppProcesses.orEmpty()) {
      if (process.processName == context.packageName + PROCESS_SUFFIX) {
        Process.killProcess(process.pid)
      }
    }
  }
}
