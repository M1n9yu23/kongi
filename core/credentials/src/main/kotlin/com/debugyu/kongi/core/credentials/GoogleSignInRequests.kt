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

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Keeps a screen's account picker request alive while its activity is recreated, and holds the
 * answer until the screen takes it. Scoped to the screen, so leaving the screen cancels the
 * request.
 */
internal class GoogleSignInRequests : ViewModel() {

    private val pending = MutableStateFlow<GoogleSignInResult?>(null)
    private var request: Job? = null

    /** The answer nobody has taken yet, or null. */
    val result: StateFlow<GoogleSignInResult?> = pending.asStateFlow()

    /** Runs [request] unless one is still running; its answer becomes [result]. */
    fun start(request: suspend () -> GoogleSignInResult) {
        if (this.request?.isActive == true) return
        this.request = viewModelScope.launch { pending.value = request() }
    }

    /** Clears [result] once the screen has the answer. */
    fun consume() {
        pending.value = null
    }
}
