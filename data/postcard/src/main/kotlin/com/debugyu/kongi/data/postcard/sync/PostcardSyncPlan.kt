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

/**
 * What one sync step does.
 *
 * @property store the rows the device takes, in place of its own of the same weeks.
 * @property upload what the backup should receive.
 */
internal data class PostcardSyncPlan(val store: List<PostcardEntity>, val upload: PostcardUpload)

/**
 * Brings the postcards on the device and those in the backup together, so both end up with one for
 * every week either side has.
 *
 * Of a week with two, the backup's stays: it is the one another device may already have shown. A
 * postcard read on one device counts as read on all of them, whichever of the two it was.
 */
internal fun planPostcardSync(
    device: List<PostcardEntity>,
    backup: PostcardBackupSnapshot,
): PostcardSyncPlan {
    val deviceByDay = device.associateBy { it.firstDay }
    val readDays = backup.readDays + device.filter { it.isRead }.map { it.firstDay }
    val merged = deviceByDay + backup.cards.values.filterNotNull().associateBy { it.firstDay }
    return PostcardSyncPlan(
        store = merged.values
            .map { it.copy(isRead = it.firstDay in readDays) }
            .filter { it != deviceByDay[it.firstDay] },
        upload = PostcardUpload(
            cards = device.filter { it.firstDay !in backup.cards },
            readDays = readDays - backup.readDays,
        ),
    )
}
