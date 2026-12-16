package io.github.aaron_gh.sandfly.screenreader.sandflyai

import android.content.Context
import android.net.Uri
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.screenreader.SandFlyService
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils

/**
 * The paid features in the private SandFly AI module (aaron-gh/sandfly-ai). Published builds
 * include the module; builds without it get null from [SandflyAi.features] and show no AI
 * features.
 */
interface SandflyAiFeatures {
    fun onServiceConnected(service: SandFlyService)

    fun onServiceDestroyed(service: SandFlyService)

    /** The name of the agent command in command lists. */
    fun agentCommandLabel(context: Context): String

    /** Runs the agent command: records a task, or stops the recording or the running task. */
    fun startAgent(service: SandFlyService)

    /** The title of SandFly AI's settings screen in the main settings. */
    fun settingsTitle(context: Context): String

    /** The class name of the fragment of SandFly AI's settings screen. */
    val settingsFragment: String

    /** Handles a sandfly://ai/... link. Returns false when the link isn't one it knows. */
    fun handleLink(context: Context, uri: Uri): Boolean

    /** SandFly Pro's other commands for command lists: value to label. */
    fun commands(context: Context): Map<String, String>

    /** Runs the command [value] from [commands]. Returns false for any other value. */
    fun runCommand(service: SandFlyService, value: String): Boolean

    /**
     * The SandFly menu item for the command [value] from [commands]: its title and what it does,
     * run after the menu closes. Null leaves it out of the menu.
     */
    fun menuItem(service: SandFlyService, value: String): Pair<CharSequence, Runnable>?

    /**
     * As [menuItem], for a command that acts on [node], the item that had focus when the menu
     * opened.
     */
    fun menuItem(
        service: SandFlyService,
        value: String,
        node: AccessibilityNodeInfoCompat?,
    ): Pair<CharSequence, Runnable>? = menuItem(service, value)

    /**
     * Why SandFly Pro can't be used as the AI service, to say instead of sending the request, or
     * null when it has a licence to send.
     */
    fun aiServiceUnavailable(context: Context): String? = null

    /** The Worker refused the licence of an AI service request: checks its state again. */
    fun onAiServiceRefused(context: Context) {}

    /**
     * Asks for what a script should do and has the agent write it, or change the built script
     * [scriptId]. The result opens in the script builder for review.
     */
    fun buildScript(context: Context, scriptId: String?) {}

    /** The title of Settings sync's screen in Back up and restore, or null without one. */
    fun syncTitle(context: Context): String? = null

    /** The class name of the fragment of Settings sync's screen, or null without one. */
    val syncFragment: String?
        get() = null

    /** The title of the Remote control screen in the main settings, or null without one. */
    fun remoteTitle(context: Context): String? = null

    /** The class name of the fragment of the Remote control screen, or null without one. */
    val remoteFragment: String?
        get() = null

    /** The ID of the user guide heading about the module's screen [className], or null. */
    fun guideSection(className: String): String? = null
}

object SandflyAi {
    private const val TAG = "SandflyAi"

    /** SandFly Pro's commands that have SandFly menu items. */
    const val COMMAND_RECOGNIZE_SCREEN = "SFPRO_RECOGNIZE_SCREEN"
    const val COMMAND_SCREEN_RECOGNITION_IN_APP = "SFPRO_SCREEN_RECOGNITION_IN_APP"
    const val COMMAND_SCREEN_RECOGNITION_REPLACE = "SFPRO_SCREEN_RECOGNITION_REPLACE"
    const val COMMAND_EXPLORE_SCREEN = "SFPRO_EXPLORE_SCREEN"
    const val COMMAND_EXPLORE_IMAGE = "SFPRO_EXPLORE_IMAGE"

    /** Opens the Remote control screen. */
    const val COMMAND_REMOTE_CONTROL_SETTINGS = "SFPRO_REMOTE_SETTINGS"

    /** Opens the text field for an agent task. */
    const val COMMAND_TYPE_AGENT_TASK = "SFPRO_TYPE_AI_AGENT_TASK"
    private const val ENTRY = "io.github.aaron_gh.sandfly.ai.SandflyAiEntry"

    @JvmStatic
    val features: SandflyAiFeatures? by lazy {
        try {
            Class.forName(ENTRY).getDeclaredConstructor().newInstance() as SandflyAiFeatures
        } catch (e: ClassNotFoundException) {
            null
        } catch (e: ReflectiveOperationException) {
            LogUtils.e(TAG, "SandFly AI module present but not loadable: %s", e)
            null
        } catch (e: ClassCastException) {
            LogUtils.e(TAG, "SandFly AI module present but not loadable: %s", e)
            null
        }
    }

    @JvmStatic
    val isAvailable: Boolean
        get() = features != null
}
