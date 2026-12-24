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

import com.debugyu.kongi.core.pixelart.PixelGrid
import com.debugyu.kongi.domain.house.model.EffectStrength
import com.debugyu.kongi.domain.house.model.HouseEffect
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.sin

/**
 * The part of a scene its effects fill: [columns] and [rows], with the ground starting at row
 * [ground].
 *
 * @property isWindow whether it is the view through a window. Effects then stay behind the glass
 *   and whatever stands in front of it, and there is no ground for them to land on.
 */
internal class EffectArea(
    val columns: IntRange,
    val rows: IntRange,
    val ground: Int,
    val isWindow: Boolean,
) {
    val width: Int = columns.count()
    val height: Int = rows.count()

    companion object {
        /** Returns the whole of a yard drawn on [canvas]. */
        fun yard(canvas: SceneCanvas) =
            EffectArea(canvas.columns, canvas.rows, ground = 0, isWindow = false)

        /** Returns what is seen through the window of the cabin. */
        fun window(): EffectArea {
            val window = CabinArt.Window
            return EffectArea(
                columns = window.left until window.left + window.grid.width,
                rows = window.top until window.bottom,
                ground = window.bottom,
                isWindow = true,
            )
        }
    }
}

/**
 * Paints what is in the air of the scene on [canvas] over its finished pixels.
 *
 * Every particle's place follows from its number and the tick alone. Nothing is remembered from one
 * picture to the next, so any tick can be painted at any time and the same one always looks the
 * same.
 */
