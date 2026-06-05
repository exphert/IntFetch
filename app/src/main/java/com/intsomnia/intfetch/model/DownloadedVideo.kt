package com.intsomnia.intfetch.model

data class DownloadedVideo(
    val videoId: String = "",
    val fileName: String,
    val thumbnailUrl: String? = null,
    val fileSize: String,
    val downloadDate: String,
    val downloadPath: String? = null,
    val description: String = "",
    val originalUrl: String = ""
)
