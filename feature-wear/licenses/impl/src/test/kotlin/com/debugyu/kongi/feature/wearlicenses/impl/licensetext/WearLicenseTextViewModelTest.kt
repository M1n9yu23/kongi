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

package com.debugyu.kongi.feature.wearlicenses.impl.licensetext

import assertk.assertThat
import assertk.assertions.isEqualTo
import com.debugyu.kongi.core.licenses.OpenSourceLicense
import com.debugyu.kongi.core.licenses.OpenSourceNotice
import com.debugyu.kongi.core.licenses.OpenSourceNotices
import com.debugyu.kongi.feature.wearlicenses.impl.model.WearLicenseUi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
internal class WearLicenseTextViewModelTest {

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun TestScope.viewModel(
        noticeId: String,
        notices: OpenSourceNotices = OpenSourceNotices { NOTICES },
    ): WearLicenseTextViewModel {
        val viewModel = WearLicenseTextViewModel(noticeId, notices)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.state.collect()
        }
        return viewModel
    }

    @Test
    fun state_noticeFound_showsItsLicensesInParagraphs() = runTest {
        assertThat(viewModel(GALMURI.id).state.value).isEqualTo(
            WearLicenseTextState(
                content = WearLicenseTextContent.READY,
                name = "Galmuri11",
                version = "2.40.4",
                licenses = listOf(
                    WearLicenseUi(
                        name = "SIL Open Font License 1.1",
                        paragraphs = listOf("Copyright (c) Lee Minseo", "PREAMBLE", "The goals."),
                        url = "https://openfontlicense.org",
                    ),
                ),
            ),
        )
    }

    @Test
    fun state_textNotIncluded_keepsTheAddressInstead() = runTest {
        val licenses = viewModel(PLAY_SERVICES.id).state.value.licenses

        assertThat(licenses).isEqualTo(
            listOf(
                WearLicenseUi(
                    name = "Android Software Development Kit License",
                    paragraphs = emptyList(),
                    url = "https://developer.android.com/studio/terms.html",
                ),
            ),
        )
    }

    @Test
    fun state_noticeGone_isLoadFailed() = runTest {
        assertThat(viewModel("gone:library").state.value)
            .isEqualTo(WearLicenseTextState(content = WearLicenseTextContent.LOAD_FAILED))
    }

    @Test
    fun state_listFailsToRead_isLoadFailed() = runTest {
        val viewModel = viewModel(GALMURI.id, notices = { error("목록 없음") })

        assertThat(viewModel.state.value)
            .isEqualTo(WearLicenseTextState(content = WearLicenseTextContent.LOAD_FAILED))
    }

    private companion object {
        val GALMURI = OpenSourceNotice(
            id = "quiple:galmuri",
            name = "Galmuri11",
            version = "2.40.4",
            licenses = listOf(
                OpenSourceLicense(
                    name = "SIL Open Font License 1.1",
                    text = "Copyright (c) Lee Minseo\n\n-----\nPREAMBLE\nThe\ngoals.",
                    url = "https://openfontlicense.org",
                ),
            ),
        )
        val PLAY_SERVICES = OpenSourceNotice(
            id = "com.google.android.gms:play-services-wearable",
            name = "play-services-wearable",
            version = "19.0.0",
            licenses = listOf(
                OpenSourceLicense(
                    name = "Android Software Development Kit License",
                    text = null,
                    url = "https://developer.android.com/studio/terms.html",
                ),
            ),
        )
        val NOTICES = listOf(GALMURI, PLAY_SERVICES)
    }
}
