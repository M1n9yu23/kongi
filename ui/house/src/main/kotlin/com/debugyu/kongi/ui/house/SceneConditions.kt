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

package com.debugyu.kongi.ui.house

import androidx.compose.runtime.Immutable

/**
 * The time of day, weather and season a scene is drawn in.
 *
 * @property snowing covers the ground, the hills and the tops of things outdoors in snow and freezes
 *   the pond, whatever ground the yard has.
 * @property spring brings up bamboo shoots in front of the bamboo grove.
 */
@Immutable
data class SceneConditions(
    val light: SceneLight,
    val snowing: Boolean = false,
    val spring: Boolean = false,
)
