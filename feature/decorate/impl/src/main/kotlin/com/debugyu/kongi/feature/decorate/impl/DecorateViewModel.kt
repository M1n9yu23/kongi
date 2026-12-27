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
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.debugyu.kongi.core.domain.AppClock
import com.debugyu.kongi.core.domain.ApplicationScope
import com.debugyu.kongi.core.domain.ClockTicks
import com.debugyu.kongi.core.domain.EmptyOutcome
import com.debugyu.kongi.core.domain.Outcome
import com.debugyu.kongi.core.domain.onFailure
import com.debugyu.kongi.core.domain.onSuccess
import com.debugyu.kongi.core.presentation.UiText
import com.debugyu.kongi.domain.house.error.HouseError
import com.debugyu.kongi.domain.house.model.Ambience
import com.debugyu.kongi.domain.house.model.HouseItem
import com.debugyu.kongi.domain.house.model.HouseTime
import com.debugyu.kongi.domain.house.model.PlaceableItem
import com.debugyu.kongi.domain.house.model.Snack
import com.debugyu.kongi.domain.house.usecase.BringHomeItemUseCase
import com.debugyu.kongi.domain.house.usecase.GiveSnackUseCase
import com.debugyu.kongi.domain.house.usecase.ObserveHouseUseCase
import com.debugyu.kongi.domain.house.usecase.ObserveLeafBalanceUseCase
import com.debugyu.kongi.domain.house.usecase.ObserveOwnedItemsUseCase
import com.debugyu.kongi.domain.house.usecase.SaveAmbienceUseCase
import com.debugyu.kongi.domain.house.usecase.SaveCabinUseCase
import com.debugyu.kongi.domain.house.usecase.SaveYardUseCase
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.domain.pet.usecase.ObserveKongiGrowthUseCase
import com.debugyu.kongi.domain.pet.usecase.ObserveKongiMoodUseCase
import com.debugyu.kongi.feature.decorate.impl.model.DecorateNotice
import com.debugyu.kongi.feature.decorate.impl.model.DecorateSection
import com.debugyu.kongi.feature.decorate.impl.model.HouseItemUi
import com.debugyu.kongi.feature.decorate.impl.model.HouseLayout
import com.debugyu.kongi.feature.decorate.impl.model.ItemStatus
import com.debugyu.kongi.feature.decorate.impl.model.items
import com.debugyu.kongi.feature.decorate.impl.model.place
import com.debugyu.kongi.ui.house.SceneLight
import com.debugyu.kongi.ui.house.toSceneConditions
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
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
import kotlinx.coroutines.flow.getAndUpdate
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

