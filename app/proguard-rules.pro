# R8 for the release build (2026-12-10), on top of proguard-android-optimize.txt, which already
# keeps every class with a native method and those methods' names (TagLibNative, TagEditing,
# UsbStream: their C++ only passes byte arrays and numbers back, never our classes).

# BASS for Android (third_party/bass): its libraries fill the info classes' fields by name
# (BASS_CHANNELINFO and others) and call the PROC interfaces back by name. Keep all of it as it is.
-keep class com.un4seen.bass.** { *; }
-keep interface com.un4seen.bass.** { *; }

# Google Cast finds the options provider by the class name in the manifest's meta-data
# (OPTIONS_PROVIDER_CLASS_NAME), which R8 doesn't read.
-keep class com.mpaulrenlund.audiofool.cast.CastOptionsProvider { <init>(); }

# Readable stack traces in a crash report: file names and line numbers kept, the names shortened.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
