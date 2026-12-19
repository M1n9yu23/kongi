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

/**
 * The ID token Google issues when the user picks an account to sign in with. It proves the choice
 * to Firebase once and is not kept.
 *
 * [toString] hides the token, so it cannot end up in a log or a crash report by accident.
 */
@JvmInline
value class GoogleIdToken(val value: String) {
    override fun toString(): String = "GoogleIdToken(***)"
}
