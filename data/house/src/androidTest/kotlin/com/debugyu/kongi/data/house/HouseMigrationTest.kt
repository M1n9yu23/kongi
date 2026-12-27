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

package com.debugyu.kongi.data.house

import androidx.room.testing.MigrationTestHelper
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
internal class HouseMigrationTest {

    @get:Rule
    val helper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        HouseDatabase::class.java,
    )

    @Test
    fun migrate1To2_keepsTheEffectsAndFollowsTheClock() {
        helper.createDatabase(NAME, 1).use { db ->
            db.execSQL("INSERT INTO ambience VALUES (0, 'Rain,Steam', 'Strong')")
            db.execSQL("INSERT INTO owned_items VALUES ('furniture', 'Sofa', 40)")
        }

        val db = helper.runMigrationsAndValidate(NAME, 2, true)

        db.query("SELECT effects, strength, time, changes_daily FROM ambience").use { cursor ->
            cursor.moveToFirst()
            assertThat(cursor.getString(0)).isEqualTo("Rain,Steam")
            assertThat(cursor.getString(1)).isEqualTo("Strong")
            assertThat(cursor.isNull(2)).isTrue()
            assertThat(cursor.getInt(3)).isEqualTo(0)
        }
        db.query("SELECT leaves_spent FROM owned_items").use { cursor ->
            cursor.moveToFirst()
            assertThat(cursor.getInt(0)).isEqualTo(40)
        }
    }

    @Test
    fun migrate2To3_keepsTheRoomInItsFirstColours() {
        val furniture = """[{"item":"Sofa","column":60,"row":12}]"""
        helper.createDatabase(NAME, 2).use { db ->
            db.execSQL("INSERT INTO cabin VALUES (0, 'SummerSea', '$furniture')")
        }

        val db = helper.runMigrationsAndValidate(NAME, 3, true)

        db.query("SELECT view, furniture, colors FROM cabin").use { cursor ->
            cursor.moveToFirst()
            assertThat(cursor.getString(0)).isEqualTo("SummerSea")
            assertThat(cursor.getString(1)).isEqualTo(furniture)
            assertThat(cursor.getString(2)).isEqualTo("{}")
        }
    }

    @Test
    fun migrate3To4_keepsTheLeavesSpentAndTheFirstWallsAndFloor() {
        val colors = """{"Sofa":"Blue"}"""
        helper.createDatabase(NAME, 3).use { db ->
            db.execSQL("INSERT INTO cabin VALUES (0, 'SummerSea', '[]', '$colors')")
            db.execSQL("INSERT INTO owned_items VALUES ('furniture', 'Sofa', 40)")
        }

        val db = helper.runMigrationsAndValidate(NAME, 4, true)

        db.query("SELECT view, colors, wallpaper, floor FROM cabin").use { cursor ->
            cursor.moveToFirst()
            assertThat(cursor.getString(0)).isEqualTo("SummerSea")
            assertThat(cursor.getString(1)).isEqualTo(colors)
            assertThat(cursor.getString(2)).isEqualTo("LeafStripes")
            assertThat(cursor.getString(3)).isEqualTo("Floorboards")
        }
        db.query("SELECT leaves_spent FROM owned_items").use { cursor ->
            cursor.moveToFirst()
            assertThat(cursor.getInt(0)).isEqualTo(40)
        }
        db.query("SELECT COUNT(*) FROM given_snacks").use { cursor ->
            cursor.moveToFirst()
            assertThat(cursor.getInt(0)).isEqualTo(0)
        }
    }

    @Test
    fun migrate4To5_keepsTheHouseAsChangedAtAnUnknownTime() {
        helper.createDatabase(NAME, 4).use { db ->
            db.execSQL(
                "INSERT INTO cabin VALUES (0, 'SummerSea', '[]', '{}', 'WoodPanels', 'Floorboards')",
            )
            db.execSQL("INSERT INTO yard VALUES (0, 'SummerSea', 'None', 'Snow', '[]')")
            db.execSQL("INSERT INTO ambience VALUES (0, 'Rain', 'Strong', NULL, 1)")
            db.execSQL("INSERT INTO given_snacks VALUES ('id-1', 'IcePop', 3)")
        }

        val db = helper.runMigrationsAndValidate(NAME, 5, true)

        val parts = listOf("cabin" to "wallpaper", "yard" to "ground", "ambience" to "effects")
        val kept = parts.map { (table, column) ->
            db.query("SELECT $column, updated_at FROM $table").use { cursor ->
                cursor.moveToFirst()
                cursor.getString(0) to cursor.getLong(1)
            }
        }
        assertThat(kept).isEqualTo(listOf("WoodPanels" to 0L, "Snow" to 0L, "Rain" to 0L))
        db.query("SELECT leaves_spent FROM given_snacks").use { cursor ->
            cursor.moveToFirst()
            assertThat(cursor.getInt(0)).isEqualTo(3)
        }
    }

    private companion object {
        const val NAME = "house-migration-test.db"
    }
}
