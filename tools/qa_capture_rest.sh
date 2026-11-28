#!/bin/zsh
# Store-art capture of the remaining real screens (emulator 1080x2400, demo library already seeded).
A=~/Library/Android/sdk/platform-tools/adb; R=store-assets/raw
cap(){ $A exec-out screencap -p > $R/$1; }
tap(){ python3 tools/adbtap.py "$@" >/dev/null 2>&1; }
start(){ $A shell am force-stop com.wizlabs.pdfmaster; $A shell am start -n com.wizlabs.pdfmaster/.MainActivity "${@}" >/dev/null; sleep 12; tap "Not now"; sleep 1; tap "Discard"; sleep 1; }
open_doc(){ $A shell input swipe 540 1750 540 450 500; sleep 1.5; $A shell input swipe 540 1750 540 450 500; sleep 1.5; tap "$2" 0; sleep 5; }
case "$1" in
 review) $A shell am force-stop com.wizlabs.pdfmaster; $A shell am start -n com.wizlabs.pdfmaster/.MainActivity --es wiz_seed receipt >/dev/null; sleep 26; cap 1-review.png;;
 ocr) start; open_doc Invoice "Invoice ·"; $A shell input tap 1006 210; sleep 1.5; tap "Extract text" 0; sleep 9; cap 3-ocr.png;;
 organise) start; tap "Tools" 0; sleep 3; tap "Organise pages" 0; sleep 2; tap "4 pages" 0; sleep 8; cap 5-organise.png;;
 read) start; open_doc Letter "Letter ·"; tap "Read aloud" 0; sleep 14; cap 6-read-aloud.png;;
 home) start; $A shell input swipe 540 1250 540 450 500; sleep 2; cap 7-home-library.png;;
 hindi) $A shell cmd locale set-app-locales com.wizlabs.pdfmaster --locales hi; start; cap 8-hindi-home.png; $A shell cmd locale set-app-locales com.wizlabs.pdfmaster --locales en;;
esac
echo captured
