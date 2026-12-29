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
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.Menu;
import android.view.MenuItem;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import io.github.aaron_gh.sandfly.braille.brailledisplay.R;
import java.io.File;
import java.io.IOException;

/** Shows a braille note in a text field, and saves it when the screen closes. */
public class BrailleNoteActivity extends AppCompatActivity {
  private static final String EXTRA_NOTE = "note";
  private static final int MENU_SHARE = 1;
  private static final int MENU_DELETE = 2;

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
    setContentView(
        text,
        new ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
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
    if (item.getItemId() == MENU_DELETE) {
      new AlertDialog.Builder(this)
          .setMessage(R.string.braille_notes_delete_confirm)
          .setPositiveButton(
              R.string.braille_notes_delete,
              (dialog, which) -> {
                deleted = true;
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
}
