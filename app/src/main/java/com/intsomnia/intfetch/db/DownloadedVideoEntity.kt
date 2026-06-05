package com.intsomnia.intfetch.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "downloaded_videos")
data class DownloadedVideoEntity(
    @PrimaryKey val videoId: String,
    val fileName: String,
    val thumbnailUrl: String?,
    val fileSize: String,
    val downloadDate: String,
    val downloadPath: String?,
    val description: String,
    val originalUrl: String
)
