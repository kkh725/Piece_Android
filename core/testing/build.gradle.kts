plugins {
    id("piece.android.library")
}

android {
    namespace = "com.puzzle.testing"
}

dependencies {
    implementation(projects.core.domain)
    implementation(projects.core.data)
    implementation(projects.core.network)
    implementation(projects.core.datastore)
    implementation(projects.core.common)
    implementation(projects.core.commonUi)
}
