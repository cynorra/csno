# Crashlytics okunabilir stack trace koruması
-keepattributes SourceFile,LineNumberTable
-keep public class * extends java.lang.Exception

# Compose Kuralları
-keepclassmembers class * extends androidx.compose.runtime.State { *; }

# Oyun Modelleri ve Enum Değerleri (Reflection ve JSON Serileştirme Koruması)
-keep class com.cynorra.luxurycasino.games.blackjack.** { *; }
-keep class com.cynorra.luxurycasino.games.roulette.** { *; }
-keep class com.cynorra.luxurycasino.games.poker.** { *; }
-keep class com.cynorra.luxurycasino.games.slot.** { *; }
-keep class com.cynorra.luxurycasino.games.solitaire.** { *; }

# Core Modülleri (Wallet, VIP, Fortune Wheel, History)
-keep class com.cynorra.luxurycasino.core.history.CasinoTransaction { *; }
-keep class com.cynorra.luxurycasino.core.history.GameCategory { *; }
-keep class com.cynorra.luxurycasino.core.history.TransactionType { *; }
-keep class com.cynorra.luxurycasino.core.vip.** { *; }
-keep class com.cynorra.luxurycasino.core.fortune.** { *; }

# DataStore Preferences Koruması
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod
-dontwarn androidx.datastore.**
