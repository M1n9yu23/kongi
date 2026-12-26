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

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.wear.compose.material3.AppScaffold
import androidx.wear.compose.material3.TimeText
import com.debugyu.kongi.core.designsystemwear.theme.WearAppTheme
import com.debugyu.kongi.core.navigation.EntryInstaller
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * The watch app's only activity. It hosts the single [AppScaffold], which keeps the time text in
 * place while screens change underneath it. The time comes back a moment after a list stops, over
 * whatever is there by then, so the patch behind it is opaque: the usual one lets the text under it
 * show through the digits.
 */
@AndroidEntryPoint
internal class MainActivity : ComponentActivity() {

    @Inject
    lateinit var entryInstallers: Set<@JvmSuppressWildcards EntryInstaller>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            WearAppTheme {
                AppScaffold(
                    timeText = { TimeText(backgroundColor = WearAppTheme.colorScheme.background) },
                ) {
                    WearNavigation(entryInstallers)
                }
            }
        }
    }
}
