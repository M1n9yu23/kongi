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

import android.util.Log
import timber.log.Timber
import java.io.PrintWriter
import java.io.StringWriter
import javax.inject.Inject

/**
 * Passes warnings and errors logged through Timber to the [CrashReporter]: each one joins the trail
 * of events sent with the next report, and an error with a throwable is reported as an error the
 * app recovered from. Lower levels stay on the device.
 *
 * Timber appends the throwable's stack trace, message included, to the line it hands a tree. The
 * trail gets the line without it and names only the throwable's class, because the message can
 * carry data the line was careful to leave out.
 */
class CrashReportingTree @Inject constructor(private val reporter: CrashReporter) : Timber.Tree() {

    override fun isLoggable(tag: String?, priority: Int): Boolean = priority >= Log.WARN

    override fun log(priority: Int, tag: String?, message: String, t: Throwable?) {
        val line = if (t == null) {
            message
        } else {
            listOf(message.withoutStackTraceOf(t), "(${t.javaClass.simpleName})")
                .filter { it.isNotEmpty() }
                .joinToString(" ")
        }
        reporter.log("${priority.levelLetter()}${tag?.let { "/$it" }.orEmpty()}: $line")
        if (t != null && priority >= Log.ERROR) reporter.recordNonFatal(t)
    }

    /**
     * The line as it was logged, before Timber appended the stack trace of [t]; empty when the
     * throwable was logged without a line. Only the first line is kept if the text does not end
     * with the stack trace as expected, since the rest may then hold it.
     */
    private fun String.withoutStackTraceOf(t: Throwable): String {
        val stackTrace = StringWriter().also { t.printStackTrace(PrintWriter(it)) }.toString()
        return if (endsWith(stackTrace)) {
            removeSuffix(stackTrace).removeSuffix("\n")
        } else {
            substringBefore('\n')
        }
    }

    private fun Int.levelLetter(): Char = when (this) {
        Log.WARN -> 'W'
        Log.ERROR -> 'E'
        else -> 'A'
    }
}
