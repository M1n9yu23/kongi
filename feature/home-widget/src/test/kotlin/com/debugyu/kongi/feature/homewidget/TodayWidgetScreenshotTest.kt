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
        val widget = composed.remoteViews.apply(layoutContext, root)
        root.addView(
            widget,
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
    fun nothingDue_hasNoBar() = capture(READY.copy(progress = null))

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
    fun large_kongiStopsAtTodaySize() = capture(READY, size = DpSize(360.dp, 300.dp))

    internal companion object {
        const val KOREAN_PHONE = "ko-" + ScreenshotDevice.QUALIFIERS

        /** About two cells by two on the Pixel 6a's home screen. */
        val TWO_BY_TWO = DpSize(180.dp, 184.dp)

        const val MARGIN_DP = 8f
        val WALLPAPER = Color.rgb(0x80, 0x80, 0x80)

        val READY = TodayWidgetState.Ready(
            stage = KongiStage.Baby,
            mood = KongiMood.Cheerful,
            progress = TodayWidgetProgress(filled = 1, due = 3),
        )
    }
}
