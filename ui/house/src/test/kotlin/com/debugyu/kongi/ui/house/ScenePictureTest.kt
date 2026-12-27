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

import androidx.compose.ui.graphics.asAndroidBitmap
import assertk.assertThat
import assertk.assertions.containsExactlyInAnyOrder
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isNotEqualTo
import assertk.assertions.isNotNull
import assertk.assertions.isNull
import assertk.assertions.isSameInstanceAs
import assertk.assertions.isTrue
import com.debugyu.kongi.core.designsystem.testing.ScreenshotDevice
import com.debugyu.kongi.domain.house.model.Cabin
import com.debugyu.kongi.domain.house.model.Furniture
import com.debugyu.kongi.domain.house.model.HouseEffect
import com.debugyu.kongi.domain.house.model.PlacedFurniture
import com.debugyu.kongi.domain.house.model.PlacedItem
import com.debugyu.kongi.domain.house.model.PlacedYardItem
import com.debugyu.kongi.domain.house.model.Yard
import com.debugyu.kongi.domain.house.model.YardBackdrop
import com.debugyu.kongi.domain.house.model.YardItem
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Runs on Robolectric because the picture is an Android bitmap. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [ScreenshotDevice.SDK])
class ScenePictureTest {

    /**
     * A picture that has been moved on tick by tick must match one painted from scratch: anything
     * else means that something moves outside the parts that are repainted.
     */
    @Test
    fun at_yardTickByTick_matchesOnePaintedFromScratch() {
        YardBackdrop.entries.forEach { backdrop ->
            listOf(SceneLight.Day, SceneLight.Night).forEach { light ->
                val yard = Yard.Default.copy(backdrop = backdrop, items = EveryItem)
                val moving = yardPicture(yard, SceneConditions(light), YardFrame)

                val wrong = (0..TICKS).filter { tick ->
                    val fresh = yardPicture(yard, SceneConditions(light), YardFrame)
                    !moving.pixelsAt(tick).contentEquals(fresh.pixelsAt(tick))
                }

                assertThat(wrong, name = "$backdrop by $light").isEmpty()
            }
        }
    }

    @Test
    fun at_cabinTickByTick_matchesOnePaintedFromScratch() {
        YardBackdrop.entries.forEach { view ->
            listOf(SceneLight.Day, SceneLight.Night).forEach { light ->
                val cabin = Cabin(view, EveryPiece)
                val moving = cabinPicture(cabin, SceneConditions(light), CabinFrame)

                val wrong = (0..TICKS).filter { tick ->
                    val fresh = cabinPicture(cabin, SceneConditions(light), CabinFrame)
                    !moving.pixelsAt(tick).contentEquals(fresh.pixelsAt(tick))
                }

                assertThat(wrong, name = "$view by $light").isEmpty()
            }
        }
    }

    /** As after the app comes back from the background. */
    @Test
    fun at_manyTicksLater_matchesOnePaintedFromScratch() {
        val conditions = SceneConditions(SceneLight.Night, setOf(HouseEffect.Fireflies))
        val moving = yardPicture(Yard.Default, conditions, YardFrame).apply { at(0) }

        val fresh = yardPicture(Yard.Default, conditions, YardFrame)

        assertThat(moving.pixelsAt(5_003).toList()).isEqualTo(fresh.pixelsAt(5_003).toList())
    }

    @Test
    fun at_backToTheFirstTick_showsTheFirstPictureAgain() {
        val picture = yardPicture(ByTheRiver, SceneConditions(SceneLight.Day), YardFrame)
        val first = picture.pixelsAt(SceneClock.REST)

        val moved = picture.pixelsAt(12)

        assertThat(moved.toList()).isNotEqualTo(first.toList())
        assertThat(picture.pixelsAt(SceneClock.REST).toList()).isEqualTo(first.toList())
    }

