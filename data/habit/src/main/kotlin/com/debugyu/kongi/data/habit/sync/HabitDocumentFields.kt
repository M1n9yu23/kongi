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

import com.debugyu.kongi.domain.habit.model.Schedule
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset
import java.time.format.DateTimeParseException

/**
 * The field names of a habit document, `users/{uid}/habits/{syncId}`. Changing one breaks every
 * backup already written, as well as the security rules in `firebase/firestore.rules`.
 */
internal object HabitFields {
    const val NAME = "name"
    const val ICON = "icon"
    const val SCHEDULE_DAYS = "scheduleDays"

    /**
     * How many days a week the habit asks for, or null when it names its days or is due every day.
     * Absent from documents version 0.1.0 made; that version shows such a habit as due every day
     * and leaves the field alone when it changes others.
     */
    const val TIMES_PER_WEEK = "timesPerWeek"
    const val DAILY_TARGET = "dailyTarget"

    /** The first reminder time, or null for none: all that version 0.1.0 reads and writes. */
    const val REMINDER_TIME = "reminderTime"

    /** Every reminder time in order; absent from documents version 0.1.0 made. */
    const val REMINDER_TIMES = "reminderTimes"
    const val ARCHIVED = "archived"
    const val CREATED_ON = "createdOn"

    /** Absent from documents written before the field existed; never changes once written. */
    const val CREATED_AT = "createdAt"

    /** Absent from documents version 0.1.0 made, which leaves it alone when it changes others. */
    const val POSITION = "position"
    const val DELETED = "deleted"
    const val UPDATED_AT = "updatedAt"
    const val DAYS = "days"
    const val COUNT = "count"
    const val TARGET = "target"

    /**
     * The days the habit earned a leaf on, a list that only grows. It stays when a day is undone and
     * when the habit is deleted. Absent from documents version 0.1.0 made, whose deletions drop it.
     */
    const val LEAVES = "leaves"

    /** Set by the server on every write; the cursor that lets a sync read only what changed. */
    const val SERVER_UPDATED_AT = "serverUpdatedAt"
}

/**
 * Reads a habit document's fields. A part this version cannot read, such as a day with a missing
 * count, is left out rather than failing the whole document; a deletion mark has no habit and no
 * days, only leaves.
 *
 * A document written before habits carried [HabitFields.CREATED_AT] was made at the start of its
 * creation day in UTC, the time `habit.db`'s migration to version 3 gave the same habit. One
 * without [HabitFields.POSITION] is listed by its creation time, as the migration to version 5
 * does.
 */
internal fun habitDocumentOf(syncId: String, fields: Map<String, Any?>): HabitDocument {
    val deleted = fields[HabitFields.DELETED] as? Boolean ?: false
    return HabitDocument(
        syncId = syncId,
        habit = if (deleted) null else habitRecordOf(fields),
        deleted = deleted,
        updatedAt = fields.instant(HabitFields.UPDATED_AT),
        days = if (deleted) emptyList() else daysOf(fields[HabitFields.DAYS]),
        leaves = leavesOf(fields[HabitFields.LEAVES]),
    )
}

/**
 * The fields [this] upload writes, apart from the server's write time. A deletion's fields replace
 * the whole document; every other upload's are merged into it, map by map, so a day written here
 * keeps the days written elsewhere. A merge replaces a list whole, so the caller has to add
 * [HabitFields.LEAVES] to the document's own. A deletion lists its leaves even when it has none: the
 * security rules take one without the list for version 0.1.0's and let it drop the leaves.
 */
internal fun HabitUpload.toFields(): Map<String, Any?> = buildMap {
    if (leaves.isNotEmpty() || replacesDocument) {
        put(HabitFields.LEAVES, leaves.sorted().map { it.toString() })
    }
    when (change) {
        is HabitChange.Deleted -> {
            put(HabitFields.DELETED, true)
            put(HabitFields.UPDATED_AT, change.updatedAt.toEpochMilli())
            return@buildMap
        }

        is HabitChange.Saved -> {
            val habit = change.habit
            put(HabitFields.NAME, habit.name)
            put(HabitFields.ICON, habit.icon)
            put(HabitFields.SCHEDULE_DAYS, habit.scheduleDays?.toLong())
            put(HabitFields.TIMES_PER_WEEK, habit.timesPerWeek?.toLong())
            put(HabitFields.DAILY_TARGET, habit.dailyTarget.toLong())
            put(HabitFields.REMINDER_TIME, habit.reminderTimes.firstOrNull()?.toString())
            put(HabitFields.REMINDER_TIMES, habit.reminderTimes.map { it.toString() })
            put(HabitFields.ARCHIVED, habit.archived)
            put(HabitFields.CREATED_ON, habit.createdOn.toString())
            put(HabitFields.CREATED_AT, habit.createdAt.toEpochMilli())
            put(HabitFields.POSITION, habit.position)
            put(HabitFields.DELETED, false)
            put(HabitFields.UPDATED_AT, change.updatedAt.toEpochMilli())
        }

        null -> Unit
    }
    if (days.isNotEmpty()) {
        put(
            HabitFields.DAYS,
            days.associate { day ->
                day.date.toString() to mapOf(
                    HabitFields.COUNT to day.count.toLong(),
                    HabitFields.TARGET to day.target.toLong(),
                    HabitFields.UPDATED_AT to day.updatedAt.toEpochMilli(),
                )
            },
        )
    }
}

