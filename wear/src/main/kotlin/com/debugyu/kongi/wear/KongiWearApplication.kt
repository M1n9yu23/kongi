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

package com.debugyu.kongi.wear

import android.app.Application
import android.os.StrictMode
import com.debugyu.kongi.core.domain.AppInitializer
import dagger.hilt.android.HiltAndroidApp
import timber.log.Timber
import javax.inject.Inject

/**
 * Root of the watch app's dependency graph. Debug builds also log through Timber and report
 * StrictMode violations to Logcat.
 *
 * Startup work comes from the [AppInitializer] set that modules contribute, as in the phone app.
 */
@HiltAndroidApp
internal class KongiWearApplication : Application() {

    @Inject
    lateinit var initializers: Set<@JvmSuppressWildcards AppInitializer>

    override fun onCreate() {
        super.onCreate()
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
            enableStrictMode()
        }
        initializers.forEach { it.initialize() }
        Timber.i("워치 앱 프로세스를 시작했어요 (시작 작업 %d개)", initializers.size)
    }

    /**
     * Logs every violation instead of crashing, because system and library code can trip a
     * policy on some API levels. Our own violations are caught by reading Logcat during
     * emulator checks.
     */
    private fun enableStrictMode() {
        StrictMode.setThreadPolicy(
            StrictMode.ThreadPolicy.Builder()
                .detectAll()
                .penaltyLog()
                .build(),
        )
        StrictMode.setVmPolicy(
            StrictMode.VmPolicy.Builder()
                .detectAll()
                .penaltyLog()
                .build(),
        )
    }
}
