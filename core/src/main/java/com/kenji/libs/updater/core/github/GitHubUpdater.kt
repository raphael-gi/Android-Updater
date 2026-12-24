package com.kenji.libs.updater.core.github

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller.SessionParams
import android.util.Log
import com.kenji.libs.updater.core.APKUpdater
import com.kenji.libs.updater.core.AppUpdate
import com.kenji.libs.updater.core.InstallReceiver
import com.kenji.libs.updater.core.Version
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

class GitHubUpdater(private val username: String, private val repo: String) : APKUpdater {
    override suspend fun checkForUpdate(
        context: Context
    ): AppUpdate? = withContext(Dispatchers.IO) {
        val release = getLatestRelease() ?: return@withContext null

        val localVersionName = getLocalVersion(context) ?: return@withContext null

        val remoteVersion = Version.parse(release.tagName)
        val localVersion = Version.parse(localVersionName)

        if (localVersion >= remoteVersion) {
            return@withContext null
        }

        val downloadURL = release.findAPKDownloadURL() ?: return@withContext null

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
            } catch (e: IOException) {
                Log.d("Error", e.message ?: "Failed to download update")
                session.abandon()
                return@withContext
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

    private fun getLocalVersion(context: Context): String? {
        val packageInfo = context.packageManager.getPackageInfo(context.packageName, 0)
        return packageInfo.versionName?.ifEmpty { null }
    }

    private fun getLatestRelease(): GitHubRelease? {
        val url = "https://api.github.com/repos/$username/$repo/releases/latest"
        val conn = URL(url).openConnection() as HttpURLConnection

        try {
            conn.connectTimeout = 10_000
            conn.readTimeout = 10_000

            if (conn.responseCode != HttpURLConnection.HTTP_OK) {
                Log.d("HTTP", "${conn.responseCode} ${conn.responseMessage}")
                return null
            }

            val body = conn.getInputStream().bufferedReader().use { it.readText() }
            return GitHubRelease.fromJSONObject(JSONObject(body))
        } catch (e: Exception) {
            Log.d("Error", e.message ?: "Failed to get latest release")
            return null
        } finally {
            conn.disconnect()
        }
    }
}