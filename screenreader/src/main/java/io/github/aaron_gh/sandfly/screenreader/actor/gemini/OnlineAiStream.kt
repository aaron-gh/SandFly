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

package io.github.aaron_gh.sandfly.screenreader.actor.gemini

import io.github.aaron_gh.sandfly.screenreader.actor.gemini.DataFieldUtils.GeminiResponse
import io.github.aaron_gh.sandfly.screenreader.network.NetworkForeground
import java.io.IOException
import java.io.InterruptedIOException
import java.util.concurrent.TimeUnit
import okhttp3.Call
import okhttp3.Callback
import okhttp3.MediaType
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import okhttp3.Response
import okio.Buffer
import okio.BufferedSink
import okio.BufferedSource
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

/**
 * Sends a description request to Gemini or an OpenAI-compatible AI service and reads the answer as
 * server-sent events, passing on its text as it arrives. An answer that isn't an event stream is
 * read as one JSON body. Every read is bounded: a line, an event's data, the text, the whole stream
 * and a JSON or error body.
 */
internal object OnlineAiStream {
  const val MAX_LINE_BYTES = 64 * 1024
  const val MAX_EVENT_CHARS = 64 * 1024
  const val MAX_TEXT_CHARS = SentenceStreamBuffer.MAX_TEXT_CHARS
  const val MAX_STREAM_BYTES = 4L * 1024 * 1024
  const val MAX_BODY_BYTES = 1024L * 1024
  const val MAX_ERROR_BYTES = 64L * 1024
  /** The longest a streamed answer may take, start to end. */
  private const val MAX_CALL_MS = 60_000L
  private const val CONNECT_TIMEOUT_S = 15L
  private val JSON = "application/json; charset=utf-8".toMediaType()

  /** Stops a request. */
  fun interface Cancellable {
    fun cancel()
  }

  /** Gets the parts of a streamed answer, on an OkHttp thread. */
  interface Listener {
    /** A piece of the answer's text. */
    fun onChunk(delta: String)

    /** The whole answer. */
    fun onComplete(response: GeminiResponse)

    /**
     * The request failed; [emittedAnyChunk] tells whether some text was already passed on, after
     * which the request isn't sent again.
     */
    fun onFailure(failure: GeminiFailure, headers: Map<String, String>?, emittedAnyChunk: Boolean)
  }

  /** Streaming went over one of the bounds. */
  class StreamLimitException(message: String) : IOException(message)

  /** The stream carried an error event. */
  class StreamedErrorException(val failure: GeminiFailure) : IOException(failure.logMessage)

  // The network lease of a request, taken on the OkHttp thread when the request starts.
  private class LeaseHolder {
    @Volatile var lease: NetworkForeground.Lease? = null

    fun release() {
      lease?.release()
    }
  }

  private val client: OkHttpClient by lazy {
    OkHttpClient.Builder()
      .connectTimeout(CONNECT_TIMEOUT_S, TimeUnit.SECONDS)
      .addInterceptor { chain ->
        chain.request().tag(LeaseHolder::class.java)?.lease = NetworkForeground.acquire()
        chain.proceed(chain.request())
      }
      .build()
  }

  /** The streaming address of a Gemini `:generateContent` [url]. */
  @JvmStatic
  fun geminiStreamUrl(url: String): String {
    if (url.contains(":streamGenerateContent")) return url
    val replaced = url.replace(":generateContent", ":streamGenerateContent")
    return if ('?' in replaced) "$replaced&alt=sse" else "$replaced?alt=sse"
  }

  /**
   * Streams a Gemini request. [readTimeoutMs] is the longest wait for the answer to start or go on.
   */
  @JvmStatic
  fun streamGemini(
    url: String,
    apiKey: String,
    body: JSONObject,
    readTimeoutMs: Int,
    listener: Listener,
  ): Cancellable {
    val headers = HashMap<String, String>()
    headers["Accept"] = "text/event-stream"
    if (apiKey.isNotEmpty()) headers["x-goog-api-key"] = apiKey
    return enqueue(geminiStreamUrl(url), headers, body, readTimeoutMs, listener) { response, onChunk
      ->
      readGemini(response, onChunk)
    }
  }

