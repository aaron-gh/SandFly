/*
 * Copyright (C) 2024 The Android Open Source Project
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

package io.github.aaron_gh.sandfly.screenreader.actor.gemini;

import static io.github.aaron_gh.sandfly.screenreader.PrimesController.TimerAction.GEMINI_ON_DEVICE_RESPONSE_LATENCY;
import static io.github.aaron_gh.sandfly.screenreader.PrimesController.TimerAction.GEMINI_RESPONSE_LATENCY;
import static io.github.aaron_gh.sandfly.screenreader.actor.gemini.GeminiActor.ErrorReason.BITMAP_COMPRESSION_FAIL;
import static io.github.aaron_gh.sandfly.screenreader.actor.gemini.GeminiActor.ErrorReason.DISABLED;
import static io.github.aaron_gh.sandfly.screenreader.actor.gemini.GeminiActor.ErrorReason.EMPTY_PROMPT;
import static io.github.aaron_gh.sandfly.screenreader.actor.gemini.GeminiActor.ErrorReason.FEATURE_DOWNLOADING;
import static io.github.aaron_gh.sandfly.screenreader.actor.gemini.GeminiActor.ErrorReason.JOB_CANCELLED;
import static io.github.aaron_gh.sandfly.screenreader.actor.gemini.GeminiActor.ErrorReason.NETWORK_ERROR;
import static io.github.aaron_gh.sandfly.screenreader.actor.gemini.GeminiActor.ErrorReason.NO_IMAGE;
import static io.github.aaron_gh.sandfly.screenreader.actor.gemini.GeminiActor.ErrorReason.UNSUPPORTED;
import static io.github.aaron_gh.sandfly.screenreader.actor.gemini.GeminiActor.FinishReason.ERROR_BLOCKED;
import static io.github.aaron_gh.sandfly.screenreader.actor.gemini.GeminiActor.FinishReason.ERROR_NOT_FINISHED;
import static io.github.aaron_gh.sandfly.screenreader.actor.gemini.GeminiActor.FinishReason.ERROR_PARSING_RESULT;
import static io.github.aaron_gh.sandfly.screenreader.actor.gemini.GeminiActor.FinishReason.ERROR_RESPONSE;
import static io.github.aaron_gh.sandfly.screenreader.actor.gemini.GeminiActor.FinishReason.STOP;
import static io.github.aaron_gh.sandfly.screenreader.actor.gemini.ui.screenqa.ErrorMessagesKt.getErrorMessage;
import static io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics.GeminiFeedbackType.GEMINI_FEEDBACK_NONE;
import static io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics.GeminiFeedbackType.GEMINI_FEEDBACK_THUMBS_DOWN;
import static io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics.GeminiFeedbackType.GEMINI_FEEDBACK_THUMBS_UP;
import static io.github.aaron_gh.sandfly.utils.Performance.EVENT_ID_UNTRACKED;
import static java.util.concurrent.TimeUnit.SECONDS;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.os.Handler;
import android.os.SystemClock;
import android.text.TextUtils;
import android.util.Log;
import androidx.annotation.StringRes;
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.local.LocalModel;
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.local.LocalModelManager;
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.local.ModelStage;
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.local.OnDeviceAiSettings;
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils;
import io.github.aaron_gh.sandfly.utils.output.FeedbackItem;
import io.github.aaron_gh.sandfly.utils.output.SpeechController.SpeakOptions;
import io.github.aaron_gh.sandfly.screenreader.Feedback;
import io.github.aaron_gh.sandfly.screenreader.Feedback.GeminiRequest;
import io.github.aaron_gh.sandfly.screenreader.Feedback.ScreenOverviewResult;
import io.github.aaron_gh.sandfly.screenreader.Pipeline;
import io.github.aaron_gh.sandfly.screenreader.PrimesController;
import io.github.aaron_gh.sandfly.screenreader.R;
import io.github.aaron_gh.sandfly.screenreader.SandFlyService;
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.AiCoreEndpoint.AiFeatureDownloadCallback;
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.GeminiCommand.CommonRequest;
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.GeminiCommand.ScreenOverview;
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.GeminiCommand.ScreenQuery;
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.progress.DefaultProgressToneProvider;
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.progress.ProgressTonePlayer;
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.progress.ProgressToneProvider.Tone;
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.screenqa.OverviewResponse;
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.screenqa.ScreenTree;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import io.github.aaron_gh.sandfly.gemineye.api.AccessibilityTree;
import io.github.aaron_gh.sandfly.gemineye.screenoverview.json.ParseException;
import io.github.aaron_gh.sandfly.gemineye.screenoverview.json.Parser;
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.ui.BottomSheetResultOverlay;
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.ui.CaptionResultDialog;
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.ui.ImageQnaChatAdapter.ImageQnaMessage;
import io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics;
import io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics.GeminiChatEntry;
import io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics.GeminiDescription;
import io.github.aaron_gh.sandfly.screenreader.imagecaption.ImageCaptionUtils;
import io.github.aaron_gh.sandfly.screenreader.imagecaption.ImageCaptionUtils.CaptionType;
import io.github.aaron_gh.sandfly.screenreader.imagecaption.Result;
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils;
import com.google.common.collect.ImmutableList;
import io.github.aaron_gh.sandfly.gemineye.screenoverview.json.ChatHistoryItem;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;
import org.checkerframework.checker.nullness.qual.Nullable;

/** GeminiActor performs Gemini commands, via {@link GeminiEndpoint}. */
public class GeminiActor {

  /** Enumerates the supported actions for requesting a Gemini command. */
  public enum Action {
    UNKNOWN,
    IMAGE_DESCRIPTION,
    SCREEN_DESCRIPTION,
    IMAGE_QNA,
    SCREEN_QNA
  }

  /** Enumerates the possible reasons that is associated with a Gemini response. */
  public enum FinishReason {
    STOP, // Natural stop point of the model or provided stop sequence.
    ERROR_PARSING_RESULT,
    ERROR_RESPONSE,
    ERROR_BLOCKED,
    ERROR_NOT_FINISHED
  }

