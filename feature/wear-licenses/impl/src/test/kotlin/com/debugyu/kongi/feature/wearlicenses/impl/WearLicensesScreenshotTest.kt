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

package com.debugyu.kongi.feature.wearlicenses.impl

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.wear.compose.material3.AppScaffold
import com.debugyu.kongi.core.designsystem.testing.captureScreen
import com.debugyu.kongi.core.designsystemwear.theme.WearAppTheme
import com.debugyu.kongi.feature.wearlicenses.impl.licenselist.WearLicenseListContent
import com.debugyu.kongi.feature.wearlicenses.impl.licenselist.WearLicenseListScreen
import com.debugyu.kongi.feature.wearlicenses.impl.licenselist.WearLicenseListState
import com.debugyu.kongi.feature.wearlicenses.impl.licensetext.WearLicenseTextContent
import com.debugyu.kongi.feature.wearlicenses.impl.licensetext.WearLicenseTextScreen
import com.debugyu.kongi.feature.wearlicenses.impl.licensetext.WearLicenseTextState
import com.debugyu.kongi.feature.wearlicenses.impl.model.WearLicenseUi
import com.debugyu.kongi.feature.wearlicenses.impl.model.WearNoticeUi
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The watch's open source notices on the large round watch the app is checked on (454 px across
 * at 2x), in Korean unless the test says otherwise.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [WearLicensesScreenshotTest.SDK], qualifiers = WearLicensesScreenshotTest.WATCH)
class WearLicensesScreenshotTest {
    @get:Rule val composeRule = createComposeRule()

    private fun capture(content: @Composable () -> Unit) = composeRule.captureScreen {
        WearAppTheme {
            // The app's scaffold paints the background; its time text would change every minute.
            AppScaffold(timeText = {}) { content() }
        }
    }

    private fun captureList(state: WearLicenseListState) =
        capture { WearLicenseListScreen(state = state, onAction = {}) }

    private fun captureText(state: WearLicenseTextState) =
        capture { WearLicenseTextScreen(state = state) }

    @Test fun list() = captureList(LIST)

    @Test
    @Config(fontScale = LARGE_FONT_SCALE)
    fun list_largeFont() = captureList(LIST)

    @Test
    @Config(qualifiers = "+en")
    fun list_english() = captureList(LIST)

    @Test
    fun list_loadFailed_saysWhatToDo() =
        captureList(WearLicenseListState(content = WearLicenseListContent.LOAD_FAILED))

    @Test
    @Config(fontScale = LARGE_FONT_SCALE)
    fun list_loadFailed_largeFont_fitsWithoutScrolling() =
        captureList(WearLicenseListState(content = WearLicenseListContent.LOAD_FAILED))

    @Test fun text() = captureText(TEXT)

    @Test
    @Config(fontScale = LARGE_FONT_SCALE)
    fun text_largeFont() = captureText(TEXT)

    @Test
    fun text_notIncluded_pointsToTheAddress() = captureText(
        WearLicenseTextState(
            content = WearLicenseTextContent.READY,
            name = "play-services-wearable",
            version = "19.0.0",
            licenses = listOf(
                WearLicenseUi(
                    name = "Android Software Development Kit License",
                    paragraphs = emptyList(),
                    url = "https://developer.android.com/studio/terms.html",
                ),
            ),
        ),
    )

    @Test
    @Config(qualifiers = "+en")
    fun text_loadFailed_english() =
        captureText(WearLicenseTextState(content = WearLicenseTextContent.LOAD_FAILED))

    companion object {
        const val SDK = 35

        /** Wear_OS_Large_Round: 454 px at 320 dpi. */
        const val WATCH = "ko-w227dp-h227dp-round-watch-xhdpi"

        /** The largest font size Wear OS settings offer. */
        const val LARGE_FONT_SCALE = 1.24f

        private val LIST = WearLicenseListState(
            content = WearLicenseListContent.READY,
            notices = listOf(
                WearNoticeUi("androidx.activity:activity-compose", "Activity Compose", "1.13.0"),
                WearNoticeUi(
                    "androidx.wear.protolayout:protolayout-expression-pipeline",
                    "Android Wear ProtoLayout Expression Pipeline",
                    "1.4.0",
                ),
                WearNoticeUi("quiple:galmuri", "Galmuri11", "2.40.4"),
                WearNoticeUi("org.jspecify:jspecify", "JSpecify annotations", version = null),
            ),
        )

        private val TEXT = WearLicenseTextState(
            content = WearLicenseTextContent.READY,
            name = "Activity Compose",
            version = "1.13.0",
            licenses = listOf(
                WearLicenseUi(
                    name = "Apache License 2.0",
                    paragraphs = listOf(
                        "Apache License Version 2.0, January 2004 http://www.apache.org/licenses/",
                        "TERMS AND CONDITIONS FOR USE, REPRODUCTION, AND DISTRIBUTION",
                        "1. Definitions.",
                        "\"License\" shall mean the terms and conditions for use, reproduction, " +
                            "and distribution as defined by Sections 1 through 9 of this document.",
                    ),
                    url = "https://www.apache.org/licenses/LICENSE-2.0",
                ),
            ),
        )
    }
}
