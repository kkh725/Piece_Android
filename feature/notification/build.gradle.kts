plugins {
    id("piece.android.feature")
}

android {
    namespace = "com.puzzle.notification"
}

dependencies {
    implementation(projects.core.common)
}
