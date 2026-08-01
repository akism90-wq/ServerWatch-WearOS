import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
}

val releaseSigningPropertiesFile =
    rootProject.file("release-signing.properties")

val releaseSigningProperties = Properties().apply {
    if (releaseSigningPropertiesFile.exists()) {
        releaseSigningPropertiesFile.inputStream().use(::load)
    }
}

val localPropertiesFile =
    rootProject.file("local.properties")

val localProperties = Properties().apply {
    if (localPropertiesFile.exists()) {
        localPropertiesFile.inputStream().use(::load)
    }
}

fun requireLocalProperty(name: String): String =
    localProperties.getProperty(name)
        ?: throw GradleException(
            "$name is missing from local.properties"
        )

android {
    namespace = "com.akism90.serverwatch"
    compileSdk {
        version = release(36) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        applicationId = "com.akism90.serverwatch"
        minSdk = 30
        targetSdk = 36
        versionCode = 8
        versionName = "0.7.0"

    }

    signingConfigs {
        create("release") {
            if (releaseSigningPropertiesFile.exists()) {
                storeFile = file(
                    releaseSigningProperties.getProperty("storeFile")
                )
                storePassword =
                    releaseSigningProperties.getProperty("storePassword")
                keyAlias =
                    releaseSigningProperties.getProperty("keyAlias")
                keyPassword =
                    releaseSigningProperties.getProperty("keyPassword")
            }
        }
    }

    buildTypes {

        debug {
            buildConfigField(
                "String",
                "SERVERWATCH_URL",
                "\"http://192.168.0.225:5189/status\""
            )

            buildConfigField(
                "String",
                "SERVERWATCH_API_KEY",
                "\"${requireLocalProperty("SERVERWATCH_DEBUG_API_KEY")}\""
            )
        }

        release {
            signingConfig = signingConfigs.getByName("release")

            buildConfigField(
                "String",
                "SERVERWATCH_URL",
                "\"https://grey-area.tail27a9c3.ts.net/serverwatch/status\""
            )

            buildConfigField(
                "String",
                "SERVERWATCH_API_KEY",
                "\"${requireLocalProperty("SERVERWATCH_RELEASE_API_KEY")}\""
            )

            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    useLibrary("wear-sdk")
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(platform(libs.compose.bom))
    implementation(libs.activity.compose)
    implementation(libs.compose.foundation)
    implementation(libs.compose.material3)
    implementation(libs.compose.ui.tooling)
    implementation(libs.core.splashscreen)
    implementation(libs.guava)
    implementation(libs.play.services.wearable)
    implementation(libs.protolayout)
    implementation(libs.protolayout.material3)
    implementation(libs.tiles)
    implementation(libs.tiles.tooling.preview)
    implementation(libs.ui)
    implementation(libs.ui.graphics)
    implementation(libs.ui.tooling.preview)
    implementation(libs.watchface.complications.data.source.ktx)
    implementation(libs.wear.tooling.preview)
    implementation("androidx.navigation:navigation-compose:2.9.0")
    implementation("androidx.wear.compose:compose-navigation:1.5.0")
    androidTestImplementation(platform(libs.compose.bom))
    androidTestImplementation(libs.ui.test.junit4)
    debugImplementation(libs.tiles.renderer)
    debugImplementation(libs.tiles.tooling)
    debugImplementation(libs.ui.test.manifest)
    debugImplementation(libs.ui.tooling)
    implementation(libs.kotlinx.serialization.json)

}
