plugins {
    alias(libs.plugins.baselineprofile)
    alias(libs.plugins.android.test)
}

android {
    namespace = "com.puzzle.benchmarks"
    compileSdk = 35

    defaultConfig {
        minSdk = 28
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    targetProjectPath = ":app"
}

baselineProfile {
    useConnectedDevices = true
}

dependencies {
    implementation(libs.androidx.junit)
    implementation(libs.androidx.test.espresso.core)
    implementation(libs.androidx.uiautomator)
    implementation(libs.androidx.benchmark.macro.junit4)
}

androidComponents {
    onVariants { variants ->
        val artifactsLoader = variants.artifacts.getBuiltArtifactsLoader()
        variants.instrumentationRunnerArguments.put(
            "targetAppId",
            variants.testedApks.map { artifactsLoader.load(it)?.applicationId!! }
        )
    }
}