  /** Enumerates the possible error reasons for requesting a Gemini command. */
  public enum ErrorReason {
    UNSUPPORTED,
    DISABLED,
    NETWORK_ERROR,
    NO_IMAGE,
    EMPTY_PROMPT,
    BITMAP_COMPRESSION_FAIL,
    FEATURE_DOWNLOADING,
    JOB_CANCELLED
  }

  /** Defines a callback interface for handling responses received from Gemini server. */
  public interface GeminiResponseListener extends GeminiResponseCallback<String> {}

  /** Defines the core contract for classes implementing a connection to Gemini server. */
  public interface GeminiEndpoint {
    boolean createRequestGeminiCommand(
        String text,
        Bitmap image,
        boolean manualTrigger,
        GeminiResponseListener geminiResponseListener);

    default boolean createRequestGeminiCommand(GeminiCommand command) {
      return false;
    }

    /**
     * Sends a prompt without an image. Returns false when the request wasn't sent, after telling
     * the listener.
     */
    default boolean requestText(String prompt, GeminiResponseListener listener) {
      listener.onError(ErrorReason.UNSUPPORTED);
      return false;
    }

    void cancelCommand();

    /** Cancels the running command when the actor's wait timeout expires. */
    default void cancelOnTimeout() {
      cancelCommand();
    }

    /**
     * In general, TalkBack will maintain at most one outstanding Gemini transaction at all time. It
     * will abort the pending request before requesting a new one. One exception is when a manual
     * triggered transaction is pending, then an auto triggered transaction is not allowed until the
     * manual triggered one is done.
     *
     * @return if any manual triggered transaction is pending.
     */
    boolean hasPendingTransaction();
  }

  /** Read-only interface for GeminiActor state data. */
  public class State {
    public boolean hasAiCore() {
      return aiCoreEndpoint.hasAiCore();
    }

    public boolean isAiFeatureAvailable() {
      return aiCoreEndpoint.isAiFeatureAvailable();
    }
  }

  private static final String TAG = "GeminiActor";

  private static final long KEEP_WAITING_TIME_MS = SECONDS.toMillis(35);

  private final Context context;
  private final GeminiEndpoint geminiEndpoint;
  private final AiCoreEndpoint aiCoreEndpoint;
  private Pipeline.FeedbackReturner pipeline;
  private SandFlyAnalytics analytics;
  private final PrimesController primesController;
  // Record the start time of Gemini request, with which TalkBack can measure the latency when the
  // Gemini response is received.
  private long startTime;
  private final Handler mainHandler;
  private final ProgressTonePlayer progressTonePlayer;
  // Whether the on-device model reports when it loads, so its loading tones can be told apart.
  private boolean reportsModelStages;
  // The image description that waits for its answer, which the progress tones' timeout ends.
  private @Nullable OneAnswer waitingImageDescription;

  private final BottomSheetResultOverlay bottomSheetResultOverlay;

  public final State state;

  private long downloadedSizeInBytes = -1;
  private long featureSizeInBytes = -1;

  // Cached images for requesting Image Q&A.
  private final Map<Integer, byte[]> cachedImageMap = new HashMap<>();

  // Record the Gemini requestId to Gemini type(Server-side/On-device) mapping. Theoretically, the
  // map would be at most only one entry. We check each time before a new entry added, and clear the
  // map when it reaches the maximum value(REQUEST_ID_MAP_CAPACITY).
  // TODO: Consider to remove this protection scheme in the future.
  private final Map<Integer, Boolean> requestIdMap = new HashMap<>();
  private static final int REQUEST_ID_MAP_CAPACITY = 100;

  private AiFeatureDownloadCallback aiFeatureDownloadCallback =
      new AiFeatureDownloadCallback() {
        @Override
        public void onDownloadProgress(long currentSizeInBytes, long totalSizeInBytes) {
          downloadedSizeInBytes = currentSizeInBytes;
          featureSizeInBytes = totalSizeInBytes;
        }

        @Override
        public void onDownloadCompleted() {
          LogUtils.d(TAG, "GeminiActor - Feature download completed.");
        }
      };

  /** Retrieves necessary data from clients. */
  public interface GeminiChatMetricProcessor {
    void sendLog(boolean isScreenDescription, List<ImageQnaMessage> collectionList);
  }

  private final GeminiChatMetricProcessor chatMetrics =
      (isScreenDescription, collectionList) -> {
        GeminiDescription description = null;
        List<GeminiChatEntry> chatList = new ArrayList<>();
        boolean isFirstEntry = true;
        for (ImageQnaMessage collection : collectionList) {
          if (isFirstEntry) {
            description =
                new GeminiDescription(
                    isScreenDescription,
                    collection.isThumbUp()
                        ? GEMINI_FEEDBACK_THUMBS_UP
                        : collection.isThumbDown()
                            ? GEMINI_FEEDBACK_THUMBS_DOWN
                            : GEMINI_FEEDBACK_NONE);
            isFirstEntry = false;
          } else {
            chatList.add(
                new GeminiChatEntry(
                    isScreenDescription,
                    collection.isThumbUp()
                        ? GEMINI_FEEDBACK_THUMBS_UP
                        : collection.isThumbDown()
                            ? GEMINI_FEEDBACK_THUMBS_DOWN
                            : GEMINI_FEEDBACK_NONE,
                    collection.isVoiceInput(),
                    collection.getQuestionLength()));
          }
        }
        if (description != null) {
          analytics.onGeminiChatEntry(description, chatList);
        }
      };

  public GeminiActor(
      SandFlyService service,
      SandFlyAnalytics analytics,
      PrimesController primesController,
      GeminiEndpoint geminiEndpoint,
      AiCoreEndpoint aiCoreEndpoint) {
    context = service;
    this.analytics = analytics;
    this.primesController = primesController;
    this.geminiEndpoint = geminiEndpoint;
    this.mainHandler = new Handler(context.getMainLooper());
    this.progressTonePlayer =
        new ProgressTonePlayer(
            new DefaultProgressToneProvider(),
            this::playTone,
            this::keepWaitingTimeMs,
            this::onTimeout);
    this.aiCoreEndpoint = aiCoreEndpoint;
    this.aiCoreEndpoint.setAiFeatureDownloadCallback(aiFeatureDownloadCallback);
    state = new State();
    bottomSheetResultOverlay = new BottomSheetResultOverlay(service, chatMetrics);
  }

