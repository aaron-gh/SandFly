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
 * License for the specific language governing permissions and
 * limitations under the License.
 */

package io.github.aaron_gh.sandfly.screenreader.actor.gemini

import android.util.Base64
import android.util.Log
import io.github.aaron_gh.sandfly.gemineye.api.AccessibilityTree
import io.github.aaron_gh.sandfly.gemineye.screenoverview.json.MessageType
import io.github.aaron_gh.sandfly.gemineye.screenoverview.json.ParseException
import io.github.aaron_gh.sandfly.gemineye.screenoverview.json.Parser
import io.github.aaron_gh.sandfly.gemineye.screenoverview.json.ScreenOverview
import io.github.aaron_gh.sandfly.gemineye.screenoverview.json.ScreenQueryAnswer
import io.github.aaron_gh.sandfly.screenreader.BuildConfig
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.DataFieldUtils.GeminiResponse
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.GeminiActor.ErrorReason
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.GeminiActor.FinishReason
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.GeminiRestRequestPerformer.GeminiRestResponseCallback
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.local.ModelTranslation
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.screenqa.OverviewResponse
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.screenqa.ScreenTree
import org.json.JSONArray
import org.json.JSONObject

/** How a screen request is worded, which depends on who answers it. */
internal enum class PromptStyle {
  /** The Gemini API, which handles the full format. */
  CLOUD,

  /**
   * A model on the phone. It is asked only for what the result screen shows. The controls list is
   * left out because this build does not show it, and writing it was most of the answer.
   */
  ON_DEVICE,

  /** [ON_DEVICE], with less detail and a shorter list of the nodes, to answer sooner. */
  ON_DEVICE_SHORT,

  /**
   * A model on the phone that does not keep to a JSON format. Small models such as FastVLM copy the
   * example answer or write on without end, so they are asked for plain sentences. For an overview
   * they get the app's name and the screen's text only as a list to copy names from: given the
   * list of the nodes, they described made-up things, such as a web browser's search results.
   * Questions get the shorter list of the nodes.
   */
  ON_DEVICE_PLAIN,
}

/**
 * Sends screen overview and screen question requests to the Gemini REST API. Google's release
 * only supports these through its own server, so this builds the prompts and parses the JSON reply
 * into the types that the screen Q&A UI already uses.
 */
