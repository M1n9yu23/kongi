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

/**
 * Sends reports of crashes, and of errors the app recovered from, off the device so they can be
 * fixed.
 *
 * Nothing is sent while collection is off, and collection stays off from install until
 * [setCollectionEnabled] first turns it on. The choice is kept across restarts, so a crash early in
 * the next start follows it too. A build without a Firebase configuration file reports nothing.
 */
interface CrashReporter {

    /**
     * Starts or stops sending reports. Stopping also deletes the reports of crashes that happened
     * while collection was off and were never sent.
     */
    fun setCollectionEnabled(enabled: Boolean)

    /**
     * Adds [message] to the trail of recent events that goes with the next report. The message
     * leaves the device as it is, so it must not hold anything the user wrote.
     */
    fun log(message: String)

    /**
     * Reports [throwable] as an error the app recovered from. Only the classes and stack traces of
     * it and its causes leave the device, not their messages: a library's message can carry data,
     * such as the SQL that failed or the JSON that could not be read.
     */
    fun recordNonFatal(throwable: Throwable)
}
