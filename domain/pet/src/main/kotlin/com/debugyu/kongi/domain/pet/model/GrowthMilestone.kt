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

package com.debugyu.kongi.domain.pet.model

import java.time.LocalDate

/**
 * One line of Kongi's growth journal: the local date Kongi first reached [stage].
 *
 * The date is the device's date when the stage was first recorded and never changes afterwards,
 * even if Kongi falls below the stage's bamboo leaves and climbs back.
 */
data class GrowthMilestone(val stage: KongiStage, val reachedOn: LocalDate)
