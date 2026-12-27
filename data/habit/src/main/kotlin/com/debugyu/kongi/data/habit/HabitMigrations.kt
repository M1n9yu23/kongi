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

package com.debugyu.kongi.data.habit

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Version 2 adds what the cloud backup needs: a random sync id per habit, a change time and a
 * pending mark on habits and days, a deletion mark on habits, and the `sync_state` table.
 *
 * Written by hand because every existing habit needs its own random sync id before the unique
 * index can exist, which an auto-migration cannot fill in. Every existing row starts pending, so
 * the first sync after signing in sends everything made before it.
 */
internal val MIGRATION_1_2: Migration = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE habits ADD COLUMN sync_id TEXT NOT NULL DEFAULT ''")
        db.execSQL("UPDATE habits SET sync_id = lower(hex(randomblob(16)))")
        db.execSQL("ALTER TABLE habits ADD COLUMN updated_at INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE habits ADD COLUMN pending INTEGER NOT NULL DEFAULT 1")
        db.execSQL("ALTER TABLE habits ADD COLUMN deleted INTEGER NOT NULL DEFAULT 0")
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_habits_sync_id ON habits (sync_id)")
        db.execSQL("ALTER TABLE check_ins ADD COLUMN updated_at INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE check_ins ADD COLUMN pending INTEGER NOT NULL DEFAULT 1")
        db.execSQL("UPDATE habits SET updated_at = $NOW_MILLIS")
        db.execSQL("UPDATE check_ins SET updated_at = $NOW_MILLIS")
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS sync_state (user_id TEXT NOT NULL, " +
                "server_cursor INTEGER, last_synced_at INTEGER, PRIMARY KEY(user_id))",
        )
    }
}

/**
 * Version 3 adds when each habit was made, which orders the habit list. Before it, the list was in
 * row id order, which a restore from the backup does not keep.
 *
 * The exact time of an existing habit is unknown, so it becomes the start of the day it was made,
 * in UTC: the same time [habitDocumentOf][com.debugyu.kongi.data.habit.sync.habitDocumentOf]
 * gives a backup document written before version 3. Every device then agrees on it without
 * sending anything. Habits made on the same day keep their row id order.
 */
internal val MIGRATION_2_3: Migration = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE habits ADD COLUMN created_at INTEGER NOT NULL DEFAULT 0")
        db.execSQL(
            "UPDATE habits SET created_at = CAST(strftime('%s', created_on) AS INTEGER) * 1000",
        )
    }
}

/**
 * Version 4 adds the `leaves` table and records a leaf for every day filled so far.
 *
 * Until then the leaves were counted from the filled days, so everyone keeps exactly the number
 * they had. Written by hand because an auto-migration would leave the new table empty.
 */
internal val MIGRATION_3_4: Migration = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS leaves (habit_sync_id TEXT NOT NULL, " +
                "date TEXT NOT NULL, PRIMARY KEY(habit_sync_id, date))",
        )
        db.execSQL(
            "INSERT INTO leaves (habit_sync_id, date) " +
                "SELECT habits.sync_id, check_ins.date FROM check_ins " +
                "JOIN habits ON habits.id = check_ins.habit_id " +
                "WHERE check_ins.count >= check_ins.target",
        )
    }
}

/**
 * Version 5 adds the place of each habit in the lists, which the user can change.
 *
 * Every habit starts at the time it was made, so the lists look the same as before. That is also
 * the place [habitDocumentOf][com.debugyu.kongi.data.habit.sync.habitDocumentOf] gives a backup
 * document without one, so nothing has to be sent.
 */
internal val MIGRATION_4_5: Migration = object : Migration(4, 5) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE habits ADD COLUMN position INTEGER NOT NULL DEFAULT 0")
        db.execSQL("UPDATE habits SET position = created_at")
    }
}

/**
 * Version 6 adds how many days a week a habit asks for, when it names no days. No habit did before,
 * so every row stays null.
 */
internal val MIGRATION_5_6: Migration = object : Migration(5, 6) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE habits ADD COLUMN times_per_week INTEGER")
    }
}

/**
 * Version 7 adds whether each leaf still has to be sent to the backup, which until then kept only
 * the days. Every leaf starts pending, so the next sync sends those of undone days and deleted
 * habits too.
 */
internal val MIGRATION_6_7: Migration = object : Migration(6, 7) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE leaves ADD COLUMN pending INTEGER NOT NULL DEFAULT 1")
    }
}

/** The migration's own time in epoch milliseconds, as SQLite computes it. */
private const val NOW_MILLIS = "CAST(strftime('%s', 'now') AS INTEGER) * 1000"
