plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    // Firebase removed - using Cloudflare R2 instead
    // alias(libs.plugins.google.services)
}

android {
    namespace = "com.safecloud.app"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.safecloud.app"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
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
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        viewBinding = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.constraintlayout)
    implementation(libs.recyclerview)
    implementation(libs.cardview)
    implementation(libs.coordinatorlayout)
    implementation("androidx.drawerlayout:drawerlayout:1.2.0")

    // Firebase removed - using Cloudflare R2 instead
    // implementation(platform(libs.firebase.bom))
    // implementation(libs.firebase.auth)
    // implementation(libs.firebase.storage)
    // implementation(libs.firebase.firestore)
    // implementation(libs.firebase.app.check.play.integrity)

    // AWS S3 SDK for Cloudflare R2 (S3-compatible) - KEPT for reference but not used for uploads
    // implementation("com.amazonaws:aws-android-sdk-s3:2.72.0")
    // implementation("com.amazonaws:aws-android-sdk-core:2.72.0")

    // OkHttp for direct HTTP requests (bypasses AWS SDK chunked encoding)
    implementation("com.squareup.okhttp3:okhttp:4.12.0")

    implementation(libs.room.runtime)
    annotationProcessor(libs.room.compiler)

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}
