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

package com.debugyu.kongi.feature.decorate.impl

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import assertk.assertThat
import assertk.assertions.containsExactlyInAnyOrder
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isNotNull
import assertk.assertions.isNull
import assertk.assertions.isTrue
import com.debugyu.kongi.core.domain.DataError
import com.debugyu.kongi.core.domain.EmptyOutcome
import com.debugyu.kongi.core.domain.FakeAppClock
import com.debugyu.kongi.core.domain.FakeClockTicks
import com.debugyu.kongi.core.domain.Outcome
import com.debugyu.kongi.core.presentation.UiText
import com.debugyu.kongi.core.presentation.toUiText
import com.debugyu.kongi.domain.habit.model.CheckIn
import com.debugyu.kongi.domain.habit.model.Habit
import com.debugyu.kongi.domain.habit.model.HabitIcon
import com.debugyu.kongi.domain.habit.model.HabitId
import com.debugyu.kongi.domain.habit.model.Schedule
import com.debugyu.kongi.domain.habit.repository.FakeHabitRepository
import com.debugyu.kongi.domain.habit.repository.HabitRepository
import com.debugyu.kongi.domain.house.error.HouseError
import com.debugyu.kongi.domain.house.model.Ambience
import com.debugyu.kongi.domain.house.model.Cabin
import com.debugyu.kongi.domain.house.model.CabinFloor
import com.debugyu.kongi.domain.house.model.CabinWallpaper
import com.debugyu.kongi.domain.house.model.EffectStrength
import com.debugyu.kongi.domain.house.model.Furniture
import com.debugyu.kongi.domain.house.model.House
import com.debugyu.kongi.domain.house.model.HouseEffect
import com.debugyu.kongi.domain.house.model.HouseItem
import com.debugyu.kongi.domain.house.model.HousePlace
import com.debugyu.kongi.domain.house.model.HouseTime
import com.debugyu.kongi.domain.house.model.ItemColor
import com.debugyu.kongi.domain.house.model.PlacedFurniture
import com.debugyu.kongi.domain.house.model.Snack
import com.debugyu.kongi.domain.house.model.Yard
import com.debugyu.kongi.domain.house.model.YardBackdrop
import com.debugyu.kongi.domain.house.model.YardFence
import com.debugyu.kongi.domain.house.model.YardGround
import com.debugyu.kongi.domain.house.model.YardItem
import com.debugyu.kongi.domain.house.repository.FakeHouseRepository
import com.debugyu.kongi.domain.house.repository.HouseRepository
import com.debugyu.kongi.domain.house.usecase.BringHomeItemUseCase
import com.debugyu.kongi.domain.house.usecase.GiveSnackUseCase
import com.debugyu.kongi.domain.house.usecase.ObserveHouseUseCase
import com.debugyu.kongi.domain.house.usecase.ObserveLeafBalanceUseCase
import com.debugyu.kongi.domain.house.usecase.ObserveOwnedItemsUseCase
import com.debugyu.kongi.domain.house.usecase.SaveAmbienceUseCase
import com.debugyu.kongi.domain.house.usecase.SaveCabinUseCase
import com.debugyu.kongi.domain.house.usecase.SaveYardUseCase
import com.debugyu.kongi.domain.pet.repository.FakePetRepository
import com.debugyu.kongi.domain.pet.usecase.ObserveKongiGrowthUseCase
import com.debugyu.kongi.domain.pet.usecase.ObserveKongiMoodUseCase
import com.debugyu.kongi.feature.decorate.impl.model.DecorateNotice
import com.debugyu.kongi.feature.decorate.impl.model.DecorateSection
import com.debugyu.kongi.feature.decorate.impl.model.ItemStatus
import com.debugyu.kongi.feature.decorate.impl.model.effects
import com.debugyu.kongi.feature.decorate.impl.model.items
import com.debugyu.kongi.ui.house.SceneLight
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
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
import java.time.ZoneId

@OptIn(ExperimentalCoroutinesApi::class)
internal class DecorateViewModelTest {

    private val seoul = ZoneId.of("Asia/Seoul")
    private val clock =
        FakeAppClock(instant = MONDAY.atTime(12, 0).atZone(seoul).toInstant(), zone = seoul)
    private val ticks = FakeClockTicks()
    private val habits = FakeHabitRepository(initialHabits = listOf(WATER))
    private val pets = FakePetRepository()
    private val houses = FakeHouseRepository()

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        earnLeaves(45)
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun earnLeaves(count: Int) {
        habits.checkIns.value = List(count) { day ->
            CheckIn(WATER.id, MONDAY.minusDays(day.toLong()), count = 1, target = 1)
        }
    }

