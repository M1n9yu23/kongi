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

package com.debugyu.kongi.feature.decorate.impl.model

import androidx.annotation.StringRes
import com.debugyu.kongi.domain.house.model.Furniture
import com.debugyu.kongi.feature.decorate.impl.R

/** What the piece is called. */
@get:StringRes
internal val Furniture.nameRes: Int
    get() = when (this) {
        Furniture.Bed -> R.string.decorate_bed
        Furniture.Bookshelf -> R.string.decorate_bookshelf
        Furniture.Stove -> R.string.decorate_stove
        Furniture.PottedBamboo -> R.string.decorate_potted_bamboo
        Furniture.TeaTable -> R.string.decorate_tea_table
        Furniture.Rug -> R.string.decorate_rug
        Furniture.PaperLantern -> R.string.decorate_paper_lantern
        Furniture.SeaPicture -> R.string.decorate_sea_picture
        Furniture.LeafPicture -> R.string.decorate_leaf_picture
        Furniture.Sofa -> R.string.decorate_sofa
        Furniture.Desk -> R.string.decorate_desk
        Furniture.Clock -> R.string.decorate_clock
        Furniture.Cushion -> R.string.decorate_cushion
        Furniture.FloorLamp -> R.string.decorate_floor_lamp
    }
