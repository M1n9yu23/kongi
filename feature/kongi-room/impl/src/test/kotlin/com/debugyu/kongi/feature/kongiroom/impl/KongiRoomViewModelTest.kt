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

package com.debugyu.kongi.feature.kongiroom.impl

import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.snapshots.Snapshot
import androidx.lifecycle.SavedStateHandle
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isNotNull
import assertk.assertions.isNull
import assertk.assertions.isTrue
import com.debugyu.kongi.core.domain.DataError
import com.debugyu.kongi.core.domain.FakeAppClock
import com.debugyu.kongi.core.domain.FakeClockTicks
import com.debugyu.kongi.core.presentation.UiText
import com.debugyu.kongi.domain.habit.model.CheckIn
import com.debugyu.kongi.domain.habit.model.Habit
import com.debugyu.kongi.domain.habit.model.HabitIcon
import com.debugyu.kongi.domain.habit.model.HabitId
import com.debugyu.kongi.domain.habit.model.Schedule
import com.debugyu.kongi.domain.habit.repository.FakeHabitRepository
import com.debugyu.kongi.domain.habit.repository.HabitRepository
import com.debugyu.kongi.domain.pet.model.GrowthMilestone
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.domain.pet.model.Pet
import com.debugyu.kongi.domain.pet.repository.FakePetRepository
import com.debugyu.kongi.domain.pet.repository.PetRepository
import com.debugyu.kongi.domain.pet.usecase.ObserveKongiGrowthUseCase
import com.debugyu.kongi.domain.pet.usecase.ObserveKongiMoodUseCase
import com.debugyu.kongi.domain.pet.usecase.ObservePetUseCase
import com.debugyu.kongi.domain.pet.usecase.RenameKongiUseCase
import com.debugyu.kongi.feature.kongiroom.impl.model.GrowthJournalEntryUi
import com.debugyu.kongi.feature.kongiroom.impl.model.KongiGrowthUi
import com.debugyu.kongi.feature.kongiroom.impl.model.NextStageUi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.io.IOException
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

@OptIn(ExperimentalCoroutinesApi::class)
internal class KongiRoomViewModelTest {

    private val seoul = ZoneId.of("Asia/Seoul")
    private val clock = FakeAppClock(instant = at(TODAY.atTime(12, 0)), zone = seoul)
    private val ticks = FakeClockTicks()
    private val habits = FakeHabitRepository(
        initialHabits = listOf(WATER),
        initialCheckIns = filledDays(count = 8),
    )
    private val pets = FakePetRepository(
        initialPet = Pet(name = "바오", adoptedOn = ADOPTED),
        initialMilestones = listOf(GrowthMilestone(KongiStage.Baby, BECAME_BABY)),
    )

    private val handle = SavedStateHandle()

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(
        habitRepository: HabitRepository = habits,
        petRepository: PetRepository = pets,
    ) = KongiRoomViewModel(
        clock = clock,
        clockTicks = ticks,
        observePet = ObservePetUseCase(petRepository),
        observeKongiGrowth = ObserveKongiGrowthUseCase(habitRepository, petRepository),
        observeKongiMood = ObserveKongiMoodUseCase(habitRepository, clock),
        renameKongi = RenameKongiUseCase(petRepository),
        savedStateHandle = handle,
    )

