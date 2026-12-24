package app.photidy.feature.settings

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import app.photidy.core.data.LibraryState
import app.photidy.core.data.UpdateState
import app.photidy.core.designsystem.components.PhotidyScreen
import app.photidy.core.designsystem.components.PhotidyTopBar
import app.photidy.core.designsystem.theme.PhotidySpacing
import app.photidy.core.designsystem.theme.PhotidyTheme as Theme
import app.photidy.core.designsystem.theme.PhotidyWidthClass
import app.photidy.core.designsystem.theme.rememberPhotidyWidthClass
import app.photidy.core.localization.R as LocR
import app.photidy.core.model.Album
import app.photidy.core.model.AnimationStyle
import app.photidy.core.model.AppLanguage
import app.photidy.core.model.AppSettings
import app.photidy.core.model.GestureAction
import app.photidy.core.model.SwipeDirection
import app.photidy.core.model.ThemeMode
import app.photidy.core.model.VisualStyle
import app.photidy.core.platform.PhotoAccess

@Composable
fun SettingsRoute(
    appVersion: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel: SettingsViewModel = viewModel()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val library by viewModel.library.collectAsStateWithLifecycle()
    val albums by viewModel.albums.collectAsStateWithLifecycle()
    val updateState by viewModel.updateState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) {
        if (PhotoAccess.hasAnyAccess(context)) {
            viewModel.onAccessGranted()
        } else {
            viewModel.refreshLibrary()
        }
    }

    SettingsScreen(
        settings = settings,
        library = library,
        albums = albums,
        updateState = updateState,
        appVersion = appVersion,
        onBack = onBack,
        onCheckUpdate = viewModel::checkForUpdates,
        onAutoUpdateToggled = viewModel::setAutoUpdateCheck,
        onOpenUpdate = { release ->
            uriHandler.openUri(release.downloadUrl ?: release.releaseUrl)
            viewModel.markUpdateHandled(release.versionName)
        },
        onThemeSelected = viewModel::setThemeMode,
        onStyleSelected = viewModel::setVisualStyle,
        onIntensityChanged = viewModel::setEffectIntensity,
        onAnimationStyleSelected = viewModel::setAnimationStyle,
        onAnimationsToggled = viewModel::setAnimationsEnabled,
        onHapticsToggled = viewModel::setHapticsEnabled,
        onGestureSelected = viewModel::setGesture,
        onResetGestures = viewModel::resetGestures,
        onLanguageSelected = viewModel::setLanguage,
        onToggleAlbum = viewModel::toggleAlbum,
        onSelectAllAlbums = viewModel::selectAllAlbums,
        onClearAlbums = { viewModel.clearAlbums(albums.mapTo(HashSet()) { it.id }) },
        onRefreshLibrary = viewModel::refreshLibrary,
        onRequestAccess = { permissionLauncher.launch(PhotoAccess.requestPermissions()) },
        modifier = modifier,
    )
}

