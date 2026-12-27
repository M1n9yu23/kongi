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

package com.debugyu.kongi.data.house.sync

import com.debugyu.kongi.data.house.entity.AmbienceEntity
import com.debugyu.kongi.data.house.entity.CabinEntity
import com.debugyu.kongi.data.house.entity.GivenSnackEntity
import com.debugyu.kongi.data.house.entity.OwnedItemEntity
import com.debugyu.kongi.data.house.entity.YardEntity
import com.debugyu.kongi.data.house.mapper.toAmbience
import com.debugyu.kongi.data.house.mapper.toCabin
import com.debugyu.kongi.data.house.mapper.toYard

/**
 * The field names of the house's documents, `users/{uid}/house/home` and `users/{uid}/house/snacks`.
 * Changing one breaks every backup already written, as well as the security rules in
 * `firebase/firestore.rules`.
 *
 * `home` holds the arrangements, each a map of the columns of its table, and [OWNED], a map from
 * `kind:item` to the leaves spent on it. `snacks` holds [GIVEN], a map from `snack:id` to the leaves
 * spent on it. The snacks only ever grow in number, so they are kept apart from what is written
 * again with every change to the house.
 */
internal object HouseFields {
    const val OWNED = "owned"
    const val GIVEN = "given"

    const val CABIN = "cabin"
    const val VIEW = "view"
    const val FURNITURE = "furniture"
    const val COLORS = "colors"
    const val WALLPAPER = "wallpaper"
    const val FLOOR = "floor"

    const val YARD = "yard"
    const val BACKDROP = "backdrop"
    const val FENCE = "fence"
    const val GROUND = "ground"
    const val ITEMS = "items"

    const val AMBIENCE = "ambience"
    const val EFFECTS = "effects"
    const val STRENGTH = "strength"
    const val TIME = "time"
    const val CHANGES_DAILY = "changesDaily"

    /** When the user changed an arrangement, in epoch milliseconds. */
    const val UPDATED_AT = "updatedAt"

    /** Set by the server on every write. */
    const val SERVER_UPDATED_AT = "serverUpdatedAt"
}

private const val KEY_SEPARATOR = ':'

/** Reads the cabin from the fields of `home`, or null when there is none. */
internal fun cabinOf(home: Map<String, Any?>): BackupArrangement<CabinEntity>? =
    home.arrangementOf(HouseFields.CABIN) { cabin, updatedAt ->
        CabinEntity(
            view = cabin.text(HouseFields.VIEW),
            furniture = cabin.text(HouseFields.FURNITURE),
            colors = cabin.text(HouseFields.COLORS),
            wallpaper = cabin.text(HouseFields.WALLPAPER),
            floor = cabin.text(HouseFields.FLOOR),
            updatedAt = updatedAt,
        ).also { it.toCabin() }
    }

/** Reads the yard as [cabinOf] does the cabin. */
internal fun yardOf(home: Map<String, Any?>): BackupArrangement<YardEntity>? =
    home.arrangementOf(HouseFields.YARD) { yard, updatedAt ->
        YardEntity(
            backdrop = yard.text(HouseFields.BACKDROP),
            fence = yard.text(HouseFields.FENCE),
            ground = yard.text(HouseFields.GROUND),
            items = yard.text(HouseFields.ITEMS),
            updatedAt = updatedAt,
        ).also { it.toYard() }
    }

/** Reads the air as [cabinOf] does the cabin. */
internal fun ambienceOf(home: Map<String, Any?>): BackupArrangement<AmbienceEntity>? =
    home.arrangementOf(HouseFields.AMBIENCE) { ambience, updatedAt ->
        AmbienceEntity(
            effects = ambience.text(HouseFields.EFFECTS),
            strength = ambience.text(HouseFields.STRENGTH),
            time = ambience[HouseFields.TIME] as? String,
            changesDaily = requireNotNull(ambience[HouseFields.CHANGES_DAILY] as? Boolean),
            updatedAt = updatedAt,
        ).also { it.toAmbience() }
    }

