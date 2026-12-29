# Braille display simulator

`baum_sim.py` is a Baum braille display (VarioConnect 40 by default) for testing SandFly's braille display support on an Android emulator, through USB, without a display.

The emulator's QEMU has a `usb-braille` device: a Baum display on an FTDI USB serial chip (0403:FE72). Its data goes to a QEMU character device, and with a socket character device the script on the Mac is the display. BRLTTY's Baum driver in SandFly talks to it as to a real display: identity, cell count, cells, and keys.

## Set up the AVD once

Any Google APIs image (not Google Play) works; Android 16 was used.

1. Create the AVD, for example `sandfly-braille-usb`.
2. Start it once with `-writable-system`, then:
   ```sh
   adb root
   adb disable-verity
   adb reboot
   adb root
   adb remount
   ```
3. Emulator images don't declare USB host support, so Android doesn't list USB devices. Add the feature and reboot:
   ```sh
   printf '<?xml version="1.0" encoding="utf-8"?>\n<permissions>\n    <feature name="android.hardware.usb.host" />\n</permissions>\n' > usb-host.xml
   adb push usb-host.xml /system/etc/permissions/android.hardware.usb.host.xml
   adb reboot
   ```
   `adb shell pm list features | grep usb.host` then lists it.

## Run

```sh
python3 baum_sim.py --display 127.0.0.1:35555 --control 127.0.0.1:35556 --cells-file /tmp/cells.txt

emulator -avd sandfly-braille-usb -port 5580 -no-window -no-audio -no-snapshot -writable-system \
  -qemu -monitor tcp:127.0.0.1:35557,server=on,wait=off \
  -device qemu-xhci,id=xhci \
  -chardev socket,id=brl,host=127.0.0.1,port=35555,server=on,wait=off
```

SandFly connects a USB display when it is plugged in, so plug it in once SandFly runs, through the QEMU monitor:

```sh
(echo "device_add usb-braille,chardev=brl,id=brl0"; sleep 1) | nc 127.0.0.1 35557
```

`device_del brl0` unplugs it. Android asks to allow SandFly to use the device each time; with the dialog in front, `adb shell input keyevent KEYCODE_TAB` twice and `KEYCODE_ENTER` choose OK. With **Braille display** > **Use braille display** on, SandFly connects and BRLTTY's log shows "Baum Device Identity: VarioConnect 40".

## Press keys

Send one command per line to the control port; each gets a line back:

```sh
printf 'chord 4 space\nquit\n' | nc 127.0.0.1 35556
```

| Command | Keys |
| --- | --- |
| `chord 1 2 5 space` | Dots 1, 2, 5 and Space (B9) together |
| `dots 7` | Dot 7 alone |
| `key display5` | Display key 5; `keys display2 display5` presses two |
| `route 7` | Routing key 7, counted from 0 |
| `hold dots 7 800` | Holds dot 7 for 800 ms; `hold` works with any command |
| `cells` | Answers the cells shown, as Unicode braille |

Entry keys are `dot1` to `dot8` (or `1` to `8`), `space` (B9), `b10`, `b11`, `b12` and `f1` to `f4`. `--identity "SuperVario 40"` makes a display with display and routing keys only.

For SandFly's log, set its log level to verbose and `adb shell setprop log.tag.BrlttyEncoder VERBOSE`: each key press and release is logged with its name, and `BdController` logs the event each combination gives.