  public void setPipeline(Pipeline.FeedbackReturner pipeline) {
    this.pipeline = pipeline;
    bottomSheetResultOverlay.setPipeline(pipeline);
  }

  /**
   * Requests a new Gemini online session, utilizing the provided text and image data.
   *
   * @param requestId The requestId for identify the result
   * @param text The text content to be included in the Gemini session.
   * @param image The image to be associated with the Gemini session.
   */
  public void requestOnlineGeminiCommand(int requestId, Action action, String text, Bitmap image) {
    if (requestIdMap.size() > REQUEST_ID_MAP_CAPACITY) {
      LogUtils.w(TAG, "The requestIdMap reaches its max capacity.");
      requestIdMap.clear();
    }
    requestIdMap.put(requestId, /* isServerSide= */ true);
    analytics.onGeminiEvent(
        SandFlyAnalytics.GEMINI_REQUEST, /* serverSide= */ true, /* manualRequest= */ true);
    startTime = SystemClock.uptimeMillis();

    // Only Describe image is saved, not a voice command about the screen. The key of the image is
    // made where it is compressed, off the main thread.
    @Nullable
    SavedDescriptions saved =
        TextUtils.equals(text, context.getString(R.string.image_caption_with_gemini_prefix))
            ? savedDescriptions()
            : null;
    String details = AiAnswerLanguage.phrase(context, AiAnswerLanguage.Subject.IMAGE) + "\n" + text;
    // The caller keeps the image, so a copy is compressed.
    DataFieldUtils.encodeImageInBackground(
        image,
        /* recycle= */ false,
        saved == null ? null : bitmap -> DescriptionKey.of(bitmap, DescriptionKey.IMAGE, details),
        (imageBytes, key) -> {
          @Nullable String savedText = (saved == null || key == null) ? null : saved.find(key);
          if (savedText != null && imageBytes != null) {
            // Described before: the saved description, without a request.
            LogUtils.d(TAG, "Saved description for request %d", requestId);
            requestIdMap.put(requestId, /* isServerSide= */ true);
            cachedImageMap.put(requestId, imageBytes);
            responseImageCaptionResult(
                requestId,
                savedText,
                /* isSuccess= */ true,
                STOP,
                /* errorReason= */ null,
                /* manualTrigger= */ true);
            return;
          }
          // Only the first answer counts: a request that the timeout ended is not ended again
          // when its cancelled request reports.
          OneAnswer responseListener =
              new OneAnswer(
                  new GeminiResponseListener() {
                    @Override
                    public void onResponse(FinishReason finishReason, String text) {
                      if (saved != null && key != null && finishReason == STOP && text != null) {
                        saved.put(key, text);
                      }
                      // Instead of providing direct feedback, #handleImageCaptionResponse will send
                      // the result to the pipeline and rearrange it in ImageCaptioner. For use
                      // cases other than image captioning, we need another method to handle the
                      // result.
                      handleImageCaptionResponse(
                          requestId, finishReason, text, /* manualTrigger= */ true);
                    }

                    @Override
                    public void onError(ErrorReason errorReason) {
                      handleImageCaptionErrorResponse(
                          requestId, errorReason, /* manualTrigger= */ true);
                    }
                  });
          if (geminiEndpoint.createRequestGeminiCommand(
              new CommonRequest(
                  action, text, imageBytes, /* manualTrigger= */ true, responseListener))) {
            if (requestIdMap.size() > REQUEST_ID_MAP_CAPACITY) {
              LogUtils.w(TAG, "The requestIdMap reaches its max capacity.");
              requestIdMap.clear();
            }
            requestIdMap.put(requestId, /* isServerSide= */ true);
            progressTonePlayer.stop();
            aiCoreEndpoint.cancelCommand();
            startProgressTones();
            waitingImageDescription = responseListener;
            cachedImageMap.put(requestId, imageBytes);
          }
        });
  }

  /**
   * The saved descriptions, read if they aren't yet, while Save descriptions is on; null while it
   * is off, when they are released.
   */
  private @Nullable SavedDescriptions savedDescriptions() {
    SavedDescriptions saved = SavedDescriptions.get(context);
    if (!SavedDescriptions.isOn(context, SharedPreferencesUtils.getSharedPreferences(context))) {
      saved.release();
      return null;
    }
    saved.load();
    return saved;
  }

  /**
   * Requests a new Gemini online session, utilizing the provided screen overview.
   *
   * @param request the request to be sent to Gemini.
   */
  public void requestScreenOverview(GeminiRequest request) {
    if (request.imageBytes() == null) {
      // The request's image is compressed, then recycled, off the main thread.
      DataFieldUtils.encodeImageInBackground(
          request.image(),
          /* recycle= */ true,
          imageBytes -> requestScreenOverview(request, imageBytes));
    } else {
      requestScreenOverview(request, request.imageBytes());
    }
  }

