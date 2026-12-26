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

package com.debugyu.kongi.feature.weartoday.impl

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.debugyu.kongi.core.domain.DefaultDispatcher
import com.debugyu.kongi.core.navigation.EntryInstaller
import com.debugyu.kongi.core.navigation.Navigator
import com.debugyu.kongi.feature.wearlicenses.api.WearLicensesRoute
import com.debugyu.kongi.feature.wearpet.api.WearPetRoute
import com.debugyu.kongi.feature.weartoday.api.WearTodayRoute
import kotlinx.coroutines.CoroutineDispatcher
import javax.inject.Inject

/**
 * Shows the watch's today screen for [WearTodayRoute]; it opens Kongi's screen and the open source
 * licenses.
 */
internal class WearTodayEntryInstaller @Inject constructor(
    @param:DefaultDispatcher private val drawingDispatcher: CoroutineDispatcher,
) : EntryInstaller {

    override fun EntryProviderScope<NavKey>.installEntries(navigator: Navigator) {
        entry<WearTodayRoute> {
            WearTodayRoot(
                drawingDispatcher = drawingDispatcher,
                onOpenKongi = { navigator.goTo(WearPetRoute) },
                onOpenLicenses = { navigator.goTo(WearLicensesRoute) },
            )
        }
    }
}
