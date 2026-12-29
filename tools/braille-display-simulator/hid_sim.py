#!/usr/bin/env python3
"""A USB HID braille display for testing SandFly on an emulator.

The display is a USB HID gadget on the dummy USB controller of the emulator's kernel, made by
hid_gadget.sh with the report descriptor in hid_report_desc.bin: 40 cells, dots 1 to 8, Space,
pan left and right, and 40 routing keys. Android sees it as a USB device of its own. This script
is the display's side: it reads the cells from /dev/hidg0 and writes key reports to it, through
adb, and takes key commands on a control port as baum_sim.py does:

    python3 hid_sim.py --serial emulator-5580 --control 127.0.0.1:35558

    chord 4 space     dots and Space together; names: 1 to 8, space
    key panright      panleft or panright
    route 7           routing key 7 (0-based)
    hold dots 7 800   any of them, held for 800 ms
    cells             the cells shown, as Unicode braille
"""

import argparse
import socket
import subprocess
import sys
import threading
import time

CELLS = 40
KEYS_REPORT = 1
CELLS_REPORT = 2

# Bits of the two key bytes of the input report.
KEY_BITS = {str(d): d - 1 for d in range(1, 9)}
KEY_BITS.update({"dot%d" % d: d - 1 for d in range(1, 9)})
KEY_BITS.update({"space": 8, "panleft": 9, "panright": 10})


class Display:
  def __init__(self, adb):
    self.adb = adb
    self.cells = bytearray(CELLS)
    self.writer = subprocess.Popen(adb + ["exec-in", "sh", "-c", "cat > /dev/hidg0"],
                                   stdin=subprocess.PIPE)
    self.lock = threading.Lock()

  def report(self, keys, routing):
    data = bytearray([KEYS_REPORT, keys & 0xFF, (keys >> 8) & 0xFF]) + routing
    with self.lock:
      self.writer.stdin.write(bytes(data))
      self.writer.stdin.flush()

  def press(self, keys=0, routing=(), hold_ms=60):
    bits = bytearray(CELLS // 8)
    for key in routing:
      bits[key // 8] |= 1 << (key % 8)
    self.report(keys, bits)
    time.sleep(hold_ms / 1000)
    self.report(0, bytearray(CELLS // 8))
    time.sleep(0.05)

  def read_cells(self):
    reader = subprocess.Popen(self.adb + ["exec-out", "cat /dev/hidg0"], stdout=subprocess.PIPE)
    buffer = bytearray()
    while True:
      chunk = reader.stdout.read1(4096)
      if not chunk:
        print("display: reading stopped", flush=True)
        return
      buffer += chunk
      while len(buffer) >= 1 + CELLS:
        if buffer[0] != CELLS_REPORT:
          del buffer[0]
          continue
        self.cells[:] = buffer[1:1 + CELLS]
        del buffer[:1 + CELLS]
        print("cells: " + "".join(chr(0x2800 + b) for b in self.cells), flush=True)

  def command(self, line):
    words = line.lower().split()
    if not words:
      return "ok"
    hold = 60
    if words[0] == "hold":
      hold = int(words[-1])
      words = words[1:-1]
    verb, args = words[0], words[1:]
    if verb in ("chord", "dots", "key", "keys"):
      keys = 0
      for name in args:
        if name not in KEY_BITS:
          return "error: unknown key " + name
        keys |= 1 << KEY_BITS[name]
      self.press(keys=keys, hold_ms=hold)
    elif verb == "route":
      self.press(routing=[int(a) for a in args], hold_ms=hold)
    elif verb == "cells":
      return "".join(chr(0x2800 + b) for b in self.cells)
    else:
      return "error: unknown command " + verb
    return "ok"


def control_server(display, host, port):
  server = socket.socket(socket.AF_INET, socket.SOCK_STREAM)
  server.setsockopt(socket.SOL_SOCKET, socket.SO_REUSEADDR, 1)
  server.bind((host, port))
  server.listen(1)
  while True:
    conn, _ = server.accept()
    with conn, conn.makefile("rw", encoding="utf-8") as stream:
      for line in stream:
        if line.strip() == "quit":
          break
        try:
          answer = display.command(line)
        except Exception as e:  # Reported to the client.
          answer = "error: %s" % e
        stream.write(answer + "\n")
        stream.flush()


def main():
  parser = argparse.ArgumentParser(description=__doc__.split("\n")[0])
  parser.add_argument("--adb", default="adb")
  parser.add_argument("--serial", default=None)
  parser.add_argument("--control", default="127.0.0.1:35558")
  args = parser.parse_args()
  adb = [args.adb] + (["-s", args.serial] if args.serial else [])
  display = Display(adb)
  host, port = args.control.rsplit(":", 1)
  threading.Thread(target=control_server, args=(display, host, int(port)), daemon=True).start()
  display.read_cells()


if __name__ == "__main__":
  sys.exit(main())
