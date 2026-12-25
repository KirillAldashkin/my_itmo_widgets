plugins {
    alias(libs.plugins.android.app)
}

repositories {
    mavenCentral()
    google()
}

dependencies {
    implementation(project(":shared"))
    implementation(libs.kotlin.serialization)
    implementation(libs.okhttp3)
}

android {
    compileSdk = 37
    namespace = "ru.nukleer.itmo.widgetapp"

    defaultConfig {
        applicationId = "ru.nukleer.itmo.widgetapp"
        minSdk = 21
        versionName = "0.0.0"
    }

    buildFeatures {
        viewBinding = true
        buildConfig = true
    }
}