  /** Streams an OpenAI-compatible chat request, which asks for `stream` itself. */
  @JvmStatic
  fun streamChat(
    url: String,
    apiKey: String,
    body: JSONObject,
    wantsJson: Boolean,
    readTimeoutMs: Int,
    listener: Listener,
  ): Cancellable {
    val headers = HashMap<String, String>()
    headers["Accept"] = "text/event-stream"
    if (apiKey.isNotEmpty()) headers["Authorization"] = "Bearer $apiKey"
    return enqueue(url, headers, body, readTimeoutMs, listener) { response, onChunk ->
      readChat(response, wantsJson, onChunk)
    }
  }

  private fun enqueue(
    url: String,
    headers: Map<String, String>,
    body: JSONObject,
    readTimeoutMs: Int,
    listener: Listener,
    parser: (Response, (String) -> Unit) -> GeminiResponse,
  ): Cancellable {
    val holder = LeaseHolder()
    val builder = Request.Builder().url(url).tag(LeaseHolder::class.java, holder)
    for ((name, value) in headers) builder.header(name, value)
    // Written on the OkHttp thread: a request with an image is large.
    val requestBody =
      object : RequestBody() {
        override fun contentType(): MediaType = JSON

        override fun writeTo(sink: BufferedSink) {
          sink.writeUtf8(body.toString())
        }
      }
    val call =
      client
        .newBuilder()
        .readTimeout(readTimeoutMs.toLong(), TimeUnit.MILLISECONDS)
        .callTimeout(maxOf(MAX_CALL_MS, readTimeoutMs.toLong()), TimeUnit.MILLISECONDS)
        .build()
        .newCall(builder.post(requestBody).build())
    call.enqueue(
      object : Callback {
        override fun onFailure(call: Call, e: IOException) {
          holder.release()
          if (!call.isCanceled()) listener.onFailure(failureOf(e), null, false)
        }

        override fun onResponse(call: Call, response: Response) {
          try {
            handleResponse(response, call::isCanceled, listener, parser)
          } finally {
            holder.release()
          }
        }
      }
    )
    return Cancellable { call.cancel() }
  }

  /**
   * Reads [response] and tells [listener] how it went, exactly once unless [isCanceled]. Every
   * exception, also from the listener, ends as a failure.
   */
  internal fun handleResponse(
    response: Response,
    isCanceled: () -> Boolean,
    listener: Listener,
    parser: (Response, (String) -> Unit) -> GeminiResponse,
  ) {
    var emitted = false
    var told = false
    try {
      response.use { res ->
        if (isCanceled()) return
        val headers = headersOf(res)
        if (!res.isSuccessful) {
          val text = readBounded(res.body.source(), MAX_ERROR_BYTES, truncate = true)
          told = true
          listener.onFailure(GeminiFailure.fromResponse(res.code, text), headers, false)
          return
        }
        val parsed =
          parser(res) { delta ->
            if (delta.isNotEmpty() && !isCanceled()) {
              emitted = true
              listener.onChunk(delta)
            }
          }
        if (!isCanceled()) {
          told = true
          listener.onComplete(parsed)
        }
      }
    } catch (e: Throwable) {
      if (!told && !isCanceled()) {
        val failure =
          when (e) {
            is StreamedErrorException -> e.failure
            is StreamLimitException -> GeminiFailure.other("The answer is too long: ${e.message}")
            is JSONException -> GeminiFailure.other("Could not read the answer: $e")
            is IOException -> failureOf(e)
            else -> GeminiFailure.other("Could not read the answer: $e")
          }
        listener.onFailure(failure, null, emitted)
      }
    }
  }

  /** A failure to reach the service or to read its answer in time. */
  internal fun failureOf(e: IOException): GeminiFailure {
    val message = e.message ?: e.javaClass.simpleName
    // A read or call timeout; SocketTimeoutException is one too.
    return if (e is InterruptedIOException) {
      GeminiFailure(GeminiFailure.Kind.TIMEOUT, message = message)
    } else {
      GeminiFailure(GeminiFailure.Kind.NO_CONNECTION, message = message)
    }
  }

