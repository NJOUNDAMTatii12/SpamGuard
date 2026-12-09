plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.supptic.spamguard"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.supptic.spamguard"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    lint {
        // The Android Lint artifacts are large and fail to download reliably on
        // slow connections, which blocks `assembleRelease` / `build`. Lint can
        // still be run manually when the network allows it.
        checkReleaseBuilds = false
        abortOnError = false
    }
}

dependencies {
    implementation(libs.activity.ktx)
    implementation(libs.appcompat)
    implementation(libs.constraintlayout)
    implementation(libs.material)
    implementation("androidx.recyclerview:recyclerview:1.4.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel:2.8.7")
    implementation("androidx.lifecycle:lifecycle-livedata:2.8.7")
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
    implementation("com.google.code.gson:gson:2.10.1")
    testImplementation(libs.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)
}

// Lint's own artifacts (~100 MB) are very slow to download here and were blocking
// `gradlew build`. The optional `lint` tasks stay defined but are skipped; run
// them explicitly after removing this block if you need lint reporting.
tasks.configureEach {
    if (name.startsWith("lint")) {
        enabled = false
    }
}