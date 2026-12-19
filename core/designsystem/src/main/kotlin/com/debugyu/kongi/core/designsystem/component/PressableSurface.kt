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

package com.debugyu.kongi.core.designsystem.component

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.debugyu.kongi.core.designsystem.interaction.InteractionRole
import com.debugyu.kongi.core.designsystem.interaction.PixelIndication
import com.debugyu.kongi.core.designsystem.interaction.rememberHapticClick
import com.debugyu.kongi.core.designsystem.theme.AppTheme

/**
 * A pressable area with no look of its own, for things that are not buttons but open or select
 * something, such as a habit row. It draws nothing at rest, so [content] brings the look, usually
 * a [PixelPanel].
 *
 * While pressed, a line one UI pixel thick is drawn just inside the panel shape's border, so a
 * panel's border looks twice as thick; while focused, a line is drawn just outside it. Plays no
 * haptic on the tap. [onLongClick], when set, is a separate action with the system's long press
 * haptic. [clickLabel] and [longClickLabel] name what the tap and the long press do for screen
 * readers, such as "Open habit". When [enabled] is false it ignores taps and is marked disabled,
 * and [content] decides how that looks.
 */
@Composable
fun PressableSurface(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    clickLabel: String? = null,
    longClickLabel: String? = null,
    content: @Composable () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val click = rememberHapticClick(InteractionRole.PressableSurface, onClick)
    val scheme = AppTheme.colorScheme
    Box(
        modifier = modifier.combinedClickable(
            interactionSource = interactionSource,
            indication = PixelIndication(
                shape = AppTheme.shapes.panel,
                focusColor = scheme.secondary,
                pressColor = scheme.outline,
            ),
            enabled = enabled,
            onClickLabel = clickLabel,
            role = Role.Button,
            onLongClickLabel = longClickLabel,
            onLongClick = onLongClick,
            onClick = click,
        ),
        propagateMinConstraints = true,
    ) {
        content()
    }
}

@Composable
private fun PressableSurfacePreview(darkTheme: Boolean) {
    AppTheme(darkTheme = darkTheme) {
        Surface {
            Column(modifier = Modifier.padding(16.dp)) {
                PressableSurface(onClick = {}, modifier = Modifier.fillMaxWidth()) {
                    PixelPanel {
                        Text(text = "아침 물 한 잔", style = AppTheme.typography.bodyLarge)
                    }
                }
            }
        }
    }
}

@Preview(name = "Light")
@Composable
private fun PressableSurfaceLightPreview() = PressableSurfacePreview(darkTheme = false)

@Preview(name = "Dark")
@Composable
private fun PressableSurfaceDarkPreview() = PressableSurfacePreview(darkTheme = true)
