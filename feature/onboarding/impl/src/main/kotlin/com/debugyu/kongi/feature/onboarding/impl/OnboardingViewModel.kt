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

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.SavedStateHandleSaveableApi
import androidx.lifecycle.viewmodel.compose.saveable
import com.debugyu.kongi.core.domain.onFailure
import com.debugyu.kongi.core.domain.onSuccess
import com.debugyu.kongi.core.presentation.UiText
import com.debugyu.kongi.domain.habit.model.HabitDraft
import com.debugyu.kongi.domain.habit.model.HabitIcon
import com.debugyu.kongi.domain.habit.model.Schedule
import com.debugyu.kongi.domain.habit.usecase.CreateHabitUseCase
import com.debugyu.kongi.domain.pet.usecase.AdoptKongiUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

/**
 * Runs onboarding: adopts Kongi under the name in [kongiName], then makes a daily habit named
 * [habitName] unless the user skips it, then shows how reminders work.
 *
 * The page and both names survive process death through the [SavedStateHandle]. A failed save
 * keeps the page and puts the reason under the field, where it stays until that field is edited
 * or the save is tried again.
 */
@OptIn(SavedStateHandleSaveableApi::class)
@HiltViewModel
internal class OnboardingViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val adoptKongi: AdoptKongiUseCase,
    private val createHabit: CreateHabitUseCase,
) : ViewModel() {

    val kongiName: TextFieldState =
        savedStateHandle.saveable(KEY_KONGI_NAME, saver = TextFieldState.Saver) { TextFieldState() }

    val habitName: TextFieldState =
        savedStateHandle.saveable(KEY_HABIT_NAME, saver = TextFieldState.Saver) { TextFieldState() }

    private val step = savedStateHandle.getStateFlow(KEY_STEP, OnboardingStep.ADOPT_KONGI)
    private val form = MutableStateFlow(Form())

    val state: StateFlow<OnboardingState> = combine(
        step,
        form,
        snapshotFlow { kongiName.text.toString() },
        snapshotFlow { habitName.text.toString() },
    ) { step, form, kongiText, habitText ->
        OnboardingState(
            step = step,
            isSaving = form.isSaving,
            kongiNameError = form.kongiNameError?.messageFor(kongiText),
            habitNameError = form.habitNameError?.messageFor(habitText),
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = OnboardingState(step = step.value),
    )

    /**
     * Fills Kongi's name with [defaultKongiName], in the user's language, the first time onboarding
     * opens. Later calls, including those after a rotation or a process death, keep what the user
     * typed.
     */
    fun initialize(defaultKongiName: String) {
        if (savedStateHandle.get<Boolean>(KEY_KONGI_NAME_SEEDED) == true) return
        kongiName.setTextAndPlaceCursorAtEnd(defaultKongiName)
        savedStateHandle[KEY_KONGI_NAME_SEEDED] = true
    }

    fun onAction(action: OnboardingAction) {
        when (action) {
            OnboardingAction.OnAdoptClick -> adopt()
            OnboardingAction.OnCreateHabitClick -> createFirstHabit()
            OnboardingAction.OnSkipHabitClick -> moveTo(OnboardingStep.REMINDERS)
            OnboardingAction.OnStartClick -> Unit
        }
    }

    private fun adopt() {
        if (step.value != OnboardingStep.ADOPT_KONGI || form.value.isSaving) return
        val name = kongiName.text.toString()
        form.update { it.copy(isSaving = true, kongiNameError = null) }
        viewModelScope.launch {
            adoptKongi(name)
                .onSuccess {
                    Timber.i("콩이를 데려왔어요")
                    moveTo(OnboardingStep.FIRST_HABIT)
                }
                .onFailure { error ->
                    form.update { it.copy(kongiNameError = FieldError(name, error.toUiText())) }
                }
            form.update { it.copy(isSaving = false) }
        }
    }

    private fun createFirstHabit() {
        if (step.value != OnboardingStep.FIRST_HABIT || form.value.isSaving) return
        val name = habitName.text.toString()
        val draft = HabitDraft(
            name = name,
            icon = HabitIcon.BAMBOO,
            schedule = Schedule.Daily,
            dailyTarget = 1,
            reminderTimes = emptyList(),
        )
        form.update { it.copy(isSaving = true, habitNameError = null) }
        viewModelScope.launch {
            createHabit(draft)
                .onSuccess { habit ->
                    Timber.i("첫 습관을 만들었어요 (habitId=%d)", habit.id.value)
                    moveTo(OnboardingStep.REMINDERS)
                }
                .onFailure { error ->
                    form.update { it.copy(habitNameError = FieldError(name, error.toUiText())) }
                }
            form.update { it.copy(isSaving = false) }
        }
    }

    private fun moveTo(next: OnboardingStep) {
        savedStateHandle[KEY_STEP] = next
    }

    /** What the ViewModel itself sets, apart from the page, which lives in the handle. */
    private data class Form(
        val isSaving: Boolean = false,
        val kongiNameError: FieldError? = null,
        val habitNameError: FieldError? = null,
    )

    /** A failure for the [text] the field held when it was saved. */
    private data class FieldError(val text: String, val message: UiText) {
        fun messageFor(current: String): UiText? = message.takeIf { current == text }
    }

    private companion object {
        const val KEY_STEP = "step"
        const val KEY_KONGI_NAME = "kongi_name"
        const val KEY_KONGI_NAME_SEEDED = "kongi_name_seeded"
        const val KEY_HABIT_NAME = "habit_name"

        /** Keeps the state through a configuration change. */
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
