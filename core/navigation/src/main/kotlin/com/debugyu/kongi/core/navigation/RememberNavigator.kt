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

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack

/**
 * Returns a [Navigator] whose back stack survives configuration changes and process death.
 *
 * [initialStack] is used only on a fresh start; a restored stack wins. Every route on the stack must
 * be `@Serializable` with an explicit `@SerialName`, because the stack is saved by serializing each
 * key, and a route that moves to another package must still restore.
 */
@Composable
fun rememberNavigator(initialStack: List<NavKey>): Navigator {
    val backStack = rememberNavBackStack(*initialStack.toTypedArray())
    return remember(backStack) { Navigator(backStack) }
}
