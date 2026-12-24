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

package com.debugyu.kongi.data.house.di

import com.debugyu.kongi.data.house.HouseUserDataParticipant
import com.debugyu.kongi.data.house.repository.RoomHouseRepository
import com.debugyu.kongi.domain.account.UserDataParticipant
import com.debugyu.kongi.domain.house.repository.HouseRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet

/**
 * The contracts this module fulfils. Kept apart from [HouseStorageModule] so an end-to-end test
 * can replace the repository while the database stays real.
 */
@Module
@InstallIn(SingletonComponent::class)
internal interface HouseDataModule {

    @Binds
    fun houseRepository(impl: RoomHouseRepository): HouseRepository

    @Binds
    @IntoSet
    fun houseUserDataParticipant(impl: HouseUserDataParticipant): UserDataParticipant
}
