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

package com.debugyu.kongi.core.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey

/**
 * A screen's share of the app's navigation: the entries for the routes it owns.
 *
 * Each `feature:<screen>:impl` binds one into a set the app declares, and the app installs every
 * one of them when it builds the entry provider of its single `NavDisplay`. The set is assembled at
 * run time, so a screen whose module is missing from the app still compiles wherever another screen
 * opens its route, and crashes when the route is shown.
 */
interface EntryInstaller {

    /** Registers an entry for each route this screen owns; [navigator] moves away from them. */
    fun EntryProviderScope<NavKey>.installEntries(navigator: Navigator)
}