    private fun TestScope.viewModel(
        habitRepository: HabitRepository = habits,
        petRepository: PetRepository = pets,
    ): KongiRoomViewModel {
        val viewModel = createViewModel(habitRepository, petRepository)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.state.collect()
        }
        return viewModel
    }

    private fun moveTo(dateTime: LocalDateTime) {
        clock.instant = at(dateTime)
        ticks.tick()
    }

    private fun at(dateTime: LocalDateTime) = dateTime.atZone(seoul).toInstant()

    @Test
    fun state_beforeCollecting_isLoadingOnToday() {
        val state = createViewModel().state.value

        assertThat(state.content).isEqualTo(KongiRoomContent.LOADING)
        assertThat(state.today).isEqualTo(TODAY)
    }

    @Test
    fun state_loaded_showsKongiWithItsJournalFromAdoption() = runTest {
        val state = viewModel().state.value

        assertThat(state.content).isEqualTo(KongiRoomContent.READY)
        assertThat(state.name).isEqualTo("바오")
        assertThat(state.stage).isEqualTo(KongiStage.Baby)
        assertThat(state.journal).containsExactly(
            GrowthJournalEntryUi(KongiStage.Newborn, ADOPTED),
            GrowthJournalEntryUi(KongiStage.Baby, BECAME_BABY),
        )
    }

    @Test
    fun state_partWayToNextStage_countsLeavesFromCurrentStage() = runTest {
        val growth = viewModel().state.value.growth

        // Baby needs 7 leaves and Little 30: 1 of the 23 between them is in.
        assertThat(growth).isEqualTo(
            KongiGrowthUi(
                bambooLeaves = 8,
                nextStage = NextStageUi(
                    KongiStage.Little,
                    bambooLeavesLeft = 22,
                    progress = 1 / 23f,
                ),
            ),
        )
    }

    @Test
    fun state_leavesTakenBackBelowKeptStage_keepsStageWithEmptyBar() = runTest {
        pets.milestones.value = listOf(
            GrowthMilestone(KongiStage.Baby, BECAME_BABY),
            GrowthMilestone(KongiStage.Little, BECAME_BABY.plusDays(10)),
        )

        val state = viewModel().state.value

        assertThat(state.stage).isEqualTo(KongiStage.Little)
        assertThat(state.growth?.nextStage).isEqualTo(
            NextStageUi(KongiStage.Young, bambooLeavesLeft = 82, progress = 0f),
        )
    }

    @Test
    fun state_grown_hasNoNextStage() = runTest {
        habits.checkIns.value = filledDays(count = KongiStage.Grown.requiredBambooLeaves)

        val state = viewModel().state.value

        assertThat(state.stage).isEqualTo(KongiStage.Grown)
        assertThat(state.growth?.nextStage).isNull()
    }

    @Test
    fun state_habitCheckedElsewhere_updatesLeaves() = runTest {
        val viewModel = viewModel()

        habits.checkIns.value = filledDays(count = 9)

        assertThat(viewModel.state.value.growth?.bambooLeaves).isEqualTo(9)
    }

    @Test
    fun state_atNight_kongiSleepsAndWakesInTheMorning() = runTest {
        clock.instant = at(TODAY.atTime(23, 30))
        val viewModel = viewModel()
        assertThat(viewModel.state.value.mood).isEqualTo(KongiMood.Asleep)

        moveTo(TODAY.plusDays(1).atTime(6, 0))

        // The day before was filled, the day itself was not: one of two days, calm.
        assertThat(viewModel.state.value.mood).isEqualTo(KongiMood.Calm)
        assertThat(viewModel.state.value.today).isEqualTo(TODAY.plusDays(1))
    }

    @Test
    fun state_noPetStored_showsDefaultNameAndMilestonesOnly() = runTest {
        pets.pet.value = null

        val state = viewModel().state.value

        assertThat(state.content).isEqualTo(KongiRoomContent.READY)
        assertThat(state.name).isNull()
        assertThat(state.journal).containsExactly(
            GrowthJournalEntryUi(KongiStage.Baby, BECAME_BABY),
        )
    }

    @Test
    fun state_growthReadFails_showsLoadFailed() = runTest {
        val failing = object : PetRepository by pets {
            override fun observeMilestones(): Flow<List<GrowthMilestone>> =
                flow { throw IOException() }
        }

        val state = viewModel(petRepository = failing).state.value

        assertThat(state.content).isEqualTo(KongiRoomContent.LOAD_FAILED)
    }

    @Test
    fun state_petReadFails_showsLoadFailed() = runTest {
        val failing = object : PetRepository by pets {
            override fun observePet(): Flow<Pet?> = flow { throw IOException() }
        }

        val state = viewModel(petRepository = failing).state.value

        assertThat(state.content).isEqualTo(KongiRoomContent.LOAD_FAILED)
    }

    @Test
    fun state_moodReadFails_keepsRoomWithCalmKongi() = runTest {
        val failing = object : HabitRepository by habits {
            override fun observeHabits(): Flow<List<Habit>> = flow { throw IOException() }
        }

        val state = viewModel(habitRepository = failing).state.value

        assertThat(state.content).isEqualTo(KongiRoomContent.READY)
        assertThat(state.mood).isEqualTo(KongiMood.Calm)
        assertThat(state.growth?.bambooLeaves).isEqualTo(8)
    }

    @Test
    fun rename_opened_startsFromTheNameKongiHas() = runTest {
        val viewModel = viewModel()
        assertThat(viewModel.state.value.isRenaming).isFalse()

        viewModel.onAction(KongiRoomAction.OnRenameClick)

        assertThat(viewModel.state.value.isRenaming).isTrue()
        assertThat(viewModel.newName.text.toString()).isEqualTo("바오")
    }

    @Test
    fun rename_confirmed_changesTheNameAndCloses() = runTest {
        val viewModel = viewModel()
        viewModel.onAction(KongiRoomAction.OnRenameClick)
        viewModel.type(" 콩알이 ")

        viewModel.onAction(KongiRoomAction.OnRenameConfirm)

        assertThat(pets.pet.value).isEqualTo(Pet(name = "콩알이", adoptedOn = ADOPTED))
        assertThat(viewModel.state.value.name).isEqualTo("콩알이")
        assertThat(viewModel.state.value.isRenaming).isFalse()
    }

    @Test
    fun rename_dismissed_keepsTheNameAndForgetsWhatWasTyped() = runTest {
        val viewModel = viewModel()
        viewModel.onAction(KongiRoomAction.OnRenameClick)
        viewModel.type("콩알이")

        viewModel.onAction(KongiRoomAction.OnRenameDismiss)
        assertThat(viewModel.state.value.isRenaming).isFalse()
        assertThat(viewModel.state.value.name).isEqualTo("바오")

        viewModel.onAction(KongiRoomAction.OnRenameClick)
        assertThat(viewModel.newName.text.toString()).isEqualTo("바오")
    }

    @Test
    fun rename_blank_saysWhyUntilEdited() = runTest {
        val viewModel = viewModel()
        viewModel.onAction(KongiRoomAction.OnRenameClick)
        viewModel.type(" ")

        viewModel.onAction(KongiRoomAction.OnRenameConfirm)

        assertThat(viewModel.state.value.isRenaming).isTrue()
        assertThat(viewModel.state.value.newNameError)
            .isEqualTo(UiText.StringResource(R.string.kongi_room_name_blank))
        assertThat(pets.pet.value?.name).isEqualTo("바오")

        viewModel.type("콩")
        assertThat(viewModel.state.value.newNameError).isNull()
    }

    @Test
    fun rename_diskFull_staysOpenAndCanBeTriedAgain() = runTest {
        val viewModel = viewModel()
        viewModel.onAction(KongiRoomAction.OnRenameClick)
        viewModel.type("콩알이")
        pets.writeFailure = DataError.Local.DISK_FULL

        viewModel.onAction(KongiRoomAction.OnRenameConfirm)
        assertThat(viewModel.state.value.isRenaming).isTrue()
        assertThat(viewModel.state.value.newNameError).isNotNull()

        pets.writeFailure = null
        viewModel.onAction(KongiRoomAction.OnRenameConfirm)
        assertThat(viewModel.state.value.isRenaming).isFalse()
        assertThat(viewModel.state.value.name).isEqualTo("콩알이")
    }

    @Test
    fun rename_processRestored_keepsTheFieldOpen() = runTest {
        viewModel().onAction(KongiRoomAction.OnRenameClick)

        val restored = viewModel()

        assertThat(restored.state.value.isRenaming).isTrue()
    }

    @Test
    fun rename_noPetStored_isNotOpened() = runTest {
        pets.pet.value = null
        val viewModel = viewModel()

        viewModel.onAction(KongiRoomAction.OnRenameClick)

        assertThat(viewModel.state.value.isRenaming).isFalse()
    }

    /** Replaces the text and applies it, as the main thread's frame does for a real field. */
    private fun KongiRoomViewModel.type(text: String) {
        newName.setTextAndPlaceCursorAtEnd(text)
        Snapshot.sendApplyNotifications()
    }

    private companion object {
        val TODAY: LocalDate = LocalDate.of(2026, 12, 13)
        val ADOPTED: LocalDate = LocalDate.of(2025, 12, 20)
        val BECAME_BABY: LocalDate = LocalDate.of(2026, 1, 2)

        val WATER = Habit(
            id = HabitId(1),
            name = "물 한 잔",
            icon = HabitIcon.WATER,
            schedule = Schedule.Daily,
            dailyTarget = 1,
            reminderTimes = emptyList(),
            archived = false,
            createdOn = ADOPTED,
        )

        /** [count] filled days of [WATER], the last on the day before [TODAY]. */
        fun filledDays(count: Int): List<CheckIn> = (1..count).map { daysBack ->
            CheckIn(WATER.id, TODAY.minusDays(daysBack.toLong()), count = 1, target = 1)
        }
    }
}
