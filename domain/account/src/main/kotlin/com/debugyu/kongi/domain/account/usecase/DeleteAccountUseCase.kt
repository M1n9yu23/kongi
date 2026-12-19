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

package com.debugyu.kongi.domain.account.usecase

import com.debugyu.kongi.core.domain.EmptyOutcome
import com.debugyu.kongi.domain.account.error.AccountError
import com.debugyu.kongi.domain.account.model.GoogleIdToken
import com.debugyu.kongi.domain.account.repository.AccountRepository
import javax.inject.Inject

/**
 * Deletes the account with its backup and the data on the device. The user confirms who they are
 * by picking their Google account again, which [token] proves.
 */
class DeleteAccountUseCase @Inject constructor(private val repository: AccountRepository) {

    suspend operator fun invoke(token: GoogleIdToken): EmptyOutcome<AccountError> =
        repository.deleteAccount(token)
}
