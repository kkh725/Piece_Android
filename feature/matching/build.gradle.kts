plugins {
    id("piece.android.feature")
}

android {
    namespace = "com.puzzle.matching"
}

dependencies {
    implementation(projects.core.common)
    testImplementation(projects.core.testing)

    implementation(libs.lottie.compose)
    implementation(libs.coil.compose)
    implementation(libs.coil.network)
}
