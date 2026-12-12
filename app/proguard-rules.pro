# Reglas de ofuscacion y preservacion para release (APK / AAB)
-keep class com.jeyssonperez.fittrackgym.data.remote.dto.** { *; }
-keep class com.jeyssonperez.fittrackgym.domain.model.** { *; }
-keepattributes Signature
-keepattributes *Annotation*
-dontwarn retrofit2.**
-keep class retrofit2.** { *; }