  private void requestScreenOverview(GeminiRequest request, byte @Nullable [] imageBytes) {
    var requestId = request.requestId();
    var focusedNode = request.focusedNode();
    var query = request.text();
    var a11yTree = request.a11yTree();
    if (imageBytes == null) {
      LogUtils.e(TAG, "Invalid request for requestScreenOverview: required fields are null");
      return;
    }
    // Only a description of the screen is saved, not answers to questions about it.
    @Nullable String key = TextUtils.isEmpty(query) ? request.descriptionKey() : null;
    @Nullable SavedDescriptions saved = key == null ? null : savedDescriptions();
    if (saved != null && focusedNode != null) {
      @Nullable String savedText = saved.find(key);
      OverviewResponse.@Nullable Success savedOverview =
          savedText == null ? null : savedScreenOverview(savedText, focusedNode, imageBytes);
      if (savedOverview != null) {
        // Described before: the saved description, without a request.
        LogUtils.d(TAG, "Saved screen description for request %d", requestId);
        requestIdMap.put(requestId, /* isServerSide= */ true);
        responseScreenOverviewResult(requestId, savedOverview);
        requestIdMap.remove(requestId);
        return;
      }
    }

    if (requestIdMap.size() > REQUEST_ID_MAP_CAPACITY) {
      LogUtils.w(TAG, "The requestIdMap reaches its max capacity.");
      requestIdMap.clear();
    }
    requestIdMap.put(requestId, /* isServerSide= */ true);
    analytics.onGeminiEvent(
        SandFlyAnalytics.GEMINI_REQUEST, /* serverSide= */ true, /* manualRequest= */ true);
    startTime = SystemClock.uptimeMillis();
    var responseListener =
        new GeminiResponseCallback<OverviewResponse>() {
          @Override
          public void onResponse(FinishReason finishReason, OverviewResponse response) {
            if (saved != null
                && finishReason == STOP
                && response instanceof OverviewResponse.Success success) {
              saved.put(key, saveableScreenOverview(success));
            }
            // Instead of providing direct feedback, #handleImageCaptionResponse will send the
            // result to the pipeline and rearrange it in ImageCaptioner. For use cases other than
            // image captioning, we need another method to handle the result.
            handleScreenOverviewResponse(requestId, finishReason, response);
          }

          @Override
          public void onError(ErrorReason errorReason) {
            handleScreenOverviewErrorResponse(requestId, errorReason);
          }
        };

    GeminiCommand command;
    if (TextUtils.isEmpty(query)) {
      // if the user didn't ask anything, we just give an overview.
      command = new ScreenOverview(imageBytes, focusedNode, responseListener);
    } else if (a11yTree != null) {
      command =
          new ScreenQuery(imageBytes, a11yTree, query, request.chatHistory(), responseListener);
    } else {
      throw new IllegalArgumentException("Invalid GeminiRequest " + request);
    }

    if (geminiEndpoint.createRequestGeminiCommand(command)) {
      if (requestIdMap.size() > REQUEST_ID_MAP_CAPACITY) {
        LogUtils.w(TAG, "The requestIdMap reaches its max capacity.");
        requestIdMap.clear();
      }
      requestIdMap.put(requestId, /* isServerSide= */ true);
      progressTonePlayer.stop();
      aiCoreEndpoint.cancelCommand();
      startProgressTones();
    }

  }

  /**
   * The text a screen description is saved as: a hash of the items of the screen it was made for,
   * then the description as JSON.
   */
  private static String saveableScreenOverview(OverviewResponse.Success success) {
    return treeHash(success.getA11yTree())
        + "\n"
        + new Parser().serialize(success.getOverview());
  }

  /**
   * The saved screen description {@code saved} for the screen of {@code focusedNode}, or null when
   * it can't be read. Its list of controls points at items by their place in the list of items, so
   * it is left out when the items of the screen aren't those it was made for.
   */
  private static OverviewResponse.@Nullable Success savedScreenOverview(
      String saved, AccessibilityNodeInfoCompat focusedNode, byte[] imageBytes) {
    int newline = saved.indexOf('\n');
    if (newline < 0) {
      return null;
    }
    io.github.aaron_gh.sandfly.gemineye.screenoverview.json.ScreenOverview overview;
    try {
      overview = new Parser().parseScreenOverview(saved.substring(newline + 1));
    } catch (ParseException e) {
      LogUtils.w(TAG, "Saved screen description not read: %s", e);
      return null;
    }
    if (overview == null) {
      return null;
    }
    ScreenTree tree = ScreenTree.fromNode(focusedNode);
    if (!treeHash(tree).equals(saved.substring(0, newline))) {
      overview =
          new io.github.aaron_gh.sandfly.gemineye.screenoverview.json.ScreenOverview(
              overview.getSummary(), overview.getTopImages(), null);
    }
    return new OverviewResponse.Success(overview, tree, imageBytes);
  }

  /** A hash of the items of {@code tree} as they are sent with a screen description. */
  private static String treeHash(@Nullable AccessibilityTree tree) {
    String items = tree instanceof ScreenTree screenTree ? screenTree.getDescription() : "";
    return DescriptionKey.ofText(items);
  }

  /**
   * Requests a new Gemini online session for image Q&A.
   *
   * @param text The question text from the user.
   * @param history The conversation before the question.
   * @param imageBytes The image to be associated with the Gemini session.
   */
  public void requestImageQna(
      Action action, String text, @Nullable List<ChatHistoryItem> history, byte[] imageBytes) {
    GeminiResponseListener responseListener =
        new GeminiResponseListener() {
          @Override
          public void onResponse(FinishReason finishReason, String text) {
            // TODO: Add error handling for Gemini responses.
            switch (finishReason) {
              case STOP ->
                  analytics.onGeminiEvent(
                      SandFlyAnalytics.GEMINI_SUCCESS,
                      /* serverSide= */ true,
                      /* manualRequest= */ true);
              case ERROR_PARSING_RESULT ->
                  analytics.onGeminiFailEvent(
                      SandFlyAnalytics.GEMINI_FAIL_FAIL_TO_PARSE_RESPONSE, /* serverSide= */ true);
              case ERROR_RESPONSE ->
                  analytics.onGeminiFailEvent(
                      SandFlyAnalytics.GEMINI_FAIL_PROTOCOL_ERROR, /* serverSide= */ true);
              case ERROR_BLOCKED ->
                  analytics.onGeminiFailEvent(
                      SandFlyAnalytics.GEMINI_FAIL_CONTENT_BLOCKED, /* serverSide= */ true);
              case ERROR_NOT_FINISHED -> {
                //  Do nothing.
              }
            }
            progressTonePlayer.stop();
            if (TextUtils.isEmpty(text)) {
              // Response blocked, or a failure the endpoint could not explain.
              text = context.getString(R.string.gemini_error_message);
            }
            speak(text);
            bottomSheetResultOverlay.onImageQnaResponse(text);
          }

          @Override
          public void onError(ErrorReason errorReason) {
            switch (errorReason) {
              case UNSUPPORTED ->
                  analytics.onGeminiFailEvent(
                      SandFlyAnalytics.GEMINI_FAIL_SERVICE_UNAVAILABLE, /* serverSide= */ true);
              case DISABLED ->
                  analytics.onGeminiFailEvent(
                      SandFlyAnalytics.GEMINI_FAIL_USER_NOT_OPT_IN, /* serverSide= */ true);
              case NETWORK_ERROR ->
                  analytics.onGeminiFailEvent(
                      SandFlyAnalytics.GEMINI_FAIL_NETWORK_UNAVAILABLE, /* serverSide= */ true);
              case NO_IMAGE ->
                  analytics.onGeminiFailEvent(
                      SandFlyAnalytics.GEMINI_FAIL_NO_SCREENSHOT_PROVIDED, /* serverSide= */ true);
              case BITMAP_COMPRESSION_FAIL ->
                  analytics.onGeminiFailEvent(
                      SandFlyAnalytics.GEMINI_FAIL_FAIL_TO_ENCODE_PICTURE, /* serverSide= */ true);
              case EMPTY_PROMPT ->
                  analytics.onGeminiFailEvent(
                      SandFlyAnalytics.GEMINI_FAIL_COMMAND_NOT_PROVIDED, /* serverSide= */ true);
              case FEATURE_DOWNLOADING -> {
                // Do nothing
              }
              case JOB_CANCELLED ->
                  analytics.onGeminiFailEvent(
                      SandFlyAnalytics.GEMINI_FAIL_USER_ABORT, /* serverSide= */ true);
            }
            progressTonePlayer.stop();
            String text =
                context.getString(
                    errorReason == ErrorReason.UNSUPPORTED
                        ? R.string.ai_service_not_set_up
                        : R.string.gemini_error_message);
            speak(text);
            bottomSheetResultOverlay.onImageQnaResponse(text);
          }
        };

    analytics.onGeminiEvent(
        SandFlyAnalytics.GEMINI_REQUEST, /* serverSide= */ true, /* manualRequest= */ true);
    if (geminiEndpoint.createRequestGeminiCommand(
        new CommonRequest(
            action,
            text,
            imageBytes,
            /* manualTrigger= */ true,
            responseListener,
            history == null ? ImmutableList.of() : history))) {
      progressTonePlayer.stop();
      aiCoreEndpoint.cancelCommand();
      startProgressTones();
    }
  }

