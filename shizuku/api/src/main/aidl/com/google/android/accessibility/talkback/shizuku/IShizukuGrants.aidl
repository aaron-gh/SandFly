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

package com.google.android.accessibility.talkback.shizuku;

import android.app.PendingIntent;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.MotionEvent;
import com.google.android.accessibility.talkback.shizuku.IClipboardWatcher;
import com.google.android.accessibility.talkback.shizuku.IVibrationWatcher;
import com.google.android.accessibility.talkback.shizuku.IVolumeKeyCommandListener;

/**
 * Runs as the shell user through Shizuku. Grants SandFly one of a few fixed permissions, and runs
 * the fixed commands of SandFly's quick settings.
 */
interface IShizukuGrants {
    /** Shizuku calls this when it stops the service. */
    void destroy() = 16777114;

    /**
     * Grants the permission with the ordinal [grant] in ShizukuGrants.Grant to [packageName].
     * Returns null if it was granted, or what went wrong.
     */
    String grant(int grant, String packageName) = 1;

    /**
     * Runs the command with the ordinal [command] in ShizukuCommand, with [argument]. Returns null
     * if it worked, or what went wrong.
     */
    String run(int command, String argument) = 2;

    /**
     * Whether the switch of the command with the ordinal [command] in ShizukuCommand is on: 1 for
     * on, 0 for off, and -1 if it can't be read.
     */
    int state(int command) = 3;

    /**
     * Installs the APKs read from [apks], of the given [sizes], as an update to [packageName],
     * recording [installer] as the package that installed it. The shell can record any installer
     * at install time, which an app itself can't. Returns null if it worked, or what went wrong.
     */
    String install(
        in ParcelFileDescriptor[] apks,
        in long[] sizes,
        String packageName,
        String installer) = 4;

    /**
     * Tells [watcher] the text of each clip put on the clipboard from now on, except clips marked
     * sensitive, such as passwords. Null stops telling the watcher told before.
     */
    void watchClipboard(IClipboardWatcher watcher) = 5;

    /**
     * The user's recent tasks, as in the system's overview, most recent first, at most [max]: a
     * Bundle of arrays of the same length, keyed as in RecentTask. Null if they can't be read.
     */
    Bundle recentTasks(int max) = 6;

    /**
     * Brings the recent task [taskId] to the front, as the system's overview does. Returns null if
     * it worked, or what went wrong.
     */
    String openTask(int taskId) = 7;

    /** Removes the recent task [taskId]. Returns null if it worked, or what went wrong. */
    String closeTask(int taskId) = 8;

    /**
     * Puts the recent task [taskId] in split screen beside the task in front. Returns null if it
     * worked, or what went wrong.
     */
    String splitTask(int taskId) = 9;

    /**
     * Ends split screen and leaves the task [taskId] on top. Does nothing outside split screen.
     * Returns null if it worked, or what went wrong.
     */
    String exitSplit(int taskId) = 10;

    /**
     * Injects a touch screen hover event, of MotionEvent [action] HOVER_ENTER, HOVER_MOVE or
     * HOVER_EXIT, at [x], [y] on the default display, for a hover that started at [downTime]. With
     * [waitForFinish], returns once the app under it has handled the event. Returns null if it
     * worked, or what went wrong.
     */
    String injectHover(int action, long downTime, float x, float y, boolean waitForFinish) = 11;

    /**
     * Routes assigned presses of dedicated built-in volume keys while the display is off.
     * speechUsage is the audio usage of SandFly's speech, which tells app calls apart. Returns null
     * if registration succeeds, or what went wrong.
     */
    String watchScreenOffVolumeKeys(
        in String[] commands, in long[] timings, int speechUsage,
        IVolumeKeyCommandListener listener) = 12;

    /** Returns the volume keys to Android immediately if this is still the current listener. */
    oneway void stopScreenOffVolumeKeys(IVolumeKeyCommandListener listener) = 13;

    /** The apps' shortcut names as a launcher reads them, keyed by package name, "/" and ID. */
    Bundle appShortcuts() = 14;

    /** The PendingIntent that opens shortcut [id] of [packageName] as its app, or null. */
    PendingIntent appShortcutIntent(String packageName, String id) = 15;

    /**
     * Whether the service runs as root instead of the shell user, as under Shizuku started with
     * root. Android then refuses the calls made with the shell's package, such as the shortcuts.
     */
    boolean runsAsRoot() = 16;

    /**
     * Injects a touch screen event from another device under remote control, as if the screen had
     * been touched. Returns null if it worked, or what went wrong.
     */
    String injectMotion(in MotionEvent event) = 17;

    /** Injects a key event from another device under remote control. Returns null if it worked. */
    String injectKey(in KeyEvent event) = 18;

    /**
     * Tells [watcher] each time a vibrator of the device starts or stops. Null stops telling the
     * watcher told before. Returns null if it worked, or what went wrong.
     */
    String watchVibrations(IVibrationWatcher watcher) = 19;

    /**
     * Starts recording everything the device plays, other than the audio of the app [excludeUid],
     * while it still plays: 48 kHz 16-bit stereo PCM in the returned pipe, until the pipe is closed
     * or [stopAudioCapture]. Null if it can't start.
     */
    ParcelFileDescriptor captureAudio(int excludeUid) = 20;

    /** Stops the recording started by [captureAudio]. */
    void stopAudioCapture() = 21;

    /**
     * Gives apps that record the microphone the audio read from [pcm] in its place: 48 kHz 16-bit
     * mono PCM, until the pipe ends. Null stops. Returns null if it worked, or what went wrong.
     */
    String injectMicrophone(in ParcelFileDescriptor pcm) = 22;
}
