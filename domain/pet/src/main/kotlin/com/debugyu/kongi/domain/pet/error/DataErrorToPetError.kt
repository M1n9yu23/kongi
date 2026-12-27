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

package com.debugyu.kongi.domain.pet.error

import com.debugyu.kongi.core.domain.DataError

/** Translates a storage failure into the pet error the screens show. */
internal fun DataError.Local.toPetError(): PetError = when (this) {
    DataError.Local.DISK_FULL -> PetError.DISK_FULL

    // Kongi is missing only once all data has been deleted, which leaves every screen that writes.
    DataError.Local.NOT_FOUND,
    DataError.Local.UNKNOWN,
    -> PetError.STORAGE
}