@Composable
fun SettingsScreen(
    settings: AppSettings,
    library: LibraryState,
    albums: List<Album>,
    updateState: UpdateState,
    appVersion: String,
    onBack: () -> Unit,
    onCheckUpdate: () -> Unit,
    onAutoUpdateToggled: (Boolean) -> Unit,
    onOpenUpdate: (app.photidy.core.model.AppRelease) -> Unit,
    onThemeSelected: (ThemeMode) -> Unit,
    onStyleSelected: (VisualStyle) -> Unit,
    onIntensityChanged: (Float) -> Unit,
    onAnimationStyleSelected: (AnimationStyle) -> Unit,
    onAnimationsToggled: (Boolean) -> Unit,
    onHapticsToggled: (Boolean) -> Unit,
    onGestureSelected: (SwipeDirection, GestureAction) -> Unit,
    onResetGestures: () -> Unit,
    onLanguageSelected: (AppLanguage) -> Unit,
    onToggleAlbum: (String) -> Unit,
    onSelectAllAlbums: () -> Unit,
    onClearAlbums: () -> Unit,
    onRefreshLibrary: () -> Unit,
    onRequestAccess: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val widthClass = rememberPhotidyWidthClass()
    val expanded = widthClass == PhotidyWidthClass.EXPANDED

    PhotidyScreen(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding(),
        ) {
            PhotidyTopBar(
                title = stringResource(LocR.string.settings_title),
                onBack = onBack,
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(
                        horizontal = if (expanded) PhotidySpacing.xxl else PhotidySpacing.lg,
                        vertical = PhotidySpacing.sm,
                    ),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (expanded) {
                    Row(
                        modifier = Modifier
                            .widthIn(max = 1040.dp)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(PhotidySpacing.xxl),
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(PhotidySpacing.md),
                        ) {
                            LibraryCard(
                                library = library,
                                albums = albums,
                                excludedAlbumIds = settings.excludedAlbumIds,
                                onToggleAlbum = onToggleAlbum,
                                onSelectAllAlbums = onSelectAllAlbums,
                                onClearAlbums = onClearAlbums,
                                onRefresh = onRefreshLibrary,
                                onRequestAccess = onRequestAccess,
                            )
                            AppearanceCard(
                                settings = settings,
                                onThemeSelected = onThemeSelected,
                                onStyleSelected = onStyleSelected,
                                onIntensityChanged = onIntensityChanged,
                                onAnimationStyleSelected = onAnimationStyleSelected,
                                onAnimationsToggled = onAnimationsToggled,
                                onHapticsToggled = onHapticsToggled,
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(PhotidySpacing.md),
                        ) {
                            GesturesCard(
                                gestures = settings.gestures,
                                hapticsEnabled = settings.hapticsEnabled,
                                onGestureSelected = onGestureSelected,
                                onResetGestures = onResetGestures,
                            )
                            LanguageCard(
                                settings = settings,
                                onLanguageSelected = onLanguageSelected,
                            )
                            AboutCard(
                                appVersion = appVersion,
                                updateState = updateState,
                                autoUpdateCheck = settings.autoUpdateCheck,
                                onCheckUpdate = onCheckUpdate,
                                onAutoUpdateToggled = onAutoUpdateToggled,
                                onOpenUpdate = onOpenUpdate,
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .widthIn(max = 640.dp)
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(PhotidySpacing.md),
                    ) {
                        LibraryCard(
                            library = library,
                            albums = albums,
                            excludedAlbumIds = settings.excludedAlbumIds,
                            onToggleAlbum = onToggleAlbum,
                            onSelectAllAlbums = onSelectAllAlbums,
                            onClearAlbums = onClearAlbums,
                            onRefresh = onRefreshLibrary,
                            onRequestAccess = onRequestAccess,
                        )
                        AppearanceCard(
                            settings = settings,
                            onThemeSelected = onThemeSelected,
                            onStyleSelected = onStyleSelected,
                            onIntensityChanged = onIntensityChanged,
                            onAnimationStyleSelected = onAnimationStyleSelected,
                            onAnimationsToggled = onAnimationsToggled,
                            onHapticsToggled = onHapticsToggled,
                        )
                        GesturesCard(
                            gestures = settings.gestures,
                            hapticsEnabled = settings.hapticsEnabled,
                            onGestureSelected = onGestureSelected,
                            onResetGestures = onResetGestures,
                        )
                        LanguageCard(
                            settings = settings,
                            onLanguageSelected = onLanguageSelected,
                        )
                        AboutCard(
                            appVersion = appVersion,
                            updateState = updateState,
                            autoUpdateCheck = settings.autoUpdateCheck,
                            onCheckUpdate = onCheckUpdate,
                            onAutoUpdateToggled = onAutoUpdateToggled,
                            onOpenUpdate = onOpenUpdate,
                        )
                    }
                }
                Spacer(Modifier.height(PhotidySpacing.xxxl))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SettingsScreenPreview() {
    Theme(settings = app.photidy.core.model.AppSettings()) {
        SettingsScreen(
            settings = AppSettings(),
            library = LibraryState(),
            albums = emptyList(),
            updateState = UpdateState.Idle,
            appVersion = "0.1.0",
            onBack = {},
            onCheckUpdate = {},
            onAutoUpdateToggled = {},
            onOpenUpdate = {},
            onThemeSelected = {},
            onStyleSelected = {},
            onIntensityChanged = {},
            onAnimationStyleSelected = {},
            onAnimationsToggled = {},
            onHapticsToggled = {},
            onGestureSelected = { _, _ -> },
            onResetGestures = {},
            onLanguageSelected = {},
            onToggleAlbum = {},
            onSelectAllAlbums = {},
            onClearAlbums = {},
            onRefreshLibrary = {},
            onRequestAccess = {},
        )
    }
}
