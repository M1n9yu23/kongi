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
            val frame = EffectTokens.WINDOW_FRAME
            return EffectArea(
                columns = window.left + frame until window.left + window.grid.width - 1,
                rows = window.top + frame until window.bottom - 1,
                ground = window.bottom - 1,
                isWindow = true,
            )
        }
    }
}

/**
 * Paints what is in the air of the scene on [canvas] over its finished pixels.
 *
 * Every particle's place follows from where [ArtRandom] put it and from the tick alone. Nothing is
 * remembered from one picture to the next, so any tick can be painted at any time and the same one
 * always looks the same.
 *
 * @param clearings the columns in which the front of the yard stays clear in fog.
 */
internal class EffectPainter(
    private val canvas: SceneCanvas,
    private val tables: SceneTables,
    private val fog: SceneMaterials,
    private val area: EffectArea,
    conditions: SceneConditions,
    private val steamSources: List<SteamSource> = emptyList(),
    private val clearings: List<IntRange> = emptyList(),
) {
    private val strength = conditions.strength
    private val hasSunbeam = area.isWindow && Sunbeam.isIn(conditions)

    // Fog changes the colours of what is there, so everything else goes over it.
    private val effects = conditions.effects.sortedBy { it != HouseEffect.Fog }

    private val rain by lazy { Rain() }
    private val flakes by lazy { scatter(ArtRandom(), EffectTokens.SNOWFLAKES) }
    private val petals by lazy { Drift(EffectTokens.FALLEN_PETALS) }
    private val leaves by lazy { Drift(EffectTokens.FALLEN_LEAVES) }
    private val fireflies by lazy {
        scatter(
            random = ArtRandom(),
            amount = EffectTokens.FIREFLIES,
            columns = EffectTokens.FIREFLY_SIDE until area.width - EffectTokens.FIREFLY_SIDE,
            rows = (area.height * EffectTokens.FIREFLY_CEILING).toInt() until
                area.height - EffectTokens.FIREFLY_FLOOR,
            traits = 0 until EffectTokens.FIREFLY_TICKS,
        )
    }
    private val dust by lazy {
        scatter(
            random = ArtRandom(),
            amount = EffectTokens.DUST,
            columns = 0 until canvas.width,
            rows = 0 until canvas.height,
            traits = 0 until EffectTokens.DUST_TICKS,
            pixels = canvas.width * canvas.height,
        )
    }

    private var pixels = IntArray(0)

    /** Where a piece that lies still has been painted, so that the next one does not cover it. */
    private val taken = BooleanArray(canvas.width * canvas.height)

    /**
     * Paints the effects as they are at [tick] on [pixels], the picture as
     * [SceneCanvas.toPixels] returns it.
     */
    fun drawOn(pixels: IntArray, tick: Int) {
        this.pixels = pixels
        val step = if (area.isWindow) tick / TICKS_PER_STEP_OUTSIDE else tick
        effects.forEach { effect ->
            when (effect) {
                HouseEffect.Butterflies -> drawButterflies(step)

                HouseEffect.Rain -> drawRain(step)

                HouseEffect.Snow -> drawSnow(step)

                HouseEffect.Fog -> drawFog(step)

                HouseEffect.Petals -> {
                    drawFallen(petals) { EffectArt.FallenPetal }
                    drawFalling(petals, step) { piece ->
                        val turn = step / EffectTokens.TURN_STEPS + piece
                        EffectArt.Petals[turn % EffectArt.Petals.size]
                    }
                }

                HouseEffect.FallingLeaves -> {
                    drawFallen(leaves, ::leaf)
                    drawFalling(leaves, step, ::leaf)
                }

                HouseEffect.Fireflies -> drawFireflies(step)

                HouseEffect.ShootingStars -> drawShootingStars(step)

                HouseEffect.SunDust -> if (hasSunbeam) drawDust(tick)

                HouseEffect.Steam -> drawSteam(tick)
            }
        }
    }

    private fun drawRain(step: Int) {
        val fall = area.height + EffectTokens.RAIN_MARGIN
        rain.drops.forEach { drop ->
            val speed = drop.trait
            val top = (drop.row + step * speed) % fall - EffectTokens.RAIN_MARGIN + 1
            val length = if (speed == EffectTokens.RainSpeeds.first) {
                EffectTokens.SHORT_DROP
            } else {
                EffectTokens.LONG_DROP
            }
            for (y in 0 until length) {
                val symbol = if (y < EffectTokens.DROP_TAIL) Material.FOG else Material.FOAM
                dot(drop.column, top + y, symbol)
            }
        }
        rain.splashes.forEach { splash ->
            when ((step + splash.trait) % EffectTokens.SPLASH_STEPS) {
                1 -> draw(EffectArt.Splash, splash.column, splash.row)
                2 -> draw(EffectArt.WideSplash, splash.column - 1, splash.row - 1)
            }
        }
    }

    private fun drawSnow(step: Int) = flakes.forEachIndexed { index, flake ->
        val isSmall = index % EffectTokens.FLAKE_KINDS == 0
        val sway = if ((step / EffectTokens.SWAY_STEPS + index) % 4 < 2) 1 else 0
        val left = (flake.column + sway) % area.width
        val top = (flake.row + step * if (isSmall) 1 else 2) % area.height
        val size = if (isSmall) 1 else 2
        for (y in 0 until size) {
            for (x in 0 until size) dot(left + x, top + y, Material.FOAM)
        }
    }

    /**
     * Hides everything down to a slowly rolling edge a little way into the yard behind fog, and
     * lets a few thin banks drift across.
     */
    private fun drawFog(step: Int) {
        val ground = area.ground - area.rows.first
        for (x in 0 until area.width) {
            val edge = ground + EffectTokens.FOG_DEPTH +
                EffectTokens.FOG_WAVE * sin((x + step) / EffectTokens.FOG_WAVE_LENGTH)
            val isClearing = clearings.any { area.columns.first + x in it }
            val last = if (isClearing) ground + EffectTokens.CLEARING_DEPTH else area.height - 1
            for (y in 0..minOf(last, ceil(edge).toInt() + EffectTokens.FOG_FADE)) {
                val isFoggy = y < edge ||
                    (y < edge + EffectTokens.FOG_HALF_FADE && (x + y) % 2 == 0) ||
                    (y < edge + EffectTokens.FOG_FADE && x % 2 == 0 && y % 2 == 0)
                if (isFoggy && isPainted(x, y)) {
                    val index = indexOf(x, y)
                    pixels[index] = fog.argbOf(symbolAt(x, y))
                }
            }
        }
        EffectTokens.FogBanks.forEach { drawFogBank(it, ground, step) }
    }

    private fun drawFogBank(bank: FogBank, ground: Int, step: Int) {
        val amount = EffectTokens.THINNEST_FOG + EffectTokens.FOG_STEP * strength.ordinal
        val color = fog.argbOf(bank.symbol)
        for (x in 0 until area.width) {
            val drift = x + step * bank.speed
            val middle = ground + bank.row +
                bank.wave * sin(drift / EffectTokens.BANK_WAVE_LENGTH + bank.seed)
            val swell = sin(drift / EffectTokens.BANK_LENGTH + bank.seed * EffectTokens.BANK_SHIFT)
            val thickness = bank.thickness *
                (EffectTokens.BANK_BASE + EffectTokens.BANK_SWELL * swell) * amount
            // Where the swell is lowest the bank breaks off.
            if (thickness < 0) continue
            val reach = thickness + EffectTokens.BANK_EDGE
            for (y in (middle - reach).toInt()..(middle + reach).toInt() + 1) {
                val distance = abs(y - middle) - thickness
                val isFoggy = (distance < 0 && bank.isDense) ||
                    (distance < 1 && (x + y).mod(2) == 0) ||
                    (distance < EffectTokens.BANK_EDGE && x % 2 == 0 && (y + x / 2).mod(2) == 0)
                if (isFoggy && isPainted(x, y)) pixels[indexOf(x, y)] = color
            }
        }
    }

    /** Paints what has already come down on the grass. It stays there. */
    private fun drawFallen(drift: Drift, art: (piece: Int) -> PixelGrid) {
        taken.fill(false)
        drift.fallen.forEachIndexed { index, piece ->
            val floor = symbolAt(piece.column, piece.row)
            val isGrass = floor == Material.GRASS || floor == Material.GRASS_TUFT
            if (isGrass && !taken[indexOf(piece.column, piece.row)]) {
                draw(art(index), piece.column, piece.row, takes = true)
            }
        }
    }

    /** Paints what the wind carries down and to the left, one gust after the other. */
    private fun drawFalling(drift: Drift, step: Int, art: (piece: Int) -> PixelGrid) {
        val fall = area.height + EffectTokens.FALLING_MARGIN
        drift.falling.forEachIndexed { index, piece ->
            val isInGust = (step / EffectTokens.GUST_STEPS + index) % 6 < 3
            val gust = if (isInGust) EffectTokens.GUST else 0
            draw(
                grid = art(index),
                left = (piece.column - step + gust).mod(area.width),
                top = (piece.row + step * piece.trait) % fall - EffectTokens.FALLING_MARGIN,
            )
        }
    }

    private fun leaf(piece: Int): PixelGrid =
        EffectArt.Leaves[EffectTokens.LeafKinds[piece % EffectTokens.LeafKinds.size]]

    private fun drawFireflies(step: Int) = fireflies.forEach { fly ->
        val age = (step + fly.trait) % EffectTokens.FIREFLY_TICKS
        if (age >= EffectTokens.FIREFLY_LIT_STEPS) return@forEach
        val rise = age / EffectTokens.FIREFLY_RISE_STEPS
        val aside = if (age < EffectTokens.FIREFLY_TURN) {
            age / EffectTokens.FIREFLY_ASIDE_STEPS
        } else {
            EffectTokens.FIREFLY_ASIDE_STEPS - rise
        }
        val left = fly.column + aside
        val top = fly.row - rise
        if (age in EffectTokens.FireflyBrightest) draw(EffectArt.Halo, left - 1, top - 1)
        draw(EffectArt.Firefly, left, top)
    }

    private fun drawShootingStars(step: Int) = repeat(strength.ordinal + 1) { star ->
        val age = (step + star * EffectTokens.STAR_STEPS_APART) % EffectTokens.STAR_STEPS
        if (age >= EffectTokens.STAR_LIFE) return@repeat
        val column = (area.width * EffectTokens.STAR_START).toInt() -
            star * EffectTokens.STAR_COLUMNS_APART - age * EffectTokens.STAR_COLUMNS_PER_STEP
        val row = EffectTokens.STAR_START_ROW + star * EffectTokens.STAR_ROWS_APART +
            age * EffectTokens.STAR_ROWS_PER_STEP
        for (behind in EffectTokens.StarTail) {
            val above = row - behind / 2
            // The far end of the tail breaks up into dots.
            if (behind < EffectTokens.STAR_SOLID || behind % 2 == 0) {
                val isBright = behind < EffectTokens.STAR_BRIGHT
                dot(column + behind, above, if (isBright) Material.STARLIGHT else Material.GOLD)
            }
            if (behind < EffectTokens.STAR_THICK) {
                dot(column + behind, above + 1, Material.STARLIGHT)
            }
        }
        draw(EffectArt.StarHead, column - 1, row - 1)
    }

    private fun drawButterflies(step: Int) =
        EffectTokens.Butterflies.forEachIndexed { index, butterfly ->
            val time = step + index * EffectTokens.BUTTERFLY_STEPS_APART
            val across = EffectTokens.FlutterColumns
            val up = EffectTokens.FlutterRows
            val frame = time / EffectTokens.WING_STEPS % EffectArt.Butterfly.size
            draw(
                grid = EffectArt.Butterfly[frame],
                left = (area.width * butterfly.across).toInt() +
                    across[time / EffectTokens.WING_STEPS % across.size],
                top = (area.height * butterfly.down).toInt() - up[time / 2 % up.size],
                wings = butterfly.wings,
            )
        }

    /** Paints dust that rises slowly and shows only where the sunbeam lights it. */
    private fun drawDust(tick: Int) {
        taken.fill(false)
        dust.forEachIndexed { index, speck ->
            val isLit = (tick + speck.trait) % EffectTokens.DUST_TICKS < EffectTokens.DUST_LIT_TICKS
            if (!isLit) return@forEachIndexed
            val sway = (tick / EffectTokens.DUST_SWAY_TICKS + speck.trait) % EffectTokens.DUST_SWAY
            val column = canvas.columns.first + speck.column + sway
            val row = canvas.rows.first +
                (speck.row - tick / EffectTokens.DUST_RISE_TICKS).mod(canvas.height)
            if (!isOnCanvas(column, row) ||
                taken[canvas.indexOf(column, row)]
            ) {
                return@forEachIndexed
            }
            if (canvas[column, row] !in EffectTokens.SUNLIT) return@forEachIndexed
            val size = if (index % EffectTokens.DUST_KINDS == 0) 2 else 1
            for (y in 0 until size) {
                for (x in 0 until size) {
                    if (!isOnCanvas(column + x, row + y)) continue
                    paintFoam(column + x, row + y)
                    taken[canvas.indexOf(column + x, row + y)] = true
                }
            }
        }
    }

    private fun drawSteam(tick: Int) {
        val step = tick / EffectTokens.STEAM_TICKS
        val wave = EffectTokens.SteamWave
        steamSources.forEach { source ->
            for (strand in intArrayOf(0, SteamSource.STRANDS_APART)) {
                for (y in 0 until EffectTokens.STEAM) {
                    // It breaks up near the top.
                    if (y >= EffectTokens.STEAM * EffectTokens.STEAM_SOLID && y % 2 != 0) continue
                    val column =
                        source.column + strand + wave[((y + step) / 2 + strand) % wave.size]
                    if (isOnCanvas(column, source.row - y)) paintFoam(column, source.row - y)
                }
            }
        }
    }

    /**
     * Places as many particles as fill [pixels] as densely as [amount] fill the usual scene, each
     * with one of [traits] of its own.
     */
    private fun scatter(
        random: ArtRandom,
        amount: Int,
        columns: IntRange = 0 until area.width,
        rows: IntRange = 0 until area.height,
        traits: IntRange? = null,
        pixels: Int = area.width * area.height,
    ): List<Particle> {
        val count = (amount * pixels / EffectTokens.USUAL_PIXELS * strength.amount).toInt() + 1
        return List(count) {
            Particle(
                column = random.nextIn(columns),
                row = random.nextIn(rows),
                trait = if (traits == null) 0 else random.nextIn(traits),
            )
        }
    }

    // Columns and rows below are counted from the top left corner of the area.

    private fun draw(
        grid: PixelGrid,
        left: Int,
        top: Int,
        wings: Char = Material.WING,
        takes: Boolean = false,
    ) {
        for (y in 0 until grid.height) {
            for (x in 0 until grid.width) {
                val symbol = grid[x, y]
                if (symbol == PixelGrid.TRANSPARENT || !isPainted(left + x, top + y)) continue
                dot(left + x, top + y, if (symbol == Material.WING) wings else symbol)
                if (takes) taken[indexOf(left + x, top + y)] = true
            }
        }
    }

    private fun dot(x: Int, y: Int, symbol: Char) {
        if (!isPainted(x, y)) return
        val column = area.columns.first + x
        val row = area.rows.first + y
        pixels[canvas.indexOf(column, row)] = canvas.argbAt(column, row, symbol, tables)
    }

    private fun symbolAt(x: Int, y: Int): Char = canvas[area.columns.first + x, area.rows.first + y]

    private fun indexOf(x: Int, y: Int): Int =
        canvas.indexOf(area.columns.first + x, area.rows.first + y)

    /** Whether effects that fill the area show at this pixel. */
    private fun isPainted(x: Int, y: Int): Boolean {
        val column = area.columns.first + x
        val row = area.rows.first + y
        return column in area.columns && row in area.rows && isOnCanvas(column, row) &&
            (!area.isWindow || canvas.isOutside(column, row))
    }

    private fun isOnCanvas(column: Int, row: Int): Boolean =
        column in canvas.columns && row in canvas.rows

    private fun paintFoam(column: Int, row: Int) {
        pixels[canvas.indexOf(column, row)] =
            canvas.argbAt(column, row, Material.FOAM, tables)
    }

    /** Rows of the ground that something may lie on, at least [margin] away from its edges. */
    private fun groundRows(margin: Int, bottomMargin: Int): IntRange =
        area.ground - area.rows.first + margin until area.height - bottomMargin

    /** What comes down in the rain. A drop's trait is its speed, a splash's how far it has got. */
    private inner class Rain {
        private val random = ArtRandom()
        val drops = scatter(random, EffectTokens.RAINDROPS, traits = EffectTokens.RainSpeeds)
        val splashes = if (area.isWindow) {
            emptyList()
        } else {
            scatter(
                random = random,
                amount = EffectTokens.SPLASHES,
                rows = groundRows(margin = 2, bottomMargin = 0),
                traits = 0 until EffectTokens.SPLASH_STEPS,
            )
        }
    }

    /** What lies on the grass and what is still coming down. The trait of the latter is its speed. */
    private inner class Drift(fallenAmount: Int) {
        private val random = ArtRandom()
        val fallen = if (area.isWindow) {
            emptyList()
        } else {
            val margin = EffectTokens.FALLEN_MARGIN
            scatter(random, fallenAmount, rows = groundRows(margin, margin))
        }
        val falling =
            scatter(random, EffectTokens.FALLING_PIECES, traits = EffectTokens.FallingSpeeds)
    }
}

