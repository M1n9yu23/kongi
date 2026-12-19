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

package com.debugyu.kongi.feature.onboarding.impl

import androidx.compose.runtime.Immutable
import com.debugyu.kongi.core.presentation.UiText

/**
 * What the onboarding screen shows.
 *
 * @property isSaving true while the current page's save runs; its buttons ignore taps meanwhile.
 * @property kongiNameError why adopting Kongi failed, shown under the name until the name is edited.
 * @property habitNameError why making the habit failed, shown under its name until it is edited.
 */
@Immutable
internal data class OnboardingState(
    val step: OnboardingStep = OnboardingStep.ADOPT_KONGI,
    val isSaving: Boolean = false,
    val kongiNameError: UiText? = null,
    val habitNameError: UiText? = null,
)