/** Reads what was brought home from the fields of `home`, skipping entries it cannot read. */
internal fun ownedItemsOf(home: Map<String, Any?>): List<OwnedItemEntity> =
    home.leavesByKey(HouseFields.OWNED) { kind, item, leaves ->
        OwnedItemEntity(kind, item, leaves)
    }

/** Reads the snacks from the fields of `snacks`, skipping entries it cannot read. */
internal fun givenSnacksOf(snacks: Map<String, Any?>): List<GivenSnackEntity> =
    snacks.leavesByKey(HouseFields.GIVEN) { snack, id, leaves ->
        GivenSnackEntity(id, snack, leaves)
    }

/** The fields of [this] to merge into `home`, apart from the server's write time; empty for none. */
internal fun HouseRows.toHomeFields(): Map<String, Any?> = buildMap {
    cabin?.let {
        put(
            HouseFields.CABIN,
            mapOf(
                HouseFields.VIEW to it.view,
                HouseFields.FURNITURE to it.furniture,
                HouseFields.COLORS to it.colors,
                HouseFields.WALLPAPER to it.wallpaper,
                HouseFields.FLOOR to it.floor,
                HouseFields.UPDATED_AT to it.updatedAt,
            ),
        )
    }
    yard?.let {
        put(
            HouseFields.YARD,
            mapOf(
                HouseFields.BACKDROP to it.backdrop,
                HouseFields.FENCE to it.fence,
                HouseFields.GROUND to it.ground,
                HouseFields.ITEMS to it.items,
                HouseFields.UPDATED_AT to it.updatedAt,
            ),
        )
    }
    ambience?.let {
        put(
            HouseFields.AMBIENCE,
            mapOf(
                HouseFields.EFFECTS to it.effects,
                HouseFields.STRENGTH to it.strength,
                HouseFields.TIME to it.time,
                HouseFields.CHANGES_DAILY to it.changesDaily,
                HouseFields.UPDATED_AT to it.updatedAt,
            ),
        )
    }
    if (ownedItems.isNotEmpty()) {
        put(
            HouseFields.OWNED,
            ownedItems.associate {
                "${it.kind}$KEY_SEPARATOR${it.item}" to it.leavesSpent.toLong()
            },
        )
    }
}

/** The fields of [this] to merge into `snacks`, as [toHomeFields]. */
internal fun HouseRows.toSnackFields(): Map<String, Any?> = if (givenSnacks.isEmpty()) {
    emptyMap()
} else {
    mapOf(
        HouseFields.GIVEN to
            givenSnacks.associate {
                "${it.snack}$KEY_SEPARATOR${it.id}" to it.leavesSpent.toLong()
            },
    )
}

/**
 * Reads the arrangement called [name] with [read], which throws an [IllegalArgumentException] when
 * the fields or the JSON in them are not as this version writes them.
 */
private fun <T : Any> Map<String, Any?>.arrangementOf(
    name: String,
    read: (fields: Map<*, *>, updatedAt: Long) -> T,
): BackupArrangement<T>? {
    val fields = this[name] as? Map<*, *> ?: return null
    val updatedAt = fields[HouseFields.UPDATED_AT] as? Long ?: return null
    val row = try {
        read(fields, updatedAt)
    } catch (_: IllegalArgumentException) {
        null
    }
    return BackupArrangement(updatedAt, row)
}

private fun Map<*, *>.text(field: String): String = requireNotNull(this[field] as? String)

private fun <T> Map<String, Any?>.leavesByKey(
    field: String,
    read: (first: String, second: String, leaves: Int) -> T,
): List<T> {
    val entries = this[field] as? Map<*, *> ?: return emptyList()
    return entries.mapNotNull { (key, value) ->
        val parts = (key as? String)?.split(KEY_SEPARATOR, limit = 2)
        val leaves = (value as? Long)?.takeIf { it in 0..Int.MAX_VALUE }
        if (parts == null || leaves == null || parts.size < 2 || parts.any { it.isEmpty() }) {
            null
        } else {
            read(parts[0], parts[1], leaves.toInt())
        }
    }
}