private val EffectStrength.amount: Double
    get() = when (this) {
        EffectStrength.Light -> 0.5
        EffectStrength.Normal -> 1.0
        EffectStrength.Strong -> 1.8
    }

/** Something small in the air. What [trait] means depends on the effect. */
private class Particle(val column: Int, val row: Int, val trait: Int)

/** A band of fog [row] rows below the start of the ground that drifts by [speed] columns a step. */
private class FogBank(
    val row: Int,
    val wave: Int,
    val thickness: Int,
    val speed: Double,
    val seed: Int,
    val symbol: Char,
) {
    /** Far banks are solid in the middle. The near ones let the yard show through. */
    val isDense: Boolean get() = symbol == Material.FAR_HILL
}

/** A butterfly that flutters around a point given as shares of the area's width and height. */
private class Butterfly(val across: Double, val down: Double, val wings: Char)

private object EffectTokens {
    /** The scene the amounts below are meant for, in pixels. */
    const val USUAL_PIXELS = 10_800.0

    /** Pixels of the window's frame above and to the left of the area effects fill. */
    const val WINDOW_FRAME = 2

    const val RAINDROPS = 60
    val RainSpeeds = 7..9
    const val RAIN_MARGIN = 8
    const val SHORT_DROP = 5
    const val LONG_DROP = 7
    const val DROP_TAIL = 3
    const val SPLASHES = 16
    const val SPLASH_STEPS = 5

