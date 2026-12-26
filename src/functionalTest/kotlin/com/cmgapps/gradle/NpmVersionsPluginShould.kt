/*
 * Copyright (c) 2024. Christian Grach <christian.grach@cmgapps.com>
 *
 * SPDX-License-Identifier: Apache-2.0
 */

package com.cmgapps.gradle

import com.cmgapps.gradle.util.assertExpectedFiles
import com.cmgapps.gradle.util.createBuildRunner
import com.cmgapps.gradle.util.fixturesDir
import org.gradle.testkit.runner.TaskOutcome
import org.hamcrest.MatcherAssert.assertThat
import org.hamcrest.Matchers.`is`
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.RegisterExtension
import org.junit.jupiter.params.ParameterizedInvocationConstants
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments
import org.junit.jupiter.params.provider.Arguments.arguments
import org.junit.jupiter.params.provider.MethodSource
import java.util.stream.Stream

class NpmVersionsPluginShould {
    @JvmField
    @RegisterExtension
    val registry = TestRegistry("bootstrap" to "5.3.8", "kotlin" to "1.0.0")

    @ParameterizedTest(name = "${ParameterizedInvocationConstants.DISPLAY_NAME_PLACEHOLDER} - Gradle Version = {0}")
    @MethodSource("gradleVersions")
    fun `apply NpmVersions plugin to various Gradle versions`(version: String) {
        val fixturesDir = fixturesDir.resolve("report-npm-packages")
        val result =
            createBuildRunner(fixturesDir, registry.baseUrl)
                .apply {
                    if (version != LATEST_VERSION) {
                        withGradleVersion(version)
                    }
                }.build()

        assertThat(
            "Gradle version $version",
            result.task(":npmVersions")?.outcome,
            `is`(TaskOutcome.SUCCESS),
        )
    }

    @Test
    fun `report npm packages`() {
        val fixturesDir = fixturesDir.resolve("report-npm-packages")
        createBuildRunner(fixturesDir, registry.baseUrl).build()

        assertExpectedFiles(fixturesDir)
    }

    @Test
    fun `report all reports`() {
        val fixturesDir = fixturesDir.resolve("report-all-reports")
        createBuildRunner(fixturesDir, registry.baseUrl).build()

        assertExpectedFiles(fixturesDir)
    }

    companion object {
        @JvmStatic
        fun gradleVersions(): Stream<Arguments> =
            buildList {
                add(MINIMUM_GRADLE_VERSION)
                add(LATEST_VERSION)
                if (System.getenv("CI") == null) {
                    add("9.1.0")
                    add("9.2.0")
                    add("9.3.0")
                    add("9.4.0")
                    add("9.5.0")
                    add("9.6.0")
                    add("9.7.0")
                    add("9.8.0")
                }
            }.stream().map { arguments(it) }
    }
}

private const val LATEST_VERSION = "latest"
