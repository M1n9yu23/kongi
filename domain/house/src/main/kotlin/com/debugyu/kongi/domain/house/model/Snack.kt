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

package com.debugyu.kongi.domain.house.model

/**
 * Something for Kongi to eat, right away. Unlike a [HouseItem] it is not kept: it costs its [price]
 * in bamboo leaves every time. Kongi neither grows from it nor feels different after it, so nobody
 * has to buy one.
 */
enum class Snack(val price: Int) {
    BambooShoot(price = 2),
    Watermelon(price = 3),
    SweetPotato(price = 3),
    IcePop(price = 3),
    StrawberryCake(price = 5),
}
