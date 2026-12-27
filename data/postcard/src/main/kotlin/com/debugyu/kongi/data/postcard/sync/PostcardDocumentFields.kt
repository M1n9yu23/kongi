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

import com.debugyu.kongi.data.postcard.entity.PostcardEntity
import com.debugyu.kongi.data.postcard.mapper.toPostcard
import java.time.DateTimeException
import java.time.LocalDate

/**
 * The field names of a postcard document, `users/{uid}/postcards/{year}`. Changing one breaks every
 * backup already written, as well as the security rules in `firebase/firestore.rules`.
 *
 * A document holds the postcards whose first day is in its year: [CARDS], a map from the first day to
 * the columns of the postcard's row, and [READ], a list of the first days of those the user has read.
 * They are apart because a postcard never changes once it is there, which the rules can then insist
 * on. A year at a time keeps both the reads of a sync and the size of a document small.
 */
internal object PostcardFields {
    const val CARDS = "cards"
    const val PLACE = "place"
    const val STAGE = "stage"
    const val KEPT_HABITS = "keptHabits"
    const val OPENS_BACKDROP = "opensBackdrop"
    const val RETURNED_LEAVES = "returnedLeaves"

    const val READ = "read"

    /** Set by the server on every write. */
    const val SERVER_UPDATED_AT = "serverUpdatedAt"
}

/**
 * Reads the postcards of one document. One this version cannot read is null; an entry that does not
 * even name a day is skipped.
 */
internal fun postcardsOf(document: Map<String, Any?>): Map<LocalDate, PostcardEntity?> {
    val cards = document[PostcardFields.CARDS] as? Map<*, *> ?: return emptyMap()
    return buildMap {
        for ((key, fields) in cards) {
            val firstDay = dateOrNull(key) ?: continue
            put(firstDay, (fields as? Map<*, *>)?.toPostcardEntity(firstDay))
        }
    }
}

/** Reads the first days of the postcards read, skipping what is not a day. */
internal fun readDaysOf(document: Map<String, Any?>): Set<LocalDate> =
    (document[PostcardFields.READ] as? List<*>).orEmpty().mapNotNullTo(mutableSetOf(), ::dateOrNull)

/** The entries of [this] for [PostcardFields.CARDS]. */
internal fun List<PostcardEntity>.toCardFields(): Map<String, Any> = associate { card ->
    card.firstDay.toString() to mapOf(
        PostcardFields.PLACE to card.place,
        PostcardFields.STAGE to card.stage,
        PostcardFields.KEPT_HABITS to card.keptHabits,
        PostcardFields.OPENS_BACKDROP to card.opensBackdrop,
        PostcardFields.RETURNED_LEAVES to card.returnedLeaves.toLong(),
    )
}

/** Returns null when the fields or the JSON in them are not as this version writes them. */
private fun Map<*, *>.toPostcardEntity(firstDay: LocalDate): PostcardEntity? = try {
    PostcardEntity(
        firstDay = firstDay,
        place = requireNotNull(this[PostcardFields.PLACE] as? String),
        stage = requireNotNull(this[PostcardFields.STAGE] as? String),
        keptHabits = requireNotNull(this[PostcardFields.KEPT_HABITS] as? String),
        opensBackdrop = requireNotNull(this[PostcardFields.OPENS_BACKDROP] as? Boolean),
        returnedLeaves = requireNotNull(
            (this[PostcardFields.RETURNED_LEAVES] as? Long)?.takeIf { it in 0..Int.MAX_VALUE },
        ).toInt(),
        isRead = false,
    ).also { it.toPostcard() }
} catch (_: IllegalArgumentException) {
    null
}

private fun dateOrNull(value: Any?): LocalDate? = try {
    (value as? String)?.let(LocalDate::parse)
} catch (_: DateTimeException) {
    null
}
