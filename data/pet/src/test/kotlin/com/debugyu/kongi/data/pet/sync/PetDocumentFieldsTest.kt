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

package com.debugyu.kongi.data.pet.sync

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import org.junit.jupiter.api.Test
import java.time.LocalDate

internal class PetDocumentFieldsTest {

    @Test
    fun upload_readsBackAsWritten() {
        val fields = PetUpload(KONGI, mapOf("Baby" to DEC_3)).toFields()

        assertThat(petRecordOf(fields)).isEqualTo(KONGI)
        assertThat(milestonesOf(fields)).isEqualTo(mapOf("Baby" to DEC_3))
    }

    @Test
    fun renamedKongi_readsBackWithTheTime() {
        val renamed = KONGI.copy(renamedAt = 1_766_800_000_000)

        val fields = PetUpload(renamed, emptyMap()).toFields()

        assertThat(petRecordOf(fields)).isEqualTo(renamed)
    }

    @Test
    fun neverRenamedKongi_writesNoRenameTime() {
        val fields = PetUpload(KONGI, emptyMap()).toFields()

        assertThat(fields.keys).isEqualTo(setOf(PetFields.NAME, PetFields.ADOPTED_ON))
    }

    @Test
    fun journalOnly_writesNoKongiFields() {
        val fields = PetUpload(pet = null, mapOf("Baby" to DEC_3)).toFields()

        assertThat(fields.keys).isEqualTo(setOf(PetFields.MILESTONES))
    }

    @Test
    fun emptyDocument_readsAsNothing() {
        assertThat(petRecordOf(emptyMap())).isNull()
        assertThat(milestonesOf(emptyMap())).isEqualTo(emptyMap())
    }

    @Test
    fun unreadableParts_areLeftOut() {
        val fields = mapOf(
            PetFields.NAME to "Kongi",
            PetFields.ADOPTED_ON to "yesterday",
            PetFields.MILESTONES to mapOf("Baby" to "2026-12-03", "Little" to 7L),
        )

        assertThat(petRecordOf(fields)).isNull()
        assertThat(milestonesOf(fields)).isEqualTo(mapOf("Baby" to DEC_3))
    }

    private companion object {
        val DEC_3: LocalDate = LocalDate.of(2026, 12, 3)
        val KONGI = PetRecord("Kongi", LocalDate.of(2026, 12, 1))
    }
}
