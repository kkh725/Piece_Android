plugins {
    id("piece.android.feature")
}

android {
    namespace = "com.puzzle.pause"

    buildFeatures {
        buildConfig = true
    }
}

dependencies {
    implementation(projects.core.common)
}
