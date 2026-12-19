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

internal sealed interface LicensesAction {

    /** Opens the license text of a notice, or closes it when it is already open. */
    data class OnNoticeClick(val id: String) : LicensesAction

    /** Leaves the screen; handled by the Root as navigation. */
    data object OnBackClick : LicensesAction
}
