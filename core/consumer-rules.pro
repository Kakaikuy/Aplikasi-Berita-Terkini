# ---- Model response Gson: field dibaca lewat refleksi ----
-keep class com.capstone.kabarkini.core.data.source.remote.response.** { *; }

# ---- Retrofit service interface ----
-keep,allowobfuscation interface com.capstone.kabarkini.core.data.source.remote.network.ApiService
-keepattributes Signature, InnerClasses, EnclosingMethod, RuntimeVisibleAnnotations, AnnotationDefault
-keep,allowobfuscation,allowshrinking class kotlin.coroutines.Continuation
-keep,allowobfuscation,allowshrinking interface retrofit2.Call
-keep,allowobfuscation,allowshrinking class retrofit2.Response

# ---- Gson TypeToken ----
-keep,allowobfuscation,allowshrinking class com.google.gson.reflect.TypeToken
-keep,allowobfuscation,allowshrinking class * extends com.google.gson.reflect.TypeToken

# ---- SQLCipher (JNI) ----
-keep class net.zetetic.database.** { *; }
-keep interface net.zetetic.database.** { *; }
-dontwarn net.zetetic.database.**

# ---- Room entity & database ----
-keep class * extends androidx.room.RoomDatabase { <init>(); }
-keep class com.capstone.kabarkini.core.data.source.local.entity.** { *; }

# ---- Parcelable model presentation ----
-keepclassmembers class * implements android.os.Parcelable {
    public static final ** CREATOR;
}

# ---- OkHttp ----
-dontwarn okhttp3.internal.platform.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**
