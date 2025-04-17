plugins {
    id("piece.android.library")
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.puzzle.navigation"

    buildTypes {
        release { consumerProguardFiles("consumer-rules.pro") }
        getByName("qa") { consumerProguardFiles("consumer-rules.pro") }
    }
}

dependencies {
    implementation(libs.androidx.navigation.ui)
    implementation(libs.kotlinx.serialization.json)
}
