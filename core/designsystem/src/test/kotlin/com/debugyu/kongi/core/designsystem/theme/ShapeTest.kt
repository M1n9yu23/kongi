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

package com.debugyu.kongi.core.designsystem.theme

import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.material3.Shapes
import assertk.assertThat
import assertk.assertions.isEmpty
import assertk.assertions.isGreaterThanOrEqualTo
import org.junit.jupiter.api.Test

class ShapeTest {

    @Test
    fun squareMaterialShapes_everySlot_isSquare() {
        val slots = Shapes::class.java.methods
            .filter { it.name.startsWith("get") && it.parameterCount == 0 }
            .filter { CornerBasedShape::class.java.isAssignableFrom(it.returnType) }
            .associate { it.name to it.invoke(SquareMaterialShapes) }

        val rounded = slots.filterValues { it != CutCornerShape(0) }

        assertThat(slots.size).isGreaterThanOrEqualTo(MATERIAL_SHAPE_SLOTS)
        assertThat(rounded.keys).isEmpty()
    }

    private companion object {
        /** extraSmall through extraLarge. */
        const val MATERIAL_SHAPE_SLOTS = 5
    }
}
