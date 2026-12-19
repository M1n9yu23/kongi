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

package com.debugyu.kongi.core.presentation

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isNotEqualTo
import org.junit.jupiter.api.Test

class UiTextTest {

    @Test
    fun stringResource_sameIdAndArgs_isEqual() {
        val first = UiText.StringResource(R.string.error_disk_full, listOf(3, "a"))
        val second = UiText.StringResource(R.string.error_disk_full, listOf(3, "a"))

        assertThat(first).isEqualTo(second)
        assertThat(first.hashCode()).isEqualTo(second.hashCode())
    }

    @Test
    fun stringResource_otherArgs_isNotEqual() {
        val first = UiText.StringResource(R.string.error_disk_full, listOf(3))
        val second = UiText.StringResource(R.string.error_disk_full, listOf(4))

        assertThat(first).isNotEqualTo(second)
    }

    @Test
    fun dynamicString_sameValue_isEqual() {
        assertThat(UiText.DynamicString("콩이")).isEqualTo(UiText.DynamicString("콩이"))
    }

    @Test
    fun pluralResource_sameIdCountAndArgs_isEqual() {
        val first = UiText.PluralResource(R.string.error_disk_full, 2, listOf(2))
        val second = UiText.PluralResource(R.string.error_disk_full, 2, listOf(2))

        assertThat(first).isEqualTo(second)
    }

    @Test
    fun pluralResource_otherCount_isNotEqual() {
        val first = UiText.PluralResource(R.string.error_disk_full, 1, listOf(2))
        val second = UiText.PluralResource(R.string.error_disk_full, 2, listOf(2))

        assertThat(first).isNotEqualTo(second)
    }
}
