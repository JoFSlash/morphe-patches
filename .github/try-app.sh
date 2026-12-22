#!/usr/bin/env bash
# Runs the app's own check, then prints the visible texts, the errors and a small screenshot.
pip install -q pillow > /dev/null 2>&1; export TMPDIR=$RUNNER_TEMP; app=$1; pkg=$(jq -r .package ".github/apps/$app.json")
echo "ABIS $(adb shell getprop ro.product.cpu.abilist)"
show() {
  adb shell uiautomator dump /sdcard/w.xml > /dev/null 2>&1
  echo "TEXTS $1 $(adb shell cat /sdcard/w.xml | grep -oE '(text|content-desc)="[^"]+"' | cut -d'"' -f2 | head -40 | paste -sd'|' | cut -c1-900)"
  echo "FOCUS $1 $(adb shell dumpsys window | grep -m1 mCurrentFocus)"
  adb exec-out screencap -p > "$TMPDIR/s.png"
  python3 -c "import sys;from PIL import Image;Image.open(sys.argv[1]).convert('RGB').save(sys.argv[2],quality=45)" "$TMPDIR/s.png" "$TMPDIR/s.jpg" && echo "SHOT $1 $(base64 -w0 "$TMPDIR/s.jpg")"
}
errors() { adb logcat -d -v brief | grep -E "FATAL|AndroidRuntime|VerifyError|$pkg|Process|System.exit|signature|tamper|F/DEBUG|ANR in" | grep -vE "chatty|dex2oat|ProcessStats|AppLinks|WindowManager|InputManager|CoreBackPreview|Monkey" | tail -${1:-25} | cut -c1-260 | sed 's/^/LOG /'; }
if [ -n "$DIAG" ]; then
  # Re-signing alone, then each patch alone, to find the one that breaks the app.
  mapfile -t names < <(grep -rhoE '^ +name = "[^"]+"' "$(jq -r .patches ".github/apps/$app.json")" --include=*Patch.kt | cut -d'"' -f2)
  for only in "-" "${names[@]}"; do
    args=(); for n in "${names[@]}"; do [ "$n" = "$only" ] || args+=(--exclude "$n"); done
    python3 .github/scripts/check_app.py "$app" "$APK" --cli "$CLI" --install --expect-screen "${args[@]}" > "$TMPDIR/d.txt" 2>&1
    echo "DIAG [$only] exit $?"
    adb logcat -d -v brief | grep -E "AndroidRuntime|F/DEBUG|linker" | grep -vE "Calling main|START|boot image|lock prof|VM exiting" | head -45 | cut -c1-240 | sed 's/^/LOG /'
    show "diag-$only"
  done
  exit 0
fi
if [ -n "$RESIGN_ONLY" ]; then
  # No patches, only the new signature: tells the app's own check of it from a broken patch.
  args=(); while read -r n; do args+=(--exclude "$n"); done < <(grep -rhoE '^ +name = "[^"]+"' "$(jq -r .patches ".github/apps/$app.json")" --include=*Patch.kt | cut -d'"' -f2)
  python3 .github/scripts/check_app.py "$app" "$APK" --cli "$CLI" --install --expect-screen "${args[@]}"
  echo "RESIGN exit $?"; errors 60; show resign; exit 0
fi
python3 .github/scripts/emulator_run.py "$app"; code=$?
show end; sleep 15; show later
echo "PID $(adb shell pidof "$pkg")"; errors
[ -n "$(adb shell pidof "$pkg")" ] || { echo "STRICT not running any more"; code=1; }
adb shell cat /sdcard/w.xml | grep -q "keeps stopping" && { echo "STRICT keeps stopping"; code=1; }
echo "RESULT $app $code"
exit $code
