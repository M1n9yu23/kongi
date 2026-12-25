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

package com.debugyu.kongi.core.designsystem.testing

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.RoborazziATFAccessibilityCheckOptions
import com.github.takahirom.roborazzi.RoborazziATFAccessibilityChecker
import com.github.takahirom.roborazzi.checkRoboAccessibility
import com.google.android.apps.common.testing.accessibility.framework.AccessibilityCheckPreset
import com.google.android.apps.common.testing.accessibility.framework.AccessibilityCheckResultUtils.matchesChecks
import com.google.android.apps.common.testing.accessibility.framework.AccessibilityViewCheckResult
import com.google.android.apps.common.testing.accessibility.framework.checks.DuplicateSpeakableTextCheck
import com.google.android.apps.common.testing.accessibility.framework.checks.ImageContrastCheck
import com.google.android.apps.common.testing.accessibility.framework.checks.TouchTargetSizeCheck
import org.hamcrest.Matcher
import org.hamcrest.Matchers.anything
import org.hamcrest.Matchers.equalTo
import org.hamcrest.Matchers.not

/** Which findings of the Accessibility Test Framework a capture lets through. */
enum class AccessibilityScope {
    /** A real screen: every finding fails the test. */
    Screen,

    /**
     * A component gallery, which lays out the same component in several states on purpose, such
     * as an enabled and a disabled "Delete". Repeated labels are expected there and nothing else
     * is let through.
     */
    Gallery,

    /**
     * A picture with a box of tools over part of it. What the box half covers is a small target
     * until the box closes, so sizes are not checked and everything else is. Capture the screen
     * without the box as well.
     */
    BehindTools,

    /**
     * A screen around a painted scene, such as snow in front of a pale sky. The scene has a
     * description to be read out, and its paint is not something to tell apart by contrast, so the
     * contrast of images is not checked. Text contrast and everything else is. Capture the screen
     * with another scene under [Screen] as well, which checks its icons.
     */
    Illustrated,
}

/**
 * Checks what a screen reader and a touch need on the window [root] belongs to, and fails on the
 * first problem.
 *
 * Two checks run. The Accessibility Test Framework looks for touch targets under 48 dp, targets
 * on the same spot, and text contrast measured on the rendered pixels, in whatever theme and font
 * scale the test runs with; its warnings fail too, because it reports low text contrast as a
 * warning. It does not check the label of a button that has an icon inside, which it treats as
 * a group it would not focus, so the second check reads the semantics tree itself: everything a
 * user can tap or type into has text or a content description to be read out by.
 */
@OptIn(ExperimentalRoborazziApi::class)
internal fun ComposeContentTestRule.assertAccessible(
    root: SemanticsNodeInteraction,
    scope: AccessibilityScope,
) {
    assertEveryControlLabelled()
    val suppressions: Matcher<in AccessibilityViewCheckResult> = when (scope) {
        AccessibilityScope.Screen -> not(anything())

        AccessibilityScope.Gallery -> matchesChecks(
            equalTo(DuplicateSpeakableTextCheck::class.java),
        )

        AccessibilityScope.BehindTools -> matchesChecks(
            equalTo(TouchTargetSizeCheck::class.java),
        )

        AccessibilityScope.Illustrated -> matchesChecks(
            equalTo(ImageContrastCheck::class.java),
        )
    }
    root.checkRoboAccessibility(
        RoborazziATFAccessibilityCheckOptions(
            checker = RoborazziATFAccessibilityChecker(
                preset = AccessibilityCheckPreset.LATEST,
                suppressions = suppressions,
            ),
            failureLevel = RoborazziATFAccessibilityChecker.CheckLevel.Warning,
        ),
    )
}

/** Fails, naming each control, when a node that can be tapped or typed into has nothing to read. */
private fun ComposeContentTestRule.assertEveryControlLabelled() {
    val control = hasClickAction() or hasSetTextAction()
    val unlabelled = onAllNodes(control and !hasLabel).fetchSemanticsNodes()
    check(unlabelled.isEmpty()) {
        "A screen reader has nothing to read for ${unlabelled.size} control(s): " +
            unlabelled.joinToString { it.describe() }
    }
}

private val hasLabel = SemanticsMatcher("has text or a content description") { node ->
    val config = node.config
    val descriptions = config.getOrNull(SemanticsProperties.ContentDescription).orEmpty()
    val texts = config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text }
    val typed = config.getOrNull(SemanticsProperties.EditableText)?.text
    (descriptions + texts + listOfNotNull(typed)).any { it.isNotBlank() }
}

private fun SemanticsNode.describe(): String {
    val role = config.getOrNull(SemanticsProperties.Role)
    val tag = config.getOrNull(SemanticsProperties.TestTag)
    val action = if (config.contains(SemanticsActions.SetText)) "text input" else "clickable"
    return "$action role=$role tag=$tag bounds=$boundsInRoot"
}
