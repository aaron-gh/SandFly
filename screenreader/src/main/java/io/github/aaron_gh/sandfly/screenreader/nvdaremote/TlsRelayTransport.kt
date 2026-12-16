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

import android.os.Looper
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils
import java.io.BufferedInputStream
import java.io.ByteArrayOutputStream
import java.io.Closeable
import java.io.IOException
import java.io.InputStream
import java.net.InetSocketAddress
import java.net.Socket
import java.net.SocketTimeoutException
import java.security.KeyStore
import java.security.MessageDigest
import java.security.SecureRandom
import java.security.cert.CertificateException
import java.security.cert.X509Certificate
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import javax.net.ssl.HttpsURLConnection
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLSocket
import javax.net.ssl.TrustManagerFactory
import javax.net.ssl.X509TrustManager

/**
 * A TLS connection to an NVDA Remote relay server. The server is trusted when Android's
 * certificate authorities trust its certificate for [host], or when the SHA-256 fingerprint of its
 * certificate is [trustedFingerprint], one the user confirmed for this server before. Nothing is
 * sent to a server that isn't trusted.
 *
 * Lines are read up to [NvdaProtocol.MAX_LINE_BYTES]; a longer line closes the connection. At most
 * [MAX_QUEUED] lines wait to be sent.
 */
