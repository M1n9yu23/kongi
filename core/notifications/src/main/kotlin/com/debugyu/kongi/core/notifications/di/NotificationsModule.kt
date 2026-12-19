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

package com.debugyu.kongi.core.notifications.di

import com.debugyu.kongi.core.domain.AppInitializer
import com.debugyu.kongi.core.notifications.AndroidReminderAlarms
import com.debugyu.kongi.core.notifications.AndroidReminderNotifier
import com.debugyu.kongi.core.notifications.ReminderAlarms
import com.debugyu.kongi.core.notifications.ReminderChannelInitializer
import com.debugyu.kongi.core.notifications.ReminderNotifier
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet

/**
 * The alarm and notification wrappers, and the channel made at start. The app provides the
 * `NotificationIcon`; the module that sets alarms binds the `ReminderAlarmListener`.
 */
@Module
@InstallIn(SingletonComponent::class)
internal interface NotificationsModule {

    @Binds
    fun reminderAlarms(impl: AndroidReminderAlarms): ReminderAlarms

    @Binds
    fun reminderNotifier(impl: AndroidReminderNotifier): ReminderNotifier

    @Binds
    @IntoSet
    fun reminderChannelInitializer(impl: ReminderChannelInitializer): AppInitializer
}
