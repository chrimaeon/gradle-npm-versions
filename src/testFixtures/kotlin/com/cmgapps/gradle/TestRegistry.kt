/*
 * Copyright (c) 2026. Christian Grach <christian.grach@cmgapps.com>
 *
 * SPDX-License-Identifier: Apache-2.0
 */

package com.cmgapps.gradle

import com.sun.net.httpserver.HttpServer
import org.junit.jupiter.api.extension.AfterEachCallback
import org.junit.jupiter.api.extension.BeforeEachCallback
import org.junit.jupiter.api.extension.ExtensionContext
import java.net.InetSocketAddress

class TestRegistry(
    vararg packages: Pair<String, String>,
) : BeforeEachCallback,
    AfterEachCallback {
    private val responses =
        packages.associate { (name, version) ->
            "/registry/$name/latest" to """{"name":"$name","version":"$version","extra":true}""".toByteArray()
        }
    private lateinit var server: HttpServer

    val baseUrl: String
        get() = "http://127.0.0.1:${server.address.port}/registry/"

    @Volatile
    var path: String? = null
        private set

    @Volatile
    var accept: String? = null
        private set

    override fun beforeEach(context: ExtensionContext) {
        server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/registry/") { exchange ->
            path = exchange.requestURI.rawPath
            accept = exchange.requestHeaders.getFirst("Accept")
            val body = responses[exchange.requestURI.path]
            if (body == null) {
                exchange.sendResponseHeaders(404, -1)
                exchange.close()
            } else {
                exchange.responseHeaders.set("Content-Type", "application/json")
                exchange.sendResponseHeaders(200, body.size.toLong())
                exchange.responseBody.use { it.write(body) }
            }
        }
        server.start()
    }

    override fun afterEach(context: ExtensionContext) {
        server.stop(0)
    }
}
