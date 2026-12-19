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

package com.debugyu.kongi.core.time

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import timber.log.Timber

/**
 * Moves the debug build's clock from adb. Only the shell can send to it: the manifest requires the
 * sender to hold `android.permission.DUMP`, which no installed app can get.
 *
 * ```
 * adb shell am broadcast -a com.debugyu.kongi.debug.TIME_TRAVEL -p com.debugyu.kongi \
 *     --es at 2026-12-12T23:59:30     # or --es by PT1H, or --ez reset true
 * ```
 */
internal class TimeTravelReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val travel = TimeTravel.parse(
            at = intent.getStringExtra(EXTRA_AT),
            by = intent.getStringExtra(EXTRA_BY),
            reset = intent.getBooleanExtra(EXTRA_RESET, false),
        )
        if (travel == null) {
            Timber.w("디버그 시간 이동 요청을 읽지 못했어요. at, by, reset 중 하나를 주세요")
            return
        }
        EntryPointAccessors.fromApplication<TimeTravelEntryPoint>(context).debugAppClock()
            .travel(travel)
    }

    /** Reaches the app's one [DebugAppClock] from a receiver the system creates. */
    @EntryPoint
    @InstallIn(SingletonComponent::class)
    internal interface TimeTravelEntryPoint {
        fun debugAppClock(): DebugAppClock
    }

    private companion object {
        const val EXTRA_AT = "at"
        const val EXTRA_BY = "by"
        const val EXTRA_RESET = "reset"
    }
}
