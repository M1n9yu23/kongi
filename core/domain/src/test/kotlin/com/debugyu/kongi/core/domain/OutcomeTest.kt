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

package com.debugyu.kongi.core.domain

import assertk.assertThat
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import org.junit.jupiter.api.Test

internal class OutcomeTest {

    private val success: Outcome<Int, DataError.Local> = Outcome.Success(2)
    private val failure: Outcome<Int, DataError.Local> = Outcome.Failure(DataError.Local.DISK_FULL)

    @Test
    fun map_success_transformsValue() {
        assertThat(success.map { it * 10 }).isEqualTo(Outcome.Success(20))
    }

    @Test
    fun map_failure_keepsErrorWithoutCallingTransform() {
        val result = failure.map { error("transform must not run") }

        assertThat(result).isEqualTo(Outcome.Failure(DataError.Local.DISK_FULL))
    }

    @Test
    fun flatMap_success_returnsSecondStep() {
        val result = success.flatMap { Outcome.Failure(DataError.Local.UNKNOWN) }

        assertThat(result).isEqualTo(Outcome.Failure(DataError.Local.UNKNOWN))
    }

    @Test
    fun flatMap_failure_skipsSecondStep() {
        val result = failure.flatMap<Int, DataError.Local, Int> { error("step must not run") }

        assertThat(result).isEqualTo(Outcome.Failure(DataError.Local.DISK_FULL))
    }

    @Test
    fun mapError_failure_translatesError() {
        val result = failure.mapError { TestError.STORAGE }

        assertThat(result).isEqualTo(Outcome.Failure(TestError.STORAGE))
    }

    @Test
    fun mapError_success_keepsValue() {
        assertThat(success.mapError { TestError.STORAGE }).isEqualTo(Outcome.Success(2))
    }

    @Test
    fun fold_eachBranch_returnsItsValue() {
        assertThat(success.fold(onSuccess = { "ok $it" }, onFailure = { "fail" })).isEqualTo("ok 2")
        assertThat(failure.fold(onSuccess = { "ok" }, onFailure = { it.name }))
            .isEqualTo("DISK_FULL")
    }

    @Test
    fun getOrNull_eachBranch_returnsValueOrNull() {
        assertThat(success.getOrNull()).isEqualTo(2)
        assertThat(failure.getOrNull()).isNull()
    }

    @Test
    fun onSuccess_success_runsActionAndReturnsSameOutcome() {
        val seen = mutableListOf<Int>()

        val result = success.onSuccess { seen += it }

        assertThat(seen).isEqualTo(listOf(2))
        assertThat(result).isEqualTo(success)
    }

    @Test
    fun onSuccess_failure_doesNotRunAction() {
        val seen = mutableListOf<Int>()

        failure.onSuccess { seen += it }

        assertThat(seen).isEmpty()
    }

    @Test
    fun onFailure_failure_runsActionAndReturnsSameOutcome() {
        val seen = mutableListOf<DataError.Local>()

        val result = failure.onFailure { seen += it }

        assertThat(seen).isEqualTo(listOf(DataError.Local.DISK_FULL))
        assertThat(result).isEqualTo(failure)
    }

    @Test
    fun onFailure_success_doesNotRunAction() {
        val seen = mutableListOf<DataError.Local>()

        success.onFailure { seen += it }

        assertThat(seen).isEmpty()
    }

    @Test
    fun asEmptyOutcome_eachBranch_dropsValueKeepsError() {
        assertThat(success.asEmptyOutcome()).isEqualTo(Outcome.Success(Unit))
        assertThat(failure.asEmptyOutcome())
            .isEqualTo(Outcome.Failure(DataError.Local.DISK_FULL))
    }

    private enum class TestError : RootError { STORAGE }
}
