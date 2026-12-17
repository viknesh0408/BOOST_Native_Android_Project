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
