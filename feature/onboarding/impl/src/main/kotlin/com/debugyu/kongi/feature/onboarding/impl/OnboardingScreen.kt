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

package com.debugyu.kongi.feature.onboarding.impl

import androidx.activity.compose.ReportDrawn
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection
import androidx.compose.animation.core.tween
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.debugyu.kongi.core.designsystem.component.PixelTextField
import com.debugyu.kongi.core.designsystem.component.PrimaryActionButton
import com.debugyu.kongi.core.designsystem.component.SecondaryActionButton
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.core.presentation.DeviceConfiguration
import com.debugyu.kongi.core.presentation.currentDeviceConfiguration
import com.debugyu.kongi.domain.habit.model.Habit
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.domain.pet.model.Pet
import com.debugyu.kongi.ui.pet.Kongi
import com.debugyu.kongi.ui.pet.R as PetR

/**
 * The onboarding flow. Fills Kongi's name with the default name in the user's language the first
 * time it opens, and calls [onFinish] when the user leaves the last page. Reports the activity
 * fully drawn on its first frame.
 */
@Composable
internal fun OnboardingRoot(
    onFinish: () -> Unit,
    viewModel: OnboardingViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val defaultKongiName = stringResource(PetR.string.pet_kongi_default_name)
    LaunchedEffect(Unit) { viewModel.initialize(defaultKongiName) }
    // The first page needs nothing loaded: it is complete on its first frame.
    ReportDrawn()

    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        OnboardingScreen(
            state = state,
            kongiName = viewModel.kongiName,
            habitName = viewModel.habitName,
            onAction = { action ->
                when (action) {
                    OnboardingAction.OnStartClick -> onFinish()
                    else -> viewModel.onAction(action)
                }
            },
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
                .imePadding(),
        )
    }
}

/**
 * Kongi at the top and the current page below it, or Kongi at the start and the page beside it
 * in a short landscape window, where a page under Kongi would hide the name field below the fold.
 * Kongi stays put while the pages slide in from the end, and catches a bamboo leaf once it is
 * adopted.
 */
@Composable
internal fun OnboardingScreen(
    state: OnboardingState,
    kongiName: TextFieldState,
    habitName: TextFieldState,
    onAction: (OnboardingAction) -> Unit,
    modifier: Modifier = Modifier,
    configuration: DeviceConfiguration = currentDeviceConfiguration(),
) {
    val adopted = state.step != OnboardingStep.ADOPT_KONGI
    when (configuration) {
        DeviceConfiguration.MOBILE_LANDSCAPE -> Row(modifier = modifier.fillMaxSize()) {
            OnboardingKongi(
                adopted = adopted,
                modifier = Modifier
                    .align(Alignment.CenterVertically)
                    .padding(horizontal = AppTheme.spacing.screenMargin),
            )
            OnboardingPages(state, kongiName, habitName, onAction, Modifier.weight(1f))
        }

        DeviceConfiguration.MOBILE_PORTRAIT,
        DeviceConfiguration.TABLET_PORTRAIT,
        DeviceConfiguration.TABLET_LANDSCAPE,
        DeviceConfiguration.DESKTOP,
        -> Column(modifier = modifier.fillMaxSize()) {
            OnboardingKongi(
                adopted = adopted,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(top = AppTheme.spacing.sectionGap),
            )
            OnboardingPages(state, kongiName, habitName, onAction, Modifier.weight(1f))
        }
    }
}

@Composable
private fun OnboardingKongi(adopted: Boolean, modifier: Modifier = Modifier) {
    Kongi(
        stage = KongiStage.Newborn,
        mood = if (adopted) KongiMood.Cheerful else KongiMood.Calm,
        artPixelSize = Tokens.KongiArtPixelSize,
        onDark = AppTheme.colorScheme.background.luminance() < Tokens.HALF_LUMINANCE,
        feedings = if (adopted) 1 else 0,
        modifier = modifier,
    )
}