  /**
   * Sends a prompt without an image to the AI service in use, with the progress tones while it
   * waits. The listener gets the answer, or an error.
   */
  public void requestText(String prompt, GeminiResponseListener listener) {
    GeminiResponseListener stopTones =
        new GeminiResponseListener() {
          @Override
          public void onResponse(FinishReason finishReason, String text) {
            progressTonePlayer.stop();
            listener.onResponse(finishReason, text);
          }

          @Override
          public void onError(ErrorReason errorReason) {
            progressTonePlayer.stop();
            listener.onError(errorReason);
          }
        };
    if (geminiEndpoint.requestText(prompt, stopTones)) {
      progressTonePlayer.stop();
      startProgressTones();
    }
  }

  /**
   * Requests a new on-device Gemini session for image captioning.
   *
   * @param requestId The requestId for identify the result
   * @param image The image to be associated with the Gemini session.
   * @param manualTrigger Whether the request is triggered by user manually.
   */
  public void requestAiCoreImageCaptioning(int requestId, Bitmap image, boolean manualTrigger) {
    if (!manualTrigger
        && (aiCoreEndpoint.hasPendingTransaction() || geminiEndpoint.hasPendingTransaction())) {
      return;
    }
    if (requestIdMap.size() > REQUEST_ID_MAP_CAPACITY) {
      LogUtils.w(TAG, "The requestIdMap reaches its max capacity.");
      requestIdMap.clear();
    }
    requestIdMap.put(requestId, /* isServerSide= */ false);
    analytics.onGeminiEvent(
        SandFlyAnalytics.GEMINI_REQUEST, /* serverSide= */ false, manualTrigger);
    if (!aiCoreEndpoint.hasAiCore()) {
      handleImageCaptionErrorResponse(requestId, UNSUPPORTED, manualTrigger);
      return;
    }
    startTime = SystemClock.uptimeMillis();
    if (aiCoreEndpoint.createRequestGeminiCommand(
        context.getString(R.string.image_caption_with_gemini_prefix),
        image,
        manualTrigger,
        new GeminiResponseListener() {
          @Override
          public void onResponse(FinishReason finishReason, String text) {
            handleImageCaptionResponse(requestId, finishReason, text, manualTrigger);
          }

          @Override
          public void onError(ErrorReason errorReason) {
            handleImageCaptionErrorResponse(requestId, errorReason, manualTrigger);
          }
        })) {
      if (requestIdMap.size() > REQUEST_ID_MAP_CAPACITY) {
        LogUtils.w(TAG, "The requestIdMap reaches its max capacity.");
        requestIdMap.clear();
      }
      requestIdMap.put(requestId, /* isServerSide= */ false);
      progressTonePlayer.stop();
      geminiEndpoint.cancelCommand();
      progressTonePlayer.play(/* playTone= */ true, /* delayPlayTone= */ !manualTrigger);
    }
  }

  public void displayImageCaptioningResultDialog(
      int requestId,
      Result imageDescriptionResult,
      Result iconLabelResult,
      Result ocrTextResult,
      boolean isScreenDescription) {
    byte[] image = cachedImageMap.get(requestId);
    // Clear all caches once there is an image used by the image caption result dialog.
    cachedImageMap.clear();

    if (isScreenDescription && !GeminiConfiguration.screenOverviewEnabled(context)) {
      LogUtils.d(TAG, "Screen description is disabled");
      return;
    }

    if (AiResultOutput.takeSpoken(requestId)) {
      CharSequence caption =
          ImageCaptionUtils.constructCaptionTextForManually(
              context, imageDescriptionResult, iconLabelResult, ocrTextResult);
      speak(caption);
      requestIdMap.remove(requestId);
      AiResultOutput.deliver(
          requestId, TextUtils.isEmpty(caption) ? null : caption.toString().trim());
      return;
    }

    if (isSupportImageQna(requestId)) {
      mainHandler.post(
          () ->
              bottomSheetResultOverlay.showImageCaptionResultBottomSheet(
                  image,
                  imageDescriptionResult,
                  iconLabelResult,
                  ocrTextResult,
                  isScreenDescription));
    } else {
      mainHandler.post(
          () ->
              new CaptionResultDialog(
                      context, imageDescriptionResult, iconLabelResult, ocrTextResult)
                  .showDialog());
    }
    if (requestIdMap.containsKey(requestId)) {
      requestIdMap.remove(requestId);
    }
  }

