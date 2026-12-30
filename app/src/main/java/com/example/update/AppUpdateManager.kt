package com.example.update

import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Environment
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class AppReleaseInfo(
    val versionCode: Int,
    val versionName: String,
    val downloadUrl: String,
    val releaseNotesNe: String,
    val isMandatory: Boolean = false,
    val isApkDirect: Boolean = false,
    val sourceLabel: String = "GitHub",
)

sealed interface UpdateCheckResult {
    data object Idle : UpdateCheckResult
    data object Checking : UpdateCheckResult
    data class UpToDate(val currentVersion: String, val buildNumber: Int) : UpdateCheckResult
    data class UpdateAvailable(val release: AppReleaseInfo) : UpdateCheckResult
    data class NeedsFeedConfig(val currentVersion: String, val buildNumber: Int) : UpdateCheckResult
    data class Error(val messageNe: String) : UpdateCheckResult
}

/**
 * Automatic GitHub Release & HTTPS JSON Manifest updater for direct APK distribution.
 *
 * Accepts ANY of these formats in the Update Source field:
 * 1) GitHub shorthand: `username/repo`
 * 2) GitHub repo URL: `https://github.com/username/repo`
 * 3) GitHub API URL: `https://api.github.com/repos/username/repo/releases/latest`
 * 4) Direct HTTPS JSON manifest: `https://raw.githubusercontent.com/.../update.json`
 */
object AppUpdateManager {

    val currentVersionName: String get() = BuildConfig.VERSION_NAME
    val currentVersionCode: Int get() = BuildConfig.VERSION_CODE

    private val repoShortRegex = Regex("^[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+$")
    private val githubUrlRegex = Regex("^https://github\\.com/([A-Za-z0-9_.-]+)/([A-Za-z0-9_.-]+)(?:[/?#].*)?$", RegexOption.IGNORE_CASE)

    /** Resolves user input into a safe HTTPS API/manifest URL, or returns null if invalid. */
    fun resolveUpdateEndpoint(rawInput: String): String? {
        val trimmed = rawInput.trim().removeSuffix("/")
        if (trimmed.isEmpty()) return null
        if (repoShortRegex.matches(trimmed)) {
            return "https://api.github.com/repos/$trimmed/releases/latest"
        }
        val ghMatch = githubUrlRegex.matchEntire(trimmed)
        if (ghMatch != null) {
            val owner = ghMatch.groupValues[1]
            val repo = ghMatch.groupValues[2].removeSuffix(".git")
            return "https://api.github.com/repos/$owner/$repo/releases/latest"
        }
        if (trimmed.startsWith("https://", ignoreCase = true)) {
            return trimmed
        }
        return null
    }

    /** Compares semantic version tags like "v2.2.0" vs "2.1.0". */
    fun isRemoteVersionNewer(remoteVersion: String, localVersion: String): Boolean {
        val rParts = parseVersionNumbers(remoteVersion)
        val lParts = parseVersionNumbers(localVersion)
        val maxLen = maxOf(rParts.size, lParts.size)
        for (i in 0 until maxLen) {
            val r = rParts.getOrElse(i) { 0 }
            val l = lParts.getOrElse(i) { 0 }
            if (r != l) return r > l
        }
        return false
    }

    private fun parseVersionNumbers(version: String): List<Int> {
        val cleaned = version.trim().removePrefix("v").removePrefix("V")
        return cleaned.split(".", "-", "+")
            .takeWhile { seg -> seg.isNotEmpty() && seg.all { it.isDigit() } }
            .mapNotNull { it.toIntOrNull() }
    }

    /** Detects web-page HTML responses returned instead of JSON (e.g., wrong URL or captive portal). */
    fun isHtmlPayload(body: String, contentType: String = ""): Boolean {
        if (contentType.contains("text/html", ignoreCase = true)) return true
        val head = body.trimStart().take(64)
        return head.startsWith("<!DOCTYPE", ignoreCase = true) ||
            head.startsWith("<html", ignoreCase = true) ||
            head.startsWith("<head", ignoreCase = true) ||
            head.startsWith("<body", ignoreCase = true)
    }

    /** Computes a collision-free numeric build code from semantic version parts (major.minor.patch). */
    fun estimateBuildCode(version: String): Int {
        val parts = parseVersionNumbers(version)
        val major = parts.getOrElse(0) { 0 }.coerceIn(0, 999)
        val minor = parts.getOrElse(1) { 0 }.coerceIn(0, 99)
        val patch = parts.getOrElse(2) { 0 }.coerceIn(0, 99)
        return (major * 10000) + (minor * 100) + patch
    }

