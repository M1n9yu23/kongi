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

package com.debugyu.kongi.data.habit.sync

import java.time.Instant

/** Which side of a sync holds the later change. */
internal enum class Newer { DEVICE, BACKUP, NEITHER }

/**
 * Compares the change times of one item on the device and in the backup: the later change wins,
 * and a side that lacks the item loses to the side that has it. Equal times mean the same change.
 *
 * Each device stamps its changes with its own clock, so a device whose clock runs fast wins more
 * often than it should. The backup has no clock both sides share before a write, and a habit is
 * rarely changed on two devices within the same minute.
 */
internal fun newerOf(device: Instant?, backup: Instant?): Newer = when {
    device == backup -> Newer.NEITHER
    backup == null -> Newer.DEVICE
    device == null -> Newer.BACKUP
    backup > device -> Newer.BACKUP
    else -> Newer.DEVICE
}
