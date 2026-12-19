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

package com.debugyu.kongi

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import assertk.assertThat
import assertk.assertions.isNotEmpty
import assertk.assertions.isTrue
import com.debugyu.kongi.core.domain.AppInitializer
import com.debugyu.kongi.domain.pet.repository.PetRepository
import com.debugyu.kongi.domain.pet.usecase.ObserveKongiGrowthUseCase
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import javax.inject.Inject

/**
 * The pet bindings through the app's real graph: the repository over the real `pet.db`, the
 * growth use case that reads both databases, and the startup work the module contributes.
 */
@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class PetDataGraphTest {

    @get:Rule
    val hiltRule = HiltAndroidRule(this)

    @Inject
    lateinit var repository: PetRepository

    @Inject
    lateinit var observeGrowth: ObserveKongiGrowthUseCase

    @Inject
    lateinit var initializers: Set<@JvmSuppressWildcards AppInitializer>

    @Before
    fun setUp() {
        hiltRule.inject()
    }

    @Test
    fun petBindings_realGraph_readFromPetDbAndContributeStartupWork() = runTest {
        repository.observeMilestones().first()
        observeGrowth().first()

        val context = InstrumentationRegistry.getInstrumentation().targetContext
        assertThat(context.getDatabasePath("pet.db").exists()).isTrue()
        assertThat(initializers).isNotEmpty()
    }
}
