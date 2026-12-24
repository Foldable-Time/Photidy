package app.photidy

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.Image
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.photidy.core.data.PhotidyGraph
import app.photidy.core.data.UpdateState
import app.photidy.core.designsystem.components.PhotidyConfirmDialog
import app.photidy.core.designsystem.components.PhotidyScreen
import app.photidy.core.designsystem.theme.PhotidyTheme
import app.photidy.core.localization.LocaleController
import app.photidy.core.model.AppSettings
import app.photidy.core.model.ThemeMode
import app.photidy.core.localization.R as LocR

@Composable
fun PhotidyApp() {
    // Null until DataStore delivers the persisted settings; the placeholder must never be
    // written back into the per-app locale or the app would recreate itself in a loop.
    val loadedSettings by PhotidyGraph.settingsRepository.settings.collectAsStateWithLifecycle(
        initialValue = null,
    )
    if (loadedSettings == null) {
        // Rendering only the themed backdrop keeps the default theme from flashing before the
        // saved style and language are known.
        PhotidyTheme(settings = AppSettings()) {
            PhotidyScreen {
                Image(
                    painter = painterResource(R.drawable.ic_launcher_foreground),
                    contentDescription = null,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(160.dp),
                )
            }
        }
        return
    }
    val settings = loadedSettings ?: AppSettings()
    val systemDark = isSystemInDarkTheme()
    val dark = when (settings.themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val view = LocalView.current
    val context = LocalContext.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = context.findActivity()?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !dark
                isAppearanceLightNavigationBars = !dark
            }
        }
    }

    // Keeps AppCompat's persisted per-app locale aligned with DataStore. Only runs once the
    // persisted value is known, so a restore from AppCompat is never undone by a placeholder.
    LaunchedEffect(loadedSettings?.language) {
        loadedSettings?.let { LocaleController.apply(it.language) }
    }

    val updateState by PhotidyGraph.updateRepository.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) {
        PhotidyGraph.updateRepository.checkIfDue()
    }

    PhotidyTheme(settings = settings) {
        PhotidyNavHost()
        val available = (updateState as? UpdateState.Available)?.release
        if (available != null && available.versionName != settings.dismissedUpdateVersion) {
            val uriHandler = LocalUriHandler.current
            PhotidyConfirmDialog(
                title = stringResource(LocR.string.update_dialog_title, available.versionName),
                message = stringResource(LocR.string.update_dialog_message),
                confirmLabel = stringResource(LocR.string.update_dialog_update),
                dismissLabel = stringResource(LocR.string.update_dialog_later),
                onConfirm = {
                    uriHandler.openUri(available.downloadUrl ?: available.releaseUrl)
                    PhotidyGraph.updateRepository.dismiss(available.versionName)
                },
                onDismiss = {
                    PhotidyGraph.updateRepository.dismiss(available.versionName)
                },
            )
        }
    }
}

private fun Context.findActivity(): Activity? {
    var current: Context = this
    while (current is ContextWrapper) {
        if (current is Activity) return current
        current = current.baseContext
    }
    return null
}
