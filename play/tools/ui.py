#!/usr/bin/env python3
"""Small adb + uiautomator helper for the screenshot run.

ui.py SERIAL tap TEXT [TIMEOUT]   tap the first node whose text or content-desc equals TEXT
ui.py SERIAL wait TEXT [TIMEOUT]  wait until such a node is on screen
ui.py SERIAL grep REGEX [TIMEOUT] print the first text on screen that matches REGEX
"""
import re
import subprocess
import sys
import time
import xml.etree.ElementTree as ET


def adb(serial, *args):
    return subprocess.run(["adb", "-s", serial, *args], capture_output=True, text=True, timeout=60).stdout


def nodes(serial):
    adb(serial, "shell", "uiautomator", "dump", "/sdcard/ui.xml")
    xml = adb(serial, "exec-out", "cat", "/sdcard/ui.xml")
    try:
        root = ET.fromstring(xml[xml.find("<"):])
    except ET.ParseError:
        return []
    return list(root.iter("node"))


def labels(n):
    return [n.get("text") or "", n.get("content-desc") or ""]


def center(n):
    x1, y1, x2, y2 = map(int, re.findall(r"\d+", n.get("bounds")))
    return (x1 + x2) // 2, (y1 + y2) // 2


def find(serial, pred, timeout):
    end = time.time() + timeout
    while True:
        for n in nodes(serial):
            if pred(n):
                return n
        if time.time() > end:
            return None
        time.sleep(1)


def main():
    serial, cmd, arg = sys.argv[1:4]
    timeout = float(sys.argv[4]) if len(sys.argv) > 4 else 20
    if cmd in ("tap", "wait"):
        n = find(serial, lambda n: arg in labels(n), timeout)
        if n is None:
            print(f"not found: {arg}", file=sys.stderr)
            sys.exit(1)
        if cmd == "tap":
            # Compose puts the label on a child; the tap lands on its centre, inside the clickable parent.
            x, y = center(n)
            adb(serial, "shell", "input", "tap", str(x), str(y))
    elif cmd == "grep":
        rx = re.compile(arg)
        n = find(serial, lambda n: any(rx.search(t) for t in labels(n)), timeout)
        if n is None:
            sys.exit(1)
        print(next(rx.search(t).group(0) for t in labels(n) if rx.search(t)))


if __name__ == "__main__":
    main()
