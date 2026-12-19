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

package com.debugyu.kongi.domain.account

import com.debugyu.kongi.core.domain.DataError
import com.debugyu.kongi.core.domain.EmptyOutcome

/**
 * The extension point every data module that keeps the user's own data on the device contributes
 * into a set. The account calls every participant when that data has to leave the device: on
 * signing out, deleting the account, or deleting all data. Device settings, such as the theme,
 * are not the user's data in this sense and stay.
 */
interface UserDataParticipant {

    /**
     * Deletes this domain's data from the device, every table of it, and cancels the work that
     * would act on it, such as alarms. The caller has closed the cloud backup session first; the
     * call waits for this domain's sync to stop, so nothing it receives lands after the deletion.
     */
    suspend fun clearUserData(): EmptyOutcome<DataError.Local>
}
