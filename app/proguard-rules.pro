# Keep Gson models & DTOs
-keep class com.boost.classic.data.network.** { *; }
-keep class com.boost.classic.core.engine.** { *; }
-keepattributes Signature,InnerClasses,EnclosingMethod
-keepclassmembers class * {
    @com.google.gson.annotations.SerializedName <fields>;
}
