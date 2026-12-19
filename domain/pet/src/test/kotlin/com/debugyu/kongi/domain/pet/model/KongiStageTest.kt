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

package com.debugyu.kongi.domain.pet.model

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource

internal class KongiStageTest {

    @ParameterizedTest(name = "{0} leaves -> {1}")
    @CsvSource(
        "-1, Newborn",
        "0, Newborn",
        "6, Newborn",
        "7, Baby",
        "29, Baby",
        "30, Little",
        "89, Little",
        "90, Young",
        "199, Young",
        "200, Grown",
        "100000, Grown",
    )
    fun forBambooLeaves_aroundEachThreshold_returnsHighestReachedStage(
        bambooLeaves: Int,
        expected: KongiStage,
    ) {
        assertThat(KongiStage.forBambooLeaves(bambooLeaves)).isEqualTo(expected)
    }

    @Test
    fun requiredBambooLeaves_inStageOrder_strictlyIncreaseFromZero() {
        val thresholds = KongiStage.entries.map { it.requiredBambooLeaves }

        assertThat(thresholds).isEqualTo(listOf(0, 7, 30, 90, 200))
    }

    @Test
    fun next_eachStage_isTheFollowingOneAndNullAfterGrown() {
        assertThat(KongiStage.Newborn.next).isEqualTo(KongiStage.Baby)
        assertThat(KongiStage.Young.next).isEqualTo(KongiStage.Grown)
        assertThat(KongiStage.Grown.next).isNull()
    }
}
