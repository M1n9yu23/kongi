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

package com.debugyu.kongi.feature.postcard.impl

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.debugyu.kongi.core.domain.AppClock
import com.debugyu.kongi.core.domain.ApplicationScope
import com.debugyu.kongi.core.domain.onFailure
import com.debugyu.kongi.domain.pet.usecase.ObservePetUseCase
import com.debugyu.kongi.domain.postcard.model.Postcard
import com.debugyu.kongi.domain.postcard.usecase.MarkPostcardReadUseCase
import com.debugyu.kongi.domain.postcard.usecase.ObservePostcardsUseCase
import com.debugyu.kongi.feature.postcard.impl.model.toUi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import timber.log.Timber
import java.time.LocalDate
import javax.inject.Inject

/**
 * The postcards that were unread when the screen opened. Which ones they are is kept in the
 * [SavedStateHandle], because showing them marks them as read: after a rotation or once the system
 * has killed the app, the same postcards are still there. One that arrives later waits outside.
 */
@HiltViewModel
internal class PostcardViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    clock: AppClock,
    observePostcards: ObservePostcardsUseCase,
    observePet: ObservePetUseCase,
    private val markRead: MarkPostcardReadUseCase,
    @param:ApplicationScope private val appScope: CoroutineScope,
) : ViewModel() {

    private val today = clock.today()

    private val turnedOver: StateFlow<Long?> =
        savedStateHandle.getStateFlow(KEY_TURNED_OVER, null)

    /** The postcards of this visit, or null when they cannot be read. */
    private val postcards: Flow<List<Postcard>?> = observePostcards()
        .map<List<Postcard>, List<Postcard>?> { all ->
            val opened = openedDays(all)
            all.filter { it.firstDay.toEpochDay() in opened }
        }
        .catch { e ->
            Timber.e(e, "엽서를 불러오지 못했어요")
            emit(null)
        }

    private val kongiName: Flow<String?> = observePet().map { it?.name }.catch { e ->
        Timber.e(e, "엽서에 적을 콩이 이름을 불러오지 못했어요")
        emit(null)
    }

    val state: StateFlow<PostcardState> = combine(
        postcards,
        kongiName,
        turnedOver,
    ) { postcards, name, turned ->
        PostcardState(
            today = today,
            content = when {
                postcards == null -> PostcardContent.LOAD_FAILED
                postcards.isEmpty() -> PostcardContent.EMPTY
                else -> PostcardContent.READY
            },
            kongiName = name,
            postcards = postcards.orEmpty().map { it.toUi() },
            turnedOver = turned?.let(LocalDate::ofEpochDay),
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = PostcardState(today = today),
    )

    fun onAction(action: PostcardAction) {
        when (action) {
            is PostcardAction.OnPostcardShown -> read(action.firstDay)

            is PostcardAction.OnTurnClick -> {
                val day = action.firstDay.toEpochDay()
                savedStateHandle[KEY_TURNED_OVER] = day.takeIf { it != turnedOver.value }
            }

            PostcardAction.OnCloseClick -> Unit
        }
    }

    /** Returns the first days of this visit's postcards, picked from [all] the first time. */
    private fun openedDays(all: List<Postcard>): LongArray =
        savedStateHandle.get<LongArray>(KEY_OPENED)
            ?: all.filterNot { it.isRead }
                .map { it.firstDay.toEpochDay() }
                .toLongArray()
                .also { savedStateHandle[KEY_OPENED] = it }

    /** Goes on when the screen is closed right away. One that cannot be marked stays unread. */
    private fun read(firstDay: LocalDate) {
        appScope.launch {
            markRead(firstDay).onFailure { error ->
                Timber.w("엽서를 읽은 것으로 적지 못했어요 (주=%s, 오류=%s)", firstDay, error)
            }
        }
    }

    private companion object {
        /** Keeps the state through a configuration change. */
        const val STOP_TIMEOUT_MILLIS = 5_000L

        const val KEY_OPENED = "opened"
        const val KEY_TURNED_OVER = "turned_over"
    }
}
