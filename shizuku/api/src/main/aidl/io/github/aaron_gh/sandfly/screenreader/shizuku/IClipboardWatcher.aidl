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

package io.github.aaron_gh.sandfly.screenreader.shizuku;

/**
 * Told by the service running as the shell user each time the clipboard changes. SandFly and the
 * add-on, which runs the service in the Play build, are updated separately, so add new methods only
 * at the end, with new transaction codes.
 */
oneway interface IClipboardWatcher {
    /**
     * A new clip has [text], cut to MAX_CLIP_LENGTH, or null when it has none or only blanks, for
     * the clipboard history. Not told of a clip SandFly put back without adding it to the history.
     */
    void onClipText(String text) = 0;

    /**
     * What the clipboard holds after a new clip was read, told after onClipText when that is told:
     * its text, null when it has none, cut to MAX_CLIP_LENGTH; its HTML, null when it has none
     * or is longer than MAX_CLIP_LENGTH; whether they are all of the clip, as one item without a
     * link, an intent or an intent sender whose text wasn't cut; and whether SandFly put it back
     * without adding it to the clipboard history.
     */
    void onClip(String text, String html, boolean whole, boolean unrecorded) = 1;

    /**
     * What the clipboard holds after it changed isn't known: a password or a clip without text,
     * such as a picture, which isn't read; a clip that couldn't be read or told of; or nothing
     * shown, which can be an empty clipboard or one Android refused to show, such as on a locked
     * device. And whether SandFly put the clip back without adding it to the clipboard history.
     */
    void onClipUnread(boolean unrecorded) = 2;

    /**
     * The clipboard was emptied, as far as the service can tell, or holds the empty text SandFly
     * empties it with.
     */
    void onClipCleared() = 3;
}
