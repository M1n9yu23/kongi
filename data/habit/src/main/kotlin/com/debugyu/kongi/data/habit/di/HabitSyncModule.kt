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

package com.debugyu.kongi.data.habit.di

import com.debugyu.kongi.core.domain.AppInitializer
import com.debugyu.kongi.data.habit.HabitUserDataParticipant
import com.debugyu.kongi.data.habit.sync.FirestoreHabitBackup
import com.debugyu.kongi.data.habit.sync.HabitBackup
import com.debugyu.kongi.data.habit.sync.HabitCloudSync
import com.debugyu.kongi.domain.account.CloudBackupParticipant
import com.debugyu.kongi.domain.account.UserDataParticipant
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet

@Module
@InstallIn(SingletonComponent::class)
internal interface HabitSyncModule {

    @Binds
    fun habitBackup(impl: FirestoreHabitBackup): HabitBackup

    @Binds
    @IntoSet
    fun habitCloudSyncInitializer(impl: HabitCloudSync): AppInitializer

    @Binds
    @IntoSet
    fun habitCloudBackupParticipant(impl: HabitCloudSync): CloudBackupParticipant

    @Binds
    @IntoSet
    fun habitUserDataParticipant(impl: HabitUserDataParticipant): UserDataParticipant
}
