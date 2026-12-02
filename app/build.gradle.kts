import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

val bareGpsLocalProperties = Properties().apply {
    val localPropertiesFile = rootProject.file("local.properties")
    if (localPropertiesFile.isFile) localPropertiesFile.inputStream().use(::load)
}
val geoapifyApiKey = (
    providers.gradleProperty("geoapifyApiKey").orNull
        ?: providers.environmentVariable("GEOAPIFY_API_KEY").orNull
        ?: bareGpsLocalProperties.getProperty("geoapify.apiKey")
        ?: ""
    ).replace("\\", "\\\\").replace("\"", "\\\"")

android {
    namespace = "ie.baregps.worldwide"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "ie.baregps.worldwide"
        minSdk = 24
        targetSdk = 37
        // The Android port is initially targeting feature parity with the
        // released iOS specification: BareGPS Worldwide 2.0.1 (build 135).
        versionCode = 135
        versionName = "2.0.1"

        buildConfigField("String", "GEOAPIFY_API_KEY", "\"$geoapifyApiKey\"")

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
    buildFeatures {
        buildConfig = true
        compose = true
    }
    testOptions {
        unitTests.all {
            it.systemProperty("openbaremap.bundle", providers.gradleProperty("mapBundle").getOrElse(""))
        }
    }
    androidResources {
        noCompress += setOf("mbtiles", "pbf")
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material3.adaptive.navigation.suite)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.maplibre.android)
    testImplementation(libs.junit)
    testImplementation(libs.json)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.test.core)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
