#!/usr/bin/env bash
# Runs the app's own check, then keeps a screenshot, the visible texts and the errors of the app.
mkdir -p shots
adb shell getprop ro.product.cpu.abilist | tee shots/abis.txt
python3 .github/scripts/emulator_run.py "$1" 2>&1 | tee shots/check.txt
code=${PIPESTATUS[0]}
pkg=$(jq -r .package ".github/apps/$1.json")
adb exec-out screencap -p > shots/end.png
sleep 20
adb exec-out screencap -p > shots/later.png
adb shell pidof "$pkg" > shots/pid.txt
adb logcat -d -v brief | grep -E "FATAL|AndroidRuntime|VerifyError|Ads|ads_mobile|AppLovin|AppsFlyer|Adjust|FA +|FirebaseCrashlytics|Sentry|PlayCore" | tail -300 > shots/log.txt
exit "$code"
