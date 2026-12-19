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

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isInstanceOf
import assertk.assertions.isNotNull
import assertk.assertions.isNull
import assertk.assertions.prop
import org.junit.jupiter.api.Test
import java.io.IOException

internal class RedactedThrowableTest {

    @Test
    fun redacted_keepsTheClassAndStackTraceButNotTheMessage() {
        val original = IllegalStateException("UNIQUE constraint failed: Read 30 pages")

        val redacted = original.redacted()

        assertThat(redacted.message).isEqualTo("java.lang.IllegalStateException")
        assertThat(redacted.originalClassName).isEqualTo("java.lang.IllegalStateException")
        assertThat(redacted.stackTrace.toList()).isEqualTo(original.stackTrace.toList())
        assertThat(redacted.cause).isNull()
    }

    @Test
    fun redacted_redactsEveryCause() {
        val root = IOException("disk full at /data/user/0/secret")
        val original = RuntimeException("wrapped: ${root.message}", root)

        val cause = original.redacted().cause

        assertThat(cause).isNotNull().isInstanceOf<RedactedThrowable>()
            .prop(RedactedThrowable::originalClassName).isEqualTo("java.io.IOException")
        assertThat(cause?.message).isEqualTo("java.io.IOException")
        assertThat(cause?.stackTrace?.toList()).isEqualTo(root.stackTrace.toList())
    }

    @Test
    fun redacted_causeLoop_endsTheChain() {
        val first = RuntimeException("first")
        val second = RuntimeException("second", first)
        first.initCause(second)

        val redacted = first.redacted()

        assertThat(redacted.cause?.cause).isNull()
    }
}
