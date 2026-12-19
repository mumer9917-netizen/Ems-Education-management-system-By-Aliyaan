-keep class com.ignitescience.academy.data.entity.** { *; }
-keepclassmembers enum com.ignitescience.academy.data.entity.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}
-keep class com.ignitescience.academy.data.dao.** { *; }
-keep class com.ignitescience.academy.data.db.** { *; }
-keep class com.ignitescience.academy.data.backup.** { *; }
-keep class com.ignitescience.academy.data.prefs.** { *; }
-keep class com.ignitescience.academy.data.security.** { *; }
-keep class androidx.room.** { *; }
-keep class androidx.biometric.** { *; }
-keep @androidx.annotation.Keep class * { *; }
-keepclassmembers @androidx.annotation.Keep class * { *; }
-keepattributes Signature,InnerClasses,EnclosingMethod,RuntimeVisibleAnnotations
-keep class kotlin.Metadata { *; }
-dontwarn javax.annotation.**
-dontwarn org.codehaus.mojo.animal_sniffer.IgnoreJRERequirement
