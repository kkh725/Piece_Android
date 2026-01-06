import java.util.Properties

plugins {
    id("piece.android.application")
    id("piece.android.compose")
    alias(libs.plugins.firebase.crashlytics)
    alias(libs.plugins.google.services)
    alias(libs.plugins.baselineprofile)
    alias(libs.plugins.oss.licenses)
}

android {
    namespace = "com.puzzle.piece"

    defaultConfig {
        versionCode = 28
        versionName = "1.0.27"
        targetSdk = 35

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        val localProperties = Properties()
        localProperties.load(project.rootProject.file("local.properties").bufferedReader())
        manifestPlaceholders["KAKAO_APP_KEY"] = localProperties["KAKAO_APP_KEY"] as String
        buildConfigField("String", "KAKAO_APP_KEY", "\"${localProperties["KAKAO_APP_KEY"]}\"")
    }

    signingConfigs {
        val keystoreProperties = Properties()
        keystoreProperties.load(
            project.rootProject.file("keystore.properties").bufferedReader()
        )
        getByName("debug") {
            storeFile = file(keystoreProperties["STORE_FILE_PATH"] as String)
            storePassword = keystoreProperties["STORE_PASSWORD"] as String
            keyAlias = keystoreProperties["KEY_ALIAS_DEBUG"] as String
            keyPassword = keystoreProperties["KEY_PASSWORD_DEBUG"] as String
        }
        create("release") {
            storeFile = file(keystoreProperties["STORE_FILE_PATH"] as String)
            storePassword = keystoreProperties["STORE_PASSWORD"] as String
            keyAlias = keystoreProperties["KEY_ALIAS_RELEASE"] as String
            keyPassword = keystoreProperties["KEY_PASSWORD_RELEASE"] as String
        }
    }

    buildTypes {
        debug { manifestPlaceholders["appName"] = "@string/app_name_debug" }
        release {
            signingConfig = signingConfigs.getByName("release")
            isMinifyEnabled = true
            isShrinkResources = true
            manifestPlaceholders["appName"] = "@string/app_name_release"
        }
        getByName("qa") {
            initWith(getByName("release"))
            signingConfig = signingConfigs.getByName("release")
            manifestPlaceholders["appName"] = "@string/app_name_qa"
        }
    }

    buildFeatures {
        buildConfig = true
    }
}

baselineProfile {
    dexLayoutOptimization = true
}

dependencies {
    implementation(projects.presentation)
    implementation(projects.core.data)
    implementation(projects.core.domain)
    implementation(projects.core.common)
    implementation(projects.debug)
    baselineProfile(projects.benchmarks)

    implementation(libs.kakao.user)
    implementation(libs.firebase.messaging)
    implementation(libs.androidx.profileinstaller)
    implementation(libs.google.oss.licenses)
}
