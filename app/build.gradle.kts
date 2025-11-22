plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    id("io.realm.kotlin")
    id ("com.google.gms.google-services")

}

android {
    namespace = "com.example.LocationTracker"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.LocationTracker"
        minSdk = 28
        targetSdk = 36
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
        compose = true
    }
    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.11"   // match Kotlin 1.9.22
    }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.10.00"))

    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.activity:activity-compose:1.9.0")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.6")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.4")
    implementation("androidx.appcompat:appcompat:1.7.1")

    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.material3:material3")

    implementation("io.realm.kotlin:library-base:1.13.0")

    // Google Auth
    implementation("com.google.android.gms:play-services-auth:20.7.0")

    // Firebase Auth
    implementation("com.google.firebase:firebase-auth:23.0.0")

    implementation("androidx.navigation:navigation-compose:2.7.2")

    implementation("androidx.work:work-runtime-ktx:2.9.0")

    implementation("com.google.maps.android:maps-compose:4.3.3")

    implementation("com.google.android.gms:play-services-maps:19.0.0")

    implementation("com.google.android.gms:play-services-location:21.2.0")
    implementation(libs.androidx.junit.ktx)
    testImplementation(kotlin("test"))

    implementation("com.airbnb.android:lottie-compose:6.2.0")



}