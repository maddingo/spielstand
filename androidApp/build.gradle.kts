import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeCompiler)
}

dependencies {
    implementation(projects.shared)
    implementation(libs.androidx.activity.compose)
    implementation(libs.compose.foundation)
}

android {
    namespace = "no.maddin.spielstand.android"
    compileSdk = libs.versions.android.compileSdk.get().toInt()

    defaultConfig {
        applicationId = "no.maddin.spielstand"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        // The release workflow sets both from the git tag.
        versionCode = providers.gradleProperty("appVersionCode").orNull?.toInt() ?: 1
        versionName = providers.gradleProperty("appVersionName").orNull ?: "dev"
    }

    // A separate app, "Spielstand Dev", so it can be installed next to the released one.
    buildTypes.getByName("debug") { applicationIdSuffix = ".dev" }

    // Without a key, release builds still work but are unsigned.
    providers.environmentVariable("RELEASE_KEYSTORE_FILE").orNull?.let { keystore ->
        val password = providers.environmentVariable("RELEASE_KEYSTORE_PASSWORD").get()
        signingConfigs.create("release") {
            storeFile = file(keystore)
            storePassword = password
            keyAlias = "spielstand"
            keyPassword = password
        }
        buildTypes.getByName("release") { signingConfig = signingConfigs.getByName("release") }
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_11
    }
}
