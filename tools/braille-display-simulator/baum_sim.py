#!/usr/bin/env python3
"""A Baum braille display for testing SandFly on an emulator.

QEMU's usb-braille device is a Baum SuperVario 40 on an FTDI USB serial chip (0403:FE72). Its data
goes to a QEMU character device; with a socket character device, this script is the display. It
answers as a VarioConnect 40, which has a braille keyboard, unless --identity names another model,
such as "SuperVario 40", which has only display and routing keys:

    emulator -avd AVD ... -qemu -device qemu-xhci \\
        -chardev socket,id=brl,host=127.0.0.1,port=35555,server=on,wait=off \\
        -device usb-braille,chardev=brl

    python3 baum_sim.py --display 127.0.0.1:35555 --control 127.0.0.1:35556

The display connects to QEMU, answers BRLTTY's identity and cell count requests, keeps the 40 cells
that SandFly writes and prints them as Unicode braille, and writes them to --cells-file.

Keys are pressed through the control port, one command per line, each answered with a line:

    chord 1 2 5 space   press dots 1, 2, 5 and Space (B9) together, then release them
    dots 7              press dot 7 alone
    key Display2        press display key 2 (Display1 to Display6), alone or with others:
    keys Display2 Display5
    route 7             press routing key 7 (0-based)
    hold route 7 800    hold routing key 7 for 800 ms
    hold dots 7 1200    hold dot 7 for 1200 ms
    cells               answer the cells shown, as Unicode braille
    quit                close the control connection

Entry key names: dot1..dot8 (or 1..8), space (B9), b10, b11, b12, f1..f4.
"""

import argparse
import socket
import sys
import threading
import time

ESC = 0x1B
CELLS = 40

REQ_DISPLAY_DATA = 0x01
REQ_VERSION = 0x05
REQ_GET_KEYS = 0x08
REQ_IDENTITY = 0x84
REQ_SERIAL = 0x8A

RSP_CELL_COUNT = 0x01
RSP_VERSION = 0x05
RSP_ROUTING_KEYS = 0x22
RSP_DISPLAY_KEYS = 0x24
RSP_ENTRY_KEYS = 0x33
RSP_IDENTITY = 0x84
RSP_SERIAL = 0x8A

# Entry keys: bit numbers in the two bytes of an EntryKeys packet.
ENTRY_BITS = {"space": 0, "b9": 0, "b10": 1, "b11": 2, "b12": 3,
              "f1": 4, "f2": 5, "f3": 6, "f4": 7}
for dot in range(1, 9):
  ENTRY_BITS["dot%d" % dot] = 7 + dot
  ENTRY_BITS[str(dot)] = 7 + dot


