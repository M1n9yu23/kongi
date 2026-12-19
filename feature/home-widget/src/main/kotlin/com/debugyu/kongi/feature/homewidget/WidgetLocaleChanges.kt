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

package com.debugyu.kongi.feature.homewidget

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Counts the language changes this process has seen, so that an open widget session can build its
 * text again.
 *
 * Glance draws the widget again on a language change, but a session that is still open only
 * recomposes what changed, and nothing it reads changes with the language, so the old text would
 * stay until the next check-in. Keying the content on [version] makes it start over.
 */
@Singleton
internal class WidgetLocaleChanges @Inject constructor() {

    private val count = MutableStateFlow(0)

    val version: StateFlow<Int> = count.asStateFlow()

    fun onLocaleChanged() {
        count.update { it + 1 }
    }
}
