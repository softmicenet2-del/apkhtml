set -e
npm install
npx cap add android
python3 scripts/patch_gradle.py
D=android/app/src/main/java/com/anotador/yolo
rm -f $D/MainActivity.java $D/MainActivity.kt
cp android-extra/*.java $D/
npx cap sync android
