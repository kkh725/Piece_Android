plugins {
    id("piece.android.feature")
}

android {
    namespace = "com.puzzle.profile"
}

dependencies {
    implementation(projects.core.common)

    implementation(libs.coil.compose)
    implementation(libs.coil.network)
    implementation(libs.lottie.compose)
    implementation("com.vanniktech:android-image-cropper:4.3.3")
}