  public void displayScreenOverviewResultDialog(ScreenOverviewResult result) {
    Log.i(
        TAG,
        String.format(
            "Screen overview result %s, overviewEnabled=%b, imageQna=%b",
            result.response().getClass().getSimpleName(),
            GeminiConfiguration.screenOverviewEnabled(context),
            isSupportImageQna(result.requestId())));
    boolean spoken = AiResultOutput.takeSpoken(result.requestId());
    if (GeminiConfiguration.screenOverviewEnabled(context)) {
      if (result.response() instanceof OverviewResponse.Error error) {
        // Spoken, not a toast: Android hides toasts from an app whose notifications are off.
        speak(getErrorMessage(context, error));
        AiResultOutput.deliver(result.requestId(), null);
      } else if (spoken) {
        if (result.response() instanceof OverviewResponse.Success overview) {
          speak(overview.getOverview().getSummary());
          AiResultOutput.deliver(result.requestId(), overview.getOverview().getSummary());
        } else {
          AiResultOutput.deliver(result.requestId(), null);
        }
      } else if (isSupportImageQna(result.requestId())) {
        mainHandler.post(
            () -> bottomSheetResultOverlay.showScreenOverviewResultBottomSheet(result));
      } else {
        // Dialog result without the Q&A feature.
        if (result.response() instanceof OverviewResponse.Success overview) {
          mainHandler.post(
              () ->
                  new CaptionResultDialog(
                          context,
                          Result.create(
                              CaptionType.SCREEN_OVERVIEW, overview.getOverview().getSummary()))
                      .showDialog());
        }
      }
    } else {
      speak(context.getString(R.string.summary_pref_gemini_support_disabled));
    }
  }

  public void requestDismissDialog() {
    bottomSheetResultOverlay.requestDismissDialog();
  }

  public void stopProgressTones() {
    LogUtils.d(TAG, "stopProgressTones");
    progressTonePlayer.stopTones();
  }

  public void onUnbind() {
    progressTonePlayer.stop();
    if (geminiEndpoint != null) {
      geminiEndpoint.cancelCommand();
    }
    if (aiCoreEndpoint != null) {
      aiCoreEndpoint.onUnbind();
    }
    cachedImageMap.clear();
    AiResultOutput.clear();
    // Writes what changed and frees the memory, since the store outlives the service.
    SavedDescriptions.get(context).release();
  }

  private boolean isServerSideRequest(int requestId) {
    return requestIdMap.containsKey(requestId) && Objects.equals(requestIdMap.get(requestId), true);
  }

  private boolean isSupportImageQna(int requestId) {
    if (!isServerSideRequest(requestId)) {
      return false;
    }

    return GeminiConfiguration.imageQnaEnabled(context);
  }

  /**
   * Starts the progress tones for a request to the AI service in use. When the on-device model
   * answers it and has to load first, the model loading tones play until it is loaded.
   */
  private void startProgressTones() {
    LocalModelManager models = LocalModelManager.Companion.get(context);
    progressTonePlayer.play(
        /* playTone= */ true,
        /* delayPlayTone= */ false,
        /* modelLoading= */ reportsModelStages
            && models.answersRequests()
            && !models.isModelLoaded());
  }

  /**
   * Returns who is told what the on-device model does for the request that is running, which
   * switches the progress tones between loading and processing. Called on the main thread.
   */
  public Consumer<ModelStage> modelStageListener() {
    reportsModelStages = true;
    return stage -> progressTonePlayer.setModelLoading(stage == ModelStage.LOADING);
  }

  private void playTone(Tone tone) {
    pipeline.returnFeedback(EVENT_ID_UNTRACKED, tone.tone);
  }

  private void handleImageCaptionResponse(
      int requestId, FinishReason finishReason, String text, boolean manualTrigger) {
    switch (finishReason) {
      case STOP -> {
        analytics.onGeminiEvent(
            SandFlyAnalytics.GEMINI_SUCCESS, isServerSideRequest(requestId), manualTrigger);
        responseImageCaptionResult(
            requestId, text, /* isSuccess= */ true, STOP, /* errorReason= */ null, manualTrigger);
        PrimesController.TimerAction action = GEMINI_RESPONSE_LATENCY;
        if (requestIdMap.containsKey(requestId)
            && Objects.equals(requestIdMap.get(requestId), false)) {
          action = GEMINI_ON_DEVICE_RESPONSE_LATENCY;
        }
        primesController.recordDuration(action, startTime, SystemClock.uptimeMillis());
      }
      case ERROR_PARSING_RESULT -> {
        analytics.onGeminiFailEvent(
            SandFlyAnalytics.GEMINI_FAIL_FAIL_TO_PARSE_RESPONSE, isServerSideRequest(requestId));
        responseImageCaptionResult(
            requestId,
            R.string.gemini_error_parsing_result,
            /* isSuccess= */ false,
            ERROR_PARSING_RESULT,
            manualTrigger);
      }
      case ERROR_RESPONSE -> {
        analytics.onGeminiFailEvent(
            SandFlyAnalytics.GEMINI_FAIL_PROTOCOL_ERROR, isServerSideRequest(requestId));
        // The text says what went wrong, when the endpoint knows.
        responseImageCaptionResult(
            requestId,
            TextUtils.isEmpty(text) ? context.getString(R.string.gemini_error_message) : text,
            /* isSuccess= */ false,
            ERROR_RESPONSE,
            /* errorReason= */ null,
            manualTrigger);
      }
      case ERROR_BLOCKED -> {
        analytics.onGeminiFailEvent(
            SandFlyAnalytics.GEMINI_FAIL_CONTENT_BLOCKED, isServerSideRequest(requestId));
        responseImageCaptionResult(
            requestId,
            R.string.gemini_block_message,
            /* isSuccess= */ false,
            ERROR_BLOCKED,
            manualTrigger);
      }
      case ERROR_NOT_FINISHED -> {
        //  Do nothing.
      }
    }
    if (finishReason != STOP && requestIdMap.containsKey(requestId)) {
      // We don't remove the requestId from the map for the STOP (Gemini replied successfully) case,
      // because the requestId is needed to determine the UI (either bottomsheet or dialog) style.
      requestIdMap.remove(requestId);
    }
    progressTonePlayer.stop();
  }