    suspend fun checkForUpdate(feedInput: String): UpdateCheckResult = withContext(Dispatchers.IO) {
        val raw = feedInput.trim()
        if (raw.isEmpty()) {
            return@withContext UpdateCheckResult.NeedsFeedConfig(currentVersionName, currentVersionCode)
        }
        val endpoint = resolveUpdateEndpoint(raw)
            ?: return@withContext UpdateCheckResult.Error(
                "कृपया GitHub रिपो (जस्तै: jahagir/my-smart-school) वा https:// लिङ्क राख्नुहोस्।"
            )

        val isGitHubApi = endpoint.startsWith("https://api.github.com/", ignoreCase = true)
        var conn: HttpURLConnection? = null
        try {
            val url = URL(endpoint)
            conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                instanceFollowRedirects = true
                connectTimeout = 9000
                readTimeout = 9000
                setRequestProperty(
                    "Accept",
                    if (isGitHubApi) "application/vnd.github+json" else "application/json"
                )
                setRequestProperty("User-Agent", "MySmartSchool-Android/${currentVersionName}")
            }
            val code = conn.responseCode
            if (code == 404 && isGitHubApi) {
                return@withContext UpdateCheckResult.Error("GitHub मा कुनै Public Release भेटिएन (पहिले Release Publish गर्नुहोस्)।")
            }
            if (code == 403 && isGitHubApi) {
                return@withContext UpdateCheckResult.Error("GitHub को अनुरोध सीमा (Rate Limit) पुग्यो — केही मिनेटपछि फेरि जाँच्नुहोस्।")
            }
            if (code !in 200..299) {
                return@withContext UpdateCheckResult.Error("अपडेट सर्भरबाट जवाफ आएन (HTTP $code)।")
            }
            val contentType = conn.contentType.orEmpty()
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            if (isHtmlPayload(body, contentType)) {
                return@withContext UpdateCheckResult.Error(
                    "अपडेट लिङ्कले JSON को सट्टा वेब पेज (HTML) पठायो। कृपया username/repo वा raw update.json लिङ्क राख्नुहोस्।"
                )
            }
            val json = JSONObject(body)

            if (isGitHubApi || json.has("tag_name")) {
                val tag = json.optString("tag_name", currentVersionName).trim()
                val cleanRemoteName = tag.removePrefix("v").removePrefix("V")
                val notes = json.optString("body", "").trim()
                    .ifBlank { "GitHub मा नयाँ भर्सन र सुधारहरू उपलब्ध छन्।" }
                    .take(400)
                val htmlUrl = json.optString("html_url", "").trim()

                var apkUrl = ""
                val assets = json.optJSONArray("assets")
                if (assets != null) {
                    for (i in 0 until assets.length()) {
                        val asset = assets.optJSONObject(i) ?: continue
                        val name = asset.optString("name", "")
                        val browserUrl = asset.optString("browser_download_url", "").trim()
                        if (name.endsWith(".apk", ignoreCase = true) &&
                            browserUrl.startsWith("https://", ignoreCase = true)
                        ) {
                            apkUrl = browserUrl
                            break
                        }
                    }
                }

                val isApkDirect = apkUrl.isNotEmpty()
                val targetUrl = if (isApkDirect) apkUrl else htmlUrl
                val newer = isRemoteVersionNewer(cleanRemoteName, currentVersionName)

                if (newer && targetUrl.startsWith("https://", ignoreCase = true)) {
                    val estBuild = estimateBuildCode(cleanRemoteName)
                    UpdateCheckResult.UpdateAvailable(
                        AppReleaseInfo(
                            versionCode = estBuild.coerceAtLeast(currentVersionCode + 1),
                            versionName = cleanRemoteName,
                            downloadUrl = targetUrl,
                            releaseNotesNe = notes,
                            isMandatory = notes.contains("[mandatory]", ignoreCase = true),
                            isApkDirect = isApkDirect,
                            sourceLabel = "GitHub Release"
                        )
                    )
                } else {
                    UpdateCheckResult.UpToDate(currentVersionName, currentVersionCode)
                }
            } else {
                val remoteCode = json.optInt("versionCode", currentVersionCode)
                val remoteName = json.optString("versionName", currentVersionName).trim()
                val downloadUrl = json.optString("downloadUrl", "").trim()
                val notes = json.optString("releaseNotes", "नयाँ सुधार र खेलहरू उपलब्ध छन्।")
                val mandatory = json.optBoolean("mandatory", false)
                val isApkDirect = downloadUrl.endsWith(".apk", ignoreCase = true)

                val newer = remoteCode > currentVersionCode ||
                    isRemoteVersionNewer(remoteName, currentVersionName)

                if (newer && downloadUrl.startsWith("https://", ignoreCase = true)) {
                    UpdateCheckResult.UpdateAvailable(
                        AppReleaseInfo(
                            versionCode = remoteCode,
                            versionName = remoteName,
                            downloadUrl = downloadUrl,
                            releaseNotesNe = notes,
                            isMandatory = mandatory,
                            isApkDirect = isApkDirect,
                            sourceLabel = "Update Server"
                        )
                    )
                } else {
                    UpdateCheckResult.UpToDate(currentVersionName, currentVersionCode)
                }
            }
        } catch (_: Exception) {
            UpdateCheckResult.Error("अपडेट जाँच गर्न सकिएन: इन्टरनेट वा GitHub लिङ्क जाँच गर्नुहोस्।")
        } finally {
            conn?.disconnect()
        }
    }

    /**
     * Downloads a direct HTTPS `.apk` via Android's built-in DownloadManager (system notification
     * lets the user tap to install once done, requiring no extra install permissions in-app),
     * or safely opens the GitHub Release webpage in the browser.
     */
    fun startUpdateDownloadOrOpen(context: Context, release: AppReleaseInfo): Boolean {
        val url = release.downloadUrl.trim()
        if (!url.startsWith("https://", ignoreCase = true)) return false

        if (release.isApkDirect) {
            val dmStarted = runCatching {
                val fileName = "SmartKidsGame-v${release.versionName.replace(Regex("[^A-Za-z0-9._-]"), "_")}.apk"
                val request = DownloadManager.Request(Uri.parse(url))
                    .setTitle("Smart Kids Game v${release.versionName}")
                    .setDescription("नयाँ अपडेट डाउनलोड हुँदैछ... सकिएपछि ट्याप गरेर इन्स्टल गर्नुहोस्।")
                    .setMimeType("application/vnd.android.package-archive")
                    .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                    .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName)
                val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
                dm.enqueue(request)
                true
            }.getOrDefault(false)
            if (dmStarted) return true
        }

        return runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }
}
