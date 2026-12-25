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

/** What the floor of the cabin is made of. */
enum class CabinFloor(override val price: Int = 0) : HouseItem {
    Floorboards,
    DarkFloorboards(price = 20),

    /** Green and white tiles. */
    CheckedTiles(price = 20),

    /** Large sheets of yellow oiled paper, as on a heated Korean floor. */
    OiledPaper(price = 20),
}
