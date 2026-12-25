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

package com.debugyu.kongi.ui.pet

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * A [BambooLeaf] and a number of [leaves] in [style], read out as [description], which says that
 * they are the user's to spend unless the caller has something else to say about them.
 */
@Composable
fun LeafCount(
    leaves: Int,
    style: TextStyle,
    artPixelSize: Dp,
    onDark: Boolean,
    modifier: Modifier = Modifier,
    description: String = pluralStringResource(R.plurals.pet_leaves_description, leaves, leaves),
) {
    Row(
        modifier = modifier.clearAndSetSemantics { contentDescription = description },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(artPixelSize * LeafCountTokens.GAP_PIXELS),
    ) {
        BambooLeaf(artPixelSize = artPixelSize, onDark = onDark)
        BasicText(text = stringResource(R.string.pet_leaves, leaves), style = style)
    }
}

private object LeafCountTokens {
    /** Between the leaf and the number, in the leaf's art pixels, so that it goes with its size. */
    const val GAP_PIXELS = 2.3f
}

@Preview(showBackground = true)
@Composable
private fun LeafCountPreview() {
    LeafCount(leaves = 128, style = TextStyle.Default, artPixelSize = 3.dp, onDark = false)
}
