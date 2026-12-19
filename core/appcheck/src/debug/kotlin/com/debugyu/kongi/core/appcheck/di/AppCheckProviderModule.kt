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

package com.debugyu.kongi.core.appcheck.di

import com.google.firebase.appcheck.AppCheckProviderFactory
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/**
 * The debug provider, because Play Integrity vouches only for a copy installed from Google Play,
 * and a debug build on an emulator is neither.
 *
 * On its first start after install the app makes up a debug secret and writes it to Logcat. The
 * development project accepts the app's requests once that secret is added to its App Check
 * debug tokens; clearing the app's data makes a new one.
 */
@Module
@InstallIn(SingletonComponent::class)
internal object AppCheckProviderModule {

    @Provides
    fun appCheckProviderFactory(): AppCheckProviderFactory =
        DebugAppCheckProviderFactory.getInstance()
}
