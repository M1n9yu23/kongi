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

package com.debugyu.kongi.data.pet.sync

import java.time.LocalDate

/**
 * Kongi as the backup keeps it.
 *
 * @property renamedAt when the user last renamed it, in epoch milliseconds; 0 when they never did.
 */
internal data class PetRecord(val name: String, val adoptedOn: LocalDate, val renamedAt: Long = 0)

/**
 * Kongi's document in the backup.
 *
 * @property milestones the date each stage was reached, by stage name.
 * @property fromServer whether the server confirmed this; false when it comes from the device's
 *   cache, as it does offline.
 * @property hasPendingWrites whether it includes a write of this device the server has not
 *   confirmed yet.
 */
internal data class PetBackupSnapshot(
    val pet: PetRecord?,
    val milestones: Map<String, LocalDate>,
    val fromServer: Boolean,
    val hasPendingWrites: Boolean,
)

/** What the device writes into Kongi's document; merged field by field into what is there. */
internal data class PetUpload(val pet: PetRecord?, val milestones: Map<String, LocalDate>)
