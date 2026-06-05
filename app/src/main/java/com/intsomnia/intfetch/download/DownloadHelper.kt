package com.intsomnia.intfetch.download

import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Environment
import com.intsomnia.intfetch.db.AppDatabase
import com.intsomnia.intfetch.db.DownloadedVideoEntity
import com.intsomnia.intfetch.model.TikTokVideoData
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DownloadHelper(private val context: Context) {
    
    private val downloadManager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
    private val videoDao = AppDatabase.getDatabase(context).videoDao()

    fun startDownload(videoData: TikTokVideoData, highQuality: Boolean) {
        val url = if (highQuality && !videoData.noWatermarkLinkHd.isNullOrEmpty()) {
            videoData.noWatermarkLinkHd
        } else {
            videoData.noWatermarkLink
        } ?: return

        val fileName = "TikTok_${videoData.itemId ?: System.currentTimeMillis()}.mp4"
        
        val request = DownloadManager.Request(Uri.parse(url))
            .setTitle(fileName)
            .setDescription("Downloading TikTok Video")
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, "IntFetch/$fileName")
            .setAllowedOverMetered(true)
            .setAllowedOverRoaming(true)

        val downloadId = downloadManager.enqueue(request)

        CoroutineScope(Dispatchers.IO).launch {
            val entity = DownloadedVideoEntity(
                videoId = videoData.itemId ?: System.currentTimeMillis().toString(),
                fileName = fileName,
                thumbnailUrl = videoData.coverLink,
                fileSize = "Pending", 
                downloadDate = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date()),
                downloadPath = "${Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)}/IntFetch/$fileName",
                description = videoData.text ?: "",
                originalUrl = videoData.original ?: ""
            )
            videoDao.insertVideo(entity)
        }
    }
}
