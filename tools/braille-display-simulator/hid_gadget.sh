# Creates a USB HID braille display gadget on the dummy controller. Run as root in the guest.
set -e
G=/config/usb_gadget/braille
if [ -e $G/UDC ] && [ -n "$(cat $G/UDC)" ]; then echo "" > $G/UDC; fi
mkdir -p $G && cd $G
echo 0x1209 > idVendor
echo 0x7a00 > idProduct
echo 0x0200 > bcdUSB
mkdir -p strings/0x409
echo "SandFly" > strings/0x409/manufacturer
echo "Virtual HID Braille 40" > strings/0x409/product
echo "SF0001" > strings/0x409/serialnumber
mkdir -p configs/c.1/strings/0x409
echo "HID braille" > configs/c.1/strings/0x409/configuration
mkdir -p functions/hid.braille
echo 0 > functions/hid.braille/protocol
echo 0 > functions/hid.braille/subclass
echo 41 > functions/hid.braille/report_length
cat /data/local/tmp/report_desc.bin > functions/hid.braille/report_desc
[ -e configs/c.1/hid.braille ] || ln -s functions/hid.braille configs/c.1/
echo dummy_udc.0 > UDC
ls -l /dev/hidg*
