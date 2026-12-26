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

package com.debugyu.kongi.data.watchsync.protocol

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import com.debugyu.kongi.data.watchsync.protocol.dto.CheckActions
import com.debugyu.kongi.data.watchsync.protocol.dto.CheckRequestDto
import com.debugyu.kongi.data.watchsync.protocol.dto.CheckRequestsDto
import com.debugyu.kongi.data.watchsync.protocol.dto.HabitWeekDto
import com.debugyu.kongi.data.watchsync.protocol.dto.HomeAirDto
import com.debugyu.kongi.data.watchsync.protocol.dto.HomeFurnitureDto
import com.debugyu.kongi.data.watchsync.protocol.dto.KongiDto
import com.debugyu.kongi.data.watchsync.protocol.dto.KongiHomeDto
import com.debugyu.kongi.data.watchsync.protocol.dto.RecentDaysDto
import com.debugyu.kongi.data.watchsync.protocol.dto.TodayHabitDto
import com.debugyu.kongi.data.watchsync.protocol.dto.TodaySnapshotDto
import org.junit.jupiter.api.Test

internal class WatchSyncFormatTest {

    private val snapshot = TodaySnapshotDto(
        date = "2026-12-13",
        kongi = KongiDto(name = "콩이", stage = "Baby", mood = "Cheerful"),
        habits = listOf(
            TodayHabitDto(id = 1, name = "물 마시기", icon = "WATER", count = 2, target = 3),
        ),
        handledRequestIds = listOf("a1"),
    )

    private val weekly = TodaySnapshotDto(
        date = "2026-12-13",
        habits = listOf(
            TodayHabitDto(
                id = 2,
                name = "헬스",
                icon = "STRETCH",
                count = 0,
                target = 1,
                week = HabitWeekDto(filledBefore = 1, target = 3, isNeeded = false),
            ),
        ),
    )

    private val requests = CheckRequestsDto(
        requests = listOf(
            CheckRequestDto(
                id = "a1",
                habitId = 1,
                date = "2026-12-13",
                action = CheckActions.CHECK,
            ),
        ),
    )

    @Test
    fun encode_snapshot_writesTheAgreedFieldNames() {
        // Older and newer apps on the other device read these names; changing one breaks them.
        val json = WatchSyncFormat.encode(snapshot).decodeToString()

        assertThat(json).isEqualTo(
            """{"date":"2026-12-13","kongi":{"name":"콩이","stage":"Baby","mood":"Cheerful"},""" +
                """"habits":[{"id":1,"name":"물 마시기","icon":"WATER","count":2,"target":3}],""" +
                """"handledRequestIds":["a1"]}""",
        )
    }

    @Test
    fun encode_habitDoneSomeTimesAWeek_writesItsWeek() {
        val json = WatchSyncFormat.encode(weekly).decodeToString()

        assertThat(json).isEqualTo(
            """{"date":"2026-12-13","habits":[{"id":2,"name":"헬스","icon":"STRETCH",""" +
                """"count":0,"target":1,""" +
                """"week":{"filledBefore":1,"target":3,"isNeeded":false}}]}""",
        )
        assertThat(WatchSyncFormat.decodeSnapshot(json.encodeToByteArray())).isEqualTo(weekly)
    }

    @Test
    fun encode_recentDaysAndHapticsOff_writesTheAgreedFieldNames() {
        val told = TodaySnapshotDto(
            date = "2026-12-13",
            kongi = KongiDto(
                name = "콩이",
                stage = "Baby",
                mood = "Cheerful",
                recentDays = RecentDaysDto(due = 4, filled = 3),
            ),
            hapticsEnabled = false,
        )

        val json = WatchSyncFormat.encode(told).decodeToString()

        assertThat(json).isEqualTo(
            """{"date":"2026-12-13","kongi":{"name":"콩이","stage":"Baby","mood":"Cheerful",""" +
                """"recentDays":{"due":4,"filled":3}},"hapticsEnabled":false}""",
        )
        assertThat(WatchSyncFormat.decodeSnapshot(json.encodeToByteArray())).isEqualTo(told)
    }

