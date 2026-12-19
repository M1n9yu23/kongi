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

package com.debugyu.kongi.data.account

import com.debugyu.kongi.core.domain.EmptyOutcome
import com.debugyu.kongi.domain.account.error.AccountError
import com.debugyu.kongi.domain.account.model.GoogleIdToken
import com.debugyu.kongi.domain.account.model.UserId

/** The sign-in service's part in ending the user's data, which [UserDataEraser] puts in order. */
internal interface SignInService {

    /** The signed-in user, or null when nobody is. */
    val currentUser: UserId?

    /**
     * Confirms the signed-in user again with [token]. Fails with [AccountError.WRONG_ACCOUNT]
     * when [token] is for another account.
     */
    suspend fun reauthenticate(token: GoogleIdToken): EmptyOutcome<AccountError>

    /** Deletes the signed-in account from the sign-in service, which signs it out. */
    suspend fun deleteUser(): EmptyOutcome<AccountError>

    /** Ends the session on this device. */
    fun endSession()
}
