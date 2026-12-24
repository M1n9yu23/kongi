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

import com.debugyu.kongi.core.licenses.OpenSourceLicense
import com.debugyu.kongi.core.licenses.OpenSourceNotice
import com.debugyu.kongi.feature.wearlicenses.impl.model.WearLicenseUi
import com.debugyu.kongi.feature.wearlicenses.impl.model.WearNoticeUi

internal fun OpenSourceNotice.toListItem() = WearNoticeUi(id = id, name = name, version = version)

internal fun OpenSourceLicense.toUi() = WearLicenseUi(
    name = name,
    paragraphs = text?.let(::reflowParagraphs).orEmpty(),
    url = url,
)

/**
 * Splits a license text into paragraphs for a screen about 25 characters wide.
 *
 * Some texts, such as the pixel font's, are wrapped at about 72 characters; kept as they are,
 * each of those lines would wrap again on the watch and leave a short ragged tail. So lines are
 * joined within a paragraph, and paragraphs end at blank lines. A line in capitals stays its own
 * paragraph, as it is a heading, and a line made only of dashes or equals signs is dropped: it
 * only underlines a heading and would wrap into rows of dashes.
 */
internal fun reflowParagraphs(text: String): List<String> = buildList {
    val paragraph = StringBuilder()
    fun endParagraph() {
        if (paragraph.isNotEmpty()) add(paragraph.toString())
        paragraph.clear()
    }
    text.lineSequence().map(String::trim).forEach { line ->
        when {
            line.isEmpty() -> endParagraph()

            line.isRule() -> endParagraph()

            line.isHeading() -> {
                endParagraph()
                add(line)
            }

            else -> {
                if (paragraph.isNotEmpty()) paragraph.append(' ')
                paragraph.append(line)
            }
        }
    }
    endParagraph()
}

private fun String.isRule() = all { it == '-' || it == '=' }

private fun String.isHeading() = any(Char::isUpperCase) && none(Char::isLowerCase)
