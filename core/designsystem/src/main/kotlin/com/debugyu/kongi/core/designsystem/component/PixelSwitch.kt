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

package com.debugyu.kongi.core.designsystem.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Surface
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.debugyu.kongi.core.designsystem.R
import com.debugyu.kongi.core.designsystem.interaction.PixelIndication
import com.debugyu.kongi.core.designsystem.interaction.rememberHapticToggle
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.core.pixelart.PixelScale
import com.debugyu.kongi.core.pixelart.SteppedFrame
import com.debugyu.kongi.core.pixelart.drawRects
import kotlin.math.roundToInt

/**
 * An on/off setting that applies at once, such as a reminder. A square knob sits on the left when
 * off and on the right, over the primary colour, when on; the position tells the state, not only
 * the colour.
 *
 * The knob glides across in the theme's easing and jumps when system animations are off. Plays the
 * toggle on or toggle off haptic for the new value.
 *
 * A switch needs a label, so usually the whole setting row toggles with `Modifier.toggleable` and
 * `Role.Switch`, and passes a null [onCheckedChange]: the switch then only draws, and the row owns
 * the touch target, the semantics and the haptic. With a callback, the switch takes at least a
 * 48 dp touch target itself and is announced as a switch that says its new state when it changes;
 * a row that toggles instead gives the same [switchStateDescription], as [PixelSwitchRow] does.
 * Greyed out and not toggleable when [enabled] is false.
 */
@Composable
fun PixelSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val scheme = AppTheme.colorScheme
    val motion = AppTheme.motion
    val shape = AppTheme.shapes.control
    val toggle = rememberHapticToggle(onCheckedChange ?: {})
    val interactionSource = remember { MutableInteractionSource() }
    val stateDescription = switchStateDescription(checked)
    val interaction = if (onCheckedChange != null) {
        Modifier
            .minimumInteractiveComponentSize()
            .semantics { this.stateDescription = stateDescription }
            .toggleable(
                value = checked,
                interactionSource = interactionSource,
                indication = PixelIndication(shape = shape, focusColor = scheme.secondary),
                enabled = enabled,
                role = Role.Switch,
                onValueChange = toggle,
            )
    } else {
        Modifier
    }
    val position = animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = tween(durationMillis = motion.transition, easing = motion.easing),
        label = "switchKnob",
    )
    // Disabled, the knob keeps a readable colour so its position still tells on from off.
    val frame = if (enabled) scheme.outline else scheme.outlineVariant
    val track = when {
        !enabled -> scheme.surface
        checked -> scheme.primary
        else -> scheme.surfaceContainerHighest
    }
    val knob = when {
        !enabled -> scheme.onSurfaceVariant
        checked -> scheme.onPrimary
        else -> scheme.onSurfaceVariant
    }
    Box(
        modifier = modifier
            .then(interaction)
            .pixelSize(SwitchTokens.WIDTH_UNITS, SwitchTokens.HEIGHT_UNITS, shape.unit)
            .drawWithCache {
                val unitPx = PixelScale.unitPx(shape.unit, this)
                val u = unitPx.toFloat()
                val border = SteppedFrame.border(size, shape.steps, unitPx)
                val inside = SteppedFrame.inside(size, shape.steps, unitPx)
                val knobSide = SwitchTokens.KNOB_UNITS * u
                val knobRects = SteppedFrame.fill(Size(knobSide, knobSide), shape.steps, unitPx)
                onDrawBehind {
                    drawRects(inside, track)
                    drawRects(border, frame)
                    translate(
                        left = switchKnobLeftPx(position.value, unitPx).toFloat(),
                        top = SwitchTokens.KNOB_INSET_UNITS * u,
                    ) {
                        drawRects(knobRects, knob)
                    }
                }
            },
    )
}

/**
 * Returns "On" or "Off" for [checked], to set as the state description of whatever toggles a
 * switch.
 *
 * With `Role.Switch` alone, a screen reader still reads "On" or "Off" on focus, but TalkBack says
 * nothing when the switch flips after a double tap. A state description set by the app is
 * announced when it changes, the way a platform `Switch` says its new state.
 */
@Composable
internal fun switchStateDescription(checked: Boolean): String =
    stringResource(if (checked) R.string.switch_state_on else R.string.switch_state_off)

/**
 * Returns the knob's left edge in device pixels for [position], from 0 (off) to 1 (on), with UI
 * pixels of [unitPx]. Always a whole device pixel, so the knob's edges stay sharp as it moves.
 */
internal fun switchKnobLeftPx(position: Float, unitPx: Int): Int =
    SwitchTokens.KNOB_INSET_UNITS * unitPx +
        (position.coerceIn(0f, 1f) * SwitchTokens.KNOB_TRAVEL_UNITS * unitPx).roundToInt()

internal object SwitchTokens {
    /** The track, border included. */
    const val WIDTH_UNITS = 20
    const val HEIGHT_UNITS = 12

    /** The knob is square, with one UI pixel of track between it and the border. */
    const val KNOB_UNITS = 8
    const val KNOB_INSET_UNITS = 2
    const val KNOB_TRAVEL_UNITS = WIDTH_UNITS - 2 * KNOB_INSET_UNITS - KNOB_UNITS
}

@Composable
private fun PixelSwitchPreview(darkTheme: Boolean) {
    AppTheme(darkTheme = darkTheme) {
        Surface {
            Row(
                modifier = Modifier.padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                PixelSwitch(checked = false, onCheckedChange = {})
                PixelSwitch(checked = true, onCheckedChange = {})
                PixelSwitch(checked = false, onCheckedChange = {}, enabled = false)
                PixelSwitch(checked = true, onCheckedChange = {}, enabled = false)
            }
        }
    }
}

@Preview(name = "Light")
@Composable
private fun PixelSwitchLightPreview() = PixelSwitchPreview(darkTheme = false)

@Preview(name = "Dark")
@Composable
private fun PixelSwitchDarkPreview() = PixelSwitchPreview(darkTheme = true)