  private void handleImageCaptionErrorResponse(
      int requestId, ErrorReason errorReason, boolean manualTrigger) {
    switch (errorReason) {
      case UNSUPPORTED -> {
        analytics.onGeminiFailEvent(
            SandFlyAnalytics.GEMINI_FAIL_SERVICE_UNAVAILABLE, isServerSideRequest(requestId));
        responseImageCaptionResult(
            requestId,
            R.string.ai_service_not_set_up,
            /* isSuccess= */ false,
            UNSUPPORTED,
            manualTrigger);
      }
      case DISABLED -> {
        analytics.onGeminiFailEvent(
            SandFlyAnalytics.GEMINI_FAIL_USER_NOT_OPT_IN, isServerSideRequest(requestId));
        responseImageCaptionResult(
            requestId,
            R.string.summary_pref_gemini_support_disabled,
            /* isSuccess= */ false,
            DISABLED,
            manualTrigger);
      }
      case NETWORK_ERROR -> {
        analytics.onGeminiFailEvent(
            SandFlyAnalytics.GEMINI_FAIL_NETWORK_UNAVAILABLE, isServerSideRequest(requestId));
        responseImageCaptionResult(
            requestId,
            R.string.gemini_network_error,
            /* isSuccess= */ false,
            NETWORK_ERROR,
            manualTrigger);
      }
      case NO_IMAGE -> {
        analytics.onGeminiFailEvent(
            SandFlyAnalytics.GEMINI_FAIL_NO_SCREENSHOT_PROVIDED, isServerSideRequest(requestId));
        responseImageCaptionResult(
            requestId,
            R.string.gemini_screenshot_unavailable,
            /* isSuccess= */ false,
            NO_IMAGE,
            manualTrigger);
      }
      case BITMAP_COMPRESSION_FAIL -> {
        analytics.onGeminiFailEvent(
            SandFlyAnalytics.GEMINI_FAIL_FAIL_TO_ENCODE_PICTURE, isServerSideRequest(requestId));
        responseImageCaptionResult(
            requestId,
            R.string.gemini_screenshot_unavailable,
            /* isSuccess= */ false,
            BITMAP_COMPRESSION_FAIL,
            manualTrigger);
      }
      case EMPTY_PROMPT -> {
        analytics.onGeminiFailEvent(
            SandFlyAnalytics.GEMINI_FAIL_COMMAND_NOT_PROVIDED, isServerSideRequest(requestId));
        responseImageCaptionResult(
            requestId,
            context.getString(
                R.string.voice_commands_partial_result,
                context.getString(R.string.title_pref_help)),
            /* isSuccess= */ false,
            EMPTY_PROMPT,
            manualTrigger);
      }
      case FEATURE_DOWNLOADING -> {
        analytics.onGeminiFailEvent(
            SandFlyAnalytics.GEMINI_FAIL_SERVICE_UNAVAILABLE, isServerSideRequest(requestId));
        if (featureSizeInBytes > 0
            && downloadedSizeInBytes >= 0
            && (featureSizeInBytes >= downloadedSizeInBytes)) {
          long downloadedSizeInMb = downloadedSizeInBytes / (1024 * 1024);
          long sizeInMb = featureSizeInBytes / (1024 * 1024);
          responseImageCaptionResult(
              requestId,
              context.getString(
                  R.string.message_aifeature_downloading_with_progress,
                  downloadedSizeInMb,
                  sizeInMb),
              /* isSuccess= */ false,
              FEATURE_DOWNLOADING,
              manualTrigger);
        } else {
          LogUtils.w(TAG, "Can't get the download progress.");
          responseImageCaptionResult(
              requestId,
              R.string.message_aifeature_downloading,
              /* isSuccess= */ false,
              FEATURE_DOWNLOADING,
              manualTrigger);
        }
      }
      case JOB_CANCELLED -> {
        analytics.onGeminiFailEvent(
            SandFlyAnalytics.GEMINI_FAIL_USER_ABORT, isServerSideRequest(requestId));
        // Ends the caption request without a word, so that the next one is performed.
        responseImageCaptionResult(
            requestId, "", /* isSuccess= */ false, JOB_CANCELLED, manualTrigger);
      }
    }
    progressTonePlayer.stop();
  }

  private void handleScreenOverviewResponse(
      int requestId, FinishReason finishReason, OverviewResponse response) {
    Log.i(TAG, "Screen overview response: " + finishReason);
    switch (finishReason) {
      case STOP -> {
        analytics.onGeminiEvent(
            SandFlyAnalytics.GEMINI_SUCCESS, /* serverSide= */ true, /* manualRequest= */ true);
        responseScreenOverviewResult(requestId, response);
      }
      case ERROR_PARSING_RESULT -> {
        analytics.onGeminiFailEvent(
            SandFlyAnalytics.GEMINI_FAIL_FAIL_TO_PARSE_RESPONSE, /* serverSide= */ true);
        responseScreenOverviewResult(requestId, response);
      }
      case ERROR_RESPONSE -> {
        analytics.onGeminiFailEvent(
            SandFlyAnalytics.GEMINI_FAIL_PROTOCOL_ERROR, /* serverSide= */ true);
        responseScreenOverviewResult(requestId, response);
      }
      case ERROR_BLOCKED -> {
        analytics.onGeminiFailEvent(
            SandFlyAnalytics.GEMINI_FAIL_CONTENT_BLOCKED, /* serverSide= */ true);
        responseScreenOverviewResult(requestId, response);
      }
      case ERROR_NOT_FINISHED -> {
        //  Do nothing.
      }
    }
    if (requestIdMap.containsKey(requestId)) {
      requestIdMap.remove(requestId);
    }
    progressTonePlayer.stop();
  }

  /**
   * Says a result or error of something the user asked for. It is forced, so that it isn't
   * silenced while other audio plays, as SandFly's own speech can be.
   */
  private void speak(CharSequence text) {
    pipeline.returnFeedback(
        EVENT_ID_UNTRACKED,
        Feedback.speech(
            text, SpeakOptions.create().setFlags(FeedbackItem.FLAG_FORCE_FEEDBACK_ALL)));
  }

