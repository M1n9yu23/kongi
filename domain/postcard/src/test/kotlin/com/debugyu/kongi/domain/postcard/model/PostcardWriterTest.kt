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

package com.debugyu.kongi.domain.postcard.model

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import com.debugyu.kongi.domain.habit.model.CheckIn
import com.debugyu.kongi.domain.habit.model.Habit
import com.debugyu.kongi.domain.habit.model.HabitIcon
import com.debugyu.kongi.domain.habit.model.Schedule
import com.debugyu.kongi.domain.pet.model.GrowthMilestone
import com.debugyu.kongi.domain.pet.model.KongiStage
import org.junit.jupiter.api.Test
import java.time.DayOfWeek
import java.time.LocalDate

internal class PostcardWriterTest {

    private val book = habit(id = 1, name = "Read")
    private val walk = habit(id = 2, name = "Walk")

    private fun write(
        checkIns: List<CheckIn>,
        habits: List<Habit> = listOf(book, walk),
        milestones: List<GrowthMilestone> = emptyList(),
        sent: List<Postcard> = emptyList(),
        firstDayOfWeek: DayOfWeek = DayOfWeek.MONDAY,
        today: LocalDate = TODAY,
    ): List<Postcard> =
        PostcardWriter.write(habits, checkIns, milestones, sent, firstDayOfWeek, today)

    // Which weeks bring one

    @Test
    fun write_nothingRecorded_isEmpty() {
        assertThat(write(emptyList())).isEmpty()
    }

    @Test
    fun write_weekNotOverYet_waitsForItsLastDayToPass() {
        val days = filled(book, days = 1)
        val sunday = LAST_WEEK.plusDays(6)

        assertThat(write(days, today = sunday)).isEmpty()
        assertThat(write(days, today = sunday.plusDays(1)).map { it.firstDay })
            .containsExactly(LAST_WEEK)
    }

    @Test
    fun write_awayForWeeks_bringsEachWeekWithARecordOldestFirst() {
        val threeBack = LAST_WEEK.minusWeeks(3)
        val days = filled(book, LAST_WEEK, days = 1) + filled(walk, threeBack, days = 2)

        assertThat(write(days).map { it.firstDay }).containsExactly(threeBack, LAST_WEEK)
    }

    @Test
    fun write_onlyBegunNeverFilled_stillBringsOneWithoutHabits() {
        val postcard = write(listOf(begun(book, LAST_WEEK))).single()

        assertThat(postcard.keptHabits).isEmpty()
        assertThat(postcard.place.distance).isEqualTo(TravelDistance.Near)
    }

    @Test
    fun write_undoneDay_isNoRecord() {
        assertThat(write(listOf(CheckIn(book.id, LAST_WEEK, count = 0, target = 2)))).isEmpty()
    }

    @Test
    fun write_weekSentAlready_isNotWrittenAgain() {
        assertThat(write(filled(book), sent = listOf(postcard(LAST_WEEK)))).isEmpty()
    }

    /** Monday 14 to Sunday 20 was sent; weeks now start on Sunday, so the next is 20 to 26. */
    @Test
    fun write_weekStartMovesToSunday_nextWeekStillComes() {
        val sunday = LocalDate.of(2026, 12, 20)
        val days = filled(book, LAST_WEEK) + filled(book, sunday, days = 3)

        val postcards = write(
            days,
            sent = listOf(postcard(LAST_WEEK)),
            firstDayOfWeek = DayOfWeek.SUNDAY,
            today = LocalDate.of(2026, 12, 27),
        )

        assertThat(postcards.map { it.firstDay }).containsExactly(sunday)
    }

    @Test
    fun write_weekStartMoves_daysSentBeforeBringNothingNew() {
        val twoBack = LAST_WEEK.minusWeeks(1)
        val days = filled(book, twoBack) + filled(book, LAST_WEEK)
        val sent = listOf(postcard(twoBack), postcard(LAST_WEEK))

        for (firstDayOfWeek in DayOfWeek.entries) {
            assertThat(write(days, sent = sent, firstDayOfWeek = firstDayOfWeek)).isEmpty()
        }
    }

    // What it tells

    @Test
    fun write_keptHabits_areThoseFilledMostDaysFirst() {
        val days = filled(book, days = 2) + filled(walk, days = 5) +
            filled(book, LAST_WEEK.minusWeeks(1)) + begun(book, LAST_WEEK.plusDays(4))

        assertThat(write(days).last().keptHabits).containsExactly(
            KeptHabit("Walk", HabitIcon.BOOK, days = 5),
            KeptHabit("Read", HabitIcon.BOOK, days = 2),
        )
    }

