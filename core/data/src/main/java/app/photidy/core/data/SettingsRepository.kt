package app.photidy.core.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import app.photidy.core.model.AppSettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow

internal val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "photidy_settings",
)

/**
 * Settings are kept in memory and written back after a short pause. Dragging a slider or
 * switching styles therefore updates the UI instantly without a disk write on every event.
 */
class SettingsRepository(
    context: Context,
    scope: CoroutineScope,
) {

    private val document = JsonDocumentStore(
        scope = scope,
        dataStore = context.applicationContext.settingsDataStore,
        keyName = "app_settings",
        serializer = AppSettings.serializer(),
        initial = AppSettings(),
        debounceMs = PERSIST_DEBOUNCE_MS,
    )

    val settings: Flow<AppSettings> = document.values

    suspend fun update(transform: (AppSettings) -> AppSettings) {
        document.update(transform)
    }

    /** Writes any pending change immediately; safe to call when the app goes to background. */
    fun flushAsync() {
        document.flushAsync()
    }

    private companion object {
        const val PERSIST_DEBOUNCE_MS = 250L
    }
}
