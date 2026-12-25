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

import android.content.res.Resources
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.res.stringResource
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.KongiStage

/**
 * Returns what a screen reader says for Kongi: the stage's name and how Kongi feels, such as
 * "Little Kongi, smiling".
 */
@Composable
@ReadOnlyComposable
fun kongiDescription(stage: KongiStage, mood: KongiMood): String = stringResource(
    R.string.pet_kongi_description,
    stringResource(stage.nameRes),
    stringResource(mood.descriptionRes),
)

/**
 * Returns what a screen reader says for Kongi, as [kongiDescription] does, for surfaces drawn
 * outside Compose such as a watch tile.
 */
fun kongiDescription(resources: Resources, stage: KongiStage, mood: KongiMood): String =
    resources.getString(
        R.string.pet_kongi_description,
        resources.getString(stage.nameRes),
        resources.getString(mood.descriptionRes),
    )

/**
 * Returns what a screen reader says for Kongi at home: as for its mood, but with what it does while
 * it follows a habit or eats a snack, such as "Little Kongi, reading a book".
 */
@Composable
@ReadOnlyComposable
fun kongiDescription(state: KongiAtHomeState): String {
    val act = (state.doing as? KongiDoing.Following)?.act
        ?: return kongiDescription(state.stage, state.mood)
    return stringResource(
        R.string.pet_kongi_description,
        stringResource(state.stage.nameRes),
        stringResource(act.descriptionRes),
    )
}

/**
 * Returns the name of Kongi at [stage], such as "Little Kongi", for display. The words are joined
 * by no-break spaces so that a sentence holding the name, such as "8 more leaves to Little Kongi",
 * wraps before the name rather than inside it at large font sizes.
 */
@Composable
@ReadOnlyComposable
fun kongiStageName(stage: KongiStage): String = keepWordsTogether(stringResource(stage.nameRes))

/** Replaces each space in [name] with a no-break space, so a line never breaks inside it. */
internal fun keepWordsTogether(name: String): String = name.replace(' ', NO_BREAK_SPACE)

@get:StringRes
private val KongiStage.nameRes: Int
    get() = when (this) {
        KongiStage.Newborn -> R.string.pet_stage_newborn
        KongiStage.Baby -> R.string.pet_stage_baby
        KongiStage.Little -> R.string.pet_stage_little
        KongiStage.Young -> R.string.pet_stage_young
        KongiStage.Grown -> R.string.pet_stage_grown
    }

@get:StringRes
private val KongiMood.descriptionRes: Int
    get() = when (this) {
        KongiMood.Sparkling -> R.string.pet_mood_sparkling
        KongiMood.Cheerful -> R.string.pet_mood_cheerful
        KongiMood.Calm -> R.string.pet_mood_calm
        KongiMood.Gloomy -> R.string.pet_mood_gloomy
        KongiMood.Asleep -> R.string.pet_mood_asleep
    }

@get:StringRes
private val KongiAct.descriptionRes: Int
    get() = when (this) {
        KongiAct.Read -> R.string.pet_act_read
        KongiAct.Drink -> R.string.pet_act_drink
        KongiAct.Exercise -> R.string.pet_act_exercise
        KongiAct.Sweep -> R.string.pet_act_sweep
        KongiAct.Write -> R.string.pet_act_write
        KongiAct.Listen -> R.string.pet_act_listen
        KongiAct.BrushTeeth -> R.string.pet_act_brush_teeth
        KongiAct.Sleep -> R.string.pet_mood_asleep
        KongiAct.EatBambooShoot -> R.string.pet_act_eat_bamboo_shoot
        KongiAct.EatWatermelon -> R.string.pet_act_eat_watermelon
        KongiAct.EatSweetPotato -> R.string.pet_act_eat_sweet_potato
        KongiAct.EatIcePop -> R.string.pet_act_eat_ice_pop
        KongiAct.EatStrawberryCake -> R.string.pet_act_eat_strawberry_cake
    }

private const val NO_BREAK_SPACE = '\u00A0'
