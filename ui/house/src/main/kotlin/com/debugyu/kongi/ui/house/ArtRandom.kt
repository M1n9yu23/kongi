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

package com.debugyu.kongi.ui.house

/**
 * The random numbers the effects were designed with, so that every drop, petal and star comes down
 * where the artwork has it.
 *
 * A Mersenne Twister (MT19937) that starts from the same seed every time. Kotlin's own `Random`
 * would scatter things in other places, and does not promise to keep them there from one version
 * to the next.
 */
internal class ArtRandom(seed: Int = SEED) {

    private val state = IntArray(SIZE)
    private var used = SIZE

    init {
        state[0] = FIRST_STATE
        for (i in 1 until SIZE) state[i] = FILL_FACTOR * mixed(i - 1) + i
        var i = 1
        repeat(SIZE) {
            state[i] = (state[i] xor mixed(i - 1) * SEED_FACTOR) + seed
            i = following(i)
        }
        repeat(SIZE - 1) {
            state[i] = (state[i] xor mixed(i - 1) * SPREAD_FACTOR) - i
            i = following(i)
        }
        state[0] = TOP_BIT
    }

    /** Returns a number from [range], or its first one if it is empty. */
    fun nextIn(range: IntRange): Int =
        if (range.isEmpty()) range.first else range.first + next(range.last - range.first + 1)

    /** Returns a number from 0 until [bound], which must be positive. */
    fun next(bound: Int): Int {
        // As many bits as the bound has, drawn again until they are below it.
        val unusedBits = bound.countLeadingZeroBits()
        while (true) {
            val value = nextBits() ushr unusedBits
            if (value < bound) return value
        }
    }

    private fun nextBits(): Int {
        if (used == SIZE) twist()
        var bits = state[used++]
        bits = bits xor (bits ushr 11)
        bits = bits xor (bits shl 7 and FIRST_MASK)
        bits = bits xor (bits shl 15 and SECOND_MASK)
        return bits xor (bits ushr 18)
    }

    private fun twist() {
        for (i in 0 until SIZE) {
            val joined = (state[i] and TOP_BIT) or (state[(i + 1) % SIZE] and TOP_BIT.inv())
            val twisted = joined ushr 1 xor if (joined and 1 == 0) 0 else TWIST
            state[i] = state[(i + SHIFT) % SIZE] xor twisted
        }
        used = 0
    }

    private fun mixed(index: Int): Int = state[index] xor (state[index] ushr 30)

    /** Steps through the state, carrying its last number over to the front when starting again. */
    private fun following(index: Int): Int {
        if (index + 1 < SIZE) return index + 1
        state[0] = state[SIZE - 1]
        return 1
    }

    // The shifts and constants are those of the published algorithm.
    private companion object {
        const val SEED = 21
        const val SIZE = 624
        const val SHIFT = 397
        const val FIRST_STATE = 19_650_218
        const val FILL_FACTOR = 1_812_433_253
        const val SEED_FACTOR = 1_664_525
        const val SPREAD_FACTOR = 1_566_083_941
        const val TOP_BIT = Int.MIN_VALUE
        const val TWIST = 0x9908B0DF.toInt()
        const val FIRST_MASK = 0x9D2C5680.toInt()
        const val SECOND_MASK = 0xEFC60000.toInt()
    }
}
