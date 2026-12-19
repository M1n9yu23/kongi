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
import assertk.assertThat
import assertk.assertions.containsExactly
import org.junit.jupiter.api.Test

class NavigatorTest {

    private data object First : NavKey

    private data object Second : NavKey

    private data class Detail(val id: Long) : NavKey

    private fun navigator(vararg keys: NavKey) = Navigator(NavBackStack(*keys))

    @Test
    fun goTo_differentScreen_addsOnTop() {
        val navigator = navigator(First)

        navigator.goTo(Second)

        assertThat(navigator.backStack).containsExactly(First, Second)
    }

    @Test
    fun goTo_sameScreenOnTop_keepsOneCopy() {
        val navigator = navigator(First, Second)

        navigator.goTo(Second)

        assertThat(navigator.backStack).containsExactly(First, Second)
    }

    @Test
    fun goTo_sameRouteWithOtherArgument_addsOnTop() {
        val navigator = navigator(First, Detail(1))

        navigator.goTo(Detail(2))

        assertThat(navigator.backStack).containsExactly(First, Detail(1), Detail(2))
    }

    @Test
    fun goTo_screenFurtherDown_addsAnotherCopy() {
        val navigator = navigator(First, Second)

        navigator.goTo(First)

        assertThat(navigator.backStack).containsExactly(First, Second, First)
    }

    @Test
    fun goBack_twoScreens_removesTop() {
        val navigator = navigator(First, Second)

        navigator.goBack()

        assertThat(navigator.backStack).containsExactly(First)
    }

    @Test
    fun goBack_firstScreen_keepsIt() {
        val navigator = navigator(First)

        navigator.goBack()

        assertThat(navigator.backStack).containsExactly(First)
    }

    @Test
    fun goBackClosing_matchingScreensBelow_closesThemToo() {
        val navigator = navigator(First, Detail(1), Detail(2), Second)

        navigator.goBack { it is Detail }

        assertThat(navigator.backStack).containsExactly(First)
    }

    @Test
    fun goBackClosing_screenBelowDoesNotMatch_closesOnlyTop() {
        val navigator = navigator(First, Detail(1), Second)

        navigator.goBack { it == Detail(2) }

        assertThat(navigator.backStack).containsExactly(First, Detail(1))
    }

    @Test
    fun goBackClosing_everythingMatches_keepsFirstScreen() {
        val navigator = navigator(Detail(1), Detail(2), Second)

        navigator.goBack { true }

        assertThat(navigator.backStack).containsExactly(Detail(1))
    }

    @Test
    fun replaceAll_severalScreens_leavesOnlyNewOne() {
        val navigator = navigator(First, Second, Detail(1))

        navigator.replaceAll(Detail(2))

        assertThat(navigator.backStack).containsExactly(Detail(2))
    }

    @Test
    fun replaceAll_sameScreenAlone_keepsOneCopy() {
        val navigator = navigator(First)

        navigator.replaceAll(First)

        assertThat(navigator.backStack).containsExactly(First)
    }
}
