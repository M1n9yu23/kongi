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

package com.debugyu.kongi.data.postcard.mapper

import assertk.assertThat
import assertk.assertions.isEqualTo
import com.debugyu.kongi.data.postcard.entity.PostcardEntity
import com.debugyu.kongi.domain.habit.model.HabitIcon
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.domain.postcard.model.KeptHabit
import com.debugyu.kongi.domain.postcard.model.Postcard
import com.debugyu.kongi.domain.postcard.model.PostcardPlace
import org.junit.jupiter.api.Test
import java.time.LocalDate

internal class PostcardMapperTest {

    private val postcard = Postcard(
        firstDay = LocalDate.of(2026, 12, 14),
        place = PostcardPlace.SnowyVillage,
        stage = KongiStage.Little,
        keptHabits = listOf(KeptHabit("책 \"읽기\" 🐼", HabitIcon.BOOK, days = 5)),
        opensBackdrop = true,
        returnedLeaves = 60,
        isRead = true,
    )

    @Test
    fun postcard_storedAndRead_isTheSame() {
        assertThat(postcard.toEntity().toPostcard()).isEqualTo(postcard)
    }

    /** The stored form is fixed: a released app has to read what an earlier one wrote. */
    @Test
    fun entity_asReleased_isRead() {
        val stored = PostcardEntity(
            firstDay = LocalDate.of(2026, 12, 14),
            place = "SnowyVillage",
            stage = "Little",
            keptHabits = """[{"name":"Read","icon":"BOOK","days":5}]""",
            opensBackdrop = true,
            returnedLeaves = 60,
            isRead = true,
        )

        assertThat(stored.toPostcard())
            .isEqualTo(postcard.copy(keptHabits = listOf(KeptHabit("Read", HabitIcon.BOOK, 5))))
    }

    @Test
    fun entity_fromANewerVersion_keepsTheWeekWithWhatIsKnown() {
        val stored = postcard.toEntity().copy(
            place = "Moon",
            stage = "Ancient",
            keptHabits = """[{"name":"Fly","icon":"ROCKET","days":3,"note":"new"}]""",
        )

        assertThat(stored.toPostcard()).isEqualTo(
            postcard.copy(
                place = PostcardPlace.BambooGrove,
                stage = KongiStage.Newborn,
                keptHabits = listOf(KeptHabit("Fly", HabitIcon.BAMBOO, days = 3)),
            ),
        )
    }
}
