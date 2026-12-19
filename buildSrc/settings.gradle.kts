// Use Google's Maven Central mirror before the Plugin Portal for transitive dependencies
// before Maven Central to avoid HTTP 429 throttling in hosted CI runners.
pluginManagement {
    repositories {
        // kotlin-dsl plugin marker is published on Gradle Plugin Portal.
        maven { url = uri("https://maven-central.storage-download.googleapis.com/maven2/") }
        gradlePluginPortal()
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