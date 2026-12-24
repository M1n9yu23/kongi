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
import assertk.assertions.isEqualTo
import assertk.assertions.isNotNull
import assertk.assertions.isNull
import assertk.assertions.isTrue
import com.debugyu.kongi.core.domain.getOrNull
import com.debugyu.kongi.domain.habit.model.HabitDraft
import com.debugyu.kongi.domain.habit.model.HabitIcon
import com.debugyu.kongi.domain.habit.model.Schedule
import com.debugyu.kongi.domain.habit.repository.HabitRepository
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate
import javax.inject.Inject

/**
 * The habit repository through the app's real graph and its real `habit.db`: a binding the app
 * never requests is not checked at compile time, so this is where a missing one shows up.
 */
@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class HabitDataGraphTest {

    @get:Rule
    val hiltRule = HiltAndroidRule(this)

    @Inject
    lateinit var repository: HabitRepository

    @Before
    fun setUp() {
        hiltRule.inject()
    }

    @Test
    fun habitRepository_realGraph_writesToHabitDbAndCleansUp() = runTest {
        val draft = HabitDraft(
            name = "Graph test",
            icon = HabitIcon.BAMBOO,
            schedule = Schedule.Daily,
            dailyTarget = 1,
            reminderTimes = emptyList(),
        )

        val habit = repository.addHabit(draft, LocalDate.of(2026, 12, 10)).getOrNull()
        assertThat(habit).isNotNull()
        try {
            assertThat(repository.observeHabit(habit!!.id).first()).isEqualTo(habit)
            val context = InstrumentationRegistry.getInstrumentation().targetContext
            assertThat(context.getDatabasePath("habit.db").exists()).isTrue()
        } finally {
            habit?.let { repository.deleteHabit(it.id) }
        }
        assertThat(repository.observeHabit(habit!!.id).first()).isNull()
    }
}
