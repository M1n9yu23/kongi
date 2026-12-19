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

package com.debugyu.kongi.domain.account.error

import com.debugyu.kongi.core.domain.RootError

/**
 * Why signing in, signing out, deleting the account or deleting all data failed, as the screen
 * that offers them needs to know.
 */
enum class AccountError : RootError {

    /**
     * The device could not reach the sign-in service or the backup. Trying again once online can
     * work.
     */
    NO_INTERNET,

    /**
     * The Google account picked to confirm the deletion of the account is not the signed-in one.
     */
    WRONG_ACCOUNT,

    /** The data on the device could not be deleted. */
    STORAGE,

    /** The sign-in service refused or failed for a reason the app cannot act on. */
    UNKNOWN,
}
