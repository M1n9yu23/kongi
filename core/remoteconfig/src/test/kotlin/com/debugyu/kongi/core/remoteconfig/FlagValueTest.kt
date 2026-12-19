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

package com.debugyu.kongi.core.remoteconfig

import assertk.assertThat
import assertk.assertions.isEqualTo
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigValue
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource

internal class FlagValueTest {

    @ParameterizedTest(name = "{0} from source {1} reads as {2}")
    @CsvSource(
        "true, ${FirebaseRemoteConfig.VALUE_SOURCE_REMOTE}, true",
        "false, ${FirebaseRemoteConfig.VALUE_SOURCE_REMOTE}, false",
        "maybe, ${FirebaseRemoteConfig.VALUE_SOURCE_REMOTE}, true",
        "false, ${FirebaseRemoteConfig.VALUE_SOURCE_DEFAULT}, true",
        "'', ${FirebaseRemoteConfig.VALUE_SOURCE_STATIC}, true",
    )
    fun asFlagValue(raw: String, source: Int, expected: Boolean) {
        val value = FakeValue(raw, source)

        assertThat(value.asFlagValue(FeatureFlag.CLOUD_BACKUP)).isEqualTo(expected)
    }

    private class FakeValue(private val raw: String, private val source: Int) :
        FirebaseRemoteConfigValue {
        override fun asLong(): Long = raw.toLong()
        override fun asDouble(): Double = raw.toDouble()
        override fun asString(): String = raw
        override fun asByteArray(): ByteArray = raw.toByteArray()
        override fun asBoolean(): Boolean = when (raw) {
            "true" -> true
            "false" -> false
            else -> throw IllegalArgumentException()
        }
        override fun getSource(): Int = source
    }
}
