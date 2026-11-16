import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "me.mauri.maucentral"
    compileSdk = 35
    defaultConfig {
        applicationId = "me.mauri.maucentral"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
        // shared A.R.T. master overlay on .30 (URL + HA token), from git-ignored local.properties; empty = this device only
        val local = Properties().apply { rootProject.file("local.properties").takeIf { it.exists() }?.reader()?.use(::load) }
        buildConfigField("String", "OVERLAY_MASTER", "\"${local.getProperty("overlay.master", "")}\"")
        buildConfigField("String", "OVERLAY_TOKEN", "\"${local.getProperty("overlay.token", "")}\"")
    }
    buildFeatures { compose = true; buildConfig = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.10.01"))
    implementation("androidx.compose.material3:material3")
    implementation("com.adamglin:phosphor-icon:1.0.0") // Phosphor line icons
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.glance:glance-appwidget:1.1.1") // home-screen widget
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.json:json:20240303") // android.jar's org.json is a stub on the JVM
}
