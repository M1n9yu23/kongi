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

/** The view behind the yard. */
enum class YardBackdrop(override val price: Int = 0) : HouseItem {
    /** The bamboo grove Kongi's house stands in. Every yard starts with it. */
    BambooGrove,

    /** A river in spring, crossed by a red bridge between two cherry trees. */
    CherryRiver(price = 60),

    /** The sea in summer, with a lighthouse. */
    SummerSea(price = 60),

    /** Hills in autumn colours, with a pavilion. */
    MapleMountain(price = 60),

    /** A cabin among firs, below mountains under snow. */
    SnowyVillage(price = 60),
}
