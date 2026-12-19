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

/**
 * The pages of onboarding, in the order they are shown. There is no way back to an earlier page:
 * each one ends by saving something, so going back would offer to save it twice.
 */
internal enum class OnboardingStep {
    /** Naming Kongi and adopting it. */
    ADOPT_KONGI,

    /** Naming a first habit, which repeats every day; it can be skipped. */
    FIRST_HABIT,

    /** How reminders work. The notification permission is asked for later, not here. */
    REMINDERS,
}
