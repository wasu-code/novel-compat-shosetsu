> [!WARNING]
>  This repository provides a very basic implementation and may not be production-ready. For a more advanced implementation, please refer to the [Keiyoushi](https://github.com/keiyoushi/extensions-source) repository.

## First steps
When setting up your implementation, make sure to start by updating [`project.properties`](./project.properties)

## Considerations

If you are creating a non-manga repository, ensure that the following files are properly adapted to your project's purpose:
+ [`gradle/libs.versions.toml`](./gradle/libs.versions.toml) -  Dependencies required by your project, especially the extension library (e.g. Tachiyomix) being used.
+ [`core/AndroidManifest.xml`](./core/AndroidManifest.xml) - Metadata expected by the host application.
+ [`gradle/build-logic/src/main/kotlin/Constants.kt`](./gradle/build-logic/src/main/kotlin/Constants.kt) - The target `EXTENSION_LIB` version.
+ [`gradle/build-logic/src/main/kotlin/ExtensionPlugin.kt`](./gradle/build-logic/src/main/kotlin/ExtensionPlugin.kt) - Namespace used for `appId` (e.g. extension -> animeextension)