internal class EffectPainter(
    private val canvas: SceneCanvas,
    private val tables: SceneTables,
    private val fog: SceneMaterials,
    private val area: EffectArea,
    conditions: SceneConditions,
    private val steamSources: List<SteamSource> = emptyList(),
) {
    private val strength = conditions.strength
    private val hasSunbeam = area.isWindow && Sunbeam.isIn(conditions)

    // Fog changes the colours of what is there, so everything else goes over it.
    private val effects = conditions.effects.sortedBy { it != HouseEffect.Fog }

    private var pixels = IntArray(0)

    /**
     * Paints the effects as they are at [tick] on [pixels], the picture as
     * [SceneCanvas.toPixels] returns it.
     */
    fun drawOn(pixels: IntArray, tick: Int) {
        this.pixels = pixels
        effects.forEach { effect ->
            when (effect) {
                HouseEffect.Butterflies -> drawButterflies(tick)

                HouseEffect.Rain -> drawRain(tick)

                HouseEffect.Snow -> drawSnow(tick)

                HouseEffect.Fog -> drawFog(tick)

                HouseEffect.Petals -> {
                    drawFallen(EffectArt.Petals, EffectTokens.FALLEN_PETALS)
                    drawFalling(EffectArt.Petals, tick, turning = true)
                }

                HouseEffect.FallingLeaves -> {
                    drawFallen(EffectArt.Leaves, EffectTokens.FALLEN_LEAVES)
                    drawFalling(EffectArt.Leaves, tick, turning = false)
                }

                HouseEffect.Fireflies -> drawFireflies(tick)

                HouseEffect.ShootingStars -> drawShootingStars(tick)

                HouseEffect.SunDust -> if (hasSunbeam) drawDust(tick)

                HouseEffect.Steam -> drawSteam(tick)
            }
        }
    }

    private fun drawRain(tick: Int) {
        val fall = area.height + EffectTokens.RAIN_MARGIN
        repeat(countOf(EffectTokens.RAINDROPS)) { drop ->
            val speed = EffectTokens.SLOWEST_RAIN + scatter(EffectTokens.RAIN_SPEEDS, drop, SPEED)
            val fallen = scatter(fall, drop, ROW) + tick * speed
            val column = area.columns.first + scatter(area.width, drop, COLUMN, fallen / fall)
            val top = area.rows.first + fallen % fall - EffectTokens.RAIN_MARGIN + 1
            val length = if (speed == EffectTokens.SLOWEST_RAIN) {
                EffectTokens.SHORT_DROP
            } else {
                EffectTokens.LONG_DROP
            }
            for (y in 0 until length) {
                val symbol = if (y < EffectTokens.DROP_TAIL) Material.FOG else Material.FOAM
                dot(column, top + y, symbol)
            }
        }
        if (!area.isWindow) drawSplashes(tick)
    }

    private fun drawSplashes(tick: Int) {
        val rows = area.rows.last - area.ground - 1
        repeat(countOf(EffectTokens.SPLASHES)) { splash ->
            val time = tick + scatter(EffectTokens.SPLASH_TICKS, splash, PHASE)
            val round = time / EffectTokens.SPLASH_TICKS
            val column = area.columns.first + scatter(area.width, splash, COLUMN, round)
            val row = area.ground + 2 + scatter(rows, splash, ROW, round)
            when (time % EffectTokens.SPLASH_TICKS) {
                1 -> draw(EffectArt.Splash, column, row)
                2 -> draw(EffectArt.WideSplash, column - 1, row - 1)
            }
        }
    }

    private fun drawSnow(tick: Int) {
        val fall = area.height + EffectTokens.FLAKE_MARGIN
        repeat(countOf(EffectTokens.SNOWFLAKES)) { flake ->
            val isSmall = flake % EffectTokens.FLAKE_KINDS == 0
            val fallen = scatter(fall, flake, ROW) + tick * if (isSmall) 1 else 2
            val sway = if ((tick / EffectTokens.SWAY_TICKS + flake) % 4 < 2) 1 else 0
            val column =
                area.columns.first + scatter(area.width, flake, COLUMN, fallen / fall) + sway
            val row = area.rows.first + fallen % fall - EffectTokens.FLAKE_MARGIN
            val size = if (isSmall) 1 else 2
            for (y in 0 until size) {
                for (x in 0 until size) dot(column + x, row + y, Material.FOAM)
            }
        }
    }

    /**
     * Hides what stands far away behind fog, with a slowly rolling lower edge, and lets a few thin
     * banks drift across. What stands near stays clear.
     */
    private fun drawFog(tick: Int) {
        val horizon = area.ground + EffectTokens.FOG_DEPTH
        for (column in area.columns) {
            val edge = horizon + EffectTokens.FOG_WAVE *
                sin((column + tick) / EffectTokens.FOG_WAVE_LENGTH)
            val last = minOf(area.rows.last, ceil(edge).toInt() + EffectTokens.FOG_FADE)
            for (row in area.rows.first..last) {
                val isFoggy = row < edge ||
                    (row < edge + EffectTokens.FOG_FADE / 2 && (column + row).mod(2) == 0) ||
                    (column.mod(2) == 0 && row.mod(2) == 0)
                if (isFoggy && isPainted(column, row) && !canvas.isNear(column, row)) {
                    paint(column, row, fog.argbOf(canvas[column, row]))
                }
            }
        }
        EffectTokens.FogBanks.forEach { drawFogBank(it, tick) }
    }

    private fun drawFogBank(bank: FogBank, tick: Int) {
        val amount = EffectTokens.THINNEST_FOG + EffectTokens.FOG_STEP * strength.ordinal
        val color = fog.argbOf(bank.symbol)
        val isFar = bank.row < EffectTokens.FOG_DEPTH
        for (column in area.columns) {
            val drift = column + tick * bank.speed
            val middle = area.ground + bank.row +
                bank.wave * sin(drift / EffectTokens.BANK_WAVE_LENGTH + bank.seed)
            val swell = sin(drift / EffectTokens.BANK_LENGTH + bank.seed * EffectTokens.BANK_SHIFT)
            val thickness = bank.thickness * amount *
                (EffectTokens.BANK_BASE + EffectTokens.BANK_SWELL * swell)
            // Where the swell is lowest the bank breaks off.
            if (thickness < 0) continue
            val reach = thickness + EffectTokens.BANK_EDGE
            for (row in floor(middle - reach).toInt()..ceil(middle + reach).toInt()) {
                val distance = abs(row - middle) - thickness
                val isFoggy = (distance < 0 && bank.isDense) ||
                    (distance < 1 && (column + row).mod(2) == 0) ||
                    (
                        distance < EffectTokens.BANK_EDGE && column.mod(2) == 0 &&
                            (row + column.floorDiv(2)).mod(2) == 0
                        )
                if (isFoggy && isPainted(column, row) && !(isFar && canvas.isNear(column, row))) {
                    paint(column, row, color)
                }
            }
        }
    }

    /** Paints what has already come down on the grass. It stays there. */
    private fun drawFallen(art: List<PixelGrid>, amount: Int) {
        if (area.isWindow) return
        val rows = area.rows.last - area.ground - EffectTokens.FALLEN_MARGIN * 2
        repeat(countOf(amount)) { piece ->
            val column = area.columns.first + scatter(area.width, piece, FALLEN_COLUMN)
            val row = area.ground + EffectTokens.FALLEN_MARGIN + scatter(rows, piece, FALLEN_ROW)
            val floor = canvas[column, row]
            if (floor == Material.GRASS || floor == Material.GRASS_TUFT) {
                draw(art[piece % art.size], column, row)
            }
        }
    }

    /** Paints what the wind carries down and to the left, one gust after the other. */
    private fun drawFalling(art: List<PixelGrid>, tick: Int, turning: Boolean) {
        val fall = area.height + EffectTokens.PIECE_SIZE
        val across = area.width + EffectTokens.PIECE_SIZE
        repeat(countOf(EffectTokens.FALLING_PIECES)) { piece ->
            val speed = 1 + scatter(EffectTokens.FALLING_SPEEDS, piece, SPEED)
            val fallen = scatter(fall, piece, ROW) + tick * speed
            val gust =
                if ((tick / EffectTokens.GUST_TICKS + piece) % 6 < 3) EffectTokens.GUST else 0
            val along = scatter(across, piece, COLUMN, fallen / fall) - tick + gust
            val turn = if (turning) tick / EffectTokens.TURN_TICKS else 0
            draw(
                grid = art[(turn + piece) % art.size],
                left = area.columns.first + along.mod(across) - EffectTokens.PIECE_SIZE,
                top = area.rows.first + fallen % fall - EffectTokens.PIECE_SIZE,
            )
        }
    }

    private fun drawFireflies(tick: Int) {
        val top = (area.height * EffectTokens.FIREFLY_CEILING).toInt()
        repeat(countOf(EffectTokens.FIREFLIES)) { fly ->
            val time = tick + scatter(EffectTokens.FIREFLY_TICKS, fly, PHASE)
            val age = time % EffectTokens.FIREFLY_TICKS
            if (age >= EffectTokens.FIREFLY_LIT_TICKS) return@repeat
            val round = time / EffectTokens.FIREFLY_TICKS
            val rise = age / EffectTokens.FIREFLY_RISE_TICKS
            val column = area.columns.first + scatter(area.width, fly, COLUMN, round) + rise
            val row = area.rows.first + top +
                scatter(area.height - top - EffectTokens.PIECE_SIZE, fly, ROW, round) - rise
            if (age in EffectTokens.FireflyBrightest) draw(EffectArt.Halo, column - 1, row - 1)
            draw(EffectArt.Firefly, column, row)
        }
    }

    private fun drawShootingStars(tick: Int) {
        // The first picture shows a star halfway down, for whoever has animations turned off.
        val headStart = if (area.isWindow) {
            EffectTokens.STAR_HEAD_START_IN_WINDOW
        } else {
            EffectTokens.STAR_HEAD_START
        }
        repeat(strength.ordinal + 1) { star ->
            val age = (tick + headStart + star * EffectTokens.STAR_TICKS_APART) %
                EffectTokens.STAR_TICKS
            if (age >= EffectTokens.STAR_LIFE) return@repeat
            val start = area.width * (EffectTokens.STAR_START - star * EffectTokens.STARS_APART)
            val column = area.columns.first + start.toInt() -
                age * EffectTokens.STAR_COLUMNS_PER_TICK
            val row = area.rows.first + EffectTokens.STAR_START_ROW +
                star * EffectTokens.STAR_ROWS_APART + age * EffectTokens.STAR_ROWS_PER_TICK
            for (behind in 0 until EffectTokens.STAR_TAIL) {
                val isHead = behind < EffectTokens.STAR_HEAD
                val isBright = behind < EffectTokens.STAR_BRIGHT
                val above = row - behind / 2
                // The far end of the tail breaks up into dots.
                if (behind < EffectTokens.STAR_SOLID || behind % 2 == 0) {
                    dotOnSky(
                        column = column + behind,
                        row = above,
                        symbol = if (isBright) Material.STARLIGHT else Material.GOLD,
                    )
                }
                if (isHead) dotOnSky(column + behind, above + 1, Material.STARLIGHT)
            }
        }
    }

    private fun drawButterflies(tick: Int) {
        repeat(strength.ordinal + 1) { index ->
            val butterfly = EffectTokens.Butterflies[index]
            val time = tick + index * EffectTokens.BUTTERFLY_TICKS_APART
            val across = EffectTokens.FlutterColumns
            val up = EffectTokens.FlutterRows
            val frame = time / EffectTokens.WING_TICKS % EffectArt.Butterfly.size
            draw(
                grid = EffectArt.Butterfly[frame],
                left = area.columns.first + (area.width * butterfly.across).toInt() +
                    across[time / EffectTokens.WING_TICKS % across.size],
                top = area.rows.first + (area.height * butterfly.down).toInt() -
                    up[time / 2 % up.size],
                wings = butterfly.wings,
            )
        }
    }

    /** Paints dust that rises slowly and shows only where the sunbeam lights it. */
    private fun drawDust(tick: Int) {
        val beam = Sunbeam.rows
        val height = beam.count()
        val width = EffectTokens.DUST_COLUMNS
        repeat((EffectTokens.DUST * strength.amount).toInt()) { speck ->
            val age = tick + scatter(EffectTokens.DUST_TICKS, speck, PHASE)
            if (age % EffectTokens.DUST_TICKS >= EffectTokens.DUST_LIT_TICKS) return@repeat
            val risen = scatter(height, speck, ROW) - tick / EffectTokens.DUST_RISE_TICKS
            val row = beam.first + risen.mod(height)
            val column = Sunbeam.columnsAt(row).first +
                scatter(width, speck, COLUMN, risen.floorDiv(height)) +
                age / EffectTokens.DUST_SWAY_TICKS % EffectTokens.DUST_SWAY
            val size = if (speck % EffectTokens.DUST_KINDS == 0) 2 else 1
            for (y in 0 until size) {
                for (x in 0 until size) dotInBeam(column + x, row + y)
            }
        }
    }

    private fun drawSteam(tick: Int) {
        val height = when (strength) {
            EffectStrength.Light -> EffectTokens.LOW_STEAM
            EffectStrength.Normal -> EffectTokens.STEAM
            EffectStrength.Strong -> EffectTokens.HIGH_STEAM
        }
        val step = tick / EffectTokens.STEAM_TICKS
        val wave = EffectTokens.SteamWave
        steamSources.forEach { source ->
            for (strand in 0..1) {
                val column = source.column + strand * SteamSource.STRANDS_APART
                for (y in 0 until height) {
                    // It breaks up near the top.
                    if (y >= height * EffectTokens.STEAM_SOLID && y % 2 != 0) continue
                    val sway = wave[((y + step) / 2 + strand * wave.size / 2) % wave.size]
                    val row = source.row - y
                    if (isOnCanvas(column + sway, row)) {
                        val color = canvas.argbAt(column + sway, row, Material.FOAM, tables)
                        paint(column + sway, row, color)
                    }
                }
            }
        }
    }

    /** Returns how many particles fill the area as densely as [amount] fill the usual scene. */
    private fun countOf(amount: Int): Int {
        val share = area.width * area.height / EffectTokens.USUAL_PIXELS
        return (amount * share * strength.amount).toInt() + 1
    }

    private fun draw(grid: PixelGrid, left: Int, top: Int, wings: Char = Material.WING) {
        for (y in 0 until grid.height) {
            for (x in 0 until grid.width) {
                val symbol = grid[x, y]
                if (symbol == PixelGrid.TRANSPARENT) continue
                dot(left + x, top + y, if (symbol == Material.WING) wings else symbol)
            }
        }
    }

    private fun dot(column: Int, row: Int, symbol: Char) {
        if (isPainted(column, row)) {
            paint(column, row, canvas.argbAt(column, row, symbol, tables))
        }
    }

    private fun dotOnSky(column: Int, row: Int, symbol: Char) {
        if (isPainted(column, row) && canvas[column, row] in EffectTokens.SKY) {
            dot(column, row, symbol)
        }
    }

    private fun dotInBeam(column: Int, row: Int) {
        val isLit = isOnCanvas(column, row) && column in Sunbeam.columnsAt(row) &&
            Sunbeam.isInside(column, row) && canvas[column, row] in EffectTokens.SUNLIT
        if (isLit) paint(column, row, canvas.argbAt(column, row, Material.FOAM, tables))
    }

    private fun paint(column: Int, row: Int, color: Int) {
        pixels[canvas.indexOf(column, row)] = color
    }

    private fun isOnCanvas(column: Int, row: Int): Boolean =
        column in canvas.columns && row in canvas.rows

    /** Whether effects that fill the area show at this pixel. */
    private fun isPainted(column: Int, row: Int): Boolean =
        isOnCanvas(column, row) && (!area.isWindow || canvas.isOutside(column, row))
}

