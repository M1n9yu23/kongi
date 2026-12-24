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

/** What stands between the yard and its [YardBackdrop]. */
enum class YardFence(override val price: Int = 0) : HouseItem {
    StoneWall,

    /** Pickets with gaps the backdrop shows through. */
    WoodenFence(price = 20),

    /** Nothing: the yard runs into the backdrop. */
    None,
}
