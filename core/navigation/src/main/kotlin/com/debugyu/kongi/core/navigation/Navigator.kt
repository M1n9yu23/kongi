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

import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey

/**
 * An app's back stack, on the phone or the watch, and the only way screens move through it.
 *
 * [backStack] is snapshot state: `NavDisplay` recomposes on every change, so navigating is editing
 * this list. The stack never becomes empty, because `NavDisplay` cannot show an empty one. Leaving
 * the app from its first screen is left to the system, which animates it with predictive back.
 */
class Navigator(val backStack: NavBackStack<NavKey>) {

    /** Opens [key] on top of the stack, unless it is already the screen on top. */
    fun goTo(key: NavKey) {
        if (backStack.lastOrNull() != key) backStack.add(key)
    }

    /** Closes the screen on top. Does nothing on the first screen. */
    fun goBack() {
        if (backStack.size > 1) backStack.removeAt(backStack.lastIndex)
    }

    /**
     * Closes the screen on top, then every screen right below it that [alsoClose] accepts, for a
     * screen whose subject is gone, such as a habit's detail screen once the habit is deleted from
     * the form opened on top of it. The stack changes before the next frame, so only the screen
     * left on top animates in. Never closes the first screen.
     */
    fun goBack(alsoClose: (NavKey) -> Boolean) {
        goBack()
        while (backStack.size > 1 && alsoClose(backStack.last())) {
            backStack.removeAt(backStack.lastIndex)
        }
    }

    /**
     * Makes [key] the only screen, for a flow whose earlier screens must not come back, such as
     * onboarding once Kongi is adopted.
     */
    fun replaceAll(key: NavKey) {
        backStack.clear()
        backStack.add(key)
    }
}
