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

import android.app.Activity
import android.appwidget.AppWidgetHostView
import android.content.res.Configuration
import android.graphics.Color
import android.os.Looper
import android.view.Gravity
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.glance.appwidget.ExperimentalGlanceRemoteViewsApi
import androidx.glance.appwidget.GlanceRemoteViews
import com.debugyu.kongi.core.designsystem.testing.ScreenshotDevice
import com.debugyu.kongi.domain.habit.model.HabitIcon
import com.debugyu.kongi.domain.habit.model.HabitId
import com.debugyu.kongi.domain.habit.model.WeekProgress
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.github.takahirom.roborazzi.captureRoboImage
import kotlinx.coroutines.runBlocking
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.LocalDate
import kotlin.math.roundToInt

/**
 * The today widget as a launcher shows it: composed by Glance into remote views and applied the
 * way a widget host applies them, on the phone the app is checked on, in Korean unless the test
 * says otherwise. A grey margin around it stands in for the wallpaper, so the cut corners show.
 */
@OptIn(ExperimentalGlanceRemoteViewsApi::class)
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [ScreenshotDevice.SDK], qualifiers = TodayWidgetScreenshotTest.KOREAN_PHONE)
class TodayWidgetScreenshotTest {

    /**
     * Composes [state] for a widget of [size] and lays it out as a launcher would. With
     * [layoutFontScale], the layout happens at that font size instead of the one it was composed
     * at, as when the user changes the font size and the launcher reuses the last picture.
     */
    private fun capture(
        state: TodayWidgetState,
        size: DpSize = TWO_BY_TWO,
        layoutFontScale: Float? = null,
    ) {
        val controller = Robolectric.buildActivity(Activity::class.java)
        // A home screen has no title bar over the widget.
        controller.get().setTheme(android.R.style.Theme_DeviceDefault_NoActionBar)
        val activity = controller.setup().get()
        val density = activity.resources.displayMetrics.density
        val widthPx = (size.width.value * density).roundToInt()
        val heightPx = (size.height.value * density).roundToInt()
        val marginPx = (MARGIN_DP * density).roundToInt()

        val composed = runBlocking {
            GlanceRemoteViews().compose(activity, size) { TodayWidgetContent(state) }
        }
        val root = FrameLayout(activity).apply { setBackgroundColor(WALLPAPER) }
        val layoutContext = layoutFontScale?.let { scale ->
            val configuration = Configuration(activity.resources.configuration)
            configuration.fontScale = scale
            activity.createConfigurationContext(configuration)
        } ?: activity
        // Remote views fill a list only inside a launcher's own kind of parent.
        val host = AppWidgetHostView(activity)
        host.addView(composed.remoteViews.apply(layoutContext, host))
        root.addView(
            host,
            FrameLayout.LayoutParams(widthPx, heightPx, Gravity.CENTER),
        )
        activity.setContentView(
            root,
            ViewGroup.LayoutParams(widthPx + 2 * marginPx, heightPx + 2 * marginPx),
        )
        shadowOf(Looper.getMainLooper()).idle()

        root.captureRoboImage()
    }

    @Test fun ready() = capture(READY)

    @Test
    @Config(qualifiers = "+en")
    fun ready_english() = capture(READY)

    @Test
    @Config(qualifiers = "+night")
    fun ready_dark() = capture(READY)

    @Test
    @Config(fontScale = ScreenshotDevice.LARGE_FONT_SCALE)
    fun ready_largeFont() = capture(READY)

    /** Kongi gives way, so the line and the bar stay whole until the widget is drawn again. */
    @Test
    fun ready_laidOutAgainAtLargeFont_keepsTheBar() =
        capture(READY, layoutFontScale = ScreenshotDevice.LARGE_FONT_SCALE)

    @Test
    fun noneDoneYet() = capture(READY.copy(progress = TodayWidgetProgress(filled = 0, due = 3)))

    @Test
    fun allDone_fillsTheBar() = capture(
        READY.copy(
            stage = KongiStage.Grown,
            mood = KongiMood.Sparkling,
            progress = TodayWidgetProgress(filled = 3, due = 3),
        ),
    )

    @Test
    fun nothingDue_hasNoBar() = capture(READY.copy(habits = emptyList(), progress = null))

    @Test
    fun asleep() = capture(READY.copy(mood = KongiMood.Asleep))

    @Test
    @Config(qualifiers = "+night")
    fun asleep_dark_snoresInLighterLetters() = capture(READY.copy(mood = KongiMood.Asleep))

    @Test fun notAdopted() = capture(TodayWidgetState.NotAdopted)

    @Test fun unavailable() = capture(TodayWidgetState.Unavailable)

    @Test
    @Config(qualifiers = "+en")
    fun unavailable_english() = capture(TodayWidgetState.Unavailable)

    @Test
    @Config(fontScale = ScreenshotDevice.LARGE_FONT_SCALE)
    fun unavailable_largeFont() = capture(TodayWidgetState.Unavailable)

    @Test
    @Config(qualifiers = "+en", fontScale = ScreenshotDevice.LARGE_FONT_SCALE)
    fun unavailable_englishLargeFont() = capture(TodayWidgetState.Unavailable)

    @Test
    @Config(fontScale = ScreenshotDevice.LARGE_FONT_SCALE)
    fun notAdopted_largeFont() = capture(TodayWidgetState.NotAdopted)

    /** The smallest the launcher lets it be: no room for Kongi, so the line and the bar alone. */
    @Test
    fun smallest_leavesKongiOut() = capture(READY, size = DpSize(110.dp, 110.dp))

    /** Stretched wide and tall: Kongi grows to its size on the today screen and no further. */
    @Test
    fun large_kongiStopsAtTodaySize() =
        capture(READY.copy(habits = emptyList(), progress = null), size = DpSize(360.dp, 300.dp))

