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

package com.debugyu.kongi.core.crashreporting.di

import android.content.Context
import com.debugyu.kongi.core.crashreporting.CrashReporter
import com.debugyu.kongi.core.crashreporting.FirebaseCrashReporter
import com.debugyu.kongi.core.crashreporting.NoOpCrashReporter
import com.google.firebase.FirebaseApp
import com.google.firebase.crashlytics.FirebaseCrashlytics
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object CrashReportingModule {

    /**
     * Crashlytics when Firebase started with the app, which needs the build's
     * `google-services.json`; otherwise a reporter that does nothing, so a clone of the repository
     * builds and runs without one.
     */
    @Provides
    @Singleton
    fun crashReporter(@ApplicationContext context: Context): CrashReporter =
        if (FirebaseApp.getApps(context).isEmpty()) {
            NoOpCrashReporter
        } else {
            FirebaseCrashReporter(FirebaseCrashlytics.getInstance())
        }
}
