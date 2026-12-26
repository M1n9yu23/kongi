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

package com.debugyu.kongi.feature.today.impl

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isNull
import assertk.assertions.isTrue
import com.debugyu.kongi.core.domain.DataError
import com.debugyu.kongi.core.domain.FakeAppClock
import com.debugyu.kongi.core.domain.FakeClockTicks
import com.debugyu.kongi.core.presentation.UiText
import com.debugyu.kongi.core.presentation.toUiText
import com.debugyu.kongi.domain.habit.model.CheckIn
import com.debugyu.kongi.domain.habit.model.Habit
import com.debugyu.kongi.domain.habit.model.HabitIcon
import com.debugyu.kongi.domain.habit.model.HabitId
import com.debugyu.kongi.domain.habit.model.Schedule
import com.debugyu.kongi.domain.habit.model.WeekProgress
import com.debugyu.kongi.domain.habit.repository.FakeHabitRepository
import com.debugyu.kongi.domain.habit.usecase.CheckInHabitUseCase
import com.debugyu.kongi.domain.habit.usecase.ObserveHabitsOnUseCase
import com.debugyu.kongi.domain.habit.usecase.UndoCheckInUseCase
import com.debugyu.kongi.domain.house.model.Ambience
import com.debugyu.kongi.domain.house.model.Cabin
import com.debugyu.kongi.domain.house.model.EffectStrength
import com.debugyu.kongi.domain.house.model.House
import com.debugyu.kongi.domain.house.model.HouseEffect
import com.debugyu.kongi.domain.house.model.YardBackdrop
import com.debugyu.kongi.domain.house.repository.FakeHouseRepository
import com.debugyu.kongi.domain.house.usecase.ObserveHouseUseCase
import com.debugyu.kongi.domain.house.usecase.ObserveLeafBalanceUseCase
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.domain.pet.model.Pet
import com.debugyu.kongi.domain.pet.repository.FakePetRepository
import com.debugyu.kongi.domain.pet.usecase.ObserveKongiGrowthUseCase
import com.debugyu.kongi.domain.pet.usecase.ObserveKongiMoodUseCase
import com.debugyu.kongi.domain.pet.usecase.ObservePetUseCase
import com.debugyu.kongi.domain.postcard.model.Postcard
import com.debugyu.kongi.domain.postcard.model.PostcardPlace
import com.debugyu.kongi.domain.postcard.repository.FakePostcardRepository
import com.debugyu.kongi.domain.postcard.usecase.ObservePostcardsUseCase
import com.debugyu.kongi.feature.today.impl.model.TodayHabitUi
import com.debugyu.kongi.feature.today.impl.model.TodayProgressUi
import com.debugyu.kongi.ui.house.SceneConditions
import com.debugyu.kongi.ui.house.SceneLight
import com.debugyu.kongi.ui.pet.KongiAct
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

@OptIn(ExperimentalCoroutinesApi::class)
internal class TodayViewModelTest {