private val EffectStrength.amount: Float
    get() = when (this) {
        EffectStrength.Light -> 0.5f
        EffectStrength.Normal -> 1f
        EffectStrength.Strong -> 1.8f
    }

/**
 * Returns a number from 0 until [bound] that looks random but is always the same for the same
 * [piece], [trait] and [round]. A piece that starts over takes a new [round], so that it does not
 * come down in the same place for ever.
 */
private fun scatter(bound: Int, piece: Int, trait: Int, round: Int = 0): Int {
    var hash = piece * HashTokens.PIECE + trait * HashTokens.TRAIT + round * HashTokens.ROUND
    hash = (hash xor (hash ushr HashTokens.FIRST_SHIFT)) * HashTokens.FIRST_FACTOR
    hash = (hash xor (hash ushr HashTokens.SECOND_SHIFT)) * HashTokens.SECOND_FACTOR
    return (hash xor (hash ushr HashTokens.FIRST_SHIFT)).mod(bound)
}

// What a scattered number decides, so that a piece's column says nothing about its row.
private const val COLUMN = 1
private const val ROW = 2
private const val SPEED = 3
private const val PHASE = 4
private const val FALLEN_COLUMN = 5
private const val FALLEN_ROW = 6

/** The mixing steps of the MurmurHash3 finalizer, over three odd multipliers. */
private object HashTokens {
    const val PIECE = 0x2545F491
    const val TRAIT = 0x1B873593
    const val ROUND = 0x5BD1E995
    const val FIRST_SHIFT = 16
    const val SECOND_SHIFT = 13
    const val FIRST_FACTOR = -0x7A143595
    const val SECOND_FACTOR = -0x3D4D51CB
}

