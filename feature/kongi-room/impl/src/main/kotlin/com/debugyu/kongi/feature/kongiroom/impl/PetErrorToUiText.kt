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

package com.debugyu.kongi.feature.kongiroom.impl

import com.debugyu.kongi.core.domain.DataError
import com.debugyu.kongi.core.presentation.UiText
import com.debugyu.kongi.core.presentation.toUiText
import com.debugyu.kongi.domain.pet.error.PetError
import com.debugyu.kongi.domain.pet.model.Pet

/** The message shown under the new name when renaming Kongi fails. */
internal fun PetError.toUiText(): UiText = when (this) {
    PetError.BLANK_NAME -> UiText.StringResource(R.string.kongi_room_name_blank)

    PetError.NAME_TOO_LONG -> UiText.StringResource(
        R.string.kongi_room_name_too_long,
        listOf(Pet.MAX_NAME_LENGTH),
    )

    PetError.DISK_FULL -> DataError.Local.DISK_FULL.toUiText()

    PetError.STORAGE -> DataError.Local.UNKNOWN.toUiText()
}