    /** Only the bed is repainted when someone lies down or gets up. */
    @Test
    fun at_bedInUseAndBack_matchesOnePaintedFromScratch() {
        val night = SceneConditions(SceneLight.Night, setOf(HouseEffect.Steam))
        val cabin = Cabin(YardBackdrop.CherryRiver, EveryPiece)
        val moving = cabinPicture(cabin, night, CabinFrame).apply { at(0) }

        listOf(3 to true, 3 to false, 7 to true, 8 to true, 9 to false).forEach { (tick, inUse) ->
            val fresh = cabinPicture(cabin, night, CabinFrame)

            assertThat(moving.pixelsAt(tick, inUse).toList(), name = "tick $tick, in use $inUse")
                .isEqualTo(fresh.pixelsAt(tick, inUse).toList())
        }
    }

    /** The default bed reaches above a picture that shows nothing but the floor. */
    @Test
    fun at_bedInUseOnALowScreen_matchesOnePaintedFromScratch() {
        val low = SceneFrame(WIDTH, SceneFrame.CABIN_FLOOR_ROWS, SceneFrame.CABIN_FLOOR_ROWS)
        val night = SceneConditions(SceneLight.Night)
        val moving = cabinPicture(Cabin.Default, night, low).apply { at(0) }

        assertThat(moving.pixelsAt(tick = 0, isBedInUse = true).toList())
            .isEqualTo(cabinPicture(Cabin.Default, night, low).pixelsAt(0, true).toList())
    }

    /**
     * The rug is lit too while a lamp is on. Under the piece itself, the room without it differs:
     * the piece is drawn there on top.
     */
    @Test
    fun at_lampOrRugMovedAround_shinesAsOneThatIsInTheRoom() {
        val lamps = Furniture.entries.filter {
            NoFurniture.lampFrom(PlacedFurniture(it, column = 40, row = 20)) != null
        }
        listOf(EveryPiece, listOf(PlacedFurniture(Furniture.Rug, 30, 31))).forEach { pieces ->
            (lamps + Furniture.Rug).forEach { item ->
                val room = Cabin(YardBackdrop.BambooGrove, pieces).putAway(item)
                val moving = cabinPicture(room, Night, CabinFrame).apply { at(0) }

                val ways = listOf(4 to 0, 6 to 1, 110 to 30, 40 to -30)
                ways.forEachIndexed { tick, (column, row) ->
                    val held = PlacedFurniture(item, column, row, flipped = tick % 2 == 1)
                    val fresh = cabinPicture(room.put(held), Night, CabinFrame)

                    assertThat(
                        moving.pixelsAt(tick, lamp = room.lampFrom(held)).outside(held),
                        name = "$item at $column, $row",
                    ).isEqualTo(fresh.pixelsAt(tick).outside(held))
                }

                assertThat(moving.pixelsAt(tick = 0).toList(), name = "$item gone")
                    .isEqualTo(cabinPicture(room, Night, CabinFrame).pixelsAt(0).toList())
            }
        }
    }

    @Test
    fun at_yardLampMovedAround_shinesAsOneThatIsInTheYard() {
        val lamps = YardItem.entries.filter { lampAt(it, column = 40, row = 20) != null }
        assertThat(lamps).containsExactlyInAnyOrder(YardItem.StoneLantern, YardItem.Campfire)
        lamps.forEach { item ->
            val yard = Yard.Default.copy(items = EveryItem).putAway(item)
            val moving = yardPicture(yard, Night, YardFrame).apply { at(0) }

            listOf(4 to 2, 110 to 30, 40 to 49).forEachIndexed { tick, (column, row) ->
                val held = PlacedYardItem(item, column, row)
                val fresh = yardPicture(yard.put(held), Night, YardFrame)

                assertThat(
                    moving.pixelsAt(tick, lamp = lampAt(item, column, row))
                        .outside(held, YardFrame),
                    name = "$item at $column, $row",
                ).isEqualTo(fresh.pixelsAt(tick).outside(held, YardFrame))
            }
        }
    }

    private fun lampAt(item: YardItem, column: Int, row: Int): SceneCanvas? =
        lampOf(listOf(PlacedYardItem(item, column, row)).lights())

