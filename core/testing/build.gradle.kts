plugins {
    id("piece.android.library")
}

android {
    namespace = "com.puzzle.testing"
}

dependencies {
    implementation(projects.core.domain)
}
