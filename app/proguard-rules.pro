# Add project specific ProGuard rules here.

# Keep Hilt-generated code
-keep class * extends dagger.hilt.android.HiltAndroidApp
-keep @dagger.hilt.android.HiltAndroidApp class * { *; }

# Keep Room entities
-keep class com.om.project.data.local.entity.** { *; }

# Keep domain models
-keep class com.om.project.domain.model.** { *; }
