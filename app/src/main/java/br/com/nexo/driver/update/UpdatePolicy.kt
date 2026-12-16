package br.com.nexo.driver.update

import java.io.File
import java.net.URI
import java.security.MessageDigest

/**
 * Pure rules of the self-updater, kept free of Android classes so they can be unit tested.
 *
 * This package is the ONLY place allowed to touch the network (enforced by NetworkIsolationTest).
 * It talks to exactly one place, the project's public GitHub Releases, and never sends offer,
 * location or profile data.
 */
object UpdatePolicy {
    const val OWNER = "rafael011996"
    const val REPOSITORY = "Driver-Inteligente1.1"
    const val LATEST_RELEASE_URL = "https://api.github.com/repos/$OWNER/$REPOSITORY/releases/latest"

    /** Hosts a release APK may be downloaded from, including the redirects GitHub issues. */
    val ALLOWED_DOWNLOAD_HOSTS: Set<String> = setOf(
        "github.com",
        "objects.githubusercontent.com",
        "release-assets.githubusercontent.com",
    )

    /** Must match the CI workflow: tag "v1.1.N" is published with versionCode 100 + N. */
    private const val VERSION_CODE_OFFSET = 100L
    private val TAG_REGEX = Regex("^v1\\.1\\.(\\d+)$")

    fun versionCodeFromTag(tag: String): Long? =
        TAG_REGEX.matchEntire(tag.trim())?.groupValues?.get(1)?.toLongOrNull()?.let { VERSION_CODE_OFFSET + it }

    fun versionNameFromTag(tag: String): String = tag.trim().removePrefix("v")

    fun isNewer(remoteVersionCode: Long, installedVersionCode: Long): Boolean =
        remoteVersionCode > installedVersionCode

    /** HTTPS only, and only hosts GitHub serves release files from. */
    fun isAllowedDownloadUrl(url: String): Boolean {
        val uri = runCatching { URI(url) }.getOrNull() ?: return false
        return uri.scheme.equals("https", ignoreCase = true) &&
            uri.host?.lowercase() in ALLOWED_DOWNLOAD_HOSTS
    }

    /** GitHub reports asset digests as "sha256:<hex>"; returns the bare hex or null. */
    fun normalizeSha256(digest: String?): String? {
        val hex = digest?.trim()?.lowercase()?.removePrefix("sha256:") ?: return null
        return hex.takeIf { it.length == 64 && it.all { c -> c in '0'..'9' || c in 'a'..'f' } }
    }

    fun sha256Hex(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buffer = ByteArray(64 * 1024)
            while (true) {
                val read = input.read(buffer)
                if (read < 0) break
                digest.update(buffer, 0, read)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }
}

data class ReleaseInfo(
    val tag: String,
    val versionName: String,
    val versionCode: Long,
    val apkName: String,
    val apkUrl: String,
    val sha256: String?,
    val sizeBytes: Long,
)

sealed interface UpdateCheckResult {
    data object UpToDate : UpdateCheckResult
    data class Available(val release: ReleaseInfo) : UpdateCheckResult
    data class Failed(val reason: String) : UpdateCheckResult
}
