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

package com.debugyu.kongi.core.appcheck

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.AppCheckProviderFactory
import com.google.firebase.appcheck.FirebaseAppCheck
import dagger.hilt.android.qualifiers.ApplicationContext
import timber.log.Timber
import javax.inject.Inject

/**
 * Installs [providerFactory], the build type's App Check provider: Play Integrity in a release,
 * the debug provider in a debug build.
 *
 * A build without its `google-services.json`, such as a clone of the repository, starts no
 * Firebase and sends no request, so there is nothing to attest and the install is skipped.
 *
 * Tokens refresh on their own before they expire. That is passed in rather than left to the
 * one-argument install, which reads Firebase's data collection default from shared preferences on
 * the main thread. When no token can be had, Firebase sends the request with a placeholder token,
 * which the backend refuses only while it enforces App Check.
 */
internal class FirebaseAppCheckInstaller @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val providerFactory: AppCheckProviderFactory,
) : AppCheckInstaller {

    override fun install() {
        if (FirebaseApp.getApps(context).isEmpty()) {
            Timber.i("Firebase가 꺼진 빌드라서 앱 검증을 켜지 않아요")
            return
        }
        val refreshBeforeExpiry = true
        FirebaseAppCheck.getInstance()
            .installAppCheckProviderFactory(providerFactory, refreshBeforeExpiry)
        Timber.i("앱 검증을 켰어요")
    }
}
