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

package com.debugyu.kongi.data.watchsync

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.doesNotContain
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isNotNull
import assertk.assertions.isNull
import assertk.assertions.isTrue
import com.debugyu.kongi.core.datalayer.DataLayerError
import com.debugyu.kongi.core.datalayer.FakeDataLayerItems
import com.debugyu.kongi.core.domain.DataError
import com.debugyu.kongi.core.domain.FakeAppClock
import com.debugyu.kongi.core.domain.FakeClockTicks
import com.debugyu.kongi.data.watchsync.protocol.WatchSyncFormat
import com.debugyu.kongi.data.watchsync.protocol.WatchSyncPaths
import com.debugyu.kongi.data.watchsync.protocol.dto.CheckActions
import com.debugyu.kongi.data.watchsync.protocol.dto.CheckRequestDto
import com.debugyu.kongi.data.watchsync.protocol.dto.CheckRequestsDto
import com.debugyu.kongi.data.watchsync.protocol.dto.HabitWeekDto
import com.debugyu.kongi.data.watchsync.protocol.dto.HomeAirDto
import com.debugyu.kongi.data.watchsync.protocol.dto.HomeFurnitureDto
import com.debugyu.kongi.data.watchsync.protocol.dto.KongiHomeDto
import com.debugyu.kongi.data.watchsync.protocol.dto.RecentDaysDto
import com.debugyu.kongi.data.watchsync.protocol.dto.TodayHabitDto
import com.debugyu.kongi.data.watchsync.protocol.dto.TodaySnapshotDto
import com.debugyu.kongi.domain.habit.model.CheckIn
import com.debugyu.kongi.domain.habit.model.Habit
import com.debugyu.kongi.domain.habit.model.HabitIcon
import com.debugyu.kongi.domain.habit.model.HabitId
import com.debugyu.kongi.domain.habit.model.Schedule
import com.debugyu.kongi.domain.habit.repository.FakeHabitRepository
import com.debugyu.kongi.domain.habit.repository.HabitRepository
import com.debugyu.kongi.domain.habit.usecase.CheckInHabitUseCase
import com.debugyu.kongi.domain.habit.usecase.ObserveHabitsOnUseCase
import com.debugyu.kongi.domain.habit.usecase.UndoCheckInUseCase
import com.debugyu.kongi.domain.house.model.Ambience
import com.debugyu.kongi.domain.house.model.Cabin
import com.debugyu.kongi.domain.house.model.CabinFloor
import com.debugyu.kongi.domain.house.model.CabinWallpaper
import com.debugyu.kongi.domain.house.model.EffectStrength
import com.debugyu.kongi.domain.house.model.Furniture
import com.debugyu.kongi.domain.house.model.HouseEffect
import com.debugyu.kongi.domain.house.model.HouseTime
import com.debugyu.kongi.domain.house.model.PlacedFurniture
import com.debugyu.kongi.domain.house.model.Yard
import com.debugyu.kongi.domain.house.model.YardBackdrop
import com.debugyu.kongi.domain.house.repository.FakeHouseRepository
import com.debugyu.kongi.domain.house.usecase.ObserveHouseUseCase
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.Pet
import com.debugyu.kongi.domain.pet.repository.FakePetRepository
import com.debugyu.kongi.domain.pet.usecase.ObserveKongiGrowthUseCase
import com.debugyu.kongi.domain.pet.usecase.ObserveKongiMoodUseCase
import com.debugyu.kongi.domain.pet.usecase.ObservePetUseCase
import com.debugyu.kongi.domain.pet.usecase.ObserveRecentCareUseCase
import com.debugyu.kongi.domain.settings.repository.FakeSettingsRepository
import com.debugyu.kongi.domain.settings.usecase.ObserveSettingsUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

@OptIn(ExperimentalCoroutinesApi::class)
internal class WatchSyncTest {

    private val today = LocalDate.of(2026, 12, 10)

    // Noon in Seoul.
    private val clock = FakeAppClock(Instant.parse("2026-12-10T03:00:00Z"), ZoneId.of("Asia/Seoul"))
    private val ticks = FakeClockTicks()
    private val items = FakeDataLayerItems()

    private val water = habit(id = 1, name = "물 마시기", icon = HabitIcon.WATER, dailyTarget = 1)
    private val book = habit(id = 2, name = "책 읽기", icon = HabitIcon.BOOK, dailyTarget = 3)
    private val habits = FakeHabitRepository(initialHabits = listOf(water, book))
    private val pets = FakePetRepository(initialPet = Pet("콩이", adoptedOn = today.minusDays(3)))
    private val settings = FakeSettingsRepository()
    private val house = FakeHouseRepository()

