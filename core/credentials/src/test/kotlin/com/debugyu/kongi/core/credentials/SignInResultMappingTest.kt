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

import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.GetCredentialInterruptedException
import androidx.credentials.exceptions.GetCredentialProviderConfigurationException
import androidx.credentials.exceptions.GetCredentialUnknownException
import androidx.credentials.exceptions.GetCredentialUnsupportedException
import androidx.credentials.exceptions.NoCredentialException
import assertk.assertThat
import assertk.assertions.isEqualTo
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.MethodSource

internal class SignInResultMappingTest {

    @ParameterizedTest
    @MethodSource("failures")
    fun failure_mapsToWhatItMeansForSigningIn(case: Case) {
        assertThat(case.exception.toSignInResult()).isEqualTo(case.expected)
    }

    internal data class Case(
        val exception: GetCredentialException,
        val expected: GoogleSignInResult,
    ) {
        override fun toString(): String = exception.javaClass.simpleName
    }

    private companion object {
        @JvmStatic
        fun failures() = listOf(
            Case(GetCredentialCancellationException(), GoogleSignInResult.Cancelled),
            Case(NoCredentialException(), GoogleSignInResult.NoAccount),
            Case(GetCredentialProviderConfigurationException(), GoogleSignInResult.Unavailable),
            Case(GetCredentialUnsupportedException(), GoogleSignInResult.Unavailable),
            Case(GetCredentialInterruptedException(), GoogleSignInResult.Failed),
            Case(GetCredentialUnknownException(), GoogleSignInResult.Failed),
        )
    }
}