    private val seoul = ZoneId.of("Asia/Seoul")
    private val clock = FakeAppClock(instant = at(SATURDAY.atTime(12, 0)), zone = seoul)
    private val ticks = FakeClockTicks()
    private val habits = FakeHabitRepository(initialHabits = listOf(WATER, STRETCH, READING))
    private val pets = FakePetRepository(initialPet = Pet(name = "바오", adoptedOn = CREATED))
    private val houses = FakeHouseRepository()
    private val postcards = FakePostcardRepository()

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun TestScope.viewModel(): TodayViewModel {
        val viewModel = TodayViewModel(
            clock = clock,
            clockTicks = ticks,
            observeHabitsOn = ObserveHabitsOnUseCase(habits, clock),
            observeKongiMood = ObserveKongiMoodUseCase(habits, clock),
            observeKongiGrowth = ObserveKongiGrowthUseCase(habits, pets),
            observePet = ObservePetUseCase(pets),
            observeHouse = ObserveHouseUseCase(houses),
            observeLeafBalance = ObserveLeafBalanceUseCase(habits, houses),
            observePostcards = ObservePostcardsUseCase(postcards),
            checkInHabit = CheckInHabitUseCase(habits, clock),
            undoCheckIn = UndoCheckInUseCase(habits, clock),
        )
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.state.collect()
        }
        return viewModel
    }

    /** Moves the wall clock to [dateTime] in the current zone and lets the screen notice. */
    private fun moveTo(dateTime: LocalDateTime) {
        clock.instant = at(dateTime, clock.zone)
        ticks.tick()
    }

    private fun at(dateTime: LocalDateTime, zone: ZoneId = seoul) =
        dateTime.atZone(zone).toInstant()

    @Test
    fun postcards_arriveAndAreRead_countsOnlyTheUnreadOnes() = runTest {
        val viewModel = viewModel()
        assertThat(viewModel.state.value.unreadPostcards).isEqualTo(0)

        val lastWeek = SATURDAY.minusDays(Postcard.DAYS)
        listOf(lastWeek, lastWeek.minusDays(Postcard.DAYS)).forEach { firstDay ->
            postcards.addPostcard(
                Postcard(firstDay, PostcardPlace.Lakeside, KongiStage.Little, emptyList()),
            )
        }
        assertThat(viewModel.state.value.unreadPostcards).isEqualTo(2)

        postcards.markRead(setOf(lastWeek))
        assertThat(viewModel.state.value.unreadPostcards).isEqualTo(1)
    }

    @Test
    fun state_loaded_showsHabitsDueTodayInOrder() = runTest {
        val state = viewModel().state.value

        assertThat(state.isLoading).isFalse()
        assertThat(state.date).isEqualTo(SATURDAY)
        assertThat(state.kongiName).isEqualTo("바오")
        assertThat(state.habits).containsExactly(
            TodayHabitUi(
                id = 1,
                name = "물 한 잔",
                icon = HabitIcon.BAMBOO,
                count = 0,
                target = 1,
                isFilled = false,
            ),
            TodayHabitUi(
                id = 2,
                name = "스트레칭",
                icon = HabitIcon.STRETCH,
                count = 0,
                target = 3,
                isFilled = false,
            ),
        )
        assertThat(state.progress).isEqualTo(
            TodayProgressUi(UiText.PluralResource(R.plurals.today_progress_none, 2, listOf(2)), 0f),
        )
    }

    @Test
    fun state_nothingDueToday_isEmptyWithoutProgress() = runTest {
        habits.habits.value = listOf(READING)

        val state = viewModel().state.value

        assertThat(state.isLoading).isFalse()
        assertThat(state.habits).isEmpty()
        assertThat(state.progress).isNull()
    }

    /** The week of Saturday the 12th began on Sunday the 6th, so today is its last day. */
    @Test
    fun state_timesPerWeek_countsTodayOnlyWhenTheWeekNeedsIt() = runTest {
        val gym = READING.copy(schedule = Schedule.TimesPerWeek(3))
        habits.habits.value = listOf(WATER, gym)
        val viewModel = viewModel()

        assertThat(viewModel.state.value.habits.last().week).isEqualTo(WeekProgress(0, target = 3))
        assertThat(viewModel.state.value.progress).isEqualTo(
            TodayProgressUi(UiText.PluralResource(R.plurals.today_progress_none, 1, listOf(1)), 0f),
        )

        habits.checkIns.value = listOf(1L, 2L).map {
            CheckIn(gym.id, SATURDAY.minusDays(it), count = 1, target = 1)
        }

        assertThat(viewModel.state.value.progress).isEqualTo(
            TodayProgressUi(UiText.PluralResource(R.plurals.today_progress_none, 2, listOf(2)), 0f),
        )
    }

    @Test
    fun state_onlyHabitsThatCanWait_saysTodayIsFree() = runTest {
        habits.habits.value = listOf(READING.copy(schedule = Schedule.TimesPerWeek(3)))
        val viewModel = viewModel()

        assertThat(viewModel.state.value.progress)
            .isEqualTo(TodayProgressUi(UiText.StringResource(R.string.today_progress_free), 0f))

        viewModel.onAction(TodayAction.OnCheckInClick(READING.id.value))

        assertThat(viewModel.state.value.progress)
            .isEqualTo(TodayProgressUi(UiText.StringResource(R.string.today_progress_all), 1f))
    }

    @Test
    fun state_noKongiStored_leavesNameToTheScreen() = runTest {
        pets.pet.value = null

        assertThat(viewModel().state.value.kongiName).isNull()
    }

    @Test
    fun state_houseRearranged_showsItAsSaved() = runTest {
        val viewModel = viewModel()
        val emptyRoom = House.Default.copy(
            cabin = Cabin(YardBackdrop.SummerSea, furniture = emptyList()),
        )

        houses.house.value = emptyRoom

        assertThat(viewModel.state.value.house).isEqualTo(emptyRoom)
    }

    @Test
    fun light_followsTheHour() = runTest {
        val viewModel = viewModel()
        assertThat(viewModel.state.value.conditions.light).isEqualTo(SceneLight.Day)

        moveTo(SATURDAY.atTime(17, 0))
        assertThat(viewModel.state.value.conditions.light).isEqualTo(SceneLight.Dusk)

        moveTo(SATURDAY.atTime(20, 0))
        assertThat(viewModel.state.value.conditions.light).isEqualTo(SceneLight.Night)
    }

    @Test
    fun light_rainChosen_cloudsTheSkyOver() = runTest {
        houses.house.value = House.Default.copy(
            ambience = Ambience(setOf(HouseEffect.Rain), EffectStrength.Strong),
        )

        val conditions = viewModel().state.value.conditions

        assertThat(conditions).isEqualTo(
            SceneConditions(SceneLight.Cloudy, setOf(HouseEffect.Rain), EffectStrength.Strong),
        )
    }

    @Test
    fun leaves_checkInAndUndo_earnsOneAndKeepsIt() = runTest {
        val viewModel = viewModel()
        assertThat(viewModel.state.value.leaves).isEqualTo(0)

        viewModel.onAction(TodayAction.OnCheckInClick(habitId = 1))
        assertThat(viewModel.state.value.leaves).isEqualTo(1)

        viewModel.onAction(TodayAction.OnUndoClick(habitId = 1))
        assertThat(viewModel.state.value.leaves).isEqualTo(1)
    }

    @Test
    fun checkIn_unfilledHabit_fillsItAndFeedsKongi() = runTest {
        val viewModel = viewModel()

        viewModel.onAction(TodayAction.OnCheckInClick(habitId = 1))

        val state = viewModel.state.value
        assertThat(state.habits.first().isFilled).isTrue()
        assertThat(state.feedings).isEqualTo(1)
        assertThat(state.progress).isEqualTo(
            TodayProgressUi(
                UiText.PluralResource(R.plurals.today_progress_some, 2, listOf(1, 2)),
                0.5f,
            ),
        )
    }

    @Test
    fun checkIn_eachTime_hasKongiFollowTheHabitJustChecked() = runTest {
        val viewModel = viewModel()

        viewModel.onAction(TodayAction.OnCheckInClick(habitId = 2))
        assertThat(viewModel.state.value.act).isEqualTo(KongiAct.Exercise)

        viewModel.onAction(TodayAction.OnCheckInClick(habitId = 1))
        assertThat(viewModel.state.value.act).isNull()
        assertThat(viewModel.state.value.feedings).isEqualTo(2)
    }

    @Test
    fun checkIn_gloomyKongi_cheersUpInTheSameState() = runTest {
        val viewModel = viewModel()
        assertThat(viewModel.state.value.mood).isEqualTo(KongiMood.Gloomy)

        viewModel.onAction(TodayAction.OnCheckInClick(habitId = 1))

        assertThat(viewModel.state.value.mood).isEqualTo(KongiMood.Calm)
    }

    @Test
    fun checkIn_partOfDailyTarget_countsUpWithoutFilling() = runTest {
        val viewModel = viewModel()

        viewModel.onAction(TodayAction.OnCheckInClick(habitId = 2))

        val stretch = viewModel.state.value.habits.single { it.id == 2L }
        assertThat(stretch.count).isEqualTo(1)
        assertThat(stretch.isFilled).isFalse()
        assertThat(viewModel.state.value.feedings).isEqualTo(1)
    }

    @Test
    fun checkIn_everyHabitFilled_kongiSparklesAndAllKept() = runTest {
        val viewModel = viewModel()

        viewModel.onAction(TodayAction.OnCheckInClick(habitId = 1))
        repeat(STRETCH.dailyTarget) { viewModel.onAction(TodayAction.OnCheckInClick(habitId = 2)) }

        val state = viewModel.state.value
        assertThat(state.mood).isEqualTo(KongiMood.Sparkling)
        assertThat(state.feedings).isEqualTo(1 + STRETCH.dailyTarget)
        assertThat(state.progress)
            .isEqualTo(TodayProgressUi(UiText.StringResource(R.string.today_progress_all), 1f))
    }

    @Test
    fun checkIn_seventhFilledDay_kongiBecomesBaby() = runTest {
        habits.checkIns.value = (1L..6L).map { daysAgo ->
            CheckIn(WATER.id, SATURDAY.minusDays(daysAgo), count = 1, target = 1)
        }
        val viewModel = viewModel()
        assertThat(viewModel.state.value.stage).isEqualTo(KongiStage.Newborn)

        viewModel.onAction(TodayAction.OnCheckInClick(habitId = 1))

        assertThat(viewModel.state.value.stage).isEqualTo(KongiStage.Baby)
    }

    @Test
    fun undo_filledHabit_takesItBackWithoutFeeding() = runTest {
        val viewModel = viewModel()
        viewModel.onAction(TodayAction.OnCheckInClick(habitId = 1))

        viewModel.onAction(TodayAction.OnUndoClick(habitId = 1))

        val state = viewModel.state.value
        assertThat(state.habits.first().count).isEqualTo(0)
        assertThat(state.feedings).isEqualTo(1)
    }

    @Test
    fun checkIn_diskFull_showsMessageAndKeepsCount() = runTest {
        val viewModel = viewModel()
        habits.writeFailure = DataError.Local.DISK_FULL

        viewModel.onAction(TodayAction.OnCheckInClick(habitId = 1))

        val state = viewModel.state.value
        assertThat(state.userMessage).isEqualTo(DataError.Local.DISK_FULL.toUiText())
        assertThat(state.habits.first().count).isEqualTo(0)
        assertThat(state.feedings).isEqualTo(0)
    }

    @Test
    fun checkIn_habitDeletedMeanwhile_showsNotFound() = runTest {
        val viewModel = viewModel()

        viewModel.onAction(TodayAction.OnCheckInClick(habitId = 99))

        assertThat(viewModel.state.value.userMessage)
            .isEqualTo(DataError.Local.NOT_FOUND.toUiText())
    }

    @Test
    fun messageShown_clearsMessage() = runTest {
        val viewModel = viewModel()
        habits.writeFailure = DataError.Local.DISK_FULL
        viewModel.onAction(TodayAction.OnCheckInClick(habitId = 1))

        viewModel.onAction(TodayAction.OnMessageShown)

        assertThat(viewModel.state.value.userMessage).isNull()
    }

    @Test
    fun midnight_movesToNextDayWithFreshCounts() = runTest {
        val viewModel = viewModel()
        viewModel.onAction(TodayAction.OnCheckInClick(habitId = 1))
        moveTo(SATURDAY.atTime(23, 59, 59))
        assertThat(viewModel.state.value.date).isEqualTo(SATURDAY)

        moveTo(SUNDAY.atStartOfDay())

        val state = viewModel.state.value
        assertThat(state.date).isEqualTo(SUNDAY)
        assertThat(state.habits.map { it.id }).containsExactly(1L, 2L, 3L)
        assertThat(state.habits.all { it.count == 0 }).isTrue()
    }

    @Test
    fun checkIn_afterMidnight_isRecordedOnTheNewDay() = runTest {
        val viewModel = viewModel()
        moveTo(SUNDAY.atTime(0, 1))

        viewModel.onAction(TodayAction.OnCheckInClick(habitId = 3))

        assertThat(habits.checkIns.value.single().date).isEqualTo(SUNDAY)
        assertThat(viewModel.state.value.habits.single { it.id == 3L }.isFilled).isTrue()
    }

    @Test
    fun bedtime_kongiFallsAsleepAndWakesInTheMorning() = runTest {
        val viewModel = viewModel()
        moveTo(SATURDAY.atTime(22, 59))
        assertThat(viewModel.state.value.mood).isEqualTo(KongiMood.Gloomy)

        moveTo(SATURDAY.atTime(23, 0))
        assertThat(viewModel.state.value.mood).isEqualTo(KongiMood.Asleep)

        moveTo(SUNDAY.atTime(6, 0))
        assertThat(viewModel.state.value.mood).isEqualTo(KongiMood.Gloomy)
    }

    @Test
    fun timeZoneChanged_followsTheNewZonesDate() = runTest {
        val viewModel = viewModel()

        // Noon in Seoul is 22:00 the evening before in New York.
        clock.zone = ZoneId.of("America/New_York")
        ticks.tick()

        assertThat(viewModel.state.value.date).isEqualTo(SATURDAY.minusDays(1))
    }

    private companion object {
        val SATURDAY: LocalDate = LocalDate.of(2026, 12, 12)
        val SUNDAY: LocalDate = SATURDAY.plusDays(1)
        val CREATED: LocalDate = SATURDAY.minusDays(30)

        val WATER = habit(id = 1, name = "물 한 잔", schedule = Schedule.Daily, dailyTarget = 1)
        val STRETCH = habit(
            id = 2,
            name = "스트레칭",
            schedule = Schedule.Daily,
            dailyTarget = 3,
            icon = HabitIcon.STRETCH,
        )
        val READING = habit(
            id = 3,
            name = "책 읽기",
            schedule = Schedule.Weekly(setOf(DayOfWeek.SUNDAY)),
            dailyTarget = 1,
        )

        fun habit(
            id: Long,
            name: String,
            schedule: Schedule,
            dailyTarget: Int,
            icon: HabitIcon = HabitIcon.BAMBOO,
        ) = Habit(
            id = HabitId(id),
            name = name,
            icon = icon,
            schedule = schedule,
            dailyTarget = dailyTarget,
            reminderTimes = emptyList(),
            archived = false,
            createdOn = CREATED,
        )
    }
}
