#!/usr/bin/env python3
"""Writes the HID report descriptor of a braille display with ROWS rows of 40 cells.

    python3 make_hid_descriptor.py --rows 4 hid_report_desc_4rows.bin

Report 1 (input): dots 1 to 8, Space, pan left and right, then a routing key for each cell.
Report 2 (output): one braille row collection of 40 cells for each row; BRLTTY's HID driver
counts each as a row. With one row it is hid_report_desc.bin.
"""

import argparse

COLUMNS = 40


def descriptor(rows):
  cells = COLUMNS * rows
  d = bytearray()
  d += bytes([0x05, 0x41, 0x09, 0x01, 0xA1, 0x01])  # Braille page, Braille Display, application
  d += bytes([0x85, 0x01, 0x15, 0x00, 0x25, 0x01, 0x75, 0x01])  # report 1, 1-bit values
  for usage in [0x201, 0x202, 0x203, 0x204, 0x205, 0x206, 0x207, 0x208, 0x209, 0x21A, 0x21B]:
    d += bytes([0x0A, usage & 0xFF, usage >> 8])
  d += bytes([0x95, 0x0B, 0x81, 0x02, 0x95, 0x05, 0x81, 0x03])  # 11 keys, 5 bits padding
  d += bytes([0x09, 0xFA, 0xA1, 0x02, 0x0A, 0x00, 0x01, 0x15, 0x00, 0x25, 0x01, 0x75, 0x01])
  d += bytes([0x96, cells & 0xFF, cells >> 8]) if cells > 255 else bytes([0x95, cells])
  d += bytes([0x81, 0x02, 0xC0])  # routing keys, end of router set
  d += bytes([0x85, 0x02])  # report 2
  for _ in range(rows):
    d += bytes([0x09, 0x02, 0xA1, 0x02, 0x09, 0x03, 0x15, 0x00, 0x26, 0xFF, 0x00, 0x75, 0x08])
    d += bytes([0x95, COLUMNS, 0x91, 0x02, 0xC0])  # a row of 8-dot cells
  d += bytes([0xC0])
  return bytes(d)


def main():
  parser = argparse.ArgumentParser(description=__doc__.split("\n")[0])
  parser.add_argument("--rows", type=int, default=1)
  parser.add_argument("output")
  args = parser.parse_args()
  with open(args.output, "wb") as f:
    f.write(descriptor(args.rows))


if __name__ == "__main__":
  main()
