/*
 * Copyright (c) 2026. Christian Grach <christian.grach@cmgapps.com>
 *
 * SPDX-License-Identifier: Apache-2.0
 */

package com.cmgapps.gradle

import com.cmgapps.gradle.service.NetworkService
import org.gradle.api.Project

internal fun TestRegistry.networkService(project: Project): NetworkService =
    project.gradle.sharedServices
        .registerIfAbsent("testRegistry", NetworkService::class.java) {
            it.parameters.baseUrl.set(baseUrl)
            it.parameters.additionalHeaders.put("Accept", "application/json")
        }.get()
