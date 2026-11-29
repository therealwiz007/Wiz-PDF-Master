#!/usr/bin/env python3
"""Frames the REAL emulator captures in store-assets/raw/<n>-*.png into 1080x1920 store screenshots
(store-assets/screenshots/1.png..8.png). HTML only draws the frame and headline; the app UI is the raw capture.
usage: tools/make_screens.py [en|hi|...]   (captions per locale in CAPTIONS)"""
import glob, os, subprocess, sys
ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), ".."))
CH = "/Applications/Google Chrome.app/Contents/MacOS/Google Chrome"
CAPTIONS = {
 "en": ["Scan to PDF. No watermark.", "Sign & fill any form", "Copy text from any scan", "Every PDF tool you need", "Merge, compress, organise", "Read, search, listen", "Folders keep it tidy", "Works in 12 languages"],
 "hi": ["PDF में स्कैन। वॉटरमार्क नहीं।", "कोई भी फ़ॉर्म भरें और साइन करें", "स्कैन से टेक्स्ट कॉपी करें", "हर PDF टूल एक जगह", "मर्ज, कंप्रेस, व्यवस्थित", "पढ़ें, खोजें, सुनें", "फ़ोल्डर से सब व्यवस्थित", "12 भाषाओं में"],
}
MASCOT = {1: "paige.svg", 7: "paige.svg"}   # handoff 22: Paige only on #1 and #7
def main():
    loc = sys.argv[1] if len(sys.argv) > 1 else "en"
    out = os.path.join(ROOT, "store-assets", "screenshots" if loc == "en" else f"screenshots-{loc}")
    os.makedirs(out, exist_ok=True)
    raws = {int(os.path.basename(p).split("-")[0]): p for p in glob.glob(os.path.join(ROOT, "store-assets/raw/*.png")) if os.path.basename(p)[0].isdigit()}
    for n, cap in enumerate(CAPTIONS[loc], 1):
        if n not in raws: print("missing raw", n); continue
        m = f'<img class="m" src="file://{ROOT}/store-assets/mascot/{MASCOT[n]}">' if n in MASCOT else ""
        html = f'''<!doctype html><html><head><meta charset="utf-8"><style>
@font-face{{font-family:Outfit;src:url("file://{ROOT}/app/src/main/res/font/outfit.ttf");font-weight:100 900}}
html,body{{margin:0;width:1080px;height:1920px;overflow:hidden;background:#FBFAF8;font-family:Outfit,'Noto Sans','Noto Sans Devanagari',sans-serif;position:relative}}
.beam{{position:absolute;left:-200px;top:300px;width:1500px;height:18px;background:linear-gradient(90deg,#FF6A95,#D61F56);transform:rotate(-8deg);border-radius:9px;box-shadow:0 0 36px 8px rgba(255,106,149,.35)}}
h1{{position:absolute;left:70px;right:70px;top:96px;margin:0;font-size:84px;line-height:1.08;font-weight:700;color:#14111A;letter-spacing:-1px}}
.dev{{position:absolute;left:100px;top:420px;width:880px;height:1700px;border-radius:64px 64px 0 0;overflow:hidden;box-shadow:0 30px 70px rgba(20,17,26,.28);border:10px solid #14111A;border-bottom:none;background:#fff}}
.dev img{{width:880px;display:block}}
.m{{position:absolute;right:46px;top:228px;width:200px;z-index:3}}
</style></head><body><div class="beam"></div><h1>{cap}</h1><div class="dev"><img src="file://{raws[n]}"></div>{m}</body></html>'''
        h = os.path.join(out, f"_{n}.html"); open(h, "w", encoding="utf-8").write(html)
        subprocess.run([CH, "--headless", "--disable-gpu", "--hide-scrollbars", "--force-device-scale-factor=1", f"--screenshot={os.path.join(out, f'{n}.png')}", "--window-size=1080,1920", "file://" + h], capture_output=True)
        os.remove(h); print("framed", n, cap)
main()
