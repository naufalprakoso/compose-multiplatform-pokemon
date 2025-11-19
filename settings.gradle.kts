pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.PREFER_SETTINGS)
    repositories {
        google()
        mavenCentral()
        maven("https://maven.pkg.jetbrains.space/public/p/compose/dev")
        maven("https://maven.pkg.jetbrains.space/kotlin/p/kotlin/kotlin-ide-plugin-dependencies")
        maven("https://maven.pkg.jetbrains.space/kotlin/p/kotlin/dev")
        ivy {
            name = "kotlin-native"
            url = uri("https://download.jetbrains.com/kotlin/native/builds")
            patternLayout {
                artifact("[revision]/[classifier]/kotlin-native-prebuilt-[classifier]-[revision].tar.gz")
            }
            metadataSources {
                artifact()
            }
            content {
                includeModule("", "kotlin-native-prebuilt-macos-aarch64")
                includeModule("", "kotlin-native-prebuilt-macos-x86_64")
                includeModule("", "kotlin-native-prebuilt-linux-x86_64")
                includeModule("", "kotlin-native-prebuilt-windows-x86_64")
            }
        }
    }
}

rootProject.name = "cmp-pokemon"
include(":composeApp")
