# Creates a USB HID braille display gadget on the dummy controller. Run as root in the guest:
#   sh hid_gadget.sh [rows]
# with the descriptor of that many rows (make_hid_descriptor.py) in /data/local/tmp/report_desc.bin.
set -e
ROWS=${1:-1}
G=/config/usb_gadget/braille
if [ -e $G/UDC ] && [ -n "$(cat $G/UDC)" ]; then echo "" > $G/UDC; fi
mkdir -p $G && cd $G
echo 0x1209 > idVendor
echo 0x7a00 > idProduct
echo 0x0200 > bcdUSB
mkdir -p strings/0x409
echo "SandFly" > strings/0x409/manufacturer
echo "Virtual HID Braille ${ROWS}x40" > strings/0x409/product
echo "SF0001" > strings/0x409/serialnumber
mkdir -p configs/c.1/strings/0x409
echo "HID braille" > configs/c.1/strings/0x409/configuration
# The report length and descriptor can't change while the function is in the configuration.
F=hid.braille$ROWS
for link in configs/c.1/hid.*; do
  if [ -L "$link" ] && [ "$link" != "configs/c.1/$F" ]; then rm "$link"; fi
done
# Removing the other functions frees /dev/hidg0 for this one.
for function in functions/hid.*; do
  if [ -d "$function" ] && [ "$function" != "functions/$F" ]; then rmdir "$function"; fi
done
mkdir -p functions/$F
if [ ! -e configs/c.1/$F ]; then
  echo 0 > functions/$F/protocol
  echo 0 > functions/$F/subclass
  echo $((1 + 40 * ROWS)) > functions/$F/report_length
  cat /data/local/tmp/report_desc.bin > functions/$F/report_desc
  ln -s functions/$F configs/c.1/
fi
echo dummy_udc.0 > UDC
ls -l /dev/hidg*
