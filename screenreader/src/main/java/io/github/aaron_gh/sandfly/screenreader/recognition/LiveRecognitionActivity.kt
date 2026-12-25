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

package io.github.aaron_gh.sandfly.screenreader.recognition

import android.Manifest
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.ImageFormat
import android.graphics.Matrix
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.Base64
import android.util.Size
import android.text.InputFilter
import android.text.InputType
import android.view.View
import android.view.WindowManager
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.ScrollView
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.camera.camera2.interop.Camera2Interop
import androidx.camera.camera2.interop.ExperimentalCamera2Interop
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.CameraState
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionStrategy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import androidx.lifecycle.LiveData
import io.github.aaron_gh.sandfly.screenreader.BuildConfig
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.SandFlyService
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.AiProvider
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.AiService
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.AiUse
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.ApiKeyPool
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.GeminiConfiguration
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.GeminiApiKey
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.local.LocalModelManager
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.local.ModelStage
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.AiAnswerLanguage
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.local.ModelTranslation
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.local.OnDeviceAiSettings
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.progress.DefaultProgressToneProvider
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.progress.ProgressTonePlayer
import io.github.aaron_gh.sandfly.screenreader.dictation.SandflyDictation
import io.github.aaron_gh.sandfly.screenreader.pause.PauseController
import io.github.aaron_gh.sandfly.utils.Performance
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import io.github.aaron_gh.sandfly.utils.monitor.RecentUserInput
import io.github.aaron_gh.sandfly.utils.ocr.LanguageTextRecognizer
import io.github.aaron_gh.sandfly.utils.output.SpeechController
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils
import java.io.ByteArrayOutputStream
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.function.Consumer
import java.util.concurrent.atomic.AtomicBoolean

