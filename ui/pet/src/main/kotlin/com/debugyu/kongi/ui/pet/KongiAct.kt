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

package com.debugyu.kongi.ui.pet

/**
 * What Kongi does along with the user after a habit is checked off, or with a snack.
 *
 * @property isEating whether it eats a snack, which takes the place of the bamboo leaf it otherwise
 *   catches first.
 */
enum class KongiAct(val isEating: Boolean = false) {
    /** Reads a book. */
    Read,

    /** Drinks a glass of water. */
    Drink,

    /** Lifts a barbell. */
    Exercise,

    /** Sweeps up leaves with a broom. */
    Sweep,

    /** Writes in a notebook at a low desk. */
    Write,

    /** Listens to music through headphones. */
    Listen,

    BrushTeeth,

    /** Goes to sleep, in its bed if there is one. */
    Sleep,

    /** Crunches a bamboo shoot, crumbs flying. */
    EatBambooShoot(isEating = true),

    /** Eats a slice of watermelon and spits out the seeds. */
    EatWatermelon(isEating = true),

    /** Eats a steaming hot sweet potato. */
    EatSweetPotato(isEating = true),

    /** Shivers over an ice pop. */
    EatIcePop(isEating = true),

    /** Loves its strawberry cake. */
    EatStrawberryCake(isEating = true),
}
