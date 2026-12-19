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

package com.debugyu.kongi.feature.wearlicenses.impl.licensetext

import androidx.compose.runtime.Immutable
import com.debugyu.kongi.feature.wearlicenses.impl.model.WearLicenseUi

/**
 * What the license text screen shows: the library or font's [name], its [version] (null when
 * unknown), and each license it is released under.
 */
@Immutable
internal data class WearLicenseTextState(
    val content: WearLicenseTextContent = WearLicenseTextContent.LOADING,
    val name: String = "",
    val version: String? = null,
    val licenses: List<WearLicenseUi> = emptyList(),
)

internal enum class WearLicenseTextContent {
    /** Before the bundled list is read. */
    LOADING,

    READY,

    /**
     * The list bundled with the app could not be read, or no longer has this notice, as after an
     * update dropped a library while the screen was saved on the back stack.
     */
    LOAD_FAILED,
}
