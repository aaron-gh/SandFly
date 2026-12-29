/*
 * Copyright 2026 Backtalk contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package io.github.aaron_gh.sandfly.braille.brailledisplay.platform.external;

import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.content.SharedPreferences;
import android.content.SharedPreferences.OnSharedPreferenceChangeListener;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.RemoteException;
import android.os.SystemClock;
import android.os.UserManager;
import android.view.accessibility.AccessibilityEvent;
import androidx.core.content.ContextCompat;
import io.github.aaron_gh.sandfly.braille.brailledisplay.BrailleDisplayLog;
import io.github.aaron_gh.sandfly.braille.brailledisplay.platform.Controller;
import io.github.aaron_gh.sandfly.braille.brailledisplay.platform.DisplayerInterface;
import io.github.aaron_gh.sandfly.braille.brailledisplay.platform.external.ExternalDisplayApps.State;
import io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent;
import io.github.aaron_gh.sandfly.braille.common.BrailleUserPreferences;
import io.github.aaron_gh.sandfly.utils.DeprecatedApiNames;
import io.github.aaron_gh.sandfly.braille.IBrailleDisplay;
import io.github.aaron_gh.sandfly.braille.IBrailleDisplayHost;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Objects;

/**
 * Braille displays that other apps provide. SandFly binds the display service of each app that the
 * user has allowed in SandFly, and asks about apps it hasn't been told about. One display at a time
 * drives the braille controller. A display connected through BRLTTY comes first: while one is, the
 * others wait, and one that is in use steps aside when it connects. See
 * docs/braille-display-api.md.
 */
public final class ExternalBrailleDisplays {
  private static final String TAG = "ExternalBrailleDisplays";

  /** A display app sends this to SandFly to have it look for displays again. */
  public static final String ACTION_BRAILLE_DISPLAYS_CHANGED =
      "io.github.aaron_gh.sandfly.action.BRAILLE_DISPLAYS_CHANGED";

  /** The deprecated name of {@link #ACTION_BRAILLE_DISPLAYS_CHANGED}; see DeprecatedApiNames. */
  public static final String LEGACY_ACTION_BRAILLE_DISPLAYS_CHANGED =
      "fyi.quin.backtalk.action.BRAILLE_DISPLAYS_CHANGED";

  private static final long UNLOCK_CHECK_MS = 1000;
  /** More than any braille display has, with every line of a multi-line one. */
  private static final int MAX_CELLS = 1000;

  private final Context context;
  private final Controller controller;
  private final Handler mainHandler = new Handler(Looper.getMainLooper());
  private final Map<ComponentName, Connection> connections = new HashMap<>();
  private Connection active;
  private boolean started;
  // A display connected through BRLTTY is in use, so no display from an app can be.
  private boolean brlttyStarted;
  // The display in use, from BRLTTY or an app, with the displays from apps that mirror it.
  private MirroringDisplayer inUse;
  private final SharedPreferences braillePrefs;
  private final OnSharedPreferenceChangeListener mirrorChanged =
      (prefs, key) -> onBraillePreferenceChanged(key);
  private final SharedPreferences approvals;
  // Whatever the user allows or stops allowing takes effect at once.
  private final OnSharedPreferenceChangeListener approvalsChanged =
      (prefs, key) -> {
        if (ExternalDisplayApps.PREF_ALLOWED.equals(key)
            || ExternalDisplayApps.PREF_DENIED.equals(key)) {
          refresh();
        }
      };
  // Looks again as soon as the user is unlocked; see refresh().
  private final Runnable refreshWhenUnlocked = this::refresh;

