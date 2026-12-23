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

package com.debugyu.kongi

import com.debugyu.kongi.core.domain.AppInitializer
import com.debugyu.kongi.core.domain.ApplicationScope
import com.debugyu.kongi.domain.pet.usecase.ObserveKongiGrowthUseCase
import com.debugyu.kongi.ui.pet.prepareKongi
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import timber.log.Timber
import javax.inject.Inject

/**
 * Has Kongi's pictures drawn off the main thread, for the stage Kongi is at when the process
 * starts and again each time it grows.
 *
 * When the stage cannot be read, the screens draw what they show themselves, a little later.
 */
internal class KongiPicturesInitializer @Inject constructor(
    @param:ApplicationScope private val scope: CoroutineScope,
    private val observeKongiGrowth: ObserveKongiGrowthUseCase,
) : AppInitializer {

    override fun initialize() {
        observeKongiGrowth()
            .map { it.stage }
            .distinctUntilChanged()
            .onEach { stage -> prepareKongi(stage) }
            .catch { e -> Timber.w(e, "콩이 단계를 읽지 못해서 그림을 미리 그리지 못했어요") }
            .launchIn(scope)
    }
}
