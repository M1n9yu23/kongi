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

package com.debugyu.kongi.feature.today.impl

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.debugyu.kongi.core.navigation.EntryInstaller
import com.debugyu.kongi.core.navigation.Navigator
import com.debugyu.kongi.domain.house.model.HousePlace
import com.debugyu.kongi.feature.decorate.api.DecorateRoute
import com.debugyu.kongi.feature.habitedit.api.HabitEditRoute
import com.debugyu.kongi.feature.habitlist.api.HabitListRoute
import com.debugyu.kongi.feature.kongiroom.api.KongiRoomRoute
import com.debugyu.kongi.feature.postcard.api.PostcardRoute
import com.debugyu.kongi.feature.postcardalbum.api.PostcardAlbumRoute
import com.debugyu.kongi.feature.settings.api.SettingsRoute
import com.debugyu.kongi.feature.today.api.TodayRoute
import javax.inject.Inject

/**
 * Shows the today screen for [TodayRoute], from which the user opens the form for a new habit,
 * the list of every habit, the screen that arranges the house, the postcards, Kongi's room or the
 * settings.
 */
internal class TodayEntryInstaller @Inject constructor() : EntryInstaller {

    override fun EntryProviderScope<NavKey>.installEntries(navigator: Navigator) {
        entry<TodayRoute> {
            TodayRoot(
                onAddHabit = { navigator.goTo(HabitEditRoute()) },
                onOpenHabitList = { navigator.goTo(HabitListRoute) },
                onDecorate = { place ->
                    navigator.goTo(DecorateRoute(startsInYard = place == HousePlace.Yard))
                },
                onOpenPostcards = { hasUnread ->
                    // New ones are read first, and leaving them shows the album they went into.
                    navigator.goTo(PostcardAlbumRoute)
                    if (hasUnread) navigator.goTo(PostcardRoute())
                },
                onOpenKongiRoom = { navigator.goTo(KongiRoomRoute) },
                onOpenSettings = { navigator.goTo(SettingsRoute) },
            )
        }
    }
}