  private fun isEventStream(response: Response): Boolean =
    response.header("Content-Type").orEmpty().contains("text/event-stream", ignoreCase = true)

  private fun readGemini(response: Response, onChunk: (String) -> Unit): GeminiResponse {
    val source = response.body.source()
    if (!isEventStream(response)) {
      return DataFieldUtils.parseGeminiResponse(
        JSONObject(readBounded(source, MAX_BODY_BYTES, truncate = false))
      )
    }
    return parseGeminiEvents(source, onChunk)
  }

  /** Reads a Gemini `streamGenerateContent?alt=sse` stream. */
  internal fun parseGeminiEvents(source: BufferedSource, onChunk: (String) -> Unit): GeminiResponse {
    val text = StringBuilder()
    var finishReason: String? = null
    var blockReason: String? = null
    SseReader(source).forEachData { data ->
      val event = JSONObject(data)
      event.optJSONObject("error")?.let { throw StreamedErrorException(errorFailure(it, data)) }
      event.optJSONObject("promptFeedback")?.optString("blockReason")?.ifEmpty { null }?.let {
        blockReason = it
      }
      val candidate = event.optJSONArray("candidates")?.optJSONObject(0) ?: return@forEachData true
      candidate.optString("finishReason").ifEmpty { null }?.let { finishReason = it }
      val parts = candidate.optJSONObject("content")?.optJSONArray("parts")
      if (parts != null) {
        for (i in 0 until parts.length()) {
          val part = parts.optJSONObject(i) ?: continue
          if (part.optBoolean("thought", false)) continue
          if (!appendBounded(text, part.optString("text"), onChunk)) return@forEachData false
        }
      }
      true
    }
    val builder = GeminiResponse.builder()
    if (text.isNotEmpty()) builder.setText(text.toString())
    blockReason?.let { builder.setBlockReason(it) }
    builder.setFinishReason(
      when {
        // Cut off at the text limit, or ended without saying how: an answer when it has text.
        text.isNotEmpty() && blockReason == null &&
          (finishReason == null || text.length >= MAX_TEXT_CHARS) -> DataFieldUtils.FINISH_REASON_STOP
        finishReason != null -> finishReason!!
        else -> DataFieldUtils.FINISH_REASON_UNSPECIFIED
      }
    )
    return builder.build()
  }

  private fun readChat(
    response: Response,
    wantsJson: Boolean,
    onChunk: (String) -> Unit,
  ): GeminiResponse {
    val source = response.body.source()
    if (!isEventStream(response)) {
      // A service that ignores stream, such as SandFly Pro before streaming: one answer.
      return AiService.parseChatResponse(
        JSONObject(readBounded(source, MAX_BODY_BYTES, truncate = false)),
        wantsJson,
      )
    }
    return parseChatEvents(source, wantsJson, onChunk)
  }

  /** Reads an OpenAI-compatible chat completion stream. */
  internal fun parseChatEvents(
    source: BufferedSource,
    wantsJson: Boolean,
    onChunk: (String) -> Unit,
  ): GeminiResponse {
    val text = StringBuilder()
    var finishReason = "stop"
    SseReader(source).forEachData { data ->
      val event = JSONObject(data)
      event.optJSONObject("error")?.let { throw StreamedErrorException(errorFailure(it, data)) }
      val choice = event.optJSONArray("choices")?.optJSONObject(0) ?: return@forEachData true
      val finish = choice.optString("finish_reason")
      if (finish.isNotEmpty() && finish != "null") finishReason = finish
      val delta = choice.optJSONObject("delta") ?: choice.optJSONObject("message")
      val piece = delta?.let { AiService.contentText(it.opt("content")) }.orEmpty()
      appendBounded(text, piece, onChunk)
    }
    val whole =
      JSONObject()
        .put(
          "choices",
          JSONArray()
            .put(
              JSONObject()
                .put("message", JSONObject().put("content", text.toString()))
                .put("finish_reason", if (text.length >= MAX_TEXT_CHARS) "length" else finishReason)
            ),
        )
    return AiService.parseChatResponse(whole, wantsJson)
  }

