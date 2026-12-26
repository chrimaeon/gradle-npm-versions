/*
 * Copyright (c) 2026. Christian Grach <christian.grach@cmgapps.com>
 *
 * SPDX-License-Identifier: Apache-2.0
 */

plugins {
    id("org.jetbrains.kotlin.multiplatform") version "2.5.0"
    id("com.cmgapps.npm.versions")
}

npmVersions {
    npmRegistryUrl.set(providers.gradleProperty("testRegistryUrl"))
    reports {
        plainText.enabled.set(true)
        json.enabled.set(true)
        xml.enabled.set(true)
        html.enabled.set(true)
    }
}

kotlin {
    js {
        browser()
    }

    sourceSets {
        named("jsMain") {
            dependencies {
                npm("bootstrap", "5.3.3")
                npm("kotlin", "1.0.0")
            }
        }
    }
}