/** A band of fog [row] rows below the start of the ground that drifts by [speed] columns a tick. */
private class FogBank(
    val row: Int,
    val wave: Int,
    val thickness: Int,
    val speed: Float,
    val seed: Int,
    val symbol: Char,
) {
    /** Far banks are solid in the middle. The near ones let the yard show through. */
    val isDense: Boolean get() = symbol == Material.FAR_HILL
}

/** A butterfly that flutters around a point given as shares of the area's width and height. */
private class Butterfly(val across: Float, val down: Float, val wings: Char)

private object EffectTokens {
    /** The scene the amounts below are meant for, in pixels. */
    const val USUAL_PIXELS = 10_800f

    const val RAINDROPS = 60
    const val SLOWEST_RAIN = 7
    const val RAIN_SPEEDS = 3
    const val RAIN_MARGIN = 8
    const val SHORT_DROP = 5
    const val LONG_DROP = 7
    const val DROP_TAIL = 3
    const val SPLASHES = 16
    const val SPLASH_TICKS = 5

    const val SNOWFLAKES = 60
    const val FLAKE_KINDS = 3
    const val FLAKE_MARGIN = 2
    const val SWAY_TICKS = 3

    const val FOG_DEPTH = 12
    const val FOG_FADE = 9
    const val FOG_WAVE = 1.5f
    const val FOG_WAVE_LENGTH = 13f
    const val THINNEST_FOG = 0.5f
    const val FOG_STEP = 0.5f
    const val BANK_WAVE_LENGTH = 23f
    const val BANK_LENGTH = 26f
    const val BANK_SHIFT = 1.7f
    const val BANK_BASE = 0.4f
    const val BANK_SWELL = 0.9f
    const val BANK_EDGE = 5
    val FogBanks = listOf(
        FogBank(-50, wave = 3, thickness = 3, speed = 0.5f, seed = 1, Material.FAR_HILL),
        FogBank(-37, wave = 3, thickness = 4, speed = -0.5f, seed = 2, Material.FAR_HILL),
        FogBank(-4, wave = 3, thickness = 3, speed = 0.5f, seed = 3, Material.FOG),
        FogBank(38, wave = 2, thickness = 2, speed = -0.5f, seed = 1, Material.FOG),
    )

