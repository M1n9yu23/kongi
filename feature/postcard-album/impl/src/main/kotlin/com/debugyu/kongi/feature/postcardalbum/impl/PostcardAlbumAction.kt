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

package com.debugyu.kongi.feature.postcardalbum.impl

import java.time.LocalDate

/** What the user does in the album. The Root handles all of it as navigation. */
internal sealed interface PostcardAlbumAction {

    /** Opens the postcard about the week from [firstDay] on. */
    data class OnPostcardClick(val firstDay: LocalDate) : PostcardAlbumAction

    data object OnBackClick : PostcardAlbumAction
}
