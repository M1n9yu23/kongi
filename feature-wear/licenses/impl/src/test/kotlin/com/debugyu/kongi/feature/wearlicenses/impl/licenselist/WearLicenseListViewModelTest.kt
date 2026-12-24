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

package com.debugyu.kongi.feature.wearlicenses.impl.licenselist

import assertk.assertThat
import assertk.assertions.isEqualTo
import com.debugyu.kongi.core.licenses.OpenSourceLicense
import com.debugyu.kongi.core.licenses.OpenSourceNotice
import com.debugyu.kongi.core.licenses.OpenSourceNotices
import com.debugyu.kongi.feature.wearlicenses.impl.model.WearNoticeUi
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
internal class WearLicenseListViewModelTest {

    private var loads = 0

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun TestScope.viewModel(
        notices: OpenSourceNotices = OpenSourceNotices {
            loads++
            NOTICES
        },
    ): WearLicenseListViewModel {
        val viewModel = WearLicenseListViewModel(notices)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.state.collect()
        }
        return viewModel
    }

    @Test
    fun state_listRead_showsEveryNoticeByNameAndVersion() = runTest {
        assertThat(viewModel().state.value).isEqualTo(
            WearLicenseListState(
                content = WearLicenseListContent.READY,
                notices = listOf(
                    WearNoticeUi(
                        "androidx.wear.compose:compose-material3",
                        "Wear Material 3",
                        "1.6.0",
                    ),
                    WearNoticeUi("quiple:galmuri", "Galmuri11", version = null),
                ),
            ),
        )
    }

    @Test
    fun state_listFailsToRead_isLoadFailed() = runTest {
        val viewModel = viewModel(notices = { error("목록 없음") })

        assertThat(viewModel.state.value)
            .isEqualTo(WearLicenseListState(content = WearLicenseListContent.LOAD_FAILED))
    }

    @Test
    fun state_resubscribed_readsTheListOnce() = runTest {
        val viewModel = viewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.state.collect()
        }

        assertThat(loads).isEqualTo(1)
    }

    private companion object {
        val NOTICES = listOf(
            OpenSourceNotice(
                id = "androidx.wear.compose:compose-material3",
                name = "Wear Material 3",
                version = "1.6.0",
                licenses = listOf(OpenSourceLicense("Apache License 2.0", "Apache", url = null)),
            ),
            OpenSourceNotice(
                id = "quiple:galmuri",
                name = "Galmuri11",
                version = null,
                licenses = listOf(OpenSourceLicense("OFL 1.1", "Copyright", url = null)),
            ),
        )
    }
}
