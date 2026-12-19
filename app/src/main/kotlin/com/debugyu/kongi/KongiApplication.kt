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

package com.debugyu.kongi

import android.app.Application
import android.os.Build
import android.os.StrictMode
import android.os.strictmode.UntaggedSocketViolation
import com.debugyu.kongi.core.appcheck.AppCheckInstaller
import com.debugyu.kongi.core.crashreporting.CrashReportingTree
import com.debugyu.kongi.core.domain.AppInitializer
import dagger.hilt.android.HiltAndroidApp
import timber.log.Timber
import javax.inject.Inject

/**
 * The phone app's process entry point and the root of the Hilt graph.
 *
 * Debug builds plant a Logcat tree and turn on StrictMode before anything else runs, so disk or
 * network access on the main thread and leaked closeables show up from the first frame. Every
 * build plants [CrashReportingTree], which sends warnings and errors along with crash reports and
 * nothing to Logcat; whether reports leave the device is the user's choice in the settings.
 *
 * Startup work comes from the [AppInitializer] set that modules contribute, so this class never
 * lists it. Each initializer runs after logging is set up and after App Check is installed: an
 * initializer may reach Firebase at once, and that set runs in no fixed order.
 */
@HiltAndroidApp
internal class KongiApplication : Application() {

    @Inject
    lateinit var crashReportingTree: CrashReportingTree

    @Inject
    lateinit var appCheckInstaller: AppCheckInstaller

    @Inject
    lateinit var initializers: Set<@JvmSuppressWildcards AppInitializer>

    override fun onCreate() {
        super.onCreate()
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
            enableStrictMode()
        }
        Timber.plant(crashReportingTree)
        appCheckInstaller.install()
        initializers.forEach { it.initialize() }
        Timber.i("앱 프로세스를 시작했어요 (시작 작업 %d개)", initializers.size)
    }

    /**
     * Logs every violation instead of crashing, because system and library code can trip a
     * policy on some API levels. Our own violations are caught by reading Logcat during
     * emulator checks.
     *
     * From Android 9, untagged sockets are left out: the app opens none itself, and the Firebase
     * SDKs open theirs without a traffic stats tag, which would bury real violations.
     */
    private fun enableStrictMode() {
        StrictMode.setThreadPolicy(
            StrictMode.ThreadPolicy.Builder()
                .detectAll()
                .penaltyLog()
                .build(),
        )
        val vmPolicy = StrictMode.VmPolicy.Builder().detectAll()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            vmPolicy.penaltyListener({ it.run() }) { violation ->
                if (violation !is UntaggedSocketViolation) {
                    Timber.w(violation, "StrictMode VM 정책 위반이에요")
                }
            }
        } else {
            vmPolicy.penaltyLog()
        }
        StrictMode.setVmPolicy(vmPolicy.build())
    }
}
