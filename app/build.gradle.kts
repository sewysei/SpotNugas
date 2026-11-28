plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.mpruy.spotnugas"
    compileSdk {
        version = release(37)
    }

    buildFeatures{
        viewBinding = true
    }

    defaultConfig {
        applicationId = "com.mpruy.spotnugas"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.core.ktx)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    implementation(libs.volley)
    implementation(libs.gson)
    implementation(libs.picasso)
    implementation(libs.androidx.viewpager2)
    implementation(libs.androidx.cardview)
}