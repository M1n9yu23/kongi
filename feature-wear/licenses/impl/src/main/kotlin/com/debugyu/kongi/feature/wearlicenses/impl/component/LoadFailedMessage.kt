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

package com.debugyu.kongi.feature.wearlicenses.impl.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.Text
import com.debugyu.kongi.core.designsystemwear.theme.WearAppTheme
import com.debugyu.kongi.feature.wearlicenses.impl.R

private object LoadFailedMessageTokens {
    /** Keeps the message's longest lines clear of the round edge, as on the today screen. */
    val HorizontalPadding = 24.dp
}

/**
 * Says the notices bundled with the app could not be read, and what fixes it, in the middle of
 * the screen. Swiping the screen away goes back.
 */
@Composable
internal fun LoadFailedMessage(modifier: Modifier = Modifier) {
    ScreenScaffold(modifier = modifier) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = LoadFailedMessageTokens.HorizontalPadding),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = stringResource(R.string.wear_licenses_load_failed),
                style = WearAppTheme.typography.bodyLarge,
                color = WearAppTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
        }
    }
}
