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

package com.debugyu.kongi.feature.postcard.impl

import java.time.LocalDate

/** What the user does on the postcard screen. A postcard is named by the first day of its week. */
internal sealed interface PostcardAction {

    /** The postcard about the week from [firstDay] on is in front of the user. */
    data class OnPostcardShown(val firstDay: LocalDate) : PostcardAction

    /** Turns the postcard about the week from [firstDay] on to its other side. */
    data class OnTurnClick(val firstDay: LocalDate) : PostcardAction

    /** Keeps the picture of that postcard as a wallpaper. */
    data class OnWallpaperClick(val firstDay: LocalDate) : PostcardAction

    /** The user picked the file at [uri] for that wallpaper, on a device without a shared gallery. */
    data class OnWallpaperFilePicked(val firstDay: LocalDate, val uri: String) : PostcardAction

    /** Sends the picture of that postcard to someone. */
    data class OnSendClick(val firstDay: LocalDate) : PostcardAction

    /** The sheet to send [PostcardState.outgoing] with is open. */
    data object OnSendSheetShown : PostcardAction

    /** The message was on the screen for as long as it takes to read. */
    data object OnMessageShown : PostcardAction

    /** Leaves the postcards; handled by the Root as navigation. */
    data object OnCloseClick : PostcardAction
}
