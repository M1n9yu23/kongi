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

package com.debugyu.kongi.domain.house.model

/** The part of the cabin a piece of [Furniture] belongs to, from the farthest to the closest. */
enum class FurnitureSpot {
    /** Hangs on the wall. */
    Wall,

    /** Hangs from the ceiling, in front of the wall. */
    Ceiling,

    /** Lies flat, under everything that stands on the floor. */
    FloorCovering,

    /** Stands on the floor. */
    Floor,
}
