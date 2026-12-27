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

package com.debugyu.kongi.data.habit.sync

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.doesNotContain
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isNotNull
import assertk.assertions.isNull
import assertk.assertions.isTrue
import assertk.assertions.prop
import org.junit.jupiter.api.Test
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime

internal class HabitDocumentFieldsTest {

    @Test
    fun savedHabitWithDaysAndLeaves_readsBackAsWritten() {
        val upload =
            HabitUpload(SYNC_ID, HabitChange.Saved(RECORD, UPDATED_AT), listOf(DAY), LEAVES)

        val document = habitDocumentOf(SYNC_ID, upload.toFields())

        assertThat(document).isEqualTo(
            HabitDocument(
                SYNC_ID,
                RECORD,
                deleted = false,
                UPDATED_AT,
                days = listOf(DAY),
                leaves = LEAVES,
            ),
        )
    }

    @Test
    fun habitWithoutOptionalFields_readsBackAsWritten() {
        val record = RECORD.copy(scheduleDays = null, reminderTimes = emptyList())
        val upload = savedUpload(record)

        assertThat(habitDocumentOf(SYNC_ID, upload.toFields()).habit).isEqualTo(record)
    }

    @Test
    fun habitWithoutCreationTime_wasMadeAtTheStartOfItsCreationDayInUtc() {
        val fields = savedUpload().toFields() - HabitFields.CREATED_AT

        assertThat(habitDocumentOf(SYNC_ID, fields).habit?.createdAt)
            .isEqualTo(Instant.parse("2026-12-01T00:00:00Z"))
    }

    @Test
    fun habitWithoutPosition_isListedByItsCreationTime() {
        val fields = savedFields() - HabitFields.POSITION
        val older = fields - HabitFields.CREATED_AT

        assertThat(habitDocumentOf(SYNC_ID, fields).habit?.position)
            .isEqualTo(RECORD.createdAt.toEpochMilli())
        assertThat(habitDocumentOf(SYNC_ID, older).habit?.position)
            .isEqualTo(Instant.parse("2026-12-01T00:00:00Z").toEpochMilli())
    }

    @Test
    fun deletion_replacesTheDocumentWithAMarkAndItsLeaves() {
        val upload = HabitUpload(SYNC_ID, HabitChange.Deleted(UPDATED_AT), listOf(DAY), LEAVES)

        assertThat(upload.replacesDocument).isTrue()
        assertThat(upload.toFields()).isEqualTo(
            mapOf(
                HabitFields.LEAVES to listOf("2026-12-13", "2026-12-14"),
                HabitFields.DELETED to true,
                HabitFields.UPDATED_AT to UPDATED_AT.toEpochMilli(),
            ),
        )
    }

    @Test
    fun deletionWithoutLeaves_stillListsThem() {
        val upload =
            HabitUpload(SYNC_ID, HabitChange.Deleted(UPDATED_AT), emptyList(), leaves = emptySet())

        assertThat(upload.toFields()[HabitFields.LEAVES]).isEqualTo(emptyList<String>())
    }

    @Test
    fun daysOnly_mergeIntoTheDocumentWithoutHabitFields() {
        val upload = HabitUpload(SYNC_ID, change = null, days = listOf(DAY), leaves = emptySet())

        assertThat(upload.replacesDocument).isFalse()
        assertThat(upload.toFields().keys).isEqualTo(setOf(HabitFields.DAYS))
    }

    @Test
    fun deletionMark_readsAsDeletedWithoutHabitOrDays() {
        val fields = mapOf(
            HabitFields.DELETED to true,
            HabitFields.UPDATED_AT to UPDATED_AT.toEpochMilli(),
            HabitFields.DAYS to mapOf("2026-12-14" to dayFields()),
        )

        val document = habitDocumentOf(SYNC_ID, fields)

        assertThat(document.deleted).isTrue()
        assertThat(document.habit).isNull()
        assertThat(document.days).isEmpty()
        assertThat(document.updatedAt).isEqualTo(UPDATED_AT)
    }

    @Test
    fun deletionMark_keepsItsLeaves() {
        val fields = mapOf(
            HabitFields.DELETED to true,
            HabitFields.UPDATED_AT to UPDATED_AT.toEpochMilli(),
            HabitFields.LEAVES to listOf("2026-12-13", "2026-12-14"),
        )

        assertThat(habitDocumentOf(SYNC_ID, fields).leaves).isEqualTo(LEAVES)
    }

    @Test
    fun documentWithoutLeaves_hasNone() {
        assertThat(savedFields().keys).doesNotContain(HabitFields.LEAVES)
        assertThat(habitDocumentOf(SYNC_ID, savedFields()).leaves).isEmpty()
    }

    @Test
    fun unreadableLeaves_areLeftOut() {
        val fields = mapOf(HabitFields.LEAVES to listOf("2026-12-13", "yesterday", 7L, null))

        assertThat(habitDocumentOf(SYNC_ID, fields).leaves)
            .isEqualTo(setOf(LocalDate.of(2026, 12, 13)))
    }

