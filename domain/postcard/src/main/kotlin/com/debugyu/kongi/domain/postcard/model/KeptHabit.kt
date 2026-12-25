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

package com.debugyu.kongi.domain.postcard.model

import com.debugyu.kongi.domain.habit.model.HabitIcon

/**
 * A habit as it was when a postcard was written, with the number of [days] of that week it was
 * filled on. A copy, so that renaming or deleting the habit leaves the postcard as it arrived.
 *
 * @property name user input: never log it.
 */
data class KeptHabit(val name: String, val icon: HabitIcon, val days: Int)