    @Test
    fun free_saysTodayCanWait() = capture(FREE)

    @Test
    @Config(fontScale = ScreenshotDevice.LARGE_FONT_SCALE)
    fun free_largeFont() = capture(FREE)

    @Test fun wide() = capture(READY, size = FOUR_BY_TWO)

    @Test
    @Config(qualifiers = "+en")
    fun wide_english() = capture(READY_ENGLISH, size = FOUR_BY_TWO)

    @Test
    @Config(qualifiers = "+night")
    fun wide_dark() = capture(READY, size = FOUR_BY_TWO)

    @Test
    fun wide_free_keepsTheList() = capture(FREE, size = FOUR_BY_TWO)

    @Test
    fun wide_many_cutsTheLastRow() = capture(MANY, size = FOUR_BY_TWO)

    @Test
    @Config(fontScale = ScreenshotDevice.LARGE_FONT_SCALE)
    fun wide_many_largeFont() = capture(MANY, size = FOUR_BY_TWO)

    /** Counts of two digits need a third line beside the list. */
    @Test
    @Config(fontScale = ScreenshotDevice.LARGE_FONT_SCALE)
    fun wide_twoDigits_largeFont() = capture(
        MANY.copy(progress = TodayWidgetProgress(filled = 12, due = 29)),
        size = FOUR_BY_TWO,
    )

    /** The list drawn at one font size and laid out at another still fits its rows. */
    @Test
    fun wide_laidOutAgainAtLargeFont() = capture(
        MANY,
        size = FOUR_BY_TWO,
        layoutFontScale = ScreenshotDevice.LARGE_FONT_SCALE,
    )

    @Test fun threeCellsWide() = capture(MANY, size = THREE_BY_TWO)

    /** One row high: no room for Kongi, so the line and the bar stand beside the list. */
    @Test fun wideAndLow() = capture(MANY, size = FOUR_BY_ONE)

    @Test fun tall() = capture(MANY, size = TWO_BY_THREE)

    /** The icons give their room to the names. */
    @Test
    @Config(fontScale = ScreenshotDevice.LARGE_FONT_SCALE)
    fun tall_largeFont() = capture(MANY, size = TWO_BY_THREE)

    @Test
    fun wideAndTall_showsEveryKindOfRow() = capture(MANY, size = FOUR_BY_FOUR)

    @Test
    @Config(qualifiers = "+night")
    fun wideAndTall_dark() = capture(MANY, size = FOUR_BY_FOUR)

    internal companion object {
        const val KOREAN_PHONE = "ko-" + ScreenshotDevice.QUALIFIERS

        /** About two cells by two on the Pixel 6a's home screen. */
        val TWO_BY_TWO = DpSize(180.dp, 184.dp)

        const val MARGIN_DP = 8f
        val WALLPAPER = Color.rgb(0x80, 0x80, 0x80)

        val READY = TodayWidgetState.Ready(
            stage = KongiStage.Baby,
            mood = KongiMood.Cheerful,
            date = LocalDate.of(2026, 12, 26),
            habits = listOf(
                habit(1, "물 마시기", HabitIcon.WATER, count = 1),
                habit(2, "책 읽기", HabitIcon.BOOK),
                habit(3, "산책", HabitIcon.RUN),
            ),
            progress = TodayWidgetProgress(filled = 1, due = 3),
        )

        val READY_ENGLISH = READY.copy(
            habits = listOf(
                habit(1, "Drink water", HabitIcon.WATER, count = 1),
                habit(2, "Read", HabitIcon.BOOK),
                habit(3, "Take a walk", HabitIcon.RUN),
            ),
        )

        /** Only habits the week can still wait for. */
        val FREE = READY.copy(
            habits = listOf(
                habit(1, "근력 운동", HabitIcon.DUMBBELL, week = WeekProgress(1, 2)),
                habit(2, "산책", HabitIcon.RUN, week = WeekProgress(2, 3)),
            ),
            progress = null,
        )

        /** Every kind of row, in more rows than any widget here has room for. */
        val MANY = READY.copy(
            habits = listOf(
                habit(1, "물 마시기", HabitIcon.WATER, count = 5, target = 8),
                habit(2, "자기 전에 스트레칭하고 불 끄기", HabitIcon.STRETCH, count = 1),
                habit(3, "근력 운동", HabitIcon.DUMBBELL, week = WeekProgress(1, 3)),
                habit(4, "일기", HabitIcon.PENCIL, count = 1, week = WeekProgress(2, 2)),
                habit(5, "피아노", HabitIcon.MUSIC, target = 2, week = WeekProgress(0, 2)),
                habit(6, "청소", HabitIcon.BROOM),
                habit(7, "약 먹기", HabitIcon.PILL),
                habit(8, "일찍 자기", HabitIcon.MOON),
            ),
            progress = TodayWidgetProgress(filled = 2, due = 6),
        )

        /** Four cells by two, where the launcher puts a new widget. */
        val FOUR_BY_TWO = DpSize(360.dp, 225.dp)
        val THREE_BY_TWO = DpSize(266.dp, 225.dp)
        val FOUR_BY_ONE = DpSize(360.dp, 110.dp)
        val TWO_BY_THREE = DpSize(173.dp, 345.dp)
        val FOUR_BY_FOUR = DpSize(360.dp, 460.dp)

        fun habit(
            id: Long,
            name: String,
            icon: HabitIcon,
            count: Int = 0,
            target: Int = 1,
            week: WeekProgress? = null,
        ) = TodayWidgetHabit(HabitId(id), name, icon, count, target, count >= target, week)
    }
}
