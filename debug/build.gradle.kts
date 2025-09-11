plugins {
    id("piece.android.library")
    id("piece.android.compose")
}

android {
    namespace = "com.puzzle.debug"

    buildTypes {
        release { consumerProguardFiles("consumer-rules.pro") }
        getByName("qa") { consumerProguardFiles("consumer-rules.pro") }
    }

    buildFeatures {
        buildConfig = true
    }
}

dependencies {
    implementation(projects.core.designsystem)
    implementation(projects.core.commonUi)
    implementation(projects.core.analytics)
    implementation(projects.core.navigation)
}
