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

package com.debugyu.kongi.feature.settings.impl

/** What the settings are doing with the account or the user's data, one at a time. */
internal enum class AccountTask {
    SIGNING_IN,
    SIGNING_OUT,

    /** From the confirmation through the Google account picker to the end of the deletion. */
    DELETING_ACCOUNT,
    DELETING_ALL_DATA,
}

/** The question the settings ask before a step that removes the user's data. */
internal enum class SettingsConfirmation {
    SIGN_OUT,
    DELETE_ACCOUNT,
    DELETE_ALL_DATA,
}
