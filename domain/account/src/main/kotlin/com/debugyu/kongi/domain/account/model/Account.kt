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
 * The account the user is signed in with.
 *
 * @property email the account's address as the sign-in provider gives it, shown so the user can
 *   tell which account backs up the app, or null when the provider gives none. The app keeps no
 *   copy of it.
 */
data class Account(val userId: UserId, val email: String?)