    private fun TestScope.viewModel(
        repository: HouseRepository = houses,
        habits: HabitRepository = this@DecorateViewModelTest.habits,
        startsInYard: Boolean = false,
        savedState: SavedStateHandle = SavedStateHandle(),
    ): DecorateViewModel {
        val viewModel = DecorateViewModel(
            startsInYard = startsInYard,
            savedStateHandle = savedState,
            clock = clock,
            clockTicks = ticks,
            observeHouse = ObserveHouseUseCase(repository),
            observeOwnedItems = ObserveOwnedItemsUseCase(repository),
            observeLeafBalance = ObserveLeafBalanceUseCase(habits, repository),
            observeKongiGrowth = ObserveKongiGrowthUseCase(habits, pets),
            observeKongiMood = ObserveKongiMoodUseCase(habits, clock),
            bringHome = BringHomeItemUseCase(habits, repository),
            giveSnack = GiveSnackUseCase(habits, repository),
            saveCabin = SaveCabinUseCase(repository),
            saveYard = SaveYardUseCase(repository),
            saveAmbience = SaveAmbienceUseCase(repository),
            appScope = TestScope(UnconfinedTestDispatcher(testScheduler)),
        )
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.state.collect {}
        }
        return viewModel
    }

    private val DecorateViewModel.now get() = state.value

    private fun DecorateState.statusOf(item: HouseItem) = items.single { it.item == item }.status

    private val savedCabin get() = houses.house.value.cabin
    private val savedYard get() = houses.house.value.yard
    private val savedAmbience get() = houses.house.value.ambience

    @Test
    fun state_loaded_showsTheRoomAndAllFurniture() = runTest {
        val state = viewModel().now

        assertThat(state.isLoading).isFalse()
        assertThat(state.cabin).isEqualTo(Cabin.Default)
        assertThat(state.leaves).isEqualTo(45)
        assertThat(state.canUndo).isFalse()
        assertThat(state.items.map { it.item })
            .containsExactlyInAnyOrder(*Furniture.entries.toTypedArray())
        assertThat(
            state.items.filter {
                it.status == ItemStatus.ForLeaves
            }.map { it.item },
        )
            .containsExactlyInAnyOrder(Furniture.Sofa, Furniture.Desk, Furniture.FloorLamp)
        assertThat(state.statusOf(Furniture.Bed)).isEqualTo(ItemStatus.InUse)
    }

    @Test
    fun hour_reachesTheEvening_changesTheLight() = runTest {
        val viewModel = viewModel()
        assertThat(viewModel.now.conditions.light).isEqualTo(SceneLight.Day)

        clock.instant = MONDAY.atTime(21, 0).atZone(seoul).toInstant()
        ticks.tick()

        assertThat(viewModel.now.conditions.light).isEqualTo(SceneLight.Night)
    }

    /** Saving over a room that could not be read would lose it. */
    @Test
    fun house_cannotBeRead_offersNothingToChange() = runTest {
        val broken = object : HouseRepository by houses {
            override fun observeHouse(): Flow<House> = flow { throw IOException() }
        }
        val viewModel = viewModel(broken)

        viewModel.onAction(DecorateAction.OnPutAway(Furniture.Rug))

        assertThat(viewModel.now.isUnavailable).isTrue()
        assertThat(savedCabin).isEqualTo(Cabin.Default)
    }

    @Test
    fun move_pieceOfTheRoom_isSavedAndPicked() = runTest {
        val viewModel = viewModel()

        viewModel.onAction(DecorateAction.OnMove(CUSHION_MOVED))

        assertThat(viewModel.now.cabin[Furniture.Cushion]).isEqualTo(CUSHION_MOVED)
        assertThat(viewModel.now.picked).isEqualTo(Furniture.Cushion)
        assertThat(savedCabin[Furniture.Cushion]).isEqualTo(CUSHION_MOVED)
    }

    @Test
    fun move_pieceThatIsNotInTheRoom_changesNothing() = runTest {
        val viewModel = viewModel()

        viewModel.onAction(
            DecorateAction.OnMove(PlacedFurniture(Furniture.Sofa, column = 3, row = 30)),
        )

        assertThat(viewModel.now.cabin).isEqualTo(Cabin.Default)
        assertThat(viewModel.now.canUndo).isFalse()
        assertThat(viewModel.now.picked).isNull()
    }

    /** Tapping the floor right under a picked piece asks for the place it has. */
    @Test
    fun move_toWhereItIs_isNoChange() = runTest {
        val viewModel = viewModel()

        viewModel.onAction(DecorateAction.OnMove(Cabin.Default[Furniture.Bed]!!))

        assertThat(viewModel.now.canUndo).isFalse()
        assertThat(savedCabin).isEqualTo(Cabin.Default)
        assertThat(viewModel.now.picked).isEqualTo(Furniture.Bed)
    }

    @Test
    fun flip_piece_isSaved() = runTest {
        val viewModel = viewModel()

        viewModel.onAction(DecorateAction.OnFlip(Furniture.Bed))

        assertThat(savedCabin[Furniture.Bed]!!.flipped).isTrue()
    }

    @Test
    fun colour_changed_isSavedShownInTheListAndTakenBack() = runTest {
        val viewModel = viewModel()

        viewModel.onAction(DecorateAction.OnColorClick(Furniture.Bed))

        assertThat(savedCabin.colorOf(Furniture.Bed)).isEqualTo(ItemColor.Green)
        assertThat(viewModel.now.items.single { it.item == Furniture.Bed }.color)
            .isEqualTo(ItemColor.Green)

        viewModel.onAction(DecorateAction.OnUndoClick)

        assertThat(savedCabin).isEqualTo(Cabin.Default)
        assertThat(viewModel.now.canUndo).isFalse()
    }

    @Test
    fun colour_pieceInOneLookOnly_isNoChange() = runTest {
        val viewModel = viewModel()

        viewModel.onAction(DecorateAction.OnColorClick(Furniture.Stove))

        assertThat(viewModel.now.canUndo).isFalse()
        assertThat(savedCabin).isEqualTo(Cabin.Default)
    }

    @Test
    fun putAway_piece_leavesTheRoomButStaysTheUsers() = runTest {
        val viewModel = viewModel()
        viewModel.onAction(DecorateAction.OnPick(Furniture.Rug))

        viewModel.onAction(DecorateAction.OnPutAway(Furniture.Rug))

        assertThat(savedCabin[Furniture.Rug]).isNull()
        assertThat(viewModel.now.statusOf(Furniture.Rug)).isEqualTo(ItemStatus.Owned)
        assertThat(viewModel.now.picked).isNull()
    }

    @Test
    fun notice_putAwayAndUndo_saysWhatHappenedUntilTheNextAction() = runTest {
        val viewModel = viewModel()

        viewModel.onAction(DecorateAction.OnPutAway(Furniture.Rug))
        assertThat(viewModel.now.notice).isEqualTo(DecorateNotice.PutAway(Furniture.Rug))
        viewModel.onAction(DecorateAction.OnPutAway(Furniture.Clock))
        assertThat(viewModel.now.notice).isEqualTo(DecorateNotice.PutAway(Furniture.Clock))

        viewModel.onAction(DecorateAction.OnUndoClick)
        assertThat(viewModel.now.notice).isEqualTo(DecorateNotice.Undone(stepsLeft = 1))
        viewModel.onAction(DecorateAction.OnUndoClick)
        assertThat(viewModel.now.notice).isEqualTo(DecorateNotice.Undone(stepsLeft = 0))
        viewModel.onAction(DecorateAction.OnUndoClick)
        assertThat(viewModel.now.notice).isNull()
    }

    @Test
    fun click_pieceThatWasPutAway_putsItBackAndPicksIt() = runTest {
        val viewModel = viewModel()
        viewModel.onAction(DecorateAction.OnPutAway(Furniture.Rug))

        viewModel.onAction(DecorateAction.OnItemClick(Furniture.Rug))

        assertThat(savedCabin[Furniture.Rug]).isEqualTo(Cabin.Default[Furniture.Rug])
        assertThat(viewModel.now.picked).isEqualTo(Furniture.Rug)
    }

    @Test
    fun click_pieceInTheRoom_picksItAndChangesNothing() = runTest {
        val viewModel = viewModel()

        viewModel.onAction(DecorateAction.OnItemClick(Furniture.Clock))

        assertThat(viewModel.now.picked).isEqualTo(Furniture.Clock)
        assertThat(viewModel.now.canUndo).isFalse()
    }

    @Test
    fun undo_severalChanges_takesThemBackOneByOneAndSaves() = runTest {
        val viewModel = viewModel()
        viewModel.onAction(DecorateAction.OnMove(CUSHION_MOVED))
        viewModel.onAction(DecorateAction.OnFlip(Furniture.Cushion))
        viewModel.onAction(DecorateAction.OnPutAway(Furniture.Cushion))

        viewModel.onAction(DecorateAction.OnUndoClick)
        assertThat(savedCabin[Furniture.Cushion]).isEqualTo(CUSHION_MOVED.copy(flipped = true))
        viewModel.onAction(DecorateAction.OnUndoClick)
        assertThat(savedCabin[Furniture.Cushion]).isEqualTo(CUSHION_MOVED)
        viewModel.onAction(DecorateAction.OnUndoClick)
        viewModel.onAction(DecorateAction.OnUndoClick)

        assertThat(savedCabin).isEqualTo(Cabin.Default)
        assertThat(viewModel.now.canUndo).isFalse()
    }

    @Test
    fun offer_accepted_spendsLeavesAndPutsThePieceInTheRoom() = runTest {
        val viewModel = viewModel()
        viewModel.onAction(DecorateAction.OnItemClick(Furniture.Sofa))
        assertThat(viewModel.now.offer).isEqualTo(Furniture.Sofa)
        assertThat(houses.purchases.value).isEmpty()

        viewModel.onAction(DecorateAction.OnOfferAccept)

        val state = viewModel.now
        assertThat(state.offer).isNull()
        assertThat(state.leaves).isEqualTo(5)
        assertThat(state.purchases).isEqualTo(1)
        assertThat(state.picked).isEqualTo(Furniture.Sofa)
        assertThat(savedCabin[Furniture.Sofa]).isNotNull()
    }

    @Test
    fun offer_dismissed_spendsNothing() = runTest {
        val viewModel = viewModel()
        viewModel.onAction(DecorateAction.OnItemClick(Furniture.Sofa))

        viewModel.onAction(DecorateAction.OnOfferDismiss)

        assertThat(viewModel.now.offer).isNull()
        assertThat(viewModel.now.leaves).isEqualTo(45)
        assertThat(viewModel.now.cabin).isEqualTo(Cabin.Default)
    }

    @Test
    fun offer_acceptedTwiceInARow_paysOnce() = runTest {
        earnLeaves(100)
        val viewModel = viewModel()
        viewModel.onAction(DecorateAction.OnItemClick(Furniture.Sofa))

        viewModel.onAction(DecorateAction.OnOfferAccept)
        viewModel.onAction(DecorateAction.OnOfferAccept)

        assertThat(viewModel.now.leaves).isEqualTo(60)
        assertThat(viewModel.now.purchases).isEqualTo(1)
    }

    /** The list still says it costs leaves while the first purchase is being stored. */
    @Test
    fun offer_madeAgainWhileStillPaying_paysOnceAndPutsOneInTheRoom() = runTest {
        earnLeaves(100)
        val slow = SlowHouse(houses)
        val viewModel = viewModel(slow)
        repeat(2) {
            viewModel.onAction(DecorateAction.OnItemClick(Furniture.Sofa))
            viewModel.onAction(DecorateAction.OnOfferAccept)
        }

        slow.gate.complete(Unit)

        assertThat(viewModel.now.leaves).isEqualTo(60)
        assertThat(viewModel.now.purchases).isEqualTo(1)
        assertThat(savedCabin.furniture.count { it.item == Furniture.Sofa }).isEqualTo(1)
    }

    @Test
    fun offer_failedBefore_canBeAcceptedAgain() = runTest {
        val viewModel = viewModel()
        houses.writeFailure = DataError.Local.UNKNOWN
        viewModel.onAction(DecorateAction.OnItemClick(Furniture.Sofa))
        viewModel.onAction(DecorateAction.OnOfferAccept)

        houses.writeFailure = null
        viewModel.onAction(DecorateAction.OnItemClick(Furniture.Sofa))
        viewModel.onAction(DecorateAction.OnOfferAccept)

        assertThat(viewModel.now.purchases).isEqualTo(1)
        assertThat(viewModel.now.leaves).isEqualTo(5)
    }

    /** Leaves may have gone since the screen last heard how many there are. */
    @Test
    fun offer_notEnoughLeavesAfterAll_saysSo() = runTest {
        val short = object : HouseRepository by houses {
            override suspend fun bringHome(
                item: HouseItem,
                earnedLeaves: Int,
            ): Outcome<Boolean, DataError.Local> = Outcome.Success(false)
        }
        val viewModel = viewModel(short)
        viewModel.onAction(DecorateAction.OnItemClick(Furniture.Sofa))

        viewModel.onAction(DecorateAction.OnOfferAccept)

        assertThat(viewModel.now.userMessage)
            .isEqualTo(UiText.StringResource(R.string.decorate_not_enough_leaves))
        assertThat(viewModel.now.cabin).isEqualTo(Cabin.Default)
        assertThat(viewModel.now.purchases).isEqualTo(0)
    }

    @Test
    fun offer_leavesCannotBeReadWhilePaying_spendsNothingAndSaysSo() = runTest {
        var isBroken = false
        val fragile = object : HabitRepository by habits {
            override fun observeEarnedLeafCount(): Flow<Int> =
                if (isBroken) flow { throw IOException() } else habits.observeEarnedLeafCount()
        }
        val viewModel = viewModel(habits = fragile)
        viewModel.onAction(DecorateAction.OnItemClick(Furniture.Sofa))
        isBroken = true

        viewModel.onAction(DecorateAction.OnOfferAccept)

        assertThat(viewModel.now.userMessage).isEqualTo(HouseError.STORAGE.toUiText())
        assertThat(houses.purchases.value).isEmpty()
        assertThat(viewModel.now.cabin).isEqualTo(Cabin.Default)
    }

    @Test
    fun snack_accepted_spendsLeavesAndIsNothingToUndo() = runTest {
        val viewModel = viewModel()
        viewModel.onAction(DecorateAction.OnPick(Furniture.Bed))
        viewModel.onAction(DecorateAction.OnSnackClick(Snack.Watermelon))
        assertThat(viewModel.now.snackOffer).isEqualTo(Snack.Watermelon)
        assertThat(viewModel.now.offer).isNull()
        assertThat(houses.snacks.value).isEmpty()

        viewModel.onAction(DecorateAction.OnOfferAccept)

        val state = viewModel.now
        assertThat(state.snackOffer).isNull()
        assertThat(state.leaves).isEqualTo(45 - Snack.Watermelon.price)
        assertThat(state.purchases).isEqualTo(1)
        assertThat(state.snacksGiven).isEqualTo(1)
        assertThat(state.lastSnack).isEqualTo(Snack.Watermelon)
        assertThat(state.picked).isNull()
        assertThat(state.canUndo).isFalse()
        assertThat(state.cabin).isEqualTo(Cabin.Default)
    }

    /** The second tap on the button of the dialog comes before it is gone. */
    @Test
    fun snack_acceptedTwiceInARow_isGivenOnce() = runTest {
        val viewModel = viewModel()
        viewModel.onAction(DecorateAction.OnSnackClick(Snack.IcePop))

        viewModel.onAction(DecorateAction.OnOfferAccept)
        viewModel.onAction(DecorateAction.OnOfferAccept)

        assertThat(houses.snacks.value).isEqualTo(listOf(Snack.IcePop))
    }

    @Test
    fun snack_dismissedTooExpensiveOrNotStored_isNotGiven() = runTest {
        earnLeaves(Snack.StrawberryCake.price - 1)
        val viewModel = viewModel()

        viewModel.onAction(DecorateAction.OnSnackClick(Snack.StrawberryCake))
        assertThat(viewModel.now.snackOffer).isNull()
        assertThat(viewModel.now.userMessage)
            .isEqualTo(UiText.PluralResource(R.plurals.decorate_leaves_missing, 1, listOf(1)))

        viewModel.onAction(DecorateAction.OnSnackClick(Snack.BambooShoot))
        viewModel.onAction(DecorateAction.OnOfferDismiss)
        assertThat(viewModel.now.snackOffer).isNull()

        houses.writeFailure = DataError.Local.DISK_FULL
        viewModel.onAction(DecorateAction.OnSnackClick(Snack.BambooShoot))
        viewModel.onAction(DecorateAction.OnOfferAccept)
        assertThat(viewModel.now.userMessage).isEqualTo(DataError.Local.DISK_FULL.toUiText())
        assertThat(viewModel.now.snacksGiven).isEqualTo(0)
        assertThat(houses.snacks.value).isEmpty()
    }

    @Test
    fun wallpaperAndFloor_broughtHome_areUsedAndUndoneFromTheYard() = runTest {
        val viewModel = viewModel()
        viewModel.onAction(DecorateAction.OnSectionClick(DecorateSection.WallsAndFloor))
        listOf(CabinWallpaper.Clouds, CabinFloor.CheckedTiles).forEach {
            viewModel.onAction(DecorateAction.OnItemClick(it))
            viewModel.onAction(DecorateAction.OnOfferAccept)
        }
        assertThat(savedCabin).isEqualTo(
            Cabin.Default.copy(
                wallpaper = CabinWallpaper.Clouds,
                floor = CabinFloor.CheckedTiles,
            ),
        )
        assertThat(viewModel.now.statusOf(CabinWallpaper.Clouds)).isEqualTo(ItemStatus.InUse)
        assertThat(viewModel.now.statusOf(CabinWallpaper.LeafStripes)).isEqualTo(ItemStatus.Owned)

        viewModel.onAction(DecorateAction.OnPlaceClick(HousePlace.Yard))
        viewModel.onAction(DecorateAction.OnUndoClick)

        assertThat(viewModel.now.section).isEqualTo(DecorateSection.WallsAndFloor)
        assertThat(savedCabin.wallpaper).isEqualTo(CabinWallpaper.Clouds)
        assertThat(savedCabin.floor).isEqualTo(CabinFloor.Floorboards)
        assertThat(viewModel.now.statusOf(CabinFloor.CheckedTiles)).isEqualTo(ItemStatus.Owned)
    }

    @Test
    fun screen_leftWhilePaying_stillGetsWhatWasPaidFor() = runTest {
        val slow = SlowHouse(houses)
        val viewModel = viewModel(slow)
        viewModel.onAction(DecorateAction.OnItemClick(Furniture.Sofa))
        viewModel.onAction(DecorateAction.OnOfferAccept)

        viewModel.viewModelScope.cancel()
        slow.gate.complete(Unit)

        assertThat(houses.purchases.value.keys).containsExactlyInAnyOrder(Furniture.Sofa)
        assertThat(savedCabin[Furniture.Sofa]).isNotNull()
    }

    @Test
    fun screen_leftWhileSaving_stillSavesTheLastChange() = runTest {
        val slow = SlowHouse(houses)
        val viewModel = viewModel(slow)
        viewModel.onAction(DecorateAction.OnMove(CUSHION_MOVED))
        viewModel.onAction(DecorateAction.OnPutAway(Furniture.Bed))

        viewModel.viewModelScope.cancel()
        slow.gate.complete(Unit)

        assertThat(savedCabin[Furniture.Cushion]).isEqualTo(CUSHION_MOVED)
        assertThat(savedCabin[Furniture.Bed]).isNull()
    }

    @Test
    fun click_costsMoreThanTheUserHas_saysHowManyAreMissing() = runTest {
        val viewModel = viewModel()

        viewModel.onAction(DecorateAction.OnItemClick(Furniture.Desk))

        assertThat(viewModel.now.offer).isNull()
        assertThat(viewModel.now.userMessage)
            .isEqualTo(UiText.PluralResource(R.plurals.decorate_leaves_missing, 5, listOf(5)))
        viewModel.onAction(DecorateAction.OnMessageShown)
        assertThat(viewModel.now.userMessage).isNull()
    }

    @Test
    fun offer_storageFull_spendsNothingAndSaysSo() = runTest {
        val viewModel = viewModel()
        viewModel.onAction(DecorateAction.OnItemClick(Furniture.Sofa))
        houses.writeFailure = DataError.Local.DISK_FULL

        viewModel.onAction(DecorateAction.OnOfferAccept)

        assertThat(viewModel.now.leaves).isEqualTo(45)
        assertThat(viewModel.now.cabin).isEqualTo(Cabin.Default)
        assertThat(viewModel.now.purchases).isEqualTo(0)
        assertThat(viewModel.now.userMessage).isEqualTo(DataError.Local.DISK_FULL.toUiText())
    }

    /** What was paid for stays, also once taken back out of the room. */
    @Test
    fun undo_afterAPurchase_keepsThePieceForLater() = runTest {
        val viewModel = viewModel()
        viewModel.onAction(DecorateAction.OnItemClick(Furniture.Sofa))
        viewModel.onAction(DecorateAction.OnOfferAccept)

        viewModel.onAction(DecorateAction.OnUndoClick)

        assertThat(viewModel.now.statusOf(Furniture.Sofa)).isEqualTo(ItemStatus.Owned)
        assertThat(viewModel.now.leaves).isEqualTo(5)
        assertThat(viewModel.now.picked).isNull()
    }

    @Test
    fun save_fails_goesBackToTheRoomThatIsStored() = runTest {
        val viewModel = viewModel()
        viewModel.onAction(DecorateAction.OnMove(CUSHION_MOVED))
        houses.writeFailure = DataError.Local.DISK_FULL

        viewModel.onAction(DecorateAction.OnPutAway(Furniture.Bed))

        assertThat(viewModel.now.cabin).isEqualTo(savedCabin)
        assertThat(viewModel.now.cabin[Furniture.Cushion]).isEqualTo(CUSHION_MOVED)
        assertThat(viewModel.now.userMessage).isEqualTo(DataError.Local.DISK_FULL.toUiText())

        houses.writeFailure = null
        viewModel.onAction(DecorateAction.OnUndoClick)
        assertThat(savedCabin).isEqualTo(Cabin.Default)
    }

    @Test
    fun changes_whileTheFirstIsStillBeingSaved_storeTheLast() = runTest {
        val slow = SlowHouse(houses)
        val viewModel = viewModel(slow)
        viewModel.onAction(DecorateAction.OnMove(CUSHION_MOVED))
        viewModel.onAction(DecorateAction.OnPutAway(Furniture.Bed))
        viewModel.onAction(DecorateAction.OnFlip(Furniture.Cushion))
        assertThat(savedCabin).isEqualTo(Cabin.Default)

        slow.gate.complete(Unit)

        assertThat(savedCabin).isEqualTo(viewModel.now.cabin)
        assertThat(savedCabin[Furniture.Bed]).isNull()
        assertThat(savedCabin[Furniture.Cushion]).isEqualTo(CUSHION_MOVED.copy(flipped = true))
    }

    /** The second save stores the first change along with its own, so nothing was lost. */
    @Test
    fun save_failsButTheNextSucceeds_keepsBothChangesAndSaysNothing() = runTest {
        val slow = SlowHouse(houses).apply { failures += DataError.Local.UNKNOWN }
        val viewModel = viewModel(slow)
        viewModel.onAction(DecorateAction.OnMove(CUSHION_MOVED))
        viewModel.onAction(DecorateAction.OnPutAway(Furniture.Bed))

        slow.gate.complete(Unit)

        assertThat(savedCabin[Furniture.Cushion]).isEqualTo(CUSHION_MOVED)
        assertThat(savedCabin[Furniture.Bed]).isNull()
        assertThat(viewModel.now.cabin).isEqualTo(savedCabin)
        assertThat(viewModel.now.userMessage).isNull()
    }

    @Test
    fun save_failsAndSoDoesTheNext_goesBackToTheRoomThatIsStored() = runTest {
        val slow = SlowHouse(houses).apply {
            failures += DataError.Local.UNKNOWN
            failures += DataError.Local.DISK_FULL
        }
        val viewModel = viewModel(slow)
        viewModel.onAction(DecorateAction.OnMove(CUSHION_MOVED))
        viewModel.onAction(DecorateAction.OnPutAway(Furniture.Bed))

        slow.gate.complete(Unit)

        assertThat(viewModel.now.cabin).isEqualTo(Cabin.Default)
        assertThat(savedCabin).isEqualTo(Cabin.Default)
        assertThat(viewModel.now.canUndo).isFalse()
        assertThat(viewModel.now.userMessage).isEqualTo(DataError.Local.DISK_FULL.toUiText())
    }

    @Test
    fun screen_openedFromTheYard_startsWithWhatStandsInIt() = runTest {
        val state = viewModel(startsInYard = true).now

        assertThat(state.section).isEqualTo(DecorateSection.YardItems)
        assertThat(state.yard).isEqualTo(Yard.Default)
        assertThat(state.items.map { it.item })
            .containsExactlyInAnyOrder(*YardItem.entries.toTypedArray())
        assertThat(state.statusOf(YardItem.Pond)).isEqualTo(ItemStatus.InUse)
        assertThat(state.statusOf(YardItem.Swing)).isEqualTo(ItemStatus.ForLeaves)
    }

    @Test
    fun place_theOtherOne_opensItsFirstSectionWithNothingPicked() = runTest {
        val viewModel = viewModel()
        viewModel.onAction(DecorateAction.OnSectionClick(DecorateSection.View))
        viewModel.onAction(DecorateAction.OnPick(Furniture.Bed))

        viewModel.onAction(DecorateAction.OnPlaceClick(HousePlace.Yard))
        assertThat(viewModel.now.section).isEqualTo(DecorateSection.YardItems)
        assertThat(viewModel.now.picked).isNull()

        viewModel.onAction(DecorateAction.OnPlaceClick(HousePlace.Cabin))
        assertThat(viewModel.now.section).isEqualTo(DecorateSection.Furniture)
        assertThat(viewModel.now.picked).isNull()
    }

    @Test
    fun place_theOneThatIsShown_keepsTheSection() = runTest {
        val viewModel = viewModel()
        viewModel.onAction(DecorateAction.OnSectionClick(DecorateSection.View))

        viewModel.onAction(DecorateAction.OnPlaceClick(HousePlace.Cabin))

        assertThat(viewModel.now.section).isEqualTo(DecorateSection.View)
    }

    /** The route still says where the screen first opened. */
    @Test
    fun section_afterTheAppWasKilled_isTheLastOne() = runTest {
        val savedState = SavedStateHandle()
        viewModel(savedState = savedState)
            .onAction(DecorateAction.OnSectionClick(DecorateSection.FenceAndGround))

        val restored = viewModel(savedState = savedState)

        assertThat(restored.now.section).isEqualTo(DecorateSection.FenceAndGround)
    }

    @Test
    fun everySection_listsEachOfItsThingsOnce() {
        val listed = DecorateSection.entries.filter { it != DecorateSection.View }
            .flatMap { it.items }

        assertThat(listed).containsExactlyInAnyOrder(*HouseItem.all.toTypedArray())
        assertThat(DecorateSection.View.items).isEqualTo(DecorateSection.Backdrop.items)
    }

    @Test
    fun yardItem_movedFlippedAndPutAway_isSaved() = runTest {
        val viewModel = viewModel(startsInYard = true)
        val moved = Yard.Default[YardItem.Pond]!!.copy(column = 9, row = 36)

        viewModel.onAction(DecorateAction.OnMove(moved))
        assertThat(viewModel.now.picked).isEqualTo(YardItem.Pond)
        viewModel.onAction(DecorateAction.OnFlip(YardItem.Pond))
        assertThat(savedYard[YardItem.Pond]).isEqualTo(moved.copy(flipped = true))
        viewModel.onAction(DecorateAction.OnPutAway(YardItem.Pond))

        assertThat(savedYard[YardItem.Pond]).isNull()
        assertThat(viewModel.now.statusOf(YardItem.Pond)).isEqualTo(ItemStatus.Owned)
        assertThat(savedCabin).isEqualTo(Cabin.Default)
    }

    @Test
    fun yardItem_paidFor_standsInTheYardAndIsPicked() = runTest {
        val viewModel = viewModel(startsInYard = true)

        viewModel.onAction(DecorateAction.OnItemClick(YardItem.FlowerBed))
        viewModel.onAction(DecorateAction.OnOfferAccept)

        assertThat(savedYard[YardItem.FlowerBed]).isNotNull()
        assertThat(viewModel.now.picked).isEqualTo(YardItem.FlowerBed)
        assertThat(viewModel.now.leaves).isEqualTo(20)
    }

    @Test
    fun choice_theUserHas_replacesTheOneInUse() = runTest {
        val viewModel = viewModel(startsInYard = true)
        viewModel.onAction(DecorateAction.OnSectionClick(DecorateSection.FenceAndGround))

        viewModel.onAction(DecorateAction.OnItemClick(YardFence.None))

        assertThat(savedYard.fence).isEqualTo(YardFence.None)
        assertThat(viewModel.now.statusOf(YardFence.None)).isEqualTo(ItemStatus.InUse)
        assertThat(viewModel.now.statusOf(YardFence.StoneWall)).isEqualTo(ItemStatus.Owned)
        assertThat(viewModel.now.statusOf(YardGround.Grass)).isEqualTo(ItemStatus.InUse)
        assertThat(viewModel.now.picked).isNull()
    }

    @Test
    fun choice_alreadyInUse_isNoChange() = runTest {
        val viewModel = viewModel(startsInYard = true)
        viewModel.onAction(DecorateAction.OnSectionClick(DecorateSection.Backdrop))

        viewModel.onAction(DecorateAction.OnItemClick(YardBackdrop.BambooGrove))

        assertThat(viewModel.now.canUndo).isFalse()
    }

    /** They are the same landscapes, and one payment is enough for both. */
    @Test
    fun view_paidFor_changesTheWindowOnlyAndIsThereForTheYard() = runTest {
        earnLeaves(60)
        val viewModel = viewModel()
        viewModel.onAction(DecorateAction.OnSectionClick(DecorateSection.View))

        viewModel.onAction(DecorateAction.OnItemClick(YardBackdrop.SummerSea))
        viewModel.onAction(DecorateAction.OnOfferAccept)

        assertThat(savedCabin.view).isEqualTo(YardBackdrop.SummerSea)
        assertThat(savedYard).isEqualTo(Yard.Default)
        viewModel.onAction(DecorateAction.OnSectionClick(DecorateSection.Backdrop))
        assertThat(viewModel.now.statusOf(YardBackdrop.SummerSea)).isEqualTo(ItemStatus.Owned)
        assertThat(viewModel.now.statusOf(YardBackdrop.BambooGrove)).isEqualTo(ItemStatus.InUse)
    }

    /** The user can look at something else while the payment is being stored. */
    @Test
    fun view_sectionChangedWhilePaying_isStillForTheWindow() = runTest {
        earnLeaves(60)
        val slow = SlowHouse(houses)
        val viewModel = viewModel(slow)
        viewModel.onAction(DecorateAction.OnSectionClick(DecorateSection.View))
        viewModel.onAction(DecorateAction.OnItemClick(YardBackdrop.SummerSea))
        viewModel.onAction(DecorateAction.OnOfferAccept)

        viewModel.onAction(DecorateAction.OnPlaceClick(HousePlace.Yard))
        slow.gate.complete(Unit)

        assertThat(savedCabin.view).isEqualTo(YardBackdrop.SummerSea)
        assertThat(savedYard.backdrop).isEqualTo(YardBackdrop.BambooGrove)
        assertThat(viewModel.now.section).isEqualTo(DecorateSection.YardItems)
    }

    /** A change that comes undone out of sight would look as if nothing had happened. */
    @Test
    fun undo_changeOfTheOtherPlace_showsWhereItWasMade() = runTest {
        val viewModel = viewModel()
        viewModel.onAction(DecorateAction.OnPutAway(Furniture.Rug))
        viewModel.onAction(DecorateAction.OnPlaceClick(HousePlace.Yard))
        viewModel.onAction(DecorateAction.OnSectionClick(DecorateSection.FenceAndGround))
        viewModel.onAction(DecorateAction.OnItemClick(YardFence.None))
        viewModel.onAction(DecorateAction.OnPlaceClick(HousePlace.Cabin))

        viewModel.onAction(DecorateAction.OnUndoClick)
        assertThat(viewModel.now.section).isEqualTo(DecorateSection.FenceAndGround)
        assertThat(savedYard).isEqualTo(Yard.Default)

        viewModel.onAction(DecorateAction.OnUndoClick)
        assertThat(viewModel.now.section).isEqualTo(DecorateSection.Furniture)
        assertThat(savedCabin).isEqualTo(Cabin.Default)
        assertThat(viewModel.now.canUndo).isFalse()
    }

    @Test
    fun undo_changeOfTheSamePlace_keepsTheSection() = runTest {
        val viewModel = viewModel()
        viewModel.onAction(DecorateAction.OnPutAway(Furniture.Rug))
        viewModel.onAction(DecorateAction.OnSectionClick(DecorateSection.View))

        viewModel.onAction(DecorateAction.OnUndoClick)

        assertThat(viewModel.now.section).isEqualTo(DecorateSection.View)
    }

    /** Both changes are saved together, and only the room can be. */
    @Test
    fun save_ofTheYardFailsAfterTheRoom_takesBackOnlyTheYard() = runTest {
        val slow = SlowHouse(houses).apply {
            failures += DataError.Local.UNKNOWN
            yardFailure = DataError.Local.DISK_FULL
        }
        val viewModel = viewModel(slow)
        viewModel.onAction(DecorateAction.OnMove(CUSHION_MOVED))
        viewModel.onAction(DecorateAction.OnPlaceClick(HousePlace.Yard))
        viewModel.onAction(DecorateAction.OnPutAway(YardItem.Pond))

        slow.gate.complete(Unit)

        assertThat(savedCabin[Furniture.Cushion]).isEqualTo(CUSHION_MOVED)
        assertThat(viewModel.now.cabin).isEqualTo(savedCabin)
        assertThat(viewModel.now.yard).isEqualTo(Yard.Default)
        assertThat(viewModel.now.userMessage).isEqualTo(DataError.Local.DISK_FULL.toUiText())

        viewModel.onAction(DecorateAction.OnUndoClick)
        assertThat(savedCabin).isEqualTo(Cabin.Default)
    }

    @Test
    fun effect_tapped_isSeenAtOnceAndSaved() = runTest {
        val viewModel = viewModel()

        viewModel.onAction(DecorateAction.OnEffectClick(HouseEffect.Rain))
        viewModel.onAction(DecorateAction.OnEffectClick(HouseEffect.Steam))
        viewModel.onAction(DecorateAction.OnStrengthClick(EffectStrength.Strong))

        val rainAndSteam = setOf(HouseEffect.Rain, HouseEffect.Steam)
        assertThat(viewModel.now.conditions.effects).isEqualTo(rainAndSteam)
        assertThat(viewModel.now.conditions.light).isEqualTo(SceneLight.Cloudy)
        assertThat(savedAmbience).isEqualTo(Ambience(rainAndSteam, EffectStrength.Strong))

        viewModel.onAction(DecorateAction.OnEffectClick(HouseEffect.Rain))
        assertThat(savedAmbience.effects).isEqualTo(setOf(HouseEffect.Steam))
    }

    @Test
    fun time_chosen_staysWhateverTheClockSays() = runTest {
        val viewModel = viewModel()

        viewModel.onAction(DecorateAction.OnTimeClick(HouseTime.Night))
        assertThat(viewModel.now.conditions.light).isEqualTo(SceneLight.Night)
        assertThat(savedAmbience.time).isEqualTo(HouseTime.Night)

        viewModel.onAction(DecorateAction.OnTimeClick(null))
        assertThat(viewModel.now.conditions.light).isEqualTo(SceneLight.Day)
        assertThat(savedAmbience.time).isNull()
        assertThat(viewModel.now.userMessage).isNull()
    }

    @Test
    fun time_changesNothingUnderTheClouds_saysWhy() = runTest {
        val viewModel = viewModel()
        viewModel.onAction(DecorateAction.OnEffectClick(HouseEffect.Fog))

        viewModel.onAction(DecorateAction.OnTimeClick(HouseTime.Dusk))
        viewModel.onAction(DecorateAction.OnTimeClick(HouseTime.Morning))
        assertThat(viewModel.now.userMessage).isNull()

        viewModel.onAction(DecorateAction.OnTimeClick(HouseTime.Day))
        assertThat(viewModel.now.userMessage)
            .isEqualTo(UiText.StringResource(R.string.decorate_light_overcast))
    }

    @Test
    fun daily_turnedOn_bringsAnotherEffectTheNextDay() = runTest {
        val viewModel = viewModel()

        viewModel.onAction(DecorateAction.OnDailyChange(true))
        assertThat(viewModel.now.conditions.effects)
            .isEqualTo(setOf(HouseEffect.ofTheDay(MONDAY)))
        assertThat(savedAmbience.changesDaily).isTrue()

        clock.instant = MONDAY.plusDays(1).atStartOfDay(seoul).toInstant()
        ticks.tick()
        assertThat(viewModel.now.conditions.effects)
            .isEqualTo(setOf(HouseEffect.ofTheDay(MONDAY.plusDays(1))))
    }

    @Test
    fun effect_outdoorsWhileChangingDaily_endsIt() = runTest {
        val viewModel = viewModel()
        viewModel.onAction(DecorateAction.OnDailyChange(true))

        viewModel.onAction(DecorateAction.OnEffectClick(HouseEffect.ofTheDay(MONDAY)))

        assertThat(savedAmbience).isEqualTo(Ambience.Default)
        viewModel.onAction(DecorateAction.OnUndoClick)
        assertThat(savedAmbience.changesDaily).isTrue()
    }

    /** Rain falls in both places, but steam is only in the room. */
    @Test
    fun undo_effect_leavesThePlaceOnlyIfItCannotBeSeenThere() = runTest {
        val viewModel = viewModel()
        viewModel.onAction(DecorateAction.OnSectionClick(DecorateSection.CabinEffects))
        viewModel.onAction(DecorateAction.OnEffectClick(HouseEffect.Steam))
        viewModel.onAction(DecorateAction.OnEffectClick(HouseEffect.Rain))
        viewModel.onAction(DecorateAction.OnPlaceClick(HousePlace.Yard))

        viewModel.onAction(DecorateAction.OnUndoClick)
        assertThat(viewModel.now.section).isEqualTo(DecorateSection.YardItems)
        assertThat(savedAmbience.effects).isEqualTo(setOf(HouseEffect.Steam))

        viewModel.onAction(DecorateAction.OnUndoClick)
        assertThat(viewModel.now.section).isEqualTo(DecorateSection.CabinEffects)
        assertThat(savedAmbience).isEqualTo(Ambience.Default)
    }

    @Test
    fun save_ofAnEffectFails_turnsItOffAgainAndSaysSo() = runTest {
        val viewModel = viewModel()
        houses.writeFailure = DataError.Local.DISK_FULL

        viewModel.onAction(DecorateAction.OnEffectClick(HouseEffect.Snow))

        assertThat(viewModel.now.conditions.effects).isEmpty()
        assertThat(viewModel.now.userMessage).isEqualTo(DataError.Local.DISK_FULL.toUiText())
    }

    /** All three changes are saved together, and only the effects cannot be. */
    @Test
    fun save_ofTheEffectsFailsAfterTheRest_takesBackOnlyThem() = runTest {
        val slow = SlowHouse(houses).apply {
            failures += DataError.Local.UNKNOWN
            ambienceFailure = DataError.Local.DISK_FULL
        }
        val viewModel = viewModel(slow)
        viewModel.onAction(DecorateAction.OnMove(CUSHION_MOVED))
        viewModel.onAction(DecorateAction.OnPutAway(YardItem.Pond))
        viewModel.onAction(DecorateAction.OnEffectClick(HouseEffect.Snow))

        slow.gate.complete(Unit)

        assertThat(viewModel.now.cabin[Furniture.Cushion]).isEqualTo(CUSHION_MOVED)
        assertThat(viewModel.now.yard[YardItem.Pond]).isNull()
        assertThat(viewModel.now.cabin).isEqualTo(savedCabin)
        assertThat(viewModel.now.yard).isEqualTo(savedYard)
        assertThat(viewModel.now.ambience).isEqualTo(Ambience.Default)
        assertThat(viewModel.now.userMessage).isEqualTo(DataError.Local.DISK_FULL.toUiText())
    }

    @Test
    fun effectSections_listWhatCanBeSeenInTheirPlace() {
        assertThat(DecorateSection.CabinEffects.effects)
            .containsExactlyInAnyOrder(*HouseEffect.entries.toTypedArray())
        assertThat(DecorateSection.YardEffects.effects).isEqualTo(HouseEffect.outdoors)
    }

    /**
     * Every write waits for [gate], as on a slow disk. The first saves of the room then fail with
     * [failures], one each, and those of the yard with [yardFailure] and of the effects with
     * [ambienceFailure] as long as there is one.
     */
    private class SlowHouse(private val house: FakeHouseRepository) : HouseRepository by house {
        val gate = CompletableDeferred<Unit>()
        val failures = ArrayDeque<DataError.Local>()
        var yardFailure: DataError.Local? = null
        var ambienceFailure: DataError.Local? = null

        override suspend fun saveAmbience(ambience: Ambience): EmptyOutcome<DataError.Local> {
            gate.await()
            return ambienceFailure?.let { Outcome.Failure(it) } ?: house.saveAmbience(ambience)
        }

        override suspend fun saveYard(yard: Yard): EmptyOutcome<DataError.Local> {
            gate.await()
            return yardFailure?.let { Outcome.Failure(it) } ?: house.saveYard(yard)
        }

        override suspend fun saveCabin(cabin: Cabin): EmptyOutcome<DataError.Local> {
            gate.await()
            return failures.removeFirstOrNull()?.let { Outcome.Failure(it) }
                ?: house.saveCabin(cabin)
        }

        override suspend fun bringHome(
            item: HouseItem,
            earnedLeaves: Int,
        ): Outcome<Boolean, DataError.Local> {
            gate.await()
            return house.bringHome(item, earnedLeaves)
        }
    }

    private companion object {
        val MONDAY: LocalDate = LocalDate.of(2026, 12, 14)
        val WATER = Habit(
            id = HabitId(1),
            name = "물 한 잔",
            icon = HabitIcon.WATER,
            schedule = Schedule.Daily,
            dailyTarget = 1,
            createdOn = MONDAY.minusYears(1),
            reminderTimes = emptyList(),
            archived = false,
        )
        val CUSHION_MOVED = Cabin.Default[Furniture.Cushion]!!.copy(column = 9, row = 36)
    }
}
