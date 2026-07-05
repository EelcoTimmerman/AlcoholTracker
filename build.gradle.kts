plugins {
    id("com.android.application") version "8.7.3"
    kotlin("android") version "2.1.21"
}

android {
    namespace = "com.example.alcoholtracker"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.alcoholtracker"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    implementation("androidx.appcompat:appcompat:1.7.0")
}