    private fun habit(id: Long, name: String, icon: HabitIcon, dailyTarget: Int) = Habit(
        id = HabitId(id),
        name = name,
        icon = icon,
        schedule = Schedule.Daily,
        dailyTarget = dailyTarget,
        reminderTimes = emptyList(),
        archived = false,
        createdOn = today.minusDays(3),
    )

    private fun newSync(scope: CoroutineScope, habits: HabitRepository = this.habits) = WatchSync(
        scope = scope,
        items = items,
        snapshots = TodaySnapshotSource(
            clock = clock,
            clockTicks = ticks,
            observeHabitsOn = ObserveHabitsOnUseCase(habits, clock),
            observeKongiMood = ObserveKongiMoodUseCase(habits, clock),
            observeRecentCare = ObserveRecentCareUseCase(habits, clock),
            observeKongiGrowth = ObserveKongiGrowthUseCase(habits, pets),
            observePet = ObservePetUseCase(pets),
            observeHouse = ObserveHouseUseCase(house),
            observeSettings = ObserveSettingsUseCase(settings),
        ),
        checkInHabit = CheckInHabitUseCase(habits, clock),
        undoCheckIn = UndoCheckInUseCase(habits, clock),
    )

    /**
     * Starts a [WatchSync] in a scope shaped like the app's: a `SupervisorJob` with no exception
     * handler, so an exception that escapes it reaches `runTest` and fails the test. Cancel the
     * returned job at the end: the snapshot collector never completes.
     */
    private fun TestScope.start(
        habits: HabitRepository = this@WatchSyncTest.habits,
    ): Pair<WatchSync, Job> {
        val job = SupervisorJob()
        val sync = newSync(CoroutineScope(job + UnconfinedTestDispatcher(testScheduler)), habits)
        sync.initialize()
        return sync to job
    }

    private fun published(): TodaySnapshotDto? =
        items.own[WatchSyncPaths.TODAY]?.let { WatchSyncFormat.decodeSnapshot(it) }

    private fun request(
        id: String,
        habitId: Long = water.id.value,
        date: LocalDate = today,
        action: String = CheckActions.CHECK,
    ) = CheckRequestDto(id = id, habitId = habitId, date = date.toString(), action = action)

    /** Sets what each paired watch lists, one list per watch. */
    private fun watchesList(vararg lists: List<CheckRequestDto>) {
        items.peers[WatchSyncPaths.CHECK_REQUESTS] =
            lists.map { WatchSyncFormat.encode(CheckRequestsDto(it)) }
    }

    private fun countOn(habit: Habit, date: LocalDate = today): Int =
        habits.checkIns.value.find { it.habitId == habit.id && it.date == date }?.count ?: 0

    @Test
    fun publish_daysBeforeToday_tellsTheWatchHowTheyWent() = runTest {
        habits.checkIn(water.id, today.minusDays(1))
        val (_, job) = start()

        assertThat(published()?.kongi?.recentDays).isEqualTo(RecentDaysDto(due = 4, filled = 1))
        job.cancel()
    }

    @Test
    fun publish_growingKongi_tellsTheLeavesItStillNeeds() = runTest {
        habits.checkIn(water.id, today)
        val (_, job) = start()

        assertThat(published()?.kongi?.leavesToNextStage).isEqualTo(6)
        job.cancel()
    }

    @Test
    fun publish_roomArrangedAnew_sendsItAgain() = runTest {
        val (_, job) = start()
        assertThat(published()?.kongi?.home?.furniture?.size)
            .isEqualTo(Cabin.Default.furniture.size)

        val room = Cabin.Default.copy(
            view = YardBackdrop.SummerSea,
            furniture = listOf(PlacedFurniture(Furniture.Bed, 40, 20, flipped = true)),
            wallpaper = CabinWallpaper.Clouds,
            floor = CabinFloor.OiledPaper,
        ).recolor(Furniture.Bed)
        house.saveCabin(room)
        house.saveAmbience(
            Ambience(
                effects = setOf(HouseEffect.Steam, HouseEffect.Rain),
                strength = EffectStrength.Strong,
                time = HouseTime.Dusk,
                changesDaily = true,
            ),
        )

        assertThat(published()?.kongi?.home).isEqualTo(
            KongiHomeDto(
                view = "SummerSea",
                wallpaper = "Clouds",
                floor = "OiledPaper",
                furniture = listOf(HomeFurnitureDto("Bed", 40, 20, flipped = true)),
                colors = mapOf("Bed" to "Green"),
                air = HomeAirDto(
                    effects = listOf("Rain", "Steam"),
                    strength = "Strong",
                    time = "Dusk",
                    changesDaily = true,
                ),
            ),
        )
        job.cancel()
    }

