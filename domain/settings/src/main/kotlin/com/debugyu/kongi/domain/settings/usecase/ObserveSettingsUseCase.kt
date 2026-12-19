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

package com.debugyu.kongi.domain.settings.usecase

import com.debugyu.kongi.domain.settings.model.AppSettings
import com.debugyu.kongi.domain.settings.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import javax.inject.Inject

/**
 * Emits the device settings, then again only when one of them actually changes, so a screen that
 * redraws on every emission does not redraw for a write that stored the same value.
 */
class ObserveSettingsUseCase @Inject constructor(private val repository: SettingsRepository) {

    operator fun invoke(): Flow<AppSettings> = repository.observeSettings().distinctUntilChanged()
}
