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

/** The floor of the yard. */
enum class YardGround(override val price: Int = 0) : HouseItem {
    Grass,

    /** Grass with a dirt path winding through it. */
    DirtPath(price = 20),

    /** Grass with a row of stepping stones. */
    SteppingStones(price = 20),
    Sand(price = 20),
    Snow(price = 20),
}