    @Test
    fun encode_kongiAtHome_writesTheAgreedFieldNames() {
        val told = TodaySnapshotDto(
            date = "2026-12-13",
            kongi = KongiDto(
                name = "콩이",
                stage = "Baby",
                mood = "Cheerful",
                leavesToNextStage = 12,
                home = KongiHomeDto(
                    view = "SummerSea",
                    wallpaper = "Clouds",
                    floor = "OiledPaper",
                    furniture = listOf(
                        HomeFurnitureDto("Rug", column = 49, row = 31),
                        HomeFurnitureDto("Bed", column = 3, row = 8, flipped = true),
                    ),
                    colors = mapOf("Bed" to "Red"),
                    air = HomeAirDto(
                        effects = listOf("Rain"),
                        strength = "Strong",
                        time = "Night",
                        changesDaily = true,
                    ),
                ),
            ),
        )

        val json = WatchSyncFormat.encode(told).decodeToString()

        assertThat(json).isEqualTo(
            """{"date":"2026-12-13","kongi":{"name":"콩이","stage":"Baby","mood":"Cheerful",""" +
                """"leavesToNextStage":12,"home":{"view":"SummerSea","wallpaper":"Clouds",""" +
                """"floor":"OiledPaper","furniture":[{"item":"Rug","column":49,"row":31},""" +
                """{"item":"Bed","column":3,"row":8,"flipped":true}],"colors":{"Bed":"Red"},""" +
                """"air":{"effects":["Rain"],"strength":"Strong","time":"Night",""" +
                """"changesDaily":true}}}}""",
        )
        assertThat(WatchSyncFormat.decodeSnapshot(json.encodeToByteArray())).isEqualTo(told)
    }

    @Test
    fun decodeSnapshot_fromAnOlderPhone_vibratesAndHasNoRecentDaysOrHome() {
        val json = """{"date":"2026-12-13",""" +
            """"kongi":{"name":"콩이","stage":"Baby","mood":"Cheerful"}}"""

        val decoded = WatchSyncFormat.decodeSnapshot(json.encodeToByteArray())

        assertThat(decoded?.hapticsEnabled).isEqualTo(true)
        assertThat(decoded?.kongi?.recentDays).isNull()
        assertThat(decoded?.kongi?.leavesToNextStage).isNull()
        assertThat(decoded?.kongi?.home).isNull()
    }

    @Test
    fun decodeSnapshot_habitFromAnOlderPhone_hasNoWeek() {
        val json = """{"date":"2026-12-13","habits":[{"id":2,"name":"헬스","icon":"STRETCH",""" +
            """"count":0,"target":1}]}"""

        val decoded = WatchSyncFormat.decodeSnapshot(json.encodeToByteArray())

        assertThat(decoded?.habits?.single()?.week).isNull()
    }

    @Test
    fun encode_requests_writesTheAgreedFieldNames() {
        val json = WatchSyncFormat.encode(requests).decodeToString()

        assertThat(json).isEqualTo(
            """{"requests":[{"id":"a1","habitId":1,"date":"2026-12-13","action":"check"}]}""",
        )
    }

    @Test
    fun encode_requestsWithRefreshRequest_writesItsFieldName() {
        val json = WatchSyncFormat.encode(CheckRequestsDto(refreshRequest = "r1")).decodeToString()

        // An empty list is a default, so it is left out like every other default.
        assertThat(json).isEqualTo("""{"refreshRequest":"r1"}""")
    }

    @Test
    fun decodeSnapshot_whatEncodeWrote_returnsTheSameSnapshot() {
        val decoded = WatchSyncFormat.decodeSnapshot(WatchSyncFormat.encode(snapshot))

        assertThat(decoded).isEqualTo(snapshot)
    }

    @Test
    fun decodeRequests_whatEncodeWrote_returnsTheSameRequests() {
        val decoded = WatchSyncFormat.decodeRequests(WatchSyncFormat.encode(requests))

        assertThat(decoded).isEqualTo(requests)
    }

    @Test
    fun decodeSnapshot_fieldFromNewerApp_isIgnored() {
        val json = """{"date":"2026-12-13","habits":[],"streakDays":4}"""

        val decoded = WatchSyncFormat.decodeSnapshot(json.encodeToByteArray())

        assertThat(decoded).isEqualTo(TodaySnapshotDto(date = "2026-12-13"))
    }

    @Test
    fun decodeSnapshot_bytesThatAreNotJson_returnsNull() {
        assertThat(WatchSyncFormat.decodeSnapshot(byteArrayOf(0x00, 0x7f))).isNull()
    }

    @Test
    fun decodeRequests_requestWithoutId_returnsNull() {
        val json = """{"requests":[{"habitId":1,"date":"2026-12-13","action":"check"}]}"""

        assertThat(WatchSyncFormat.decodeRequests(json.encodeToByteArray())).isNull()
    }
}
