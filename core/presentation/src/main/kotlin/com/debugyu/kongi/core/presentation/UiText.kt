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

package com.debugyu.kongi.core.presentation

import android.content.Context
import androidx.annotation.PluralsRes
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource

/**
 * Text a ViewModel puts in its state without resolving it, so the words follow the current locale.
 *
 * Two equal messages compare equal, which lets a `StateFlow` skip re-emitting the same message and
 * lets tests assert on it.
 */
@Immutable
sealed interface UiText {

    /** Text that is already final, such as a name the user typed. */
    @Immutable
    data class DynamicString(val value: String) : UiText

    /** A string resource, formatted with [args] when it is resolved. */
    @Immutable
    data class StringResource(@param:StringRes val id: Int, val args: List<Any> = emptyList()) :
        UiText

    /**
     * A plurals resource in the form the locale uses for [count], formatted with [args] when it is
     * resolved. [count] only picks the form; pass it in [args] too when the text shows it.
     */
    @Immutable
    data class PluralResource(
        @param:PluralsRes val id: Int,
        val count: Int,
        val args: List<Any> = emptyList(),
    ) : UiText

    /** Resolves the text inside composition; it is resolved again when the locale changes. */
    @Composable
    fun asString(): String = when (this) {
        is DynamicString -> value
        is StringResource -> stringResource(id, *args.toTypedArray())
        is PluralResource -> pluralStringResource(id, count, *args.toTypedArray())
    }

    /** Resolves the text where there is no composition, such as a notification. */
    fun resolve(context: Context): String = when (this) {
        is DynamicString -> value
        is StringResource -> context.getString(id, *args.toTypedArray())
        is PluralResource -> context.resources.getQuantityString(id, count, *args.toTypedArray())
    }
}
