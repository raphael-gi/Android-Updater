package com.kenji.libs.updater.core.github

import org.json.JSONObject

internal data class GitHubAsset(
    val name: String,
    val browserDownloadURL: String
) {
    companion object {
        fun fromJSONObject(jsonObject: JSONObject): GitHubAsset? {
            val name = jsonObject.optString("name").ifEmpty { return null }
            val browserDownloadURL = jsonObject.optString("browser_download_url").ifEmpty { return null }
            return GitHubAsset(name, browserDownloadURL)
        }
    }

    fun isAPK(): Boolean {
        return name.endsWith(".apk")
    }
}