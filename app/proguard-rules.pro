# ProGuard rules for Gallery Flow

# Retrofit
-keepattributes Signature
-keepattributes *Annotation*
-keep class com.galleryflow.data.api.** { *; }
-keep class com.galleryflow.data.model.** { *; }

# Moshi
-keep class com.squareup.moshi.** { *; }
-keep @com.squareup.moshi.JsonQualifier interface *
-dontwarn com.squareup.moshi.**

# OkHttp
-dontwarn okhttp3.**
-dontwarn okio.**

# Coil
-dontwarn coil.**
