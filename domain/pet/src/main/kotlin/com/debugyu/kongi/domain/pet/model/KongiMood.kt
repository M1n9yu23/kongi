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

/**
 * How Kongi feels, from the user's recent check-ins and the time of day. No mood is a
 * punishment: the lowest is a little glum, never ill, and one check-in lifts it.
 *
 * The rules that pick a mood live in [KongiMoodCalculator].
 */
enum class KongiMood {
    /** Every habit due today is done. */
    Sparkling,

    /** Most of the last three days' habits are done. */
    Cheerful,

    /** Some of the last three days' habits are done, or there is nothing to judge yet. */
    Calm,

    /** Few of the last three days' habits are done and none yet today. */
    Gloomy,

    /** It is night on the device, whatever is left to do. */
    Asleep,
}