  private void handleScreenOverviewErrorResponse(int requestId, ErrorReason errorReason) {
    switch (errorReason) {
      case UNSUPPORTED -> {
        analytics.onGeminiFailEvent(
            SandFlyAnalytics.GEMINI_FAIL_SERVICE_UNAVAILABLE, /* serverSide= */ true);
        responseScreenOverviewResult(requestId, new OverviewResponse.Error(errorReason, null));
      }
      case DISABLED -> {
        analytics.onGeminiFailEvent(
            SandFlyAnalytics.GEMINI_FAIL_USER_NOT_OPT_IN, /* serverSide= */ true);
        responseScreenOverviewResult(requestId, new OverviewResponse.Error(errorReason, null));
      }
      case NETWORK_ERROR -> {
        analytics.onGeminiFailEvent(
            SandFlyAnalytics.GEMINI_FAIL_NETWORK_UNAVAILABLE, /* serverSide= */ true);
        responseScreenOverviewResult(requestId, new OverviewResponse.Error(errorReason, null));
      }
      case NO_IMAGE -> {
        analytics.onGeminiFailEvent(
            SandFlyAnalytics.GEMINI_FAIL_NO_SCREENSHOT_PROVIDED, /* serverSide= */ true);
        responseScreenOverviewResult(requestId, new OverviewResponse.Error(errorReason, null));
      }
      case BITMAP_COMPRESSION_FAIL -> {
        analytics.onGeminiFailEvent(
            SandFlyAnalytics.GEMINI_FAIL_FAIL_TO_ENCODE_PICTURE, /* serverSide= */ true);
        responseScreenOverviewResult(requestId, new OverviewResponse.Error(errorReason, null));
      }
      case JOB_CANCELLED ->
          analytics.onGeminiFailEvent(
              SandFlyAnalytics.GEMINI_FAIL_USER_ABORT, /* serverSide= */ true);
      default -> {}
    }
    progressTonePlayer.stop();
  }

  private void responseImageCaptionResult(
      int requestId,
      @StringRes int textId,
      boolean isSuccess,
      ErrorReason errorReason,
      boolean manualTrigger) {
    responseImageCaptionResult(
        requestId,
        context.getString(textId),
        isSuccess,
        ERROR_NOT_FINISHED,
        errorReason,
        manualTrigger);
  }

  private void responseImageCaptionResult(
      int requestId,
      @StringRes int textId,
      boolean isSuccess,
      FinishReason finishReason,
      boolean manualTrigger) {
    responseImageCaptionResult(
        requestId,
        context.getString(textId),
        isSuccess,
        finishReason,
        /* errorReason= */ null,
        manualTrigger);
  }

  private void responseImageCaptionResult(
      int requestId,
      String text,
      boolean isSuccess,
      ErrorReason errorReason,
      boolean manualTrigger) {
    responseImageCaptionResult(
        requestId, text, isSuccess, ERROR_NOT_FINISHED, errorReason, manualTrigger);
  }

  private void responseImageCaptionResult(
      int requestId,
      String text,
      boolean isSuccess,
      FinishReason finishReason,
      ErrorReason errorReason,
      Boolean manualTrigger) {
    if (!isSuccess) {
      // No need to cache the image for fail result.
      cachedImageMap.remove(requestId);
    }
    // Send the result to ImageCaptioner to integrate the resul with OCR and Icon detection, and
    // recycle images.
    pipeline.returnFeedback(
        EVENT_ID_UNTRACKED,
        Feedback.responseImageCaptionResult(
            requestId, text, isSuccess, finishReason, errorReason, manualTrigger));
  }

  private void responseScreenOverviewResult(
      int requestId, @StringRes int textId, boolean isSuccess, ErrorReason errorReason) {
    responseScreenOverviewResult(requestId, new OverviewResponse.Error(errorReason, null));
  }

  private void responseScreenOverviewResult(int requestId, OverviewResponse response) {
    pipeline.returnFeedback(
        EVENT_ID_UNTRACKED, Feedback.responseScreenOverviewResult(requestId, response));
  }

  private long keepWaitingTimeMs() {
    return keepWaitingTimeMs(context);
  }

  /**
   * How long to wait for an answer to an image request. The cloud gives up after a fixed time. A
   * model on the phone is slower, so the user sets it.
   */
  public static long keepWaitingTimeMs(Context context) {
    SharedPreferences prefs = SharedPreferencesUtils.getSharedPreferences(context);
    return LocalModelManager.Companion.get(context).answersRequests()
        ? SECONDS.toMillis(OnDeviceAiSettings.INSTANCE.timeoutSeconds(prefs))
        : KEEP_WAITING_TIME_MS;
  }

  private void onTimeout() {
    OneAnswer imageDescription = waitingImageDescription;
    waitingImageDescription = null;
    geminiEndpoint.cancelOnTimeout();
    aiCoreEndpoint.cancelCommand();
    // A cancelled request ends without a word, so the image description that timed out says so.
    if (imageDescription != null) {
      imageDescription.onResponse(ERROR_RESPONSE, timeoutMessage());
    }
  }

  private String timeoutMessage() {
    return timeoutMessage(context);
  }

  /** What to say when the AI service in use gave no answer within the time limit. */
  public static String timeoutMessage(Context context) {
    SharedPreferences prefs = SharedPreferencesUtils.getSharedPreferences(context);
    LocalModelManager models = LocalModelManager.Companion.get(context);
    @Nullable LocalModel model = models.answersRequests() ? models.activeModel() : null;
    if (model != null) {
      return context.getString(R.string.on_device_ai_timed_out, model.getName());
    }
    return context.getString(
        AiService.isSetUp(prefs, AiUse.DESCRIPTIONS)
            ? R.string.ai_service_error_timeout
            : R.string.gemini_error_timeout);
  }

  /**
   * Passes on the first answer or error of a request, and drops the ones after it. Main thread
   * only.
   */
  private static final class OneAnswer implements GeminiResponseListener {
    private final GeminiResponseListener listener;
    private boolean answered;

    OneAnswer(GeminiResponseListener listener) {
      this.listener = listener;
    }

    @Override
    public void onResponse(FinishReason finishReason, String text) {
      if (answered) {
        return;
      }
      answered = true;
      listener.onResponse(finishReason, text);
    }

    @Override
    public void onError(ErrorReason errorReason) {
      if (answered) {
        return;
      }
      answered = true;
      listener.onError(errorReason);
    }
  }
}
