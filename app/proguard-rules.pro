# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.

# Keep TensorFlow Lite classes
-keep class org.tensorflow.lite.** { *; }
-keep class org.tensorflow.lite.support.** { *; }

# Keep model classes
-keep class com.mlguide.app.ml.** { *; }

# Keep service classes
-keep class com.mlguide.app.service.** { *; }

