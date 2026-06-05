package com.intsomnia.intfetch.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface VideoDao {
    @Query("SELECT * FROM downloaded_videos ORDER BY downloadDate DESC")
    fun getAllVideos(): Flow<List<DownloadedVideoEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVideo(video: DownloadedVideoEntity)

    @Query("DELETE FROM downloaded_videos WHERE videoId = :id")
    suspend fun deleteVideo(id: String)
}