/** The current page, sliding in from the end when the step changes. */
@Composable
private fun OnboardingPages(
    state: OnboardingState,
    kongiName: TextFieldState,
    habitName: TextFieldState,
    onAction: (OnboardingAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val motion = AppTheme.motion
    AnimatedContent(
        targetState = state.step,
        modifier = modifier,
        transitionSpec = {
            val spec = tween<IntOffset>(motion.transition, easing = motion.easing)
            slideIntoContainer(SlideDirection.Start, spec) togetherWith
                slideOutOfContainer(SlideDirection.Start, spec)
        },
        label = "onboarding page",
    ) { step ->
        when (step) {
            OnboardingStep.ADOPT_KONGI -> AdoptKongiPage(state, kongiName, onAction)
            OnboardingStep.FIRST_HABIT -> FirstHabitPage(state, habitName, onAction)
            OnboardingStep.REMINDERS -> RemindersPage(onAction)
        }
    }
}

@Composable
private fun AdoptKongiPage(
    state: OnboardingState,
    kongiName: TextFieldState,
    onAction: (OnboardingAction) -> Unit,
) {
    val adopt = { onAction(OnboardingAction.OnAdoptClick) }
    OnboardingPage(
        title = stringResource(R.string.onboarding_adopt_title),
        message = stringResource(R.string.onboarding_adopt_message),
        actions = {
            PrimaryActionButton(
                text = stringResource(R.string.onboarding_adopt_action),
                onClick = adopt,
                modifier = Modifier.fillMaxWidth().testTag(OnboardingScreenTags.BTN_ADOPT),
            )
        },
    ) {
        PixelTextField(
            state = kongiName,
            label = stringResource(R.string.onboarding_kongi_name_label),
            errorText = state.kongiNameError?.asString(),
            maxLength = Pet.MAX_NAME_LENGTH,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            onKeyboardAction = { adopt() },
        )
    }
}

@Composable
private fun FirstHabitPage(
    state: OnboardingState,
    habitName: TextFieldState,
    onAction: (OnboardingAction) -> Unit,
) {
    val create = { onAction(OnboardingAction.OnCreateHabitClick) }
    OnboardingPage(
        title = stringResource(R.string.onboarding_habit_title),
        message = stringResource(R.string.onboarding_habit_message),
        actions = {
            PrimaryActionButton(
                text = stringResource(R.string.onboarding_habit_action),
                onClick = create,
                modifier = Modifier.fillMaxWidth().testTag(OnboardingScreenTags.BTN_CREATE_HABIT),
            )
            SecondaryActionButton(
                text = stringResource(R.string.onboarding_habit_skip),
                onClick = { onAction(OnboardingAction.OnSkipHabitClick) },
                modifier = Modifier.fillMaxWidth(),
            )
        },
    ) {
        PixelTextField(
            state = habitName,
            label = stringResource(R.string.onboarding_habit_name_label),
            placeholder = stringResource(R.string.onboarding_habit_name_placeholder),
            errorText = state.habitNameError?.asString(),
            maxLength = Habit.MAX_NAME_LENGTH,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Done,
            ),
            onKeyboardAction = { create() },
        )
    }
}

@Composable
private fun RemindersPage(onAction: (OnboardingAction) -> Unit) {
    OnboardingPage(
        title = stringResource(R.string.onboarding_reminders_title),
        message = stringResource(R.string.onboarding_reminders_message),
        actions = {
            PrimaryActionButton(
                text = stringResource(R.string.onboarding_reminders_action),
                onClick = { onAction(OnboardingAction.OnStartClick) },
                modifier = Modifier.fillMaxWidth().testTag(OnboardingScreenTags.BTN_START),
            )
        },
    )
}

/**
 * One page: [title] as a heading, [message] in the prose font, then [content], all scrolling
 * when they do not fit, and [actions] kept at the bottom, above the keyboard when it is open.
 */
@Composable
private fun OnboardingPage(
    title: String,
    message: String,
    actions: @Composable ColumnScope.() -> Unit,
    content: @Composable ColumnScope.() -> Unit = {},
) {
    val spacing = AppTheme.spacing
    val scheme = AppTheme.colorScheme
    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = spacing.screenMargin, vertical = spacing.sectionGap),
            verticalArrangement = Arrangement.spacedBy(spacing.itemGap),
        ) {
            Text(
                text = title,
                color = scheme.onSurface,
                style = AppTheme.typography.headlineSmall,
                modifier = Modifier.semantics { heading() },
            )
            Text(text = message, color = scheme.onSurfaceVariant, style = AppTheme.proseTextStyle)
            Spacer(modifier = Modifier.height(spacing.itemGap))
            content()
        }
        Column(
            modifier = Modifier.padding(spacing.screenMargin),
            verticalArrangement = Arrangement.spacedBy(spacing.itemGap),
            content = actions,
        )
    }
}

/** Tags tests and the startup benchmarks find the pages' buttons by. */
internal object OnboardingScreenTags {
    const val BTN_ADOPT = "btn_onboarding_adopt"
    const val BTN_CREATE_HABIT = "btn_onboarding_create_habit"
    const val BTN_START = "btn_onboarding_start"
}

private object Tokens {
    /** As on the today screen, so Kongi looks the same size once onboarding ends. */
    val KongiArtPixelSize = 4.dp

    /** The luminance under which a background counts as dark. */
    const val HALF_LUMINANCE = 0.5f
}

@Composable
private fun OnboardingScreenPreview(state: OnboardingState) {
    AppTheme {
        OnboardingScreen(
            state = state,
            kongiName = TextFieldState("콩이"),
            habitName = TextFieldState(),
            onAction = {},
        )
    }
}

@Preview(name = "Adopt", showBackground = true)
@Composable
private fun AdoptPreview() = OnboardingScreenPreview(OnboardingState())

@Preview(name = "First habit", showBackground = true)
@Composable
private fun FirstHabitPreview() =
    OnboardingScreenPreview(OnboardingState(step = OnboardingStep.FIRST_HABIT))

@Preview(name = "Reminders", showBackground = true)
@Composable
private fun RemindersPreview() =
    OnboardingScreenPreview(OnboardingState(step = OnboardingStep.REMINDERS))
