#!/usr/bin/env python3
"""QA helper: tap the first on-screen element whose text or content-description contains the argument.
usage: adbtap.py "Tools" [index]   (needs the emulator; uses uiautomator dump)"""
import re, subprocess, sys, xml.etree.ElementTree as ET
ADB = ["/Users/aashish/Library/Android/sdk/platform-tools/adb"]
def run(*a): return subprocess.run(ADB + list(a), capture_output=True, text=True).stdout
def main():
    want = sys.argv[1].lower(); idx = int(sys.argv[2]) if len(sys.argv) > 2 else 0
    run("shell", "uiautomator", "dump", "/sdcard/ui.xml")
    root = ET.fromstring(run("exec-out", "cat", "/sdcard/ui.xml"))
    hits = []
    for n in root.iter("node"):
        t = (n.get("text") or "") + "|" + (n.get("content-desc") or "")
        if want in t.lower():
            m = re.match(r"\[(\d+),(\d+)\]\[(\d+),(\d+)\]", n.get("bounds"))
            x1, y1, x2, y2 = map(int, m.groups()); hits.append(((x1 + x2) // 2, (y1 + y2) // 2, t))
    if len(hits) <= idx: print("NOT FOUND", sys.argv[1]); sys.exit(1)
    x, y, t = hits[idx]; run("shell", "input", "tap", str(x), str(y)); print("tap", x, y, t)
main()
