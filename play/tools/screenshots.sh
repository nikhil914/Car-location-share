#!/usr/bin/env bash
# Store screenshots and QA checks on two emulators: the car (Android 8.1, 1280x720 like the FYT unit)
# and a phone (Android 16, 1080x1920). The phone sends to the car over the emulators' host
# (10.0.2.2:47800 is forwarded to the car's Wi-Fi receiver), so every place travels the real path.
# Usage: screenshots.sh APK OUT_DIR
set -uo pipefail
APK=$1
OUT=$2
C=emulator-5554
P=emulator-5556
PKG=com.redbrickdev.sendtocar
# Kotlin classes keep the com.nik.sendtocar namespace, so components need full class names.
CLS=com.nik.sendtocar
UI="python3 $(dirname "$0")/ui.py"
mkdir -p "$OUT/listing" "$OUT/qa"
FAILED=()

step() { echo "::group::$1"; }
endstep() { echo "::endgroup::"; }
fail() { echo "::warning::$1"; FAILED+=("$1"); }
shot() { adb -s "$1" exec-out screencap -p > "$2"; }
resumed() { adb -s "$1" shell dumpsys activity activities | grep -E "mResumedActivity|topResumedActivity" | head -1; }
demo() {
  local d=$1 b="am broadcast -a com.android.systemui.demo -e command"
  adb -s "$d" shell settings put global sysui_demo_allowed 1
  adb -s "$d" shell "$b enter; $b clock -e hhmm 0900; $b battery -e level 100 -e plugged false; \
    $b network -e wifi show -e level 4; $b notifications -e visible false" >/dev/null
}

step "Install"
for d in $C $P; do adb -s $d install -r "$APK" || fail "install on $d"; done
adb -s $C shell pm grant $PKG android.permission.READ_EXTERNAL_STORAGE
adb -s $C shell appops set $PKG SYSTEM_ALERT_WINDOW allow
for p in BLUETOOTH_CONNECT BLUETOOTH_SCAN POST_NOTIFICATIONS; do adb -s $P shell pm grant $PKG android.permission.$p; done
demo $C; demo $P
endstep

