# Keep Room & Hilt generated classes
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-dontwarn androidx.room.paging.**

# Keep BlackBox reflection targets if BlackBox :Bcore is enabled
-keep class top.niunaijun.blackbox.** { *; }
-dontwarn top.niunaijun.blackbox.**
