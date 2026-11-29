# Notre code
-keep class com.phisher.facebook.** { *; }

# ViewBinding (généré par AAPT)
-keep class com.phisher.facebook.databinding.** { *; }

# OkHttp
-keep class okhttp3.** { *; }
-keep class okio.** { *; }
-dontwarn okhttp3.**
-dontwarn okio.**

# Gson
-keep class com.google.gson.** { *; }
-keepclassmembers class com.phisher.facebook.Capture { *; }
-keep class com.phisher.facebook.MainActivity$Capture { *; }
-dontwarn com.google.gson.**

# AndroidX / Kotlin stdlib
-dontwarn kotlin.**
-dontwarn androidx.**
