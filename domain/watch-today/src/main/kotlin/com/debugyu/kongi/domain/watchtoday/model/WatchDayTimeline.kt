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

package com.debugyu.kongi.domain.watchtoday.model

import java.time.Instant

/**
 * What the watch shows [now], and what it will show from [nextDayStart] if nothing new comes from
 * the phone before then.
 *
 * A tile or complication hands both to the system, which switches at midnight by itself, so the
 * watch app does not have to be running to stop showing yesterday's counts.
 */
data class WatchDayTimeline(val now: WatchDay, val nextDayStart: Instant, val nextDay: WatchDay)
