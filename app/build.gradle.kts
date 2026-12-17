import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
}

// API key của nova.astrometry.net cho tab Khám phá. Mỗi người tự đặt trong local.properties
// (file này không đưa lên git):  ASTROMETRY_API_KEY=xxxxxxxx
val localProperties = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.exists()) file.inputStream().use { load(it) }
}
val astrometryApiKey: String = localProperties.getProperty("ASTROMETRY_API_KEY", "")

android {
    namespace = "com.example.astrodict"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.astrodict"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        buildConfigField("String", "ASTROMETRY_API_KEY", "\"$astrometryApiKey\"")
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }
    buildFeatures {
        buildConfig = true
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.room.runtime)
    annotationProcessor(libs.room.compiler)
    implementation(libs.activity.ktx)
    implementation(libs.appcompat)
    implementation(libs.constraintlayout)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)
}