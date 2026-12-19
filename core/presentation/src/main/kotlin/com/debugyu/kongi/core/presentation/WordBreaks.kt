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

package com.debugyu.kongi.core.presentation

/**
 * Returns this text with a word joiner (U+2060) between every Hangul syllable and the character
 * next to it, so that a line can break only at the spaces between Korean words.
 *
 * Android views break Korean between any two syllables, which at large font sizes can leave half a
 * word on the next line ("지 / 켰어요"). Compose screens avoid that with the phrase line break
 * style, but surfaces drawn by another process from views, such as a home screen widget or a watch
 * tile, cannot set it. The joiner is invisible and screen readers skip it. Text without Hangul is
 * returned unchanged.
 */
fun String.breakOnlyBetweenWords(): String {
    if (none { it.isHangulSyllable() }) return this
    return buildString(length * 2) {
        this@breakOnlyBetweenWords.forEachIndexed { index, char ->
            if (index > 0) {
                val previous = this@breakOnlyBetweenWords[index - 1]
                val joins = (previous.isHangulSyllable() && !char.isWhitespace()) ||
                    (char.isHangulSyllable() && !previous.isWhitespace())
                if (joins) append(WORD_JOINER)
            }
            append(char)
        }
    }
}

private fun Char.isHangulSyllable(): Boolean = this in HANGUL_SYLLABLES

private val HANGUL_SYLLABLES = '\uAC00'..'\uD7A3'
private const val WORD_JOINER = '\u2060'
