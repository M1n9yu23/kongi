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

package com.debugyu.kongi.core.designsystem.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.currentCompositeKeyHashCode
import androidx.tracing.Trace

/**
 * Stands in for a screen's content while it is being read. Draws nothing: the content usually
 * arrives before the screen has slid into view, and an indicator would only flash.
 *
 * For as long as it is shown it keeps an async trace section named [SCREEN_LOADING_SECTION] open,
 * so that the navigation benchmark can tell how long a screen stood empty.
 */
@Composable
fun ScreenLoading() {
    val cookie = currentCompositeKeyHashCode.hashCode()
    DisposableEffect(cookie) {
        Trace.beginAsyncSection(SCREEN_LOADING_SECTION, cookie)
        onDispose { Trace.endAsyncSection(SCREEN_LOADING_SECTION, cookie) }
    }
}

/** Repeated as text in the benchmark module, which sees only the installed app. */
private const val SCREEN_LOADING_SECTION = "KongiScreenLoading"
