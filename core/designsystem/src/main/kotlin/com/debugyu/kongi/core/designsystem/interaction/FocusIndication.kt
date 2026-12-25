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

package com.debugyu.kongi.core.designsystem.interaction

import androidx.compose.foundation.Indication
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.debugyu.kongi.core.designsystem.theme.AppTheme

/**
 * The line that shows where a keyboard's focus is, just outside whatever has it, as the components of
 * the design system draw it. For things that take keys but are no component, such as what can be
 * moved in a picture.
 */
@Composable
@ReadOnlyComposable
fun focusIndication(): Indication = PixelIndication(
    shape = AppTheme.shapes.control,
    focusColor = AppTheme.colorScheme.secondary,
)
