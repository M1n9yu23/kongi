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

package com.debugyu.kongi.core.database

import androidx.room.RoomDatabase
import androidx.room.immediateTransaction
import androidx.room.useWriterConnection

/**
 * Runs [block] in an `IMMEDIATE` transaction, which takes the write lock before the first read,
 * so a read that decides a write cannot go stale in between.
 *
 * Not [androidx.room.withTransaction]: when SQLite rolls a transaction back by itself, as it does
 * on a full disk, that API's own rollback fails and its "no transaction is active" exception
 * replaces the [android.database.sqlite.SQLiteFullException]. This one rethrows the original, so
 * [storageCall] can still report [com.debugyu.kongi.core.domain.DataError.Local.DISK_FULL].
 */
suspend fun <T> RoomDatabase.writeTransaction(block: suspend () -> T): T =
    useWriterConnection { connection -> connection.immediateTransaction { block() } }
