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

package com.debugyu.kongi.feature.postcard.impl.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.core.pixelart.PixelScale
import com.debugyu.kongi.domain.habit.model.HabitIcon
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.domain.postcard.model.PostcardPlace
import com.debugyu.kongi.domain.postcard.model.Season
import com.debugyu.kongi.feature.postcard.impl.R
import com.debugyu.kongi.feature.postcard.impl.model.KeptHabitUi
import com.debugyu.kongi.feature.postcard.impl.model.PostcardUi
import com.debugyu.kongi.feature.postcard.impl.model.nameRes
import com.debugyu.kongi.feature.postcard.impl.model.sceneRes
import com.debugyu.kongi.ui.postcard.PostcardPicture
import com.debugyu.kongi.ui.postcard.PostcardPictureDefaults
import java.time.LocalDate
import kotlin.math.abs

/**
 * A postcard, showing its picture, or the letter on its back when [isTurnedOver]. A change of side
 * turns it: it narrows to its edge and widens again with the other side up, at once on a device with
 * animations off. Tapping it calls [onTurn]; screen readers use the button under it instead, and are
 * told which side came up.
 *
 * Its art pixels are [artPixelSize] or smaller, so that the front stays within the width it is given
 * and [maxHeight]. The back is as high as the front at least, and higher where the letter and the
 * habits need it. A postcard is paper, so it looks the same in the dark theme.
 */
@Composable
internal fun PostcardCard(
    postcard: PostcardUi,
    kongiName: String,
    isTurnedOver: Boolean,
    onTurn: () -> Unit,
    artPixelSize: Dp,
    maxHeight: Dp,
    modifier: Modifier = Modifier,
) {
    val motion = AppTheme.motion
    val turn by animateFloatAsState(
        targetValue = if (isTurnedOver) 1f else 0f,
        animationSpec = tween(durationMillis = motion.transition, easing = motion.easing),
        label = "postcard turn",
    )
    val isBackUp by remember { derivedStateOf { turn > EDGE_ON } }
    val currentOnTurn by rememberUpdatedState(onTurn)
    val side = stringResource(if (isBackUp) R.string.postcard_back else R.string.postcard_front)
    val density = LocalDensity.current
    val unit = AppTheme.spacing.uiPixel
    BoxWithConstraints(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.TopCenter,
    ) {
        val available = maxWidth
        val front = remember(available, maxHeight, artPixelSize, unit, density) {
            FrontSize.within(available, maxHeight, artPixelSize, unit, density)
        }
        Box(
            modifier = Modifier
                .graphicsLayer { scaleX = abs(1f - turn / EDGE_ON) }
                .pointerInput(Unit) { detectTapGestures { currentOnTurn() } }
                .semantics { paneTitle = side },
        ) {
            if (isBackUp) {
                // The colours of the light theme are the colours of paper and ink.
                AppTheme(darkTheme = false) {
                    PostcardBack(
                        postcard = postcard,
                        kongiName = kongiName,
                        modifier = Modifier
                            .width(maxOf(front.width, minOf(available, CardTokens.BackMinWidth)))
                            .heightIn(min = front.height)
                            .testTag(PostcardCardTags.IMG_BACK),
                    )
                }
            } else {
                PostcardFront(postcard, front, Modifier.testTag(PostcardCardTags.IMG_FRONT))
            }
        }
    }
}

@Composable
private fun PostcardFront(postcard: PostcardUi, size: FrontSize, modifier: Modifier = Modifier) {
    val paper = AppTheme.artColors.fur
    val ink = AppTheme.artColors.ink
    val unit = AppTheme.spacing.uiPixel
    Box(
        modifier = modifier
            .size(size.width, size.height)
            .drawBehind {
                val unitPx = PixelScale.unitPx(unit, this).toFloat()
                fillInset(ink, inset = 0f)
                fillInset(paper, inset = unitPx)
                fillInset(ink, inset = (CardTokens.FRAME_UNITS - 1) * unitPx)
            }
            .padding(size.frame),
    ) {
        PostcardPicture(
            place = postcard.place,
            season = postcard.season,
            stage = postcard.stage,
            artPixelSize = size.artPixel,
            contentDescription = stringResource(
                R.string.postcard_picture,
                stringResource(postcard.place.nameRes),
                stringResource(postcard.place.sceneRes(postcard.season)),
            ),
        )
    }
}

private fun DrawScope.fillInset(color: Color, inset: Float) = drawRect(
    color = color,
    topLeft = Offset(inset, inset),
    size = Size(size.width - 2 * inset, size.height - 2 * inset),
)

/** The front of a postcard on this screen: everything in it is a whole number of device pixels. */
private data class FrontSize(val width: Dp, val height: Dp, val frame: Dp, val artPixel: Dp) {
    companion object {
        /**
         * Returns the largest front with art pixels of [artPixelSize] or less, and a frame of
         * [unit]s, within [maxWidth] and [maxHeight].
         */
        fun within(
            maxWidth: Dp,
            maxHeight: Dp,
            artPixelSize: Dp,
            unit: Dp,
            density: Density,
        ): FrontSize = with(density) {
            val framePx = CardTokens.FRAME_UNITS * PixelScale.unitPx(unit, this)
            val scale = PixelScale.fit(
                artWidth = PostcardPictureDefaults.WIDTH,
                artHeight = PostcardPictureDefaults.HEIGHT,
                preferred = PixelScale.unitPx(artPixelSize, this),
                maxWidth = maxWidth.roundToPx() - 2 * framePx,
                maxHeight = maxHeight.roundToPx() - 2 * framePx,
            )
            FrontSize(
                width = (PostcardPictureDefaults.WIDTH * scale + 2 * framePx).toDp(),
                height = (PostcardPictureDefaults.HEIGHT * scale + 2 * framePx).toDp(),
                frame = framePx.toDp(),
                artPixel = scale.toDp(),
            )
        }
    }
}

/** Tags tests find the sides of a postcard by. */
internal object PostcardCardTags {
    const val IMG_FRONT = "img_postcard_front"
    const val IMG_BACK = "img_postcard_back"
}

/** How far through a turn the postcard is seen edge on, and the other side comes up. */
private const val EDGE_ON = 0.5f

private object CardTokens {
    /** From the edge of the front to its picture: a line, the paper, and a line, in UI pixels. */
    const val FRAME_UNITS = 6

    /** Room for the place beside the stamp, where the front is narrower than that. */
    val BackMinWidth = 320.dp
}

@Composable
private fun PostcardCardPreview(isTurnedOver: Boolean) {
    AppTheme {
        PostcardCard(
            postcard = PostcardUi(
                firstDay = LocalDate.of(2026, 12, 14),
                lastDay = LocalDate.of(2026, 12, 20),
                place = PostcardPlace.SnowyVillage,
                season = Season.Winter,
                stage = KongiStage.Little,
                habits = listOf(
                    KeptHabitUi("책 읽기", HabitIcon.BOOK, 5),
                    KeptHabitUi("스트레칭", HabitIcon.STRETCH, 4),
                ),
            ),
            kongiName = "콩이",
            isTurnedOver = isTurnedOver,
            onTurn = {},
            artPixelSize = 4.dp,
            maxHeight = 600.dp,
        )
    }
}

@Preview(name = "Front")
@Composable
private fun PostcardFrontPreview() = PostcardCardPreview(isTurnedOver = false)

@Preview(name = "Back")
@Composable
private fun PostcardBackPreview() = PostcardCardPreview(isTurnedOver = true)
