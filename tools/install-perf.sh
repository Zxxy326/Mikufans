#!/usr/bin/env bash
# ---------------------------------------------------------------------------
# install-perf.sh - install the release APK and activate its baseline profile.
#
# Why this exists:
#   A fresh APK install is dexopted with compiler-filter=verify, so the bundled
#   baseline profile is never used. The app then starts ~44% slower
#   (measured on MiTV: 928ms vs 518ms). This script installs the APK, pushes the
#   embedded baseline profile into the device profile slot, and asks ART to
#   recompile with speed-profile. Idempotent - safe to re-run any time.
#
# Usage:
#   bash tools/install-perf.sh [device] [apk]
#
#   device : adb serial, default 192.168.31.33:5555
#   apk    : apk path, default newest release apk under app/build/outputs
#
# NOTE: if you change the applicationId, update PKG below to match.
# ---------------------------------------------------------------------------
set -u

PKG="com.frost819.biliroom"
# Activity class is independent of applicationId. Update only if you rename the
# Kotlin package too.
MAIN_ACTIVITY="dev.frost819.newbv.app.MainActivity"
DEVICE="${1:-192.168.31.33:5555}"
ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"

ADB="${ADB:-adb}"
if ! command -v "$ADB" >/dev/null 2>&1; then
    ADB="D:/workbuddy/bilibili/toolchain/android-sdk/platform-tools/adb.exe"
fi

APK="${2:-}"
if [ -z "$APK" ]; then
    APK="$(ls -t "$ROOT_DIR"/newBV/app/build/outputs/apk/release/*.apk 2>/dev/null | head -1)"
fi
if [ -z "$APK" ] || [ ! -f "$APK" ]; then
    echo "ERROR: release apk not found. Build it first, or pass the path as 2nd arg."
    exit 1
fi

echo "device : $DEVICE"
echo "package: $PKG"
echo "apk    : $APK"
echo

echo "[1/5] connecting device ..."
"$ADB" connect "$DEVICE" >/dev/null 2>&1
if ! "$ADB" -s "$DEVICE" shell true >/dev/null 2>&1; then
    echo "ERROR: device $DEVICE not reachable. Check the TV is on and adb is enabled."
    exit 1
fi

echo "[2/5] installing apk ..."
"$ADB" -s "$DEVICE" install -r "$APK" | tail -1
if [ "${PIPESTATUS[0]}" != "0" ]; then
    echo "ERROR: install failed."
    exit 1
fi
"$ADB" -s "$DEVICE" shell am force-stop "$PKG" >/dev/null 2>&1

echo "[3/5] installing baseline profile from the apk ..."
# Without this the device has no profile, and ART silently falls back to
# compiler-filter=verify even when speed-profile is requested.
"$ADB" -s "$DEVICE" shell "am broadcast -a androidx.profileinstaller.action.INSTALL_PROFILE -n $PKG/androidx.profileinstaller.ProfileInstallReceiver" | tail -1
sleep 6

echo "[4/5] compiling with speed-profile ..."
"$ADB" -s "$DEVICE" shell "cmd package compile -m speed-profile -f $PKG" | tail -1
sleep 4

STATUS="$("$ADB" -s "$DEVICE" shell "dumpsys package $PKG | grep -o 'status=[a-z-]*' | head -1" | tr -d '\r')"
echo "      $STATUS"
case "$STATUS" in
    *speed-profile*) ;;
    *)
        echo "WARN: expected status=speed-profile, got '$STATUS'."
        echo "      The profile install may not have landed yet. Re-run this script."
        ;;
esac

echo "[5/5] measuring cold start (3 runs) ..."
for i in 1 2 3; do
    "$ADB" -s "$DEVICE" shell am force-stop "$PKG" >/dev/null 2>&1
    sleep 2
    "$ADB" -s "$DEVICE" shell am start -W -n "$PKG/$MAIN_ACTIVITY" 2>/dev/null | grep TotalTime
done

echo
echo "Done. Healthy cold start on MiTV is ~500-560ms; ~900ms+ means the profile did not take effect."
