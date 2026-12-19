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

package com.debugyu.kongi.domain.account.model

/** Whether the user is signed in, and whether this build can sign in at all. */
sealed interface AccountState {

    /**
     * This build cannot sign in: it was built without a Firebase configuration, as a clone of the
     * repository is. Everything stays on the device.
     */
    data object Unavailable : AccountState

    /** Nobody is signed in. Everything stays on the device. */
    data object SignedOut : AccountState

    data class SignedIn(val account: Account) : AccountState
}
