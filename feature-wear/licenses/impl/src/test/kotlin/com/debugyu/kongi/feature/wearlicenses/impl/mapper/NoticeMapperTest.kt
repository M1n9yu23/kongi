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

package com.debugyu.kongi.feature.wearlicenses.impl.mapper

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import com.debugyu.kongi.core.licenses.OpenSourceLicense
import org.junit.jupiter.api.Test

internal class NoticeMapperTest {

    @Test
    fun reflowParagraphs_oneLinePerParagraph_keepsEachParagraph() {
        val text = "Apache License\nVersion 2.0, January 2004\n\n1. Definitions.\n\n" +
            "\"License\" shall mean the terms."

        assertThat(reflowParagraphs(text)).containsExactly(
            "Apache License Version 2.0, January 2004",
            "1. Definitions.",
            "\"License\" shall mean the terms.",
        )
    }

    @Test
    fun reflowParagraphs_wrappedLines_joinsThemWithASpace() {
        val text = "The goals of the Open Font License (OFL) are to stimulate\n" +
            "  worldwide development of collaborative font projects.\n"

        assertThat(reflowParagraphs(text)).containsExactly(
            "The goals of the Open Font License (OFL) are to stimulate worldwide development " +
                "of collaborative font projects.",
        )
    }

    @Test
    fun reflowParagraphs_capitalLine_staysItsOwnParagraph() {
        val text = "PREAMBLE\nThe goals of the OFL\nare these."

        assertThat(reflowParagraphs(text))
            .containsExactly("PREAMBLE", "The goals of the OFL are these.")
    }

    @Test
    fun reflowParagraphs_ruleLines_areDropped() {
        val text = "-----\nSIL OPEN FONT LICENSE Version 1.1\n=====\n\nPREAMBLE"

        assertThat(reflowParagraphs(text))
            .containsExactly("SIL OPEN FONT LICENSE Version 1.1", "PREAMBLE")
    }

    @Test
    fun reflowParagraphs_windowsLineEndingsAndBlankRuns_makeNoEmptyParagraph() {
        val text = "\r\nFirst line\r\nsecond line\r\n\r\n\r\n   \r\nNext one\r\n"

        assertThat(reflowParagraphs(text)).containsExactly("First line second line", "Next one")
    }

    @Test
    fun reflowParagraphs_koreanLine_isNotAHeading() {
        assertThat(reflowParagraphs("저작권 고지\n아래와 같아요")).containsExactly("저작권 고지 아래와 같아요")
    }

    @Test
    fun toUi_noText_hasNoParagraphsAndKeepsTheAddress() {
        val license = OpenSourceLicense("ASDKL", text = null, url = "https://example.com/terms")

        val ui = license.toUi()

        assertThat(ui.paragraphs).isEmpty()
        assertThat(ui.url).isEqualTo("https://example.com/terms")
    }
}
