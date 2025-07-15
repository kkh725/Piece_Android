plugins {
    id("piece.android.feature")
}

android {
    namespace = "com.puzzle.profile"
}

dependencies {
    implementation(projects.core.common)

    implementation(libs.accompanist.permission)
    implementation(libs.coil.compose)
    implementation(libs.coil.network)
    implementation(libs.lottie.compose)
    implementation(libs.android.image.cropper)
    androidTestImplementation(libs.androidx.test.espresso.core)
}
