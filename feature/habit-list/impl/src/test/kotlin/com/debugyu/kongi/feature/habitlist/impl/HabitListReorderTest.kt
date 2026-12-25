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

package com.debugyu.kongi.feature.habitlist.impl

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import com.debugyu.kongi.core.designsystem.testing.ScreenshotDevice
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.domain.habit.model.HabitIcon
import com.debugyu.kongi.domain.habit.model.Schedule
import com.debugyu.kongi.feature.habitlist.impl.component.HabitDragHandleTags
import com.debugyu.kongi.feature.habitlist.impl.component.HabitListRowTags
import com.debugyu.kongi.feature.habitlist.impl.model.HabitListItemUi
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Dragging rows by their handles, and the same moves for screen readers. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [ScreenshotDevice.SDK], qualifiers = "en-${ScreenshotDevice.QUALIFIERS}")
class HabitListReorderTest {
    @get:Rule val composeRule = createComposeRule()

    private val actions = mutableListOf<HabitListAction>()
    private val state = HabitListState(
        content = HabitListContent.READY,
        habits = listOf(item(1), item(2), item(3)),
        archived = listOf(item(4)),
    )

    private fun setScreen() = composeRule.setContent {
        AppTheme { HabitListScreen(state = state, onAction = { actions += it }) }
    }

    private fun handle(index: Int) = composeRule
        .onAllNodesWithTag(HabitDragHandleTags.BTN_HABIT_DRAG, useUnmergedTree = true)[index]

    private fun row(index: Int) = composeRule.onAllNodesWithTag(HabitListRowTags.ITEM_HABIT)[index]

    private val rowHeight: Float get() = row(1).fetchSemanticsNode().boundsInRoot.height

    @Test
    fun handles_onlyWhereThereIsAnotherHabitToMovePast() {
        setScreen()

        composeRule.onAllNodesWithTag(HabitDragHandleTags.BTN_HABIT_DRAG, useUnmergedTree = true)
            .assertCountEquals(3)
    }

    @Test
    fun drag_downOneRow_movesBelowTheNextAndDrops() {
        setScreen()
        val distance = rowHeight

        handle(0).performTouchInput {
            down(center)
            repeat(DRAG_STEPS) { moveBy(Offset(0f, distance / 8)) }
            up()
        }
        composeRule.waitForIdle()

        assertThat(actions.distinct()).containsExactly(
            HabitListAction.OnHabitDragPast(habitId = 1, otherId = 2, isBelow = true),
            HabitListAction.OnHabitDrop(habitId = 1),
        )
    }

    @Test
    fun drag_lastKeptHabitDown_neverPassesAnArchivedOne() {
        setScreen()
        val distance = rowHeight

        handle(2).performTouchInput {
            down(center)
            repeat(DRAG_STEPS * 2) { moveBy(Offset(0f, distance / 8)) }
            up()
        }
        composeRule.waitForIdle()

        assertThat(actions.distinct()).containsExactly(HabitListAction.OnHabitDrop(habitId = 3))
    }

    @Test
    fun handle_tapped_opensTheHabit() {
        setScreen()

        handle(1).performClick()

        assertThat(actions).containsExactly(HabitListAction.OnHabitClick(habitId = 2))
    }

    @Test
    fun rows_offerScreenReadersTheMovesTheyCanMake() {
        setScreen()

        assertThat(moveLabels(0)).containsExactly("Move down")
        assertThat(moveLabels(1)).containsExactly("Move up", "Move down")
        assertThat(moveLabels(2)).containsExactly("Move up")
        assertThat(moveLabels(3)).isEmpty()
        assertThat(
            row(1).fetchSemanticsNode().config[SemanticsProperties.StateDescription],
        ).isEqualTo("2 of 3")
    }

    @Test
    fun moveAction_isSentForItsHabit() {
        setScreen()

        composeRule.runOnIdle {
            row(1).fetchSemanticsNode().config[SemanticsActions.CustomActions].first().action()
        }

        assertThat(actions).containsExactly(HabitListAction.OnMoveUpClick(habitId = 2))
    }

    private fun moveLabels(index: Int): List<String> = row(index).fetchSemanticsNode().config
        .getOrElse(SemanticsActions.CustomActions) { emptyList() }
        .map { it.label }

    private fun item(id: Long) =
        HabitListItemUi(id, "Habit $id", HabitIcon.WATER, Schedule.Daily, dailyTarget = 1)

    private companion object {
        /** Enough eighths of a row to pass the touch slop and more than half of the next row. */
        const val DRAG_STEPS = 9
    }
}