  // Adds piece to text up to the limit and passes on what was added. False once the limit is reached.
  private fun appendBounded(text: StringBuilder, piece: String, onChunk: (String) -> Unit): Boolean {
    if (piece.isEmpty()) return text.length < MAX_TEXT_CHARS
    val room = MAX_TEXT_CHARS - text.length
    if (room <= 0) return false
    val kept = if (piece.length > room) piece.substring(0, room) else piece
    text.append(kept)
    onChunk(kept)
    return text.length < MAX_TEXT_CHARS
  }

  private fun errorFailure(error: JSONObject, data: String): GeminiFailure {
    val code = error.optInt("code", 0)
    return if (code >= 400) {
      GeminiFailure.fromResponse(code, data)
    } else {
      GeminiFailure.other(error.optString("message").ifEmpty { "The answer stopped with an error" })
    }
  }

  private fun headersOf(response: Response): Map<String, String> {
    val map = HashMap<String, String>()
    for (i in 0 until response.headers.size) {
      map[response.headers.name(i)] = response.headers.value(i)
    }
    return map
  }

  /**
   * Reads at most [max] bytes from [source] as UTF-8. With [truncate], longer text is cut off;
   * without it, longer text is a [StreamLimitException].
   */
  internal fun readBounded(source: BufferedSource, max: Long, truncate: Boolean): String {
    val buffer = Buffer()
    while (buffer.size < max) {
      if (source.read(buffer, max - buffer.size) == -1L) return buffer.readUtf8()
    }
    if (!truncate && !source.exhausted()) {
      throw StreamLimitException("more than $max bytes")
    }
    return buffer.readUtf8()
  }

  /** Reads the `data` of server-sent events, line by line, within the bounds. */
  internal class SseReader(private val source: BufferedSource) {
    private var total = 0L

    /**
     * Calls [onEvent] with the data of each event in turn, until it returns false, the stream ends
     * or an event is `[DONE]`. Data on several lines is joined with line breaks.
     */
    fun forEachData(onEvent: (String) -> Boolean) {
      val data = StringBuilder()
      var hasData = false
      while (true) {
        val line = readLine() ?: break
        if (line.isEmpty()) {
          if (hasData) {
            val payload = data.toString()
            data.setLength(0)
            hasData = false
            if (!dispatch(payload, onEvent)) return
          }
          continue
        }
        if (line[0] == ':') continue
        val colon = line.indexOf(':')
        if ((if (colon < 0) line else line.substring(0, colon)) != "data") continue
        var value = if (colon < 0) "" else line.substring(colon + 1)
        if (value.startsWith(' ')) value = value.substring(1)
        if (data.length + value.length + 1 > MAX_EVENT_CHARS) {
          throw StreamLimitException("an event over $MAX_EVENT_CHARS characters")
        }
        if (hasData) data.append('\n')
        data.append(value)
        hasData = true
      }
      if (hasData) dispatch(data.toString(), onEvent)
    }

    private fun dispatch(payload: String, onEvent: (String) -> Boolean): Boolean {
      val trimmed = payload.trim()
      if (trimmed == "[DONE]") return false
      if (trimmed.isEmpty()) return true
      return onEvent(trimmed)
    }

    /** The next line without its line break, or null at the end of the stream. */
    fun readLine(): String? {
      val newline = source.indexOf('\n'.code.toByte(), 0, MAX_LINE_BYTES + 1L)
      val line: String
      if (newline < 0) {
        // Not found within the limit: the line is too long, or the stream ended.
        if (source.buffer.size > MAX_LINE_BYTES) {
          throw StreamLimitException("a line over $MAX_LINE_BYTES bytes")
        }
        if (source.exhausted()) return null
        val size = source.buffer.size
        line = source.readUtf8(size)
        count(size)
      } else {
        line = source.readUtf8(newline)
        source.skip(1)
        count(newline + 1)
      }
      return if (line.endsWith('\r')) line.substring(0, line.length - 1) else line
    }

    private fun count(bytes: Long) {
      total += bytes
      if (total > MAX_STREAM_BYTES) throw StreamLimitException("a stream over $MAX_STREAM_BYTES bytes")
    }
  }
}
