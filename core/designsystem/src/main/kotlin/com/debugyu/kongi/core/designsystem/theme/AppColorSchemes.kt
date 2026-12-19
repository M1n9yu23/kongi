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

package com.debugyu.kongi.core.designsystem.theme

import androidx.compose.material3.ColorScheme

/**
 * The theme's two colour schemes, for surfaces drawn outside [AppTheme], such as a home screen
 * widget: the launcher shows it as remote views and picks light or dark by itself, so it needs
 * both at once. Read the colours by role, as inside the theme.
 */
object AppColorSchemes {
    val light: ColorScheme = LightColors
    val dark: ColorScheme = DarkColors
}
