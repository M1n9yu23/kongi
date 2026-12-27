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

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.SavedStateHandleSaveableApi
import androidx.lifecycle.viewmodel.compose.saveable
import com.debugyu.kongi.core.domain.AppClock
import com.debugyu.kongi.core.domain.ClockTicks
import com.debugyu.kongi.core.domain.onFailure
import com.debugyu.kongi.core.domain.onSuccess
import com.debugyu.kongi.core.presentation.UiText
import com.debugyu.kongi.domain.pet.model.KongiGrowth
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.Pet
import com.debugyu.kongi.domain.pet.usecase.ObserveKongiGrowthUseCase
import com.debugyu.kongi.domain.pet.usecase.ObserveKongiMoodUseCase
import com.debugyu.kongi.domain.pet.usecase.ObservePetUseCase
import com.debugyu.kongi.domain.pet.usecase.RenameKongiUseCase
import com.debugyu.kongi.feature.kongiroom.impl.model.growthJournalOf
import com.debugyu.kongi.feature.kongiroom.impl.model.toUi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import timber.log.Timber
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import javax.inject.Inject

/**
 * Kongi with its growth and journal, kept up to date as habits are checked here or on the watch.
 * Kongi's mood follows the clock the way it does on the today screen: it falls asleep at bedtime,
 * wakes up in the morning and is judged again after midnight.
 *
 * Kongi or its growth failing to load fails the whole room, since the journal needs both. A mood
 * that fails to load falls back to calm: the rest of the room still holds.
 *
 * The user can give Kongi another name, typed into [newName]. The open field and its text survive
 * process death through the [SavedStateHandle]. A name that cannot be saved keeps the field open
 * with the reason under it.
 */
@OptIn(ExperimentalCoroutinesApi::class, SavedStateHandleSaveableApi::class)
@HiltViewModel
internal class KongiRoomViewModel @Inject constructor(
    private val clock: AppClock,
    clockTicks: ClockTicks,
    observePet: ObservePetUseCase,
    observeKongiGrowth: ObserveKongiGrowthUseCase,
    observeKongiMood: ObserveKongiMoodUseCase,
    private val renameKongi: RenameKongiUseCase,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {

    val newName: TextFieldState =
        savedStateHandle.saveable(KEY_NEW_NAME, saver = TextFieldState.Saver) { TextFieldState() }

    private val newNameError = MutableStateFlow<NameError?>(null)
    private var renaming: Job? = null

    private val renameField: Flow<RenameField> = combine(
        savedStateHandle.getStateFlow(KEY_IS_RENAMING, false),
        newNameError,
        snapshotFlow { newName.text.toString() },
    ) { isOpen, error, text -> RenameField(isOpen, error?.messageFor(text)) }
        .distinctUntilChanged()

    /** The mood in the current hour; bedtime, wake-up and midnight all fall on the hour. */
    private val moment: Flow<Moment> = clockTicks.ticks()
        .map { clock.localNow().truncatedTo(ChronoUnit.HOURS) }
        .distinctUntilChanged()
        .flatMapLatest { hour ->
            observeKongiMood(hour)
                .catch { e ->
                    Timber.e(e, "콩이 방에 보일 기분을 불러오지 못했어요")
                    emit(KongiMood.Calm)
                }
                .map { mood -> Moment(today = hour.toLocalDate(), mood = mood) }
        }

    val state: StateFlow<KongiRoomState> = combine(
        observePet().map<Pet?, Loaded<Pet?>> { Loaded.Value(it) }.catch { e ->
            Timber.e(e, "콩이 방에 보일 콩이를 불러오지 못했어요")
            emit(Loaded.Failed)
        },
        observeKongiGrowth().map<KongiGrowth, Loaded<KongiGrowth>> { Loaded.Value(it) }
            .catch { e ->
                Timber.e(e, "콩이 방에 보일 성장 기록을 불러오지 못했어요")
                emit(Loaded.Failed)
            },
        moment,
        renameField,
    ) { pet, growth, moment, renameField ->
        if (pet is Loaded.Value && growth is Loaded.Value) {
            KongiRoomState(
                today = moment.today,
                content = KongiRoomContent.READY,
                name = pet.value?.name,
                isRenaming = renameField.isOpen && pet.value != null,
                newNameError = renameField.error,
                stage = growth.value.stage,
                mood = moment.mood,
                growth = growth.value.toUi(),
                journal = growthJournalOf(pet.value, growth.value.milestones),
            )
        } else {
            KongiRoomState(today = moment.today, content = KongiRoomContent.LOAD_FAILED)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = KongiRoomState(today = clock.today()),
    )

    fun onAction(action: KongiRoomAction) {
        when (action) {
            KongiRoomAction.OnBackClick -> Unit
            KongiRoomAction.OnRenameClick -> openRenameField()
            KongiRoomAction.OnRenameConfirm -> rename()
            KongiRoomAction.OnRenameDismiss -> closeRenameField()
        }
    }

    private fun openRenameField() {
        newName.setTextAndPlaceCursorAtEnd(state.value.name ?: return)
        savedStateHandle[KEY_IS_RENAMING] = true
    }

    private fun closeRenameField() {
        savedStateHandle[KEY_IS_RENAMING] = false
        newNameError.value = null
    }

    private fun rename() {
        if (renaming?.isActive == true) return
        val name = newName.text.toString()
        newNameError.value = null
        renaming = viewModelScope.launch {
            renameKongi(name)
                .onSuccess { closeRenameField() }
                .onFailure { error -> newNameError.value = NameError(name, error.toUiText()) }
        }
    }

    /** Whether the field for another name is open, and the message under it. */
    private data class RenameField(val isOpen: Boolean, val error: UiText?)

    /** A failure for the [text] the field held when it was saved. */
    private data class NameError(val text: String, val message: UiText) {
        fun messageFor(current: String): UiText? = message.takeIf { current == text }
    }

    /** The device's date and Kongi's mood in the hour they were read. */
    private data class Moment(val today: LocalDate, val mood: KongiMood)

    /** A value read from storage, or the mark that reading it failed. */
    private sealed interface Loaded<out T> {
        data class Value<T>(val value: T) : Loaded<T>

        data object Failed : Loaded<Nothing>
    }

    private companion object {
        const val KEY_NEW_NAME = "new_name"
        const val KEY_IS_RENAMING = "is_renaming"

        /** Keeps the state through a configuration change. */
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
