#!/usr/bin/env python3
"""One-off helper used for 2.0.0: moves simple string literals in Compose calls (Text, MenuItem, WizChip)
into tools/i18n/en.json and swaps them for stringResource(R.string.key). Literals with $ templates or
escapes are left alone (they stay English; listed in STATUS.md)."""
import json, re, glob, os
SRC = "app/src/main/java/com/wizlabs/pdfmaster"
en = json.load(open("tools/i18n/en.json"))
rev = {v: k for k, v in en.items()}
pat = re.compile(r'\b(Text|MenuItem|WizChip)\("([^"$\\\n]{2,120})"')
used = set(en)
def key_for(text):
    if text in rev: return rev[text]
    words = re.findall(r"[a-z0-9]+", text.lower())[:4] or ["s"]
    base = "x_" + "_".join(words); k = base; n = 2
    while k in used: k = f"{base}{n}"; n += 1
    used.add(k); en[k] = text; rev[text] = k
    return k
total = 0
for f in sorted(glob.glob(SRC + "/*.kt")):
    s = open(f).read()
    if f.endswith(("PaigeBus.kt",)): continue
    def sub(m):
        global total
        total += 1
        return f'{m.group(1)}(stringResource(R.string.{key_for(m.group(2))})'
    s2 = pat.sub(sub, s)
    if s2 != s:
        if "import androidx.compose.ui.res.stringResource" not in s2:
            s2 = s2.replace("\nimport ", "\nimport androidx.compose.ui.res.stringResource\nimport ", 1)
        open(f, "w").write(s2)
json.dump(en, open("tools/i18n/en.json", "w"), ensure_ascii=False, indent=1)
print("replaced", total, "keys", len(en))
