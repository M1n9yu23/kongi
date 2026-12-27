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

import java.time.LocalDate
import java.time.format.DateTimeParseException

/**
 * The field names of Kongi's document, `users/{uid}/pet/kongi`. Changing one breaks every backup
 * already written, as well as the security rules in `firebase/firestore.rules`.
 */
internal object PetFields {
    const val NAME = "name"
    const val ADOPTED_ON = "adoptedOn"
    const val MILESTONES = "milestones"

    /** Missing until Kongi is renamed, as in every document version 0.1.0 wrote. */
    const val RENAMED_AT = "renamedAt"

    /** Set by the server on every write. */
    const val SERVER_UPDATED_AT = "serverUpdatedAt"
}

/** Reads Kongi from the document's fields; a part this version cannot read is left out. */
internal fun petRecordOf(fields: Map<String, Any?>): PetRecord? {
    val name = fields[PetFields.NAME] as? String ?: return null
    val adoptedOn = (fields[PetFields.ADOPTED_ON] as? String)?.toDateOrNull() ?: return null
    return PetRecord(name, adoptedOn, renamedAt = fields[PetFields.RENAMED_AT] as? Long ?: 0)
}

/** Reads the growth journal from the document's fields, skipping entries it cannot read. */
internal fun milestonesOf(fields: Map<String, Any?>): Map<String, LocalDate> {
    val milestones = fields[PetFields.MILESTONES] as? Map<*, *> ?: return emptyMap()
    return buildMap {
        for ((stage, date) in milestones) {
            val reachedOn = (date as? String)?.toDateOrNull() ?: continue
            put(stage as? String ?: continue, reachedOn)
        }
    }
}

/** The fields [this] upload merges into the document, apart from the server's write time. */
internal fun PetUpload.toFields(): Map<String, Any?> = buildMap {
    pet?.let {
        put(PetFields.NAME, it.name)
        put(PetFields.ADOPTED_ON, it.adoptedOn.toString())
        if (it.renamedAt > 0) put(PetFields.RENAMED_AT, it.renamedAt)
    }
    if (milestones.isNotEmpty()) {
        put(PetFields.MILESTONES, milestones.mapValues { (_, date) -> date.toString() })
    }
}

private fun String.toDateOrNull(): LocalDate? = try {
    LocalDate.parse(this)
} catch (_: DateTimeParseException) {
    null
}
