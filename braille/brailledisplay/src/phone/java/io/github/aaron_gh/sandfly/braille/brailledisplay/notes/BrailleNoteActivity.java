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
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import io.github.aaron_gh.sandfly.braille.brailledisplay.R;
import android.net.Uri;
import android.os.SystemClock;
import androidx.annotation.Nullable;
import androidx.core.content.FileProvider;
import io.github.aaron_gh.sandfly.braille.brailledisplay.BrailleDisplayLog;
import io.github.aaron_gh.sandfly.braille.common.BrailleUserPreferences;
import io.github.aaron_gh.sandfly.braille.common.translate.BrailleLanguages.Code;
import io.github.aaron_gh.sandfly.braille.translate.BrailleTranslator;
import io.github.aaron_gh.sandfly.braille.translate.TranslationResult;
import io.github.aaron_gh.sandfly.braille.translate.liblouis.LiblouisLoader;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.io.File;
import java.io.IOException;

/** Shows a braille note in a text field, and saves it when the screen closes. */
public class BrailleNoteActivity extends AppCompatActivity {
  private static final String EXTRA_NOTE = "note";
  private static final int MENU_SHARE = 1;
  private static final int MENU_DELETE = 2;
  private static final int MENU_SHARE_BRF = 3;
  private static final String BRF_PREFS = "braille_notes";
  private static final String PREF_CELLS = "brf_line_cells";
  private static final String PREF_LINES = "brf_page_lines";
  private final ExecutorService executor = Executors.newSingleThreadExecutor();

  private File note;
  private EditText text;
  private String savedText = "";
  private boolean deleted;

  static Intent intent(Context context, File note) {
    return new Intent(context, BrailleNoteActivity.class).putExtra(EXTRA_NOTE, note.getName());
  }

