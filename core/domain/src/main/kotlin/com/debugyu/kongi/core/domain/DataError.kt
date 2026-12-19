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

/**
 * Failures of the storage and transport layers, shared by every data module.
 *
 * Each case is added when a data source first produces it, so the screens that map these errors
 * to text never handle a case nothing emits.
 */
sealed interface DataError : RootError {

    /** Failures of on-device storage: the habit database and the preference files. */
    enum class Local : DataError {
        /** The device has no space left for the write. */
        DISK_FULL,

        /** The record the write was aimed at no longer exists, for example a deleted habit. */
        NOT_FOUND,

        /** Storage failed for a reason the app cannot act on. */
        UNKNOWN,
    }
}
