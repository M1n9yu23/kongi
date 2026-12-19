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

/**
 * Puts Firebase App Check in front of the app's Firebase requests, so the backend can tell this
 * app apart from a script that copied its configuration out of the APK.
 *
 * The app calls [install] once while its process starts, before any other startup work can reach
 * Firebase: a request sent earlier carries no App Check token, and once the backend enforces App
 * Check it refuses that request.
 */
fun interface AppCheckInstaller {

    /** Installs the build's App Check provider. Called once per process, on the main thread. */
    fun install()
}
