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

package com.debugyu.kongi.domain.pet.model

import java.time.LocalTime

/**
 * Returns Kongi's mood at [time] of a day that has come as far as [today], after [recentDays], the
 * days [ObserveRecentCareUseCase][com.debugyu.kongi.domain.pet.usecase.ObserveRecentCareUseCase]
 * looks back on. The rules are those of [KongiMoodCalculator].
 *
 * For a device that has the day's list but not the check-ins before it, such as the watch.
 */
fun kongiMoodAt(time: LocalTime, today: KongiCare, recentDays: KongiCare): KongiMood =
    KongiMoodCalculator.moodAt(time, today, recentDays)

/** Returns whether Kongi sleeps at [time], whatever is left to do. */
fun isKongiAsleepAt(time: LocalTime): Boolean = KongiMoodCalculator.isNight(time)
