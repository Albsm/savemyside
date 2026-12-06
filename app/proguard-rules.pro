# ProGuard Rules for Luleme App

# Room
-keep class androidx.room.RoomDatabase { *; }
-keep class * extends androidx.room.RoomDatabase
-dontwarn androidx.room.paging.**

# Hilt/Dagger
-keep class com.savemyside.SideApplication
-keep class com.savemyside.di.** { *; }
-keepnames class dagger.hilt.android.internal.managers.ViewComponentManager$FragmentContextWrapper$LayoutInflaterFactoryWrapper

# Data Classes (Gson serialization)
-keep class com.savemyside.domain.model.** { *; }

# Compose
-keep class androidx.compose.ui.** { *; }
-keep class androidx.compose.runtime.** { *; }
-keep class androidx.compose.material3.** { *; }
