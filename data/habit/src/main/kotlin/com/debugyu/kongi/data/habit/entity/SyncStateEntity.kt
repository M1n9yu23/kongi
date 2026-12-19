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

package com.debugyu.kongi.data.habit.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.Instant

/**
 * How far this device's habits have synced with one user's cloud backup.
 *
 * @property serverCursor the newest server write time among the backup's documents merged so far.
 *   The next sync asks only for documents written after it, so a start reads the changes since the
 *   last one rather than the whole history.
 * @property lastSyncedAt when the device last matched the backup with nothing left to send.
 */
@Entity(tableName = "sync_state")
internal data class SyncStateEntity(
    @PrimaryKey @ColumnInfo(name = "user_id") val userId: String,
    @ColumnInfo(name = "server_cursor") val serverCursor: Instant?,
    @ColumnInfo(name = "last_synced_at") val lastSyncedAt: Instant?,
)
