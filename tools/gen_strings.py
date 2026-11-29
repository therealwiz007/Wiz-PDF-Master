#!/usr/bin/env python3
"""Generate res/values*/strings_ui.xml from tools/i18n/<lang>.json (en.json is the source of truth).
Missing translations are simply omitted: Android falls back to English. Run from the repo root."""
import json, os, re, sys
RES = "app/src/main/res"
DIRS = {"en": "values", "hi": "values-hi", "es": "values-es", "pt-BR": "values-pt-rBR", "in": "values-in",
        "ar": "values-ar", "ru": "values-ru", "tr": "values-tr", "vi": "values-vi", "fr": "values-fr",
        "de": "values-de", "bn": "values-bn"}

def esc(s):
    s = s.replace("&", "&amp;").replace("<", "&lt;").replace("'", "\\'").replace('"', '\\"')
    s = s.replace("\n", "\\n")
    if s.startswith("@") or s.startswith("?"): s = "\\" + s
    return s

def main():
    en = json.load(open("tools/i18n/en.json"))
    for lang, d in DIRS.items():
        p = f"tools/i18n/{lang}.json"
        if not os.path.exists(p): continue
        tr = json.load(open(p))
        out = ['<?xml version="1.0" encoding="utf-8"?>', "<resources>"]
        for k, v in en.items():
            t = tr.get(k) if lang != "en" else v
            if t is None: continue
            if lang != "en":   # keep format args intact
                a = sorted(re.findall(r"%\d\$[sd]", v)); b = sorted(re.findall(r"%\d\$[sd]", t))
                if a != b: print(f"WARN {lang}:{k} format args differ", file=sys.stderr); continue
            out.append(f'    <string name="{k}">{esc(t)}</string>')
        out.append("</resources>")
        os.makedirs(f"{RES}/{d}", exist_ok=True)
        open(f"{RES}/{d}/strings_ui.xml", "w").write("\n".join(out) + "\n")
    print("ok", len(en), "keys")
main()
