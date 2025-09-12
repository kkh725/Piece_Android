plugins {
    id("piece.android.library")
    id("piece.android.compose")
}

android {
    namespace = "com.puzzle.common.ui"

    buildTypes {
        release { consumerProguardFiles("consumer-rules.pro") }
        getByName("qa") { consumerProguardFiles("consumer-rules.pro") }
    }

    buildFeatures {
        buildConfig = true
    }
}
