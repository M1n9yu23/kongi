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

import com.debugyu.kongi.data.house.entity.GivenSnackEntity
import com.debugyu.kongi.data.house.entity.OwnedItemEntity

/**
 * What one sync step does.
 *
 * @property store the rows the device takes from the backup, in place of its own where it has them.
 * @property upload the rows the backup should receive.
 */
internal data class HouseSyncPlan(val store: HouseRows, val upload: HouseRows)

/**
 * Brings the device's house and the backup's together.
 *
 * **Things brought home:** everything either side has. Paid for on both, a thing costs the fewer of
 * the leaves, so one that came as a gift on one device costs nothing on the other either.
 *
 * **Snacks:** every one given on either side. Each has an id of its own, so none counts twice.
 *
 * **The cabin, the yard and the air:** each on its own, the one changed later, and the backup's when
 * both were changed at the same time. On the [isFirstSync] of a device with this user's backup it is
 * the backup's whatever the times say: a new phone, where one thing was moved before signing in,
 * would otherwise replace the house a user arranged over months.
 */
internal fun planHouseSync(
    device: HouseRows,
    backup: HouseBackupSnapshot,
    isFirstSync: Boolean,
): HouseSyncPlan {
    val keepsCabin = backup.cabin.isKeptOver(device.cabin?.updatedAt, isFirstSync)
    val keepsYard = backup.yard.isKeptOver(device.yard?.updatedAt, isFirstSync)
    val keepsAmbience = backup.ambience.isKeptOver(device.ambience?.updatedAt, isFirstSync)
    return HouseSyncPlan(
        store = HouseRows(
            cabin = backup.cabin?.row.takeIf { keepsCabin && it != device.cabin },
            yard = backup.yard?.row.takeIf { keepsYard && it != device.yard },
            ambience = backup.ambience?.row.takeIf { keepsAmbience && it != device.ambience },
            ownedItems = backup.ownedItems.missingOrDearerIn(device.ownedItems),
            givenSnacks = backup.givenSnacks.missingIn(device.givenSnacks),
        ),
        upload = HouseRows(
            cabin = device.cabin.takeUnless { keepsCabin },
            yard = device.yard.takeUnless { keepsYard },
            ambience = device.ambience.takeUnless { keepsAmbience },
            ownedItems = device.ownedItems.missingOrDearerIn(backup.ownedItems),
            givenSnacks = device.givenSnacks.missingIn(backup.givenSnacks),
        ),
    )
}

/** Whether the backup's arrangement stays when the device has one changed at [deviceUpdatedAt], if any. */
private fun BackupArrangement<*>?.isKeptOver(
    deviceUpdatedAt: Long?,
    isFirstSync: Boolean,
): Boolean = this != null &&
    (deviceUpdatedAt == null || isFirstSync || updatedAt >= deviceUpdatedAt)

private fun List<OwnedItemEntity>.missingOrDearerIn(
    others: List<OwnedItemEntity>,
): List<OwnedItemEntity> {
    val otherLeaves = others.associate { (it.kind to it.item) to it.leavesSpent }
    return filter { own ->
        otherLeaves[own.kind to own.item]?.let { it > own.leavesSpent } ?: true
    }
}

private fun List<GivenSnackEntity>.missingIn(
    others: List<GivenSnackEntity>,
): List<GivenSnackEntity> {
    val otherIds = others.mapTo(mutableSetOf()) { it.id }
    return filterNot { it.id in otherIds }
}
