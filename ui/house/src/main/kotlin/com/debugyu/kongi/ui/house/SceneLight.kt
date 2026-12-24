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

/** The light a scene is seen in. The art stays the same; only the colours of its materials change. */
enum class SceneLight {
    /** A pale sky with the sun just up. */
    Morning,
    Day,

    /** A purple and pink sky with the sun low. Lanterns are lit. */
    Dusk,

    /** Moon and stars. Lanterns and fires light what stands around them. */
    Night,

    /** An overcast sky, for rain and snow. */
    Cloudy,

    /** A pale, sunless sky, for fog. */
    Misty,
    ;

    /**
     * Whether the sky at the top of the yard is pale, so that what lies over it, such as the status
     * bar's icons, has to be dark.
     */
    val isSkyPale: Boolean get() = this != Dusk && this != Night

    /** The same for the wall at the top of the room, which the lamp keeps pale at dusk. */
    val isWallPale: Boolean get() = this != Night
}
