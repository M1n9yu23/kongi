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
import java.time.LocalDate

/**
 * The postcards in the backup.
 *
 * @property cards the postcard of each week by its first day. The rows hold names as text, so a place
 *   only a newer version of the app knows passes through this one unharmed. A row is null when a
 *   newer version wrote it in a way this one cannot read: the week is still known to have one. Whether
 *   it was read is in [readDays] alone.
 * @property readDays the first days of the postcards the user has read on any device.
 * @property fromServer whether the server confirmed this; false when it comes from the device's
 *   cache, as it does offline.
 * @property hasPendingWrites whether it includes a write of this device the server has not
 *   confirmed yet.
 */
internal data class PostcardBackupSnapshot(
    val cards: Map<LocalDate, PostcardEntity?> = emptyMap(),
    val readDays: Set<LocalDate> = emptySet(),
    val fromServer: Boolean,
    val hasPendingWrites: Boolean,
)

/** What the backup lacks: whole postcards, and the first days of those read since. */
internal data class PostcardUpload(
    val cards: List<PostcardEntity> = emptyList(),
    val readDays: Set<LocalDate> = emptySet(),
) {
    val isEmpty: Boolean get() = cards.isEmpty() && readDays.isEmpty()
}
