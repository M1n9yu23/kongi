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

package com.debugyu.kongi.data.pet

import androidx.room.testing.MigrationTestHelper
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import assertk.assertThat
import assertk.assertions.isEqualTo
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
internal class PetMigrationTest {

    @get:Rule
    val helper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        PetDatabase::class.java,
    )

    @Test
    fun migrate1To2_keepsKongiAsNeverRenamed() {
        helper.createDatabase(NAME, 1).use { db ->
            db.execSQL("INSERT INTO pet VALUES (0, '콩이', '2026-12-10')")
        }

        val db = helper.runMigrationsAndValidate(NAME, 2, true)

        db.query("SELECT name, adopted_on, renamed_at FROM pet").use { cursor ->
            cursor.moveToFirst()
            assertThat(cursor.getString(0)).isEqualTo("콩이")
            assertThat(cursor.getString(1)).isEqualTo("2026-12-10")
            assertThat(cursor.getLong(2)).isEqualTo(0L)
        }
    }

    private companion object {
        const val NAME = "pet-migration-test.db"
    }
}
