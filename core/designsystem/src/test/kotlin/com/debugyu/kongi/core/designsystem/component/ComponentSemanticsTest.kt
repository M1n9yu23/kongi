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

package com.debugyu.kongi.core.designsystem.component

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import com.debugyu.kongi.core.designsystem.icon.AppIcons
import com.debugyu.kongi.core.designsystem.testing.ScreenshotDevice
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** What screen readers get from the components: roles, states and names. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [ScreenshotDevice.SDK])
class ComponentSemanticsTest {
    @get:Rule val composeRule = createComposeRule()

    @Test
    fun actionButton_disabled_isAnnouncedAsDisabledButton() {
        composeRule.setContent {
            AppTheme { PrimaryActionButton(text = "잎 주기", onClick = {}, enabled = false) }
        }

        composeRule.onNodeWithText("잎 주기")
            .assert(hasRole(Role.Button))
            .assertIsNotEnabled()
    }

    @Test
    fun checkbox_tapped_turnsOn() {
        composeRule.setContent {
            AppTheme {
                var checked by remember { mutableStateOf(false) }
                PixelCheckbox(checked = checked, onCheckedChange = { checked = it })
            }
        }
        val checkbox = composeRule.onNode(hasRole(Role.Checkbox))
        checkbox.assertIsOff()

        checkbox.performClick()

        checkbox.assertIsOn()
    }

    @Test
    fun checkRow_withDrawOnlyCheckbox_isOneCheckboxNamedByItsText() {
        composeRule.setContent {
            AppTheme {
                var checked by remember { mutableStateOf(false) }
                Row(
                    modifier = Modifier.toggleable(
                        value = checked,
                        role = Role.Checkbox,
                        onValueChange = { checked = it },
                    ),
                ) {
                    PixelCheckbox(checked = checked, onCheckedChange = null)
                    Text(text = "물 마시기")
                }
            }
        }

        composeRule.onAllNodes(hasRole(Role.Checkbox)).assertCountEquals(1)
        composeRule.onNodeWithText("물 마시기").assert(hasRole(Role.Checkbox)).performClick()
        composeRule.onNodeWithText("물 마시기").assertIsOn()
    }

    @Test
    fun switch_tapped_turnsOn() {
        composeRule.setContent {
            AppTheme {
                var checked by remember { mutableStateOf(false) }
                PixelSwitch(checked = checked, onCheckedChange = { checked = it })
            }
        }
        val switch = composeRule.onNode(hasRole(Role.Switch))
        switch.assertIsOff()

        switch.performClick()

        switch.assertIsOn()
        switch.assert(hasStateDescription("On"))
    }

    @Test
    fun switchRow_tapped_saysItsNewState() {
        composeRule.setContent {
            AppTheme {
                var checked by remember { mutableStateOf(true) }
                PixelSwitchRow(text = "버튼 진동", checked = checked, onCheckedChange = {
                    checked = it
                })
            }
        }
        val row = composeRule.onNode(hasRole(Role.Switch))
        row.assert(hasStateDescription("On"))

        row.performClick()

        row.assertIsOff()
        row.assert(hasStateDescription("Off"))
    }

    @Test
    fun chip_tapped_turnsOn() {
        composeRule.setContent {
            AppTheme {
                var selected by remember { mutableStateOf(false) }
                PixelChip(text = "월", selected = selected, onSelectedChange = { selected = it })
            }
        }
        val chip = composeRule.onNode(hasRole(Role.Checkbox))
        chip.assertIsOff()

        chip.performClick()

        chip.assertIsOn()
    }

    @Test
    fun chip_withText_isOneCheckboxNamedByItsText() {
        composeRule.setContent {
            AppTheme { PixelChip(text = "화", selected = true, onSelectedChange = {}) }
        }

        composeRule.onAllNodes(hasRole(Role.Checkbox)).assertCountEquals(1)
        composeRule.onNodeWithText("화").assert(hasRole(Role.Checkbox)).assertIsOn()
    }

    @Test
    fun chip_withContentDescription_isReadByTheDescriptionAlone() {
        composeRule.setContent {
            AppTheme {
                PixelChip(
                    text = "Sun",
                    selected = true,
                    onSelectedChange = {},
                    contentDescription = "Sunday",
                )
            }
        }

        val chip = composeRule.onNode(hasRole(Role.Checkbox))
        chip.assertContentDescriptionEquals("Sunday").assertIsOn()
        assertThat(chip.fetchSemanticsNode().config.getOrNull(SemanticsProperties.Text)).isNull()
    }

