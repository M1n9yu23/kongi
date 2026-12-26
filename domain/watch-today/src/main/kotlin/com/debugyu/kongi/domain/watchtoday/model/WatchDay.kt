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

package com.debugyu.kongi.domain.watchtoday.model

import java.time.LocalDate

/** What the watch can show for its today, depending on what it has from the phone. */
sealed interface WatchDay {

    /**
     * Nothing has arrived from the phone: the phone app has not run since the watch app was
     * installed, or the two have not been in touch since.
     */
    data object NotReceived : WatchDay

    /** The phone's list is for the watch's today, so its habits can be checked in. */
    data class Current(val today: WatchToday) : WatchDay

    /**
     * The phone's list is for another day than [watchDate], usually because the phone app was
     * not running at midnight or the two were apart. Its habits and counts would mislead, so only
     * [kongi] is kept, whose name, stage and room still hold; its mood only tells night from day.
     */
    data class Outdated(val kongi: WatchKongi?, val watchDate: LocalDate) : WatchDay
}
