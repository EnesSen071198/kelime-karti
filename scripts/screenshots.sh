#!/usr/bin/env bash
# CI emülatöründe mağaza ekran görüntülerini alır.
set -x
APK=out/Kartiko.apk
PKG=com.enes.kelimekarti
adb install -r "$APK"
adb shell settings put global sysui_demo_allowed 1
adb shell am broadcast -a com.android.systemui.demo -e command enter || true
adb shell am broadcast -a com.android.systemui.demo -e command clock -e hhmm 0930 || true
adb shell am broadcast -a com.android.systemui.demo -e command notifications -e visible false || true
adb shell am broadcast -a com.android.systemui.demo -e command battery -e level 100 -e plugged false || true
mkdir -p shots
# İlk açılış: kelimeleri yükle + örnek ilerleme
adb shell am start -W -n $PKG/.ui.MainActivity --es shot home --ez demo true
sleep 12
i=1
for s in home study studyback topics detail; do
  adb shell am force-stop $PKG
  adb shell am start -W -n $PKG/.ui.MainActivity --es shot $s
  sleep 6
  adb exec-out screencap -p > "shots/0${i}-$s.png"
  i=$((i+1))
done
ls -la shots