/**
 * The house while the user arranges it. Every finished change shows at once and is saved right away,
 * so there is nothing to confirm on the way out and little to lose if the app is killed. A change
 * that cannot be saved is taken back, so that the screen never shows a house that is not stored.
 *
 * Paying and saving go on in [appScope]: leaving the screen must not cut them short.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel(assistedFactory = DecorateViewModel.Factory::class)
internal class DecorateViewModel @AssistedInject constructor(
    @Assisted startsInYard: Boolean,
    private val savedStateHandle: SavedStateHandle,
    private val clock: AppClock,
    clockTicks: ClockTicks,
    observeHouse: ObserveHouseUseCase,
    observeOwnedItems: ObserveOwnedItemsUseCase,
    observeLeafBalance: ObserveLeafBalanceUseCase,
    observeKongiGrowth: ObserveKongiGrowthUseCase,
    observeKongiMood: ObserveKongiMoodUseCase,
    private val bringHome: BringHomeItemUseCase,
    private val giveSnack: GiveSnackUseCase,
    private val saveCabin: SaveCabinUseCase,
    private val saveYard: SaveYardUseCase,
    private val saveAmbience: SaveAmbienceUseCase,
    @param:ApplicationScope private val appScope: CoroutineScope,
) : ViewModel() {

    private val section: StateFlow<DecorateSection> = savedStateHandle.getStateFlow(
        KEY_SECTION,
        if (startsInYard) DecorateSection.YardItems else DecorateSection.Furniture,
    )

    /** The house as shown. Follows what is stored until the user changes something here. */
    private val arrangement = MutableStateFlow<Arrangement?>(null)

    /** The last [arrangement] known to be stored. Only touched with [saving] held. */
    private var stored: Arrangement? = null
    private val saving = Mutex()

    private val picked = MutableStateFlow<PlaceableItem?>(null)
    private val notice = MutableStateFlow<DecorateNotice?>(null)
    private val offer = MutableStateFlow<Offer?>(null)

    /** What is being paid for right now. */
    private val paying: MutableSet<HouseItem> = ConcurrentHashMap.newKeySet()
    private val payments = MutableStateFlow(Payments())
    private val userMessage = MutableStateFlow<UiText?>(null)

    private val belongings: Flow<Belongings?> = combine(
        observeHouse().onEach { follow(HouseLayout(it.cabin, it.yard, it.ambience)) },
        arrangement.filterNotNull(),
        observeOwnedItems(),
        observeLeafBalance(),
    ) { _, arrangement, owned, leaves -> Belongings(arrangement, owned, leaves) }
        .map<Belongings, Belongings?> { it }.catch { e ->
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

    private val dialogue = combine(section, picked, offer, payments, userMessage, ::Dialogue)

    val state: StateFlow<DecorateState> = combine(
        belongings,
        kongi,
        dialogue,
        notice,
    ) { belongings, kongi, dialogue, notice ->
        if (belongings == null) {
            DecorateState(isLoading = false, isUnavailable = true)
        } else {
            val layout = belongings.arrangement.layout
            val section = dialogue.section
            DecorateState(
                section = section,
                cabin = layout.cabin,
                yard = layout.yard,
                ambience = layout.ambience,
                conditions = layout.ambience.toSceneConditions(kongi.hour),
                stage = kongi.stage,
                mood = kongi.mood,
                picked = dialogue.picked
                    ?.takeIf { it.place == section.place && layout[it] != null },
                // Still there if putting it away could not be saved.
                notice = notice?.takeUnless {
                    it is DecorateNotice.PutAway && layout[it.item] != null
                },
                items = section.items.map {
                    HouseItemUi(it, belongings.statusOf(it, section), layout.colorOf(it))
                },
                leaves = belongings.leaves,
                offer = (dialogue.offer as? Offer.Item)?.item,
                snackOffer = (dialogue.offer as? Offer.Treat)?.snack,
                purchases = dialogue.payments.count,
                snacksGiven = dialogue.payments.snacks,
                lastSnack = dialogue.payments.lastSnack,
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
        notice.value = null
        when (action) {
            is DecorateAction.OnPlaceClick -> if (action.place != section.value.place) {
                show(DecorateSection.of(action.place).first())
            }

            is DecorateAction.OnSectionClick -> show(action.section)

            is DecorateAction.OnItemClick -> choose(action.item)

            is DecorateAction.OnSnackClick ->
                offerFor(action.snack.price, Offer.Treat(action.snack))

            is DecorateAction.OnPick -> picked.value = action.item

            is DecorateAction.OnMove -> {
                picked.value = action.placed.item
                change { layout ->
                    val now = layout[action.placed.item]
                    // Putting it where it is already would still bring it in front of the others.
                    if (now == null || now == action.placed) layout else layout.put(action.placed)
                }
            }

            is DecorateAction.OnFlip -> change { it.flip(action.item) }

            is DecorateAction.OnColorClick -> change { it.recolor(action.item) }

            is DecorateAction.OnPutAway -> {
                picked.value = null
                change { it.putAway(action.item) }
                notice.value = DecorateNotice.PutAway(action.item)
            }

            is DecorateAction.OnEffectClick -> {
                val today = clock.localNow().toLocalDate()
                changeAmbience { it.toggled(action.effect, today) }
            }

            is DecorateAction.OnStrengthClick ->
                changeAmbience { it.copy(strength = action.strength) }

            is DecorateAction.OnTimeClick -> keepIn(action.time)

            is DecorateAction.OnDailyChange ->
                changeAmbience { it.copy(changesDaily = action.changesDaily) }

            DecorateAction.OnUndoClick -> undo()

            DecorateAction.OnOfferAccept -> when (val accepted = offer.getAndUpdate { null }) {
                is Offer.Item -> pay(accepted)
                is Offer.Treat -> give(accepted.snack)
                null -> Unit
            }

            DecorateAction.OnOfferDismiss -> offer.value = null

            DecorateAction.OnMessageShown -> userMessage.value = null

            DecorateAction.OnDoneClick -> Unit
        }
    }

    private fun show(next: DecorateSection) {
        if (next == section.value) return
        savedStateHandle[KEY_SECTION] = next
        picked.value = null
    }

    private fun choose(item: HouseItem) {
        val shown = state.value
        when (shown.items.find { it.item == item }?.status) {
            ItemStatus.InUse, ItemStatus.Owned -> use(item, shown.section)
            ItemStatus.ForLeaves -> offerFor(item.price, Offer.Item(item, shown.section))
            null -> Unit
        }
    }

    /** Makes [next] the offer, or says how many leaves are missing for its [price]. */
    private fun offerFor(price: Int, next: Offer) {
        val missing = price - state.value.leaves
        if (missing > 0) {
            userMessage.value = UiText.PluralResource(
                R.plurals.decorate_leaves_missing,
                missing,
                listOf(missing),
            )
        } else {
            offer.value = next
        }
    }

    /**
     * Pays for an offer that was closed. The list goes on saying that it costs leaves until the
     * payment is stored, so the same thing can be offered and accepted again. Nothing comes of that.
     */
    private fun pay(accepted: Offer.Item) {
        val (item, section) = accepted
        if (!paying.add(item)) return
        appScope.launch {
            bringHome(item)
                .onSuccess {
                    Timber.i("물건을 들였어요 (%s, 잎 %d장)", item.name, item.price)
                    payments.update { it.copy(count = it.count + 1) }
                    use(item, section)
                }
                .onFailure { error ->
                    Timber.w("물건을 들이지 못했어요 (%s, 오류=%s)", item.name, error)
                    userMessage.value = error.toUiText()
                }
            paying -= item
        }
    }

    /**
     * Pays for [snack], which Kongi then eats: on the floor, so nothing stays picked that could be in
     * its way. There is no taking back a snack.
     */
    private fun give(snack: Snack) {
        appScope.launch {
            giveSnack(snack)
                .onSuccess {
                    Timber.i("간식을 줬어요 (%s, 잎 %d장)", snack.name, snack.price)
                    picked.value = null
                    payments.update { it.with(snack) }
                }
                .onFailure { error ->
                    Timber.w("간식을 주지 못했어요 (%s, 오류=%s)", snack.name, error)
                    userMessage.value = error.toUiText()
                }
        }
    }

    private fun use(item: HouseItem, section: DecorateSection) {
        change { it.using(item, section) }
        if (item is PlaceableItem) picked.value = item
    }

    /** Under clouds morning and day look the same, so changing between them would look broken. */
    private fun keepIn(time: HouseTime?) {
        val before = arrangement.value?.layout?.ambience ?: return
        if (time == before.time) return
        val after = before.copy(time = time)
        changeAmbience { it.copy(time = time) }
        val now = clock.localNow()
        val light = after.toSceneConditions(now).light
        val isOvercast = light == SceneLight.Cloudy || light == SceneLight.Misty
        if (isOvercast && light == before.toSceneConditions(now).light) {
            userMessage.value = UiText.StringResource(R.string.decorate_light_overcast)
        }
    }

    private fun changeAmbience(edit: (Ambience) -> Ambience) =
        change { it.copy(ambience = edit(it.ambience)) }

    /** Shows the house with [edit] made and saves it. An edit that changes nothing is not a step. */
    private fun change(edit: (HouseLayout) -> HouseLayout) {
        arrangement.update { now ->
            val layout = now?.let { edit(it.layout) }
            if (layout == null || layout == now.layout) now else now.changedTo(layout)
        }
        save()
    }

    /** Takes back the last change, and shows the place it was made in if that is the other one. */
    private fun undo() {
        val now = arrangement.getAndUpdate { it?.undone() } ?: return
        save()
        val undone = now.undone()
        if (undone != now) notice.value = DecorateNotice.Undone(undone.earlier.size)
        val changed = now.layout.sectionOfChangeTo(undone.layout)
        if (changed != null && changed.place != section.value.place) show(changed)
    }

    /**
     * Saves the house as it is by the time the changes before it are saved. Saves run one after
     * another, so the last one always stores the last change, whatever order they start in.
     */
    private fun save() {
        appScope.launch {
            saving.withLock {
                val shown = arrangement.value ?: return@withLock
                val before = stored ?: return@withLock
                storeChanges(before.layout, shown.layout)
                    .onSuccess { stored = shown }
                    .onFailure { error ->
                        // A change made meanwhile is still to be saved, and brings its own outcome.
                        if (arrangement.compareAndSet(shown, stored)) {
                            userMessage.value = error.toUiText()
                        }
                    }
            }
        }
    }

    /**
     * Stores the room, the yard and the air, each if it is not as it was [before]. If one of them
     * fails, those before it are stored nevertheless, and [stored] says so.
     */
    private suspend fun storeChanges(
        before: HouseLayout,
        layout: HouseLayout,
    ): EmptyOutcome<HouseError> {
        if (layout.cabin != before.cabin) {
            saveCabin(layout.cabin)
                .onFailure { error ->
                    Timber.w("방 배치를 저장하지 못했어요 (오류=%s)", error)
                    return Outcome.Failure(error)
                }
            Timber.d("방 배치를 저장했어요 (물건 %d개)", layout.cabin.furniture.size)
            stored = stored?.changedTo(before.copy(cabin = layout.cabin))
        }
        if (layout.yard != before.yard) {
            saveYard(layout.yard)
                .onFailure { error ->
                    Timber.w("마당 배치를 저장하지 못했어요 (오류=%s)", error)
                    return Outcome.Failure(error)
                }
            Timber.d("마당 배치를 저장했어요 (물건 %d개)", layout.yard.items.size)
            stored = stored?.changedTo(before.copy(cabin = layout.cabin, yard = layout.yard))
        }
        if (layout.ambience != before.ambience) {
            saveAmbience(layout.ambience)
                .onFailure { error ->
                    Timber.w("효과를 저장하지 못했어요 (오류=%s)", error)
                    return Outcome.Failure(error)
                }
            Timber.d("효과를 저장했어요 (켠 효과 %d개)", layout.ambience.effects.size)
        }
        return Outcome.Success(Unit)
    }

    /** Shows [layout], which was just read, unless the user has changed the house here already. */
    private suspend fun follow(layout: HouseLayout) = saving.withLock {
        val shown = arrangement.value
        val read = Arrangement(layout)
        if (shown?.isTouched != true && arrangement.compareAndSet(shown, read)) stored = read
    }

    private fun kongiFailed(e: Throwable) = Timber.e(e, "꾸미기 화면에 보일 콩이를 불러오지 못했어요")

    @AssistedFactory
    interface Factory {
        fun create(startsInYard: Boolean): DecorateViewModel
    }

    /** A [layout] with the ones before it, latest last, back to when the screen opened. */
    private data class Arrangement(
        val layout: HouseLayout,
        val earlier: List<HouseLayout> = emptyList(),
        val isTouched: Boolean = false,
    ) {
        fun changedTo(layout: HouseLayout) =
            Arrangement(layout, earlier = earlier + this.layout, isTouched = true)

        fun undone(): Arrangement = if (earlier.isEmpty()) {
            this
        } else {
            copy(layout = earlier.last(), earlier = earlier.dropLast(1))
        }
    }

    /** Something to pay for. */
    private sealed interface Offer {
        /** Something for the house, and the [section] it is then used in. */
        data class Item(val item: HouseItem, val section: DecorateSection) : Offer

        data class Treat(val snack: Snack) : Offer
    }

    /** How many times something was paid for since the screen opened, and how often it was a snack. */
    private data class Payments(
        val count: Int = 0,
        val snacks: Int = 0,
        val lastSnack: Snack? = null,
    ) {
        fun with(snack: Snack) = Payments(count + 1, snacks + 1, snack)
    }

    /** The user's house and what they have for it. */
    private data class Belongings(
        val arrangement: Arrangement,
        val owned: Set<HouseItem>,
        val leaves: Int,
    ) {
        fun statusOf(item: HouseItem, section: DecorateSection): ItemStatus = when {
            arrangement.layout.uses(item, section) -> ItemStatus.InUse
            item in owned -> ItemStatus.Owned
            else -> ItemStatus.ForLeaves
        }
    }

    private data class Kongi(val hour: LocalDateTime, val mood: KongiMood, val stage: KongiStage)

    /** What the screen and the user are in the middle of. */
    private data class Dialogue(
        val section: DecorateSection,
        val picked: PlaceableItem?,
        val offer: Offer?,
        val payments: Payments,
        val message: UiText?,
    )

    private companion object {
        const val KEY_SECTION = "section"

        /** Keeps the state through a configuration change. */
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
