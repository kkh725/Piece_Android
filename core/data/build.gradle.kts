plugins {
    id("piece.android.library")
    id("piece.android.hilt")
}

android {
    namespace = "com.puzzle.data"
}

dependencies {
    implementation(projects.core.domain)
    implementation(projects.core.network)
    implementation(projects.core.datastore)
    implementation(projects.core.common)
    implementation(projects.core.billing)

    implementation(libs.androidx.exifinterface)
    implementation(libs.android.billingclient)
}