    @Test
    fun publish_yardArrangedAnew_sendsNothing() = runTest {
        val (_, job) = start()
        val before = items.writes.size

        house.saveYard(Yard.Default.copy(items = emptyList()))

        assertThat(items.writes.size).isEqualTo(before)
        job.cancel()
    }

    @Test
    fun publish_everythingDeleted_takesTheRoomBackWithKongi() = runTest {
        val (_, job) = start()
        assertThat(published()?.kongi?.home).isNotNull()

        pets.pet.value = null

        assertThat(items.own[WatchSyncPaths.TODAY]!!.decodeToString()).doesNotContain("Rug")
        job.cancel()
    }

    @Test
    fun publish_vibrationTurnedOff_tellsTheWatch() = runTest {
        val (_, job) = start()
        assertThat(published()?.hapticsEnabled).isEqualTo(true)

        settings.setHapticsEnabled(false)

        assertThat(published()?.hapticsEnabled).isEqualTo(false)
        job.cancel()
    }

    @Test
    fun initialize_publishesTodaysHabitsAndKongi() = runTest {
        val (_, job) = start()

        val snapshot = published()
        assertThat(snapshot).isNotNull()
        assertThat(snapshot!!.date).isEqualTo("2026-12-10")
        assertThat(snapshot.habits).containsExactly(
            TodayHabitDto(id = 1, name = "물 마시기", icon = "WATER", count = 0, target = 1),
            TodayHabitDto(id = 2, name = "책 읽기", icon = "BOOK", count = 0, target = 3),
        )
        assertThat(snapshot.kongi?.name).isEqualTo("콩이")
        assertThat(snapshot.kongi?.stage).isEqualTo("Newborn")
        assertThat(KongiMood.entries.map { it.name }.contains(snapshot.kongi?.mood)).isTrue()
        assertThat(snapshot.handledRequestIds).isEmpty()
        job.cancel()
    }

    @Test
    fun initialize_kongiNotAdopted_publishesWithoutKongi() = runTest {
        pets.pet.value = null

        val (_, job) = start()

        assertThat(published()?.kongi).isNull()
        job.cancel()
    }

    @Test
    fun habitDoneSomeTimesAWeek_publishesTheSameWeekBeforeAndAfterTodayIsFilled() = runTest {
        // The week starts on Sunday 6 December, so one of its two days is done before today.
        val gym = water.copy(
            schedule = Schedule.TimesPerWeek(2),
            createdOn = today.minusWeeks(2),
        )
        habits.habits.value = listOf(gym)
        habits.checkIns.value = listOf(CheckIn(gym.id, today.minusDays(1), count = 1, target = 1))
        val week = HabitWeekDto(filledBefore = 1, target = 2, isNeeded = false)
        val (_, job) = start()

        assertThat(published()?.habits?.single()?.week).isEqualTo(week)

        habits.checkIn(gym.id, today)

        assertThat(published()?.habits?.single()?.count).isEqualTo(1)
        assertThat(published()?.habits?.single()?.week).isEqualTo(week)
        job.cancel()
    }

    @Test
    fun checkInOnPhone_republishesTheNewCount() = runTest {
        val (_, job) = start()

        habits.checkIn(book.id, today)

        assertThat(published()?.habits?.last()?.count).isEqualTo(1)
        job.cancel()
    }

    @Test
    fun clockPassesMidnight_publishesTheNextDay() = runTest {
        val (_, job) = start()

        clock.instant = Instant.parse("2026-12-10T15:00:00Z")
        ticks.tick()

        assertThat(published()?.date).isEqualTo("2026-12-11")
        job.cancel()
    }

    @Test
    fun initialize_requestWaitingFromBefore_appliesItAndConfirmsIt() = runTest {
        watchesList(listOf(request("a1")))

        val (_, job) = start()

        assertThat(countOn(water)).isEqualTo(1)
        assertThat(published()?.handledRequestIds).isEqualTo(listOf("a1"))
        assertThat(published()?.habits?.first()?.count).isEqualTo(1)
        job.cancel()
    }