    const val SNOWFLAKES = 60
    const val FLAKE_KINDS = 3
    const val SWAY_STEPS = 3

    const val FOG_DEPTH = 12
    const val FOG_FADE = 9
    const val FOG_HALF_FADE = 5
    const val FOG_WAVE = 1.5
    const val FOG_WAVE_LENGTH = 13.0
    const val CLEARING_DEPTH = 10
    const val THINNEST_FOG = 0.8
    const val FOG_STEP = 0.2
    const val BANK_WAVE_LENGTH = 23.0
    const val BANK_LENGTH = 26.0
    const val BANK_SHIFT = 1.7
    const val BANK_BASE = 0.4
    const val BANK_SWELL = 0.9
    const val BANK_EDGE = 5
    val FogBanks = listOf(
        FogBank(-50, wave = 3, thickness = 3, speed = 0.5, seed = 1, Material.FAR_HILL),
        FogBank(-37, wave = 3, thickness = 4, speed = -0.5, seed = 2, Material.FAR_HILL),
        FogBank(-4, wave = 3, thickness = 3, speed = 0.5, seed = 3, Material.FOG),
        FogBank(38, wave = 2, thickness = 2, speed = -0.5, seed = 1, Material.FOG),
    )

    const val FALLEN_PETALS = 26
    const val FALLEN_LEAVES = 13
    const val FALLEN_MARGIN = 3
    const val FALLING_PIECES = 26
    val FallingSpeeds = 1..2
    const val FALLING_MARGIN = 4
    const val GUST_STEPS = 3
    const val GUST = 3
    const val TURN_STEPS = 4

