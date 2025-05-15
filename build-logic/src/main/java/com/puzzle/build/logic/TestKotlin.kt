package com.puzzle.build.logic

import gradle.kotlin.dsl.accessors._2fb5859a04200edaf14b854c40b2e363.testImplementation
import org.gradle.api.Project
import org.gradle.api.tasks.testing.Test
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.project
import org.gradle.kotlin.dsl.withType

internal fun Project.configureTest() {
    configureJUnit()
    val libs = extensions.libs
    dependencies {
        testImplementation(libs.findLibrary("junit4").get())
        testImplementation(libs.findLibrary("junit-jupiter").get())
        testImplementation(libs.findLibrary("coroutines-test").get())
        testImplementation(libs.findLibrary("mockk").get())
        testImplementation(project(":core:testing"))
    }
}

internal fun Project.configureJUnit() {
    tasks.withType<Test>().configureEach {
        useJUnitPlatform()
    }
}
