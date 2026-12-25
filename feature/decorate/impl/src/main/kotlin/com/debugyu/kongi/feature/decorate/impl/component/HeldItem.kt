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

package com.debugyu.kongi.feature.decorate.impl.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import com.debugyu.kongi.domain.house.model.PlacedItem
import kotlinx.coroutines.delay

/** An item under the finger, or let go a moment ago once it is no longer [isMoving]. */
internal data class HeldItem(val placed: PlacedItem, val isMoving: Boolean)

/**
 * Remembers what the finger holds in the place laid out as [layout]. An item stays where it was let go
 * until the layout has it there instead. A change that is taken back at once may never show in the
 * layout, so the wait is short either way.
 */
@Composable
internal fun rememberHeldItem(layout: Any): MutableState<HeldItem?> {
    val held = remember { mutableStateOf<HeldItem?>(null) }
    LaunchedEffect(layout) { if (held.value?.isMoving == false) held.value = null }
    LaunchedEffect(held.value) {
        if (held.value?.isMoving == false) {
            delay(DROP_WAIT_MILLIS)
            held.value = null
        }
    }
    return held
}

/** Longer than a change takes to come back around to the screen. */
private const val DROP_WAIT_MILLIS = 500L
