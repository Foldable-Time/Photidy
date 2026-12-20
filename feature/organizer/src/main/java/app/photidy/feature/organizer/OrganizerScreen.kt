package app.photidy.feature.organizer

import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import app.photidy.core.designsystem.components.PhotidyEmptyState
import app.photidy.core.designsystem.components.PhotidyLockedState
import app.photidy.core.designsystem.components.PhotidyIconButton
import app.photidy.core.designsystem.components.PhotidyProgressLine
import app.photidy.core.designsystem.components.PhotidyScreen
import app.photidy.core.designsystem.components.PhotidyTextButton
import app.photidy.core.designsystem.theme.PhotidySpacing
import app.photidy.core.designsystem.theme.PhotidyTheme as Theme
import app.photidy.core.designsystem.theme.PhotidyWidthClass
import app.photidy.core.designsystem.theme.rememberPhotidyWidthClass
import app.photidy.core.data.AlbumMove
import app.photidy.core.localization.AlbumNames
import app.photidy.core.localization.R as LocR
import app.photidy.core.model.GestureAction
import app.photidy.core.model.PhotoScene
import app.photidy.core.model.PhotoState
import app.photidy.core.model.PhotoWithState
import app.photidy.core.model.SwipeDirection
import app.photidy.core.platform.PhotidyHaptics

@Composable
fun OrganizerRoute(
    onBack: () -> Unit,
    onOpenReview: () -> Unit,
    onOpenPhoto: (String) -> Unit,
    onChoosePhotos: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel: OrganizerViewModel = viewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val resources = LocalResources.current
    val undoneMessage = stringResource(LocR.string.organizer_undo_done)
    val moveFailedMessage = stringResource(LocR.string.organizer_move_failed)
    val snackbarHostState = remember { SnackbarHostState() }
    var pendingMove by remember { mutableStateOf<AlbumMove?>(null) }

    val moveLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult(),
    ) { result ->
        val move = pendingMove
        pendingMove = null
        if (move != null) {
            viewModel.onMoveResult(move, result.resultCode == Activity.RESULT_OK)
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                OrganizerEvent.Undone -> snackbarHostState.showSnackbar(undoneMessage)
                is OrganizerEvent.RequestMove -> {
                    pendingMove = event.move
                    moveLauncher.launch(
                        IntentSenderRequest.Builder(event.move.intentSender).build(),
                    )
                }
                is OrganizerEvent.MoveDone -> {
                    val albumName = event.albumTitle
                        ?: resources.getString(AlbumNames.nameRes(event.albumId))
                    snackbarHostState.showSnackbar(
                        resources.getString(LocR.string.organizer_move_done, albumName),
                    )
                }
                OrganizerEvent.MoveFailed -> snackbarHostState.showSnackbar(moveFailedMessage)
            }
        }
    }

    fun performDirection(direction: SwipeDirection) {
        if (state.hapticsEnabled) {
            val action = state.gestureBindings.actionFor(direction)
            if (action == GestureAction.ADD_TO_DELETE_LIST) {
                PhotidyHaptics.delete(context)
            } else {
                PhotidyHaptics.confirm(context)
            }
        }
        viewModel.onDirection(direction)
    }

    OrganizerScreen(
        state = state,
        onBack = onBack,
        onOpenReview = onOpenReview,
        onOpenPhoto = onOpenPhoto,
        onChoosePhotos = onChoosePhotos,
        onDirection = ::performDirection,
        onUndo = viewModel::undo,
        onChooseAlbum = viewModel::chooseAlbum,
        onDismissAlbumPicker = viewModel::dismissAlbumPicker,
        snackbarHostState = snackbarHostState,
        onToggleBatch = viewModel::toggleBatchMode,
        onToggleBatchSelection = viewModel::toggleBatchSelection,
        onSelectAllBatch = viewModel::selectAllBatch,
        onClearBatchSelection = viewModel::clearBatchSelection,
        onBatchAction = viewModel::applyBatch,
        modifier = modifier,
    )
}

