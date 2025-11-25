plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
}

android {
    namespace = "com.example.domotica"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.domotica"
        minSdk = 23 // Subimos un poco el minSdk para mejores features graficas
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
    kotlinOptions {
        jvmTarget = "1.8"
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.leanback)
    implementation(libs.glide)
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
    
    // Nuevas dependencias para UI Moderna
    implementation("com.google.android.material:material:1.11.0")
    implementation("com.airbnb.android:lottie:6.1.0")
}