    @Test
    fun write_stage_isTheOneReachedByTheEndOfThatWeek() {
        val milestones = listOf(
            GrowthMilestone(KongiStage.Baby, LAST_WEEK.minusDays(1)),
            GrowthMilestone(KongiStage.Little, LAST_WEEK.plusDays(6)),
            GrowthMilestone(KongiStage.Young, LAST_WEEK.plusDays(7)),
        )
        val days = filled(book, LAST_WEEK.minusWeeks(2)) + filled(book, LAST_WEEK.minusWeeks(1)) +
            filled(book, LAST_WEEK)

        assertThat(write(days, milestones = milestones).map { it.stage })
            .containsExactly(KongiStage.Newborn, KongiStage.Baby, KongiStage.Little)
    }

    // Where from

    @Test
    fun write_fullerWeek_comesFromFartherAway() {
        fun distance(days: Int) =
            write(filled(book, days = days), habits = listOf(book)).single().place.distance

        assertThat((1..7).map { distance(it) }).containsExactly(
            TravelDistance.Near,
            TravelDistance.Near,
            TravelDistance.Halfway,
            TravelDistance.Halfway,
            TravelDistance.Far,
            TravelDistance.Far,
            TravelDistance.Far,
        )
    }

    @Test
    fun write_daysNothingWasDue_doNotCountAgainstTheWeek() {
        val monday = habit(id = 3, schedule = Schedule.Weekly(setOf(DayOfWeek.MONDAY)))
        val madeOnSunday = habit(id = 4, createdOn = LAST_WEEK.plusDays(6))
        val archived = habit(id = 5, archived = true)
        val days =
            filled(monday, days = 1) + filled(madeOnSunday, LAST_WEEK.plusDays(6), days = 1) +
                filled(archived, days = 1)

        val postcard = write(days, habits = listOf(monday, madeOnSunday, archived)).single()

        assertThat(postcard.place).isEqualTo(PostcardPlace.SnowyVillage)
    }

    @Test
    fun write_fullWeeksInEachSeason_goToThatSeasonsPlace() {
        val places = listOf("2026-01-05", "2026-04-06", "2026-07-06", "2026-10-05").map { start ->
            write(filled(book, LocalDate.parse(start)), habits = listOf(book)).single().place
        }

        assertThat(places).containsExactly(
            PostcardPlace.SnowyVillage,
            PostcardPlace.CherryRiver,
            PostcardPlace.SummerSea,
            PostcardPlace.MapleMountain,
        )
    }

    /** The week from 23 February 2026 on ends on 1 March. */
    @Test
    fun write_weekAcrossTwoSeasons_isInTheOneItEndsIn() {
        val postcard =
            write(filled(book, LocalDate.of(2026, 2, 23)), habits = listOf(book)).single()

        assertThat(postcard.season).isEqualTo(Season.Spring)
        assertThat(postcard.place).isEqualTo(PostcardPlace.CherryRiver)
    }

    @Test
    fun write_fullWeeksInARow_goElsewhereEachTimeBeforeComingBack() {
        val starts = (3L downTo 0L).map { LocalDate.of(2026, 7, 27).minusWeeks(it) }

        val postcards = write(starts.flatMap { filled(book, it) }, habits = listOf(book))

        assertThat(postcards.map { it.place }).containsExactly(
            PostcardPlace.SummerSea,
            PostcardPlace.CountryStation,
            PostcardPlace.Lakeside,
            PostcardPlace.SummerSea,
        )
    }

    @Test
    fun write_afterPostcardsSentBefore_goesWhereItHasNotBeenLongest() {
        val sent = listOf(
            postcard(LAST_WEEK.minusWeeks(1), PostcardPlace.BambooGrove),
            postcard(LAST_WEEK.minusWeeks(9), PostcardPlace.RiceFields),
            postcard(LAST_WEEK.minusWeeks(30), PostcardPlace.BambooGrove),
        )

        val postcard = write(filled(book, days = 1), sent = sent).single()

        assertThat(postcard.place).isEqualTo(PostcardPlace.RiceFields)
    }

    @Test
    fun write_timesPerWeek_asksForItsNumberOfDays() {
        val thrice = habit(id = 3, schedule = Schedule.TimesPerWeek(3))
        fun distance(days: Int, habit: Habit = thrice) =
            write(filled(habit, days = days), habits = listOf(habit)).single().place.distance

        assertThat((1..4).map { distance(it) }).containsExactly(
            TravelDistance.Halfway,
            TravelDistance.Far,
            TravelDistance.Far,
            TravelDistance.Far,
        )
        // Created after the week began, it asks for nothing beyond what was done.
        assertThat(distance(1, thrice.copy(createdOn = LAST_WEEK.plusDays(1))))
            .isEqualTo(TravelDistance.Far)
        assertThat(distance(1, thrice.copy(archived = true))).isEqualTo(TravelDistance.Far)
    }
}
