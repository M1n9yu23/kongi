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

package com.debugyu.kongi.core.designsystem.icon

import com.debugyu.kongi.core.designsystem.R

/**
 * The app's icons, drawn for Kongi on a 15 by 15 grid with lines one cell thick and kept as vector
 * drawables in `res/drawable/ic_*.xml`. Show one with
 * [com.debugyu.kongi.core.designsystem.component.PixelIcon], or make it tappable with
 * [com.debugyu.kongi.core.designsystem.component.PixelIconButton].
 *
 * Each icon keeps a one cell margin and is centred on the middle cell, so icons line up in a row
 * and sit in the middle of a button.
 */
object AppIcons {

    /** Goes back to the previous screen. Points left. */
    val Back = AppIcon(R.drawable.ic_back)

    /** Closes something without saving, such as a sheet. */
    val Close = AppIcon(R.drawable.ic_close)

    /** Adds something new, such as a habit. */
    val Add = AppIcon(R.drawable.ic_add)

    /** Takes one away, such as lowering a count. A minus sign, the bar of [Add]. */
    val Remove = AppIcon(R.drawable.ic_remove)

    /** Something is done. */
    val Check = AppIcon(R.drawable.ic_check)

    /** Leads to more detail, at the end of a row. Points right. */
    val ChevronRight = AppIcon(R.drawable.ic_chevron_right)

    /** Steps back to the previous one of a series, such as the month before. Points left. */
    val ChevronLeft = AppIcon(R.drawable.ic_chevron_left)

    /** Edits something, such as a habit. A pencil. */
    val Edit = AppIcon(R.drawable.ic_edit)

    /** Deletes something for good. A bin. */
    val Delete = AppIcon(R.drawable.ic_delete)

    /** Opens the settings. Three sliders. */
    val Settings = AppIcon(R.drawable.ic_settings)

    /** Takes back the last change, such as a check. An arrow turning back on itself. */
    val Undo = AppIcon(R.drawable.ic_undo)

    /** A reminder at a set time. A bell. */
    val Reminder = AppIcon(R.drawable.ic_reminder)

    /** Days and months, such as a habit's history. A page of a calendar. */
    val Calendar = AppIcon(R.drawable.ic_calendar)

    /** Giving Kongi a leaf, which is what keeping a habit does. A bamboo leaf on its stalk. */
    val BambooLeaf = AppIcon(R.drawable.ic_bamboo_leaf)

    /** The paired Wear OS watch. A round watch on a strap. */
    val Watch = AppIcon(R.drawable.ic_watch)

    /** The signed in Google account. A person. */
    val Account = AppIcon(R.drawable.ic_account)

    /** Backing up to the cloud. A cloud with an arrow going up. */
    val Backup = AppIcon(R.drawable.ic_backup)

    /** Puts a habit away without deleting it. A box with a lid. */
    val Archive = AppIcon(R.drawable.ic_archive)

    /** Every item of a kind in one list, such as all habits. Three boxes, each with a line. */
    val Checklist = AppIcon(R.drawable.ic_checklist)

    /** Arranges Kongi's house. An armchair. */
    val Decorate = AppIcon(R.drawable.ic_decorate)

    /** The postcards Kongi sends. A card with a stamp and lines of writing. */
    val Postcard = AppIcon(R.drawable.ic_postcard)

    /** Keeps something as a picture, such as a wallpaper. A framed landscape. */
    val Picture = AppIcon(R.drawable.ic_picture)

    /** Sends something to another app. An arrow leaving a box. */
    val Share = AppIcon(R.drawable.ic_share)

    /** Where to hold a row to drag it to another place. A patch of raised dots. */
    val Grip = AppIcon(R.drawable.ic_grip)

    /** Every icon in this set, in the order they are declared, for galleries and tests. */
    val all: List<AppIcon> = listOf(
        Back, Close, Add, Remove, Check, ChevronRight, ChevronLeft, Edit, Delete, Settings,
        Undo, Reminder, Calendar, BambooLeaf, Watch, Account, Backup, Archive, Checklist, Decorate,
        Postcard, Picture, Share, Grip,
    )
}
