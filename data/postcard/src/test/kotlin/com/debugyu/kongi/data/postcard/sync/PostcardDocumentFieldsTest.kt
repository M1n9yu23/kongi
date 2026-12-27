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

package com.debugyu.kongi.data.postcard.sync

import assertk.assertThat
import assertk.assertions.containsExactlyInAnyOrder
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import com.debugyu.kongi.data.postcard.entity.PostcardEntity
import org.junit.jupiter.api.Test
import java.time.LocalDate

internal class PostcardDocumentFieldsTest {

    @Test
    fun cards_writtenAndRead_areTheSame() {
        val fields = mapOf(PostcardFields.CARDS to listOf(CARD).toCardFields())

        assertThat(postcardsOf(fields)).isEqualTo(mapOf(CARD.firstDay to CARD))
    }

    @Test
    fun cards_doNotSayWhetherTheyWereRead() {
        assertThat(listOf(CARD.copy(isRead = true)).toCardFields())
            .isEqualTo(listOf(CARD).toCardFields())
    }

    @Test
    fun placeOfANewerVersion_isKeptAsItIs() {
        val moon = CARD.copy(place = "Moon", stage = "Ancient")
        val fields = mapOf(PostcardFields.CARDS to listOf(moon).toCardFields())

        assertThat(postcardsOf(fields)).isEqualTo(mapOf(moon.firstDay to moon))
    }

    @Test
    fun unreadableCards_areKnownToBeThere() {
        val good = listOf(CARD).toCardFields().getValue(CARD.firstDay.toString()) as Map<*, *>
        val broken = listOf(
            "a text",
            good - PostcardFields.PLACE,
            good + (PostcardFields.OPENS_BACKDROP to "yes"),
            good + (PostcardFields.RETURNED_LEAVES to -1L),
            good + (PostcardFields.RETURNED_LEAVES to Int.MAX_VALUE + 1L),
            good + (PostcardFields.KEPT_HABITS to "[{"),
            good + (PostcardFields.KEPT_HABITS to "[{\"name\":\"Read\"}]"),
        )

        for (card in broken) {
            val fields = mapOf(PostcardFields.CARDS to mapOf(CARD.firstDay.toString() to card))
            assertThat(postcardsOf(fields), card.toString())
                .isEqualTo(mapOf<LocalDate, PostcardEntity?>(CARD.firstDay to null))
        }
    }

    @Test
    fun entriesNamingNoDay_areSkipped() {
        val card = listOf(CARD).toCardFields().getValue(CARD.firstDay.toString())
        val fields = mapOf(
            PostcardFields.CARDS to mapOf("2026-13-01" to card, "" to card),
            PostcardFields.READ to listOf("2026-12-14", "soon", 3L),
        )

        assertThat(postcardsOf(fields)).isEmpty()
        assertThat(readDaysOf(fields)).isEqualTo(setOf(CARD.firstDay))
    }

    @Test
    fun emptyDocument_hasNothing() {
        assertThat(postcardsOf(emptyMap())).isEmpty()
        assertThat(readDaysOf(emptyMap())).isEmpty()
    }

    @Test
    fun cardFields_haveTheNamesTheRulesKnow() {
        val card = listOf(CARD).toCardFields().getValue("2026-12-14") as Map<*, *>

        assertThat(card.keys).containsExactlyInAnyOrder(
            "place",
            "stage",
            "keptHabits",
            "opensBackdrop",
            "returnedLeaves",
        )
    }

    private companion object {
        val CARD = PostcardEntity(
            firstDay = LocalDate.of(2026, 12, 14),
            place = "SnowyVillage",
            stage = "Little",
            keptHabits = """[{"name":"Read","icon":"BOOK","days":5}]""",
            opensBackdrop = true,
            returnedLeaves = 60,
            isRead = false,
        )
    }
}
