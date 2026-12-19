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

package com.debugyu.kongi.core.domain

/**
 * The result of an operation that can fail in a way the caller must handle.
 *
 * Expected failures are values, so the compiler makes every caller decide what a failure means.
 * Exceptions remain for bugs. The name avoids `kotlin.Result`, which every file imports by
 * default and whose extensions would otherwise be picked up silently.
 */
sealed interface Outcome<out D, out E : RootError> {

    /** The operation finished and produced [data]. */
    data class Success<out D>(val data: D) : Outcome<D, Nothing>

    /** The operation failed for the reason given by [error]. */
    data class Failure<out E : RootError>(val error: E) : Outcome<Nothing, E>
}

/** An [Outcome] whose success carries nothing, for operations run only for their effect. */
typealias EmptyOutcome<E> = Outcome<Unit, E>

/** Transforms the success value and passes a failure through unchanged. */
inline fun <T, E : RootError, R> Outcome<T, E>.map(transform: (T) -> R): Outcome<R, E> =
    when (this) {
        is Outcome.Success -> Outcome.Success(transform(data))
        is Outcome.Failure -> this
    }

/**
 * Runs [transform], a second step that can fail, only when this outcome succeeded.
 *
 * Because [Outcome] is covariant, the error type widens to the common supertype of both steps
 * when the declared return type asks for it.
 */
inline fun <T, E : RootError, R> Outcome<T, E>.flatMap(
    transform: (T) -> Outcome<R, E>,
): Outcome<R, E> = when (this) {
    is Outcome.Success -> transform(data)
    is Outcome.Failure -> this
}

/** Translates the error, for example a [DataError] into a domain's own error type. */
inline fun <T, E : RootError, F : RootError> Outcome<T, E>.mapError(
    transform: (E) -> F,
): Outcome<T, F> = when (this) {
    is Outcome.Success -> this
    is Outcome.Failure -> Outcome.Failure(transform(error))
}

/** Collapses both branches into one value, such as a state update or a fallback. */
inline fun <T, E : RootError, R> Outcome<T, E>.fold(onSuccess: (T) -> R, onFailure: (E) -> R): R =
    when (this) {
        is Outcome.Success -> onSuccess(data)
        is Outcome.Failure -> onFailure(error)
    }

/** Returns the success value, or null when the caller deliberately ignores why it failed. */
fun <T, E : RootError> Outcome<T, E>.getOrNull(): T? = when (this) {
    is Outcome.Success -> data
    is Outcome.Failure -> null
}

/**
 * Runs [action] on the success value and returns this outcome unchanged.
 *
 * It cannot substitute a value; use [fold] or [flatMap] for a fallback.
 */
inline fun <T, E : RootError> Outcome<T, E>.onSuccess(action: (T) -> Unit): Outcome<T, E> {
    if (this is Outcome.Success) action(data)
    return this
}

/**
 * Runs [action] on the error and returns this outcome unchanged.
 *
 * It cannot substitute a value; use [fold] or [flatMap] for a fallback.
 */
inline fun <T, E : RootError> Outcome<T, E>.onFailure(action: (E) -> Unit): Outcome<T, E> {
    if (this is Outcome.Failure) action(error)
    return this
}

/** Drops the success value, keeping only whether the operation succeeded. */
fun <T, E : RootError> Outcome<T, E>.asEmptyOutcome(): EmptyOutcome<E> = map { }
