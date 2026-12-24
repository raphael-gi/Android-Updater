package com.kenji.libs.updater.core

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller.SessionParams
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class GitHubUpdater(private val username: String, private val repo: String) : APKUpdater {
    override suspend fun checkForUpdate(
        context: Context
    ): AppUpdate? = withContext(Dispatchers.IO) {
        val jsonBody = getLatestRelease()
        val tagName = jsonBody.getString("tag_name")

        val localVersionName = getLocalVersion(context) ?: return@withContext null

        val remoteVersion = Version.parse(tagName)
        val localVersion = Version.parse(localVersionName)

        if (localVersion >= remoteVersion) {
            return@withContext null
        }

        val assets = jsonBody.getJSONArray("assets")

        val downloadURL = findAPKDownloadURL(assets) ?: return@withContext null

        return@withContext AppUpdate(version = remoteVersion, downloadURL = downloadURL)
    }

    @SuppressLint("RequestInstallPackagesPolicy")
    override suspend fun updateToNewestVersion(
        context: Context, appUpdate: AppUpdate
    ) = withContext(Dispatchers.IO) {
        val installer = context.packageManager.packageInstaller
        val params = SessionParams(SessionParams.MODE_FULL_INSTALL).apply {
            setAppPackageName(context.packageName)
            setRequireUserAction(SessionParams.USER_ACTION_NOT_REQUIRED)
        }

        val sessionId = installer.createSession(params)

        installer.openSession(sessionId).use { session ->
            val conn = URL(appUpdate.downloadURL).openConnection() as HttpURLConnection
            try {
                conn.inputStream.use { input ->
                    session.openWrite("app.apk", 0, conn.contentLengthLong).use { out ->
                        input.copyTo(out)
                        session.fsync(out)
                    }
                }
            } finally {
                conn.disconnect()
            }

            val intent = Intent(context, InstallReceiver::class.java)
            val pending = PendingIntent.getBroadcast(
                context,
                sessionId,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
            )

            session.commit(pending.intentSender)
        }
    }

    private fun findAPKDownloadURL(assets: JSONArray): String? {
        var i = 0

        while (i < assets.length() && !assets.getJSONObject(i).getString("name").endsWith(".apk")) {
            i++
        }

        return if (i == assets.length()) null
        else assets.getJSONObject(i).getString("browser_download_url")
    }

    private fun getLocalVersion(context: Context): String? {
        val packageInfo = context.packageManager.getPackageInfo(context.packageName, 0)
        return packageInfo.versionName?.ifEmpty { null }
    }

    private fun getLatestRelease(): JSONObject {
        val url = "https://api.github.com/repos/$username/$repo/releases/latest"
        val conn = URL(url).openConnection() as HttpURLConnection

        try {
            conn.connectTimeout = 10_000
            conn.readTimeout = 10_000

            if (conn.responseCode != HttpURLConnection.HTTP_OK) {
                error("HTTP ${conn.responseCode}")
            }

            val body = conn.getInputStream().bufferedReader().use { it.readText() }
            return JSONObject(body)
        } finally {
            conn.disconnect()
        }
    }
}