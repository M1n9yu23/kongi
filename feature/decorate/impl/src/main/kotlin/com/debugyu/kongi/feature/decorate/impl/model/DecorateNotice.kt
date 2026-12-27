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

package com.debugyu.kongi.feature.decorate.impl.model

import androidx.compose.runtime.Immutable
import com.debugyu.kongi.domain.house.model.PlaceableItem

/**
 * What a screen reader is told about the user's last change. The buttons that make these changes go
 * away or are disabled with them, so nothing else would say that they worked.
 */
@Immutable
internal sealed interface DecorateNotice {

    /** [item] is put away. */
    data class PutAway(val item: PlaceableItem) : DecorateNotice

    /** A change is taken back, and [stepsLeft] more can be. */
    data class Undone(val stepsLeft: Int) : DecorateNotice
}
