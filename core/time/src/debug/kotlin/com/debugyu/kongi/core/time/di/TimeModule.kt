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

package com.debugyu.kongi.core.time.di

import com.debugyu.kongi.core.domain.AppClock
import com.debugyu.kongi.core.domain.ClockTicks
import com.debugyu.kongi.core.time.DebugAppClock
import com.debugyu.kongi.core.time.DebugClockTicks
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/** Binds the clock that adb can move, and ticks that follow its moves. Debug builds only. */
@Module
@InstallIn(SingletonComponent::class)
internal interface TimeModule {

    @Binds
    fun appClock(clock: DebugAppClock): AppClock

    @Binds
    fun clockTicks(ticks: DebugClockTicks): ClockTicks
}
