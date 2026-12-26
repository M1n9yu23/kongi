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

package com.debugyu.kongi.feature.homewidget

import android.content.Context
import android.widget.Toast
import androidx.annotation.Keep
import androidx.glance.GlanceId
import androidx.glance.action.Action
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.updateAll
import com.debugyu.kongi.core.domain.onFailure
import com.debugyu.kongi.domain.habit.model.HabitId
import com.debugyu.kongi.ui.habit.toUiText
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.time.LocalDate

/** The action of a row that shows [habit] on [date]. */
internal fun tapHabitAction(habit: TodayWidgetHabit, date: LocalDate): Action =
    actionRunCallback<TapHabitCallback>(
        actionParametersOf(
            TapHabitCallback.HabitIdKey to habit.id.value,
            TapHabitCallback.ShownFilledKey to habit.isFilled,
            TapHabitCallback.ShownOnKey to date.toEpochDay(),
        ),
    )

/**
 * Runs when a habit in the widget is tapped, starting the app's process when it is not running.
 *
 * Glance creates it by reflection, so it reaches the graph through an entry point, as [TodayWidget]
 * does. A tap that could not be saved is told in a toast: the widget has no room of its own for it.
 *
 * The constructor is kept by hand. Glance's keep rule covers the class only, and nothing in the code
 * calls the constructor, so R8 would drop it and every tap would fail in a release build.
 */
internal class TapHabitCallback @Keep constructor() : ActionCallback {

    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters,
    ) {
        val id = HabitId(checkNotNull(parameters[HabitIdKey]))
        val shownFilled = checkNotNull(parameters[ShownFilledKey])
        val shownOn = LocalDate.ofEpochDay(checkNotNull(parameters[ShownOnKey]))
        val taps = EntryPointAccessors.fromApplication<TapHabitEntryPoint>(context).habitTaps()
        taps.onTap(id, shownFilled, shownOn).onFailure { error ->
            Timber.w("위젯에서 누른 습관을 저장하지 못했어요 (habitId=%d, %s)", id.value, error)
            withContext(Dispatchers.Main) {
                Toast.makeText(context, error.toUiText().resolve(context), Toast.LENGTH_LONG).show()
            }
        }
        // TodayWidgetUpdater skips the state the process starts with. When the tap is what started
        // it, that state may already include the tap, and nothing else would draw the widget.
        TodayWidget().updateAll(context)
    }

    companion object {
        val HabitIdKey = ActionParameters.Key<Long>("habitId")
        val ShownFilledKey = ActionParameters.Key<Boolean>("shownFilled")
        val ShownOnKey = ActionParameters.Key<Long>("shownOn")
    }
}

/** What [TapHabitCallback] needs from the app's graph. */
@EntryPoint
@InstallIn(SingletonComponent::class)
internal interface TapHabitEntryPoint {
    fun habitTaps(): WidgetHabitTaps
}
