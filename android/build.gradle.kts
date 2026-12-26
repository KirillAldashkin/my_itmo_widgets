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
    implementation(libs.qrcode)
}

android {
    compileSdk = 37
    namespace = "ru.nukleer.itmo.widgetapp"

    defaultConfig {
        applicationId = "ru.nukleer.itmo.widgetapp"
        minSdk = 21
        System.getenv("VERSION_CODE")?.let { versionCode = it.toInt() }
        System.getenv("VERSION_NAME")?.let { versionName = it }
    }

    buildFeatures {
        viewBinding = true
        buildConfig = true
    }

    signingConfigs {
        create("release") {
            System.getenv("STORE_FILE")?.let {
                storeFile = file(it)
                storePassword = System.getenv("STORE_PASSWORD")
                keyAlias = System.getenv("KEY_ALIAS")
                keyPassword = System.getenv("KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            val config = signingConfigs.getByName("release")
            if(config.storeFile != null) signingConfig = config
            isMinifyEnabled = true
            isShrinkResources = true
        }
    }
}
