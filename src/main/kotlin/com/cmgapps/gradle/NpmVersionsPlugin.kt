/*
 * Copyright (c) 2024. Christian Grach <christian.grach@cmgapps.com>
 *
 * SPDX-License-Identifier: Apache-2.0
 */

package com.cmgapps.gradle

import com.cmgapps.gradle.service.NetworkService
import io.ktor.http.HttpHeaders
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.plugins.ExtensionAware
import org.gradle.api.reporting.SingleFileReport
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import org.jetbrains.kotlin.gradle.plugin.KotlinCompilation
import org.jetbrains.kotlin.gradle.plugin.KotlinPlatformType
import org.jetbrains.kotlin.gradle.plugin.getKotlinPluginVersion
import org.semver4j.Semver

@Suppress("unused")
class NpmVersionsPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            val npmVersionsExtension = extensions.create("npmVersions", NpmVersionsExtension::class.java)

            val npmVersionReportsExtension =
                (npmVersionsExtension as ExtensionAware).extensions.create(
                    "reports",
                    NpmVersionsReportsExtension::class.java,
                )

            plugins.withId("org.jetbrains.kotlin.multiplatform") {
                val multiplatform = target.extensions.getByType(KotlinMultiplatformExtension::class.java)

                val serviceProvider =
                    gradle.sharedServices.registerIfAbsent("npmNetworkService", NetworkService::class.java) {
                        it.parameters.baseUrl.set(npmVersionsExtension.npmRegistryUrl)
                        it.parameters.additionalHeaders.put(HttpHeaders.Accept, "application/vnd.npm.install-v1+json")
                    }

                val taskProvider =
                    tasks.register(
                        "npmVersions",
                        NpmVersionTask::class.java,
                    ) { task ->
                        task.outputs.upToDateWhen { false }
                        task.group = "help"
                        task.outputDirectory.set(layout.buildDirectory.dir("intermediates/gradle-npm-version"))
                        task.networkService.set(serviceProvider)
                        task.usesService(serviceProvider)
                        task.reports.forEach { report ->
                            when (report.name) {
                                PLAIN_TEXT_REPORT_NAME -> report.configureReports(npmVersionReportsExtension.plainText)
                                JSON_REPORT_NAME -> report.configureReports(npmVersionReportsExtension.json)
                                HTML_REPORT_NAME -> report.configureReports(npmVersionReportsExtension.html)
                                XML_REPORT_NAME -> report.configureReports(npmVersionReportsExtension.xml)
                                else -> error("report configuration not provided")
                            }
                        }
                    }

                taskProvider.configure { task ->
                    multiplatform.targets.all { target ->
                        if (target.platformType != KotlinPlatformType.js) {
                            return@all
                        }

                        val compilation = target.compilations.getByName(KotlinCompilation.MAIN_COMPILATION_NAME)
                        val runtimeConfigurationName =
                            compilation.runtimeDependencyConfigurationName
                                ?: compilation.compileDependencyConfigurationName

                        val runtimeConfiguration = configurations.named(runtimeConfigurationName)

                        task.configurationToCheck(runtimeConfiguration)
                        if (Semver(project.getKotlinPluginVersion()) >= Semver("2.5.0")) {
                            task.sourceSetsToCheck(providers.provider { compilation.allKotlinSourceSets })
                        }
                    }
                }
            }
        }
    }

    private fun SingleFileReport.configureReports(reporter: Reporter) {
        required.set(reporter.enabled)
        outputLocation.set(reporter.outputFile)
    }
}
