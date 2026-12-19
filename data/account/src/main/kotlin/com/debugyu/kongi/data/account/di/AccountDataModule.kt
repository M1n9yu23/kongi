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

package com.debugyu.kongi.data.account.di

import android.content.Context
import com.debugyu.kongi.data.account.CloudBackupGate
import com.debugyu.kongi.data.account.UserDataEraser
import com.debugyu.kongi.data.account.repository.FirebaseAccountRepository
import com.debugyu.kongi.data.account.repository.UnavailableAccountRepository
import com.debugyu.kongi.domain.account.repository.AccountRepository
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import dagger.Lazy
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal object AccountDataModule {

    /**
     * Firebase Authentication when Firebase started with the app, which needs the build's
     * `google-services.json`; otherwise an account nobody can sign in to, so a clone of the
     * repository builds and runs without one.
     */
    @Provides
    fun accountRepository(
        @ApplicationContext context: Context,
        gate: CloudBackupGate,
        eraser: Lazy<UserDataEraser>,
    ): AccountRepository = if (FirebaseApp.getApps(context).isEmpty()) {
        UnavailableAccountRepository(eraser)
    } else {
        FirebaseAccountRepository(FirebaseAuth.getInstance(), gate, eraser)
    }
}
