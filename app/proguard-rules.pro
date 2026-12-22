# Keep Gson models & DTOs
-keep class com.boost.classic.data.network.** { *; }
-keep class com.boost.classic.core.engine.** { *; }
-keep class com.boost.classic.ui.components.MatchHistoryEntry { *; }
-keep class com.boost.classic.ui.components.MatchPlayerResult { *; }
-keep class com.boost.classic.ui.components.MatchRoundBreakdown { *; }
-keep class com.boost.classic.ui.components.SavedSlipPack { *; }
-keep class com.boost.classic.ui.components.BoostBadge { *; }
-keep class com.boost.classic.ui.components.PlayerCareerStats { *; }
-keepattributes Signature,InnerClasses,EnclosingMethod
-keepclassmembers class * {
    @com.google.gson.annotations.SerializedName <fields>;
}

# Google Mobile Ads (AdMob) & transitive startup/WorkManager/Room keep rules
-keep public class com.google.android.gms.ads.** { *; }
-keep public class com.google.ads.** { *; }
-dontwarn com.google.android.gms.ads.**
-keep class androidx.startup.** { *; }
-keep class * implements androidx.startup.Initializer { *; }
-keep class androidx.work.** { *; }
-keep class androidx.work.impl.WorkDatabase_Impl { *; }
-keep class * extends androidx.room.RoomDatabase { *; }
