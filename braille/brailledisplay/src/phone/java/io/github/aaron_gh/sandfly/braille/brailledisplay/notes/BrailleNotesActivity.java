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
package io.github.aaron_gh.sandfly.braille.brailledisplay.notes;

import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.OpenableColumns;
import android.text.format.DateUtils;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.PreferenceScreen;
import io.github.aaron_gh.sandfly.braille.brailledisplay.R;
import io.github.aaron_gh.sandfly.utils.preference.PreferencesActivity;
import java.io.File;
import java.io.IOException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Lists the braille notes, and makes or opens one. */
public class BrailleNotesActivity extends PreferencesActivity {
  private static final String TAG = "BrailleNotesActivity";

  @Override
  protected PreferenceFragmentCompat createPreferenceFragment() {
    return new BrailleNotesFragment();
  }

  @Override
  protected String getFragmentTag() {
    return TAG;
  }

  /** Fragment that lists the notes. */
  public static class BrailleNotesFragment extends PreferenceFragmentCompat {
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private final ActivityResultLauncher<String[]> openFile =
        registerForActivityResult(new ActivityResultContracts.OpenDocument(), this::onFileChosen);

    @Override
    public void onCreatePreferences(Bundle bundle, String rootKey) {}

    @Override
    public void onResume() {
      super.onResume();
      // Notes change in the note screen, so the list is built each time it shows.
      buildScreen();
    }

    @Override
    public void onDestroy() {
      executor.shutdown();
      super.onDestroy();
    }

    private void buildScreen() {
      Context context = requireContext();
      PreferenceScreen screen = getPreferenceManager().createPreferenceScreen(context);
      Preference newNote = new Preference(context);
      newNote.setTitle(R.string.braille_notes_new);
      newNote.setIconSpaceReserved(false);
      newNote.setOnPreferenceClickListener(
          preference -> {
            try {
              openNote(BrailleNotes.create(context));
            } catch (IOException e) {
              Toast.makeText(context, R.string.braille_notes_save_failed, Toast.LENGTH_SHORT).show();
            }
            return true;
          });
      screen.addPreference(newNote);

      Preference open = new Preference(context);
      open.setTitle(R.string.braille_notes_open_file);
      open.setIconSpaceReserved(false);
      open.setOnPreferenceClickListener(
          preference -> {
            openFile.launch(new String[] {"*/*"});
            return true;
          });
      screen.addPreference(open);

      for (File note : BrailleNotes.list(context)) {
        Preference item = new Preference(context);
        item.setIconSpaceReserved(false);
        item.setTitle(titleOf(context, note));
        item.setSummary(
            DateUtils.formatDateTime(
                context,
                note.lastModified(),
                DateUtils.FORMAT_SHOW_DATE | DateUtils.FORMAT_SHOW_TIME));
        item.setOnPreferenceClickListener(
            preference -> {
              openNote(note);
              return true;
            });
        screen.addPreference(item);
      }
      setPreferenceScreen(screen);
    }

    private static String titleOf(Context context, File note) {
      String title = null;
      try {
        title = BrailleNotes.titleOf(BrailleNotes.read(note));
      } catch (IOException e) {
        // Listed as an empty note.
      }
      return title != null ? title : context.getString(R.string.braille_notes_empty);
    }

    private void openNote(File note) {
      startActivity(BrailleNoteActivity.intent(requireContext(), note));
    }

    private void onFileChosen(@Nullable Uri uri) {
      if (uri == null) {
        return;
      }
      Context context = requireContext().getApplicationContext();
      String name = displayName(context, uri);
      executor.execute(
          () -> {
            File note = BrailleNotes.importFile(context, uri, name);
            mainHandler.post(
                () -> {
                  if (!isAdded()) {
                    return;
                  }
                  if (note == null) {
                    Toast.makeText(context, R.string.braille_notes_open_failed, Toast.LENGTH_SHORT)
                        .show();
                  } else {
                    openNote(note);
                  }
                });
          });
    }

    @Nullable
    private static String displayName(Context context, Uri uri) {
      try (Cursor cursor =
          context
              .getContentResolver()
              .query(uri, new String[] {OpenableColumns.DISPLAY_NAME}, null, null, null)) {
        if (cursor != null && cursor.moveToFirst()) {
          return cursor.getString(0);
        }
      } catch (RuntimeException e) {
        // Without a name, the file is opened as text.
      }
      return null;
    }
  }

  /** Opens the list of notes. */
  public static Intent intent(Context context) {
    return new Intent(context, BrailleNotesActivity.class);
  }
}
