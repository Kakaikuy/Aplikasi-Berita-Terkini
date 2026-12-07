# Aturan obfuscation module core (dipakai saat core di-minify pada debug & release).
-keepattributes Signature, InnerClasses, EnclosingMethod, RuntimeVisibleAnnotations, AnnotationDefault
-keepattributes SourceFile, LineNumberTable
-renamesourcefileattribute SourceFile
-keep class kotlin.Metadata { *; }

# API publik core yang dipanggil module app & favorite: nama harus tetap.
-keep class com.capstone.kabarkini.core.domain.** { *; }
-keep class com.capstone.kabarkini.core.presentation.** { *; }
-keep class com.capstone.kabarkini.core.di.CoreModuleKt { *; }
-keep class com.capstone.kabarkini.core.databinding.** { *; }
-keep class com.capstone.kabarkini.core.R { *; }
-keep class com.capstone.kabarkini.core.R$* { *; }

# Paket data (repository, data source, entity, security) & utils tetap di-obfuscate.
