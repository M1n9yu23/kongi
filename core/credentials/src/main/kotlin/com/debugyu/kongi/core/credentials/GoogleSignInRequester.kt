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

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.credentials.Credential
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.GetCredentialProviderConfigurationException
import androidx.credentials.exceptions.GetCredentialUnsupportedException
import androidx.credentials.exceptions.NoCredentialException
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import kotlinx.coroutines.flow.filterNotNull
import timber.log.Timber

/**
 * Shows the system's Google account picker over a screen. Get one with
 * [rememberGoogleSignInRequester] in a screen's Root; the account the user picks arrives in the
 * callback given there.
 *
 * The request outlives the activity being recreated, for example when the screen rotates while
 * the picker is up, so the answer still arrives. The platform holds on to the activity the picker
 * was shown from until the request ends.
 */
class GoogleSignInRequester internal constructor(
    private val activity: Activity,
    private val requests: GoogleSignInRequests,
    private val webClientId: String?,
) {

    /** Shows the picker, unless one this screen asked for is still up. */
    fun launch() {
        requests.start { request(activity, webClientId) }
    }
}

/**
 * Returns a [GoogleSignInRequester] whose answers go to [onResult]. Call it in a screen's Root,
 * never in a Screen: it needs the activity, which previews do not have.
 */
@Suppress("ktlint:compose:vm-injection-check")
@Composable
fun rememberGoogleSignInRequester(onResult: (GoogleSignInResult) -> Unit): GoogleSignInRequester {
    val activity = LocalActivity.current ?: error("rememberGoogleSignInRequester needs an activity")
    // How the request outlives the activity, not a dependency a caller could swap.
    val requests = viewModel<GoogleSignInRequests>()
    val currentOnResult by rememberUpdatedState(onResult)
    LaunchedEffect(requests) {
        requests.result.filterNotNull().collect { result ->
            requests.consume()
            currentOnResult(result)
        }
    }
    return remember(activity, requests) {
        GoogleSignInRequester(activity, requests, activity.googleWebClientId())
    }
}

/** Shows the picker from [activity] and suspends until the user picks an account or leaves it. */
private suspend fun request(activity: Activity, webClientId: String?): GoogleSignInResult {
    val serverClientId = webClientId ?: return GoogleSignInResult.Unavailable
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(GetSignInWithGoogleOption.Builder(serverClientId).build())
        .build()
    return try {
        CredentialManager.create(activity).getCredential(activity, request).credential.toResult()
    } catch (e: GetCredentialException) {
        e.toSignInResult()
    }
}

private fun Credential.toResult(): GoogleSignInResult {
    if (this !is CustomCredential ||
        type != GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
    ) {
        Timber.w("Google 계정 대신 다른 종류의 자격 증명이 왔어요")
        return GoogleSignInResult.Failed
    }
    return try {
        GoogleSignInResult.Success(GoogleIdTokenCredential.createFrom(data).idToken)
    } catch (_: GoogleIdTokenParsingException) {
        Timber.w("Google 계정의 ID 토큰을 읽지 못했어요")
        GoogleSignInResult.Failed
    }
}

/** What a failed request means for signing in. */
internal fun GetCredentialException.toSignInResult(): GoogleSignInResult = when (this) {
    is GetCredentialCancellationException -> GoogleSignInResult.Cancelled

    is NoCredentialException -> GoogleSignInResult.NoAccount

    is GetCredentialProviderConfigurationException, is GetCredentialUnsupportedException -> {
        Timber.w("이 기기에서는 Google 로그인을 쓸 수 없어요 (%s)", javaClass.simpleName)
        GoogleSignInResult.Unavailable
    }

    else -> {
        // The class says enough; the message can carry account details.
        Timber.w("Google 계정을 받지 못했어요 (%s)", javaClass.simpleName)
        GoogleSignInResult.Failed
    }
}

/**
 * The OAuth client id the Google ID token is issued for, which Firebase checks it against. The
 * Google services plugin writes it into the app's resources from `google-services.json`, so it is
 * looked up by name: a build without that file has no such resource and cannot sign in.
 *
 * Resource shrinking cannot see a lookup by name and would drop the string from a release build,
 * so the app's `res/raw/keep.xml` names it.
 */
@SuppressLint("DiscouragedApi")
private fun Context.googleWebClientId(): String? {
    val id = resources.getIdentifier(WEB_CLIENT_ID_RESOURCE, "string", packageName)
    return if (id == 0) null else getString(id).takeIf { it.isNotBlank() }
}

private const val WEB_CLIENT_ID_RESOURCE = "default_web_client_id"
