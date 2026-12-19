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

package com.debugyu.kongi.feature.wearlicenses.impl.licenselist

import androidx.compose.runtime.Immutable
import com.debugyu.kongi.feature.wearlicenses.impl.model.WearNoticeUi

/** What the watch's notices list shows. */
@Immutable
internal data class WearLicenseListState(
    val content: WearLicenseListContent = WearLicenseListContent.LOADING,
    val notices: List<WearNoticeUi> = emptyList(),
)

internal enum class WearLicenseListContent {
    /** Before the bundled list is read. */
    LOADING,

    /** Every library and font, sorted by name. */
    READY,

    /** The list bundled with the app could not be read. */
    LOAD_FAILED,
}
