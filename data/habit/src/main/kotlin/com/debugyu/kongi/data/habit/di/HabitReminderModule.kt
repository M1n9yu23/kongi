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
import com.debugyu.kongi.core.notifications.ReminderAlarmListener
import com.debugyu.kongi.data.habit.HabitReminders
import com.debugyu.kongi.domain.habit.repository.HabitReminderScheduler
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet

/**
 * [HabitReminders], one object behind three contracts: the habit use cases schedule through it,
 * alarms reach it, and it starts following the reminder switch when the app starts. Kept apart
 * from [HabitDataModule] so an end-to-end test can replace the reminders without the repository.
 */
@Module
@InstallIn(SingletonComponent::class)
internal interface HabitReminderModule {

    @Binds
    fun habitReminderScheduler(impl: HabitReminders): HabitReminderScheduler

    @Binds
    fun reminderAlarmListener(impl: HabitReminders): ReminderAlarmListener

    @Binds
    @IntoSet
    fun habitRemindersInitializer(impl: HabitReminders): AppInitializer
}
