plugins {
    alias(libs.plugins.android.app)
}

repositories {
    mavenCentral()
    google()
}

dependencies {
    implementation(project(":shared"))
}

android {
    compileSdk = 37
    namespace = "ru.nukleer.itmo.widgetapp"

    defaultConfig {
        applicationId = "ru.nukleer.itmo.widgetapp"
        minSdk = 21
    }

    buildFeatures {
        viewBinding = true
    }
}
