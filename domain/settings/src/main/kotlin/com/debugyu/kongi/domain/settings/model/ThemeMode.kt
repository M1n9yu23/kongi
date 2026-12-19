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

package com.debugyu.kongi.domain.settings.model

/** Whether the app draws its light or dark theme. */
enum class ThemeMode {
    /** Follows the device's dark theme setting, and changes with it while the app is open. */
    SYSTEM,

    /** Always the light theme. */
    LIGHT,

    /** Always the dark theme. */
    DARK,
}
