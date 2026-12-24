package app.photidy.core.data

import app.photidy.core.model.AppRelease
import app.photidy.core.model.AppVersions
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.net.HttpURLConnection
import java.net.URL

sealed interface UpdateState {
    data object Idle : UpdateState
    data object Checking : UpdateState
    data object UpToDate : UpdateState
    data class Available(val release: AppRelease) : UpdateState
    data object Failed : UpdateState
}

/**
 * Checks GitHub Releases for a newer version. The only network request is a single GET to the
 * public release endpoint; no photos, metadata or identifiers are sent. The check runs at most
 * once a day when automatic checks are enabled and can also be triggered from Settings.
 */
class UpdateRepository(
    private val settingsRepository: SettingsRepository,
    private val currentVersion: String,
    private val scope: CoroutineScope,
    private val fetcher: (suspend () -> String)? = null,
    private val now: () -> Long = System::currentTimeMillis,
) {

    private val _state = MutableStateFlow<UpdateState>(UpdateState.Idle)
    val state: StateFlow<UpdateState> = _state.asStateFlow()

    private val checkMutex = Mutex()

    /** Runs the automatic check when enabled and the previous check is older than a day. */
    fun checkIfDue() {
        scope.launch {
            val settings = settingsRepository.settings.first()
            if (!settings.autoUpdateCheck) return@launch
            val elapsed = now() - settings.lastUpdateCheckAtMillis
            if (elapsed in 0 until CHECK_INTERVAL_MS) return@launch
            checkNow()
        }
    }

    suspend fun checkNow(): UpdateState = checkMutex.withLock {
        _state.value = UpdateState.Checking
        val fetch = fetcher ?: { fetchLatestReleaseJson(currentVersion) }
        val json = runCatching { fetch() }.getOrNull()
        val release = json?.let(::parseRelease)
        val next = when {
            release == null -> UpdateState.Failed
            AppVersions.isNewer(release.versionName, currentVersion) -> UpdateState.Available(release)
            else -> UpdateState.UpToDate
        }
        _state.value = next
        if (release != null) {
            settingsRepository.update { it.copy(lastUpdateCheckAtMillis = now()) }
        }
        next
    }

    /** Remembers that this version was already shown, so the same update is not nagged. */
    fun dismiss(versionName: String) {
        scope.launch {
            settingsRepository.update { it.copy(dismissedUpdateVersion = versionName) }
        }
    }

    private companion object {
        const val CHECK_INTERVAL_MS = 24L * 60 * 60 * 1000
    }
}

private const val LATEST_RELEASE_URL =
    "https://api.github.com/repos/Foldable-Time/Photidy/releases/latest"

private suspend fun fetchLatestReleaseJson(currentVersion: String): String =
    withContext(Dispatchers.IO) {
        val connection = (URL(LATEST_RELEASE_URL).openConnection() as HttpURLConnection).apply {
            connectTimeout = 10_000
            readTimeout = 15_000
            requestMethod = "GET"
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("User-Agent", "Photidy/$currentVersion")
        }
        try {
            if (connection.responseCode !in 200..299) error("Unexpected response")
            connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        } finally {
            connection.disconnect()
        }
    }

/** Extracts the release fields we need; returns null for malformed or incomplete payloads. */
internal fun parseRelease(json: String): AppRelease? = runCatching {
    val root = Json.parseToJsonElement(json).jsonObject
    val version = root["tag_name"]?.jsonPrimitive?.contentOrNull
        ?.trim()
        ?.removePrefix("v")
        ?.removePrefix("V")
    val releaseUrl = root["html_url"]?.jsonPrimitive?.contentOrNull
    if (version.isNullOrBlank() || releaseUrl.isNullOrBlank()) return null
    val apkUrl = root["assets"]?.jsonArray
        ?.mapNotNull { element ->
            val asset = element.jsonObject
            val name = asset["name"]?.jsonPrimitive?.contentOrNull ?: return@mapNotNull null
            val url = asset["browser_download_url"]?.jsonPrimitive?.contentOrNull
                ?: return@mapNotNull null
            if (!name.endsWith(".apk", ignoreCase = true)) return@mapNotNull null
            name to url
        }
        ?.firstOrNull { (name, _) -> !name.contains("debug-signed", ignoreCase = true) }
        ?.second
    AppRelease(
        versionName = version,
        releaseUrl = releaseUrl,
        downloadUrl = apkUrl,
    )
}.getOrNull()
