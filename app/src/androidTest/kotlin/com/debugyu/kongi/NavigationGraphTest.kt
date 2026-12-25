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

package com.debugyu.kongi

import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import assertk.assertThat
import assertk.assertions.isSuccess
import com.debugyu.kongi.core.navigation.EntryInstaller
import com.debugyu.kongi.core.navigation.Navigator
import com.debugyu.kongi.feature.decorate.api.DecorateRoute
import com.debugyu.kongi.feature.habitdetail.api.HabitDetailRoute
import com.debugyu.kongi.feature.habitedit.api.HabitEditRoute
import com.debugyu.kongi.feature.habitlist.api.HabitListRoute
import com.debugyu.kongi.feature.kongiroom.api.KongiRoomRoute
import com.debugyu.kongi.feature.licenses.api.LicensesRoute
import com.debugyu.kongi.feature.onboarding.api.OnboardingRoute
import com.debugyu.kongi.feature.postcard.api.PostcardRoute
import com.debugyu.kongi.feature.postcardalbum.api.PostcardAlbumRoute
import com.debugyu.kongi.feature.settings.api.SettingsRoute
import com.debugyu.kongi.feature.today.api.TodayRoute
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import javax.inject.Inject

/**
 * Every route of the app has an entry in the installer set the real graph assembles.
 *
 * A screen module missing from the app's dependencies still compiles wherever its route is opened,
 * so this test is where that mistake fails. Add each new route to [ROUTES].
 */
@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class NavigationGraphTest {

    @get:Rule
    val hiltRule = HiltAndroidRule(this)

    @Inject
    lateinit var entryInstallers: Set<@JvmSuppressWildcards EntryInstaller>

    @Before
    fun setUp() {
        hiltRule.inject()
    }

    @Test
    fun entryInstallers_realGraph_showEveryRoute() {
        val navigator = Navigator(NavBackStack(TodayRoute))
        val entryFor = entryProvider<NavKey> {
            entryInstallers.forEach { installer -> with(installer) { installEntries(navigator) } }
        }

        ROUTES.forEach { route ->
            // The entry provider throws for a route no installer registered.
            assertThat(runCatching { entryFor(route) }).isSuccess()
        }
    }

    private companion object {
        val ROUTES: List<NavKey> = listOf(
            OnboardingRoute,
            TodayRoute,
            DecorateRoute(),
            DecorateRoute(startsInYard = true),
            PostcardRoute(),
            PostcardRoute(firstEpochDay = 1),
            PostcardAlbumRoute,
            HabitEditRoute(),
            HabitEditRoute(habitId = 1),
            HabitListRoute,
            HabitDetailRoute(habitId = 1),
            KongiRoomRoute,
            SettingsRoute,
            LicensesRoute,
        )
    }
}
