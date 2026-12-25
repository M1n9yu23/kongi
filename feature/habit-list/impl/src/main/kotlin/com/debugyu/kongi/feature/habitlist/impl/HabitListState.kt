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

package com.debugyu.kongi.feature.habitlist.impl

import androidx.compose.runtime.Immutable
import com.debugyu.kongi.core.presentation.UiText
import com.debugyu.kongi.feature.habitlist.impl.model.HabitListItemUi

/**
 * What the habit list shows.
 *
 * @property habits the habits the user keeps now, in the user's order. While one is dragged it is
 *   already where it would land.
 * @property archived the habits put away, ordered the same way, shown below [habits].
 * @property userMessage a failure to show once, or null.
 */
@Immutable
internal data class HabitListState(
    val content: HabitListContent = HabitListContent.LOADING,
    val habits: List<HabitListItemUi> = emptyList(),
    val archived: List<HabitListItemUi> = emptyList(),
    val userMessage: UiText? = null,
)