class TlsRelayTransport(
  private val host: String,
  private val port: Int,
  private val trustedFingerprint: String?,
  private val listener: RelayTransport.Listener,
) : RelayTransport {
  private val closed = AtomicBoolean(false)
  private val started = AtomicBoolean(false)
  private val queue = LinkedBlockingQueue<String>(MAX_QUEUED)
  /** The TCP connection, then the TLS socket over it. */
  @Volatile private var socket: Socket? = null
  @Volatile private var writer: Thread? = null
  @Volatile private var closeReason: String? = null

  override fun start() {
    if (!started.compareAndSet(false, true)) return
    Thread(::read, "NvdaRemoteRead").apply { isDaemon = true }.start()
  }

  override fun send(line: String, droppable: Boolean): Boolean {
    if (closed.get()) return false
    if (queue.offer(line)) return true
    if (droppable) return false
    closeWith("send queue full")
    return false
  }

  override fun close() {
    closeWith("closed")
  }

  private fun closeWith(reason: String) {
    if (!closed.compareAndSet(false, true)) return
    closeReason = reason
    queue.clear()
    socket?.let { closeSocket(it, Looper.myLooper() == Looper.getMainLooper()) }
    writer?.interrupt()
  }

  private fun read() {
    var reason = "closed"
    try {
      val trust = RecordingTrustManager()
      val context = SSLContext.getInstance("TLS").apply { init(null, arrayOf(trust), SecureRandom()) }
      val tcp = Socket()
      this.socket = tcp
      if (closed.get()) return
      tcp.keepAlive = true
      tcp.tcpNoDelay = true
      tcp.soTimeout = HANDSHAKE_TIMEOUT_MS
      tcp.connect(InetSocketAddress(host, port), CONNECT_TIMEOUT_MS)
      // Layered over the connected socket with the host name, which TLS sends as the server name.
      val socket = context.socketFactory.createSocket(tcp, host, port, true) as SSLSocket
      this.socket = socket
      if (closed.get()) return
      socket.startHandshake()
      val fingerprint = trust.leafFingerprint ?: throw CertificateException("No certificate")
      // Android's trust manager checks the chain; the host name is checked here, as SSLSocket
      // doesn't.
      val trusted =
        (trust.systemTrusted &&
          HttpsURLConnection.getDefaultHostnameVerifier().verify(host, socket.session)) ||
          fingerprint.equals(trustedFingerprint, ignoreCase = true)
      if (!trusted) {
        reason = "untrusted certificate"
        if (!closed.get()) listener.onUntrusted(this, fingerprint)
        return
      }
      socket.soTimeout = 0
      startWriter(socket)
      if (closed.get()) return
      listener.onOpen(this)
      val input = BufferedInputStream(socket.inputStream, BUFFER_BYTES)
      while (!closed.get()) {
        val line = readLine(input) ?: break
        val message = NvdaProtocol.decode(line) ?: continue
        if (message is NvdaProtocol.Message.Ping) {
          // The server pings every 5 minutes: from now on, silence for longer means it is gone.
          socket.soTimeout = READ_TIMEOUT_MS
          continue
        }
        listener.onMessage(this, message)
      }
      reason = "connection ended"
    } catch (e: SocketTimeoutException) {
      reason = "timed out"
    } catch (e: Throwable) {
      reason = e.javaClass.simpleName + ": " + e.message
    } finally {
      val wasClosed = closed.get()
      closeWith(reason)
      if (!wasClosed) LogUtils.w(TAG, "Connection to %s ended: %s", host, reason)
      try {
        listener.onClosed(this, closeReason ?: reason)
      } catch (e: Throwable) {
        LogUtils.e(TAG, "onClosed failed: %s", e)
      }
    }
  }

  private fun startWriter(socket: SSLSocket) {
    val thread =
      Thread(
        {
          try {
            val out = socket.outputStream
            while (!closed.get()) {
              val line = queue.poll(WRITER_WAKE_SECONDS, TimeUnit.SECONDS) ?: continue
              val bytes = line.toByteArray(Charsets.UTF_8)
              if (bytes.size >= NvdaProtocol.MAX_LINE_BYTES) continue
              out.write(bytes)
              out.write('\n'.code)
              out.flush()
            }
          } catch (e: InterruptedException) {
            // Closed.
          } catch (e: Throwable) {
            closeWith("write failed: " + e.message)
          }
        },
        "NvdaRemoteWrite",
      )
    thread.isDaemon = true
    writer = thread
    thread.start()
  }

  /** Reads up to a line break; null at the end of the stream. */
  private fun readLine(input: InputStream): String? {
    val buffer = ByteArrayOutputStream(256)
    while (true) {
      val b = input.read()
      if (b == -1) return if (buffer.size() == 0) null else buffer.toString("UTF-8")
      if (b == '\n'.code) return buffer.toString("UTF-8").trimEnd('\r')
      if (buffer.size() >= NvdaProtocol.MAX_LINE_BYTES) throw IOException("Line too long")
      buffer.write(b)
    }
  }

  /**
   * Records whether Android's certificate authorities trust the server's certificate, and the
   * fingerprint of the certificate, which [read] then checks before anything is sent.
   */
  private class RecordingTrustManager : X509TrustManager {
    private val system: X509TrustManager =
      TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm())
        .apply { init(null as KeyStore?) }
        .trustManagers
        .filterIsInstance<X509TrustManager>()
        .first()

    @Volatile var systemTrusted = false
    @Volatile var leafFingerprint: String? = null

    override fun checkClientTrusted(chain: Array<out X509Certificate>, authType: String) {
      throw CertificateException("Not a server")
    }

    override fun checkServerTrusted(chain: Array<out X509Certificate>, authType: String) {
      if (chain.isEmpty()) throw CertificateException("No certificate")
      val fingerprint = fingerprintOf(chain[0])
      leafFingerprint = fingerprint
      systemTrusted =
        try {
          system.checkServerTrusted(chain, authType)
          true
        } catch (e: CertificateException) {
          false
        }
      // An untrusted certificate is still let through, so that its fingerprint can be shown and
      // confirmed; the connection then closes before anything is sent.
    }

    override fun getAcceptedIssuers(): Array<X509Certificate> = system.acceptedIssuers
  }

  companion object {
    private const val TAG = "NvdaRemoteTransport"
    const val MAX_QUEUED = 512
    private const val BUFFER_BYTES = 16 * 1024
    private const val CONNECT_TIMEOUT_MS = 15_000
    private const val HANDSHAKE_TIMEOUT_MS = 20_000
    private const val READ_TIMEOUT_MS = 12 * 60_000
    private const val WRITER_WAKE_SECONDS = 30L

    /**
     * Closes [socket], on a thread of its own when [onMainThread]: closing a TLS socket sends the
     * close alert, which Android doesn't allow on the main thread.
     */
    internal fun closeSocket(
      socket: Closeable,
      onMainThread: Boolean,
      run: (Runnable) -> Unit = { Thread(it, "NvdaRemoteClose").apply { isDaemon = true }.start() },
    ) {
      val close = Runnable {
        try {
          socket.close()
        } catch (e: IOException) {
          // Closing anyway.
        } catch (e: RuntimeException) {
          LogUtils.w(TAG, "Close failed: %s", e)
        }
      }
      if (onMainThread) run(close) else close.run()
    }

    /** The SHA-256 fingerprint of [certificate], as lowercase hex. */
    fun fingerprintOf(certificate: X509Certificate): String =
      MessageDigest.getInstance("SHA-256").digest(certificate.encoded).joinToString("") {
        "%02x".format(it)
      }

    /** [fingerprint] in pairs separated by colons, uppercase, as certificate viewers show it. */
    fun formatFingerprint(fingerprint: String): String =
      fingerprint.uppercase().chunked(2).joinToString(":")
  }
}
