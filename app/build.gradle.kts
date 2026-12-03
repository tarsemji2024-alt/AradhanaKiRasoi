plugins {
    id("com.android.application")
}

android {
    namespace = "com.tarsem.aradhanakirasoi"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.tarsem.aradhanakirasoi"
        minSdk = 23
        targetSdk = 34
        versionCode = 2
        versionName = "2.2"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("debug")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation("androidx.core:core:1.13.1")
}
