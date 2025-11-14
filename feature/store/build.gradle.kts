import java.util.Properties

plugins {
    id("piece.android.feature")
}

android {
    namespace = "com.puzzle.store"

    defaultConfig {
        val localProperties = Properties()
        localProperties.load(project.rootProject.file("local.properties").bufferedReader())
        buildConfigField(
            type = "String",
            name = "PIECE_CHANNEL_TALK_URL",
            value = "\"${localProperties["PIECE_CHANNEL_TALK_URL"]}\""
        )
    }

    buildFeatures {
        buildConfig = true
    }
}

dependencies {
    implementation(projects.core.common)
    testImplementation(projects.core.testing)
    implementation(projects.core.billing)

    implementation(libs.compose.material3.adaptive)
}
