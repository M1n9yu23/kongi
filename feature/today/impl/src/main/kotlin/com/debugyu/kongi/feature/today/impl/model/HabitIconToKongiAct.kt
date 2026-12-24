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

package com.debugyu.kongi.feature.today.impl.model

import com.debugyu.kongi.domain.habit.model.HabitIcon
import com.debugyu.kongi.ui.pet.KongiAct

/**
 * Returns what Kongi does along with the user after a habit with this icon is checked off, or null
 * for the icons no act fits: Kongi then only enjoys its bamboo leaf.
 *
 * The icon stands in for the habit because it is the one thing the user picked from a fixed set to
 * say what the habit is about.
 */
internal fun HabitIcon.toKongiAct(): KongiAct? = when (this) {
    HabitIcon.BOOK -> KongiAct.Read
    HabitIcon.WATER, HabitIcon.PILL -> KongiAct.Drink
    HabitIcon.RUN, HabitIcon.DUMBBELL, HabitIcon.STRETCH -> KongiAct.Exercise
    HabitIcon.BROOM -> KongiAct.Sweep
    HabitIcon.PENCIL, HabitIcon.COIN -> KongiAct.Write
    HabitIcon.MUSIC -> KongiAct.Listen
    HabitIcon.TOOTHBRUSH -> KongiAct.BrushTeeth
    HabitIcon.MOON -> KongiAct.Sleep
    HabitIcon.BAMBOO, HabitIcon.SUN, HabitIcon.APPLE, HabitIcon.HEART -> null
}
