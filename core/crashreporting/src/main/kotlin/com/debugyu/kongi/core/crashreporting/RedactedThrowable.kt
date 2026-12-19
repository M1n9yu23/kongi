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

import java.util.Collections
import java.util.IdentityHashMap

/**
 * Stands in for a throwable in a report: it keeps the stack trace and names the original class in
 * its message, and drops the original message.
 *
 * @property originalClassName the fully qualified class name of the throwable it replaces.
 */
internal class RedactedThrowable(val originalClassName: String, cause: RedactedThrowable?) :
    Throwable(originalClassName, cause)

/**
 * A copy of this throwable and its chain of causes with every message dropped, so that a report
 * holds only classes and stack traces. Suppressed throwables are left out, and a cause that
 * appears a second time in the chain ends it.
 */
internal fun Throwable.redacted(): RedactedThrowable {
    val seen = Collections.newSetFromMap(IdentityHashMap<Throwable, Boolean>())
    val chain = generateSequence(this) { it.cause }.takeWhile { seen.add(it) }.toList()
    val innermost = chain.last().redactedWith(cause = null)
    return chain.dropLast(1).foldRight(innermost) { next, cause -> next.redactedWith(cause) }
}

private fun Throwable.redactedWith(cause: RedactedThrowable?): RedactedThrowable =
    RedactedThrowable(javaClass.name, cause).also { it.stackTrace = stackTrace }
