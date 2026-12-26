/*
 * Copyright (c) 2024. Christian Grach <christian.grach@cmgapps.com>
 *
 * SPDX-License-Identifier: Apache-2.0
 */

package com.cmgapps.gradle

import com.cmgapps.gradle.model.Package
import com.cmgapps.gradle.service.NetworkService
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.decodeFromStream
import org.gradle.testfixtures.ProjectBuilder
import org.hamcrest.MatcherAssert.assertThat
import org.hamcrest.Matchers.`is`
import org.hamcrest.Matchers.isA
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.RegisterExtension
import org.junit.jupiter.api.io.TempDir
import java.io.File
import java.nio.file.Path

class CheckNpmPackageActionShould {
    @JvmField
    @RegisterExtension
    internal val registry = TestRegistry("my_library" to "1.0.0")

    @TempDir
    lateinit var outputDir: Path

    private lateinit var action: CheckNpmPackageAction

    @BeforeEach
    fun setup() {
        val project = ProjectBuilder.builder().build()

        val networkService = registry.networkService(project)
        action =
            object : CheckNpmPackageAction() {
                override fun getParameters() =
                    object : Params {
                        override val dependencyName = project.objects.property(String::class.java).value("my_library")
                        override val dependencyVersion =
                            project.objects.property(String::class.java).value("1.0.0-alpha.1")
                        override val outputDirectory =
                            project.objects.directoryProperty().apply {
                                set(outputDir.toFile())
                            }
                        override val networkService =
                            project.objects
                                .property(NetworkService::class.java)
                                .value(networkService)
                    }
            }
    }

    @Test
    fun `execute action`() {
        action.execute()

        val content = File(outputDir.toFile(), "my_library.json").readText(Charsets.UTF_8)

        assertThat(
            content,
            `is`("""{"name":"my_library","currentVersion":"1.0.0-alpha.1","availableVersion":"1.0.0"}"""),
        )
    }

    @OptIn(ExperimentalSerializationApi::class)
    @Test
    fun `save Package model to file`() {
        action.execute()

        val content = Json.decodeFromStream<Package>(File(outputDir.toFile(), "my_library.json").inputStream())

        assertThat(content, isA(Package::class.java))
    }
}
