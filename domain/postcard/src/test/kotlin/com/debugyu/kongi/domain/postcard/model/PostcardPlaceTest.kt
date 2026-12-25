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

package com.debugyu.kongi.domain.postcard.model

import assertk.assertThat
import assertk.assertions.containsExactlyInAnyOrder
import assertk.assertions.isEqualTo
import com.debugyu.kongi.domain.house.model.YardBackdrop
import org.junit.jupiter.api.Test
import java.time.LocalDate

internal class PostcardPlaceTest {

    @Test
    fun backdrops_everyOneThatCostsLeaves_comesFromOnePlace() {
        assertThat(PostcardPlace.entries.mapNotNull { it.backdrop })
            .containsExactlyInAnyOrder(*YardBackdrop.entries.filter { it.price > 0 }.toTypedArray())
    }

    /** Otherwise a user who fills every week would get the same picture for three months. */
    @Test
    fun places_everySeasonAndDistance_haveOneToGoTo() {
        for (season in Season.entries) {
            for (distance in TravelDistance.entries) {
                val open = PostcardPlace.entries.count {
                    it.distance == distance && (it.season == null || it.season == season)
                }
                assertThat(open >= 1, "$season $distance").isEqualTo(true)
            }
        }
    }

    @Test
    fun season_firstAndLastDays_changeWithTheMonth() {
        val seasons = listOf("02-28", "03-01", "05-31", "06-01", "08-31", "09-01", "11-30", "12-01")
            .map { Season.of(LocalDate.parse("2026-$it")) }

        assertThat(seasons).isEqualTo(
            listOf(
                Season.Winter,
                Season.Spring,
                Season.Spring,
                Season.Summer,
                Season.Summer,
                Season.Autumn,
                Season.Autumn,
                Season.Winter,
            ),
        )
    }
}
