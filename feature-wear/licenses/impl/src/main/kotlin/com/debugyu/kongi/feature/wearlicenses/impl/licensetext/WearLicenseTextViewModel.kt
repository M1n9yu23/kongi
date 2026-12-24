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

package com.debugyu.kongi.feature.wearlicenses.impl.licensetext

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.debugyu.kongi.core.licenses.OpenSourceNotices
import com.debugyu.kongi.feature.wearlicenses.impl.mapper.toUi
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import timber.log.Timber

/**
 * The license text of the notice [noticeId], read from the list bundled with the app when the
 * screen first shows and kept while the screen is on the back stack.
 */
@HiltViewModel(assistedFactory = WearLicenseTextViewModel.Factory::class)
internal class WearLicenseTextViewModel @AssistedInject constructor(
    @Assisted private val noticeId: String,
    notices: OpenSourceNotices,
) : ViewModel() {

    val state: StateFlow<WearLicenseTextState> = flow {
        val notice = notices.load().find { it.id == noticeId }
        if (notice == null) {
            Timber.w("워치 오픈소스 고지 목록에 고른 항목이 없어요")
            emit(WearLicenseTextState(content = WearLicenseTextContent.LOAD_FAILED))
        } else {
            emit(
                WearLicenseTextState(
                    content = WearLicenseTextContent.READY,
                    name = notice.name,
                    version = notice.version,
                    licenses = notice.licenses.map { it.toUi() },
                ),
            )
        }
    }.catch { e ->
        Timber.e(e, "워치 오픈소스 고지 목록을 불러오지 못했어요")
        emit(WearLicenseTextState(content = WearLicenseTextContent.LOAD_FAILED))
    }.stateIn(viewModelScope, SharingStarted.Lazily, initialValue = WearLicenseTextState())

    @AssistedFactory
    interface Factory {
        fun create(noticeId: String): WearLicenseTextViewModel
    }
}
