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

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.debugyu.kongi.core.domain.AppClock
import com.debugyu.kongi.core.domain.ApplicationScope
import com.debugyu.kongi.core.domain.ClockTicks
import com.debugyu.kongi.core.domain.onFailure
import com.debugyu.kongi.core.domain.onSuccess
import com.debugyu.kongi.core.presentation.UiText
import com.debugyu.kongi.domain.house.model.Ambience
import com.debugyu.kongi.domain.house.model.Cabin
import com.debugyu.kongi.domain.house.model.Furniture
import com.debugyu.kongi.domain.house.model.HouseItem
import com.debugyu.kongi.domain.house.usecase.BringHomeItemUseCase
import com.debugyu.kongi.domain.house.usecase.ObserveHouseUseCase
import com.debugyu.kongi.domain.house.usecase.ObserveLeafBalanceUseCase
import com.debugyu.kongi.domain.house.usecase.ObserveOwnedItemsUseCase
import com.debugyu.kongi.domain.house.usecase.SaveCabinUseCase
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.domain.pet.usecase.ObserveKongiGrowthUseCase
import com.debugyu.kongi.domain.pet.usecase.ObserveKongiMoodUseCase
import com.debugyu.kongi.feature.decorate.impl.model.FurnitureStatus
import com.debugyu.kongi.feature.decorate.impl.model.FurnitureUi
import com.debugyu.kongi.ui.house.placeFor
import com.debugyu.kongi.ui.house.toSceneConditions
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import timber.log.Timber
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject

