# OpenCV: Java wrappers are called from native code by name.
-keep class org.opencv.** { *; }

# PDFBox-Android loads fonts, filters and security handlers reflectively.
-keep class com.tom_roush.pdfbox.** { *; }
-keep class com.tom_roush.fontbox.** { *; }
-keep class com.tom_roush.harmony.** { *; }
-dontwarn com.tom_roush.pdfbox.**
-dontwarn com.gemalto.jp2.**
-dontwarn org.bouncycastle.**
-dontwarn javax.xml.**
-dontwarn org.w3c.**

# ML Kit ships its own consumer rules (the text models and JNI bridge are covered there); no extra keep here.
