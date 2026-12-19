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

package com.debugyu.kongi.core.licenses

/**
 * The libraries and fonts the running app is built with, for its open source notices screen. The
 * phone and the watch each read their own list: each binary carries the notices for what is in it.
 */
fun interface OpenSourceNotices {

    /**
     * Returns every library and font in the app, sorted by name. Throws when the list bundled
     * with the app cannot be read.
     */
    suspend fun load(): List<OpenSourceNotice>
}