internal class ScreenOverviewRequester(
  private val style: () -> PromptStyle = { PromptStyle.CLOUD },
  private val performRequest: (JSONObject, GeminiRestResponseCallback) -> Unit,
  /** What to tell the user about a failed request, or null for the general error message. */
  private val describeFailure: (GeminiFailure) -> String? = { null },
  /** The name of the app with the package name given, or null when it is not known. */
  private val appName: (CharSequence) -> String? = { null },
  /**
   * Gives the translation for an on-device model without the device language, or null: see
   * [ModelTranslation.prepare]. Used only for [PromptStyle.ON_DEVICE_PLAIN], the style of every
   * model with a language list.
   */
  private val translation: ((ModelTranslation.Bridge?) -> Unit) -> Unit = { it(null) },
  /** The language of answers about a subject, for the prompt: see [AiAnswerLanguage.phrase]. */
  private val answerLanguage: (AiAnswerLanguage.Subject) -> String = {
    AiAnswerLanguage.phrase(AiAnswerLanguage.DEVICE, it)
  },
) {
  private val parser = Parser()
  // Counts requests and cancels, so that a translation that ends after its request was replaced
  // or cancelled is dropped. Main thread only.
  private var generation = 0

  /** Drops a request whose question or answer is being translated. */
  fun cancel() {
    generation++
  }

  /** Gives [done] the translation for [style], or null. */
  private fun translationFor(style: PromptStyle, done: (ModelTranslation.Bridge?) -> Unit) {
    if (style == PromptStyle.ON_DEVICE_PLAIN) translation(done) else done(null)
  }

  fun requestOverview(command: GeminiCommand.ScreenOverview, safetySettings: JSONArray) {
    val style = style()
    val request = ++generation
    // Read before any wait for the translation, while the nodes are as the screenshot shows them.
    val tree = ScreenTree.fromNode(command.focusedNode)
    val app = command.focusedNode.packageName?.let(appName)
    translationFor(style) { bridge ->
      if (request == generation) requestOverview(command, safetySettings, style, bridge, tree, app)
    }
  }

  private fun requestOverview(
    command: GeminiCommand.ScreenOverview,
    safetySettings: JSONArray,
    style: PromptStyle,
    bridge: ModelTranslation.Bridge?,
    tree: ScreenTree,
    app: String?,
  ) {
    val instructions =
      when (style) {
        PromptStyle.CLOUD -> OVERVIEW_INSTRUCTIONS
        PromptStyle.ON_DEVICE -> ON_DEVICE_OVERVIEW_INSTRUCTIONS
        PromptStyle.ON_DEVICE_SHORT -> SHORT_OVERVIEW_INSTRUCTIONS
        PromptStyle.ON_DEVICE_PLAIN -> null
      }
    val prompt =
      if (instructions == null) {
        val appLine = if (app.isNullOrBlank()) "" else "The app is $app.\n\n"
        val textLine =
          if (tree.texts.isEmpty()) ""
          else "\n$PLAIN_OVERVIEW_TEXTS ${tree.texts.joinToString("; ")}"
        "$PLAIN_OVERVIEW_START\n\n$appLine$PLAIN_OVERVIEW_INSTRUCTIONS\n" +
          languageInstruction(bridge, AiAnswerLanguage.Subject.SCREEN) +
          textLine
      } else {
        "$instructions\n${languageInstruction(bridge, AiAnswerLanguage.Subject.SCREEN)}\n\nNodes:\n${nodes(tree, style)}"
      }
    send(
      prompt,
      style,
      bridge,
      command.screenshot,
      safetySettings,
      command.listener,
      parse = { json ->
        OverviewResponse.Success(parser.parseScreenOverview(json), tree, command.screenshot)
      },
      fallback = { text ->
        OverviewResponse.Success(
          ScreenOverview(summary = ScreenJsonRepair.fallbackText(text, "summary")),
          tree,
          command.screenshot,
        )
      },
      plain = { text ->
        OverviewResponse.Success(ScreenOverview(summary = text), tree, command.screenshot)
      },
    )
  }

  fun requestQuery(command: GeminiCommand.ScreenQuery, safetySettings: JSONArray) {
    val style = style()
    val request = ++generation
    val items = command.chatHistory.orEmpty()
    translationFor(style) { bridge ->
      if (request != generation) return@translationFor
      if (bridge == null) {
        requestQuery(command, safetySettings, style, null, items.map { it.message }, command.query)
        return@translationFor
      }
      // The conversation and the question go to the model in English, in one go.
      bridge.toEnglish(items.map { it.message } + command.query) { english ->
        if (request == generation) {
          requestQuery(command, safetySettings, style, bridge, english.dropLast(1), english.last())
        }
      }
    }
  }

  /** Sends [query], with [messages], the text of each item of the conversation so far. */
  private fun requestQuery(
    command: GeminiCommand.ScreenQuery,
    safetySettings: JSONArray,
    style: PromptStyle,
    bridge: ModelTranslation.Bridge?,
    messages: List<String>,
    query: String,
  ) {
    val history =
      command.chatHistory.orEmpty().zip(messages).joinToString(separator = "\n") { (item, message) ->
        val speaker = if (item.messageType == MessageType.USER) "USER" else "MODEL"
        "$speaker: $message"
      }
    val instructions =
      when (style) {
        PromptStyle.CLOUD -> QUERY_INSTRUCTIONS
        PromptStyle.ON_DEVICE -> ON_DEVICE_QUERY_INSTRUCTIONS
        PromptStyle.ON_DEVICE_SHORT -> SHORT_QUERY_INSTRUCTIONS
        PromptStyle.ON_DEVICE_PLAIN -> PLAIN_QUERY_INSTRUCTIONS
      }
    val prompt =
      "$instructions\n${languageInstruction(bridge, AiAnswerLanguage.Subject.QUESTION)}\n\n" +
        "Nodes:\n${nodeList(command.a11yTree, style)}" +
        "\n\nConversation so far:\n$history\n\nQuestion: $query"
    send(
      prompt,
      style,
      bridge,
      command.screenshot,
      safetySettings,
      command.listener,
      parse = { json ->
        OverviewResponse.QueryAnswer(
          parser.parseScreenQueryAnswer(json),
          command.a11yTree,
          command.screenshot,
        )
      },
      fallback = { text ->
        OverviewResponse.QueryAnswer(
          ScreenQueryAnswer(answer = ScreenJsonRepair.fallbackText(text, "answer")),
          command.a11yTree,
          command.screenshot,
        )
      },
      plain = { text ->
        OverviewResponse.QueryAnswer(
          ScreenQueryAnswer(answer = text),
          command.a11yTree,
          command.screenshot,
        )
      },
    )
  }

  private fun send(
    prompt: String,
    style: PromptStyle,
    /** Translates the answer back for an on-device model without the device language, or null. */
    bridge: ModelTranslation.Bridge?,
    screenshot: ByteArray,
    safetySettings: JSONArray,
    listener: GeminiResponseCallback<OverviewResponse>,
    parse: (String) -> OverviewResponse,
    fallback: (String) -> OverviewResponse,
    /** The result for an answer in plain sentences, for [PromptStyle.ON_DEVICE_PLAIN]. */
    plain: (String) -> OverviewResponse,
  ) {
    if (screenshot.isEmpty()) {
      listener.onError(ErrorReason.NO_IMAGE)
      return
    }
    Log.d(TAG, "Prompt is ${prompt.length} characters, style=$style")
    val postData =
      DataFieldUtils.createPostDataJson(
        prompt,
        Base64.encodeToString(screenshot, Base64.NO_WRAP),
        safetySettings,
      )
    if (style != PromptStyle.ON_DEVICE_PLAIN) {
      postData.getJSONObject("generationConfig").put("responseMimeType", "application/json")
    }
    val request = generation
    // The summary is said and shown as the JSON answer streams in.
    val summary = StreamedJsonField("summary")
    performRequest(
      postData,
      object : GeminiRestResponseCallback {
        override fun streams(): Boolean = style == PromptStyle.CLOUD && listener.streams()

        override fun onChunk(text: String) {
          if (request != generation) return
          val part = summary.append(text)
          if (part.isNotEmpty()) listener.onChunk(part)
        }

        override fun onResponse(response: GeminiResponse) {
          val text = response.text()
          if (response.finishReason() != DataFieldUtils.FINISH_REASON_STOP || text == null) {
            Log.e(
              TAG,
              "Gemini gave no answer, finish reason ${response.finishReason()}, " +
                "block reason ${response.blockReason()}",
            )
            listener.onResponse(FinishReason.ERROR_BLOCKED, error(FinishReason.ERROR_BLOCKED))
            return
          }
          if (BuildConfig.DEBUG) {
            Log.d(TAG, "Model answer (${text.length} characters): ${text.take(1500)}")
          }
          if (style == PromptStyle.ON_DEVICE_PLAIN) {
            if (text.isBlank()) {
              listener.onResponse(
                FinishReason.ERROR_PARSING_RESULT,
                error(FinishReason.ERROR_PARSING_RESULT),
              )
            } else if (bridge == null) {
              listener.onResponse(FinishReason.STOP, plain(text.trim()))
            } else {
              bridge.fromEnglish(text.trim()) { translated ->
                if (request == generation) listener.onResponse(FinishReason.STOP, plain(translated))
              }
            }
            return
          }
          // An empty answer or "null" parses to null, which fails Kotlin's null check rather than
          // throwing ParseException.
          val parsed =
            try {
              if (text.isBlank()) null else parse(ScreenJsonRepair.repair(text))
            } catch (e: ParseException) {
              Log.w(TAG, "Could not parse the screen answer (${text.length} characters)", e)
              null
            } catch (e: RuntimeException) {
              Log.w(TAG, "Could not parse the screen answer (${text.length} characters)", e)
              null
            }
          if (parsed != null) {
            listener.onResponse(FinishReason.STOP, parsed)
          } else {
            if (style == PromptStyle.CLOUD || text.isBlank()) {
              listener.onResponse(
                FinishReason.ERROR_PARSING_RESULT,
                error(FinishReason.ERROR_PARSING_RESULT),
              )
            } else {
              // A small model that cannot keep to the format still wrote something useful, so show
              // that rather than an error.
              listener.onResponse(FinishReason.STOP, fallback(text))
            }
          }
        }

        override fun onFailure(failure: GeminiFailure) {
          // The request performer has logged the failure.
          listener.onResponse(
            FinishReason.ERROR_RESPONSE,
            OverviewResponse.Error(
              errorReason = null,
              finishReason = FinishReason.ERROR_RESPONSE,
              message = describeFailure(failure),
            ),
          )
        }

        override fun onCancelled() {
          listener.onError(ErrorReason.JOB_CANCELLED)
        }
      },
    )
  }

  private fun error(finishReason: FinishReason) =
    OverviewResponse.Error(errorReason = null, finishReason = finishReason)

  private fun nodes(tree: ScreenTree, style: PromptStyle): String =
    if (style == PromptStyle.ON_DEVICE_SHORT || style == PromptStyle.ON_DEVICE_PLAIN) {
      tree.compactDescription
    } else {
      tree.description
    }

  private fun nodeList(tree: AccessibilityTree, style: PromptStyle): String =
    (tree as? ScreenTree)?.let { nodes(it, style) }.orEmpty()

  /**
   * Asks for English when [bridge] translates the answer, otherwise for the language of answers
   * about [subject].
   */
  private fun languageInstruction(bridge: ModelTranslation.Bridge?, subject: AiAnswerLanguage.Subject): String {
    val language = if (bridge != null) "English" else answerLanguage(subject)
    return "Write all text in $language. Do not use markdown."
  }

  companion object {
    private const val TAG = "ScreenOverviewRequester"
    private const val UI_ELEMENT_FORMAT =
      """Each UI element is an object with these fields:
- "label": the name of the control as shown on screen.
- "description": what the control does, in one short sentence.
- "type": one of button, floating_action_button, text_field, header, checkbox, menu, slider, tab, link.
- "parent_container": one of tab_bar, top_navigation, bottom_navigation, side_menu, filters, post, list_item, main_content.
- "potentiallyMatchingNodes": a list of objects like {"uniqueId": 12}, with the numbers of the nodes that match the control, most likely first."""

    private const val OVERVIEW_INSTRUCTIONS =
      """You help a blind person who uses the TalkBack screen reader understand their phone screen. You get a screenshot and a numbered list of the accessibility nodes on the screen.

Reply with only a JSON object with these fields:
- "summary": 2 to 4 sentences about what the screen is for and what is on it. Mention important content that the node list does not describe, such as images, charts, or text in images. Do not list every element.
- "top_images": up to 3 short descriptions of the most important images on the screen. Use an empty list if there are none.
- "top_ui_elements": up to 6 of the most useful controls on the screen.

$UI_ELEMENT_FORMAT"""

    private const val QUERY_INSTRUCTIONS =
      """You help a blind person who uses the TalkBack screen reader understand their phone screen. You get a screenshot, a numbered list of the accessibility nodes on the screen, the conversation so far, and a question.

Reply with only a JSON object with these fields:
- "answer": the answer to the question, in plain text.
- "ui_elements": the controls that the answer refers to, or an empty list.

$UI_ELEMENT_FORMAT"""

    // For a model on the phone. The result screen shows only the summary, the images and the
    // answer, so nothing else is asked for. The example helps small models keep to the format.
    private const val ON_DEVICE_OVERVIEW_INSTRUCTIONS =
      """You help a blind person who uses the TalkBack screen reader understand their phone screen. You get a screenshot and a numbered list of the accessibility nodes on the screen.

Reply with only a JSON object with these fields:
- "summary": 2 to 4 sentences about what the screen is for and what is on it. Mention important content that the node list does not describe, such as images, charts, or text in images. Do not list every element.
- "top_images": up to 3 short descriptions of the most important images on the screen. Use an empty list if there are none.

Example: {"summary": "A chat with Sam. The last message asks about dinner.", "top_images": ["A photo of a dog on a beach"]}"""

    private const val ON_DEVICE_QUERY_INSTRUCTIONS =
      """You help a blind person who uses the TalkBack screen reader understand their phone screen. You get a screenshot, a numbered list of the accessibility nodes on the screen, the conversation so far, and a question.

Reply with only a JSON object with one field, "answer": the answer to the question, in plain text.

Example: {"answer": "The Send button is at the bottom right."}"""

    private const val SHORT_OVERVIEW_INSTRUCTIONS =
      """You help a blind person understand their phone screen. You get a screenshot and a numbered list of the nodes on the screen.

Reply with only a JSON object with these fields:
- "summary": 2 or 3 short sentences about what the screen is for and what is on it, including images or text in images that the list does not show.
- "top_images": up to 2 short descriptions of real pictures on the screen, or an empty list.

Example: {"summary": "A chat with Sam. The last message asks about dinner.", "top_images": []}"""

    private const val SHORT_QUERY_INSTRUCTIONS =
      """You help a blind person understand their phone screen. You get a screenshot, a numbered list of the nodes on the screen, the conversation so far, and a question.

Reply with only a JSON object with one field, "answer": a short plain answer to the question.

Example: {"answer": "The Send button is at the bottom right."}"""

    // No example: small models copy it instead of describing the screen.
    private const val PLAIN_OVERVIEW_START = "You describe a phone screen for a blind person."
    private const val PLAIN_OVERVIEW_INSTRUCTIONS =
      "In 2 sentences, say what this screen shows. Only say what you can see. Do not guess. " +
        "Reply in plain sentences."
    // The screen's text as a list to copy from, after the instructions. Given as the screen's
    // content instead, the model made up a story about it.
    private const val PLAIN_OVERVIEW_TEXTS =
      "When you name something, copy its text exactly from this list:"

    private const val PLAIN_QUERY_INSTRUCTIONS =
      """You help a blind person who uses a screen reader understand their phone screen. You get a screenshot, a numbered list of the text and controls on the screen, the conversation so far, and a question.

Answer the question in plain sentences, not JSON."""
  }
}
