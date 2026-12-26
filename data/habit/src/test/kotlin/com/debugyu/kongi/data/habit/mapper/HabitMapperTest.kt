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

package com.debugyu.kongi.data.habit.mapper

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isNotEqualTo
import assertk.assertions.isNull
import assertk.assertions.matches
import com.debugyu.kongi.data.habit.entity.HabitEntity
import com.debugyu.kongi.domain.habit.model.Habit
import com.debugyu.kongi.domain.habit.model.HabitDraft
import com.debugyu.kongi.domain.habit.model.HabitIcon
import com.debugyu.kongi.domain.habit.model.HabitId
import com.debugyu.kongi.domain.habit.model.Schedule
import org.junit.jupiter.api.Test
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime

internal class HabitMapperTest {

    @Test
    fun toEntity_daily_storesNoDays() {
        assertThat(habit(Schedule.Daily).toEntity(STORED, UPDATED_AT).scheduleDays).isNull()
    }

    @Test
    fun toEntity_weekly_setsOneBitPerDayFromMonday() {
        val schedule = Schedule.Weekly(
            setOf(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.SUNDAY),
        )

        assertThat(habit(schedule).toEntity(STORED, UPDATED_AT).scheduleDays).isEqualTo(0b1000101)
    }

    @Test
    fun roundTrip_everySchedule_readsBackUnchanged() {
        val schedules = listOf(
            Schedule.Daily,
            Schedule.Weekly(setOf(DayOfWeek.SATURDAY)),
            Schedule.Weekly(DayOfWeek.entries.toSet()),
            Schedule.TimesPerWeek(1),
            Schedule.TimesPerWeek(7),
        )

        for (schedule in schedules) {
            val original = habit(schedule)
            assertThat(original.toEntity(STORED, UPDATED_AT).toHabit()).isEqualTo(original)
        }
    }

    @Test
    fun roundTrip_everyIcon_readsBackUnchanged() {
        for (icon in HabitIcon.entries) {
            val original = habit().copy(icon = icon)
            assertThat(original.toEntity(STORED, UPDATED_AT).toHabit()).isEqualTo(original)
        }
    }

    @Test
    fun toEntity_keepsTheStoredCreationTimePositionAndSyncId() {
        val entity = habit().toEntity(STORED, UPDATED_AT)

        assertThat(entity.createdAt).isEqualTo(CREATED_AT)
        assertThat(entity.position).isEqualTo(POSITION)
        assertThat(entity.syncId).isEqualTo(SYNC_ID)
        assertThat(entity.updatedAt).isEqualTo(UPDATED_AT)
    }

    @Test
    fun toHabit_unknownIconName_fallsBackToBamboo() {
        val entity = habit().toEntity(STORED, UPDATED_AT).copy(icon = "ROCKET")

        assertThat(entity.toHabit().icon).isEqualTo(HabitIcon.BAMBOO)
    }

    @Test
    fun toNewEntity_draft_isUnarchivedWithoutIdAndChangedWhenMade() {
        val draft = HabitDraft(
            name = "Read",
            icon = HabitIcon.BOOK,
            schedule = Schedule.Daily,
            dailyTarget = 2,
            reminderTimes = listOf(LocalTime.of(21, 0)),
        )

        val entity = draft.toNewEntity(CREATED_ON, CREATED_AT, POSITION)

        assertThat(entity).isEqualTo(
            HabitEntity(
                id = 0,
                name = "Read",
                icon = "BOOK",
                scheduleDays = null,
                timesPerWeek = null,
                dailyTarget = 2,
                reminderTimes = listOf(LocalTime.of(21, 0)),
                archived = false,
                createdOn = CREATED_ON,
                createdAt = CREATED_AT,
                position = POSITION,
                syncId = entity.syncId,
                updatedAt = CREATED_AT,
                pending = true,
                deleted = false,
            ),
        )
    }

    @Test
    fun toNewEntity_twoDrafts_getDifferentSyncIdsOf32HexDigits() {
        val draft =
            HabitDraft("Read", HabitIcon.BOOK, Schedule.Daily, 1, reminderTimes = emptyList())

        val first = draft.toNewEntity(CREATED_ON, CREATED_AT, POSITION).syncId
        val second = draft.toNewEntity(CREATED_ON, CREATED_AT, POSITION).syncId

        assertThat(first).isNotEqualTo(second)
        assertThat(first).matches(Regex("[0-9a-f]{32}"))
    }

    private fun habit(schedule: Schedule = Schedule.Daily): Habit = Habit(
        id = HabitId(7),
        name = "Stretch",
        icon = HabitIcon.STRETCH,
        schedule = schedule,
        dailyTarget = 3,
        reminderTimes = listOf(LocalTime.of(7, 30)),
        archived = true,
        createdOn = CREATED_ON,
    )

    private companion object {
        val CREATED_ON: LocalDate = LocalDate.of(2026, 12, 1)
        val CREATED_AT: Instant = Instant.parse("2026-12-01T08:00:00Z")
        val UPDATED_AT: Instant = Instant.parse("2026-12-14T05:00:00Z")
        const val POSITION = 42L
        const val SYNC_ID = "0123456789abcdef0123456789abcdef"

        /** The habit's row before the change; only what the domain leaves out carries over. */
        val STORED = HabitEntity(
            id = 7,
            name = "Old name",
            icon = "BOOK",
            scheduleDays = null,
            timesPerWeek = null,
            dailyTarget = 1,
            reminderTimes = emptyList(),
            archived = false,
            createdOn = CREATED_ON,
            createdAt = CREATED_AT,
            position = POSITION,
            syncId = SYNC_ID,
            updatedAt = CREATED_AT,
            pending = false,
        )
    }
}
