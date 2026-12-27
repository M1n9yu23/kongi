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

package com.debugyu.kongi.feature.kongiroom.impl

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.debugyu.kongi.core.designsystem.component.PixelEmptyState
import com.debugyu.kongi.core.designsystem.component.PixelIconButton
import com.debugyu.kongi.core.designsystem.component.PixelTopBar
import com.debugyu.kongi.core.designsystem.component.ScreenLoading
import com.debugyu.kongi.core.designsystem.component.SecondaryActionButton
import com.debugyu.kongi.core.designsystem.component.TextFieldDialog
import com.debugyu.kongi.core.designsystem.icon.AppIcons
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.domain.pet.model.Pet
import com.debugyu.kongi.feature.kongiroom.impl.component.GrowthJournalPanel
import com.debugyu.kongi.feature.kongiroom.impl.component.KongiPortrait
import com.debugyu.kongi.feature.kongiroom.impl.model.GrowthJournalEntryUi
import com.debugyu.kongi.feature.kongiroom.impl.model.KongiGrowthUi
import com.debugyu.kongi.feature.kongiroom.impl.model.NextStageUi
import java.time.LocalDate
import com.debugyu.kongi.ui.pet.R as PetR

/** Kongi's room. Calls [onBack] to leave. */
@Composable
internal fun KongiRoomRoot(onBack: () -> Unit, viewModel: KongiRoomViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    Surface(modifier = Modifier.fillMaxSize(), color = AppTheme.colorScheme.background) {
        KongiRoomScreen(
            state = state,
            newName = viewModel.newName,
            onAction = { action ->
                when (action) {
                    KongiRoomAction.OnBackClick -> onBack()
                    else -> viewModel.onAction(action)
                }
            },
        )
    }
}

/**
 * A top bar with back, Kongi's name and a pencil that asks for another one in [newName], then Kongi
 * with its stage, mood and growth, and its growth journal. While Kongi loads the room below the bar
 * stays empty; when it cannot be read the room says so and offers a way back.
 */
@Composable
internal fun KongiRoomScreen(
    state: KongiRoomState,
    newName: TextFieldState,
    onAction: (KongiRoomAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val title = state.name ?: stringResource(PetR.string.pet_kongi_default_name)
    Column(modifier = modifier.fillMaxSize().semantics { paneTitle = title }) {
        PixelTopBar(
            title = title,
            navigationIcon = {
                PixelIconButton(
                    icon = AppIcons.Back,
                    contentDescription = stringResource(R.string.kongi_room_back),
                    onClick = { onAction(KongiRoomAction.OnBackClick) },
                )
            },
            actions = {
                if (state.name != null) {
                    PixelIconButton(
                        icon = AppIcons.Edit,
                        contentDescription = stringResource(R.string.kongi_room_rename),
                        onClick = { onAction(KongiRoomAction.OnRenameClick) },
                    )
                }
            },
        )
        when (state.content) {
            KongiRoomContent.LOADING -> ScreenLoading()

            KongiRoomContent.READY -> state.growth?.let { Room(state, it) }

            KongiRoomContent.LOAD_FAILED -> PixelEmptyState(
                title = stringResource(R.string.kongi_room_load_failed_title),
                message = stringResource(R.string.kongi_room_load_failed_message),
                modifier = Modifier.fillMaxSize(),
                action = {
                    SecondaryActionButton(
                        text = stringResource(R.string.kongi_room_go_back),
                        onClick = { onAction(KongiRoomAction.OnBackClick) },
                    )
                },
            )
        }
    }
    if (state.isRenaming) RenameDialog(newName, state.newNameError?.asString(), onAction)
}

@Composable
private fun RenameDialog(
    newName: TextFieldState,
    errorText: String?,
    onAction: (KongiRoomAction) -> Unit,
) = TextFieldDialog(
    title = stringResource(R.string.kongi_room_rename),
    state = newName,
    label = stringResource(R.string.kongi_room_new_name),
    confirmText = stringResource(R.string.kongi_room_rename_confirm),
    dismissText = stringResource(R.string.kongi_room_rename_dismiss),
    onConfirm = { onAction(KongiRoomAction.OnRenameConfirm) },
    onDismiss = { onAction(KongiRoomAction.OnRenameDismiss) },
    errorText = errorText,
    maxLength = Pet.MAX_NAME_LENGTH,
)

@Composable
private fun Room(state: KongiRoomState, growth: KongiGrowthUi) {
    val spacing = AppTheme.spacing
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .windowInsetsPadding(
                WindowInsets.safeDrawing.only(
                    WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal,
                ),
            )
            .padding(horizontal = spacing.screenMargin, vertical = spacing.sectionGap),
        verticalArrangement = Arrangement.spacedBy(spacing.sectionGap),
    ) {
        KongiPortrait(stage = state.stage, mood = state.mood, growth = growth)
        if (state.journal.isNotEmpty()) {
            GrowthJournalPanel(journal = state.journal, today = state.today)
        }
    }
}

@Composable
private fun KongiRoomScreenPreview(state: KongiRoomState) {
    AppTheme {
        KongiRoomScreen(
            state = state,
            newName = remember { TextFieldState("콩이") },
            onAction = {},
        )
    }
}

private val PreviewToday = LocalDate.of(2026, 12, 13)

@Preview(name = "Little", showBackground = true, heightDp = 1000)
@Composable
private fun LittlePreview() = KongiRoomScreenPreview(
    KongiRoomState(
        today = PreviewToday,
        content = KongiRoomContent.READY,
        name = "콩이",
        stage = KongiStage.Little,
        mood = KongiMood.Cheerful,
        growth = KongiGrowthUi(
            bambooLeaves = 41,
            nextStage = NextStageUi(KongiStage.Young, bambooLeavesLeft = 49, progress = 11 / 60f),
        ),
        journal = listOf(
            GrowthJournalEntryUi(KongiStage.Newborn, LocalDate.of(2026, 11, 2)),
            GrowthJournalEntryUi(KongiStage.Baby, LocalDate.of(2026, 11, 6)),
            GrowthJournalEntryUi(KongiStage.Little, LocalDate.of(2026, 11, 24)),
        ),
    ),
)

@Preview(name = "Renaming", showBackground = true)
@Composable
private fun RenamingPreview() = KongiRoomScreenPreview(
    KongiRoomState(today = PreviewToday, name = "콩이", isRenaming = true),
)

@Preview(name = "Load failed", showBackground = true)
@Composable
private fun LoadFailedPreview() = KongiRoomScreenPreview(
    KongiRoomState(today = PreviewToday, content = KongiRoomContent.LOAD_FAILED),
)