    /** The most rows and columns a petal or a leaf takes up. */
    const val PIECE_SIZE = 5
    const val FALLEN_PETALS = 26
    const val FALLEN_LEAVES = 13
    const val FALLEN_MARGIN = 3
    const val FALLING_PIECES = 26
    const val FALLING_SPEEDS = 2
    const val GUST_TICKS = 3
    const val GUST = 3
    const val TURN_TICKS = 4

    const val FIREFLIES = 20
    const val FIREFLY_CEILING = 0.3f
    const val FIREFLY_TICKS = 18
    const val FIREFLY_LIT_TICKS = 14
    const val FIREFLY_RISE_TICKS = 5
    val FireflyBrightest = 3..10

    const val STAR_TICKS = 60
    const val STAR_LIFE = 11
    const val STAR_HEAD_START = 7
    const val STAR_HEAD_START_IN_WINDOW = 3
    const val STAR_TICKS_APART = 49
    const val STARS_APART = 0.19f
    const val STAR_ROWS_APART = 8
    const val STAR_START = 0.74f
    const val STAR_START_ROW = 6
    const val STAR_COLUMNS_PER_TICK = 5
    const val STAR_ROWS_PER_TICK = 3
    const val STAR_TAIL = 26
    const val STAR_HEAD = 6
    const val STAR_BRIGHT = 9
    const val STAR_SOLID = 12
    const val SKY = "123"

    const val WING_TICKS = 3
    const val BUTTERFLY_TICKS_APART = 7
    val FlutterColumns = intArrayOf(0, 1, 2, 3, 3, 2, 1, 0)
    val FlutterRows = intArrayOf(0, 1, 2, 1, 0, -1, 0, 1)
    val Butterflies = listOf(
        Butterfly(across = 0.42f, down = 0.42f, wings = Material.GOLD),
        Butterfly(across = 0.62f, down = 0.72f, wings = Material.RED),
        Butterfly(across = 0.22f, down = 0.66f, wings = Material.PINK),
    )

    const val DUST = 24
    const val DUST_COLUMNS = 34
    const val DUST_KINDS = 3
    const val DUST_TICKS = 12
    const val DUST_LIT_TICKS = 9
    const val DUST_RISE_TICKS = 3
    const val DUST_SWAY_TICKS = 4
    const val DUST_SWAY = 3
    const val SUNLIT = "Sb"

    const val LOW_STEAM = 6
    const val STEAM = 8
    const val HIGH_STEAM = 11
    const val STEAM_TICKS = 3
    const val STEAM_SOLID = 0.7f
    val SteamWave = intArrayOf(0, 1, 1, 0, -1, -1)
}