  @Override
  protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    String name = getIntent().getStringExtra(EXTRA_NOTE);
    note = name == null ? null : new File(BrailleNotes.directory(this), name);
    if (note == null || !BrailleNotes.isNote(this, note) || !note.isFile()) {
      finish();
      return;
    }
    try {
      savedText = BrailleNotes.read(note);
    } catch (IOException e) {
      Toast.makeText(this, R.string.braille_notes_open_failed, Toast.LENGTH_SHORT).show();
      finish();
      return;
    }
    text = new EditText(this);
    text.setId(R.id.braille_note_text);
    text.setGravity(Gravity.TOP | Gravity.START);
    text.setInputType(
        InputType.TYPE_CLASS_TEXT
            | InputType.TYPE_TEXT_FLAG_MULTI_LINE
            | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
    text.setHint(R.string.braille_notes_hint);
    if (savedInstanceState == null) {
      text.setText(savedText);
    }
    // Without fitting the system windows, Android 15 and later draw the first lines under the
    // action bar.
    FrameLayout root = new FrameLayout(this);
    root.setFitsSystemWindows(true);
    root.addView(
        text,
        new ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
    setContentView(root);
    if (getSupportActionBar() != null) {
      getSupportActionBar().setDisplayHomeAsUpEnabled(true);
    }
    updateTitle();
    text.requestFocus();
  }

  private void updateTitle() {
    String title = BrailleNotes.titleOf(text.getText().toString());
    setTitle(title != null ? title : getString(R.string.braille_notes_empty));
  }

  @Override
  protected void onPause() {
    super.onPause();
    save();
  }

  private void save() {
    if (deleted || text == null) {
      return;
    }
    String current = text.getText().toString();
    if (isFinishing() && current.trim().isEmpty()) {
      // A note left empty isn't kept.
      deleted = note.delete();
      return;
    }
    if (current.equals(savedText)) {
      return;
    }
    try {
      BrailleNotes.write(note, current);
      savedText = current;
      updateTitle();
    } catch (IOException e) {
      Toast.makeText(this, R.string.braille_notes_save_failed, Toast.LENGTH_SHORT).show();
    }
  }

  @Override
  public boolean onCreateOptionsMenu(Menu menu) {
    menu.add(Menu.NONE, MENU_SHARE, Menu.NONE, R.string.braille_notes_share);
    menu.add(Menu.NONE, MENU_SHARE_BRF, Menu.NONE, R.string.braille_notes_share_brf);
    menu.add(Menu.NONE, MENU_DELETE, Menu.NONE, R.string.braille_notes_delete);
    return true;
  }

  @Override
  public boolean onOptionsItemSelected(MenuItem item) {
    if (item.getItemId() == android.R.id.home) {
      finish();
      return true;
    }
    if (item.getItemId() == MENU_SHARE) {
      Intent send =
          new Intent(Intent.ACTION_SEND)
              .setType("text/plain")
              .putExtra(Intent.EXTRA_TEXT, text.getText().toString());
      startActivity(Intent.createChooser(send, null));
      return true;
    }
    if (item.getItemId() == MENU_SHARE_BRF) {
      askBrfLayout(text.getText().toString());
      return true;
    }
    if (item.getItemId() == MENU_DELETE) {
      new AlertDialog.Builder(this)
          .setMessage(R.string.braille_notes_delete_confirm)
          .setPositiveButton(
              R.string.braille_notes_delete,
              (dialog, which) -> {
                deleted = true;
                BrailleNotes.writeBookmarks(note, List.of(), -1);
                if (!note.delete()) {
                  Toast.makeText(this, R.string.braille_notes_delete_failed, Toast.LENGTH_SHORT)
                      .show();
                }
                finish();
              })
          .setNegativeButton(android.R.string.cancel, null)
          .show();
      return true;
    }
    return super.onOptionsItemSelected(item);
  }

  @Override
  protected void onDestroy() {
    executor.shutdown();
    super.onDestroy();
  }

  /** Asks for the cells per line and lines per page of the BRF file, then shares it. */
  private void askBrfLayout(String content) {
    SharedPreferences prefs = getSharedPreferences(BRF_PREFS, MODE_PRIVATE);
    int padding = Math.round(24 * getResources().getDisplayMetrics().density);
    LinearLayout layout = new LinearLayout(this);
    layout.setOrientation(LinearLayout.VERTICAL);
    layout.setPadding(padding, padding / 2, padding, 0);
    EditText cells =
        numberField(layout, R.string.braille_notes_brf_line_cells, prefs.getInt(PREF_CELLS, 40));
    EditText lines =
        numberField(layout, R.string.braille_notes_brf_page_lines, prefs.getInt(PREF_LINES, 25));
    new AlertDialog.Builder(this)
        .setTitle(R.string.braille_notes_share_brf)
        .setView(layout)
        .setPositiveButton(
            R.string.braille_notes_share,
            (dialog, which) -> {
              int lineCells = clamp(parse(cells, 40), 10, 200);
              int pageLines = clamp(parse(lines, 25), 0, 200);
              prefs.edit().putInt(PREF_CELLS, lineCells).putInt(PREF_LINES, pageLines).apply();
              shareBrf(content, lineCells, pageLines);
            })
        .setNegativeButton(android.R.string.cancel, null)
        .show();
  }

  private EditText numberField(LinearLayout layout, int label, int value) {
    TextView title = new TextView(this);
    title.setText(label);
    EditText field = new EditText(this);
    field.setId(View.generateViewId());
    field.setInputType(InputType.TYPE_CLASS_NUMBER);
    field.setText(String.valueOf(value));
    title.setLabelFor(field.getId());
    layout.addView(title);
    layout.addView(field);
    return field;
  }

  private static int parse(EditText field, int fallback) {
    try {
      return Integer.parseInt(field.getText().toString().trim());
    } catch (NumberFormatException e) {
      return fallback;
    }
  }

  private static int clamp(int value, int min, int max) {
    return Math.max(min, Math.min(max, value));
  }

  /** Shares the note as a BRF file, in the reading language and braille grade of the display. */
  private void shareBrf(String content, int lineCells, int pageLines) {
    Context context = getApplicationContext();
    String title = BrailleNotes.titleOf(content);
    executor.execute(
        () -> {
          Uri uri = null;
          try {
            awaitBrailleTables(context);
            Code code = BrailleUserPreferences.readCurrentActiveOutputCodeAndCorrect(context);
            BrailleTranslator translator =
                BrailleUserPreferences.readTranslatorFactory(context)
                    .create(
                        context, code.name(), BrailleUserPreferences.readContractedMode(context));
            List<byte[]> paragraphs = new ArrayList<>();
            for (String paragraph : content.split("\n", -1)) {
              TranslationResult result =
                  paragraph.isEmpty() ? null : translator.translate(paragraph, -1);
              paragraphs.add(result == null ? new byte[0] : result.cells().toByteArray());
            }
            String brf =
                BrailleNotes.brfOf(paragraphs, lineCells, pageLines);
            File directory = new File(context.getCacheDir(), "shared_notes");
            if (!directory.isDirectory() && !directory.mkdirs()) {
              throw new IOException("Can't make " + directory);
            }
            File file = new File(directory, fileNameOf(title) + ".brf");
            try (OutputStream out = new FileOutputStream(file)) {
              out.write(brf.getBytes(StandardCharsets.US_ASCII));
            }
            uri =
                FileProvider.getUriForFile(
                    context, context.getPackageName() + ".providers.FileProvider", file);
          } catch (IOException | RuntimeException e) {
            BrailleDisplayLog.w("BrailleNoteActivity", "can't make a BRF file", e);
          }
          Uri shared = uri;
          runOnUiThread(
              () -> {
                if (isFinishing() || isDestroyed()) {
                  return;
                }
                if (shared == null) {
                  Toast.makeText(this, R.string.braille_notes_save_failed, Toast.LENGTH_SHORT)
                      .show();
                  return;
                }
                Intent send =
                    new Intent(Intent.ACTION_SEND)
                        .setType("application/octet-stream")
                        .putExtra(Intent.EXTRA_STREAM, shared)
                        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                startActivity(Intent.createChooser(send, null));
              });
        });
  }

  /**
   * Waits up to 10 seconds for the braille tables, which are extracted when the app starts, so
   * that a note isn't translated before they are there.
   */
  private static void awaitBrailleTables(Context context) {
    LiblouisLoader loader = LiblouisLoader.getInstance(context.getApplicationContext());
    loader.ensureDataFiles();
    long end = SystemClock.uptimeMillis() + 10_000;
    while (!loader.isExtracted() && SystemClock.uptimeMillis() < end) {
      SystemClock.sleep(100);
    }
  }

  /** A file name from the title of a note: letters, digits, spaces and hyphens. */
  private static String fileNameOf(@Nullable String title) {
    String name = title == null ? "" : title.replaceAll("[^\\p{L}\\p{N} -]", "").trim();
    if (name.length() > 40) {
      name = name.substring(0, 40).trim();
    }
    return name.isEmpty() ? "note" : name;
  }
}
