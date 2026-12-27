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

import androidx.room.testing.MigrationTestHelper
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEqualTo
import assertk.assertions.isGreaterThan
import assertk.assertions.matches
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.time.Instant

@RunWith(AndroidJUnit4::class)
internal class HabitMigrationTest {

    @get:Rule
    val helper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        HabitDatabase::class.java,
    )

    @Test
    fun migrate1To2_keepsEveryRowAndMarksItPendingWithItsOwnSyncId() {
        helper.createDatabase(NAME, 1).use { db ->
            db.execSQL(
                "INSERT INTO habits (id, name, icon, schedule_days, daily_target, " +
                    "reminder_time, archived, created_on) VALUES " +
                    "(1, 'Read', 'BOOK', NULL, 1, '21:00', 0, '2026-12-01'), " +
                    "(2, 'Walk', 'WALK', 5, 2, NULL, 1, '2026-12-02')",
            )
            db.execSQL("INSERT INTO check_ins VALUES (1, '2026-12-10', 1, 1)")
        }

        val db = helper.runMigrationsAndValidate(NAME, 2, true, MIGRATION_1_2)

        db.query("SELECT name, sync_id, pending, deleted, updated_at FROM habits ORDER BY id")
            .use { cursor ->
                val syncIds = mutableListOf<String>()
                val names = mutableListOf<String>()
                while (cursor.moveToNext()) {
                    names += cursor.getString(0)
                    syncIds += cursor.getString(1)
                    assertThat(cursor.getInt(2)).isEqualTo(1)
                    assertThat(cursor.getInt(3)).isEqualTo(0)
                    assertThat(cursor.getLong(4)).isGreaterThan(0L)
                }
                assertThat(names).containsExactly("Read", "Walk")
                syncIds.forEach { assertThat(it).matches(Regex("[0-9a-f]{32}")) }
                assertThat(syncIds.distinct().size).isEqualTo(2)
            }
        db.query("SELECT count, pending FROM check_ins").use { cursor ->
            cursor.moveToFirst()
            assertThat(cursor.getInt(0)).isEqualTo(1)
            assertThat(cursor.getInt(1)).isEqualTo(1)
        }
    }

    @Test
    fun migrate2To3_makesEachHabitAtTheStartOfItsCreationDayInUtcAndLeavesItSent() {
        helper.createDatabase(NAME, 2).use { db ->
            db.execSQL(
                "INSERT INTO habits (id, name, icon, schedule_days, daily_target, reminder_time, " +
                    "archived, created_on, sync_id, updated_at, pending, deleted) VALUES " +
                    "(1, 'Read', 'BOOK', NULL, 1, NULL, 0, '2026-12-02', " +
                    "'0123456789abcdef0123456789abcdef', 1765000000000, 0, 0), " +
                    "(2, 'Walk', 'WALK', NULL, 1, NULL, 0, '2026-12-01', " +
                    "'fedcba9876543210fedcba9876543210', 1765000000000, 0, 0)",
            )
        }

        val db = helper.runMigrationsAndValidate(NAME, 3, true, MIGRATION_2_3)

        db.query("SELECT name, created_at, pending, updated_at FROM habits ORDER BY created_at")
            .use { cursor ->
                val rows = buildList {
                    while (cursor.moveToNext()) {
                        add(cursor.getString(0) to cursor.getLong(1))
                        assertThat(cursor.getInt(2)).isEqualTo(0)
                        assertThat(cursor.getLong(3)).isEqualTo(1765000000000)
                    }
                }
                assertThat(rows).containsExactly(
                    "Walk" to Instant.parse("2026-12-01T00:00:00Z").toEpochMilli(),
                    "Read" to Instant.parse("2026-12-02T00:00:00Z").toEpochMilli(),
                )
            }
    }

    @Test
    fun migrate3To4_givesEachDayFilledSoFarItsLeaf() {
        helper.createDatabase(NAME, 3).use { db ->
            db.execSQL(
                "INSERT INTO habits (id, name, icon, schedule_days, daily_target, reminder_time, " +
                    "archived, created_on, created_at, sync_id, updated_at, pending, deleted) " +
                    "VALUES " +
                    "(1, 'Read', 'BOOK', NULL, 1, NULL, 0, '2026-12-01', 0, 'read', 0, 0, 0), " +
                    "(2, 'Walk', 'WALK', NULL, 2, NULL, 1, '2026-12-01', 0, 'walk', 0, 0, 0), " +
                    "(3, '', 'WALK', NULL, 2, NULL, 0, '2026-12-01', 0, 'gone', 0, 1, 1)",
            )
            // Filled, undone, half done, filled in an archived habit, and filled when the target
            // was lower.
            db.execSQL(
                "INSERT INTO check_ins (habit_id, date, count, target, updated_at, pending) " +
                    "VALUES (1, '2026-12-02', 1, 1, 0, 0), (1, '2026-12-03', 0, 1, 0, 1), " +
                    "(2, '2026-12-02', 1, 2, 0, 0), (2, '2026-12-03', 2, 2, 0, 0), " +
                    "(2, '2026-12-04', 1, 1, 0, 0)",
            )
        }

        val db = helper.runMigrationsAndValidate(NAME, 4, true, MIGRATION_3_4)

        val leaves = db.query("SELECT habit_sync_id, date FROM leaves ORDER BY 1, 2").use {
            buildList { while (it.moveToNext()) add(it.getString(0) to it.getString(1)) }
        }
        assertThat(leaves).containsExactly(
            "read" to "2026-12-02",
            "walk" to "2026-12-03",
            "walk" to "2026-12-04",
        )
    }

    @Test
    fun migrate4To5_keepsTheOrderTheHabitsWereMadeInAndLeavesThemSent() {
        helper.createDatabase(NAME, 4).use { db ->
            db.execSQL(
                "INSERT INTO habits (id, name, icon, schedule_days, daily_target, reminder_time, " +
                    "archived, created_on, created_at, sync_id, updated_at, pending, deleted) " +
                    "VALUES " +
                    "(1, 'Read', 'BOOK', NULL, 1, NULL, 0, '2026-12-02', 2000, 'read', 7, 0, 0), " +
                    "(2, 'Walk', 'WALK', NULL, 1, NULL, 1, '2026-12-01', 1000, 'walk', 7, 0, 0)",
            )
        }

        val db = helper.runMigrationsAndValidate(NAME, 5, true, MIGRATION_4_5)

        val rows = db.query("SELECT name, position, pending, updated_at FROM habits ORDER BY 2")
            .use { cursor ->
                buildList {
                    while (cursor.moveToNext()) {
                        add(List(cursor.columnCount) { cursor.getString(it) })
                    }
                }
            }
        assertThat(rows).containsExactly(
            listOf("Walk", "1000", "0", "7"),
            listOf("Read", "2000", "0", "7"),
        )
    }

    @Test
    fun migrate5To6_keepsEveryScheduleAsItWas() {
        helper.createDatabase(NAME, 5).use { db ->
            db.execSQL(
                "INSERT INTO habits (id, name, icon, schedule_days, daily_target, reminder_time, " +
                    "archived, created_on, created_at, position, sync_id, updated_at, pending, " +
                    "deleted) VALUES " +
                    "(1, 'Read', 'BOOK', NULL, 1, NULL, 0, '2026-12-02', 2, 2, 'read', 7, 0, 0), " +
                    "(2, 'Walk', 'WALK', 5, 1, NULL, 0, '2026-12-01', 1, 1, 'walk', 7, 0, 0)",
            )
        }

        val db = helper.runMigrationsAndValidate(NAME, 6, true, MIGRATION_5_6)

        val rows = db.query("SELECT schedule_days, times_per_week, pending FROM habits ORDER BY id")
            .use { cursor ->
                buildList {
                    while (cursor.moveToNext()) {
                        add(List(cursor.columnCount) { cursor.getString(it) })
                    }
                }
            }
        assertThat(rows).containsExactly(listOf(null, null, "0"), listOf("5", null, "0"))
    }

    @Test
    fun migrate6To7_marksEveryLeafForSending() {
        helper.createDatabase(NAME, 6).use { db ->
            db.execSQL(
                "INSERT INTO leaves (habit_sync_id, date) VALUES " +
                    "('read', '2026-12-02'), ('gone', '2026-12-01')",
            )
        }

        val db = helper.runMigrationsAndValidate(NAME, 7, true, MIGRATION_6_7)

        val leaves = db.query("SELECT habit_sync_id, date, pending FROM leaves ORDER BY 1").use {
            buildList { while (it.moveToNext()) add(List(it.columnCount) { i -> it.getString(i) }) }
        }
        assertThat(leaves).containsExactly(
            listOf("gone", "2026-12-01", "1"),
            listOf("read", "2026-12-02", "1"),
        )
    }

    private companion object {
        const val NAME = "migration-test.db"
    }
}
