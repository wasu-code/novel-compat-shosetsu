# Keep everything except classes declared in packages from utils/src.
-keep class !keiyoushi.utils.**, !kuchihige.utils.**, !keiyoushi.network.** { *; }

# These APIs are supplied by the host application at runtime.
-dontwarn rx.**

# Etc.
-dontwarn java.lang.management.**
-dontwarn javax.lang.model.**
-dontwarn com.google.errorprone.annotations.**
-dontwarn javax.script.**
-dontwarn org.apache.bcel.**
