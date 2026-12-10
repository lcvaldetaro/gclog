-keep class androidx.startup.InitializationProvider { *; }

-keep class * implements androidx.startup.Initializer {
    <init>();
}

-keep class androidx.work.impl.WorkDatabase { *; }
-keep class androidx.work.impl.WorkDatabase_Impl { *; }