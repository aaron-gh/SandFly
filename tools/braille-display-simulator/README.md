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

## USB HID braille display

`hid_sim.py` is a display that uses the HID braille standard: 40 cells, dots 1 to 8, Space, pan left and right, and 40 routing keys. It is a USB HID gadget on the dummy USB controller of the emulator's kernel (Android 16 images have it), made with `hid_gadget.sh` and the report descriptor in `hid_report_desc.bin`. Android sees a USB device, 1209:7A00 "Virtual HID Braille 1x40", and SandFly connects to it through Android's braille HID support.

```sh
adb root
adb push hid_report_desc.bin /data/local/tmp/report_desc.bin
adb push hid_gadget.sh /data/local/tmp/
adb shell sh /data/local/tmp/hid_gadget.sh        # plugs the display in
python3 hid_sim.py --serial emulator-5580 --control 127.0.0.1:35558
```

A display with several rows of 40 cells, each a braille row collection of the output report, with a routing key for each cell:

```
python3 make_hid_descriptor.py --rows 4 hid_report_desc_4rows.bin
adb push hid_report_desc_4rows.bin /data/local/tmp/report_desc.bin
adb shell sh /data/local/tmp/hid_gadget.sh 4
python3 hid_sim.py --serial emulator-5580 --control 127.0.0.1:35558 --rows 4
```

`cells` then gives the rows separated by `/`, and `route` numbers the routing keys across the rows: 40 is the first cell of the second row. Don't remove the `braille` gadget to change the rows: the kernel keeps a device of a removed gadget, and a new gadget can't be made until the emulator restarts. `hid_gadget.sh` changes the function inside the gadget instead.

`echo "" > /config/usb_gadget/braille/UDC` unplugs it, and `echo dummy_udc.0 > /config/usb_gadget/braille/UDC` plugs it in again. Stop `hid_sim.py` before unplugging: `/dev/hidg0` held open across an unplug can't be opened again until the next plug. Without `hid_sim.py` reading `/dev/hidg0`, Android's first write of cells times out and the connection ends.

The control port takes the commands of `baum_sim.py`; the keys are `1` to `8`, `space`, `panleft` and `panright`.
