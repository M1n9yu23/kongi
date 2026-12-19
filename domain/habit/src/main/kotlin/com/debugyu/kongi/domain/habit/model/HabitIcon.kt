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

package com.debugyu.kongi.domain.habit.model

/**
 * The pixel icons a habit can carry.
 *
 * The domain owns this list so that the phone, the watch and a restored backup agree on what a
 * stored icon means; how each one is drawn belongs to the UI. Constants are only ever appended:
 * the data layer stores them, and a renamed or removed constant would orphan saved habits.
 */
enum class HabitIcon {
    /** A bamboo stalk, for habits that fit no other icon. */
    BAMBOO,

    /** A glass of water. */
    WATER,

    /** An open book. */
    BOOK,

    /** A pencil, for writing and study. */
    PENCIL,

    /** A running shoe. */
    RUN,

    /** A dumbbell. */
    DUMBBELL,

    /** A stretching figure. */
    STRETCH,

    /** A crescent moon, for going to bed on time. */
    MOON,

    /** A rising sun, for getting up early. */
    SUN,

    /** A pill, for medicine and supplements. */
    PILL,

    /** An apple, for eating well. */
    APPLE,

    /** A toothbrush. */
    TOOTHBRUSH,

    /** A broom, for tidying up. */
    BROOM,

    /** A coin, for saving money. */
    COIN,

    /** A music note, for practising an instrument. */
    MUSIC,

    /** A heart, for looking after someone or oneself. */
    HEART,
}
