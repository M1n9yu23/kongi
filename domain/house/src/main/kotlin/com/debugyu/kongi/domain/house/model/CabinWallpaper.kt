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

/** What the walls of the cabin are covered with. */
enum class CabinWallpaper(override val price: Int = 0) : HouseItem {
    /** Green stripes with small bamboo leaves between them. */
    LeafStripes,

    /** White clouds in a pale sky. */
    Clouds(price = 20),

    /** White flowers on pink. */
    Flowers(price = 20),

    /** Mulberry paper with leaves pressed into it, over wooden panels as high as a chair. */
    WoodPanels(price = 25),
}
