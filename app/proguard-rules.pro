# Nama file & nomor baris disimpan agar stack trace crash tetap bisa dibaca (dengan mapping.txt)
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Fragment di dynamic feature dipanggil lewat nama kelas dari nav graph module app
-keep class com.capstone.kabarkini.favorite.FavoriteFragment { <init>(); }

# Hapus log debug dari build release
-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
    public static int i(...);
}
