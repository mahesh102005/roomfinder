plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.wd.roomfinderapp"
    compileSdk {
        version = release(36)
    }

    defaultConfig {
        applicationId = "com.wd.roomfinderapp"
        minSdk = 26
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
}

dependencies {
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)

    implementation("com.google.android.gms:play-services-maps:18.2.0")
    implementation("org.osmdroid:osmdroid-android:6.1.16")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")

    // Google Play Services Location
    implementation("com.google.android.gms:play-services-location:21.0.1")
// Google Maps
    implementation("com.google.android.gms:play-services-maps:18.2.0")
// Optional: For Places API (if needed)
    implementation("com.google.android.gms:play-services-places:17.0.0")
// Optional: For Directions API
    implementation("com.google.maps.android:android-maps-utils:3.8.0")
// CardView
    implementation("androidx.cardview:cardview:1.0.0")
// ConstraintLayout
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
}