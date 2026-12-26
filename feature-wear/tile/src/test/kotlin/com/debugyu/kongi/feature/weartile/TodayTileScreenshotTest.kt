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

package com.debugyu.kongi.feature.weartile

import android.app.Activity
import android.os.Looper
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.wear.protolayout.DeviceParametersBuilders
import androidx.wear.protolayout.LayoutElementBuilders
import androidx.wear.protolayout.ProtoLayoutScope
import androidx.wear.tiles.renderer.TileRenderer
import com.debugyu.kongi.core.presentation.UiText
import com.debugyu.kongi.domain.house.model.Cabin
import com.debugyu.kongi.domain.house.model.Furniture
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.ui.house.SceneConditions
import com.debugyu.kongi.ui.house.SceneLight
import com.debugyu.kongi.ui.watchtoday.WatchProgressUi
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.util.concurrent.TimeUnit
import com.debugyu.kongi.ui.watchtoday.R as WatchTodayR

/**
 * The today tile as the watch's tile renderer draws it, on the large round watch the app is
 * checked on (454 px across at 2x), in Korean unless the test says otherwise. The images are
 * square; the watch shows the circle inside.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [TodayTileScreenshotTest.SDK], qualifiers = TodayTileScreenshotTest.WATCH)
class TodayTileScreenshotTest {

    private fun capture(state: TodayTileState) {
        val activity = Robolectric.buildActivity(Activity::class.java).setup().get()
        val metrics = activity.resources.displayMetrics
        val device = DeviceParametersBuilders.DeviceParameters.Builder()
            .setScreenWidthDp((metrics.widthPixels / metrics.density).toInt())
            .setScreenHeightDp((metrics.heightPixels / metrics.density).toInt())
            .setScreenDensity(metrics.density)
            .setFontScale(activity.resources.configuration.fontScale)
            .setScreenShape(DeviceParametersBuilders.SCREEN_SHAPE_ROUND)
            .setDevicePlatform(DeviceParametersBuilders.DEVICE_PLATFORM_WEAR_OS)
            .build()
        val scope = ProtoLayoutScope()
        val layout = LayoutElementBuilders.Layout.fromLayoutElement(
            todayTileLayout(activity, state, device, scope),
        )
        val root = FrameLayout(activity)
        activity.setContentView(
            root,
            ViewGroup.LayoutParams(metrics.widthPixels, metrics.heightPixels),
        )

        val inflated = TileRenderer(activity, Runnable::run) {}
            .inflateAsync(layout, scope.collectResources(), root)
        shadowOf(Looper.getMainLooper()).idle()
        inflated.get(INFLATE_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        shadowOf(Looper.getMainLooper()).idle()

        root.captureRoboImage()
    }

    @Test fun ready() = capture(READY)

    @Test
    @Config(fontScale = LARGE_FONT_SCALE)
    fun ready_largeFont() = capture(READY)

    @Test
    @Config(qualifiers = "+en")
    fun ready_english() = capture(
        READY.copy(progress = WatchProgressUi(UiText.DynamicString("1 of 3 done"), 1 / 3f)),
    )

    @Test
    fun evening_dimsTheRoom() = capture(READY.copy(kongi = AT_HOME.at(SceneLight.Dusk)))

    @Test
    fun night_awake_lightsTheLamps() = capture(READY.copy(kongi = AT_HOME.at(SceneLight.Night)))

    @Test
    fun asleep_liesUnderTheBlanket() = capture(READY.copy(kongi = ASLEEP))

    @Test
    fun asleepWithoutABed_snoresInLettersThatShowInTheDark() = capture(
        READY.copy(kongi = ASLEEP.copy(cabin = Cabin.Default.putAway(Furniture.Bed))),
    )

    @Test
    fun allDone_fillsTheBar() = capture(
        READY.copy(
            kongi = AT_HOME.copy(stage = KongiStage.Grown, mood = KongiMood.Sparkling),
            progress = WatchProgressUi(UiText.DynamicString("오늘 모두 지켰어요"), 1f),
        ),
    )

    @Test
    fun nothingDue_saysSoWithoutABar() = capture(READY.copy(kongi = CALM, progress = null))

    @Test
    fun everyHabitCanWait_saysSoWithoutABar() = capture(
        READY.copy(
            kongi = CALM,
            progress = WatchProgressUi(
                UiText.StringResource(WatchTodayR.string.watch_today_progress_free),
                fraction = null,
            ),
        ),
    )

    @Test
    fun outdated_keepsKongiCalmAndWaits() = capture(TodayTileState.Outdated(CALM))

    @Test
    @Config(qualifiers = "+en")
    fun outdated_english() = capture(TodayTileState.Outdated(CALM))

    @Test
    @Config(fontScale = LARGE_FONT_SCALE)
    fun outdated_largeFont() = capture(TodayTileState.Outdated(CALM))

    @Test
    @Config(qualifiers = SMALL_WATCH)
    fun ready_smallWatch() = capture(READY)

    @Test
    @Config(qualifiers = SMALL_WATCH, fontScale = LARGE_FONT_SCALE)
    fun outdated_smallWatch_largeFont() = capture(TodayTileState.Outdated(CALM))

    @Test
    @Config(qualifiers = SMALL_WATCH)
    fun asleep_smallWatch_isInView() = capture(READY.copy(kongi = ASLEEP))

    @Test
    fun notReceived_saysToOpenThePhoneApp() = capture(TodayTileState.NotReceived)

    @Test
    @Config(qualifiers = "+en", fontScale = LARGE_FONT_SCALE)
    fun notAdopted_english_largeFont() = capture(TodayTileState.NotAdopted)

    companion object {
        const val SDK = 35

        /** Wear_OS_Large_Round: 454 px at 320 dpi. */
        const val WATCH = "ko-w227dp-h227dp-round-watch-xhdpi"

        /** The smallest Wear OS watch: 384 px at 320 dpi. */
        const val SMALL_WATCH = "ko-w192dp-h192dp-round-watch-xhdpi"

        /** The largest font size Wear OS settings offer. */
        const val LARGE_FONT_SCALE = 1.24f

        private const val INFLATE_TIMEOUT_SECONDS = 5L

        private val AT_HOME = TodayTileKongi(
            stage = KongiStage.Baby,
            mood = KongiMood.Cheerful,
            cabin = Cabin.Default,
            conditions = SceneConditions(SceneLight.Day),
        )
        private val CALM = AT_HOME.copy(mood = KongiMood.Calm)
        private val ASLEEP = AT_HOME.copy(mood = KongiMood.Asleep).at(SceneLight.Night)

        private val READY = TodayTileState.Ready(
            kongi = AT_HOME,
            progress = WatchProgressUi(UiText.DynamicString("3개 중 1개 지켰어요"), 1 / 3f),
        )

        private fun TodayTileKongi.at(light: SceneLight) = copy(conditions = SceneConditions(light))
    }
}
