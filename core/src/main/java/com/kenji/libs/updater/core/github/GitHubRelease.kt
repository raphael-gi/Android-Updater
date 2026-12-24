package com.kenji.libs.updater.core.github

import org.json.JSONObject

internal data class GitHubRelease(
    val tagName: String,
    val assets: List<GitHubAsset>
) {
    companion object {
        fun fromJSONObject(jsonObject: JSONObject): GitHubRelease? {
            val tagName = jsonObject.optString("tag_name").ifEmpty { return null }

            val jsonAssets = jsonObject.optJSONArray("assets") ?: return null
            val assets = (0..<jsonAssets.length()).map {
                val jsonAsset = jsonAssets.optJSONObject(it) ?: return null
                GitHubAsset.fromJSONObject(jsonAsset) ?: return null
            }

            return GitHubRelease(
                tagName = tagName,
                assets = assets
            )
        }
    }

    fun findAPKDownloadURL(): String? {
        var i = 0

        while (i < assets.size && !assets[i].isAPK()) {
            i++
        }

        return if (i == assets.size) null
        else assets[i].browserDownloadURL
    }
}