/** The Live recognition screen. The camera runs only while this screen is in the foreground. */
class LiveRecognitionActivity : ComponentActivity() {
  private val enabled = mutableSetOf<RecognitionMode>()
  private val switches = mutableMapOf<RecognitionMode, CheckBox>()
  private val handler = Handler(Looper.getMainLooper())
  private val worker = Executors.newSingleThreadExecutor()
  private val processing = AtomicBoolean(false)
  private val announcements = RecognitionAnnouncements()
  private val pendingResults = linkedMapOf<String, Pair<String, Long>>()
  private val prefs by lazy { SharedPreferencesUtils.getSharedPreferences(this) }
  private val recognizer by lazy { LanguageTextRecognizer(this) }
  private var recognizerUsed = false
  // Read by the camera thread, to encode a frame only when it can be described.
  @Volatile private var describer: FrameDescriber? = null
  private var cameraProvider: ProcessCameraProvider? = null
  private var analysis: ImageAnalysis? = null
  private var preview: Preview? = null
  private var cameraState: LiveData<CameraState>? = null
  private lateinit var previewView: PreviewView
  private lateinit var status: TextView
  private lateinit var askPanel: LinearLayout
  private lateinit var questionField: EditText
  private lateinit var dictateButton: Button
  /** The question of Ask, kept between visits. Empty when none is set. */
  private var question = ""
  /**
   * The question as it goes to the model: in English when [bridge] translates, and empty until the
   * translation is in. Read by the camera thread through [requestModes].
   */
  @Volatile private var modelQuestion = ""
  /** Translates for an on-device model without the device language; see [ModelTranslation]. */
  private var bridge: ModelTranslation.Bridge? = null
  /** Whether it is known if [bridge] is needed, so that [modelQuestion] can be set. */
  private var bridgeReady = false
  /** The modes that frames are sent to AI for. Read by the camera thread. */
  @Volatile private var requestModes = emptySet<RecognitionMode>()
  /** Whether [dictateQuestion] is recording or recognizing the question. */
  private var dictating = false
  private var resumed = false
  private var dialogOpen = false
  private var pendingPermission: RecognitionMode? = null
  /** The modes that were on when the microphone permission was asked, which pauses the screen. */
  private var pendingMicrophone: Set<RecognitionMode>? = null
  /** Modes to turn back on in [onResume], and whether the question is then dictated. */
  private var restoreModes: Set<RecognitionMode>? = null
  private var dictateOnResume = false
  private var initialMode: RecognitionMode? = null
  private var pointAbove = true
  @Volatile private var generation = 0
  private val sensors by lazy { getSystemService(SensorManager::class.java) }
  private var lightListener: SensorEventListener? = null
  private val lightTone = LightTonePlayer()
  private val exposure = CameraExposure()
  /** The torch check box, or null without a camera flash. */
  private var torchBox: CheckBox? = null
  /** The bound camera while it has a flash unit. */
  private var torchCamera: Camera? = null
  /** The torch state set by hand while the camera runs, or null to follow [LiveTorch.AUTO_PREF]. */
  private var manualTorch: Boolean? = null
  /** Whether the light sensor read dark, for [LiveTorch.AUTO_PREF]. */
  private var dark = false
  /** Whether the torch is on, or is turned on when the camera opens. */
  private var torchLit = false
  /** Whether Light level or Light level tone was on at the last [reconcile]. */
  private var lightModes = false
  private var torchListener: SensorEventListener? = null
  private var spokenLight: Int? = null
  private var pendingLight: Int? = null
  private val speakLight = Runnable {
    pendingLight?.let {
      spokenLight = it
      pendingLight = null
      speak(getString(LightLevels.LABELS[it]), false)
    }
  }
  private val cameraPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
    val mode = pendingPermission
    pendingPermission = null
    if (granted && mode != null) {
      if (resumed) toggle(mode) else initialMode = mode
    } else report(R.string.live_recognition_camera_permission)
  }
  private val microphonePermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
    val modes = pendingMicrophone ?: return@registerForActivityResult
    pendingMicrophone = null
    if (resumed) {
      restore(modes, granted)
    } else {
      restoreModes = modes
      dictateOnResume = granted
    }
    if (!granted) report(R.string.live_recognition_microphone_permission)
  }

  /** While a mode is on: speaks a result that waited for speech or navigation to end. */
  private val runningCheck = object : Runnable {
    override fun run() {
      if (!resumed || enabled.isEmpty()) return
      if (!SandFlyService.isServiceActive() || PauseController.isPaused()) {
        stopRecognition()
        return
      }
      speakPendingResult()
      handler.postDelayed(this, CHECK_INTERVAL_MS)
    }
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    title = getString(R.string.live_recognition_title)
    initialMode = if (savedInstanceState == null) parseMode(intent) else null
    val column = LinearLayout(this).apply {
      orientation = LinearLayout.VERTICAL
      val pad = (16 * resources.displayMetrics.density).toInt()
      setPadding(pad, pad, pad, pad)
    }
    column.addView(TextView(this).apply {
      text = getString(R.string.live_recognition_instructions)
      textSize = 18f
    })
    previewView = PreviewView(this).apply {
      implementationMode = PreviewView.ImplementationMode.COMPATIBLE
      importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
    }
    column.addView(previewView, LinearLayout.LayoutParams(-1, (180 * resources.displayMetrics.density).toInt()))
    status = TextView(this).apply { text = getString(R.string.live_recognition_camera_off); textSize = 20f }
    column.addView(status)
    RecognitionMode.entries.forEach { mode ->
      val button = CheckBox(this).apply {
        text = getString(mode.label)
        textSize = 20f
        setOnClickListener { toggle(mode) }
      }
      switches[mode] = button
      column.addView(button)
      if (mode == RecognitionMode.ASK) column.addView(createAskPanel())
    }
    val above = RadioButton(this).apply {
      id = View.generateViewId()
      setText(R.string.live_recognition_point_above)
      isChecked = true
    }
    column.addView(RadioGroup(this).apply {
      addView(above)
      addView(RadioButton(this@LiveRecognitionActivity).apply {
        id = View.generateViewId()
        setText(R.string.live_recognition_point_below)
      })
      // Sent with each request, so recognition keeps running.
      setOnCheckedChangeListener { _, checked -> pointAbove = checked == above.id }
    })
    if (packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_FLASH)) {
      addTorchControls(column)
    }
    setContentView(ScrollView(this).apply { addView(column); fitsSystemWindows = true })
  }

  /** The question field and its buttons, shown while Ask is on. */
  private fun createAskPanel(): View {
    question = prefs.getString(QUESTION_PREF, null).orEmpty()
    questionField = EditText(this).apply {
      setHint(R.string.ai_question_hint)
      setText(question)
      textSize = 20f
      importantForAutofill = View.IMPORTANT_FOR_AUTOFILL_NO
      inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
      imeOptions = EditorInfo.IME_ACTION_DONE
      filters = arrayOf(InputFilter.LengthFilter(GeminiConfiguration.imageQnaTypingSizeLimit(context)))
      setOnEditorActionListener { view, actionId, _ ->
        if (actionId != EditorInfo.IME_ACTION_DONE) return@setOnEditorActionListener false
        setQuestion(view.text.toString())
        true
      }
    }
    dictateButton = Button(this).apply {
      setText(R.string.live_recognition_ask_dictate)
      setOnClickListener { dictateQuestion() }
    }
    askPanel = LinearLayout(this).apply {
      orientation = LinearLayout.VERTICAL
      visibility = View.GONE
      addView(questionField)
      addView(Button(this@LiveRecognitionActivity).apply {
        setText(R.string.live_recognition_ask_set)
        setOnClickListener { setQuestion(questionField.text.toString()) }
      })
      addView(dictateButton)
    }
    return askPanel
  }

  /**
   * The Torch check box, which works while the camera runs, and the Turn on the torch when dark
   * setting.
   */
  private fun addTorchControls(column: LinearLayout) {
    torchBox = CheckBox(this).apply {
      setText(R.string.live_recognition_torch)
      textSize = 20f
      isEnabled = false
      setOnClickListener { toggleTorch() }
    }
    column.addView(torchBox)
    column.addView(CheckBox(this).apply {
      setText(R.string.title_pref_picture_framing_torch)
      textSize = 20f
      isChecked = prefs.getBoolean(LiveTorch.AUTO_PREF, false)
      setOnCheckedChangeListener { _, checked ->
        prefs.edit { putBoolean(LiveTorch.AUTO_PREF, checked) }
        if (!checked) dark = false
        updateTorchSensor()
        applyTorch()
      }
    })
  }

  override fun onNewIntent(intent: Intent) {
    super.onNewIntent(intent)
    setIntent(intent)
    val mode = parseMode(intent) ?: return
    if (resumed) toggle(mode) else initialMode = mode
  }

  private fun parseMode(intent: Intent): RecognitionMode? =
    RecognitionMode.entries.find { it.name == intent.getStringExtra(EXTRA_MODE) }

  override fun onResume() {
    super.onResume()
    resumed = true
    LiveRecognition.attach(this)
    initialMode?.let { initialMode = null; toggle(it) }
    restoreModes?.let {
      restoreModes = null
      restore(it, dictateOnResume)
    }
  }

  /** Turns [modes] back on after the microphone permission was asked, and with [dictate], dictates. */
  private fun restore(modes: Set<RecognitionMode>, dictate: Boolean) {
    // Without a permission dialog, the screen wasn't paused and the modes are still on.
    if (!enabled.containsAll(modes)) {
      enabled.addAll(modes)
      reconcile()
    }
    if (dictate && RecognitionMode.ASK in enabled) dictateQuestion()
  }

  override fun onPause() {
    resumed = false
    if (dictating) SandflyDictation.cancelListen()
    dictating = false
    updateDictateButton()
    stopRecognition()
    LiveRecognition.detach(this)
    super.onPause()
  }

  override fun onDestroy() {
    stopTorchSensor()
    lightTone.stop()
    describer?.close()
    if (recognizerUsed) recognizer.close()
    worker.shutdown()
    super.onDestroy()
  }

  internal fun canUseRotor(): Boolean =
    resumed && !dialogOpen && pendingPermission == null && pendingMicrophone == null
  internal fun isEnabled(mode: RecognitionMode): Boolean = mode in enabled

  internal fun toggle(mode: RecognitionMode) {
    if (!canUseRotor()) { updateSwitches(); return }
    if (mode in enabled) {
      enabled.remove(mode)
      reconcile()
      speakMode(mode)
      return
    }
    if (mode == RecognitionMode.LIGHT && sensors?.getDefaultSensor(Sensor.TYPE_LIGHT) == null) {
      updateSwitches()
      report(R.string.live_recognition_no_light_sensor)
      return
    }
    if (mode.usesCamera &&
        checkSelfPermission(Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
      pendingPermission = mode
      updateSwitches()
      cameraPermission.launch(Manifest.permission.CAMERA)
      return
    }
    if (mode.usesAi && !canUseAi(mode)) {
      updateSwitches()
      return
    }
    enabled.add(mode)
    reconcile()
    speakMode(mode)
    if (mode == RecognitionMode.ASK) speak(questionState(), false)
  }

  /**
   * Whether the modes that use AI can be turned on: an AI service is in use, and the user agreed to
   * images being sent to it, which this asks once. When it asks, [mode] is turned on after Send.
   */
  private fun canUseAi(mode: RecognitionMode): Boolean {
    val backend = AiBackend.of(this, prefs)
    if (backend == AiBackend.NONE) {
      report(R.string.ai_service_not_set_up)
      return false
    }
    if (backend == AiBackend.GEMINI && GeminiApiKey.effectiveKey(prefs, BuildConfig.GEMINI_API_KEY).isBlank()) {
      report(R.string.gemini_model_needs_key)
      return false
    }
    // Nothing leaves the phone with on-device AI.
    if (backend == AiBackend.ON_DEVICE) return true
    val host =
      if (backend == AiBackend.SERVICE) AiService.host(prefs, AiUse.DESCRIPTIONS) else null
    val consent = if (host == null) CLOUD_CONSENT_PREF else SERVICE_CONSENT_PREF + host
    if (prefs.getBoolean(consent, false)) return true
    dialogOpen = true
    AlertDialog.Builder(this)
      .setTitle(if (host == null) getString(R.string.live_recognition_cloud_title)
        else getString(R.string.live_recognition_service_title, host))
      .setMessage(if (host == null) getString(R.string.live_recognition_cloud_message)
        else getString(R.string.live_recognition_service_message, host))
      .setNegativeButton(android.R.string.cancel, null)
      .setPositiveButton(R.string.live_recognition_send) { _, _ ->
        prefs.edit { putBoolean(consent, true) }
        dialogOpen = false
        if (resumed) toggle(mode)
      }.setOnDismissListener { dialogOpen = false }.show()
    return false
  }

  private fun updateSwitches() {
    switches.forEach { (mode, view) -> view.isChecked = mode in enabled }
    askPanel.visibility = if (RecognitionMode.ASK in enabled) View.VISIBLE else View.GONE
  }

  /** What is spoken for the question of Ask: the question, or that none is set. */
  private fun questionState(): String =
    if (question.isEmpty()) getString(R.string.live_recognition_ask_none)
    else getString(R.string.live_recognition_ask_question, question)

  /**
   * Sets the question of Ask, or clears it when [text] is blank. A new question applies at once:
   * the answer to the old one is dropped, and the next frame goes as soon as it can.
   */
  private fun setQuestion(text: String) {
    val value = text.trim()
    if (questionField.text.toString() != value) questionField.setText(value)
    val changed = value != question
    question = value
    prefs.edit { if (value.isEmpty()) remove(QUESTION_PREF) else putString(QUESTION_PREF, value) }
    if (changed) {
      announcements.forget(SOURCE_AI)
      pendingResults.remove(SOURCE_AI)
      SandFlyService.getInstance()?.speechController?.stopUtteranceGroup(SpeechController.UTTERANCE_GROUP_LIVE_RECOGNITION)
      updateModelQuestion()
    }
    LogUtils.d(TAG, "Question, %d characters", value.length)
    speak(questionState(), true)
  }

  /**
   * Sets [modelQuestion] from [question], translated into English when [bridge] translates, and
   * applies it at once.
   */
  private fun updateModelQuestion() {
    val value = question
    val translation = bridge
    modelQuestion = if (bridgeReady && translation == null) value else ""
    applyQuestion()
    if (!bridgeReady || translation == null || value.isEmpty()) return
    val token = generation
    translation.toEnglish(value) { english ->
      if (generation != token || question != value) return@toEnglish
      modelQuestion = english
      applyQuestion()
    }
  }

  private fun applyQuestion() {
    updateRequestModes()
    if (RecognitionMode.ASK in enabled) describer?.restart()
  }

  private fun updateRequestModes() {
    requestModes = if (describer == null) emptySet() else RecognitionMode.aiRequests(enabled, modelQuestion)
  }

  /**
   * Records the question with SandFly's dictation, which stops after a pause in speech, as Ask
   * about image does, or stops recording when it is on.
   */
  private fun dictateQuestion() {
    if (dictating && SandflyDictation.isListening) {
      SandflyDictation.stop()
      return
    }
    if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
      if (!canUseRotor()) return
      pendingMicrophone = enabled.toSet()
      microphonePermission.launch(Manifest.permission.RECORD_AUDIO)
      return
    }
    // Results that are being spoken would be recorded with the question.
    SandFlyService.getInstance()?.speechController?.stopUtteranceGroup(SpeechController.UTTERANCE_GROUP_LIVE_RECOGNITION)
    dictating = true
    // The callback is called at once, with null, when recording can't start.
    val started = SandflyDictation.listen { text ->
      dictating = false
      if (isDestroyed) return@listen
      updateDictateButton()
      // Dictation says when nothing was recognized.
      val value = text?.trim().orEmpty()
      if (value.isNotEmpty()) setQuestion(value)
    }
    if (!started) dictating = false
    updateDictateButton()
  }

  private fun updateDictateButton() {
    if (!::dictateButton.isInitialized) return
    dictateButton.setText(if (dictating) R.string.live_recognition_ask_stop else R.string.live_recognition_ask_dictate)
  }
  private fun speakMode(mode: RecognitionMode) = speak(getString(R.string.live_recognition_mode_state,
    getString(mode.label), getString(if (mode in enabled) R.string.value_on else R.string.value_off)), true)

  internal fun stopAndFinish() { stopRecognition(); finish() }

  internal fun skipResult() {
    SandFlyService.getInstance()?.speechController?.interrupt(false)
    speakPendingResult(ignoreRecentInput = true)
  }

  private fun stopRecognition() {
    enabled.clear()
    reconcile()
  }

  /** Invalidates old OCR/network callbacks before replacing the enabled modes or camera. */
  private fun reconcile() {
    val token = ++generation
    LogUtils.i(TAG, "Modes: %s", enabled)
    stopLight()
    stopTorchSensor()
    if (torchLit) torchCamera?.cameraControl?.enableTorch(false)
    torchLit = false
    torchCamera = null
    // The torch would change what they measure.
    val light = !LiveTorch.allowsAuto(enabled)
    if (light && !lightModes) manualTorch = null
    lightModes = light
    lightTone.stop()
    SandFlyService.getInstance()?.speechController?.stopUtteranceGroup(SpeechController.UTTERANCE_GROUP_LIVE_RECOGNITION)
    describer?.close()
    describer = null
    bridge = null
    bridgeReady = false
    modelQuestion = ""
    requestModes = emptySet()
    cameraState?.removeObservers(this)
    cameraState = null
    analysis?.clearAnalyzer()
    val bound = listOfNotNull(preview, analysis).toTypedArray()
    if (bound.isNotEmpty()) cameraProvider?.unbind(*bound)
    analysis = null
    preview = null
    announcements.clear()
    pendingResults.clear()
    updateSwitches()
    handler.removeCallbacks(runningCheck)
    window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    if (!resumed || enabled.none { it.usesCamera }) {
      manualTorch = null
      dark = false
    }
    updateTorchBox()
    if (!resumed || enabled.isEmpty()) {
      status.setText(R.string.live_recognition_camera_off)
      return
    }
    window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    handler.post(runningCheck)
    if (RecognitionMode.LIGHT in enabled) startLight()
    if (RecognitionMode.LIGHT_TONE in enabled) lightTone.start()
    if (enabled.none { it.usesCamera }) {
      status.setText(R.string.live_recognition_camera_off)
      return
    }
    status.setText(R.string.live_recognition_camera_on)
    if (enabled.any { it.usesAi }) {
      describer = createDescriber(token)
      updateModelQuestion()
    }
    startCamera(token)
  }

  /** Speaks the light level, and each new level once it has held for [LIGHT_SETTLE_MS]. */
  private fun startLight() {
    val manager = sensors ?: return
    val sensor = manager.getDefaultSensor(Sensor.TYPE_LIGHT) ?: return
    val listener =
      object : SensorEventListener {
        override fun onSensorChanged(event: SensorEvent) {
          val spoken = spokenLight
          val level = LightLevels.level(event.values[0], spoken)
          if (spoken == null) {
            spokenLight = level
            speak(getString(LightLevels.LABELS[level]), false)
          } else if (level == spoken) {
            pendingLight = null
            handler.removeCallbacks(speakLight)
          } else if (level != pendingLight) {
            pendingLight = level
            handler.removeCallbacks(speakLight)
            handler.postDelayed(speakLight, LIGHT_SETTLE_MS)
          }
        }

        override fun onAccuracyChanged(sensor: Sensor, accuracy: Int) {}
      }
    if (manager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_NORMAL, handler)) {
      lightListener = listener
    }
  }

  private fun stopLight() {
    lightListener?.let { sensors?.unregisterListener(it) }
    lightListener = null
    handler.removeCallbacks(speakLight)
    spokenLight = null
    pendingLight = null
  }

  /** Turns the torch on or off by hand, until the camera stops or a light mode is turned on. */
  private fun toggleTorch() {
    if (torchCamera == null) {
      updateTorchBox()
      return
    }
    manualTorch = !torchLit
    updateTorchSensor()
    applyTorch()
    speakTorch(true)
  }

  /** Turns the torch on or off as [LiveTorch.isLit] says, while the camera runs with a flash. */
  private fun applyTorch() {
    val target = torchCamera ?: return
    val auto = prefs.getBoolean(LiveTorch.AUTO_PREF, false) && LiveTorch.allowsAuto(enabled)
    val lit = LiveTorch.isLit(manualTorch, auto, dark)
    if (lit == torchLit) return
    torchLit = lit
    target.cameraControl.enableTorch(lit)
    updateTorchBox()
  }

  private fun updateTorchBox() {
    val box = torchBox ?: return
    box.isEnabled = torchCamera != null
    box.isChecked = torchLit
  }

  private fun speakTorch(interrupt: Boolean) = speak(getString(R.string.live_recognition_mode_state,
    getString(R.string.live_recognition_torch),
    getString(if (torchLit) R.string.value_on else R.string.value_off)), interrupt)

  /**
   * Reads the light sensor while the camera runs with a flash and the torch follows it: with
   * [LiveTorch.AUTO_PREF] on, not set by hand, and without Light level or Light level tone.
   */
  private fun updateTorchSensor() {
    val follows = torchCamera != null && manualTorch == null && LiveTorch.allowsAuto(enabled) &&
      prefs.getBoolean(LiveTorch.AUTO_PREF, false)
    if (!follows) {
      stopTorchSensor()
      return
    }
    if (torchListener != null) return
    val manager = sensors ?: return
    val sensor = manager.getDefaultSensor(Sensor.TYPE_LIGHT) ?: return
    val listener =
      object : SensorEventListener {
        override fun onSensorChanged(event: SensorEvent) {
          if (torchListener !== this || event.values.isEmpty()) return
          val now = LiveTorch.isDark(event.values[0], dark)
          if (now == dark) return
          dark = now
          val wasLit = torchLit
          applyTorch()
          if (torchLit != wasLit) speakTorch(false)
        }

        override fun onAccuracyChanged(sensor: Sensor, accuracy: Int) {}
      }
    if (manager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_NORMAL, handler)) {
      torchListener = listener
    }
  }

  private fun stopTorchSensor() {
    torchListener?.let { sensors?.unregisterListener(it) }
    torchListener = null
  }

  /** Describes frames with what Describe image uses: see [AiBackend]. */
  private fun createDescriber(token: Int): FrameDescriber? {
    val language = AiAnswerLanguage.phrase(this, AiAnswerLanguage.Subject.CAMERA)
    val onResult = { text: String -> if (generation == token) announceResult(SOURCE_AI, text) }
    fun stopAi(message: String?) {
      if (generation != token) return
      enabled.removeAll { it.usesAi }
      reconcile()
      if (message != null) report(message)
    }
    val backend = AiBackend.of(this, prefs)
    // Only an on-device model translates; see below.
    bridgeReady = backend != AiBackend.ON_DEVICE
    return when (backend) {
      AiBackend.GEMINI -> {
        status.setText(R.string.live_recognition_connecting)
        GeminiLiveSession(
          ApiKeyPool.preferredKey(
            AiProvider.GEMINI.id,
            GeminiApiKey.effectiveKeys(prefs, BuildConfig.GEMINI_API_KEY),
            GeminiLiveProtocol.MODEL,
          ),
          language,
          onReady = { if (generation == token) status.setText(R.string.live_recognition_camera_on) },
          onResult = onResult,
          onFailure = { stopAi(getString(it)) },
        )
      }
      AiBackend.ON_DEVICE, AiBackend.SERVICE -> {
        val questions = LiveRecognition.imageQuestions(this)
        val onDevice = backend == AiBackend.ON_DEVICE
        val plain = onDevice && AiBackend.usesPlainPrompts(this)
        val tones = recognitionTones(onDevice)
        val stageListener = Consumer<ModelStage> { tones.onStage(it) }
        questions.setStageListener(stageListener)
        // An on-device model without the device language answers in English, translated back.
        // The question of Ask goes in English: see updateModelQuestion.
        if (onDevice) {
          ModelTranslation.prepare(this) {
            if (generation == token) {
              bridge = it
              bridgeReady = true
              updateModelQuestion()
            }
          }
        }
        val requests =
          RequestDescriber(
            prompt = { modes, above, asked ->
              val answerLanguage = if (bridge != null) "English" else language
              if (plain) GeminiLiveProtocol.plainPrompt(modes, above, answerLanguage, asked)
              else GeminiLiveProtocol.imagePrompt(modes, above, answerLanguage, asked)
            },
            ask = { prompt, jpeg, done ->
              // The prompt was just made with this bridge, or without one.
              val translation = bridge
              tones.onRequest()
              questions.ask(prompt, jpeg) { answer, failure ->
                tones.onRequestEnd(answer != null)
                if (answer == null || translation == null || RecognitionAnnouncements.isNone(answer)) {
                  done(answer, failure)
                } else {
                  translation.fromEnglish(answer) { done(it, null) }
                }
              }
            },
            cancel = questions::cancel,
            // The on-device model takes the next frame as soon as it is free; a service is paid for.
            minIntervalMs = if (onDevice) 0 else GeminiLiveSession.REQUEST_INTERVAL_MS,
            maxResultAgeMs = REQUEST_MAX_RESULT_AGE_MS,
            onResult = onResult,
            // A cancelled request said why itself, such as the phone being low on memory.
            onFailure = { stopAi(it?.userMessage(this)) },
          )
        object : FrameDescriber by requests {
          override fun close() {
            requests.close()
            tones.close()
            questions.setStageListener(null)
          }
        }
      }
      AiBackend.NONE -> {
        enabled.removeAll { it.usesAi }
        updateSwitches()
        report(R.string.ai_service_not_set_up)
        null
      }
    }
  }

  /** The progress tones for the requests that describe frames, as for Describe image. */
  private fun recognitionTones(onDevice: Boolean): RecognitionTones {
    val models = LocalModelManager.get(this)
    val player =
      ProgressTonePlayer(
        DefaultProgressToneProvider(),
        { tone ->
          SandFlyService.getInstance()
            ?.feedbackReturner
            ?.returnFeedback(Performance.EVENT_ID_UNTRACKED, tone.tone)
        },
        {
          if (onDevice) TimeUnit.SECONDS.toMillis(OnDeviceAiSettings.timeoutSeconds(prefs).toLong())
          else SERVICE_TONES_MS
        },
        {},
      )
    return RecognitionTones(RecognitionTones.PlayerTones(player)) {
      !onDevice || models.isModelLoaded()
    }
  }

  private fun startCamera(token: Int) {
    val future = ProcessCameraProvider.getInstance(this)
    future.addListener({
      if (generation != token || !resumed) return@addListener
      try {
        val provider = future.get()
        cameraProvider = provider
        val newPreview = Preview.Builder().build().also { it.setSurfaceProvider(previewView.surfaceProvider) }
        val light = RecognitionMode.LIGHT_TONE in enabled
        val newAnalysis = ImageAnalysis.Builder()
          .setResolutionSelector(ResolutionSelector.Builder().setResolutionStrategy(
            ResolutionStrategy(Size(1280, 720), ResolutionStrategy.FALLBACK_RULE_CLOSEST_LOWER_THEN_HIGHER)).build())
          .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
          .also { if (light) readExposure(it) }
          .build()
        val text = RecognitionMode.TEXT in enabled
        val colors = if (RecognitionMode.COLORS in enabled) ColorSampler() else null
        val colorAnnouncer = ColorAnnouncer()
        var lastFrame = -FRAME_INTERVAL_MS
        var lastLight = -LIGHT_TONE_INTERVAL_MS
        var lastColors = -COLOR_INTERVAL_MS
        newAnalysis.setAnalyzer(worker) { frame ->
          var took = false
          try {
            if (generation != token) return@setAnalyzer
            val now = SystemClock.elapsedRealtime()
            if (light && now - lastLight >= LIGHT_TONE_INTERVAL_MS) {
              lastLight = now
              measureLight(frame)
            }
            if (colors != null && now - lastColors >= COLOR_INTERVAL_MS) {
              lastColors = now
              measureColors(frame, colors, colorAnnouncer, token, now)
            }
            // Gemini takes a frame every few seconds at most, so most frames are only read for text.
            val ai = requestModes.isNotEmpty() && describer?.canRequest() == true
            if (now - lastFrame < FRAME_INTERVAL_MS || !(text || ai) ||
                !processing.compareAndSet(false, true)) {
              return@setAnalyzer
            }
            took = true
            lastFrame = now
            val raw = frame.toBitmap()
            val rotation = frame.imageInfo.rotationDegrees
            val bitmap = if (rotation == 0) raw else Bitmap.createBitmap(raw, 0, 0, raw.width, raw.height,
              Matrix().apply { postRotate(rotation.toFloat()) }, true).also { raw.recycle() }
            val jpeg = if (!ai) null else ByteArrayOutputStream().use {
              bitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, it)
              Base64.encodeToString(it.toByteArray(), Base64.NO_WRAP)
            }
            handler.post { processFrame(bitmap, jpeg, token, now) }
          } catch (e: Throwable) {
            LogUtils.e(TAG, "Frame failed: %s", e.javaClass.simpleName)
            // Includes OutOfMemoryError, which would otherwise stop the screen reader.
            if (took) processing.set(false)
            handler.post { if (generation == token) cameraFailed() }
          } finally { frame.close() }
        }
        preview = newPreview
        analysis = newAnalysis
        val camera = provider.bindToLifecycle(this, CameraSelector.DEFAULT_BACK_CAMERA, newPreview, newAnalysis)
        if (torchBox != null && camera.cameraInfo.hasFlashUnit()) {
          torchCamera = camera
          applyTorch()
          updateTorchSensor()
          updateTorchBox()
        }
        cameraState = camera.cameraInfo.cameraState
        cameraState?.observe(this) { state ->
          if (generation != token) return@observe
          if (state.error != null) {
            LogUtils.e(TAG, "Camera error %d", state.error!!.code)
            cameraFailed()
          } else if (state.type == CameraState.Type.OPEN && torchLit) {
            // The torch can't turn on before the camera is open, and turns off when it closes.
            camera.cameraControl.enableTorch(true)
          }
        }
      } catch (e: Exception) {
        LogUtils.e(TAG, "Camera not started: %s", e.javaClass.simpleName)
        if (generation == token) cameraFailed()
      }
    }, ContextCompat.getMainExecutor(this))
  }

  /** Has [exposure] read the exposure of each frame, for the Light level tone. */
  @OptIn(markerClass = [ExperimentalCamera2Interop::class])
  private fun readExposure(builder: ImageAnalysis.Builder) {
    Camera2Interop.Extender(builder).setSessionCaptureCallback(exposure)
  }

  /** Sets the pitch of the Light level tone from the luma plane of [frame]. Analysis thread. */
  private fun measureLight(frame: ImageProxy) {
    if (frame.format != ImageFormat.YUV_420_888) return
    val plane = frame.planes.firstOrNull() ?: return
    val mean = LightToneLevel.meanLinear(plane.buffer, frame.width, frame.height, plane.rowStride, plane.pixelStride)
    if (mean < 0f) return
    lightTone.setLevel(LightToneLevel.level(mean, exposure.exposureNs, exposure.iso, exposure.aperture))
  }

  /**
   * Names the colors of the centre of [frame] when they change, for Color detection. Analysis
   * thread.
   */
  private fun measureColors(frame: ImageProxy, sampler: ColorSampler, announcer: ColorAnnouncer, token: Int, now: Long) {
    if (frame.format != ImageFormat.YUV_420_888) return
    val planes = frame.planes
    if (planes.size < 3) return
    val result = sampler.measure(
      planes[0].buffer, planes[0].rowStride, planes[0].pixelStride,
      planes[1].buffer, planes[2].buffer, planes[1].rowStride, planes[1].pixelStride,
      frame.width, frame.height,
    )
    val spoken = announcer.update(result, now)
    if (spoken == ColorAnnouncer.NOTHING) return
    handler.post { if (generation == token) announceResult(SOURCE_COLORS, ColorNames.describe(this, spoken)) }
  }

  private fun cameraFailed() { stopRecognition(); report(R.string.live_recognition_camera_error) }

  private fun processFrame(bitmap: Bitmap, jpeg: String?, token: Int, capturedAt: Long) {
    fun release() { bitmap.recycle(); processing.set(false) }
    if (generation != token || !resumed) { release(); return }
    val modes = requestModes
    if (jpeg != null && modes.isNotEmpty()) describer?.describe(jpeg, modes, pointAbove, modelQuestion)
    if (RecognitionMode.TEXT !in enabled) { release(); return }
    try {
      recognizerUsed = true
      recognizer.process(bitmap, 0)
        .addOnSuccessListener { result ->
          LogUtils.v(TAG, "Text, %d characters, %d ms after the frame", result.text.length,
            SystemClock.elapsedRealtime() - capturedAt)
          if (generation == token &&
              SystemClock.elapsedRealtime() - capturedAt <= GeminiLiveSession.MAX_RESULT_AGE_MS) {
            announceResult(SOURCE_TEXT, result.text.take(MAX_TEXT_LENGTH))
          }
        }
        .addOnFailureListener { e ->
          LogUtils.e(TAG, "Text recognition failed: %s", e.javaClass.simpleName)
          if (generation == token) {
            enabled.remove(RecognitionMode.TEXT)
            reconcile()
            report(R.string.live_recognition_ocr_error)
          }
        }.addOnCompleteListener { release() }
    } catch (_: Exception) {
      release()
      enabled.remove(RecognitionMode.TEXT)
      reconcile()
      report(R.string.live_recognition_ocr_error)
    }
  }

  private fun announceResult(source: String, text: String) {
    if (!resumed || enabled.isEmpty() || PauseController.isPaused()) return
    pendingResults[source] = text to SystemClock.elapsedRealtime()
    speakPendingResult()
  }

  private fun speakPendingResult(ignoreRecentInput: Boolean = false) {
    if (!resumed || enabled.isEmpty() || PauseController.isPaused() || pendingResults.isEmpty()) return
    // They would be recorded with the question.
    if (dictating) return
    val speech = SandFlyService.getInstance()?.speechController ?: return
    // Keep at most the latest result per source while the user navigates. Never build a speech backlog.
    if (speech.isSpeaking || (!ignoreRecentInput && RecentUserInput.isRecent())) {
      LogUtils.v(TAG, "Result waits: speaking=%s", speech.isSpeaking)
      return
    }
    val now = SystemClock.elapsedRealtime()
    val iterator = pendingResults.iterator()
    while (iterator.hasNext()) {
      val (source, result) = iterator.next()
      iterator.remove()
      val age = now - result.second
      // Color detection speaks only changed colors itself, and more often than other results.
      if (age <= GeminiLiveSession.MAX_RESULT_AGE_MS &&
          (source == SOURCE_COLORS || announcements.shouldSpeak(source, result.first, now))) {
        LogUtils.d(TAG, "Speaking %s result, %d ms after it came", source, age)
        status.text = result.first
        speak(result.first, false)
        return
      }
      LogUtils.d(TAG, "Dropped %s result, %d characters, %d ms old", source, result.first.length, age)
    }
  }

  private fun report(message: Int) = report(getString(message))
  private fun report(message: String) { status.text = message; speak(message, true) }
  private fun speak(text: String, interrupt: Boolean) = LiveRecognition.speak(text, interrupt)


  companion object {
    const val EXTRA_MODE = "recognition_mode"
    /** Whether the user agreed to camera images being sent to Gemini. */
    private const val CLOUD_CONSENT_PREF = "pref_live_recognition_cloud_consent"
    private const val SOURCE_TEXT = "text"
    private const val SOURCE_AI = "ai"
    private const val SOURCE_COLORS = "colors"
    /** The first part of the key that says the user agreed to images going to an AI service. */
    private const val SERVICE_CONSENT_PREF = "pref_live_recognition_consent_"
    /** The question of Ask. */
    private const val QUESTION_PREF = "pref_live_recognition_question"
    /** How old an answer from the on-device model or an AI service can be when it comes. */
    private const val REQUEST_MAX_RESULT_AGE_MS = 30_000L
    /** How long the progress tones play for a request to a service, as for Describe image. */
    private const val SERVICE_TONES_MS = 35_000L
    private const val FRAME_INTERVAL_MS = 1_000L
    private const val CHECK_INTERVAL_MS = 500L
    private const val LIGHT_SETTLE_MS = 1000L
    /** How often the Light level tone follows the camera. */
    private const val LIGHT_TONE_INTERVAL_MS = 50L
    /** How often Color detection reads the camera. */
    private const val COLOR_INTERVAL_MS = 200L
    private const val JPEG_QUALITY = 70
    private const val MAX_TEXT_LENGTH = 1_200
    private const val TAG = "LiveRecognition"
  }
}