    @Test
    fun onPeerItemsChanged_newRequest_appliesItAndConfirmsIt() = runTest {
        val (sync, job) = start()
        watchesList(listOf(request("a1", habitId = book.id.value)))

        sync.onPeerItemsChanged()

        assertThat(countOn(book)).isEqualTo(1)
        assertThat(published()?.handledRequestIds).isEqualTo(listOf("a1"))
        job.cancel()
    }

    @Test
    fun onPeerItemsChanged_newRequest_neverPublishesTheCountWithoutTheId() = runTest {
        val (sync, job) = start()
        watchesList(listOf(request("a1")))

        sync.onPeerItemsChanged()

        // The watch adds its unconfirmed taps on top: either half alone would show a wrong count.
        val snapshots = items.writes
            .filter { it.first == WatchSyncPaths.TODAY }
            .mapNotNull { WatchSyncFormat.decodeSnapshot(it.second) }
        snapshots.forEach { snapshot ->
            val counted = snapshot.habits.first().count == 1
            val confirmed = "a1" in snapshot.handledRequestIds
            assertThat(counted).isEqualTo(confirmed)
        }
        assertThat(snapshots.last().handledRequestIds).isEqualTo(listOf("a1"))
        job.cancel()
    }

    @Test
    fun onPeerItemsChanged_nothingNew_publishesTheCurrentDay() = runTest {
        val (sync, job) = start()
        // The phone missed midnight, as it does when its process was not running.
        clock.instant = Instant.parse("2026-12-10T15:00:00Z")

        sync.onPeerItemsChanged()

        assertThat(published()?.date).isEqualTo("2026-12-11")
        job.cancel()
    }

    @Test
    fun onPeerItemsChanged_sameListAgain_appliesEachRequestOnce() = runTest {
        val (sync, job) = start()
        watchesList(listOf(request("a1", habitId = book.id.value)))

        sync.onPeerItemsChanged()
        sync.onPeerItemsChanged()

        assertThat(countOn(book)).isEqualTo(1)
        job.cancel()
    }

    @Test
    fun onPeerItemsChanged_duplicateIdInList_appliesItOnce() = runTest {
        val (sync, job) = start()
        val tap = request("a1", habitId = book.id.value)
        watchesList(listOf(tap, tap))

        sync.onPeerItemsChanged()

        assertThat(countOn(book)).isEqualTo(1)
        job.cancel()
    }

    @Test
    fun restart_requestConfirmedBeforeRestart_isNotAppliedAgain() = runTest {
        items.own[WatchSyncPaths.TODAY] = WatchSyncFormat.encode(
            TodaySnapshotDto(date = "2026-12-10", handledRequestIds = listOf("a1")),
        )
        watchesList(listOf(request("a1")))

        val (_, job) = start()

        assertThat(countOn(water)).isEqualTo(0)
        assertThat(published()?.handledRequestIds).isEqualTo(listOf("a1"))
        job.cancel()
    }

    @Test
    fun restart_ownSnapshotUnreadable_waitsInsteadOfApplyingAgain() = runTest {
        items.own[WatchSyncPaths.TODAY] = WatchSyncFormat.encode(
            TodaySnapshotDto(date = "2026-12-10", handledRequestIds = listOf("a1")),
        )
        watchesList(listOf(request("a1")))
        items.ownReadFailure = DataLayerError.FAILED
        val (sync, job) = start()

        assertThat(countOn(water)).isEqualTo(0)

        items.ownReadFailure = null
        sync.onPeerItemsChanged()

        assertThat(countOn(water)).isEqualTo(0)
        assertThat(published()?.handledRequestIds).isEqualTo(listOf("a1"))
        assertThat(published()?.habits?.first()?.count).isEqualTo(0)
        job.cancel()
    }

    @Test
    fun onPeerItemsChanged_watchDroppedConfirmedRequest_dropsItsId() = runTest {
        watchesList(listOf(request("a1")))
        val (sync, job) = start()

        watchesList(emptyList())
        sync.onPeerItemsChanged()

        assertThat(published()?.handledRequestIds).isEqualTo(emptyList())
        assertThat(countOn(water)).isEqualTo(1)
        job.cancel()
    }

