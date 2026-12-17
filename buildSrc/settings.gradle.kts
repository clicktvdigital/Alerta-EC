// Keep the Plugin Portal for plugin markers, then use Google's Maven Central mirror
// before Maven Central to avoid HTTP 429 throttling in hosted CI runners.
pluginManagement {
    repositories {
        // kotlin-dsl plugin marker is published on Gradle Plugin Portal.
        gradlePluginPortal()
        maven { url = uri("https://maven-central.storage-download.googleapis.com/maven2/") }
        mavenCentral()
        google()
    }
}

dependencyResolutionManagement {
    versionCatalogs {
        create("libs") {
            from(files("../gradle/libs.versions.toml"))
        }
    }
}