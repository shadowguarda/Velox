# Velox ProGuard / R8 Rules
-keepattributes *Annotation*, Signature, InnerClasses, EnclosingMethod

# Kotlinx Serialization
-keepattributes RuntimeVisibleAnnotations, AnnotationDefault
-keepclassmembers class kotlinx.serialization.json.** { *; }
-keep,includedescriptorclasses class com.shadowguarda.velox.core.model.**$$serializer { *; }
-keepclassmembers class com.shadowguarda.velox.core.model.** {
    *** Companion;
}
-keepclasseswithmembers class com.shadowguarda.velox.core.model.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Retrofit / OkHttp
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn retrofit2.**

# Room
-keep class * extends androidx.room.RoomDatabase
-dontwarn androidx.room.paging.**

# Media3 ExoPlayer
-dontwarn androidx.media3.**
