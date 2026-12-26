/*
 * Copyright (c) 2024. Christian Grach <christian.grach@cmgapps.com>
 *
 * SPDX-License-Identifier: Apache-2.0
 */

package com.cmgapps.gradle.service

import com.cmgapps.gradle.model.NpmResponse
import kotlinx.serialization.json.Json
import org.gradle.api.GradleException
import org.gradle.api.provider.MapProperty
import org.gradle.api.provider.Property
import org.gradle.api.services.BuildService
import org.gradle.api.services.BuildServiceParameters
import org.slf4j.LoggerFactory
import java.net.URI
import java.net.URLEncoder
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.time.Duration

internal abstract class NetworkService : BuildService<NetworkService.Params> {
    private val logger = LoggerFactory.getLogger(this::class.java)
    private val json = Json { ignoreUnknownKeys = true }
    private val client by lazy {
        HttpClient
            .newBuilder()
            .followRedirects(HttpClient.Redirect.NORMAL)
            .connectTimeout(Duration.ofSeconds(15))
            .build()
    }

    fun getLatestVersion(packageName: String): NpmResponse {
        val registry = parameters.baseUrl.get().trimEnd('/')
        val uri = URI.create("$registry/${encodePackageName(packageName)}/latest")
        val request =
            HttpRequest
                .newBuilder(uri)
                .timeout(Duration.ofSeconds(30))
                .apply { parameters.additionalHeaders.get().forEach { (name, value) -> header(name, value) } }
                .build()

        val response = client.send(request, HttpResponse.BodyHandlers.ofString())
        logger.info("npm registry lookup for {} returned HTTP {}", packageName, response.statusCode())
        if (response.statusCode() !in 200..299) {
            throw GradleException("npm registry lookup for '$packageName' failed with HTTP ${response.statusCode()}")
        }
        return json.decodeFromString<NpmResponse>(response.body())
    }

    interface Params : BuildServiceParameters {
        val baseUrl: Property<String>
        val additionalHeaders: MapProperty<String, String>
    }
}

internal fun encodePackageName(name: String): String = URLEncoder.encode(name, Charsets.UTF_8).replace("+", "%20").replace("%40", "@")
