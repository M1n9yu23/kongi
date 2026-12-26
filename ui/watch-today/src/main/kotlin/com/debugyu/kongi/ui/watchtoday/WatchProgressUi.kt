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

package com.debugyu.kongi.ui.watchtoday

import com.debugyu.kongi.core.presentation.UiText
import com.debugyu.kongi.domain.watchtoday.model.WatchHabit

/**
 * How far the watch's today has come, as a line of text and, where there is room, a bar.
 *
 * @property fraction the share of the habits today asks for that are filled, from 0 to 1, or null
 *   when every habit listed can wait for another day: there is nothing for a bar to fill.
 */
data class WatchProgressUi(val text: UiText, val fraction: Float?)

/**
 * Returns how far these habits, the ones listed today, have come, or null when none is listed: the
 * screen then says so with [R.string.watch_today_progress_empty] instead of showing an empty bar.
 *
 * Only the habits today asks for count, as on the phone: one done some times a week that can wait
 * for another day is left out until it is done.
 */
fun List<WatchHabit>.toWatchProgressUi(): WatchProgressUi? {
    if (isEmpty()) return null
    val expected = filter { it.isExpected }
    val total = expected.size
    if (total == 0) {
        return WatchProgressUi(
            text = UiText.StringResource(R.string.watch_today_progress_free),
            fraction = null,
        )
    }
    val filled = expected.count { it.isFilled }
    val text = when (filled) {
        0 -> UiText.PluralResource(R.plurals.watch_today_progress_none, total, listOf(total))

        total -> UiText.StringResource(R.string.watch_today_progress_all)

        else -> UiText.PluralResource(
            R.plurals.watch_today_progress_some,
            total,
            listOf(filled, total),
        )
    }
    return WatchProgressUi(text = text, fraction = filled.toFloat() / total)
}
