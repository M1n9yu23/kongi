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

package com.debugyu.kongi.feature.licenses.impl

/** What the notices screen shows below its top bar. */
internal enum class LicensesContent {
    /** The bundled list is being read; nothing is shown yet. */
    LOADING,

    /** The list of notices. */
    READY,

    /** The bundled list could not be read: a message and a way back. */
    LOAD_FAILED,
}
