# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.

# Keep all classes in the app package
-keep class com.example.chargingcontrol.** { *; }

# Keep TileService
-keep class * extends android.service.quicksettings.TileService {
    public <methods>;
}

# Keep Activity
-keep class * extends androidx.appcompat.app.AppCompatActivity {
    public <methods>;
}

# Keep RootUtils and all its methods
-keep class com.example.chargingcontrol.RootUtils {
    public *;
}

# Keep Result sealed class
-keep class com.example.chargingcontrol.RootUtils$Result { *; }
-keep class com.example.chargingcontrol.RootUtils$Result$* { *; }

# Don't warn about missing classes
-dontwarn java.lang.invoke.StringConcatFactory
