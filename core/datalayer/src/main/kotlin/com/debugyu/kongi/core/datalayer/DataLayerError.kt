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

package com.debugyu.kongi.core.datalayer

import com.debugyu.kongi.core.domain.RootError

/** Why a call to the Wearable Data Layer failed. */
enum class DataLayerError : RootError {
    /**
     * The device has no Wearable API: Google Play services is missing or too old, or the phone
     * has never had a watch app installed. Nothing can be shared until that changes.
     */
    UNAVAILABLE,

    /** The call failed for another reason; trying again later may work. */
    FAILED,
}
