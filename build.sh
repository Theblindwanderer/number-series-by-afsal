#!/bin/bash
# Direct Android build: aapt2 -> javac -> d8 -> zipalign -> apksigner. No Gradle.
set -e
SDK=${SDK:-/tmp/build/sdk}
JAVA_HOME=${JAVA_HOME:-/tmp/build/jdk}
export PATH="$JAVA_HOME/bin:$PATH"
BT="$SDK/build-tools/34.0.0"
JAR="$SDK/platforms/android-34/android.jar"
cd "$(dirname "$0")"

rm -rf build
mkdir -p build/gen build/classes build/dex

echo "[1/6] aapt2 compile"
"$BT/aapt2" compile --dir res -o build/res.zip

echo "[2/6] aapt2 link"
"$BT/aapt2" link -o build/app-unsigned.apk -I "$JAR" \
  --manifest AndroidManifest.xml -R build/res.zip \
  --java build/gen \
  --min-sdk-version 29 --target-sdk-version 34 \
  --version-code 12 --version-name 1.10 \
  -A assets --auto-add-overlay

echo "[3/6] javac"
find build/gen java -name '*.java' > build/sources.txt
javac -source 8 -target 8 -bootclasspath "$JAR" -encoding UTF-8 \
  -d build/classes @build/sources.txt

if [ ! -f build/classes/com/afsal/numberseries/MainActivity.class ]; then
  echo "BUILD FAILED: javac did not produce the app classes" >&2
  exit 1
fi

echo "[4/6] d8"
find build/classes -name '*.class' > build/classes.txt
"$BT/d8" --release --min-api 29 --lib "$JAR" --output build/dex @build/classes.txt

echo "[5/6] package + align"
cp build/app-unsigned.apk build/app-dexed.apk
( cd build/dex && zip -q -u ../app-dexed.apk classes.dex )
"$BT/zipalign" -f 4 build/app-dexed.apk build/app-aligned.apk

if ! "$BT/dexdump" -f build/dex/classes.dex 2>/dev/null | grep -q "numberseries/MainActivity;"; then
  echo "BUILD FAILED: MainActivity missing from the dex" >&2
  exit 1
fi

echo "[6/6] sign"
"$BT/apksigner" sign --ks keystore.jks --ks-key-alias numberseries \
  --ks-pass "file:ks.pass" \
  --out build/NumberSeries-by-Afsal-1.10.apk build/app-aligned.apk
"$BT/apksigner" verify --print-certs build/NumberSeries-by-Afsal-1.10.apk | head -6
echo "APK: $(pwd)/build/NumberSeries-by-Afsal-1.10.apk"