    @Test
    fun lampFrom_pieceThatGivesNoLight_isNone() {
        val plant = PlacedFurniture(Furniture.PottedBamboo, column = 20, row = 10)

        assertThat(Cabin.Default.lampFrom(plant)).isNull()
    }

    @Test
    fun lampFrom_rug_isThereOnlyWithALampInTheRoom() {
        val rug = PlacedFurniture(Furniture.Rug, column = 30, row = 31)

        assertThat(NoFurniture.lampFrom(rug)).isNull()
        assertThat(
            NoFurniture.put(PlacedFurniture(Furniture.FloorLamp, 90, 30)).lampFrom(rug),
        ).isNotNull()
    }

    @Test
    fun at_anyTick_reusesTheImage() {
        val picture = yardPicture(ByTheRiver, SceneConditions(SceneLight.Day), YardFrame)

        assertThat(picture.at(20)).isSameInstanceAs(picture.at(0))
    }

    @Test
    fun rhythms_nothingMoves_areNone() {
        val still = Yard.Default.copy(backdrop = YardBackdrop.MapleMountain)

        val picture = yardPicture(still, SceneConditions(SceneLight.Day), YardFrame)

        assertThat(picture.rhythms).isEmpty()
    }

    @Test
    fun rhythms_onlyTheRiver_isItsRipples() {
        val picture = yardPicture(ByTheRiver, SceneConditions(SceneLight.Day), YardFrame)

        assertThat(picture.rhythms).containsExactlyInAnyOrder(3)
    }

    @Test
    fun rhythms_effect_isEveryTick() {
        val rain = SceneConditions(SceneLight.Cloudy, setOf(HouseEffect.Rain))

        val picture = yardPicture(Yard.Default, rain, YardFrame)

        assertThat(picture.rhythms).containsExactlyInAnyOrder(1)
    }

    /** The pixels but for those of [piece] and of the cord it may hang from. */
    private fun IntArray.outside(piece: PlacedItem, frame: SceneFrame = CabinFrame): List<Int> =
        filterIndexed { index, _ ->
            val column = frame.columns.first + index % WIDTH
            val row = frame.rows.first + index / WIDTH
            val isCord = piece.item.hasCord && row < piece.area.rows.first
            column !in piece.area.columns || (row !in piece.area.rows && !isCord)
        }

    private fun ScenePicture.pixelsAt(
        tick: Int,
        isBedInUse: Boolean = false,
        lamp: SceneCanvas? = null,
    ): IntArray {
        val bitmap = at(tick, isBedInUse, lamp).asAndroidBitmap()
        return IntArray(bitmap.width * bitmap.height).also {
            bitmap.getPixels(it, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
        }
    }

    private companion object {
        /** Long enough for everything that moves to go through all its pictures. */
        const val TICKS = 48

        /** A little wider than what every screen shows, so that both edges are carried on. */
        const val WIDTH = 165
        val YardFrame =
            SceneFrame(WIDTH, SceneFrame.DEFAULT_ROWS, SceneFrame.YARD_FLOOR_ROWS)
        val CabinFrame =
            SceneFrame(WIDTH, SceneFrame.DEFAULT_ROWS, SceneFrame.CABIN_FLOOR_ROWS)

        val Night = SceneConditions(SceneLight.Night)

        /** A yard in which something always moves. */
        val ByTheRiver = Yard.Default.copy(backdrop = YardBackdrop.CherryRiver)
        val NoFurniture = Cabin(YardBackdrop.BambooGrove, emptyList())

        val EveryItem = YardItem.entries.mapIndexed { index, item ->
            PlacedYardItem(
                item = item,
                column = 4 + index % 3 * 50,
                row = 14 + index * 4,
                flipped = index % 2 == 0,
            )
        }
        val EveryPiece = Furniture.entries.mapIndexed { index, item ->
            PlacedFurniture(
                item = item,
                column = 2 + index % 4 * 38,
                row = index * 3 - 10,
                flipped = index % 2 == 0,
            )
        }
    }
}
