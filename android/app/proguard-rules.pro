# JNA uses reflection — keep rules required for minified release builds
-keep class com.sun.jna.** { *; }
-keepclassmembers class * implements com.sun.jna.Library { *; }