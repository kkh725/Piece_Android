plugins {
    id("piece.kotlin.library")
    id("piece.kotlin.hilt")
}

dependencies {
    implementation(projects.core.common)

    implementation(libs.coroutines.core)
}
