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

package com.debugyu.kongi.feature.habitlist.impl

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.debugyu.kongi.core.navigation.EntryInstaller
import com.debugyu.kongi.core.navigation.Navigator
import com.debugyu.kongi.feature.habitdetail.api.HabitDetailRoute
import com.debugyu.kongi.feature.habitedit.api.HabitEditRoute
import com.debugyu.kongi.feature.habitlist.api.HabitListRoute
import javax.inject.Inject

/** Shows every habit for [HabitListRoute]; a habit opens its detail screen. */
internal class HabitListEntryInstaller @Inject constructor() : EntryInstaller {

    override fun EntryProviderScope<NavKey>.installEntries(navigator: Navigator) {
        entry<HabitListRoute> {
            HabitListRoot(
                onHabitClick = { habitId -> navigator.goTo(HabitDetailRoute(habitId)) },
                onAddHabit = { navigator.goTo(HabitEditRoute()) },
                onBack = navigator::goBack,
            )
        }
    }
}
