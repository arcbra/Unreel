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
        // Identificador único de la app. Cámbialo ANTES de la primera versión pública si quieres otro:
        // después, cambiarlo hace que Android lo trate como una app distinta.
        applicationId = "com.unreel.app"
        minSdk = 26        // Android 8.0
        targetSdk = 35
        versionCode = 1
        versionName = "0.1.0"
    }

    // Clave de firma fija para las compilaciones de GitHub Actions (ver .github/workflows/build.yml).
    // Si no existe la variable UNREEL_KEYSTORE_PATH (por ejemplo en Android Studio), se usa la
    // clave de depuración normal. Ojo: un APK firmado con una clave no se puede instalar encima de
    // otro firmado con otra; habría que desinstalar primero.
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
