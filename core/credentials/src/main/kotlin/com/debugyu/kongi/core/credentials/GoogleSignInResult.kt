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

package com.debugyu.kongi.core.credentials

/** The answer to [GoogleSignInRequester.request]. */
sealed interface GoogleSignInResult {

    /**
     * The user picked an account. [idToken] proves the choice to the sign-in service; it is not
     * kept, and [toString] hides it.
     */
    class Success(val idToken: String) : GoogleSignInResult {
        override fun toString(): String = "Success(idToken=***)"
    }

    /** The user closed the account picker, or the screen went away while it was up. */
    data object Cancelled : GoogleSignInResult

    /** The device has no Google account to pick, and the user did not add one. */
    data object NoAccount : GoogleSignInResult

    /**
     * This build or device cannot sign in with Google: the build has no Firebase configuration,
     * or the device lacks what Credential Manager needs, such as Google Play services.
     */
    data object Unavailable : GoogleSignInResult

    /** The request failed for another reason. Asking again can work. */
    data object Failed : GoogleSignInResult
}
