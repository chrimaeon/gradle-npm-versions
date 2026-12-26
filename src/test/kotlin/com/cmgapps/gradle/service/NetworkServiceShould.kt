/*
 * Copyright (c) 2024. Christian Grach <christian.grach@cmgapps.com>
 *
 * SPDX-License-Identifier: Apache-2.0
 */

package com.cmgapps.gradle.service

import com.cmgapps.gradle.TestRegistry
import com.cmgapps.gradle.model.NpmResponse
import com.cmgapps.gradle.networkService
import org.gradle.api.GradleException
import org.gradle.testfixtures.ProjectBuilder
import org.hamcrest.MatcherAssert.assertThat
import org.hamcrest.Matchers.containsString
import org.hamcrest.Matchers.`is`
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.RegisterExtension

class NetworkServiceShould {
    @JvmField
    @RegisterExtension
    internal val registry = TestRegistry("@scope/pkg" to "1.0.0")

    @Test
    fun `preserve registry path and headers for scoped packages`() {
        val service = registry.networkService(ProjectBuilder.builder().build())

        val response = service.getLatestVersion("@scope/pkg")

        assertThat(response, `is`(NpmResponse("@scope/pkg", "1.0.0")))
        assertThat(registry.path, `is`("/registry/@scope%2Fpkg/latest"))
        assertThat(registry.accept, `is`("application/json"))
    }

    @Test
    fun `report package name and status for failed lookups`() {
        val service = registry.networkService(ProjectBuilder.builder().build())

        val failure = assertThrows<GradleException> { service.getLatestVersion("missing") }
        assertThat(failure.message, containsString("'missing' failed with HTTP 404"))
    }
}
