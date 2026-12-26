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

/**
 * One day's habits and Kongi as the phone last published them, with the taps this watch made
 * that the phone has not confirmed yet already counted.
 *
 * @property date the phone's date the list belongs to, which can differ from the watch's today.
 * @property kongi null until the user adopts Kongi on the phone.
 * @property habits the habits due on [date], in the order the phone lists them.
 * @property hapticsEnabled whether the user lets controls vibrate, as set on the phone.
 */
data class WatchToday(
    val date: LocalDate,
    val kongi: WatchKongi?,
    val habits: List<WatchHabit>,
    val hapticsEnabled: Boolean = true,
)
