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

/**
 * What the phone says about the week of a habit done some times a week, leaving out the list's
 * date, so that it still holds after a tap the phone has not confirmed.
 *
 * @property filledBefore the days of the week before the list's date the habit was filled on.
 * @property target the days the week asks for.
 * @property isNeeded whether the week cannot do without the list's date.
 */
data class WatchWeek(val filledBefore: Int, val target: Int, val isNeeded: Boolean)
