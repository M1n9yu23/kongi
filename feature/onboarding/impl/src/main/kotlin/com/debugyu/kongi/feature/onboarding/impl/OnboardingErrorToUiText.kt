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

package com.debugyu.kongi.feature.onboarding.impl

import com.debugyu.kongi.core.domain.DataError
import com.debugyu.kongi.core.presentation.UiText
import com.debugyu.kongi.core.presentation.toUiText
import com.debugyu.kongi.domain.habit.error.HabitError
import com.debugyu.kongi.domain.habit.model.Habit
import com.debugyu.kongi.domain.pet.error.PetError
import com.debugyu.kongi.domain.pet.model.Pet

/** The message shown under Kongi's name when adopting it fails. */
internal fun PetError.toUiText(): UiText = when (this) {
    PetError.BLANK_NAME -> UiText.StringResource(R.string.onboarding_kongi_name_blank)

    PetError.NAME_TOO_LONG -> UiText.StringResource(
        R.string.onboarding_name_too_long,
        listOf(Pet.MAX_NAME_LENGTH),
    )

    PetError.DISK_FULL -> DataError.Local.DISK_FULL.toUiText()

    PetError.STORAGE -> DataError.Local.UNKNOWN.toUiText()
}

/**
 * The message shown under the habit's name when making it fails. The schedule and the daily
 * target are fixed on this page, so their errors cannot come from the user and read as a failed
 * save.
 */
internal fun HabitError.toUiText(): UiText = when (this) {
    HabitError.BLANK_NAME -> UiText.StringResource(R.string.onboarding_habit_name_blank)

    HabitError.NAME_TOO_LONG -> UiText.StringResource(
        R.string.onboarding_name_too_long,
        listOf(Habit.MAX_NAME_LENGTH),
    )

    HabitError.DISK_FULL -> DataError.Local.DISK_FULL.toUiText()

    HabitError.NO_SCHEDULED_DAY,
    HabitError.DAILY_TARGET_OUT_OF_RANGE,
    HabitError.NOT_FOUND,
    HabitError.STORAGE,
    -> DataError.Local.UNKNOWN.toUiText()
}
