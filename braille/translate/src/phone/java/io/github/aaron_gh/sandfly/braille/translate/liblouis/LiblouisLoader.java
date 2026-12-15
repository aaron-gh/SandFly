/*
 * Copyright (C) 2025 Google Inc.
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
package io.github.aaron_gh.sandfly.braille.translate.liblouis;

import static io.github.aaron_gh.sandfly.utils.BuildVersionUtils.isRobolectric;

import android.content.Context;
import androidx.annotation.VisibleForTesting;
import androidx.core.content.ContextCompat;
import io.github.aaron_gh.sandfly.braille.translate.R;
import io.github.aaron_gh.sandfly.braille.translate.TableLoader;
import io.github.aaron_gh.sandfly.utils.BuildVersionUtils;
import java.io.File;
import java.lang.ref.WeakReference;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/** A singleton class that loads LibLouis tables to device storage. */
public class LiblouisLoader implements TableLoader {
  @SuppressWarnings("NonFinalStaticField")
  private static LiblouisLoader instance;

  private volatile FileState dataFileState = FileState.FILES_NOT_EXTRACTED;
  private final WeakReference<Context> context;
  private final ExecutorService ioExecutor;
  private final File tablesDir;

  private LiblouisLoader(Context context) {
    this.context = new WeakReference<>(context);
    this.ioExecutor = Executors.newSingleThreadExecutor();
    tablesDir = tablesDir(context);
    if (!usesExternalTables(context)) {
      ensureDataFiles();
    }
    LouisTranslation.setTablesDir(tablesDir.getPath());
  }

  /**
   * The directory that liblouis reads the bundled tables from, under liblouis/tables. Tables are
   * extracted to device storage so they can be read before the device is unlocked after a reboot.
   */
  static File tablesDir(Context context) {
    if (usesExternalTables(context)) {
      return deviceStorage(context).getExternalFilesDir(/* type= */ null);
    }
    return deviceStorage(context).getDir("translator", Context.MODE_PRIVATE);
  }

  /** Whether tables put in the app's external files directory replace the bundled tables. */
  private static boolean usesExternalTables(Context context) {
    File customTablesDir = deviceStorage(context).getExternalFilesDir(/* type= */ null);
    File customTablesSubDir = new File(customTablesDir, "/liblouis/tables");
    File[] files = customTablesSubDir.listFiles();
    // For external developer to use custom tables.
    return files != null && files.length != 0;
  }

  private static Context deviceStorage(Context context) {
    if (BuildVersionUtils.isAtLeastN()) {
      Context storage = ContextCompat.createDeviceProtectedStorageContext(context);
      if (storage != null) {
        return storage;
      }
    }
    return context;
  }

  public static synchronized LiblouisLoader getInstance(Context context) {
    if (instance == null) {
      instance = new LiblouisLoader(context);
    }
    return instance;
  }

  @Override
  public void ensureDataFiles() {
    if (dataFileState != FileState.FILES_NOT_EXTRACTED) {
      return;
    }
    if (isRobolectric()) {
      extractFiles();
    } else {
      ioExecutor.execute(this::extractFiles);
    }
  }

  @Override
  public boolean isExtracted() {
    return dataFileState == FileState.FILES_EXTRACTED;
  }

  /**
   * Waits up to [timeoutMs] for the bundled tables to be extracted, and says whether they can be
   * read. Not on the main thread.
   */
  boolean awaitExtracted(long timeoutMs) {
    if (dataFileState == FileState.FILES_NOT_EXTRACTED) {
      try {
        // The executor runs one task at a time, in order, so this ends after the extraction.
        ioExecutor.submit(() -> {}).get(timeoutMs, TimeUnit.MILLISECONDS);
      } catch (ExecutionException | TimeoutException e) {
        return false;
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
        return false;
      }
    }
    // Tables in the external files directory aren't extracted.
    return dataFileState != FileState.FILES_ERROR;
  }

  private void extractFiles() {
    boolean loaded =
        TranslateUtils.extractTables(
            context.get().getResources(), R.raw.translationtables, tablesDir);
    if (loaded) {
      dataFileState = FileState.FILES_EXTRACTED;
    } else {
      dataFileState = FileState.FILES_ERROR;
    }
  }

  @VisibleForTesting
  void reset() {
    instance = null;
  }
}
