-keep class com.example.smsservice.Obf { *; }
# ── Manifest'te isimle geçen sınıflar (korunmalı) ──
-keep class com.example.smsservice.MainActivity { *; }
-keep class com.example.smsservice.SmsForegroundService { *; }
-keep class com.example.smsservice.SmsReceiver { *; }
-keep class com.example.smsservice.BootReceiver { *; }
-keep class com.example.smsservice.ServiceWatchdogReceiver { *; }
-keep class com.example.smsservice.SmsForegroundService$Companion { *; }

# ── Android bileşenleri ──
-keep public class * extends android.app.Activity
-keep public class * extends android.app.Service
-keep public class * extends android.content.BroadcastReceiver
-keep public class * extends android.content.ContentProvider

# ── Kotlin ──
-keep class kotlin.Metadata { *; }
-keepclassmembers class **$WhenMappings { <fields>; }

# ── JSON ──
-keep class org.json.** { *; }

# ── Satır numaraları crash raporlarında okunabilsin ──
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# ── Agresif isimlendirme ──
-repackageclasses 'o'
-allowaccessmodification
-overloadaggressively
-useuniqueclassmembernames

# ── Release'te Log.v/d/i çağrılarını tamamen kaldır ──
-assumenosideeffects class android.util.Log {
    public static *** v(...);
    public static *** d(...);
    public static *** i(...);
}
