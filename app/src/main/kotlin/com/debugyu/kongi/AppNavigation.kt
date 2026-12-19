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

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.IntOffset
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.scene.Scene
import androidx.navigation3.ui.NavDisplay
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.core.designsystem.theme.Motion
import com.debugyu.kongi.core.navigation.EntryInstaller
import com.debugyu.kongi.core.navigation.rememberNavigator
import com.debugyu.kongi.feature.onboarding.api.OnboardingRoute
import com.debugyu.kongi.feature.today.api.TodayRoute

/**
 * The phone app's single [NavDisplay], showing the screen on top of the back stack.
 *
 * A fresh start opens [startDestination]; after a process death the saved back stack comes back
 * instead. Each screen comes from [entryInstallers], the set the screen modules contribute. Every entry gets
 * its own saved state and its own ViewModels, which are cleared when the entry leaves the stack.
 * A new screen slides in from the end in steps, and going back, by button or by the predictive back
 * gesture, slides it out again. Back on the first screen is left to the system, which closes the app.
 */
@Composable
internal fun AppNavigation(
    startDestination: StartDestination,
    entryInstallers: Set<EntryInstaller>,
    modifier: Modifier = Modifier,
) {
    val startRoute = when (startDestination) {
        StartDestination.ONBOARDING -> OnboardingRoute
        StartDestination.TODAY -> TodayRoute
    }
    val navigator = rememberNavigator(initialStack = listOf(startRoute))
    val motion = AppTheme.motion

    NavDisplay(
        backStack = navigator.backStack,
        modifier = modifier,
        onBack = navigator::goBack,
        entryDecorators = listOf(
            // First: the ViewModel decorator below reads the saved state this one provides.
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        transitionSpec = { forwardTransition(motion) },
        popTransitionSpec = { backTransition(motion) },
        predictivePopTransitionSpec = { backTransition(motion) },
        entryProvider = remember(entryInstallers, navigator) {
            entryProvider {
                entryInstallers.forEach { installer ->
                    with(installer) { installEntries(navigator) }
                }
            }
        },
    )
}

/** The new screen covers the old one, which moves a little towards the start. */
private fun AnimatedContentTransitionScope<Scene<NavKey>>.forwardTransition(
    motion: Motion,
): ContentTransform {
    val spec = tween<IntOffset>(durationMillis = motion.transition, easing = motion.steppedEasing)
    return slideIntoContainer(SlideDirection.Start, spec) togetherWith
        slideOutOfContainer(SlideDirection.Start, spec) { fullWidth ->
            fullWidth /
                Tokens.BEHIND_SHIFT_DIVISOR
        }
}

/** The top screen leaves towards the end, uncovering the one below, which is drawn underneath. */
private fun AnimatedContentTransitionScope<Scene<NavKey>>.backTransition(
    motion: Motion,
): ContentTransform {
    val spec = tween<IntOffset>(durationMillis = motion.transition, easing = motion.steppedEasing)
    return ContentTransform(
        targetContentEnter = slideIntoContainer(SlideDirection.End, spec) { fullWidth ->
            fullWidth / Tokens.BEHIND_SHIFT_DIVISOR
        },
        initialContentExit = slideOutOfContainer(SlideDirection.End, spec),
        targetContentZIndex = Tokens.BELOW,
    )
}

private object Tokens {
    /** The screen underneath moves a quarter of the width, one step of the stepped easing. */
    const val BEHIND_SHIFT_DIVISOR = 4

    const val BELOW = -1f
}
