plugins {
    id("ext-android")
}

extension {
    name = "IReader"
    className = ".IReaderFactory"
    versionCode = 5

    source {
        lang = "all"
    }
}

dependencies {
    compileOnly(libs.preference.ktx)

    //noinspection UseTomlInstead
    implementation("io.github.ireaderorg:source-api:1.5.1") {
        exclude(group = "com.squareup.okhttp3")
        exclude(group = "com.squareup.okio")
        exclude(group = "org.jetbrains.kotlinx", module = "kotlinx-coroutines-core")
        exclude(group = "org.jetbrains.kotlinx", module = "kotlinx-coroutines-android")
        exclude(group = "org.jetbrains.kotlin", module = "kotlin-stdlib")
    }
}
