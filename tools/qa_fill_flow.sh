#!/bin/zsh
# QA / store-art helper: opens "Rental application" in the viewer and fills it in with Fill & Sign.
# Emulator-specific coordinates (1080x2400). Run from the repo root with the debug build installed.
A=~/Library/Android/sdk/platform-tools/adb
$A shell am force-stop com.wizlabs.pdfmaster; $A shell am start -n com.wizlabs.pdfmaster/.MainActivity >/dev/null; sleep 12
python3 tools/adbtap.py "Not now" >/dev/null; sleep 1; python3 tools/adbtap.py "Rental" 0 >/dev/null; sleep 4; python3 tools/adbtap.py "Fill & Sign" >/dev/null; sleep 2
addtext(){ $A shell input tap 170 2088; sleep 1.5; $A shell input tap 540 980; sleep 0.5; $A shell input text "$1"; sleep 0.5; python3 tools/adbtap.py "Place" 0 >/dev/null; sleep 1.5; $A shell input swipe 540 1520 $2 $3 600; sleep 1; }
addtext "Meera%sIyer" 470 574; addtext "+91%s98765%s43210" 470 670; addtext "meera.iyer@mail.com" 470 768
$A shell input tap 360 2088; sleep 1.5; $A shell input swipe 540 1520 470 962 600; sleep 1
$A shell input tap 590 2088; sleep 1.5; $A shell input swipe 540 1520 314 1180 600; sleep 1
$A shell input tap 700 1250; sleep 1
