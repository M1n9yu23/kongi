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

package com.debugyu.kongi.feature.postcard.impl.di

import com.debugyu.kongi.core.navigation.EntryInstaller
import com.debugyu.kongi.feature.postcard.impl.PostcardEntryInstaller
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet

/** Adds the screen that brings postcards to the app's navigation. */
@Module
@InstallIn(SingletonComponent::class)
internal interface PostcardNavigationModule {

    @Binds
    @IntoSet
    fun entryInstaller(installer: PostcardEntryInstaller): EntryInstaller
}
