# Keep Room entities & Firestore DTOs
-keep class com.bizmanager.app.data.local.entity.** { *; }
-keep class com.bizmanager.app.data.remote.dto.** { *; }
-keep class com.bizmanager.app.domain.model.** { *; }

# Keep Gson TypeAdapters and serialized fields
-keepattributes Signature
-keepattributes *Annotation*
-keep class com.google.gson.reflect.TypeToken { *; }
-keep class * extends com.google.gson.reflect.TypeToken

# Keep MPAndroidChart
-keep class com.github.mikephil.charting.** { *; }

# Keep Hilt / WorkManager / Firebase / ML Kit reflection targets
-keep class * extends androidx.work.Worker {
    public <init>(android.content.Context, androidx.work.WorkerParameters, ...);
}
-keepclassmembers class * {
    @com.google.firebase.firestore.PropertyName <methods>;
}
-dontwarn com.google.errorprone.annotations.**
-dontwarn javax.annotation.**
