import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.unreel.app"
    compileSdk = 35

    defaultConfig {
        // Unique app identifier. Change it BEFORE the first public release if you want another one:
        // changing it afterwards makes Android treat it as a different app.
        applicationId = "com.unreel.app"
        minSdk = 26        // Android 8.0
        targetSdk = 35
        versionCode = 1
        versionName = "0.1.0"
    }

    // Fixed signing key for GitHub Actions builds (see .github/workflows/build.yml).
    // If UNREEL_KEYSTORE_PATH is not set (e.g. in Android Studio), the normal debug key is used.
    // Note: an APK signed with one key can't be installed over one signed with another key;
    // you would have to uninstall first.
    val keystorePath: String? = System.getenv("UNREEL_KEYSTORE_PATH")
    signingConfigs {
        if (keystorePath != null) {
            create("dev") {
                storeFile = file(keystorePath)
                storePassword = System.getenv("UNREEL_KEYSTORE_PASSWORD")
                keyAlias = System.getenv("UNREEL_KEY_ALIAS")
                keyPassword = System.getenv("UNREEL_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        debug {
            if (keystorePath != null) {
                signingConfig = signingConfigs.getByName("dev")
            }
        }
        release {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui.tooling.preview)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
