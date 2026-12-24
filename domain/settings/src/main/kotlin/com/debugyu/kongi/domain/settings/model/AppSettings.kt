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

package com.debugyu.kongi.domain.settings.model

/**
 * The choices the user makes on the settings screen, for this device.
 *
 * These are device settings, not user data: they are not synced to an account and survive
 * signing out. A value the user has never changed reads as its default here, so a new install and
 * an install whose settings file was lost behave the same.
 *
 * @property themeMode which theme the app draws.
 * @property hapticsEnabled whether controls vibrate when pressed.
 * @property remindersEnabled the switch over every habit's reminder. Turning it off keeps each
 *   habit's reminder time, so turning it back on restores them all.
 * @property exactReminders whether reminders should come at their exact minute rather than within
 *   about ten minutes after it. Android also has to allow it; until it does, they come as if this
 *   were off.
 * @property crashReportingEnabled whether crash reports may leave the device.
 */
data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val hapticsEnabled: Boolean = true,
    val remindersEnabled: Boolean = true,
    val exactReminders: Boolean = false,
    val crashReportingEnabled: Boolean = true,
)
