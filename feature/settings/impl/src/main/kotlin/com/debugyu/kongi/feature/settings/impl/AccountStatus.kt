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

import androidx.compose.runtime.Immutable
import java.time.LocalDateTime

/** What the settings say about the account the app backs up to. */
@Immutable
internal sealed interface AccountStatus {

    /**
     * The settings show no account: this build cannot sign in, the cloud backup is turned off
     * remotely, or the account has not been read yet.
     */
    data object Hidden : AccountStatus

    /** Nobody is signed in; the section offers to sign in with Google. */
    data object SignedOut : AccountStatus

    /**
     * Signed in with the account at [email], or one without an address when it is null.
     *
     * @property lastBackup when everything on the device was last backed up, in the device's time
     *   zone, or null if it has not been yet.
     */
    data class SignedIn(val email: String?, val lastBackup: LocalDateTime? = null) : AccountStatus
}
