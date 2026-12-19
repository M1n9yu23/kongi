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

package com.debugyu.kongi.core.domain

import javax.inject.Qualifier

/**
 * Qualifier for the `CoroutineScope` that lives as long as the process.
 *
 * Use it for work that must finish even if the screen that started it goes away, such as writing
 * a check-in after the user leaves the today screen. The scope uses a `SupervisorJob`, so one
 * failed child does not cancel the others, and an uncaught exception in a child crashes the app:
 * work launched in it returns an [Outcome] instead of throwing.
 */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class ApplicationScope