    /** Which of the leaves come down one after the other. */
    val LeafKinds = intArrayOf(0, 1, 2, 1)

    const val FIREFLIES = 20
    const val FIREFLY_CEILING = 0.3
    const val FIREFLY_SIDE = 4
    const val FIREFLY_FLOOR = 6
    const val FIREFLY_TICKS = 18
    const val FIREFLY_LIT_STEPS = 14
    const val FIREFLY_RISE_STEPS = 5
    const val FIREFLY_ASIDE_STEPS = 4
    const val FIREFLY_TURN = 9
    val FireflyBrightest = 3..10

    const val STAR_STEPS = 26
    const val STAR_LIFE = 11
    const val STAR_STEPS_APART = 11
    const val STAR_COLUMNS_APART = 30
    const val STAR_ROWS_APART = 8
    const val STAR_START = 0.74
    const val STAR_START_ROW = 6
    const val STAR_COLUMNS_PER_STEP = 5
    const val STAR_ROWS_PER_STEP = 3
    val StarTail = 2..25
    const val STAR_THICK = 6
    const val STAR_BRIGHT = 9
    const val STAR_SOLID = 12

    const val WING_STEPS = 3
    const val BUTTERFLY_STEPS_APART = 7
    val FlutterColumns = intArrayOf(0, 1, 2, 3, 3, 2, 1, 0)
    val FlutterRows = intArrayOf(0, 1, 2, 1, 0, -1, 0, 1)
    val Butterflies = listOf(
        Butterfly(across = 0.42, down = 0.42, wings = Material.GOLD),
        Butterfly(across = 0.62, down = 0.8, wings = Material.RED),
    )

    const val DUST = 40
    const val DUST_KINDS = 3
    const val DUST_TICKS = 12
    const val DUST_LIT_TICKS = 9
    const val DUST_RISE_TICKS = 3
    const val DUST_SWAY_TICKS = 4
    const val DUST_SWAY = 3
    const val SUNLIT = "Sb"

    const val STEAM = 8
    const val STEAM_TICKS = 3
    const val STEAM_SOLID = 0.7
    val SteamWave = intArrayOf(0, 1, 1, 0, -1, -1)
}
