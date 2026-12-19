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

package com.debugyu.kongi.core.notifications

import android.content.BroadcastReceiver
import android.content.Context
import com.debugyu.kongi.core.domain.ApplicationScope
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import timber.log.Timber

/** Reaches the listener and the application scope from receivers the system creates. */
@EntryPoint
@InstallIn(SingletonComponent::class)
internal interface ReminderAlarmEntryPoint {
    fun listener(): ReminderAlarmListener

    @ApplicationScope
    fun applicationScope(): CoroutineScope
}

/**
 * Runs [work] on the listener in the application scope and keeps the broadcast, and with it the
 * process, alive until it finishes. A failure is logged as [what] and goes no further: the next
 * alarm, reset or app start tries again.
 */
internal fun BroadcastReceiver.runForListener(
    context: Context,
    what: String,
    work: suspend ReminderAlarmListener.() -> Unit,
) {
    val entryPoint = EntryPointAccessors.fromApplication<ReminderAlarmEntryPoint>(context)
    val pending = goAsync()
    entryPoint.applicationScope().launch {
        try {
            entryPoint.listener().work()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Timber.e(e, "%s 처리에 실패했어요", what)
        } finally {
            pending.finish()
        }
    }
}
