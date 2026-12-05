import re
p='android/build.gradle'; s=open(p).read()
s=s.replace("mavenCentral()","mavenCentral()\n        maven { url 'https://jitpack.io' }"); open(p,'w').write(s)
p='android/variables.gradle'; s=open(p).read()
s=re.sub(r'minSdkVersion = \d+','minSdkVersion = 24',s); open(p,'w').write(s)
p='android/app/build.gradle'; s=open(p).read()
s=s.replace("android {","android {\n    packaging { jniLibs { useLegacyPackaging = true } }",1)
s=s.replace("dependencies {","dependencies {\n    implementation 'com.github.yausername.youtubedl-android:library:0.17.2'\n    implementation 'com.github.yausername.youtubedl-android:ffmpeg:0.17.2'",1)
open(p,'w').write(s)