@Composable
fun OrganizerScreen(
    state: OrganizerUiState,
    onBack: () -> Unit,
    onOpenReview: () -> Unit,
    onOpenPhoto: (String) -> Unit,
    onChoosePhotos: () -> Unit,
    onDirection: (SwipeDirection) -> Unit,
    onUndo: () -> Unit,
    onChooseAlbum: (String) -> Unit,
    onDismissAlbumPicker: () -> Unit,
    snackbarHostState: SnackbarHostState,
    onToggleBatch: () -> Unit = {},
    onToggleBatchSelection: (String) -> Unit = {},
    onSelectAllBatch: () -> Unit = {},
    onClearBatchSelection: () -> Unit = {},
    onBatchAction: (GestureAction) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val widthClass = rememberPhotidyWidthClass()
    val expanded = widthClass == PhotidyWidthClass.EXPANDED
    val colors = Theme.colors
    val current = state.current

    PhotidyScreen(modifier = modifier) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding(),
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = PhotidySpacing.xs,
                            end = PhotidySpacing.md,
                            top = PhotidySpacing.xs,
                        ),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    PhotidyIconButton(
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(LocR.string.cd_back),
                        onClick = onBack,
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = PhotidySpacing.xs),
                    ) {
                        Text(
                            text = stringResource(LocR.string.organizer_title),
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (state.hasSession && state.hasAccess) {
                            Text(
                                text = stringResource(
                                    LocR.string.organizer_progress,
                                    state.cursor,
                                    state.total,
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary,
                            )
                        }
                    }
                    if (state.hasSession && state.hasAccess) {
                        PhotidyTextButton(
                            text = stringResource(
                                if (state.batchMode) {
                                    LocR.string.organizer_batch_done
                                } else {
                                    LocR.string.organizer_batch
                                },
                            ),
                            onClick = onToggleBatch,
                            tint = colors.accent,
                        )
                    }
                    if (!state.batchMode) {
                        PhotidyIconButton(
                            icon = Icons.AutoMirrored.Filled.List,
                            contentDescription = stringResource(LocR.string.cd_change_scope),
                            onClick = onChoosePhotos,
                        )
                        PhotidyIconButton(
                            icon = Icons.Filled.Refresh,
                            contentDescription = stringResource(LocR.string.cd_undo),
                            onClick = onUndo,
                            enabled = state.canUndo,
                        )
                    }
                }

                if (state.hasSession && state.hasAccess) {
                    PhotidyProgressLine(
                        progress = state.progress,
                        modifier = Modifier.padding(horizontal = PhotidySpacing.xxl),
                    )
                }

                when {
                    state.isLoading -> Spacer(Modifier.weight(1f))

                    !state.hasAccess -> Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center,
                    ) {
                        PhotidyLockedState()
                    }

                    !state.hasSession -> Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center,
                    ) {
                        PhotidyEmptyState(
                            title = stringResource(LocR.string.organizer_empty_title),
                            message = stringResource(LocR.string.organizer_empty_message),
                            actionLabel = stringResource(LocR.string.organizer_empty_action),
                            onAction = onChoosePhotos,
                        )
                    }

                    state.isComplete -> OrganizerCompletion(
                        state = state,
                        onOpenReview = onOpenReview,
                        onBackHome = onBack,
                        onUndo = onUndo,
                        modifier = Modifier.weight(1f),
                    )

                    state.batchMode -> OrganizerBatchArea(
                        state = state,
                        onToggleSelection = onToggleBatchSelection,
                        onSelectAll = onSelectAllBatch,
                        onClearSelection = onClearBatchSelection,
                        onApply = onBatchAction,
                        modifier = Modifier.weight(1f),
                    )

                    current != null -> {
                        if (expanded) {
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                                    .padding(horizontal = PhotidySpacing.xxl),
                                horizontalArrangement = Arrangement.spacedBy(PhotidySpacing.lg),
                            ) {
                                OrganizerCardArea(
                                    state = state,
                                    current = current,
                                    onOpenPhoto = onOpenPhoto,
                                    onDirection = onDirection,
                                    modifier = Modifier.weight(1f),
                                )
                                UpNextPanel(
                                    state = state,
                                    locale = androidx.compose.ui.platform.LocalConfiguration.current.locales[0],
                                    modifier = Modifier
                                        .width(300.dp)
                                        .fillMaxHeight(),
                                )
                            }
                        } else {
                            OrganizerCardArea(
                                state = state,
                                current = current,
                                onOpenPhoto = onOpenPhoto,
                                onDirection = onDirection,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }

                    else -> Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center,
                    ) {
                        PhotidyEmptyState(
                            title = stringResource(LocR.string.organizer_empty_title),
                            message = stringResource(LocR.string.organizer_empty_message),
                            actionLabel = stringResource(LocR.string.organizer_empty_action),
                            onAction = onChoosePhotos,
                        )
                    }
                }
            }

            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(
                        start = PhotidySpacing.lg,
                        end = PhotidySpacing.lg,
                        bottom = 112.dp,
                    ),
            ) { data ->
                Snackbar(
                    containerColor = colors.surface,
                    contentColor = colors.textPrimary,
                    shape = RoundedCornerShape(20.dp),
                ) {
                    Text(
                        text = data.visuals.message,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        }
    }

    if (state.pendingAlbumPhotoId != null) {
        AlbumPickerSheet(
            albums = state.albums,
            onChoose = onChooseAlbum,
            onDismiss = onDismissAlbumPicker,
        )
    }
}

