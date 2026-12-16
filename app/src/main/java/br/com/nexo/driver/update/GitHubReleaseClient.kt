package br.com.nexo.driver.update

import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import org.json.JSONObject

/**
 * Minimal GitHub Releases client built on [HttpURLConnection] so no networking library is added.
 * Every request goes to api.github.com or an allow-listed GitHub download host over HTTPS.
 */
class GitHubReleaseClient {

    /** Returns the newest release this app can install, or null when there is none. */
    fun fetchLatest(): ReleaseInfo? {
        val connection = (URL(UpdatePolicy.LATEST_RELEASE_URL).openConnection() as HttpURLConnection).apply {
            connectTimeout = TIMEOUT_MS
            readTimeout = TIMEOUT_MS
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("X-GitHub-Api-Version", "2022-11-28")
            setRequestProperty("User-Agent", "DriverInteligente-Updater")
        }
        try {
            when (val code = connection.responseCode) {
                HttpURLConnection.HTTP_OK -> Unit
                HttpURLConnection.HTTP_NOT_FOUND ->
                    throw IOException("Nenhuma versão publicada (ou o repositório não é público).")
                403, 429 -> throw IOException("O GitHub limitou as consultas. Tente de novo mais tarde.")
                else -> throw IOException("O GitHub respondeu com o código $code.")
            }
            val json = JSONObject(connection.inputStream.bufferedReader().use { it.readText() })
            return parseRelease(json)
        } finally {
            connection.disconnect()
        }
    }

    private fun parseRelease(json: JSONObject): ReleaseInfo? {
        if (json.optBoolean("draft") || json.optBoolean("prerelease")) return null
        val tag = json.optString("tag_name")
        val versionCode = UpdatePolicy.versionCodeFromTag(tag) ?: return null
        val assets = json.optJSONArray("assets") ?: return null
        for (index in 0 until assets.length()) {
            val asset = assets.getJSONObject(index)
            val name = asset.optString("name")
            val url = asset.optString("browser_download_url")
            if (!name.endsWith(".apk", ignoreCase = true) || !UpdatePolicy.isAllowedDownloadUrl(url)) continue
            return ReleaseInfo(
                tag = tag,
                versionName = UpdatePolicy.versionNameFromTag(tag),
                versionCode = versionCode,
                apkName = name,
                apkUrl = url,
                sha256 = UpdatePolicy.normalizeSha256(asset.optString("digest").ifBlank { null }),
                sizeBytes = asset.optLong("size", -1L),
            )
        }
        return null
    }

    /**
     * Downloads [release] into [target]. Redirects are followed by hand so each hop can be checked
     * against the host allow-list. When GitHub supplies a SHA-256 digest the file must match it.
     */
    fun download(release: ReleaseInfo, target: File, onProgress: (Int) -> Unit) {
        var url = release.apkUrl
        var connection: HttpURLConnection? = null
        try {
            repeat(MAX_REDIRECTS + 1) {
                require(UpdatePolicy.isAllowedDownloadUrl(url)) { "Endereço de download não permitido." }
                connection?.disconnect()
                connection = (URL(url).openConnection() as HttpURLConnection).apply {
                    instanceFollowRedirects = false
                    connectTimeout = TIMEOUT_MS
                    readTimeout = TIMEOUT_MS
                    setRequestProperty("User-Agent", "DriverInteligente-Updater")
                }
                val code = connection!!.responseCode
                if (code in 300..399) {
                    url = connection!!.getHeaderField("Location") ?: throw IOException("Redirecionamento inválido.")
                    return@repeat
                }
                if (code != HttpURLConnection.HTTP_OK) throw IOException("Falha no download (código $code).")
                writeBody(connection!!, release, target, onProgress)
                verifyDigest(release, target)
                return
            }
            throw IOException("Redirecionamentos demais.")
        } finally {
            connection?.disconnect()
        }
    }

    private fun writeBody(connection: HttpURLConnection, release: ReleaseInfo, target: File, onProgress: (Int) -> Unit) {
        val total = connection.contentLengthLong.takeIf { it > 0 } ?: release.sizeBytes
        target.parentFile?.mkdirs()
        var written = 0L
        var lastPercent = -1
        connection.inputStream.use { input ->
            target.outputStream().use { output ->
                val buffer = ByteArray(64 * 1024)
                while (true) {
                    val read = input.read(buffer)
                    if (read < 0) break
                    output.write(buffer, 0, read)
                    written += read
                    if (total > 0) {
                        val percent = (written * 100 / total).toInt().coerceIn(0, 100)
                        if (percent != lastPercent) {
                            lastPercent = percent
                            onProgress(percent)
                        }
                    }
                }
            }
        }
        if (written == 0L) throw IOException("O arquivo baixado está vazio.")
    }

    private fun verifyDigest(release: ReleaseInfo, target: File) {
        val expected = release.sha256 ?: return
        if (!UpdatePolicy.sha256Hex(target).equals(expected, ignoreCase = true)) {
            target.delete()
            throw IOException("O arquivo baixado não confere com o GitHub (SHA-256).")
        }
    }

    private companion object {
        const val TIMEOUT_MS = 15_000
        const val MAX_REDIRECTS = 5
    }
}
