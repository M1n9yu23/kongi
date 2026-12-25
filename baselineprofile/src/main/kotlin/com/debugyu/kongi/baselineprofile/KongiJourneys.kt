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

package com.debugyu.kongi.baselineprofile

import android.graphics.Point
import android.widget.EditText
import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.test.uiautomator.By
import androidx.test.uiautomator.BySelector
import androidx.test.uiautomator.Direction
import androidx.test.uiautomator.UiObject2
import androidx.test.uiautomator.Until
import java.util.regex.Pattern

/** The app under test. The benchmark build types keep the release application id. */
internal const val PACKAGE_NAME = "com.debugyu.kongi"

/**
 * Waits for the first screen after a launch and, when it is onboarding, adopts Kongi and makes
 * one habit, so every journey after it starts on the today screen with a habit to show.
 */
internal fun MacrobenchmarkScope.reachToday() {
    val firstScreen = waitFor(By.res(Pattern.compile("${Tags.BTN_ADOPT}|${Tags.BTN_HABIT_LIST}")))
    if (firstScreen.resourceName == Tags.BTN_ADOPT) completeOnboarding()
    waitForHabitsDueToday()
}

/** Waits until today's habits are on screen: the point the today screen reports itself drawn. */
internal fun MacrobenchmarkScope.waitForHabitsDueToday() {
    waitFor(By.res(Tags.ITEM_TODAY_HABIT))
}

/** Scrolls the today list to its end and back. Reads only: no habit is checked. */
internal fun MacrobenchmarkScope.browseToday() {
    val list = waitFor(By.res(Tags.LIST_TODAY))
    // Keeps the fling clear of the system gesture areas at the screen's edges.
    list.setGestureMargin(device.displayWidth / GESTURE_MARGIN_DIVISOR)
    list.fling(Direction.DOWN)
    device.waitForIdle()
    list.fling(Direction.UP)
    device.waitForIdle()
}

/** Opens Kongi's room from the today screen and comes back. */
internal fun MacrobenchmarkScope.visitKongiRoom() {
    waitFor(By.res(Tags.BTN_KONGI)).click()
    device.wait(Until.gone(By.res(Tags.BTN_KONGI)), TIMEOUT_MILLIS)
    device.waitForIdle()
    backToToday()
}

/**
 * Opens the screen that arranges the house, scrolls its list and comes back. Changes nothing in the
 * room.
 */
internal fun MacrobenchmarkScope.visitDecorate() {
    enterDecorate()
    scrollScreen(DECORATE_SETTLE_MILLIS)
    backToToday()
}

/** Opens the screen that arranges the house and stays there. */
internal fun MacrobenchmarkScope.enterDecorate() {
    waitFor(By.res(Tags.BTN_DECORATE)).click()
    waitFor(By.res(Tags.LIST_FURNITURE))
    // The room never stands still, so the screen is never idle.
    device.waitForIdle(DECORATE_SETTLE_MILLIS)
}

/**
 * Drags [piece] of the room, named as in the domain, all over the part it can go to and lets go of
 * it where it was, so that nothing is saved.
 */
internal fun MacrobenchmarkScope.dragAround(piece: String) {
    val from = waitFor(By.res(Tags.ITEM_PIECE_PREFIX + piece)).visibleCenter
    val room = device.displayWidth
    // Down to the front or up the wall, whichever leaves the finger inside the room.
    val far = if (from.y < room / 2) from.y + room / DRAG_DIVISOR else from.y - room / DRAG_DIVISOR
    val around = listOf(
        Point(room / DRAG_DIVISOR, from.y),
        Point(room / DRAG_DIVISOR, far),
        Point(room - room / DRAG_DIVISOR, far),
        Point(room - room / DRAG_DIVISOR, from.y),
    )
    val path = listOf(from) + around + around + from
    device.swipe(path.toTypedArray(), DRAG_STEPS)
}

