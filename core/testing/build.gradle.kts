plugins {
    id("piece.kotlin.library")
}

dependencies {
    implementation(projects.core.domain)

    implementation(libs.coroutines.core)
}
