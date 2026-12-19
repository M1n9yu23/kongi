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

package com.debugyu.kongi.core.remoteconfig.di

import android.content.Context
import com.debugyu.kongi.core.domain.AppInitializer
import com.debugyu.kongi.core.remoteconfig.FeatureFlags
import com.debugyu.kongi.core.remoteconfig.FirebaseRemoteValues
import com.debugyu.kongi.core.remoteconfig.InAppDefaults
import com.debugyu.kongi.core.remoteconfig.RemoteFeatureFlags
import com.debugyu.kongi.core.remoteconfig.RemoteValues
import com.google.firebase.FirebaseApp
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet

@Module
@InstallIn(SingletonComponent::class)
internal interface RemoteConfigModule {

    @Binds
    fun featureFlags(impl: RemoteFeatureFlags): FeatureFlags

    @Binds
    @IntoSet
    fun featureFlagsInitializer(impl: RemoteFeatureFlags): AppInitializer

    companion object {

        /**
         * Remote Config when Firebase started with the app, which needs the build's
         * `google-services.json`; otherwise the in-app defaults, so a clone of the repository
         * builds and runs without one.
         */
        @Provides
        fun remoteValues(@ApplicationContext context: Context): RemoteValues =
            if (FirebaseApp.getApps(context).isEmpty()) {
                InAppDefaults
            } else {
                FirebaseRemoteValues(FirebaseRemoteConfig.getInstance())
            }
    }
}
