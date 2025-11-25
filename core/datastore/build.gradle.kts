plugins {
    id("piece.android.library")
    id("piece.android.hilt")
    alias(libs.plugins.protobuf)
}

android {
    namespace = "com.puzzle.datastore"

    buildTypes {
        release { consumerProguardFiles("consumer-rules.pro") }
        getByName("qa") { consumerProguardFiles("consumer-rules.pro") }
    }
}

protobuf {
    protoc {
        artifact = libs.protobuf.protoc.get().toString()
    }
    generateProtoTasks {
        all().forEach { task ->
            task.builtins {
                task.builtins {
                    create("java") {
                        option("lite")
                    }
                    create("kotlin")
                }
            }
        }
    }
}

dependencies {
    implementation(projects.core.domain)

    implementation(libs.androidx.datastore.preferences)
    implementation(libs.androidx.datastore.core)
    implementation(libs.protobuf.kotlin.lite)
}
