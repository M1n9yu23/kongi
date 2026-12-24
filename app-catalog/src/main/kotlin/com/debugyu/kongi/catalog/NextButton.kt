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

package com.debugyu.kongi.catalog

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.debugyu.kongi.core.designsystem.component.SecondaryActionButton
import kotlin.enums.EnumEntries

/** A button that steps a section to its next variant. */
@Composable
internal fun NextButton(@StringRes textRes: Int, onClick: () -> Unit) =
    SecondaryActionButton(text = stringResource(textRes), onClick = onClick)

/** Like [after], with null, for none of them, before the first and after the last. */
internal fun <E : Enum<E>> EnumEntries<E>.afterOrNone(current: E?): E? =
    if (current == null) first() else getOrNull(current.ordinal + 1)

/** Returns the entry that follows [current], going back to the first after the last. */
internal fun <E : Enum<E>> EnumEntries<E>.after(current: E): E = this[(current.ordinal + 1) % size]
