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

package com.debugyu.kongi.feature.postcard.impl

import com.debugyu.kongi.domain.habit.model.HabitIcon
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.domain.postcard.model.PostcardPlace
import com.debugyu.kongi.domain.postcard.model.Season
import com.debugyu.kongi.feature.postcard.impl.model.KeptHabitUi
import com.debugyu.kongi.feature.postcard.impl.model.PostcardGiftUi
import com.debugyu.kongi.feature.postcard.impl.model.PostcardUi
import java.time.LocalDate

/** Postcards for the tests that draw the screen. */
internal object PostcardFixtures {

    /** The postcard in the design mock-up. */
    val SNOWY_VILLAGE = PostcardUi(
        firstDay = LocalDate.of(2026, 12, 14),
        lastDay = LocalDate.of(2026, 12, 20),
        place = PostcardPlace.SnowyVillage,
        season = Season.Winter,
        stage = KongiStage.Little,
        habits = listOf(
            KeptHabitUi("책 읽기", HabitIcon.BOOK, 5),
            KeptHabitUi("스트레칭", HabitIcon.STRETCH, 4),
            KeptHabitUi("물 마시기", HabitIcon.WATER, 3),
            KeptHabitUi("방 정리하기", HabitIcon.BROOM, 2),
        ),
        gift = PostcardGiftUi.Backdrop,
    )

    /** From a week with nothing more than started, across the turn of a year. */
    val BAMBOO_GROVE = PostcardUi(
        firstDay = LocalDate.of(2025, 12, 28),
        lastDay = LocalDate.of(2026, 1, 3),
        place = PostcardPlace.BambooGrove,
        season = Season.Winter,
        stage = KongiStage.Newborn,
        habits = emptyList(),
    )

    /** From last year, about more habits with longer names than the card has room for. */
    val MAPLE_MOUNTAIN = PostcardUi(
        firstDay = LocalDate.of(2025, 11, 10),
        lastDay = LocalDate.of(2025, 11, 16),
        place = PostcardPlace.MapleMountain,
        season = Season.Autumn,
        stage = KongiStage.Grown,
        habits = listOf(
            KeptHabitUi("자기 전에 책 열 쪽 읽고 오늘 있었던 일 세 줄로 적기", HabitIcon.BOOK, 7),
        ) + HabitIcon.entries.take(6).map { KeptHabitUi("저녁에 한 바퀴 달리기", it, 3) },
        gift = PostcardGiftUi.ReturnedLeaves(40),
    )

    val STATE = PostcardState(
        today = LocalDate.of(2026, 12, 21),
        content = PostcardContent.READY,
        kongiName = "콩이",
        postcards = listOf(SNOWY_VILLAGE),
    )
}
