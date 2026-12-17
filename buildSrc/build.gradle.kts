plugins {
    `kotlin-dsl`
}

dependencies {
    implementation(libs.android.gradle)
    implementation(libs.kotlin.gradle)
    implementation(libs.compose.compiler.gradle)
    implementation(libs.spotless.gradle)
    implementation(gradleApi())
    implementation(libs.javapoet)
    implementation(libs.json)

    implementation(files(libs.javaClass.superclass.protectionDomain.codeSource.location))
}

repositories {
    // Google-hosted Maven Central mirror avoids Maven Central HTTP 429 throttling in CI.
    maven { url = uri("https://maven-central.storage-download.googleapis.com/maven2/") }
    gradlePluginPortal()
    mavenCentral()
    google()
}