@Composable
private fun OrganizerCardArea(
    state: OrganizerUiState,
    current: PhotoWithState,
    onOpenPhoto: (String) -> Unit,
    onDirection: (SwipeDirection) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = Theme.colors
    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // The swipe card animates its own exit and resets per photo id; a Crossfade around the
        // whole card would add an extra full-card layer on every swipe.
        PhotoCardStack(
            current = current,
            next = state.next,
            bindings = state.gestureBindings,
            onOpenDetail = { onOpenPhoto(current.photo.id) },
            onSwipe = onDirection,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(
                    start = PhotidySpacing.lg,
                    end = PhotidySpacing.lg,
                    top = PhotidySpacing.sm,
                    bottom = PhotidySpacing.sm,
                ),
        )

        Text(
            text = stringResource(LocR.string.organizer_swipe_hint),
            style = MaterialTheme.typography.bodySmall,
            color = colors.textTertiary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(
                start = PhotidySpacing.lg,
                end = PhotidySpacing.lg,
                top = PhotidySpacing.xs,
                bottom = PhotidySpacing.xl,
            ),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun OrganizerScreenPreview() {
    val photo = PhotoWithState(
        photo = app.photidy.core.model.PhotoItem(
            id = "preview",
            name = "IMG_1001",
            albumId = "camera",
            capturedAt = System.currentTimeMillis(),
            width = 4032,
            height = 3024,
            sizeBytes = 4_200_000,
            scene = PhotoScene.MOUNTAIN_DAWN,
            artSeed = 12,
        ),
        state = PhotoState(),
    )
    Theme(settings = app.photidy.core.model.AppSettings()) {
        OrganizerScreen(
            state = OrganizerUiState(
                isLoading = false,
                hasSession = true,
                current = photo,
                total = 20,
                cursor = 3,
                remaining = 17,
                canUndo = true,
                stats = SessionStatsUi(reviewed = 3, total = 20, markedForDeletion = 1, favorites = 1),
            ),
            onBack = {},
            onOpenReview = {},
            onOpenPhoto = {},
            onChoosePhotos = {},
            onDirection = {},
            onUndo = {},
            onChooseAlbum = {},
            onDismissAlbumPicker = {},
            snackbarHostState = remember { SnackbarHostState() },
        )
    }
}
