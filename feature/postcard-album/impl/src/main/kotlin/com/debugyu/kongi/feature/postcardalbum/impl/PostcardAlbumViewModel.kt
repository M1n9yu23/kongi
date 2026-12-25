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

package com.debugyu.kongi.feature.postcardalbum.impl

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.debugyu.kongi.core.domain.AppClock
import com.debugyu.kongi.domain.postcard.usecase.ObservePostcardsUseCase
import com.debugyu.kongi.feature.postcardalbum.impl.model.byMonth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import timber.log.Timber
import javax.inject.Inject

/** Every postcard, and new ones as they arrive. */
@HiltViewModel
internal class PostcardAlbumViewModel @Inject constructor(
    clock: AppClock,
    observePostcards: ObservePostcardsUseCase,
) : ViewModel() {

    val state: StateFlow<PostcardAlbumState> = observePostcards()
        .map { postcards ->
            PostcardAlbumState(
                today = clock.today(),
                content = if (postcards.isEmpty()) {
                    PostcardAlbumContent.EMPTY
                } else {
                    PostcardAlbumContent.READY
                },
                months = postcards.byMonth(),
            )
        }
        .catch { e ->
            Timber.e(e, "앨범의 엽서를 불러오지 못했어요")
            emit(PostcardAlbumState(clock.today(), PostcardAlbumContent.LOAD_FAILED))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = PostcardAlbumState(clock.today()),
        )

    private companion object {
        /** Keeps the state through a configuration change. */
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
