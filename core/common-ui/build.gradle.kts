plugins {
    id("piece.android.library")
    id("piece.android.compose")
}

android {
    namespace = "com.puzzle.common.ui"
}

dependencies {
    implementation(libs.androidx.activity.compose)
}
