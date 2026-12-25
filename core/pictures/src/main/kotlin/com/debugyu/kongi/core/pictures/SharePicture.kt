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

package com.debugyu.kongi.core.pictures

import android.content.ClipData
import android.content.Context
import android.content.Intent
import androidx.core.net.toUri

/**
 * Opens the system's sheet to send the picture at [uri], from [PictureExporter.prepareToShare], with
 * an app the user picks. Only that app can read it. The sheet shows the picture under [title].
 *
 * Call it with the context of an activity.
 */
fun Context.sharePicture(uri: String, title: String) {
    val picture = uri.toUri()
    val send = Intent(Intent.ACTION_SEND)
        .setType(PNG)
        .putExtra(Intent.EXTRA_STREAM, picture)
        .putExtra(Intent.EXTRA_TITLE, title)
        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    // The sheet itself reads the picture through the clip. ClipData.newUri() would ask the provider
    // for the type, which reads the disk on the main thread.
    send.clipData = ClipData(title, arrayOf(PNG), ClipData.Item(picture))
    startActivity(Intent.createChooser(send, null))
}

private const val PNG = "image/png"
