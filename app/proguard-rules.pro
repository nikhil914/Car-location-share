# Our own code is small and has no reflection, but keep it whole so logs and reports stay readable.
-keep class com.nik.sendtocar.** { *; }
-keepattributes SourceFile,LineNumberTable

# Release builds don't write to logcat. The in-app log (ProbeLog) is unchanged.
-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
    public static int i(...);
}
