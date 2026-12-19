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

package com.debugyu.kongi.wear

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import androidx.wear.compose.navigation3.rememberSwipeDismissableSceneStrategy
import com.debugyu.kongi.core.navigation.EntryInstaller
import com.debugyu.kongi.core.navigation.rememberNavigator
import com.debugyu.kongi.feature.weartoday.api.WearTodayRoute

/**
 * The watch app's single [NavDisplay]. It opens on the today screen; swiping a screen to the
 * right closes it, the watch's stand-in for back. Each screen comes from [entryInstallers], with
 * its own saved state and ViewModels.
 */
@Composable
internal fun WearNavigation(entryInstallers: Set<EntryInstaller>) {
    val navigator = rememberNavigator(initialStack = listOf(WearTodayRoute))
    NavDisplay(
        backStack = navigator.backStack,
        onBack = navigator::goBack,
        entryDecorators = listOf(
            // First: the ViewModel decorator below reads the saved state this one provides.
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        sceneStrategies = listOf(rememberSwipeDismissableSceneStrategy()),
        entryProvider = remember(entryInstallers, navigator) {
            entryProvider {
                entryInstallers.forEach { installer ->
                    with(installer) { installEntries(navigator) }
                }
            }
        },
    )
}
