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

package com.debugyu.kongi.feature.kongiroom.impl

internal sealed interface KongiRoomAction {

    /** Leaves the room; handled by the Root as navigation. */
    data object OnBackClick : KongiRoomAction

    /** Asks for another name, starting from the one Kongi has. */
    data object OnRenameClick : KongiRoomAction

    /** Gives Kongi the name in the field. */
    data object OnRenameConfirm : KongiRoomAction

    /** Closes the name field and leaves Kongi's name as it is. */
    data object OnRenameDismiss : KongiRoomAction
}
