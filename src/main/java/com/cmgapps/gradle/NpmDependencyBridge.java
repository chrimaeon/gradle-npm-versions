/*
 * Copyright (c) 2026. Christian Grach <christian.grach@cmgapps.com>
 *
 * SPDX-License-Identifier: Apache-2.0
 */

package com.cmgapps.gradle;

import org.gradle.api.provider.Provider;
import org.jetbrains.kotlin.gradle.npm.ExtensionsKt;
import org.jetbrains.kotlin.gradle.plugin.KotlinSourceSet;

import java.util.List;

// Kotlin 2.5 exposes its internal source-set collector as public JVM methods.
final class NpmDependencyBridge {
    private NpmDependencyBridge() {
    }

    static Provider<List<NpmCoordinates>> declaredDependencies(KotlinSourceSet sourceSet) {
        //noinspection KotlinInternalInJava
        return ExtensionsKt.getNpmDependenciesCollector(sourceSet)
            .getNpmDependencies()
            .map(dependencies -> dependencies.stream()
                .map(dependency -> new NpmCoordinates(dependency.getName(), dependency.getVersion()))
                .toList());
    }
}