/** Opens the list of every habit, then the first habit's details and calendar, and comes back. */
internal fun MacrobenchmarkScope.visitHabits() {
    waitFor(By.res(Tags.BTN_HABIT_LIST)).click()
    waitFor(By.res(Tags.ITEM_HABIT_LIST_HABIT)).click()
    device.wait(Until.gone(By.res(Tags.ITEM_HABIT_LIST_HABIT)), TIMEOUT_MILLIS)
    device.waitForIdle()
    scrollScreen()
    device.pressBack()
    waitFor(By.res(Tags.ITEM_HABIT_LIST_HABIT))
    backToToday()
}

/** Opens the settings, scrolls them to their end and comes back. */
internal fun MacrobenchmarkScope.visitSettings() {
    waitFor(By.res(Tags.BTN_SETTINGS)).click()
    device.wait(Until.gone(By.res(Tags.BTN_SETTINGS)), TIMEOUT_MILLIS)
    device.waitForIdle()
    scrollScreen()
    backToToday()
}

private fun MacrobenchmarkScope.completeOnboarding() {
    // Kongi's name is filled in with the default one.
    waitFor(By.res(Tags.BTN_ADOPT)).click()
    // The first page has a text field too: wait until it has slid away.
    waitFor(By.res(Tags.BTN_CREATE_HABIT))
    device.wait(Until.gone(By.res(Tags.BTN_ADOPT)), TIMEOUT_MILLIS)
    waitFor(By.clazz(EditText::class.java)).text = HABIT_NAME
    waitFor(By.res(Tags.BTN_CREATE_HABIT)).click()
    waitFor(By.res(Tags.BTN_START)).click()
}

private fun MacrobenchmarkScope.backToToday() {
    device.pressBack()
    waitFor(By.res(Tags.BTN_HABIT_LIST))
}

/**
 * Swipes a screen that has no list tag from near its bottom to near its top, and waits until it is
 * idle, but no longer than [settleMillis].
 */
private fun MacrobenchmarkScope.scrollScreen(settleMillis: Long = TIMEOUT_MILLIS) {
    val x = device.displayWidth / 2
    val height = device.displayHeight
    device.swipe(x, height * 3 / 4, x, height / 4, SWIPE_STEPS)
    device.waitForIdle(settleMillis)
}

private fun MacrobenchmarkScope.waitFor(selector: BySelector): UiObject2 =
    checkNotNull(device.wait(Until.findObject(selector), TIMEOUT_MILLIS)) {
        "Nothing matched $selector within $TIMEOUT_MILLIS ms"
    }

/**
 * The app's test tags, which it exposes as view ids. Kept as text here: the tags are internal to
 * the screen modules, and this module sees only the installed app.
 */
private object Tags {
    const val BTN_ADOPT = "btn_onboarding_adopt"
    const val BTN_CREATE_HABIT = "btn_onboarding_create_habit"
    const val BTN_START = "btn_onboarding_start"
    const val BTN_HABIT_LIST = "btn_today_habit_list"
    const val BTN_SETTINGS = "btn_today_settings"
    const val BTN_KONGI = "btn_today_kongi"
    const val BTN_DECORATE = "btn_today_decorate"
    const val LIST_FURNITURE = "list_decorate_furniture"
    const val ITEM_PIECE_PREFIX = "item_decorate_piece_"
    const val LIST_TODAY = "list_today"
    const val ITEM_TODAY_HABIT = "item_today_habit"
    const val ITEM_HABIT_LIST_HABIT = "item_habit_list_habit"
}

/** Long enough for a cold start on a busy emulator. */
private const val TIMEOUT_MILLIS = 15_000L
private const val DECORATE_SETTLE_MILLIS = 1_000L
private const val GESTURE_MARGIN_DIVISOR = 5
private const val SWIPE_STEPS = 20

/** How far from the edges a drag turns, as a part of the room's width. */
private const val DRAG_DIVISOR = 6

/** Of 5 ms, from one turn of a drag to the next: across the room in under half a second. */
private const val DRAG_STEPS = 80
private const val HABIT_NAME = "Water"
