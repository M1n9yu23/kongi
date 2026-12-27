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
 * What one sync step does: what the device stores from the backup and what it sends.
 *
 * @property storePet the Kongi the device should keep instead of its own, if it should.
 * @property storeMilestones the stages the device should store with the backup's earlier date.
 * @property upload what the backup should receive, or null when it already has everything.
 */
internal data class PetSyncPlan(
    val storePet: PetRecord?,
    val storeMilestones: Map<String, LocalDate>,
    val upload: PetUpload?,
) {
    val isEmpty: Boolean get() = storePet == null && storeMilestones.isEmpty() && upload == null
}

/**
 * Brings the device's Kongi and the backup's together.
 *
 * **Kongi itself:** the one adopted first wins, name and all. Each device adopts its own Kongi
 * during onboarding, before anyone can sign in, so a new phone would otherwise replace the Kongi
 * a user has raised for months with the one adopted a minute ago. Adopted on the same day, they
 * are taken for the same Kongi: the name given later wins, and the backup's stays when neither is
 * later, as when neither was ever renamed.
 *
 * **The growth journal:** each stage keeps the earliest date either side recorded, as on a single
 * device, where a stage keeps the date it was first reached.
 */
internal fun planPetSync(
    devicePet: PetRecord?,
    deviceMilestones: Map<String, LocalDate>,
    backupPet: PetRecord?,
    backupMilestones: Map<String, LocalDate>,
): PetSyncPlan {
    val backupWins = backupPet != null &&
        (devicePet == null || !devicePet.isKeptOver(backupPet))
    val storePet = backupPet.takeIf { backupWins && it != devicePet }
    val uploadPet = devicePet.takeIf { !backupWins && it != null }

    val storeMilestones = backupMilestones.filter { (stage, date) ->
        deviceMilestones[stage]?.let { date < it } ?: true
    }
    val uploadMilestones = deviceMilestones.filter { (stage, date) ->
        backupMilestones[stage]?.let { date < it } ?: true
    }

    return PetSyncPlan(
        storePet = storePet,
        storeMilestones = storeMilestones,
        upload = if (uploadPet == null && uploadMilestones.isEmpty()) {
            null
        } else {
            PetUpload(uploadPet, uploadMilestones)
        },
    )
}

/** Whether [this] Kongi of the device stays when the backup holds [other]. */
private fun PetRecord.isKeptOver(other: PetRecord): Boolean = when {
    adoptedOn != other.adoptedOn -> adoptedOn < other.adoptedOn
    else -> renamedAt > other.renamedAt
}
