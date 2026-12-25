# Utilities

When adding or renaming utility packages, update [`gradle/proguard-rules.pro`](../gradle/proguard-rules.pro) to exclude their package names from the keep rule. This allows R8 to shrink and obfuscate code from those packages.
