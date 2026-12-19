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

package com.debugyu.kongi.data.pet

import com.debugyu.kongi.core.domain.AppInitializer
import com.debugyu.kongi.core.domain.ApplicationScope
import com.debugyu.kongi.domain.pet.usecase.RecordGrowthMilestonesUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

/**
 * Keeps Kongi's growth journal up to date for as long as the process lives, whichever screen,
 * the watch or a restored backup moved the bamboo leaves.
 *
 * Returns at once: the recording runs in the [ApplicationScope] scope, and both databases are
 * opened there, off the main thread.
 *
 * A read that fails, such as `habit.db` refusing to open on a full disk, stops the recording for
 * the rest of the process instead of reaching the scope, where an uncaught exception would crash
 * the app on every start. The next start tries again and records any stage reached meanwhile,
 * dated that day.
 */
internal class GrowthJournalInitializer @Inject constructor(
    @param:ApplicationScope private val scope: CoroutineScope,
    private val recordGrowthMilestones: RecordGrowthMilestonesUseCase,
) : AppInitializer {

    override fun initialize() {
        scope.launch {
            try {
                recordGrowthMilestones()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Timber.e(e, "성장 일지를 읽지 못해서 이번 실행 동안 기록을 멈췄어요")
            }
        }
    }
}
