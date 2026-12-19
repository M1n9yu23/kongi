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
 * One library or font the app is built with. [id] is stable and unique, such as a Maven
 * coordinate without its version. [version] is null when unknown.
 */
data class OpenSourceNotice(
    val id: String,
    val name: String,
    val version: String?,
    val licenses: List<OpenSourceLicense>,
)

/**
 * A license a library is released under. [text] is the full license text, or null when the build
 * could not include it; [url] is then where it can be read.
 */
data class OpenSourceLicense(val name: String, val text: String?, val url: String?)
