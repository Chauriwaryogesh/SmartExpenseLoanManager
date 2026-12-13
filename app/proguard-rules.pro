# Keep Firestore & Room POJO models
-keepclassmembers class com.smartfinance.models.** { *; }
-keepclassmembers class com.smartfinance.database.entities.** { *; }

# Keep Gson serialized fields
-keepattributes Signature
-keepattributes *Annotation*
-keep class com.google.gson.** { *; }

# Keep MPAndroidChart
-keep class com.github.mikephil.charting.** { *; }
