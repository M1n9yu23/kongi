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

package com.debugyu.kongi.domain.house.error

import com.debugyu.kongi.core.domain.RootError

/** Why a change to Kongi's house failed, as the screens that show it need to know. */
enum class HouseError : RootError {
    /** The item or the snack costs more bamboo leaves than the user has left. */
    NOT_ENOUGH_LEAVES,

    /** The device has no space left to save the change. */
    DISK_FULL,

    /** Storage failed for a reason the user cannot act on. */
    STORAGE,
}
