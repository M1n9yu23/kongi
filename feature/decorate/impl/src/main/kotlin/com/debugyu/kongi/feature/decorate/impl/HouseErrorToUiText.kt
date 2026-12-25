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

package com.debugyu.kongi.feature.decorate.impl

import com.debugyu.kongi.core.domain.DataError
import com.debugyu.kongi.core.presentation.UiText
import com.debugyu.kongi.core.presentation.toUiText
import com.debugyu.kongi.domain.house.error.HouseError

/** The message for a purchase or a change to the house that failed. */
internal fun HouseError.toUiText(): UiText = when (this) {
    HouseError.NOT_ENOUGH_LEAVES -> UiText.StringResource(R.string.decorate_not_enough_leaves)
    HouseError.DISK_FULL -> DataError.Local.DISK_FULL.toUiText()
    HouseError.STORAGE -> DataError.Local.UNKNOWN.toUiText()
}