    @Test
    fun chip_disabled_ignoresTaps() {
        composeRule.setContent {
            AppTheme {
                var selected by remember { mutableStateOf(false) }
                PixelChip(
                    text = "수",
                    selected = selected,
                    onSelectedChange = { selected = it },
                    enabled = false,
                )
            }
        }
        val chip = composeRule.onNodeWithText("수")
        chip.assertIsNotEnabled()

        chip.performClick()

        chip.assertIsOff()
    }

    @Test
    fun progressBar_halfDone_reportsHalfOfRange() {
        composeRule.setContent { AppTheme { PixelProgressBar(progress = 0.5f) } }

        composeRule.onNode(
            SemanticsMatcher.expectValue(
                SemanticsProperties.ProgressBarRangeInfo,
                ProgressBarRangeInfo(current = 0.5f, range = 0f..1f),
            ),
        ).assertExists()
    }

    @Test
    fun iconButton_withDescription_isOneButtonNamedByItsIcon() {
        composeRule.setContent {
            AppTheme {
                PixelIconButton(icon = AppIcons.Back, contentDescription = "뒤로", onClick = {})
            }
        }

        composeRule.onAllNodesWithContentDescription("뒤로").assertCountEquals(1)
        composeRule.onNodeWithContentDescription("뒤로")
            .assert(hasRole(Role.Button))
            .assertHasClickAction()
    }

    @Test
    fun confirmDialog_shown_namesPaneAfterTitle() {
        composeRule.setContent {
            AppTheme {
                DestructiveConfirmDialog(
                    title = "습관을 삭제할까요?",
                    message = "기록이 모두 사라져요.",
                    confirmText = "삭제",
                    dismissText = "취소",
                    onConfirm = {},
                    onDismiss = {},
                )
            }
        }

        composeRule.onNode(
            SemanticsMatcher.expectValue(SemanticsProperties.PaneTitle, "습관을 삭제할까요?"),
        ).assertExists()
        composeRule.onNodeWithText("습관을 삭제할까요?").assert(isHeading())
    }

    @Test
    fun textField_withError_isNamedByLabelAndAnnouncesError() {
        composeRule.setContent {
            AppTheme {
                PixelTextField(
                    state = remember { TextFieldState() },
                    label = "콩이 이름",
                    errorText = "이름을 한 글자 이상 적어 주세요",
                )
            }
        }

        composeRule.onNode(hasSetTextAction())
            .assertContentDescriptionEquals("콩이 이름")
            .assert(
                SemanticsMatcher.expectValue(
                    SemanticsProperties.Error,
                    "이름을 한 글자 이상 적어 주세요",
                ),
            )
        composeRule.onAllNodesWithText("콩이 이름").assertCountEquals(0)
    }

    @Test
    fun textField_editPastMaxLength_isRefused() {
        val state = TextFieldState("콩이")
        composeRule.setContent {
            AppTheme { PixelTextField(state = state, label = "콩이 이름", maxLength = 3) }
        }
        val field = composeRule.onNode(hasSetTextAction())

        field.performTextInput("가")
        field.performTextInput("나")

        assertThat(state.text.toString()).isEqualTo("콩이가")
    }

    @Test
    fun textField_maxLength_countsSurrogatePairsOnce() {
        val state = TextFieldState()
        composeRule.setContent {
            AppTheme { PixelTextField(state = state, label = "콩이 이름", maxLength = 2) }
        }

        composeRule.onNode(hasSetTextAction()).performTextInput("\uD83D\uDC3C\uD83D\uDC3C")

        assertThat(state.text.toString()).isEqualTo("\uD83D\uDC3C\uD83D\uDC3C")
        composeRule.onNodeWithContentDescription("2 of 2 characters").assertExists()
    }

    @Test
    fun snackbarHost_message_isAnnouncedPolitelyThenTimesOut() {
        val hostState = SnackbarHostState()
        lateinit var scope: CoroutineScope
        composeRule.setContent {
            AppTheme {
                scope = rememberCoroutineScope()
                PixelSnackbarHost(hostState = hostState)
            }
        }

        scope.launch { hostState.showSnackbar("기록하지 못했어요") }

        composeRule.onNodeWithText("기록하지 못했어요")
            .assert(
                SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite),
            )
        composeRule.mainClock.advanceTimeBy(SNACKBAR_SHORT_MILLIS + 1_000)
        composeRule.onNodeWithText("기록하지 못했어요").assertDoesNotExist()
    }

    private fun hasRole(role: Role) = SemanticsMatcher.expectValue(SemanticsProperties.Role, role)

    private fun hasStateDescription(state: String) =
        SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, state)

    private companion object {
        /** How long a short message stays when no accessibility timeout is set. */
        const val SNACKBAR_SHORT_MILLIS = 4_000L
    }
}