step "Car: first run"
adb -s $C shell am start -W -n $PKG/$CLS.MainActivity
$UI $C tap "The car (head unit)" 30 || fail "car role button"
sleep 4
shot $C "$OUT/qa/car-first-dashboard.png"
$UI $C tap "Settings" || fail "car settings button"
$UI $C tap "Pairing & debug" || fail "pairing tab"
sleep 2
CODE=$($UI $C grep '[A-Z2-9]{4}-[A-Z2-9]{4}' 20 | tr -d -)
echo "Pairing code: $CODE"
[ ${#CODE} -eq 8 ] || fail "pairing code not found"
# Store shots name no other company's app: the car asks which map app to open.
$UI $C tap "Navigation" || fail "navigation tab"
$UI $C tap "Ask every time" 4 || {
  adb -s $C shell input swipe 800 620 800 180 400; sleep 1
  $UI $C tap "Ask every time" 10 || fail "ask every time"
}
sleep 1
adb -s $C shell input keyevent 4
sleep 2
endstep

step "Car: earlier places (sent more than 15 minutes ago, so they go to the list without a pop-up)"
adb -s $C forward tcp:47800 tcp:47800
now=$(($(date +%s) * 1000))
place() {
  printf '{"v":1,"id":"%s","type":"place","code":"%s","sentAt":%s,"lat":%s,"lon":%s,"name":"%s"}' \
    "$(cat /proc/sys/kernel/random/uuid)" "$CODE" "$1" "$2" "$3" "$4" |
    curl -s --max-time 5 -X POST --data-binary @- http://127.0.0.1:47800/msg
  echo
}
place $((now - 26 * 3600000)) 24.4330 54.6511 "Abu Dhabi International Airport"
place $((now - 5 * 3600000)) 24.4889 54.6081 "Yas Island"
place $((now - 3 * 3600000)) 24.4769 54.3317 "Corniche Beach"
place $((now - 2 * 3600000)) 24.4128 54.4750 "Sheikh Zayed Grand Mosque"
endstep

step "Phone: pair by the QR link and test every channel"
adb -s $P shell "am start -W -n $PKG/$CLS.MainActivity -a android.intent.action.VIEW -d 'sendtocar://pair?c=$CODE&ip=10.0.2.2'"
$UI $P grep 'Delivered via' 60 || fail "phone ping not delivered"
sleep 3
shot $P "$OUT/listing/phone-home.png"
endstep

step "Phone shares a place, the car shows the card"
adb -s $P shell "am start -n $PKG/$CLS.ShareActivity -a android.intent.action.SEND -t text/plain --es android.intent.extra.TEXT 'Qasr Al Watan https://maps.google.com/?q=24.4619,54.3053'"
for i in $(seq 1 8); do shot $P "$OUT/qa/phone-sheet-$i.png"; sleep 0.6; done &
SHEETS=$!
for i in $(seq 1 40); do resumed $C | grep -q TakeoverActivity && break; sleep 0.5; done
resumed $C | grep -q TakeoverActivity || fail "car card did not open"
sleep 0.8
shot $C "$OUT/listing/car-card.png"
sleep 1.5
shot $C "$OUT/qa/car-card-2.png"
wait $SHEETS
sleep 8
endstep

step "Car: dashboard, destinations, settings"
adb -s $C shell am start -W -n $PKG/$CLS.MainActivity
sleep 4
shot $C "$OUT/listing/car-dashboard.png"
$UI $C tap "History" && sleep 2 && shot $C "$OUT/listing/car-destinations.png" || fail "destinations"
adb -s $C shell input keyevent 4; sleep 1
$UI $C tap "Settings" && sleep 2 && shot $C "$OUT/listing/car-settings.png" || fail "settings"
$UI $C tap "Daylight" && sleep 2 || fail "daylight theme"
adb -s $C shell input keyevent 4; sleep 3
shot $C "$OUT/listing/car-dashboard-daylight.png"
endstep

step "Phone QA: launcher, back, rotation, large text, small screen, offline"
adb -s $P shell input keyevent 4; sleep 1
resumed $P > "$OUT/qa/phone-after-back.txt"
adb -s $P shell input keyevent 3; sleep 2
adb -s $P shell input swipe 540 1700 540 300 300; sleep 2
shot $P "$OUT/qa/phone-app-drawer.png"
adb -s $P shell input keyevent 3
adb -s $P shell settings put system accelerometer_rotation 0
adb -s $P shell settings put system user_rotation 1
adb -s $P shell am start -W -n $PKG/$CLS.MainActivity; sleep 3
shot $P "$OUT/qa/phone-landscape.png"
adb -s $P shell settings put system user_rotation 0; sleep 2
adb -s $P shell settings put system font_scale 1.3; sleep 1
adb -s $P shell am force-stop $PKG
adb -s $P shell am start -W -n $PKG/$CLS.MainActivity; sleep 3
shot $P "$OUT/qa/phone-text-130.png"
adb -s $P shell settings put system font_scale 1.0
adb -s $P shell wm size 720x1280; adb -s $P shell wm density 320; sleep 2
adb -s $P shell am force-stop $PKG
adb -s $P shell am start -W -n $PKG/$CLS.MainActivity; sleep 3
shot $P "$OUT/qa/phone-small-360dp.png"
adb -s $P shell wm size reset; adb -s $P shell wm density reset
adb -s $P shell cmd connectivity airplane-mode enable; sleep 3
adb -s $P shell "am start -n $PKG/$CLS.ShareActivity -a android.intent.action.SEND -t text/plain --es android.intent.extra.TEXT 'Corniche Beach 24.4769, 54.3317'"
sleep 20
shot $P "$OUT/qa/phone-offline-share.png"
adb -s $P shell cmd connectivity airplane-mode disable
adb -s $C shell input keyevent 4; sleep 1
resumed $C > "$OUT/qa/car-after-back.txt"
endstep

step "Crashes"
for d in $C $P; do
  adb -s $d logcat -d -b crash > "$OUT/qa/crash-$d.txt"
  adb -s $d logcat -d | grep -iE "sendtocar|AndroidRuntime" > "$OUT/qa/logcat-$d.txt" || true
  if grep -q "$PKG" "$OUT/qa/crash-$d.txt"; then fail "crash on $d (see qa/crash-$d.txt)"; fi
done
endstep

printf '%s\n' "${FAILED[@]:-}" > "$OUT/qa/failed-steps.txt"
echo "Failed steps: ${#FAILED[@]}"
exit 0
