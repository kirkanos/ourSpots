plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.kirkanos.ourspots"
    compileSdk {
        version = release(37) {
            minorApiLevel = 2
        }
    }

    defaultConfig {
        applicationId = "com.kirkanos.ourspots"
        minSdk = 26
        targetSdk = 37
        // CI-Builds zaehlen mit der Pipeline-Nummer hoch, damit jede neue APK
        // sich ueber die vorherige installieren laesst; lokal bleibt es bei 1.
        val build = System.getenv("CI_PIPELINE_NUMBER")?.toIntOrNull() ?: 1
        versionCode = build
        versionName = "0.1.$build"
    }

    // Der Release-Schluessel liegt sops-verschluesselt in signing/ (siehe
    // docs/DEPLOY.md); die CI entschluesselt ihn und setzt die vier
    // Umgebungsvariablen. Ohne sie bleibt der Release-Build unsigniert - das
    // reicht fuer einen lokalen Testbau.
    val keystore = System.getenv("OURSPOTS_KEYSTORE")?.let(::file)?.takeIf { it.exists() }
    signingConfigs {
        if (keystore != null) {
            create("release") {
                storeFile = keystore
                storePassword = System.getenv("OURSPOTS_KEYSTORE_PASSWORD")
                keyAlias = System.getenv("OURSPOTS_KEY_ALIAS")
                keyPassword = System.getenv("OURSPOTS_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        debug {
            // Lokale API im Emulator: 10.0.2.2 ist dort der Alias fuer den Host-Rechner.
            buildConfigField("String", "API_BASE_URL", "\"http://10.0.2.2:3000/api/\"")
        }
        release {
            if (keystore != null) signingConfig = signingConfigs.getByName("release")
            isMinifyEnabled = false
            buildConfigField("String", "API_BASE_URL", "\"https://spots.kirkanos.net/api/\"")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.navigation.compose)
    debugImplementation(libs.androidx.ui.tooling)

    implementation(libs.retrofit.core)
    implementation(libs.retrofit.converter.kotlinx.serialization)
    implementation(libs.okhttp.core)
    implementation(libs.okhttp.logging.interceptor)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.kotlinx.coroutines.android)

    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)

    implementation(libs.osmdroid.android)
}