    @Test
    fun onPeerItemsChanged_undoRequest_takesOneCompletionBack() = runTest {
        habits.checkIns.value = listOf(CheckIn(book.id, today, count = 2, target = 3))
        val (sync, job) = start()
        watchesList(listOf(request("u1", habitId = book.id.value, action = CheckActions.UNDO)))

        sync.onPeerItemsChanged()

        assertThat(countOn(book)).isEqualTo(1)
        job.cancel()
    }

    @Test
    fun onPeerItemsChanged_requestForEarlierDay_fillsThatDay() = runTest {
        val (sync, job) = start()
        val yesterday = today.minusDays(1)
        watchesList(listOf(request("a1", date = yesterday)))

        sync.onPeerItemsChanged()

        assertThat(countOn(water, yesterday)).isEqualTo(1)
        assertThat(countOn(water)).isEqualTo(0)
        job.cancel()
    }

    @Test
    fun onPeerItemsChanged_requestsFromTwoWatches_appliesBoth() = runTest {
        val (sync, job) = start()
        watchesList(
            listOf(request("a1", habitId = water.id.value)),
            listOf(request("b1", habitId = book.id.value)),
        )

        sync.onPeerItemsChanged()

        assertThat(countOn(water)).isEqualTo(1)
        assertThat(countOn(book)).isEqualTo(1)
        assertThat(published()?.handledRequestIds).isEqualTo(listOf("a1", "b1"))
        job.cancel()
    }

    @Test
    fun onPeerItemsChanged_habitDeletedMeanwhile_confirmsWithoutWriting() = runTest {
        val (sync, job) = start()
        watchesList(listOf(request("a1", habitId = 99)))

        sync.onPeerItemsChanged()

        assertThat(habits.checkIns.value).isEmpty()
        assertThat(published()?.handledRequestIds).isEqualTo(listOf("a1"))
        job.cancel()
    }

    @Test
    fun onPeerItemsChanged_requestsThatCannotBeRead_areConfirmedAndDropped() = runTest {
        val (sync, job) = start()
        watchesList(
            listOf(
                request("bad-date").copy(date = "yesterday"),
                request("bad-action", action = "check-twice"),
            ),
        )

        sync.onPeerItemsChanged()

        assertThat(habits.checkIns.value).isEmpty()
        assertThat(published()?.handledRequestIds).isEqualTo(listOf("bad-action", "bad-date"))
        job.cancel()
    }

    @Test
    fun onPeerItemsChanged_storageFails_triesTheRequestAgainNextTime() = runTest {
        val (sync, job) = start()
        watchesList(listOf(request("a1")))
        habits.writeFailure = DataError.Local.DISK_FULL

        sync.onPeerItemsChanged()

        assertThat(published()?.handledRequestIds).isEqualTo(emptyList())

        habits.writeFailure = null
        sync.onPeerItemsChanged()

        assertThat(countOn(water)).isEqualTo(1)
        assertThat(published()?.handledRequestIds).isEqualTo(listOf("a1"))
        job.cancel()
    }

    @Test
    fun onPeerItemsChanged_oneListUnreadable_appliesTheOthers() = runTest {
        val (sync, job) = start()
        items.peers[WatchSyncPaths.CHECK_REQUESTS] = listOf(
            byteArrayOf(0x00),
            WatchSyncFormat.encode(CheckRequestsDto(listOf(request("a1")))),
        )

        sync.onPeerItemsChanged()

        assertThat(countOn(water)).isEqualTo(1)
        job.cancel()
    }

    @Test
    fun dataLayerUnavailable_keepsRunningAndPublishesOnceItIsBack() = runTest {
        items.failure = DataLayerError.UNAVAILABLE
        watchesList(listOf(request("a1")))
        val (sync, job) = start()

        sync.onPeerItemsChanged()

        assertThat(published()).isNull()
        assertThat(habits.checkIns.value).isEmpty()
        assertThat(job.children.any()).isTrue()

        items.failure = null
        habits.checkIn(book.id, today)

        assertThat(published()?.habits?.last()?.count).isEqualTo(1)
        job.cancel()
    }

    @Test
    fun readFails_stopsWithoutCrashing() = runTest {
        val failing = object : HabitRepository by habits {
            override fun observeHabits(): Flow<List<Habit>> =
                flow { throw IllegalStateException("habit.db could not be opened") }
        }

        val (_, job) = start(failing)

        assertThat(published()).isNull()
        assertThat(job.children.any()).isFalse()
    }
}