/**
 * The room while the user arranges it. Every finished change shows at once and is saved right away,
 * so there is nothing to confirm on the way out and little to lose if the app is killed. A change
 * that cannot be saved is taken back, so that the screen never shows a room that is not stored.
 *
 * Paying and saving go on in [appScope]: leaving the screen must not cut them short.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
internal class DecorateViewModel @Inject constructor(
    private val clock: AppClock,
    clockTicks: ClockTicks,
    observeHouse: ObserveHouseUseCase,
    observeOwnedItems: ObserveOwnedItemsUseCase,
    observeLeafBalance: ObserveLeafBalanceUseCase,
    observeKongiGrowth: ObserveKongiGrowthUseCase,
    observeKongiMood: ObserveKongiMoodUseCase,
    private val bringHome: BringHomeItemUseCase,
    private val saveCabin: SaveCabinUseCase,
    @param:ApplicationScope private val appScope: CoroutineScope,
) : ViewModel() {

    /** The room as shown. Follows what is stored until the user changes something here. */
    private val arrangement = MutableStateFlow<Arrangement?>(null)

    /** The last [arrangement] known to be stored. Only touched with [saving] held. */
    private var stored: Arrangement? = null
    private val saving = Mutex()

    private val picked = MutableStateFlow<Furniture?>(null)
    private val offer = MutableStateFlow<Furniture?>(null)

    /** What is being paid for right now. */
    private val paying: MutableSet<Furniture> = ConcurrentHashMap.newKeySet()
    private val purchases = MutableStateFlow(0)
    private val userMessage = MutableStateFlow<UiText?>(null)

    private val belongings: Flow<Belongings?> = combine(
        observeHouse().onEach { follow(it.cabin) }.map { it.ambience },
        arrangement.filterNotNull(),
        observeOwnedItems(),
        observeLeafBalance(),
        ::Belongings,
    ).map<Belongings, Belongings?> { it }.catch { e ->
        Timber.e(e, "꾸미기 화면에 보일 집을 불러오지 못했어요")
        emit(null)
    }

    private val kongi: Flow<Kongi> = clockTicks.ticks()
        .map { clock.localNow().truncatedTo(ChronoUnit.HOURS) }
        .distinctUntilChanged()
        .flatMapLatest { hour ->
            combine(
                observeKongiMood(hour).catch { e ->
                    kongiFailed(e)
                    emit(KongiMood.Calm)
                },
                observeKongiGrowth().map { it.stage }.catch { e ->
                    kongiFailed(e)
                    emit(KongiStage.Newborn)
                },
            ) { mood, stage -> Kongi(hour, mood, stage) }
        }

    private val dialogue = combine(picked, offer, purchases, userMessage, ::Dialogue)

    val state: StateFlow<DecorateState> = combine(
        belongings,
        kongi,
        dialogue,
    ) { belongings, kongi, dialogue ->
        if (belongings == null) {
            DecorateState(isLoading = false, isUnavailable = true)
        } else {
            val cabin = belongings.arrangement.cabin
            DecorateState(
                cabin = cabin,
                conditions = belongings.ambience.toSceneConditions(kongi.hour),
                stage = kongi.stage,
                mood = kongi.mood,
                picked = dialogue.picked?.takeIf { cabin[it] != null },
                furniture = listedFurniture(cabin, belongings.owned),
                leaves = belongings.leaves,
                offer = dialogue.offer,
                purchases = dialogue.purchases,
                canUndo = belongings.arrangement.earlier.isNotEmpty(),
                isLoading = false,
                userMessage = dialogue.message,
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = DecorateState(),
    )

    fun onAction(action: DecorateAction) {
        when (action) {
            is DecorateAction.OnFurnitureClick -> choose(action.item)

            is DecorateAction.OnPick -> picked.value = action.item

            is DecorateAction.OnMove -> {
                picked.value = action.piece.item
                change { cabin ->
                    val now = cabin[action.piece.item]
                    // Putting it where it is already would still bring it in front of the others.
                    if (now == null || now == action.piece) cabin else cabin.put(action.piece)
                }
            }

            is DecorateAction.OnFlip -> change { it.flip(action.item) }

            is DecorateAction.OnPutAway -> {
                picked.value = null
                change { it.putAway(action.item) }
            }

            DecorateAction.OnUndoClick -> undo()

            DecorateAction.OnOfferAccept -> pay()

            DecorateAction.OnOfferDismiss -> offer.value = null

            DecorateAction.OnMessageShown -> userMessage.value = null

            DecorateAction.OnDoneClick -> Unit
        }
    }

    private fun choose(item: Furniture) {
        val shown = state.value
        when (shown.furniture.find { it.item == item }?.status) {
            FurnitureStatus.Placed -> picked.value = item

            FurnitureStatus.PutAway -> putInRoom(item)

            FurnitureStatus.ForLeaves -> {
                val missing = item.price - shown.leaves
                if (missing > 0) {
                    userMessage.value = UiText.PluralResource(
                        R.plurals.decorate_leaves_missing,
                        missing,
                        listOf(missing),
                    )
                } else {
                    offer.value = item
                }
            }

            null -> Unit
        }
    }

    /**
     * Closes the offer and pays for it. The list goes on saying that it costs leaves until the
     * payment is stored, so the same thing can be offered and accepted again. Nothing comes of that.
     */
    private fun pay() {
        val item = offer.value ?: return
        offer.value = null
        if (!paying.add(item)) return
        appScope.launch {
            bringHome(item)
                .onSuccess {
                    Timber.i("가구를 들였어요 (%s, 잎 %d장)", item.name, item.price)
                    purchases.update { it + 1 }
                    putInRoom(item)
                }
                .onFailure { error ->
                    Timber.w("가구를 들이지 못했어요 (%s, 오류=%s)", item.name, error)
                    userMessage.value = error.toUiText()
                }
            paying -= item
        }
    }

    private fun putInRoom(item: Furniture) {
        change { if (it[item] == null) it.put(it.placeFor(item)) else it }
        picked.value = item
    }

    /** Shows the room with [edit] made and saves it. An edit that changes nothing is not a step. */
    private fun change(edit: (Cabin) -> Cabin) {
        arrangement.update { now ->
            val cabin = now?.let { edit(it.cabin) }
            if (cabin == null || cabin == now.cabin) now else now.changedTo(cabin)
        }
        save()
    }

    private fun undo() {
        arrangement.update { it?.undone() }
        save()
    }

    /**
     * Saves the room as it is by the time the changes before it are saved. Saves run one after
     * another, so the last one always stores the last change, whatever order they start in.
     */
    private fun save() {
        appScope.launch {
            saving.withLock {
                val shown = arrangement.value
                if (shown == null || shown.cabin == stored?.cabin) {
                    stored = shown
                    return@withLock
                }
                saveCabin(shown.cabin)
                    .onSuccess {
                        Timber.d("방 배치를 저장했어요 (물건 %d개)", shown.cabin.furniture.size)
                        stored = shown
                    }
                    .onFailure { error ->
                        Timber.w("방 배치를 저장하지 못했어요 (오류=%s)", error)
                        // A change made meanwhile is still to be saved, and brings its own outcome.
                        if (arrangement.compareAndSet(shown, stored)) {
                            userMessage.value = error.toUiText()
                        }
                    }
            }
        }
    }

    /** Shows [cabin], which was just read, unless the user has changed the room here already. */
    private suspend fun follow(cabin: Cabin) = saving.withLock {
        val shown = arrangement.value
        val read = Arrangement(cabin)
        if (shown?.isTouched != true && arrangement.compareAndSet(shown, read)) stored = read
    }

    private fun kongiFailed(e: Throwable) = Timber.e(e, "꾸미기 화면에 보일 콩이를 불러오지 못했어요")

    /** A [cabin] with the ones before it, latest last, back to when the screen opened. */
    private data class Arrangement(
        val cabin: Cabin,
        val earlier: List<Cabin> = emptyList(),
        val isTouched: Boolean = false,
    ) {
        fun changedTo(cabin: Cabin) =
            Arrangement(cabin, earlier = earlier + this.cabin, isTouched = true)

        fun undone(): Arrangement = if (earlier.isEmpty()) {
            this
        } else {
            copy(cabin = earlier.last(), earlier = earlier.dropLast(1))
        }
    }

    /** The user's house and what they have for it. */
    private data class Belongings(
        val ambience: Ambience,
        val arrangement: Arrangement,
        val owned: Set<HouseItem>,
        val leaves: Int,
    )

    private data class Kongi(val hour: LocalDateTime, val mood: KongiMood, val stage: KongiStage)

    /** What the screen and the user are in the middle of. */
    private data class Dialogue(
        val picked: Furniture?,
        val offer: Furniture?,
        val purchases: Int,
        val message: UiText?,
    )

    private companion object {
        /** Keeps the state through a configuration change. */
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}

/** The list under the room: what costs leaves first, since the rest is already the user's. */
private val ListOrder = listOf(
    Furniture.Sofa,
    Furniture.Desk,
    Furniture.FloorLamp,
    Furniture.PottedBamboo,
    Furniture.Bed,
    Furniture.Stove,
    Furniture.Bookshelf,
    Furniture.Clock,
    Furniture.Cushion,
    Furniture.TeaTable,
    Furniture.Rug,
    Furniture.PaperLantern,
    Furniture.SeaPicture,
    Furniture.LeafPicture,
)

private fun listedFurniture(cabin: Cabin, owned: Set<HouseItem>): List<FurnitureUi> =
    ListOrder.map { item ->
        FurnitureUi(
            item = item,
            status = when {
                cabin[item] != null -> FurnitureStatus.Placed
                item in owned -> FurnitureStatus.PutAway
                else -> FurnitureStatus.ForLeaves
            },
        )
    }
