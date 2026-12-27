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

/**
 * Everything `house.db` keeps about the house. The rows are what the backup exchanges too: they hold
 * names as text, so a thing only a newer version of the app knows passes through this one unharmed.
 */
internal data class HouseRows(
    val cabin: CabinEntity? = null,
    val yard: YardEntity? = null,
    val ambience: AmbienceEntity? = null,
    val ownedItems: List<OwnedItemEntity> = emptyList(),
    val givenSnacks: List<GivenSnackEntity> = emptyList(),
) {
    val isEmpty: Boolean get() = this == HouseRows()
}

/**
 * One arrangement in the backup.
 *
 * @property row null when a newer version of the app wrote it in a way this one cannot read. It is
 *   still known to be there and how recent it is, so an older one does not take its place.
 */
internal data class BackupArrangement<T : Any>(val updatedAt: Long, val row: T?)

/**
 * The house in the backup.
 *
 * @property fromServer whether the server confirmed this; false when it comes from the device's
 *   cache, as it does offline.
 * @property hasPendingWrites whether it includes a write of this device the server has not
 *   confirmed yet.
 */
internal data class HouseBackupSnapshot(
    val cabin: BackupArrangement<CabinEntity>? = null,
    val yard: BackupArrangement<YardEntity>? = null,
    val ambience: BackupArrangement<AmbienceEntity>? = null,
    val ownedItems: List<OwnedItemEntity> = emptyList(),
    val givenSnacks: List<GivenSnackEntity> = emptyList(),
    val fromServer: Boolean,
    val hasPendingWrites: Boolean,
)
