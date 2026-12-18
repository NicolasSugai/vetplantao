#!/bin/bash
set -e
cd "$(dirname "$0")"
TC="$HOME/workspace/erpocket/toolchain"
export JAVA_HOME="$TC/jdk17"; export PATH="$JAVA_HOME/bin:$PATH"
BT="$TC/android-sdk/build-tools/34.0.0"
ANDROID_JAR="$TC/android-sdk/platforms/android-34/android.jar"
SRC="app/src/main"; OUT="build-manual"
rm -rf "$OUT" && mkdir -p "$OUT/gen" "$OUT/classes" "$OUT/res-flat"
find "$SRC/res" -type f | while read -r f; do "$BT/aapt2" compile "$f" -o "$OUT/res-flat/"; done
"$BT/aapt2" link -o "$OUT/base.apk" -I "$ANDROID_JAR" --manifest "$SRC/AndroidManifest.xml" \
  --java "$OUT/gen" --min-sdk-version 24 --target-sdk-version 34 "$OUT"/res-flat/*.flat
find "$SRC/java" "$OUT/gen" -name "*.java" > "$OUT/sources.txt"
"$JAVA_HOME/bin/javac" -encoding UTF-8 -source 17 -target 17 -cp "$ANDROID_JAR" -d "$OUT/classes" @"$OUT/sources.txt"
"$BT/d8" --min-api 24 --lib "$ANDROID_JAR" --output "$OUT" $(find "$OUT/classes" -name "*.class")
cp "$OUT/base.apk" "$OUT/unsigned.apk"
cd "$OUT" && zip -q unsigned.apk classes.dex && cd ..
"$BT/zipalign" -f 4 "$OUT/unsigned.apk" "$OUT/aligned.apk"
"$BT/apksigner" sign --ks debug.keystore --ks-pass pass:android --key-pass pass:android \
  --out VetPlantao.apk "$OUT/aligned.apk"
"$BT/apksigner" verify VetPlantao.apk && echo "Assinatura OK"
ls -lh VetPlantao.apk
