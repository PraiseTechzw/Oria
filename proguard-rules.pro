# ProGuard rules for ORIA — com.praisetechzw.aria
# Add project specific ProGuard rules here.

# By default, the flags in this file are appended to flags from
# proguard-android-optimize.txt in the Android Gradle plugin.
# See https://developer.android.com/studio/build/shrink-code

# Keep Room entities and DAOs
keep class com.praisetechzw.aria.data.local.** { *; }
keep @androidx.room.Entity class * { *; }
keep @androidx.room.Dao interface * { *; }

# Keep ViewModels and Repository
keep class com.praisetechzw.aria.ui.** { *; }
keep class com.praisetechzw.aria.data.repository.** { *; }

# Keep Firebase classes
keep class com.google.firebase.** { *; }
keep class com.google.android.gms.** { *; }

# Keep AndroidX classes
keep class androidx.** { *; }

# Keep Compose
keep class androidx.compose.** { *; }

# Keep native methods
keepclasseswithmembernames class * {
    native <methods>;
}

# Keep classes referenced in AndroidManifest.xml
keep class * extends android.app.Activity
keep class * extends android.app.Application
keep class * extends android.app.Service
keep class * extends android.content.BroadcastReceiver
keep class * extends android.content.ContentProvider

# Keep Parcelable, Serializable, etc.
keep class * implements android.os.Parcelable {
    public static final android.os.Parcelable$Creator *;
}

# R8 / ProGuard optimization rules
-optimizationpasses 5
-dontusemixedcaseclassnames
-dontskipnonpubliclibraryclasses
-dontskipnonpubliclibraryclassmembers
-dontpreverify
-verbose
-allowaccessmodification

# Keep StackTraceElement for useful crash reports
-keep class java.lang.StackTraceElement { *; }

# Keep annotations
-keep @interface androidx.annotation.Keep
-keep @interface com.google.firebase.annotations.*
