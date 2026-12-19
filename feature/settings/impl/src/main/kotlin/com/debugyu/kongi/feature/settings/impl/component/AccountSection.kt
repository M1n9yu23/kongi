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

package com.debugyu.kongi.feature.settings.impl.component

import android.text.format.DateFormat
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import com.debugyu.kongi.core.designsystem.component.DestructiveActionButton
import com.debugyu.kongi.core.designsystem.component.PixelPanel
import com.debugyu.kongi.core.designsystem.component.SecondaryActionButton
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.feature.settings.impl.AccountStatus
import com.debugyu.kongi.feature.settings.impl.AccountTask
import com.debugyu.kongi.feature.settings.impl.R
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * The account under its heading, or nothing while [status] is [AccountStatus.Hidden]. Signed out,
 * a panel says what signing in is for and offers a button that calls [onSignIn]. Signed in, the
 * panel names the account, says when the device was last backed up, and offers to sign out with
 * [onSignOut] or delete the account with [onDeleteAccount]. While [task] is under way, every
 * button ignores taps and the one it belongs to says what is happening.
 */
@Composable
internal fun AccountSection(
    status: AccountStatus,
    onSignIn: () -> Unit,
    onSignOut: () -> Unit,
    onDeleteAccount: () -> Unit,
    modifier: Modifier = Modifier,
    task: AccountTask? = null,
) {
    if (status == AccountStatus.Hidden) return
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.itemGap),
    ) {
        Text(
            text = stringResource(R.string.settings_account),
            color = AppTheme.colorScheme.onSurface,
            style = AppTheme.typography.titleMedium,
            modifier = Modifier.semantics { heading() },
        )
        PixelPanel(modifier = Modifier.fillMaxWidth()) {
            when (status) {
                AccountStatus.SignedOut -> SignedOutPanel(onSignIn, enabled = task == null)

                is AccountStatus.SignedIn -> SignedInPanel(
                    status = status,
                    onSignOut = onSignOut,
                    onDeleteAccount = onDeleteAccount,
                    task = task,
                )

                AccountStatus.Hidden -> Unit
            }
        }
    }
}

@Composable
private fun SignedOutPanel(onSignIn: () -> Unit, enabled: Boolean) {
    Column(verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.itemGap)) {
        AccountText(
            title = stringResource(R.string.settings_account_signed_out),
            description = stringResource(R.string.settings_account_signed_out_description),
        )
        SecondaryActionButton(
            text = stringResource(R.string.settings_account_sign_in),
            onClick = onSignIn,
            enabled = enabled,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun SignedInPanel(
    status: AccountStatus.SignedIn,
    onSignOut: () -> Unit,
    onDeleteAccount: () -> Unit,
    task: AccountTask?,
) {
    Column(verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.itemGap)) {
        AccountText(
            title = status.email ?: stringResource(R.string.settings_account_google),
            description = stringResource(R.string.settings_account_signed_in),
            detail = status.lastBackup?.let {
                stringResource(R.string.settings_account_last_backup, rememberBackupTime(it))
            } ?: stringResource(R.string.settings_account_not_backed_up),
        )
        SecondaryActionButton(
            text = stringResource(
                if (task == AccountTask.SIGNING_OUT) {
                    R.string.settings_account_signing_out
                } else {
                    R.string.settings_account_sign_out
                },
            ),
            onClick = onSignOut,
            enabled = task == null,
            modifier = Modifier.fillMaxWidth(),
        )
        DestructiveActionButton(
            text = stringResource(
                if (task == AccountTask.DELETING_ACCOUNT) {
                    R.string.settings_deleting
                } else {
                    R.string.settings_account_delete
                },
            ),
            onClick = onDeleteAccount,
            enabled = task == null,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun AccountText(title: String, description: String, detail: String? = null) {
    val scheme = AppTheme.colorScheme
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.uiPixel),
    ) {
        Text(text = title, color = scheme.onSurface, style = AppTheme.typography.bodyLarge)
        Text(
            text = description,
            color = scheme.onSurfaceVariant,
            style = AppTheme.typography.bodyMedium,
        )
        if (detail != null) {
            Text(
                text = detail,
                color = scheme.onSurfaceVariant,
                style = AppTheme.typography.bodyMedium,
            )
        }
    }
}

/** [time] as the locale writes a short date with the hour and minute, such as "Dec 14, 2:05 PM". */
@Composable
private fun rememberBackupTime(time: LocalDateTime): String {
    val locale = LocalConfiguration.current.locales[0]
    return remember(time, locale) {
        val pattern = DateFormat.getBestDateTimePattern(locale, BACKUP_TIME_SKELETON)
        time.format(DateTimeFormatter.ofPattern(pattern, locale))
    }
}

/** Short month, day, and the hour in the locale's 12- or 24-hour style with minutes. */
private const val BACKUP_TIME_SKELETON = "MMMdjmm"

@Preview(name = "Signed out", showBackground = true)
@Composable
private fun SignedOutPreview() {
    AppTheme {
        AccountSection(
            status = AccountStatus.SignedOut,
            onSignIn = {},
            onSignOut = {},
            onDeleteAccount = {},
        )
    }
}

@Preview(name = "Signed in", showBackground = true)
@Composable
private fun SignedInPreview() {
    AppTheme {
        AccountSection(
            status = AccountStatus.SignedIn(
                email = "kongi@example.com",
                lastBackup = LocalDateTime.of(2026, 12, 14, 14, 5),
            ),
            onSignIn = {},
            onSignOut = {},
            onDeleteAccount = {},
        )
    }
}
