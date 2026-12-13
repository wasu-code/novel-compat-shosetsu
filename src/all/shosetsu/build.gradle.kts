plugins {
    id("ext-android")
}

extension {
    name = "Shosetsu"
    className = ".ShosetsuFactory"
    versionCode = 10

    source {
        lang = "all"
        name = "Shosetsu Repositories Support"
        baseUrl = "https://shosetsu.app/help/guides/repositories.html"
    }
}

dependencies {
    //noinspection UseTomlInstead
    implementation("app.shosetsu.lib:kotlin-lib:1.4.1") {
        // already in host app,
        // exclude so it doesn't cause conflicts
        exclude(group = "com.squareup.okhttp3", module = "okhttp")
        exclude(group = "org.jetbrains.kotlinx", module = "kotlinx-coroutines-core")
        exclude(group = "org.jetbrains.kotlinx", module = "kotlinx-coroutines-android")
        exclude(group = "org.jetbrains.kotlin", module = "kotlin-stdlib")
    }
}

repositories {
    // from [/settings.gradle.kts]
    google()
    mavenCentral()
    maven(url = "https://www.jitpack.io") {
        content { includeGroupByRegex("com\\.github\\..*") }
    }

    maven(url = "https://gitlab.com/api/v4/groups/12585416/-/packages/maven") {
        content {
            includeGroupAndSubgroups("app.shosetsu")
        }
    }
}
