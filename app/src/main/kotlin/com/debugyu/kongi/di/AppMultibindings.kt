/*
 * Copyright 2026 MinGyu
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.debugyu.kongi.di

import com.debugyu.kongi.core.domain.AppInitializer
import com.debugyu.kongi.core.navigation.EntryInstaller
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.Multibinds

/**
 * The sets this app consumes, declared here so the graph builds before any module contributes.
 *
 * Kept apart from the bindings so an end-to-end test that replaces those does not remove the
 * declarations with them.
 */
@Module
@InstallIn(SingletonComponent::class)
internal interface AppMultibindings {

    /** Startup work that data modules contribute, such as keeping the growth journal. */
    @Multibinds
    fun appInitializers(): Set<AppInitializer>

    /** The screens, one installer contributed by each screen module. */
    @Multibinds
    fun entryInstallers(): Set<EntryInstaller>
}
