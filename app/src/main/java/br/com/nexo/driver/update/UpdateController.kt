package br.com.nexo.driver.update

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

sealed interface UpdateUiState {
    data object Idle : UpdateUiState
    data object Checking : UpdateUiState
    data object UpToDate : UpdateUiState
    data class Available(val release: ReleaseInfo) : UpdateUiState
    data class NeedsInstallPermission(val release: ReleaseInfo) : UpdateUiState
    data class Downloading(val release: ReleaseInfo, val percent: Int) : UpdateUiState
    data class Installing(val release: ReleaseInfo) : UpdateUiState
    data class Failed(val message: String) : UpdateUiState
}

/**
 * Owns the updater state shown in the UI. Checks only run while the app is open (never from a
 * background service) and the automatic check can be switched off.
 */
class UpdateController(context: Context) {
    private val appContext = context.applicationContext
    private val preferences = appContext.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
    private val client = GitHubReleaseClient()
    private val installer = ApkInstaller(appContext)

    var state: UpdateUiState by mutableStateOf(UpdateUiState.Idle)
        private set
    var autoCheckEnabled: Boolean by mutableStateOf(preferences.getBoolean(KEY_AUTO_CHECK, true))
        private set

    val installedVersionName: String = runCatching {
        appContext.packageManager.getPackageInfo(appContext.packageName, 0).versionName
    }.getOrNull().orEmpty()

    private val installedVersionCode: Long = runCatching {
        appContext.packageManager.getPackageInfo(appContext.packageName, 0).longVersionCode
    }.getOrDefault(0L)

    fun setAutoCheck(enabled: Boolean) {
        autoCheckEnabled = enabled
        preferences.edit().putBoolean(KEY_AUTO_CHECK, enabled).apply()
    }

    suspend fun autoCheckIfDue() {
        if (!autoCheckEnabled) return
        val last = preferences.getLong(KEY_LAST_CHECK, 0L)
        if (System.currentTimeMillis() - last < CHECK_INTERVAL_MS) return
        check()
    }

    suspend fun check() {
        if (state is UpdateUiState.Checking || state is UpdateUiState.Downloading || state is UpdateUiState.Installing) return
        state = UpdateUiState.Checking
        state = try {
            val release = withContext(Dispatchers.IO) { client.fetchLatest() }
            preferences.edit().putLong(KEY_LAST_CHECK, System.currentTimeMillis()).apply()
            if (release != null && UpdatePolicy.isNewer(release.versionCode, installedVersionCode)) {
                UpdateUiState.Available(release)
            } else {
                UpdateUiState.UpToDate
            }
        } catch (error: Exception) {
            UpdateUiState.Failed(error.message ?: "Não foi possível verificar atualizações.")
        }
    }

    /** Downloads the APK and hands it to the system installer, which asks the driver to confirm. */
    suspend fun downloadAndInstall() {
        val release = when (val current = state) {
            is UpdateUiState.Available -> current.release
            is UpdateUiState.NeedsInstallPermission -> current.release
            else -> return
        }
        if (!installer.canInstall()) {
            state = UpdateUiState.NeedsInstallPermission(release)
            installer.openInstallPermissionSettings()
            return
        }
        val apk = File(appContext.cacheDir, "update/driver-inteligente-update.apk")
        state = UpdateUiState.Downloading(release, 0)
        state = try {
            withContext(Dispatchers.IO) {
                apk.delete()
                client.download(release, apk) { percent -> state = UpdateUiState.Downloading(release, percent) }
                state = UpdateUiState.Installing(release)
                installer.install(apk)
            }
            UpdateUiState.Installing(release)
        } catch (error: Exception) {
            apk.delete()
            UpdateUiState.Failed(error.message ?: "Falha ao baixar a atualização.")
        }
    }

    suspend fun observeInstallResults() {
        UpdateInstallEvents.failure.collect { message ->
            if (message != null) {
                state = UpdateUiState.Failed(message)
                UpdateInstallEvents.failure.value = null
            }
        }
    }

    private companion object {
        const val PREFERENCES = "driver_inteligente_updates"
        const val KEY_AUTO_CHECK = "auto_check"
        const val KEY_LAST_CHECK = "last_check_epoch_ms"
        const val CHECK_INTERVAL_MS = 6L * 60 * 60 * 1000
    }
}

@Composable
fun rememberUpdateController(): UpdateController {
    val context = LocalContext.current
    val controller = remember(context) { UpdateController(context) }
    LaunchedEffect(controller) { controller.autoCheckIfDue() }
    LaunchedEffect(controller) { controller.observeInstallResults() }
    return controller
}
