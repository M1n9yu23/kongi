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

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.core.navigation.EntryInstaller
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * The single activity of the phone app. It hosts every screen as Compose content, through
 * [AppNavigation].
 *
 * Starts under the splash theme and swaps to the app theme in [installSplashScreen], which must run
 * before `super.onCreate`. The splash stays up until the stored theme has been read and the first
 * screen chosen, so the first frame never flashes the other theme or the wrong screen.
 *
 * Content is drawn edge to edge; each screen pads itself with the insets its scaffold receives.
 * The system bar icons follow the theme the app draws, not the device's dark setting, so they stay
 * visible when the user picks a theme different from the device's.
 */
@AndroidEntryPoint
internal class MainActivity : ComponentActivity() {

    private val viewModel: MainActivityViewModel by viewModels()

    /** The screens of the app, one installer per screen module. */
    @Inject
    lateinit var entryInstallers: Set<@JvmSuppressWildcards EntryInstaller>

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)

        var uiState: MainActivityUiState by mutableStateOf(MainActivityUiState.Loading)
        lifecycleScope.launch {
            lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { uiState = it }
            }
        }
        splashScreen.setKeepOnScreenCondition { uiState is MainActivityUiState.Loading }

        enableEdgeToEdge()
        setContent {
            val darkTheme = uiState.useDarkTheme(isSystemInDarkTheme())
            DisposableEffect(darkTheme) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(
                        lightScrim = Color.TRANSPARENT,
                        darkScrim = Color.TRANSPARENT,
                    ) { darkTheme },
                    navigationBarStyle = SystemBarStyle.auto(
                        lightScrim = Tokens.LIGHT_NAVIGATION_SCRIM,
                        darkScrim = Tokens.DARK_NAVIGATION_SCRIM,
                    ) { darkTheme },
                )
                onDispose {}
            }
            // Nothing is drawn under the splash: the back stack must start on the right screen.
            val ready = uiState as? MainActivityUiState.Ready
            if (ready != null) {
                AppTheme(darkTheme = darkTheme, hapticsEnabled = ready.hapticsEnabled) {
                    AppNavigation(
                        startDestination = ready.startDestination,
                        entryInstallers = entryInstallers,
                        // Test tags double as view ids, so UI Automator in the startup benchmarks
                        // can find the controls it taps in a release build.
                        modifier = Modifier
                            .fillMaxSize()
                            .semantics { testTagsAsResourceId = true },
                    )
                }
            }
        }
    }

    // The scrims enableEdgeToEdge() uses by default, which it keeps private. Android 10 and later
    // draw their own scrim behind three-button navigation, so these only show on Android 8 and 9.
    private object Tokens {
        val LIGHT_NAVIGATION_SCRIM = Color.argb(0xe6, 0xFF, 0xFF, 0xFF)
        val DARK_NAVIGATION_SCRIM = Color.argb(0x80, 0x1b, 0x1b, 0x1b)
    }
}
