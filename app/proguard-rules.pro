# ═══════════════════════════════════════════════════════════════
#  SMS Service — ProGuard / R8 kuralları (obfuscation + güvenlik)
# ═══════════════════════════════════════════════════════════════

# ── Manifest'te isimle referans edilen sınıflar (isimleri korunmalı) ──
-keep class com.example.smsservice.MainActivity { *; }
-keep class com.example.smsservice.SmsForegroundService { *; }
-keep class com.example.smsservice.SmsReceiver { *; }
-keep class com.example.smsservice.BootReceiver { *; }
-keep class com.example.smsservice.ServiceWatchdogReceiver { *; }

# ── Companion objelerini güvenceye al ──
-keep class com.example.smsservice.SmsForegroundService$Companion { *; }

# ── Genel Android bileşenleri ──
-keep public class * extends android.app.Activity
-keep public class * extends android.app.Service
-keep public class * extends android.content.BroadcastReceiver
-keep public class * extends android.content.ContentProvider

# ── Kotlin ──
-keep class kotlin.Metadata { *; }
-keepclassmembers class **$WhenMappings { <fields>; }

# ── JSON ──
-keep class org.json.** { *; }

# ── Debug bilgisi (crash raporları okunabilsin) ──
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# ── Agresif obfuscation ──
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
