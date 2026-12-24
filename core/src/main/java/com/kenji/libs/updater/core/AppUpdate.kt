package com.kenji.libs.updater.core

data class AppUpdate(
    val version: Version,
    val downloadURL: String
)