class Display:
  def __init__(self, cells_file, identity):
    self.identity = identity
    self.cells = bytearray(CELLS)
    self.cells_file = cells_file
    self.sock = None
    self.lock = threading.Lock()
    self.entry = 0
    self.display_keys = 0
    self.routing = bytearray((CELLS + 7) // 8)

  # Output to the emulator.

  def send(self, payload):
    data = bytearray([ESC])
    for b in payload:
      data.append(b)
      if b == ESC:
        data.append(ESC)
    with self.lock:
      if self.sock:
        self.sock.sendall(bytes(data))

  def send_keys(self):
    self.send([RSP_ENTRY_KEYS, self.entry & 0xFF, (self.entry >> 8) & 0xFF])
    self.send([RSP_DISPLAY_KEYS, self.display_keys])
    self.send([RSP_ROUTING_KEYS] + list(self.routing))

  # Input from the emulator.

  def handle(self, packet):
    if not packet:
      return
    code, data = packet[0], packet[1:]
    if code == REQ_SERIAL:
      self.send([RSP_SERIAL] + list(b"SANDFLY1"))
    elif code == REQ_IDENTITY:
      self.send([RSP_IDENTITY] + list(self.identity.encode("ascii")[:16].ljust(16)))
    elif code == REQ_VERSION:
      self.send([RSP_VERSION, 1])
    elif code == REQ_GET_KEYS:
      self.send_keys()
    elif code == REQ_DISPLAY_DATA:
      if len(data) < CELLS:
        self.send([RSP_CELL_COUNT, CELLS])
      else:
        self.cells[:] = data[:CELLS]
        self.show()

  def show(self):
    text = "".join(chr(0x2800 + b) for b in self.cells)
    print("cells: " + text, flush=True)
    if self.cells_file:
      with open(self.cells_file, "w", encoding="utf-8") as f:
        f.write(text + "\n")

  def read_loop(self):
    packet = None
    escaped = False
    while True:
      data = self.sock.recv(4096)
      if not data:
        print("display: emulator closed the connection", flush=True)
        return
      for b in data:
        if escaped:
          escaped = False
          if b == ESC:
            if packet is not None:
              packet.append(ESC)
            continue
          # A new packet starts; the last one ended.
          if packet is not None:
            self.handle(bytes(packet))
          packet = bytearray([b])
          continue
        if b == ESC:
          escaped = True
        elif packet is not None:
          packet.append(b)
      # A DisplayData packet ends at the next ESC; handle what is complete enough now.
      if packet and packet[0] != REQ_DISPLAY_DATA:
        self.handle(bytes(packet))
        packet = None
      elif packet and packet[0] == REQ_DISPLAY_DATA and len(packet) >= 1 + CELLS:
        self.handle(bytes(packet))
        packet = None
      elif packet and packet[0] == REQ_DISPLAY_DATA and len(packet) == 2:
        # The cell count request: DisplayData with one byte.
        self.handle(bytes(packet))
        packet = None

  # Key presses from the control port.

  def press(self, entry=0, display=0, routing=(), hold_ms=60):
    self.entry |= entry
    self.display_keys |= display
    for key in routing:
      self.routing[key // 8] |= 1 << (key % 8)
    self.send_keys()
    time.sleep(hold_ms / 1000)
    self.entry = 0
    self.display_keys = 0
    self.routing = bytearray(len(self.routing))
    self.send_keys()

  def command(self, line):
    words = line.lower().split()
    if not words:
      return "ok"
    hold = 60
    if words[0] == "hold":
      hold = int(words[-1])
      words = words[1:-1]
    verb, args = words[0], words[1:]
    if verb in ("chord", "dots"):
      entry = 0
      for name in args:
        if name not in ENTRY_BITS:
          return "error: unknown key " + name
        entry |= 1 << ENTRY_BITS[name]
      self.press(entry=entry, hold_ms=hold)
    elif verb in ("key", "keys"):
      display = 0
      for name in args:
        if not name.startswith("display") or not name[7:].isdigit():
          return "error: unknown key " + name
        display |= 1 << (int(name[7:]) - 1)
      self.press(display=display, hold_ms=hold)
    elif verb == "route":
      self.press(routing=[int(a) for a in args], hold_ms=hold)
    elif verb == "cells":
      return "".join(chr(0x2800 + b) for b in self.cells)
    else:
      return "error: unknown command " + verb
    return "ok"


def parse_address(text):
  host, port = text.rsplit(":", 1)
  return host, int(port)


def control_server(display, address):
  server = socket.socket(socket.AF_INET, socket.SOCK_STREAM)
  server.setsockopt(socket.SOL_SOCKET, socket.SO_REUSEADDR, 1)
  server.bind(address)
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
  parser.add_argument("--display", default="127.0.0.1:35555",
                      help="QEMU's socket character device")
  parser.add_argument("--control", default="127.0.0.1:35556",
                      help="address for key commands")
  parser.add_argument("--cells-file", default=None)
  parser.add_argument("--identity", default="VarioConnect 40",
                      help="the model BRLTTY's Baum driver identifies")
  args = parser.parse_args()

  display = Display(args.cells_file, args.identity)
  threading.Thread(target=control_server, args=(display, parse_address(args.control)),
                   daemon=True).start()
  while True:
    try:
      sock = socket.create_connection(parse_address(args.display))
    except OSError:
      time.sleep(1)
      continue
    print("display: connected", flush=True)
    display.sock = sock
    try:
      display.read_loop()
    except OSError as e:
      print("display: %s" % e, flush=True)
    display.sock = None
    time.sleep(1)


if __name__ == "__main__":
  sys.exit(main())
