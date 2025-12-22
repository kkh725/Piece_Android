import java.util.Properties

plugins {
    id("piece.android.feature")
}

android {
    namespace = "com.puzzle.matching"

    defaultConfig {
        val localProperties = Properties()
        localProperties.load(project.rootProject.file("local.properties").bufferedReader())
        buildConfigField(
            type = "String",
            name = "PIECE_NOTICE_URL",
            value = "\"${localProperties["PIECE_NOTICE_URL"]}\""
        )
    }

    buildFeatures {
        buildConfig = true
    }
}

dependencies {
    implementation(projects.core.common)
    implementation(projects.core.billing)
    testImplementation(projects.core.testing)

    implementation(libs.lottie.compose)
    implementation(libs.coil.compose)
    implementation(libs.coil.network)
}
