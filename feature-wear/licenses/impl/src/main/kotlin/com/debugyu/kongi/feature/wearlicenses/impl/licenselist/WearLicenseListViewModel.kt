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

package com.debugyu.kongi.feature.wearlicenses.impl.licenselist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.debugyu.kongi.core.licenses.OpenSourceNotices
import com.debugyu.kongi.feature.wearlicenses.impl.mapper.toListItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import timber.log.Timber
import javax.inject.Inject

/**
 * The libraries and fonts the watch app is built with, read from the list bundled with it when
 * the screen first shows. The list cannot change while the app runs, so it is read once and kept
 * for as long as the screen is on the back stack.
 */
@HiltViewModel
internal class WearLicenseListViewModel @Inject constructor(notices: OpenSourceNotices) :
    ViewModel() {

    val state: StateFlow<WearLicenseListState> = flow {
        val list = notices.load().map { it.toListItem() }
        Timber.d("워치 오픈소스 고지 %d개를 불러왔어요", list.size)
        emit(WearLicenseListState(content = WearLicenseListContent.READY, notices = list))
    }.catch { e ->
        Timber.e(e, "워치 오픈소스 고지 목록을 불러오지 못했어요")
        emit(WearLicenseListState(content = WearLicenseListContent.LOAD_FAILED))
    }.stateIn(viewModelScope, SharingStarted.Lazily, initialValue = WearLicenseListState())
}
