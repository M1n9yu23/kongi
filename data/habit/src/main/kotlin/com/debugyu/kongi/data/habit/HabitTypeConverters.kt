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

package com.debugyu.kongi.data.habit

import androidx.room.TypeConverter
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime

/**
 * Stores dates and times as ISO-8601 text, such as `2026-12-10` and `07:30`, a list of times
 * joined by commas, such as `07:30,21:00`, and instants as epoch milliseconds.
 *
 * ISO dates sort in date order as plain text, so range queries and `ORDER BY` work on the column
 * directly, and the rows stay readable in a database inspector.
 */
internal object HabitTypeConverters {

    @TypeConverter
    fun dateToText(date: LocalDate?): String? = date?.toString()

    @TypeConverter
    fun textToDate(text: String?): LocalDate? = text?.let(LocalDate::parse)

    @TypeConverter
    fun timesToText(times: List<LocalTime>?): String? = times?.joinToString(TIME_SEPARATOR)

    @TypeConverter
    fun textToTimes(text: String?): List<LocalTime>? =
        text?.split(TIME_SEPARATOR)?.map(LocalTime::parse)

    /** Milliseconds since the epoch, the precision the cloud backup keeps too. */
    @TypeConverter
    fun instantToMillis(instant: Instant?): Long? = instant?.toEpochMilli()

    @TypeConverter
    fun millisToInstant(millis: Long?): Instant? = millis?.let(Instant::ofEpochMilli)

    private const val TIME_SEPARATOR = ","
}
