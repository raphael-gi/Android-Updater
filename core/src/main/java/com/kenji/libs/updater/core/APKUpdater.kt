package com.kenji.libs.updater.core

import android.content.Context

interface APKUpdater {
    suspend fun checkForUpdate(context: Context): AppUpdate?
    suspend fun updateToNewestVersion(context: Context, appUpdate: AppUpdate)
}