/** Whether [this] upload's fields replace the whole document rather than merge into it. */
internal val HabitUpload.replacesDocument: Boolean get() = change is HabitChange.Deleted

private fun habitRecordOf(fields: Map<String, Any?>): HabitRecord? {
    val createdOn = fields.date(HabitFields.CREATED_ON) ?: return null
    val createdAt = fields.instant(HabitFields.CREATED_AT)
        ?: createdOn.atStartOfDay(ZoneOffset.UTC).toInstant()
    val reminderText = fields[HabitFields.REMINDER_TIME] as? String
    val firstReminder = reminderText?.let { parseOrNull { LocalTime.parse(it) } ?: return null }
    val scheduleDays = fields.int(HabitFields.SCHEDULE_DAYS)
    return HabitRecord(
        name = fields[HabitFields.NAME] as? String ?: return null,
        icon = fields[HabitFields.ICON] as? String ?: return null,
        scheduleDays = scheduleDays,
        // Days are written together with a null here, so a number beside days is one version 0.1.0
        // left behind when it chose them.
        timesPerWeek = fields.int(HabitFields.TIMES_PER_WEEK)
            ?.takeIf { scheduleDays == null && it in Schedule.TimesPerWeek.TIMES },
        dailyTarget = fields.int(HabitFields.DAILY_TARGET) ?: return null,
        reminderTimes = reminderTimesOf(fields[HabitFields.REMINDER_TIMES], firstReminder),
        archived = fields[HabitFields.ARCHIVED] as? Boolean ?: return null,
        createdOn = createdOn,
        createdAt = createdAt,
        position = (fields[HabitFields.POSITION] as? Number)?.toLong() ?: createdAt.toEpochMilli(),
    )
}

/**
 * The reminder times in [value], or just [first] when the list is missing, unreadable or does not
 * start with [first]. Version 0.1.0 changes only [HabitFields.REMINDER_TIME] and leaves the list
 * as it was, so a list that disagrees with it is older.
 */
private fun reminderTimesOf(value: Any?, first: LocalTime?): List<LocalTime> {
    val times = (value as? List<*>)?.map { item ->
        (item as? String)?.let { parseOrNull { LocalTime.parse(it) } }
    }
    return times?.filterNotNull()?.takeIf { it.size == times.size && it.firstOrNull() == first }
        ?: listOfNotNull(first)
}

private fun daysOf(value: Any?): List<DayRecord> {
    val days = value as? Map<*, *> ?: return emptyList()
    return days.mapNotNull { (key, day) ->
        val fields = day as? Map<*, *> ?: return@mapNotNull null
        DayRecord(
            date = (key as? String)?.let { parseOrNull { LocalDate.parse(it) } }
                ?: return@mapNotNull null,
            count = fields.int(HabitFields.COUNT) ?: return@mapNotNull null,
            target = fields.int(HabitFields.TARGET) ?: return@mapNotNull null,
            updatedAt = fields.instant(HabitFields.UPDATED_AT) ?: return@mapNotNull null,
        )
    }.sortedBy { it.date }
}

private fun leavesOf(value: Any?): Set<LocalDate> =
    (value as? List<*>).orEmpty().mapNotNullTo(mutableSetOf()) { date ->
        (date as? String)?.let { parseOrNull { LocalDate.parse(it) } }
    }

/** Firestore reads every whole number back as a [Long]. */
private fun Map<*, *>.int(key: String): Int? = (this[key] as? Number)?.toInt()

private fun Map<*, *>.instant(key: String): Instant? =
    (this[key] as? Number)?.toLong()?.let(Instant::ofEpochMilli)

private fun Map<*, *>.date(key: String): LocalDate? =
    (this[key] as? String)?.let { parseOrNull { LocalDate.parse(it) } }

private inline fun <T> parseOrNull(parse: () -> T): T? = try {
    parse()
} catch (_: DateTimeParseException) {
    null
}
