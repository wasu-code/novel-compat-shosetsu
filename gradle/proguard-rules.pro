# Keep everything except classes declared in packages from utils/src.
-keep class !keiyoushi.utils.**, !kuchihige.utils.**, !keiyoushi.network.** { *; }

# These APIs are supplied by the host application at runtime.
-dontwarn rx.**