    @Test
    fun missingHabitField_readsWithoutHabitButKeepsDays() {
        val fields = savedUpload(days = listOf(DAY)).toFields() - HabitFields.NAME

        val document = habitDocumentOf(SYNC_ID, fields)

        assertThat(document.habit).isNull()
        assertThat(document.days).containsExactly(DAY)
    }

    @Test
    fun unreadableDays_areLeftOut() {
        val fields = mapOf(
            HabitFields.DAYS to mapOf(
                "not-a-date" to dayFields(),
                "2026-12-13" to dayFields() - HabitFields.COUNT,
                "2026-12-14" to dayFields(),
            ),
        )

        assertThat(habitDocumentOf(SYNC_ID, fields).days).containsExactly(DAY)
    }

    @Test
    fun unreadableReminderTime_readsWithoutHabit() {
        val fields = savedUpload().toFields() + (HabitFields.REMINDER_TIME to "7 o'clock")

        assertThat(habitDocumentOf(SYNC_ID, fields).habit).isNull()
    }

    @Test
    fun documentFromVersion010_hasItsOneReminderTime() {
        val fields = savedFields() - HabitFields.REMINDER_TIMES

        assertThat(habitDocumentOf(SYNC_ID, fields).habit?.reminderTimes)
            .isEqualTo(listOf(LocalTime.of(7, 30)))
    }

    @Test
    fun reminderChangedByVersion010_replacesTheOlderList() {
        val moved = savedFields() + (HabitFields.REMINDER_TIME to "09:15")
        val removed = savedFields() + (HabitFields.REMINDER_TIME to null)

        assertThat(habitDocumentOf(SYNC_ID, moved).habit?.reminderTimes)
            .isEqualTo(listOf(LocalTime.of(9, 15)))
        assertThat(habitDocumentOf(SYNC_ID, removed).habit?.reminderTimes).isEqualTo(emptyList())
    }

    @Test
    fun unreadableReminderTimes_keepTheFirst() {
        val fields = savedFields() + (HabitFields.REMINDER_TIMES to listOf("07:30", "late"))

        assertThat(habitDocumentOf(SYNC_ID, fields).habit?.reminderTimes)
            .isEqualTo(listOf(LocalTime.of(7, 30)))
    }

    @Test
    fun timesPerWeek_readsBackAsWritten() {
        val record = RECORD.copy(scheduleDays = null, timesPerWeek = 3)
        val fields = savedUpload(record).toFields()

        assertThat(fields[HabitFields.TIMES_PER_WEEK]).isEqualTo(3L)
        assertThat(habitDocumentOf(SYNC_ID, fields).habit).isEqualTo(record)
    }

    @Test
    fun timesPerWeek_absentOutOfRangeOrBesideDays_isLeftOut() {
        val everyDay = savedFields() + (HabitFields.SCHEDULE_DAYS to null)
        val unreadable = listOf(
            everyDay - HabitFields.TIMES_PER_WEEK,
            everyDay + (HabitFields.TIMES_PER_WEEK to 0L),
            everyDay + (HabitFields.TIMES_PER_WEEK to 8L),
            // Version 0.1.0 chose days and left the number as it was.
            savedFields() + (HabitFields.TIMES_PER_WEEK to 3L),
        )

        for (fields in unreadable) {
            assertThat(habitDocumentOf(SYNC_ID, fields).habit).isNotNull()
                .prop(HabitRecord::timesPerWeek).isNull()
        }
    }

    private fun savedUpload(record: HabitRecord = RECORD, days: List<DayRecord> = emptyList()) =
        HabitUpload(SYNC_ID, HabitChange.Saved(record, UPDATED_AT), days, leaves = emptySet())

    private fun savedFields(): Map<String, Any?> = savedUpload().toFields()

    private fun dayFields(): Map<String, Any> = mapOf(
        HabitFields.COUNT to DAY.count.toLong(),
        HabitFields.TARGET to DAY.target.toLong(),
        HabitFields.UPDATED_AT to DAY.updatedAt.toEpochMilli(),
    )

    private companion object {
        const val SYNC_ID = "0123456789abcdef0123456789abcdef"
        val UPDATED_AT: Instant = Instant.parse("2026-12-14T05:00:00.123Z")
        val RECORD = HabitRecord(
            name = "Stretch",
            icon = "STRETCH",
            scheduleDays = 0b1000101,
            timesPerWeek = null,
            dailyTarget = 3,
            reminderTimes = listOf(LocalTime.of(7, 30), LocalTime.of(21, 5)),
            archived = true,
            createdOn = LocalDate.of(2026, 12, 1),
            createdAt = Instant.parse("2026-12-01T08:15:30.456Z"),
            position = -7,
        )
        val LEAVES = setOf(LocalDate.of(2026, 12, 13), LocalDate.of(2026, 12, 14))
        val DAY = DayRecord(LocalDate.of(2026, 12, 14), count = 2, target = 3, UPDATED_AT)
    }
}
