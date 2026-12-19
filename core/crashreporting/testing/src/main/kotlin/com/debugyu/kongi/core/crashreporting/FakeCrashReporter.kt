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

/** A [CrashReporter] that keeps what it is given in memory. */
class FakeCrashReporter : CrashReporter {

    /** Every value [setCollectionEnabled] was called with, oldest first. */
    val collectionChanges = mutableListOf<Boolean>()

    /** Every line [log] was called with, oldest first. */
    val logs = mutableListOf<String>()

    /** Every throwable [recordNonFatal] was called with, oldest first. */
    val nonFatals = mutableListOf<Throwable>()

    override fun setCollectionEnabled(enabled: Boolean) {
        collectionChanges += enabled
    }

    override fun log(message: String) {
        logs += message
    }

    override fun recordNonFatal(throwable: Throwable) {
        nonFatals += throwable
    }
}
