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

package com.debugyu.kongi.data.postcard

import com.debugyu.kongi.core.domain.AppClock
import com.debugyu.kongi.core.domain.AppInitializer
import com.debugyu.kongi.core.domain.ApplicationScope
import com.debugyu.kongi.core.domain.ClockTicks
import com.debugyu.kongi.domain.account.model.AccountState
import com.debugyu.kongi.domain.account.repository.AccountRepository
import com.debugyu.kongi.domain.account.usecase.ObserveLastBackupUseCase
import com.debugyu.kongi.domain.postcard.usecase.DeliverPostcardsUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

/**
 * Delivers the postcards when the process starts and on each new day while it lives, in the
 * [ApplicationScope] scope.
 *
 * Not on every change of the records: a postcard is written once, and one written halfway through
 * the merge of a cloud backup would keep half a week for good. For the same reason a signed-in
 * device whose first sync has not finished waits for it, then delivers. On a new phone that sync
 * brings the postcards written so far as well.
 *
 * A delivery that fails is tried again on the next day or the next start. A read that throws must not
 * reach the scope, where an uncaught exception would crash the app on every start.
 */
internal class PostcardDeliveryInitializer @Inject constructor(
    @param:ApplicationScope private val scope: CoroutineScope,
    private val clock: AppClock,
    private val clockTicks: ClockTicks,
    private val accounts: AccountRepository,
    private val observeLastBackup: ObserveLastBackupUseCase,
    private val deliverPostcards: DeliverPostcardsUseCase,
) : AppInitializer {

    override fun initialize() {
        scope.launch {
            combine(
                clockTicks.ticks().map { clock.today() },
                observeRecordsComplete(),
            ) { today, isComplete -> today.takeIf { isComplete } }
                .distinctUntilChanged()
                .collect { if (it != null) deliver() }
        }
    }

    /**
     * Emits whether the device has the records it should write from: always while signed out, and once
     * every domain has synced with the account's backup while signed in.
     */
    @OptIn(ExperimentalCoroutinesApi::class)
    private fun observeRecordsComplete(): Flow<Boolean> =
        accounts.observeAccount().flatMapLatest { state ->
            when (state) {
                is AccountState.SignedIn ->
                    observeLastBackup(state.account.userId)
                        .map { it != null }
                        .catch { e ->
                            Timber.e(e, "백업 상태를 읽지 못해서 엽서를 다음에 가져와요")
                            emit(false)
                        }

                AccountState.SignedOut, AccountState.Unavailable -> flowOf(true)
            }
        }.distinctUntilChanged()

    private suspend fun deliver() {
        try {
            deliverPostcards(clock.firstDayOfWeek())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Timber.e(e, "기록을 읽지 못해서 엽서를 다음에 가져와요")
        }
    }
}
