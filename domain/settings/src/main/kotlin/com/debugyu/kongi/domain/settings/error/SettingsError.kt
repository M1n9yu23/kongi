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

package com.debugyu.kongi.domain.settings.error

import com.debugyu.kongi.core.domain.DataError
import com.debugyu.kongi.core.domain.RootError

/** Why a setting could not be changed, as the settings screen needs to know. */
enum class SettingsError : RootError {
    /** The change could not be saved. The setting keeps its previous value. */
    STORAGE,
}

/**
 * Translates a storage failure into the settings error the screen shows.
 *
 * Every case is a save failure here. The settings file is a few bytes, so the screen does not
 * tell a full disk apart from other write failures.
 */
internal fun DataError.Local.toSettingsError(): SettingsError = SettingsError.STORAGE
