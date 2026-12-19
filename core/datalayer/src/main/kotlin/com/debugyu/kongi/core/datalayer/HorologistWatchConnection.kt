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

package com.debugyu.kongi.core.datalayer

import com.debugyu.kongi.core.domain.EmptyOutcome
import com.debugyu.kongi.core.domain.Outcome
import com.debugyu.kongi.core.domain.flatMap
import com.google.android.horologist.annotations.ExperimentalHorologistApi
import com.google.android.horologist.data.AppHelperResultCode
import com.google.android.horologist.data.apphelper.AppInstallationStatus
import com.google.android.horologist.datalayer.phone.PhoneDataLayerAppHelper
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import timber.log.Timber
import javax.inject.Inject

/**
 * [WatchConnection] on Horologist's [PhoneDataLayerAppHelper], which reads the connected nodes
 * and the watches that declare this app.
 *
 * The helper's flow of watches with the app tells when to read again; the list itself comes from
 * the connected nodes, so it also holds the watches without the app.
 */
@OptIn(ExperimentalHorologistApi::class)
internal class HorologistWatchConnection @Inject constructor(
    private val appHelper: PhoneDataLayerAppHelper,
) : WatchConnection {

    override fun observeWatches(): Flow<Outcome<List<ConnectedWatch>, DataLayerError>> =
        appHelper.connectedAndInstalledNodes
            .map { readWatches() }
            .catch { e ->
                if (e is CancellationException) throw e
                emit(Outcome.Failure(e.toDataLayerError()))
            }
            .distinctUntilChanged()

    override suspend fun installApp(watchId: String): EmptyOutcome<DataLayerError> =
        dataLayerCall { appHelper.installOnNode(watchId) }.flatMap { result ->
            if (result == AppHelperResultCode.APP_HELPER_RESULT_SUCCESS) {
                Outcome.Success(Unit)
            } else {
                Timber.w("워치에서 앱 설치 화면을 열지 못했어요 (결과=%s)", result)
                Outcome.Failure(DataLayerError.FAILED)
            }
        }

    private suspend fun readWatches(): Outcome<List<ConnectedWatch>, DataLayerError> =
        dataLayerCall {
            appHelper.connectedNodes().map { node ->
                ConnectedWatch(
                    id = node.id,
                    name = node.displayName,
                    hasApp = node.appInstallationStatus is AppInstallationStatus.Installed,
                )
            }
        }
}
