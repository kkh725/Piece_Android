import java.util.Properties

plugins {
    id("piece.android.feature")
}

android {
    namespace = "com.puzzle.presentation"

    defaultConfig {
        val localProperties = Properties()
        localProperties.load(project.rootProject.file("local.properties").bufferedReader())
        buildConfigField(
            type = "String",
            name = "PIECE_MARKET_URL",
            value = "\"${localProperties["PIECE_MARKET_URL"]}\"",
        )
        buildConfigField(
            type = "String",
            name = "PIECE_CHANNEL_TALK_URL",
            value = "\"${localProperties["PIECE_CHANNEL_TALK_URL"]}\"",
        )
    }

    buildFeatures {
        buildConfig = true
    }
}

dependencies {
    implementation(projects.feature.onboarding)
    implementation(projects.feature.auth)
    implementation(projects.feature.setting)
    implementation(projects.feature.matching)
    implementation(projects.feature.profile)
    implementation(projects.feature.notification)
    implementation(projects.feature.store)

    implementation(projects.core.common)
    implementation(projects.debug)

    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.navigation.ui)
}
