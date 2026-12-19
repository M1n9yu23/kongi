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

package com.debugyu.kongi.core.crashreporting

import com.google.firebase.crashlytics.FirebaseCrashlytics
import timber.log.Timber

/** Reports through Firebase Crashlytics. */
internal class FirebaseCrashReporter(private val crashlytics: FirebaseCrashlytics) :
    CrashReporter {

    override fun setCollectionEnabled(enabled: Boolean) {
        crashlytics.setCrashlyticsCollectionEnabled(enabled)
        if (!enabled) crashlytics.deleteUnsentReports()
    }

    override fun log(message: String) {
        crashlytics.log(message)
    }

    override fun recordNonFatal(throwable: Throwable) {
        crashlytics.recordException(throwable.redacted())
    }
}

/** Reports nothing: the build has no Firebase configuration, so Crashlytics never started. */
internal object NoOpCrashReporter : CrashReporter {
    override fun setCollectionEnabled(enabled: Boolean) {
        Timber.i("Firebase 설정이 없는 빌드라 크래시 리포트를 보내지 않아요")
    }

    override fun log(message: String) = Unit

    override fun recordNonFatal(throwable: Throwable) = Unit
}
