# Fruvi Garden R8 rules.
# Room entities/DAOs are generated and kept by Room's own consumer rules.
# Keep enum names used for persistence via valueOf().
-keepclassmembers enum com.fruvi.garden.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}
# Strip verbose/debug logging in release builds.
-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
    public static int i(...);
}
