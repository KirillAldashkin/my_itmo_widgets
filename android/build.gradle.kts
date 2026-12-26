/*
Copyright (C) 2026  Kirill Aldashkin

This program is free software: you can redistribute it and/or modify
it under the terms of the GNU General Public License as published by
the Free Software Foundation, either version 3 of the License, or
(at your option) any later version.

This program is distributed in the hope that it will be useful,
but WITHOUT ANY WARRANTY; without even the implied warranty of
MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
GNU General Public License for more details.

You should have received a copy of the GNU General Public License
along with this program.  If not, see <https://www.gnu.org/licenses/>.
*/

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
        versionName = "0.0.0"
    }

    buildFeatures {
        viewBinding = true
        buildConfig = true
    }
}
