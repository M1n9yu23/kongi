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

package com.debugyu.kongi.feature.licenses.impl

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.debugyu.kongi.core.designsystem.testing.ScreenshotDevice
import com.debugyu.kongi.core.designsystem.testing.captureScreen
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.feature.licenses.impl.model.LicenseUi
import com.debugyu.kongi.feature.licenses.impl.model.OpenSourceNoticeUi
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The open source notices, in Korean unless the test says otherwise. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [ScreenshotDevice.SDK], qualifiers = "ko-${ScreenshotDevice.QUALIFIERS}")
class LicensesScreenScreenshotTest {
    @get:Rule val composeRule = createComposeRule()

    private fun capture(state: LicensesState) = composeRule.captureScreen {
        AppTheme {
            Surface(modifier = Modifier.fillMaxSize(), color = AppTheme.colorScheme.background) {
                LicensesScreen(state = state, onAction = {})
            }
        }
    }

    @Test fun list_light_showsOneOpen() = capture(LIST)

    @Test
    @Config(qualifiers = "+night")
    fun list_night_showsOneOpen() = capture(LIST)

    @Test
    @Config(fontScale = ScreenshotDevice.LARGE_FONT_SCALE)
    fun list_largeFont_wrapsWithoutClipping() = capture(LIST)

    @Test fun textMissing_pointsToTheAddress() = capture(
        LIST.copy(expandedId = KOTLIN.id),
    )

    @Test fun loadFailed_saysWhatToDo() = capture(
        LicensesState(content = LicensesContent.LOAD_FAILED),
    )

    private companion object {
        val APACHE = LicenseUi(
            name = "Apache License 2.0",
            text =
                "Apache License\nVersion 2.0, January 2004\nhttp://www.apache.org/licenses/\n\n" +
                    "TERMS AND CONDITIONS FOR USE, REPRODUCTION, AND DISTRIBUTION",
            url = "https://www.apache.org/licenses/LICENSE-2.0",
        )
        val ACTIVITY = OpenSourceNoticeUi(
            id = "androidx.activity:activity",
            name = "Activity",
            version = "1.13.0",
            licenses = listOf(APACHE),
        )
        val GALMURI = OpenSourceNoticeUi(
            id = "quiple:galmuri",
            name = "Galmuri11",
            version = "2.40.4",
            licenses = listOf(
                LicenseUi(
                    name = "SIL Open Font License 1.1",
                    text = "Copyright (c) 2019–2025 Lee Minseo (quiple@quiple.dev)\n\n" +
                        "This font software is licensed under the SIL Open Font License, Version 1.1.",
                    url = "https://openfontlicense.org",
                ),
            ),
        )
        val KOTLIN = OpenSourceNoticeUi(
            id = "org.jetbrains.kotlinx:kotlinx-coroutines-core",
            name = "kotlinx-coroutines-core",
            version = "1.11.0",
            licenses = listOf(APACHE.copy(text = null)),
        )
        val LIST = LicensesState(
            content = LicensesContent.READY,
            notices = listOf(ACTIVITY, GALMURI, KOTLIN),
            expandedId = GALMURI.id,
        )
    }
}
