## NVDA Remote {#nvda-remote}

NVDA Remote connects SandFly to NVDA on a Windows computer through an NVDA Remote relay server, the same way as NVDA's Remote Access and the NVDA Remote add-on. NVDA on the computer can control the phone, or the phone can control the computer. The settings are in **NVDA Remote** in the main SandFly settings. Watches don't have NVDA Remote.

NVDA Remote works between this phone and NVDA. It doesn't connect two phones; for that, see [](#pro-remote).

### Connect to a computer {#nvda-remote-connect}

1. On the computer, connect NVDA's Remote Access or the NVDA Remote add-on to a relay server with a key. To control the phone from the computer, choose the mode that controls another computer. To control the computer from the phone, choose the mode that allows the computer to be controlled.
2. On the phone, go to **NVDA Remote**.
3. Set **Relay server** and **Port** to the server and port that NVDA uses.
4. Set **Channel key** to the key that NVDA uses.
5. Set **Mode** to **Computer controls this phone** or **This phone controls the computer**.
6. Choose **Connect**.

SandFly says "Connecting to NVDA Remote", then "Connected to NVDA Remote" when it is in the channel, and "Computer connected" when NVDA in the other mode is in the channel. When NVDA leaves the channel, SandFly says "Computer disconnected". Without a channel key, SandFly says "No channel key. Set one in NVDA Remote settings" and doesn't connect.

While NVDA Remote runs, a notification shows its state, with **Disconnect**. To end the session, choose **Disconnect** in the notification or in **NVDA Remote**.

A computer that runs its own server in NVDA works the same way: set **Relay server** to the address of the computer and **Port** to the port of its server.

When the relay server sends a message, SandFly speaks it after "Server message", once for each new message from that server, or each time the server marks the message to be shown every time.

