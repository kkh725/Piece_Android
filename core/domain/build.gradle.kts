plugins {
    id("piece.kotlin.library")
    id("piece.kotlin.hilt")
}

dependencies {
    implementation(projects.core.common)
    testImplementation(projects.core.testing)

    implementation(libs.coroutines.core)
}
