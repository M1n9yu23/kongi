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

import androidx.lifecycle.SavedStateHandle
import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import com.debugyu.kongi.core.licenses.OpenSourceLicense
import com.debugyu.kongi.core.licenses.OpenSourceNotice
import com.debugyu.kongi.core.licenses.OpenSourceNotices
import com.debugyu.kongi.feature.licenses.impl.model.LicenseUi
import com.debugyu.kongi.feature.licenses.impl.model.OpenSourceNoticeUi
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
internal class LicensesViewModelTest {

    private val savedStateHandle = SavedStateHandle()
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
    ): LicensesViewModel {
        val viewModel = LicensesViewModel(savedStateHandle, notices)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.state.collect()
        }
        return viewModel
    }

    @Test
    fun state_listRead_showsEveryNoticeClosed() = runTest {
        assertThat(viewModel().state.value).isEqualTo(
            LicensesState(content = LicensesContent.READY, notices = NOTICES_UI, expandedId = null),
        )
    }

    @Test
    fun state_listFailsToRead_isLoadFailed() = runTest {
        val viewModel = viewModel(notices = { error("목록 없음") })

        assertThat(
            viewModel.state.value,
        ).isEqualTo(LicensesState(content = LicensesContent.LOAD_FAILED))
    }

    @Test
    fun noticeClick_closed_opensIt() = runTest {
        val viewModel = viewModel()

        viewModel.onAction(LicensesAction.OnNoticeClick(ACTIVITY.id))

        assertThat(viewModel.state.value.expandedId).isEqualTo(ACTIVITY.id)
    }

    @Test
    fun noticeClick_anotherOpen_opensOnlyThisOne() = runTest {
        val viewModel = viewModel()
        viewModel.onAction(LicensesAction.OnNoticeClick(ACTIVITY.id))

        viewModel.onAction(LicensesAction.OnNoticeClick(GALMURI.id))

        assertThat(viewModel.state.value.expandedId).isEqualTo(GALMURI.id)
    }

    @Test
    fun noticeClick_open_closesIt() = runTest {
        val viewModel = viewModel()
        viewModel.onAction(LicensesAction.OnNoticeClick(ACTIVITY.id))

        viewModel.onAction(LicensesAction.OnNoticeClick(ACTIVITY.id))

        assertThat(viewModel.state.value.expandedId).isNull()
    }

    @Test
    fun state_processRecreated_keepsTheOpenNotice() = runTest {
        viewModel().onAction(LicensesAction.OnNoticeClick(GALMURI.id))

        val restored = viewModel()

        assertThat(restored.state.value.expandedId).isEqualTo(GALMURI.id)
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
        val ACTIVITY = OpenSourceNotice(
            id = "androidx.activity:activity",
            name = "Activity",
            version = "1.13.0",
            licenses = listOf(
                OpenSourceLicense("Apache License 2.0", text = "Apache License", url = null),
            ),
        )
        val GALMURI = OpenSourceNotice(
            id = "quiple:galmuri",
            name = "Galmuri11",
            version = "2.40.4",
            licenses = listOf(
                OpenSourceLicense(
                    "SIL Open Font License 1.1",
                    text = "Copyright",
                    url = "https://openfontlicense.org",
                ),
            ),
        )
        val NOTICES = listOf(ACTIVITY, GALMURI)

        /** [NOTICES] as the screen shows them. */
        val NOTICES_UI = listOf(
            OpenSourceNoticeUi(
                id = "androidx.activity:activity",
                name = "Activity",
                version = "1.13.0",
                licenses = listOf(LicenseUi("Apache License 2.0", "Apache License", url = null)),
            ),
            OpenSourceNoticeUi(
                id = "quiple:galmuri",
                name = "Galmuri11",
                version = "2.40.4",
                licenses = listOf(
                    LicenseUi(
                        "SIL Open Font License 1.1",
                        text = "Copyright",
                        url = "https://openfontlicense.org",
                    ),
                ),
            ),
        )
    }
}