The commands **Connect or disconnect NVDA Remote** and **Switch NVDA Remote input between phone and computer** are in the **SandFly** category in **Commands**. They have no gestures or keys by default. See [](#commands).

### NVDA Remote settings {#nvda-remote-settings}

- **Connect**: connects with the settings below. While NVDA Remote runs, it is **Disconnect**.
- **Relay server**: the host name or address of the relay server. The default is `nvdaremote.com`.
- **Port**: the port of the relay server. The default is 6837.
- **Channel key**: the key of the channel, the same as in NVDA. The key is kept on this phone only: exported settings, settings sync and settings profiles leave it out.
- **Mode**: **Computer controls this phone** or **This phone controls the computer**. The default is **Computer controls this phone**.
- **Connect when SandFly starts**: connects when SandFly starts, with a channel key set. Off by default.

Changes apply the next time NVDA Remote connects.

### Security {#nvda-remote-security}

SandFly connects to the relay server with TLS. When Android trusts the certificate of the server for its name, SandFly connects. Otherwise SandFly sends nothing and shows **Untrusted certificate** with the SHA-256 fingerprint of the certificate. **Trust and connect** keeps the fingerprint for that server and port and connects. Later connections to that server connect while its certificate has the same fingerprint; a different certificate shows the dialog again.

The relay server reads what it passes on: speech, keys and clipboard text reach it as plain text. Use a relay server that you trust.

When the connection drops, SandFly says "NVDA Remote connection lost. Reconnecting" and connects again: after up to 1 second at first, with longer waits up to 5 minutes, and at once when the phone changes networks. An error from the relay server ends the session, and SandFly says "NVDA Remote disconnected. Server error" with the error. An error that another client sends through the server doesn't end it.

### The computer controls this phone {#nvda-remote-controlled}

When NVDA sends its keys to the phone, each key works as a key of a keyboard on the phone. SandFly keyboard shortcuts work with the keymap chosen in **Keyboard shortcuts**. Keys that SandFly doesn't use go to the text field with input focus:

- On Android 13 and later, every key except Escape goes to the text field, so arrow keys, Backspace, Delete, Enter and shortcuts such as Ctrl+A work there.
- On Android 12 and earlier, only characters, Backspace, Delete and Enter work in the text field.
- Outside a text field, Enter activates the item with SandFly focus.

Keys that SandFly doesn't use go back and home as on a keyboard connected to the phone:

- Escape and Windows+Backspace go back.
- Alt+Escape and Windows+Enter go to the Home screen.
- On Android 13 and later, an app that takes keys without a text field, such as a terminal, gets Escape instead.

Characters are typed as on a US keyboard.

What SandFly speaks is sent to NVDA, which speaks it with its own voice. SandFly still speaks on the phone too. Clipboard text that NVDA sends replaces the clipboard of the phone, and SandFly says "Clipboard set from the computer".

Keys from NVDA run only some SandFly commands. A command counts as run from NVDA when a key from NVDA runs it, or when it runs within 2 seconds of a key from NVDA and nobody touched the phone or used its keyboards since, such as a menu item activated with Enter. NVDA can run:

- The commands in the categories **Navigation**, **Navigation setting**, **Object navigation**, **Screen review**, **Swipes on item**, **Activation**, **Scrolling**, **Navigate by text**, **Navigate by element**, **Tables**, **Web**, **Reading**, **Text editing**, **System actions**, **Media and volume** and **Notifications**, except the commands in them that change settings, add labels, translate, record audio, start voice commands, lock the screen, restart or power off the phone, or open the accessibility button, magnification or color inversion.
- **Pause or resume speech**.

Every other command is refused, and SandFly says "Not available from NVDA Remote": the commands that change SandFly settings, scripts, macros, custom menus, gesture, settings and voice profiles, Quick Settings tiles, app shortcuts and other commands that use Shizuku, descriptions, braille, developer commands, pausing and turning off SandFly, and the NVDA Remote commands. Scripts don't get keys from NVDA.

### This phone controls the computer {#nvda-remote-controls}

When the computer is in the channel, input goes to the computer. The keys of keyboards connected to the phone go to NVDA as the keys of a Windows keyboard, so NVDA keyboard commands work, with the NVDA key set on the computer. The keys of the phone itself, such as the volume keys, Back, Home and the power key, stay on the phone.

These commands, from gestures, keys or braille displays, send keys to the computer:

| Command | Keys |
| --- | --- |
| **Next item** | Down Arrow |
| **Previous item** | Up Arrow |
| **Next by navigation setting** | Right Arrow |
| **Previous by navigation setting** | Left Arrow |
| **Next container** | Tab |
| **Previous container** | Shift+Tab |
| **Activate** | Enter |
| **Touch and hold** | Applications |
| **Back** | Escape |
| **Home** | Windows |
| **Scroll forward** | Page Down |
| **Scroll back** | Page Up |
| **Focus on first item on screen** | Ctrl+Home |
| **Focus on last item on screen** | Ctrl+End |
| **Pause or resume speech** | Ctrl |

Other commands run on the phone, and so do commands that scripts and macros run.

What NVDA speaks, SandFly speaks. Where NVDA changes the language, SandFly speaks that part in that language, when the text-to-speech engine has a voice for it. Text that NVDA spells is spelled a character at a time. NVDA's beeps, such as those of progress bars, play on the phone.

**Switch NVDA Remote input between phone and computer** keeps keys and gestures on the phone, or sends them to the computer again, and SandFly says "Input to the phone" or "Input to the computer". Keys held down on the computer are released when input switches to the phone. The keyboard shortcut of an NVDA Remote command stays on the phone, and so does the SandFly key when one of those shortcuts uses it. In the other mode, the command says "Only available while this phone controls a computer".

### Limitations {#nvda-remote-limitations}

- NVDA Remote and SandFly Pro remote control don't run at once. During remote control, NVDA Remote doesn't connect and SandFly says "Not available while remote control runs". When remote control starts, NVDA Remote disconnects.
- Braille isn't sent: NVDA's braille display text doesn't reach the phone, and SandFly's doesn't reach NVDA.
- SandFly's sounds and vibrations aren't sent to NVDA. NVDA's sound files, such as the sound of browse mode, don't play on the phone.
- Touches on the screen of the phone aren't sent to the computer.
- Pausing speech on the computer stops speech on the phone.
- Ctrl+Alt+Delete from NVDA does nothing on the phone.
- The phone doesn't run a relay server itself.
