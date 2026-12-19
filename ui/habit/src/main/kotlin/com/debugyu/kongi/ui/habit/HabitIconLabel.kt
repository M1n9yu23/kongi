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

package com.debugyu.kongi.ui.habit

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.res.stringResource
import com.debugyu.kongi.domain.habit.model.HabitIcon

/** Returns what a screen reader says for [icon] where it stands alone, such as "Book". */
@Composable
@ReadOnlyComposable
fun habitIconLabel(icon: HabitIcon): String = stringResource(icon.labelRes)

@get:StringRes
private val HabitIcon.labelRes: Int
    get() = when (this) {
        HabitIcon.BAMBOO -> R.string.habit_icon_bamboo
        HabitIcon.WATER -> R.string.habit_icon_water
        HabitIcon.BOOK -> R.string.habit_icon_book
        HabitIcon.PENCIL -> R.string.habit_icon_pencil
        HabitIcon.RUN -> R.string.habit_icon_run
        HabitIcon.DUMBBELL -> R.string.habit_icon_dumbbell
        HabitIcon.STRETCH -> R.string.habit_icon_stretch
        HabitIcon.MOON -> R.string.habit_icon_moon
        HabitIcon.SUN -> R.string.habit_icon_sun
        HabitIcon.PILL -> R.string.habit_icon_pill
        HabitIcon.APPLE -> R.string.habit_icon_apple
        HabitIcon.TOOTHBRUSH -> R.string.habit_icon_toothbrush
        HabitIcon.BROOM -> R.string.habit_icon_broom
        HabitIcon.COIN -> R.string.habit_icon_coin
        HabitIcon.MUSIC -> R.string.habit_icon_music
        HabitIcon.HEART -> R.string.habit_icon_heart
    }