  private final BroadcastReceiver displaysChanged =
      new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
          if (LEGACY_ACTION_BRAILLE_DISPLAYS_CHANGED.equals(intent.getAction())) {
            DeprecatedApiNames.warn(
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE
                    ? getSentFromPackage()
                    : null,
                LEGACY_ACTION_BRAILLE_DISPLAYS_CHANGED,
                ACTION_BRAILLE_DISPLAYS_CHANGED);
          }
          String packageName =
              intent.getData() == null ? null : intent.getData().getSchemeSpecificPart();
          // Apps change all the time, so look again only when one that can be a display changed.
          if (packageName == null || isDisplayPackage(packageName)) {
            refresh();
          }
        }
      };

  public ExternalBrailleDisplays(Context context, Controller controller) {
    this.context = context;
    this.controller = controller;
    this.approvals = ExternalDisplayApps.prefs(context);
    this.braillePrefs =
        BrailleUserPreferences.getSharedPreferences(
            context, BrailleUserPreferences.BRAILLE_SHARED_PREFS_FILENAME);
  }

  /**
   * The controller that BRLTTY's displays are to drive in place of the braille controller itself, so
   * that the two kinds of display take turns: a display from an app steps aside while a BRLTTY one is
   * in use, and isn't stopped by BRLTTY when it isn't.
   */
  public Controller brlttyController() {
    return new Controller() {
      @Override
      public void onStart(DisplayerInterface displayer) {
        brlttyStarted = true;
        if (active != null) {
          active.waiting = true;
          stopActive();
        }
        inUse = new MirroringDisplayer(displayer);
        controller.onStart(inUse);
        updateMirrors();
      }

      @Override
      public void onStop() {
        if (brlttyStarted) {
          brlttyStarted = false;
          clearMirrors();
          inUse = null;
          controller.onStop();
          activateWaiting();
        } else if (active == null) {
          // Nothing is in use, so this changes nothing a display from an app uses.
          controller.onStop();
        }
      }

      @Override
      public void onDestroy() {
        controller.onDestroy();
      }

      @Override
      public void onAccessibilityEvent(AccessibilityEvent accessibilityEvent) {
        controller.onAccessibilityEvent(accessibilityEvent);
      }

      @Override
      public void onBrailleInputEvent(BrailleInputEvent brailleInputEvent) {
        controller.onBrailleInputEvent(brailleInputEvent);
      }

      @Override
      public void onReadingControlSettingsChanged(CharSequence readingControlDescription) {
        controller.onReadingControlSettingsChanged(readingControlDescription);
      }

      @Override
      public void onReadingControlValueChanged() {
        controller.onReadingControlValueChanged();
      }
    };
  }

  /** Binds the displays of the apps that the user has allowed. */
  public void start() {
    if (started) {
      return;
    }
    started = true;
    IntentFilter packages = new IntentFilter();
    packages.addAction(Intent.ACTION_PACKAGE_ADDED);
    packages.addAction(Intent.ACTION_PACKAGE_CHANGED);
    packages.addAction(Intent.ACTION_PACKAGE_REPLACED);
    packages.addAction(Intent.ACTION_PACKAGE_REMOVED);
    packages.addDataScheme("package");
    ContextCompat.registerReceiver(
        context, displaysChanged, packages, ContextCompat.RECEIVER_NOT_EXPORTED);
    // Apps that can't run until the user is unlocked aren't found before then; see refresh().
    ContextCompat.registerReceiver(
        context,
        displaysChanged,
        new IntentFilter(Intent.ACTION_USER_UNLOCKED),
        ContextCompat.RECEIVER_NOT_EXPORTED);
    approvals.registerOnSharedPreferenceChangeListener(approvalsChanged);
    braillePrefs.registerOnSharedPreferenceChangeListener(mirrorChanged);
    // Any app can send this: requiring the permission would drop it from a display app that
    // declares the permission but wasn't granted it; see ApiPermissions. It only makes SandFly look
    // again, and asks about each app once.
    IntentFilter changed = new IntentFilter(ACTION_BRAILLE_DISPLAYS_CHANGED);
    changed.addAction(LEGACY_ACTION_BRAILLE_DISPLAYS_CHANGED);
    ContextCompat.registerReceiver(
        context, displaysChanged, changed, ContextCompat.RECEIVER_EXPORTED);
    refresh();
  }

  /** Unbinds every display. */
  public void stop() {
    if (!started) {
      return;
    }
    started = false;
    mainHandler.removeCallbacks(refreshWhenUnlocked);
    context.unregisterReceiver(displaysChanged);
    approvals.unregisterOnSharedPreferenceChangeListener(approvalsChanged);
    braillePrefs.unregisterOnSharedPreferenceChangeListener(mirrorChanged);
    for (Connection connection : connections.values()) {
      connection.unbind();
    }
    connections.clear();
    stopActive();
  }

  /**
   * Passes an event on to the controller, so that a display with cells shows what changed. A
   * display connected through BRLTTY gets events already, and while one is, none from an app is in
   * use.
   */
  public void onAccessibilityEvent(AccessibilityEvent event) {
    if (active != null && active.cellCount > 0) {
      controller.onAccessibilityEvent(event);
    }
  }

  /**
   * Binds newly allowed displays, unbinds those that are no longer allowed or installed, and asks
   * about apps the user hasn't answered for.
   */
  private void refresh() {
    if (!started) {
      return;
    }
    mainHandler.removeCallbacks(refreshWhenUnlocked);
    if (!context.getSystemService(UserManager.class).isUserUnlocked()) {
      // After a reboot, SandFly starts before the user is unlocked, and a display app that can't
      // run until then isn't found. The broadcast that says the user is unlocked can come many
      // seconds later, behind the rest of the boot, so if such a display is waiting, check every
      // second.
      if (hasAllowedDisplays(
          PackageManager.MATCH_DIRECT_BOOT_AWARE | PackageManager.MATCH_DIRECT_BOOT_UNAWARE)) {
        mainHandler.postDelayed(refreshWhenUnlocked, UNLOCK_CHECK_MS);
      }
    }
    Map<ComponentName, Boolean> allowed = allowedDisplays(0, /* ask= */ true);
    Iterator<Map.Entry<ComponentName, Connection>> it = connections.entrySet().iterator();
    while (it.hasNext()) {
      Map.Entry<ComponentName, Connection> entry = it.next();
      // A display app updated from the deprecated interface to SandFly's is bound again.
      if (!Objects.equals(allowed.get(entry.getKey()), entry.getValue().legacy)) {
        stopDisplay(entry.getValue());
        entry.getValue().unbind();
        it.remove();
      }
    }
    for (Map.Entry<ComponentName, Boolean> display : allowed.entrySet()) {
      ComponentName component = display.getKey();
      if (!connections.containsKey(component)) {
        Connection connection = new Connection(component, display.getValue());
        if (connection.bind()) {
          connections.put(component, connection);
        }
      }
    }
  }

  private boolean isDisplayPackage(String packageName) {
    for (ComponentName component : connections.keySet()) {
      if (component.getPackageName().equals(packageName)) {
        return true;
      }
    }
    return ExternalDisplayApps.declaresPermission(context, packageName);
  }

  private boolean hasAllowedDisplays(int flags) {
    return !allowedDisplays(flags, /* ask= */ false).isEmpty();
  }

  /**
   * The display services of the apps the user allowed, with whether each has only the deprecated
   * interface; {@code ask} asks about the others.
   */
  private Map<ComponentName, Boolean> allowedDisplays(int flags, boolean ask) {
    Map<ComponentName, Boolean> allowed = new HashMap<>();
    for (Map.Entry<String, ExternalDisplayApps.DisplayService> service :
        ExternalDisplayApps.displayServices(context, flags).entrySet()) {
      State state = ExternalDisplayApps.state(context, approvals, service.getKey());
      if (state == State.ALLOWED) {
        allowed.put(service.getValue().component, service.getValue().legacy);
      } else if (state == State.UNKNOWN && ask) {
        ExternalDisplayApproval.ask(context, service.getKey());
      }
    }
    return allowed;
  }

  private boolean isAllowed(String app) {
    return ExternalDisplayApps.declaresPermission(context, app)
        && ExternalDisplayApps.state(context, approvals, app) == State.ALLOWED;
  }

  private void startDisplay(Connection connection, String name, int cellCount) {
    connection.name = name;
    // From another app: no display has more cells, and each is drawn on the overlay.
    connection.cellCount = Math.max(0, Math.min(cellCount, MAX_CELLS));
    connection.waiting = true;
    removeMirror(connection);
    if (active == connection) {
      stopActive();
    }
    if (active == null) {
      activateWaiting();
    }
    updateMirrors();
  }

  private void stopDisplay(Connection connection) {
    connection.waiting = false;
    removeMirror(connection);
    if (active == connection) {
      stopActive();
      activateWaiting();
    }
  }

  /** Uses a display that has started and waits, unless one is in use, from BRLTTY or an app. */
  private void activateWaiting() {
    if (active != null || brlttyStarted || !started) {
      return;
    }
    for (Connection waiting : connections.values()) {
      if (waiting.waiting && waiting.display != null) {
        active = waiting;
        removeMirror(waiting);
        ExternalDisplayApproval.showInUse(context, waiting.component.getPackageName());
        inUse =
            new MirroringDisplayer(
                new ExternalDisplayer(waiting.name, waiting.cellCount, waiting.display));
        controller.onStart(inUse);
        updateMirrors();
        return;
      }
    }
  }

  private void stopActive() {
    if (active != null) {
      active = null;
      clearMirrors();
      inUse = null;
      ExternalDisplayApproval.hideInUse(context);
      controller.onStop();
    }
  }

  /**
   * With Mirror the display in use on, shows the cells of the display in use on each other display
   * from an app that has started; with it off, on none of them.
   */
  private void updateMirrors() {
    if (inUse == null) {
      return;
    }
    boolean on = BrailleUserPreferences.readMirrorDisplays(context);
    for (Connection connection : connections.values()) {
      boolean mirrors =
          on && connection != active && connection.waiting && connection.display != null;
      if (mirrors && connection.mirror == null) {
        connection.mirror =
            new ExternalDisplayer(connection.name, connection.cellCount, connection.display);
        inUse.addMirror(connection.mirror);
      } else if (!mirrors) {
        removeMirror(connection);
      }
    }
  }

  private void onBraillePreferenceChanged(String key) {
    if (BrailleUserPreferences.isMirrorDisplaysKey(context, key)) {
      updateMirrors();
    }
  }

  private void removeMirror(Connection connection) {
    if (connection.mirror != null) {
      if (inUse != null) {
        inUse.removeMirror(connection.mirror);
      }
      connection.mirror = null;
    }
  }

  private void clearMirrors() {
    for (Connection connection : connections.values()) {
      removeMirror(connection);
    }
  }

  private void input(Connection connection, BrailleInputEvent event) {
    if ((active == connection || connection.mirror != null) && event != null) {
      controller.onBrailleInputEvent(event);
    }
  }

  /**
   * Braille keys are reported as dots, as BRLTTY reports them; SandFly gives them their commands,
   * as on any display.
   */
  private BrailleInputEvent brailleKeysEvent(int dots, boolean space) {
    long time = SystemClock.uptimeMillis();
    if (dots == 0) {
      return space ? new BrailleInputEvent(BrailleInputEvent.CMD_BRAILLE_KEY, 0, time) : null;
    }
    return new BrailleInputEvent(
        BrailleInputEvent.CMD_BRAILLE_KEY,
        space ? dots | BrailleInputEvent.DOTS_WITH_SPACE : dots,
        time);
  }

  private static BrailleInputEvent commandEvent(String name, int argument) {
    Integer command = Commands.CODES.get(name);
    if (command == null) {
      BrailleDisplayLog.w(TAG, "unknown command " + name);
      return null;
    }
    return new BrailleInputEvent(command, argument, SystemClock.uptimeMillis());
  }

  /** The command codes of {@link BrailleInputEvent}, by name without the CMD_ prefix. */
  private static final class Commands {
    static final Map<String, Integer> CODES = new HashMap<>();

    static {
      for (Field field : BrailleInputEvent.class.getFields()) {
        int modifiers = field.getModifiers();
        if (field.getName().startsWith("CMD_")
            && field.getType() == int.class
            && Modifier.isStatic(modifiers)) {
          try {
            CODES.put(field.getName().substring(4), field.getInt(null));
          } catch (IllegalAccessException e) {
            // Public constants are always readable.
          }
        }
      }
      // The names from before SandFly renamed its TalkBack identifiers, which display apps send.
      CODES.put("OPEN_TALKBACK_MENU", BrailleInputEvent.CMD_OPEN_SANDFLY_MENU);
      CODES.put("TALKBACK_SETTINGS", BrailleInputEvent.CMD_SANDFLY_SETTINGS);
    }
  }

  /** The binding to one display app's service. */
  private final class Connection implements ServiceConnection {
    final ComponentName component;
    // The app's service has only the deprecated action and interface.
    final boolean legacy;
    ExternalDisplayer.Cells display;
    // While this display mirrors the display in use, its displayer.
    ExternalDisplayer mirror;
    String name;
    int cellCount;
    // Started by its app, whether or not it is the display in use.
    boolean waiting;
    private boolean bound;

    Connection(ComponentName component, boolean legacy) {
      this.component = component;
      this.legacy = legacy;
    }

    boolean bind() {
      if (legacy) {
        DeprecatedApiNames.warn(
            component.getPackageName(),
            ExternalDisplayApps.LEGACY_ACTION_BRAILLE_DISPLAY,
            ExternalDisplayApps.ACTION_BRAILLE_DISPLAY);
      }
      Intent intent =
          new Intent(
                  legacy
                      ? ExternalDisplayApps.LEGACY_ACTION_BRAILLE_DISPLAY
                      : ExternalDisplayApps.ACTION_BRAILLE_DISPLAY)
              .setComponent(component);
      bound = context.bindService(intent, this, Context.BIND_AUTO_CREATE);
      if (!bound) {
        BrailleDisplayLog.w(TAG, "couldn't bind " + component.flattenToShortString());
      }
      return bound;
    }

    void unbind() {
      removeMirror(this);
      if (bound) {
        bound = false;
        context.unbindService(this);
      }
      display = null;
    }

    /**
     * Whether this is still the app's binding. Android can still deliver calls it queued for one
     * that has been replaced, such as while the app is being updated.
     */
    private boolean isCurrent() {
      return connections.get(component) == this;
    }

    @Override
    public void onServiceConnected(ComponentName name, IBinder binder) {
      if (!isCurrent()) {
        unbind();
        return;
      }
      // The app may have stopped being allowed while Android started its service again for this
      // binding, so check again.
      if (!isAllowed(component.getPackageName())) {
        unbind();
        connections.remove(component);
        return;
      }
      try {
        if (legacy) {
          fyi.quin.backtalk.braille.IBrailleDisplay legacyDisplay =
              fyi.quin.backtalk.braille.IBrailleDisplay.Stub.asInterface(binder);
          display = legacyDisplay::showCells;
          legacyDisplay.onHostConnected(new LegacyHost(new Host(this)));
        } else {
          IBrailleDisplay current = IBrailleDisplay.Stub.asInterface(binder);
          display = current::showCells;
          current.onHostConnected(new Host(this));
        }
      } catch (RemoteException e) {
        BrailleDisplayLog.w(TAG, "couldn't connect " + name.flattenToShortString(), e);
      }
    }

    @Override
    public void onServiceDisconnected(ComponentName name) {
      if (!isCurrent()) {
        return;
      }
      // The app stopped; Android binds it again when it can.
      display = null;
      stopDisplay(this);
    }

    @Override
    public void onBindingDied(ComponentName name) {
      if (!isCurrent()) {
        unbind();
        return;
      }
      // The app was updated or force stopped, and this binding won't come back.
      stopDisplay(this);
      unbind();
      connections.remove(component);
      refresh();
    }
  }

  /** What a display app calls. Calls from a display that has since been unbound are ignored. */
  private final class Host extends IBrailleDisplayHost.Stub {
    private final Connection connection;

    Host(Connection connection) {
      this.connection = connection;
    }

    private void post(Runnable runnable) {
      mainHandler.post(
          () -> {
            if (connection.bound && connections.get(connection.component) == connection) {
              runnable.run();
            }
          });
    }

    @Override
    public void start(String name, int cellCount) {
      post(() -> startDisplay(connection, name == null ? "" : name, cellCount));
    }

    @Override
    public void stop() {
      post(() -> stopDisplay(connection));
    }

    @Override
    public void brailleKeys(int dots, boolean space) {
      post(() -> input(connection, brailleKeysEvent(dots & 0xFF, space)));
    }

    @Override
    public void command(String name, int argument) {
      post(() -> input(connection, commandEvent(name, argument)));
    }
  }

  /** The host for a display app built against the deprecated interface, which calls {@link Host}. */
  private static final class LegacyHost extends fyi.quin.backtalk.braille.IBrailleDisplayHost.Stub {
    private final Host host;

    LegacyHost(Host host) {
      this.host = host;
    }

    @Override
    public void start(String name, int cellCount) {
      host.start(name, cellCount);
    }

    @Override
    public void stop() {
      host.stop();
    }

    @Override
    public void brailleKeys(int dots, boolean space) {
      host.brailleKeys(dots, space);
    }

    @Override
    public void command(String name, int argument) {
      host.command(name, argument);
    }
  }
}
